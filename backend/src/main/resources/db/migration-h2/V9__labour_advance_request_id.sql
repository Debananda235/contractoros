ALTER TABLE labour_advances ADD COLUMN request_id VARCHAR(36);
CREATE UNIQUE INDEX uq_labour_advance_request ON labour_advances (labourer_id, request_id);
