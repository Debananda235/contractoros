ALTER TABLE labour_attendance ALTER COLUMN project_id DROP NOT NULL;
ALTER TABLE labour_attendance ADD CONSTRAINT chk_attendance_site
    CHECK (project_id IS NOT NULL OR attendance_type = 'ABSENT');
