
CREATE TABLE file_metadata (
    id UUID NOT NULL,
    product_id BIGINT NOT NULL,
    original_filename TEXT NOT NULL,
    content_type VARCHAR(150) NOT NULL,
    file_size BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_file_metadata
        PRIMARY KEY (id),

    CONSTRAINT fk_file_metadata_products
        FOREIGN KEY (product_id)
        REFERENCES products (id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_file_metadata_size
        CHECK (file_size > 0)
);

-- Membuat index untuk pencarian attachment
-- berdasarkan product_id dan pemeriksaan relasi database.
CREATE INDEX idx_file_metadata_product_id
    ON file_metadata (product_id);