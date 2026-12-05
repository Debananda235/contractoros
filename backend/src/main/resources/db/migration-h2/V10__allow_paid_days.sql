ALTER TABLE labour_attendance DROP CONSTRAINT chk_attendance_site;
ALTER TABLE labour_attendance ADD CONSTRAINT chk_attendance_site
    CHECK (
        (attendance_type = 'PAID_DAY' AND project_id IS NULL)
        OR (attendance_type <> 'PAID_DAY' AND (project_id IS NOT NULL OR attendance_type = 'ABSENT'))
    );
