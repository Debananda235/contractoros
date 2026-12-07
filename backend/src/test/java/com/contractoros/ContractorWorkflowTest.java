package com.contractoros;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("dev")
@AutoConfigureMockMvc
class ContractorWorkflowTest {
    @TempDir static Path uploads;
    @DynamicPropertySource
    static void testConfiguration(DynamicPropertyRegistry properties) {
        properties.add("app.upload.dir", () -> uploads.toString());
        String postgresUrl = System.getenv("CONTRACTOROS_TEST_POSTGRES_URL");
        if (postgresUrl == null || postgresUrl.isBlank()) {
            properties.add("spring.datasource.url",
                    () -> "jdbc:h2:mem:regression;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE");
            return;
        }
        properties.add("spring.datasource.url", () -> postgresUrl);
        properties.add("spring.datasource.username", () -> requiredTestSetting("CONTRACTOROS_TEST_POSTGRES_USER"));
        properties.add("spring.datasource.password", () -> requiredTestSetting("CONTRACTOROS_TEST_POSTGRES_PASSWORD"));
        properties.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        properties.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQLDialect");
        properties.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        properties.add("spring.flyway.locations", () -> "classpath:db/migration");
        properties.add("spring.h2.console.enabled", () -> "false");
    }

    private static String requiredTestSetting(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing " + name);
        }
        return value;
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    private String auth;
    private long project;

    @BeforeEach
    void createProject() throws Exception {
        JsonNode user = send(post("/api/auth/register"), Map.of(
                "email", UUID.randomUUID() + "@example.com", "password", "Regression123!",
                "firstName", "Test", "lastName", "Owner"));
        auth = "Bearer " + user.get("token").asText();
        JsonNode statuses = send(get("/api/project-statuses"), null);
        project = send(post("/api/projects"), Map.of(
                "name", "Test project", "statusId", statuses.get(0).get("id").asLong())).get("id").asLong();
    }

    @Test
    void raisePreservesOldAttendanceAndAppliesToNewWork() throws Exception {
        long id = send(post("/api/labourers"), Map.of("name", "Worker", "wageRate", 900)).get("id").asLong();
        String worker = "/api/labourers/" + id;
        LocalDate today = LocalDate.now();
        mark(worker, today.minusDays(2), "FULL_DAY");
        send(put(worker), Map.of("wageRate", 1000));
        mark(worker, today.minusDays(2), "HALF_DAY");
        mark(worker, today.minusDays(1), "FULL_DAY");
        mark(worker, today, "FULL_DAY");
        assertEquals(2350, send(get(worker + "/settlement"), null).get("totalAttendanceEarnings").asInt());
        assertEquals(2350, send(get("/api/projects/" + project + "/financial-summary"), null)
                .get("totalLabourCost").asInt());
    }

    @Test
    void siteAttendanceCountsWorkedEntriesBySiteAndMonthForTheOwner() throws Exception {
        long firstSite = project;
        long status = send(get("/api/project-statuses"), null).get(0).get("id").asLong();
        long secondSite = send(post("/api/projects"), Map.of("name", "Annex", "statusId", status)).get("id").asLong();
        long unusedSite = send(post("/api/projects"), Map.of("name", "Empty site", "statusId", status)).get("id").asLong();
        long helper = send(post("/api/labourers"), Map.of("name", "Helper", "wageRate", 700)).get("id").asLong();
        long mestri = send(post("/api/labourers"), Map.of("name", "Mestri", "wageRate", 1200)).get("id").asLong();
        String helperPath = "/api/labourers/" + helper;
        String mestriPath = "/api/labourers/" + mestri;
        LocalDate start = LocalDate.of(2025, 2, 1);
        LocalDate end = LocalDate.of(2025, 2, 28);
        mark(helperPath, start.minusDays(1), "FULL_DAY");
        mark(helperPath, start, "HALF_DAY");
        mark(mestriPath, start, "FULL_DAY");
        mark(helperPath, end, "FULL_DAY");
        mark(helperPath, end.plusDays(1), "FULL_DAY");
        mark(helperPath, start.plusDays(1), "ABSENT");
        mark(helperPath, start.plusDays(2), "PAID_DAY");
        send(post(helperPath + "/attendance"), Map.of(
                "projectId", secondSite, "attendanceDate", start.toString(), "attendanceType", "HALF_DAY"));

        String ownerAuth = auth;
        createProject();
        long otherWorker = send(post("/api/labourers"), Map.of("name", "Other worker", "wageRate", 800)).get("id").asLong();
        mark("/api/labourers/" + otherWorker, start, "FULL_DAY");
        auth = ownerAuth;

        String report = "/api/reports/site-attendance";
        JsonNode rows = send(get(report).param("month", "2025-02"), null);
        assertEquals(3, rows.size());
        assertEquals(secondSite, rows.get(0).get("projectId").asLong());
        assertEquals(1, rows.get(0).get("attendanceCount").asInt());
        assertEquals(unusedSite, rows.get(1).get("projectId").asLong());
        assertEquals(0, rows.get(1).get("attendanceCount").asInt());
        assertEquals(firstSite, rows.get(2).get("projectId").asLong());
        assertEquals(3, rows.get(2).get("attendanceCount").asInt());
        assertEquals(1, send(get(report).param("month", "2025-03"), null).get(2).get("attendanceCount").asInt());
        mvc.perform(get(report).param("month", "2025-13").header("Authorization", auth))
                .andExpect(status().isBadRequest());
    }

    @Test
    void uploadedDocumentReturnsItsOriginalBytesToOwner() throws Exception {
        byte[] bytes = {1, 2, 3};
        var file = new MockMultipartFile("file", "plan.pdf", "application/pdf", bytes);
        String path = send(multipart("/api/projects/" + project + "/documents/upload").file(file), null)
                .get("filePath").asText();
        mvc.perform(get("/api/files/" + path).header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(content().bytes(bytes));
        mvc.perform(get("/api/files/" + path)).andExpect(status().is4xxClientError());
    }

    @Test
    void invalidQuotationStatusNamesTheFieldAndAllowedValues() throws Exception {
        mvc.perform(put("/api/projects/" + project + "/quotations/1/status")
                        .header("Authorization", auth).contentType("application/json")
                        .content("{\"status\":\"UNKNOWN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("status")))
                .andExpect(jsonPath("$.message", containsString("ACCEPTED")));
    }

    @Test
    void absenceNeedsNoSiteAndDoesNotOverwriteWork() throws Exception {
        long id = send(post("/api/labourers"), Map.of("name", "Worker", "wageRate", 900)).get("id").asLong();
        String worker = "/api/labourers/" + id;
        String date = LocalDate.now().minusDays(1).toString();
        String path = worker + "/attendance";
        var absent = Map.of("attendanceDate", date, "attendanceType", "ABSENT");
        JsonNode first = send(post(path), absent);
        assertEquals(true, first.get("projectId").isNull());
        assertEquals(0, first.get("earnedAmount").asInt());
        JsonNode repeated = send(post(path), Map.of(
                "attendanceDate", date, "attendanceType", "ABSENT", "projectId", project));
        assertEquals(first.get("id"), repeated.get("id"));
        assertEquals(true, repeated.get("projectId").isNull());
        assertEquals(1, send(get(worker + "/settlement"), null).get("totalAbsentDays").asInt());

        mvc.perform(post(path).header("Authorization", auth).contentType("application/json")
                        .content(json.writeValueAsBytes(Map.of("attendanceDate", date, "attendanceType", "HALF_DAY"))))
                .andExpect(status().isBadRequest());

        mark(worker, LocalDate.parse(date), "HALF_DAY");
        mvc.perform(post(path).header("Authorization", auth).contentType("application/json")
                        .content(json.writeValueAsBytes(absent)))
                .andExpect(status().isConflict());
        assertEquals(1, send(get(path), null).size());
        assertEquals(450, send(get(worker + "/settlement"), null).get("totalAttendanceEarnings").asInt());
    }

    @Test
    void datedSettlementIncludesTransactionsThroughTheCutoff() throws Exception {
        long id = send(post("/api/labourers"), Map.of("name", "Worker", "wageRate", 900)).get("id").asLong();
        String worker = "/api/labourers/" + id;
        LocalDate later = LocalDate.now();
        LocalDate cutoff = later.minusDays(1);
        LocalDate earlier = cutoff.minusDays(1);

        mark(worker, earlier, "HALF_DAY");
        send(post(worker + "/attendance"), Map.of("attendanceDate", cutoff, "attendanceType", "PAID_DAY"));
        send(put(worker), Map.of("wageRate", 1000));
        mark(worker, later, "FULL_DAY");

        send(post(worker + "/advances"), Map.of("amount", 100, "advanceDate", earlier));
        send(post(worker + "/advances"), Map.of("amount", 200, "advanceDate", cutoff));
        send(post(worker + "/advances"), Map.of("amount", 400, "advanceDate", later));
        send(post(worker + "/payments"), Map.of("amount", 150, "paymentDate", earlier));
        send(post(worker + "/payments"), Map.of("amount", 250, "paymentDate", cutoff));
        send(post(worker + "/payments"), Map.of("amount", 500, "paymentDate", later));

        String settlement = worker + "/settlement";
        JsonNode historical = send(get(settlement).param("asOf", cutoff.toString()), null);
        assertEquals(cutoff.toString(), historical.get("asOf").asText());
        assertEquals(900, historical.get("wageRate").asInt());
        assertEquals(1, historical.get("totalHalfDays").asInt());
        assertEquals(1, historical.get("totalPaidDays").asInt());
        assertEquals(0, historical.get("totalFullDays").asInt());
        assertEquals(1350, historical.get("totalAttendanceEarnings").asInt());
        assertEquals(300, historical.get("totalAdvances").asInt());
        assertEquals(400, historical.get("totalPayments").asInt());
        assertEquals(650, historical.get("outstandingAmount").asInt());
        assertEquals(750, send(get(settlement), null).get("outstandingAmount").asInt());
        assertEquals(0, send(get(settlement).param("asOf", earlier.minusDays(1).toString()), null)
                .get("outstandingAmount").asInt());

        mvc.perform(get(settlement).param("asOf", "2026-11-31").header("Authorization", auth))
                .andExpect(status().isBadRequest());
    }

    @Test
    void hisabCarriesOnlyTheBalanceAndPostsMissedWagesInTheNextPeriod() throws Exception {
        long id = send(post("/api/labourers"), Map.of("name", "Worker", "wageRate", 900)).get("id").asLong();
        String worker = "/api/labourers/" + id;
        String hisabs = worker + "/hisabs";
        String corrections = worker + "/hisab-corrections";
        LocalDate today = LocalDate.now();
        LocalDate cutoff = today.minusDays(2);
        LocalDate missedDay = cutoff.minusDays(1);
        var attendance = Map.of("attendanceDate", cutoff, "attendanceType", "FULL_DAY", "projectId", project);
        long attendanceId = send(post(worker + "/attendance"), attendance).get("id").asLong();
        long advanceId = send(post(worker + "/advances"), Map.of("amount", 100, "advanceDate", cutoff)).get("id").asLong();

        JsonNode firstPreview = send(get(hisabs + "/preview").param("through", cutoff.toString()), null);
        assertEquals(800, firstPreview.get("settlement").get("outstandingAmount").asInt());
        var firstRequest = Map.of("through", cutoff, "expectedAmountDue", 800, "paidAmount", 600,
                "paymentDate", cutoff.plusDays(1), "paymentMethod", "UPI");
        JsonNode first = send(post(hisabs), firstRequest);
        assertEquals(200, first.get("remainingBalance").asInt());
        assertEquals(cutoff.plusDays(1).toString(), first.get("paymentDate").asText());
        expectConflict(post(hisabs), firstRequest);
        assertEquals(1, send(get(worker + "/payments"), null).size());

        String attendancePath = worker + "/attendance/" + attendanceId;
        expectConflict(put(attendancePath), Map.of("attendanceDate", today, "attendanceType", "ABSENT"));
        expectConflict(delete(attendancePath), null);
        expectConflict(delete(worker + "/advances/" + advanceId), null);
        expectConflict(delete("/api/projects/" + project), null);
        expectConflict(post(worker + "/attendance"), attendance);
        expectConflict(post(worker + "/payments"), Map.of("paymentDate", cutoff, "amount", 15));
        assertEquals(1, send(get(worker + "/attendance"), null).size());

        mark(worker, today, "FULL_DAY");
        send(post(worker + "/advances"), Map.of("amount", 150, "advanceDate", today, "notes", "Missed advance"));
        send(post(worker + "/payments"), Map.of("amount", 50, "paymentDate", today));
        var correction = Map.of("workDate", missedDay, "appliedOn", today, "amount", 900, "reason", "Missed full day");
        JsonNode savedCorrection = send(post(corrections), correction);
        expectConflict(post(corrections), correction);

        JsonNode second = send(get(hisabs + "/preview").param("through", today.toString()), null);
        JsonNode totals = second.get("settlement");
        assertEquals(200, second.get("openingBalance").asInt());
        assertEquals(cutoff.plusDays(1).toString(), second.get("startsOn").asText());
        assertEquals(1, totals.get("totalFullDays").asInt());
        assertEquals(900, totals.get("totalCorrections").asInt());
        assertEquals(150, totals.get("totalAdvances").asInt());
        assertEquals(50, totals.get("totalPayments").asInt());
        assertEquals(1800, totals.get("outstandingAmount").asInt());
        var secondRequest = Map.of("through", today, "previousHisabId", first.get("id").asLong(),
                "expectedAmountDue", 1800, "paidAmount", 1800, "paymentDate", today);
        expectConflict(post(hisabs), Map.of("through", today, "previousHisabId", first.get("id").asLong(),
                "expectedAmountDue", 1750, "paidAmount", 1750, "paymentDate", today));
        assertEquals(2, send(get(worker + "/payments"), null).size());
        JsonNode finalHisab = send(post(hisabs), secondRequest);
        assertEquals(0, finalHisab.get("remainingBalance").asInt());
        assertEquals(0, send(get(worker + "/settlement"), null).get("outstandingAmount").asInt());
        assertEquals(3, send(get(worker + "/payments"), null).size());

        expectConflict(delete(corrections + "/" + savedCorrection.get("id").asLong()), null);
        JsonNode history = send(get(hisabs), null);
        assertEquals(missedDay.toString(), history.get(0).get("corrections").get(0).get("workDate").asText());
        assertEquals(200, history.get(1).get("remainingBalance").asInt());
        assertEquals(0, history.get(1).get("corrections").size());
        assertEquals(2, send(get(worker + "/attendance"), null).size());
        assertEquals(0, send(get(corrections), null).size());
    }

    private void expectConflict(MockHttpServletRequestBuilder request, Map<String, ?> body) throws Exception {
        request.header("Authorization", auth);
        if (body != null) request.contentType("application/json").content(json.writeValueAsBytes(body));
        mvc.perform(request).andExpect(status().isConflict());
    }

    @Test
    void paidDayOffPaysFullWageWithoutChargingASite() throws Exception {
        long id = send(post("/api/labourers"), Map.of("name", "Worker", "wageRate", 900)).get("id").asLong();
        String worker = "/api/labourers/" + id;
        String path = worker + "/attendance";
        String date = LocalDate.now().minusDays(1).toString();
        var paidDay = Map.of("attendanceDate", date, "attendanceType", "PAID_DAY", "notes", "Pooja");
        JsonNode first = send(post(path), paidDay);
        assertEquals("PAID_DAY", first.get("attendanceType").asText());
        assertEquals(true, first.get("projectId").isNull());
        assertEquals(900, first.get("earnedAmount").asInt());
        assertEquals(first.get("id"), send(post(path), paidDay).get("id"));

        var worked = Map.of("attendanceDate", date, "attendanceType", "FULL_DAY", "projectId", project);
        mvc.perform(post(path).header("Authorization", auth).contentType("application/json")
                        .content(json.writeValueAsBytes(worked)))
                .andExpect(status().isConflict());
        assertEquals(1, send(get(path), null).size());

        send(post(worker + "/advances"), Map.of("amount", 200, "advanceDate", date));
        JsonNode settlement = send(get(worker + "/settlement"), null);
        assertEquals(1, settlement.get("totalPaidDays").asInt());
        assertEquals(0, settlement.get("totalFullDays").asInt());
        assertEquals(700, settlement.get("outstandingAmount").asInt());
        String financialSummary = "/api/projects/" + project + "/financial-summary";
        assertEquals(0, send(get(financialSummary), null).get("totalLabourCost").asInt());

        String entry = path + "/" + first.get("id").asLong();
        assertEquals(project, send(put(entry), worked).get("projectId").asLong());
        assertEquals(900, send(get(financialSummary), null).get("totalLabourCost").asInt());
        JsonNode corrected = send(put(entry), paidDay);
        assertEquals(true, corrected.get("projectId").isNull());
        assertEquals("Pooja", corrected.get("notes").asText());
        assertEquals(0, send(get(financialSummary), null).get("totalLabourCost").asInt());
    }

    @Test
    void advanceRequestCanBeRetriedWithoutRecordingCashTwice() throws Exception {
        JsonNode labourer = send(post("/api/labourers"), Map.of("name", "Worker", "wageRate", 900));
        String path = "/api/labourers/" + labourer.get("id").asLong() + "/advances";
        String date = LocalDate.now().toString();
        Map<String, Object> advance = Map.of(
                "amount", 150, "advanceDate", date, "requestId", java.util.UUID.randomUUID());

        JsonNode saved = send(post(path), advance);
        JsonNode retried = send(post(path), advance);
        assertEquals(saved.get("id"), retried.get("id"));
        assertEquals(1, send(get(path), null).size());

        send(post(path), Map.of("amount", 150, "advanceDate", date, "requestId", java.util.UUID.randomUUID()));
        assertEquals(2, send(get(path), null).size());
    }

    @Test
    void advanceCorrectionsAndDeletionUpdateWorkerPortalAndSettlement() throws Exception {
        JsonNode labourer = send(post("/api/labourers"), Map.of("name", "Worker", "wageRate", 900));
        String worker = "/api/labourers/" + labourer.get("id").asLong();
        String date = LocalDate.now().minusDays(1).toString();
        mark(worker, LocalDate.parse(date), "FULL_DAY");
        JsonNode advance = send(post(worker + "/advances"), Map.of(
                "amount", 500, "advanceDate", date, "projectId", project, "notes", "Wrong amount"));
        String advancePath = worker + "/advances/" + advance.get("id").asLong();

        String dateCorrected = LocalDate.now().toString();
        Map<String, Object> correction = Map.of("amount", 150, "advanceDate", dateCorrected, "notes", "Corrected");
        JsonNode updated = send(put(advancePath), correction);
        assertEquals(advance.get("id"), updated.get("id"));
        assertEquals(true, updated.get("projectId").isNull());
        assertEquals(750, send(get(worker + "/settlement"), null).get("outstandingAmount").asInt());

        var credentials = Map.of("email", UUID.randomUUID() + "@example.com", "password", "WorkerPass123!");
        send(post(worker + "/portal-access"), credentials);
        String contractorAuth = auth;
        auth = "Bearer " + send(post("/api/auth/login"), credentials).get("token").asText();

        JsonNode portalAdvances = send(get("/api/portal/labour/advances"), null);
        assertEquals(1, portalAdvances.size());
        assertEquals(150, portalAdvances.get(0).get("amount").asInt());
        assertEquals(dateCorrected, portalAdvances.get(0).get("advanceDate").asText());
        assertEquals("Corrected", portalAdvances.get(0).get("notes").asText());
        assertEquals(750, send(get("/api/portal/labour/settlement"), null).get("outstandingAmount").asInt());
        mvc.perform(put(advancePath).header("Authorization", auth).contentType("application/json")
                        .content(json.writeValueAsBytes(correction)))
                .andExpect(status().is4xxClientError());
        mvc.perform(delete(advancePath).header("Authorization", auth))
                .andExpect(status().is4xxClientError());
        mvc.perform(delete(advancePath).header("Authorization", contractorAuth))
                .andExpect(status().isNoContent());
        assertEquals(0, send(get("/api/portal/labour/advances"), null).size());
        assertEquals(900, send(get("/api/portal/labour/settlement"), null).get("outstandingAmount").asInt());
    }

    @Test
    void attendanceEditsUpdateExistingRecordAndUseRateForCorrectedDate() throws Exception {
        long id = send(post("/api/labourers"), Map.of("name", "Worker", "wageRate", 900)).get("id").asLong();
        String worker = "/api/labourers/" + id;
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        JsonNode original = send(post(worker + "/attendance"), Map.of(
                "projectId", project, "attendanceDate", yesterday.toString(), "attendanceType", "FULL_DAY"));
        String record = worker + "/attendance/" + original.get("id").asLong();
        send(put(worker), Map.of("wageRate", 1000));

        JsonNode halfDay = send(put(record), Map.of(
                "projectId", project, "attendanceDate", yesterday.toString(), "attendanceType", "HALF_DAY"));
        assertEquals(original.get("id"), halfDay.get("id"));
        assertEquals(450, halfDay.get("earnedAmount").asInt());

        mark(worker, today, "FULL_DAY");
        var move = Map.of("projectId", project, "attendanceDate", today.toString(), "attendanceType", "HALF_DAY");
        mvc.perform(put(record).header("Authorization", auth).contentType("application/json")
                        .content(json.writeValueAsBytes(move)))
                .andExpect(status().isConflict());
        assertEquals(1450, send(get(worker + "/settlement"), null).get("totalAttendanceEarnings").asInt());

        JsonNode moved = send(put(record), Map.of(
                "projectId", project, "attendanceDate", today.plusDays(1).toString(), "attendanceType", "HALF_DAY"));
        assertEquals(500, moved.get("earnedAmount").asInt());
        JsonNode absent = send(put(record), Map.of(
                "attendanceDate", today.plusDays(1).toString(), "attendanceType", "ABSENT", "notes", "Corrected"));
        assertEquals(true, absent.get("projectId").isNull());
        assertEquals(0, absent.get("earnedAmount").asInt());
        assertEquals(1000, send(get("/api/projects/" + project + "/financial-summary"), null)
                .get("totalLabourCost").asInt());

        var credentials = Map.of("email", UUID.randomUUID() + "@example.com", "password", "WorkerPass123!");
        send(post(worker + "/portal-access"), credentials);
        String contractorAuth = auth;
        auth = "Bearer " + send(post("/api/auth/login"), credentials).get("token").asText();
        JsonNode history = send(get("/api/portal/labour/attendance"), null);
        assertEquals(2, history.size());
        assertEquals("ABSENT", history.get(0).get("attendanceType").asText());
        assertEquals("Corrected", history.get(0).get("notes").asText());

        String workedDay = worker + "/attendance/" + history.get(1).get("id").asLong();
        mvc.perform(delete(workedDay).header("Authorization", auth)).andExpect(status().is4xxClientError());
        String workerAuth = auth;
        auth = contractorAuth;
        mvc.perform(delete(workedDay).header("Authorization", auth)).andExpect(status().isNoContent());
        assertEquals(0, send(get("/api/projects/" + project + "/financial-summary"), null)
                .get("totalLabourCost").asInt());

        auth = workerAuth;
        assertEquals(1, send(get("/api/portal/labour/attendance"), null).size());
        assertEquals(0, send(get("/api/portal/labour/settlement"), null).get("outstandingAmount").asInt());
    }


    private void mark(String worker, LocalDate day, String type) throws Exception {
        send(post(worker + "/attendance"), Map.of(
                "projectId", project, "attendanceDate", day.toString(), "attendanceType", type));
    }

    private JsonNode send(MockHttpServletRequestBuilder request, Map<String, ?> body) throws Exception {
        if (auth != null) request.header("Authorization", auth);
        if (body != null) request.contentType("application/json").content(json.writeValueAsBytes(body));
        var response = mvc.perform(request).andExpect(status().is2xxSuccessful()).andReturn().getResponse();
        return json.readTree(response.getContentAsByteArray()).get("data");
    }
}
