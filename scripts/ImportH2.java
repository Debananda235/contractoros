import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

class ImportH2 {
    private static final ZoneId SOURCE_ZONE = ZoneId.of("Asia/Kolkata");
    private static final List<String> TABLES = List.of(
            "roles", "users", "user_roles", "project_statuses", "projects", "persons",
            "project_participants", "labourers", "labour_wage_rates", "labour_assignments",
            "labour_attendance", "labour_advances", "labour_payments", "labour_hisabs",
            "labour_hisab_corrections", "quotations", "project_variations", "bills",
            "project_payments", "expenses", "materials", "work_progress", "project_documents",
            "activity_timeline", "portal_profiles");
    private static final Map<String, String> BUSINESS_DATES = Map.ofEntries(
            Map.entry("labour_attendance", "attendance_date"),
            Map.entry("labour_advances", "advance_date"),
            Map.entry("labour_payments", "payment_date"),
            Map.entry("labour_hisabs", "through_date"),
            Map.entry("labour_hisab_corrections", "applied_on"),
            Map.entry("quotations", "quotation_date"),
            Map.entry("project_variations", "effective_date"),
            Map.entry("bills", "bill_date"),
            Map.entry("project_payments", "payment_date"),
            Map.entry("expenses", "expense_date"),
            Map.entry("work_progress", "reported_date"),
            Map.entry("materials", "created_at"),
            Map.entry("project_documents", "created_at"),
            Map.entry("activity_timeline", "created_at"));

    public static void main(String[] args) throws Exception {
        if (args.length != 3 || !args[0].endsWith(".mv.db") || !Files.isRegularFile(Path.of(args[0]))) {
            throw new IllegalArgumentException("Provide the backed-up H2 .mv.db file and both dates (YYYY-MM-DD), inclusive.");
        }
        LocalDate from = LocalDate.parse(args[1]);
        LocalDate through = LocalDate.parse(args[2]);
        if (through.isBefore(from)) throw new IllegalArgumentException("The end date must be on or after the start date.");
        String sourceFile = Path.of(args[0]).toRealPath().toString().replace('\\', '/');
        String sourceUrl = "jdbc:h2:file:" + sourceFile.substring(0, sourceFile.length() - ".mv.db".length())
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
                + ";ACCESS_MODE_DATA=r;IFEXISTS=TRUE";
        try (var source = DriverManager.getConnection(sourceUrl, "sa", "");
             var target = DriverManager.getConnection(setting("MIGRATION_POSTGRES_URL"),
                     setting("MIGRATION_POSTGRES_USER"), setting("MIGRATION_POSTGRES_PASSWORD"))) {
            importSnapshot(source, target, from, through.plusDays(1));
        }
        System.out.println("Import committed after comparing all application tables.");
    }

    private static void importSnapshot(Connection source, Connection target,
                                       LocalDate from, LocalDate until) throws SQLException {
        target.setAutoCommit(false);
        try (var check = target.createStatement()) {
            check.execute("SET LOCAL lock_timeout = '5s'");
            check.execute("LOCK TABLE " + TABLES.stream().map(table -> "public." + table)
                    .collect(Collectors.joining(", ")) + " IN ACCESS EXCLUSIVE MODE");
            for (String table : TABLES) {
                String predicate = switch (table) {
                    case "roles" -> " WHERE name NOT IN ('ADMIN', 'CONTRACTOR', 'CLIENT', 'ENGINEER', 'LABOUR')";
                    case "project_statuses" -> " WHERE is_system IS NOT TRUE OR owner_id IS NOT NULL";
                    default -> "";
                };
                try (var rows = check.executeQuery("SELECT 1 FROM public." + table + predicate + " LIMIT 1")) {
                    if (rows.next()) throw new IllegalStateException("Target already contains data in " + table);
                }
            }
            check.executeUpdate("DELETE FROM public.project_statuses");
            check.executeUpdate("DELETE FROM public.roles");

            for (String table : TABLES) {
                try {
                    copyTable(source, target, table, from, until);
                } catch (SQLException e) {
                    throw new SQLException("Import failed for " + table + " (SQL state " + e.getSQLState() + ")");
                }
            }
            target.commit();
        } catch (SQLException | RuntimeException e) {
            target.rollback();
            throw e;
        }
    }

    private static void copyTable(Connection source, Connection target, String table,
                                  LocalDate from, LocalDate until) throws SQLException {
        String orderBy = switch (table) {
            case "user_roles" -> "user_id, role_id";
            case "labour_wage_rates" -> "labourer_id, effective_date";
            default -> "id";
        };
        String dateColumn = BUSINESS_DATES.get(table);
        String filter = dateColumn == null ? "" : " WHERE " + dateColumn + " >= ? AND " + dateColumn + " < ?";
        String select = "SELECT * FROM public." + table + filter + " ORDER BY " + orderBy;
        try (var sourceQuery = source.prepareStatement(select); var targetQuery = target.createStatement()) {
            if (dateColumn != null) {
                sourceQuery.setObject(1, from);
                sourceQuery.setObject(2, until);
            }
            importRows(target, table, orderBy, sourceQuery, targetQuery);
        }
    }

    private static void importRows(Connection target, String table, String orderBy,
                                   PreparedStatement sourceQuery, Statement targetQuery) throws SQLException {
        List<String> columnNames;
        String columns;
        try (var rows = sourceQuery.executeQuery()) {
            columnNames = columns(rows);
            try (var shape = targetQuery.executeQuery("SELECT * FROM public." + table + " WHERE false")) {
                if (!new HashSet<>(columnNames).equals(new HashSet<>(columns(shape)))) {
                    throw new IllegalStateException("Different source and target columns in " + table);
                }
            }
            columns = columnNames.stream().map(name -> "\"" + name.replace("\"", "\"\"") + "\"")
                    .collect(Collectors.joining(", "));
            String placeholders = String.join(", ", java.util.Collections.nCopies(columnNames.size(), "?"));
            String insert = "INSERT INTO public." + table + " (" + columns + ") VALUES (" + placeholders + ")";
            try (var write = target.prepareStatement(insert)) {
                int count = 0;
                while (rows.next()) {
                    for (int i = 1; i <= columnNames.size(); i++) write.setObject(i, sourceValue(rows, i));
                    write.addBatch();
                    if (++count % 256 == 0) write.executeBatch();
                }
                write.executeBatch();
            }
        }
        try (var expected = sourceQuery.executeQuery();
             var actual = targetQuery.executeQuery("SELECT " + columns + " FROM public." + table + " ORDER BY " + orderBy)) {
            verifyRows(table, expected, actual, columnNames.size());
        }
        if (columnNames.contains("id")) resetIdentity(target, table);
    }

    private static List<String> columns(ResultSet rows) throws SQLException {
        var names = new ArrayList<String>();
        for (int i = 1; i <= rows.getMetaData().getColumnCount(); i++) names.add(rows.getMetaData().getColumnName(i));
        return names;
    }

    private static Object sourceValue(ResultSet rows, int column) throws SQLException {
        return switch (rows.getMetaData().getColumnType(column)) {
            case Types.CLOB -> rows.getString(column);
            case Types.DATE -> rows.getObject(column, LocalDate.class);
            case Types.TIMESTAMP -> {
                var localTime = rows.getObject(column, LocalDateTime.class);
                yield localTime == null ? null : localTime.atZone(SOURCE_ZONE).toOffsetDateTime();
            }
            default -> rows.getObject(column);
        };
    }

    private static void verifyRows(String table, ResultSet source, ResultSet target, int columns) throws SQLException {
        int count = 0;
        while (source.next()) {
            if (!target.next()) throw new IllegalStateException("Missing rows in " + table);
            for (int column = 1; column <= columns; column++) {
                var expected = sourceValue(source, column);
                var actual = target.getObject(column);
                boolean matches;
                if (expected instanceof OffsetDateTime timestamp) {
                    matches = timestamp.toInstant().equals(target.getObject(column, OffsetDateTime.class).toInstant());
                } else if (expected instanceof LocalDate date) {
                    matches = date.equals(target.getObject(column, LocalDate.class));
                } else if (expected instanceof BigDecimal amount && actual instanceof BigDecimal saved) {
                    matches = amount.compareTo(saved) == 0;
                } else {
                    matches = Objects.equals(expected, actual);
                }
                if (!matches) throw new IllegalStateException("Different value in " + table + " at row " + (count + 1));
            }
            count++;
        }
        if (target.next()) throw new IllegalStateException("Unexpected rows in " + table);
        System.out.println(table + ": " + count + " rows verified");
    }

    private static void resetIdentity(Connection target, String table) throws SQLException {
        String sql = "SELECT setval(pg_get_serial_sequence(?, 'id'), coalesce(max(id), 1), count(*) > 0)"
                + " FROM public." + table;
        try (PreparedStatement sequence = target.prepareStatement(sql)) {
            sequence.setString(1, "public." + table);
            sequence.execute();
        }
    }

    private static String setting(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Set " + name + ".");
        return value;
    }
}
