-- Run once on existing MoneyArt schemas. Fresh schemas get the same indexes
-- from ddl_moneyart.sql; do not run this migration against those schemas.
ALTER TABLE utente
    ADD INDEX idx_utente_id_seguito (id_seguito);

ALTER TABLE asta
    ADD INDEX idx_asta_stato_id (stato, id),
    ADD INDEX idx_asta_stato_datafine_id (stato, data_fine, id);

ALTER TABLE partecipazione
    ADD INDEX idx_partecipazione_asta_offerta_id (id_asta, offerta, id),
    ADD INDEX idx_partecipazione_utente_asta (id_utente, id_asta);
