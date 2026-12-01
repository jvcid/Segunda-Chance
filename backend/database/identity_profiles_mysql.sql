-- Execute uma vez no MySQL/TiDB da etapa atual ANTES de iniciar o backend.
-- Os IDs comerciais são gerados pelo banco e expostos como B-000001/S-000001.
-- Não altera a tabela users nem as credenciais existentes.
CREATE TABLE IF NOT EXISTS buyer_profiles (
    buyer_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    PRIMARY KEY (buyer_id),
    CONSTRAINT uk_buyer_profiles_user UNIQUE (user_id),
    CONSTRAINT fk_buyer_profiles_users FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS seller_profiles (
    seller_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    store_name VARCHAR(100) NOT NULL,
    PRIMARY KEY (seller_id),
    CONSTRAINT uk_seller_profiles_user UNIQUE (user_id),
    CONSTRAINT fk_seller_profiles_users FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE RESTRICT
);

-- Migração opcional para usuários existentes (idempotente):
INSERT INTO buyer_profiles (user_id)
SELECT u.user_id FROM users u
WHERE NOT EXISTS (
    SELECT 1 FROM buyer_profiles b WHERE b.user_id = u.user_id
);
