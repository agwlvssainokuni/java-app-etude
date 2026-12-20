-- 業務日付（managed 方式のカレンダーの業務日付）
CREATE TABLE business_date (
    calendar_id   varchar(64)  PRIMARY KEY,
    business_date date         NOT NULL,
    updated_at    timestamptz  NOT NULL,
    updated_by    varchar(128) NOT NULL
);

COMMENT ON TABLE business_date IS '業務日付';
COMMENT ON COLUMN business_date.calendar_id IS 'カレンダーの ID';
COMMENT ON COLUMN business_date.business_date IS '業務日付';
COMMENT ON COLUMN business_date.updated_at IS '更新日時';
COMMENT ON COLUMN business_date.updated_by IS '更新者';

-- 標準カレンダー（etude）の業務日付の初期値は、マイグレーションを実行した日（日本時間）
INSERT INTO business_date (calendar_id, business_date, updated_at, updated_by)
VALUES ('etude', (now() AT TIME ZONE 'Asia/Tokyo')::date, now(), 'flyway');
