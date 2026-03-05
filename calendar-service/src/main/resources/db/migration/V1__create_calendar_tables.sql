-- ============================================================
-- Calendar Service - Schema R1
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Ciclos menstruales
CREATE TABLE menstrual_cycles (
    id                        UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    couple_id                 UUID        NOT NULL,
    start_date                DATE        NOT NULL,
    end_date                  DATE,
    approximate_duration_days INTEGER,
    notes                     TEXT,
    created_by                UUID        NOT NULL,
    updated_by                UUID,
    created_at                TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at                TIMESTAMP
);

CREATE INDEX idx_menstrual_cycles_couple_id  ON menstrual_cycles (couple_id);
CREATE INDEX idx_menstrual_cycles_start_date ON menstrual_cycles (couple_id, start_date);

-- Actividades sexuales
CREATE TABLE sexual_activities (
    id            UUID      PRIMARY KEY DEFAULT gen_random_uuid(),
    couple_id     UUID      NOT NULL,
    activity_date DATE      NOT NULL,
    used_condom   BOOLEAN   NOT NULL DEFAULT FALSE,
    took_pill     BOOLEAN   NOT NULL DEFAULT FALSE,
    notes         TEXT,
    created_by    UUID      NOT NULL,
    updated_by    UUID,
    created_at    TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP
);

CREATE INDEX idx_sexual_activities_couple_id ON sexual_activities (couple_id);
CREATE INDEX idx_sexual_activities_date      ON sexual_activities (couple_id, activity_date);
