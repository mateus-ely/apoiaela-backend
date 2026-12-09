ALTER TABLE offer_versions
    ALTER COLUMN city DROP NOT NULL;

ALTER TABLE offer_versions
    ALTER COLUMN state DROP NOT NULL;

ALTER TABLE offer_versions
    ADD CONSTRAINT chk_offer_versions_location
    CHECK (modality = 'REMOTE' OR (city IS NOT NULL AND state IS NOT NULL));
