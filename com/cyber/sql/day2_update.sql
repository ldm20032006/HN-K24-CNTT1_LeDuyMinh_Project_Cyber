USE cyber_game;

ALTER TABLE foods
ADD COLUMN IF NOT EXISTS type VARCHAR(20) DEFAULT 'FOOD' AFTER name;

UPDATE foods
SET type = CASE
    WHEN LOWER(name) IN ('coca cola', 'pepsi', 'sprite', 'water', 'red bull', 'sting') THEN 'DRINK'
    ELSE 'FOOD'
END
WHERE type IS NULL OR type = '';

UPDATE users
SET role = UPPER(role)
WHERE role IS NOT NULL;

UPDATE pcs
SET area = UPPER(area),
    status = UPPER(status)
WHERE area IS NOT NULL OR status IS NOT NULL;
