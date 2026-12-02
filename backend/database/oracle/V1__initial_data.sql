-- Segunda Chance
-- Dados iniciais para Oracle Database 19c
-- Executar no esquema SEGUNDACHANCE_APP
-- Requer a estrutura das tabelas previamente criada

MERGE INTO roles r
USING (SELECT 'USER' nome FROM dual) s
ON (r.nome = s.nome)
WHEN NOT MATCHED THEN
    INSERT (nome) VALUES (s.nome);

MERGE INTO roles r
USING (SELECT 'ADMIN' nome FROM dual) s
ON (r.nome = s.nome)
WHEN NOT MATCHED THEN
    INSERT (nome) VALUES (s.nome);

MERGE INTO category c
USING (SELECT 'Eletrônicos' name FROM dual) s
ON (c.name = s.name)
WHEN NOT MATCHED THEN
    INSERT (name) VALUES (s.name);

MERGE INTO category c
USING (SELECT 'Livros' name FROM dual) s
ON (c.name = s.name)
WHEN NOT MATCHED THEN
    INSERT (name) VALUES (s.name);

MERGE INTO category c
USING (SELECT 'Computação' name FROM dual) s
ON (c.name = s.name)
WHEN NOT MATCHED THEN
    INSERT (name) VALUES (s.name);

COMMIT;