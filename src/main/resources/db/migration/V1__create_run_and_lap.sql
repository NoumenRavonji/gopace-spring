CREATE TABLE run (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    started_at TIMESTAMPTZ NOT NULL,
    distance_m NUMERIC (10, 2) NOT NULL,
    duration_s INTEGER NOT NULL,
    elevation_gain_m INTEGER,
    avg_hr SMALLINT,
    source VARCHAR(20) NOT NULL, -- e.g FILE, HUAWEI
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE lap(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    run_id BIGINT NOT NULL,
    lap_index INTEGER NOT NULL, -- 1,2,3
    distance_m NUMERIC(10,2) NOT NULL,
    duration_s INTEGER NOT NULL,
    avg_hr SMALLINT,
    CONSTRAINT fk_lap_run
        FOREIGN KEY (run_id)
        REFERENCES run(id) ON DELETE CASCADE,
    CONSTRAINT uq_run_lap_index UNIQUE(run_id, lap_index)
);
