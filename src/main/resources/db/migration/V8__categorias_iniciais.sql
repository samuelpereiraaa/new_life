INSERT INTO categoria (nome)
SELECT padrao.nome
FROM (VALUES ('Plano de negócios'), ('Apresentação'), ('Contrato'), ('Financeiro'), ('Outros')) AS padrao(nome)
WHERE NOT EXISTS (
    SELECT 1 FROM categoria existente WHERE LOWER(TRIM(existente.nome)) = LOWER(padrao.nome)
);
