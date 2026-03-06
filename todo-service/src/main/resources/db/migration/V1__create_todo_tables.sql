-- ============================================================
-- Todo Service - Schema R2
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Tareas por hacer (todo list)
CREATE TABLE todo_items (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    couple_id       UUID        NOT NULL,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN ('PENDING', 'DONE')),
    estimated_date  DATE,
    created_by      UUID        NOT NULL,
    updated_by      UUID,
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE INDEX idx_todo_items_couple_id ON todo_items (couple_id);
CREATE INDEX idx_todo_items_status    ON todo_items (couple_id, status);

-- Imágenes adjuntas a tareas
CREATE TABLE todo_images (
    id                UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    todo_id           UUID        NOT NULL REFERENCES todo_items(id) ON DELETE CASCADE,
    file_path         VARCHAR(500) NOT NULL,
    original_filename VARCHAR(255),
    content_type      VARCHAR(100),
    file_size         BIGINT,
    uploaded_by       UUID        NOT NULL,
    uploaded_at       TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_todo_images_todo_id ON todo_images (todo_id);
