CREATE TABLE labour_wage_rates (
    labourer_id BIGINT NOT NULL REFERENCES labourers(id) ON DELETE CASCADE,
    effective_date DATE NOT NULL,
    daily_rate NUMERIC(12, 2) NOT NULL,
    PRIMARY KEY (labourer_id, effective_date)
);

-- Earlier versions kept only the current rate. Preserve the pre-migration balances.
INSERT INTO labour_wage_rates (labourer_id, effective_date, daily_rate)
SELECT id, DATE '0001-01-01', wage_rate FROM labourers;

ALTER TABLE labour_attendance ADD COLUMN daily_rate NUMERIC(12, 2);
UPDATE labour_attendance
SET daily_rate = (SELECT wage_rate FROM labourers WHERE id = labour_attendance.labourer_id);
ALTER TABLE labour_attendance ALTER COLUMN daily_rate SET NOT NULL;
