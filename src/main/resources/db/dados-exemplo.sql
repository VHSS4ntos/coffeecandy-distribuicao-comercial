-- =====================================================================
-- Dados de exemplo (executado apenas quando o banco esta vazio)
-- CPFs e CNPJs ficticios, porem com digitos verificadores validos.
-- As chaves estrangeiras sao obtidas por subconsultas, sem ids fixos.
-- =====================================================================

-- ----------------------------------------------------------- Setores
INSERT INTO setor (nome, descricao) VALUES ('Oeste do Paraná', 'Santa Helena, Medianeira, Toledo, Cascavel e região');
INSERT INTO setor (nome, descricao) VALUES ('Sudoeste do Paraná', 'Pato Branco, Francisco Beltrão e região');
INSERT INTO setor (nome, descricao) VALUES ('Norte do Paraná', 'Londrina, Maringá e região');

-- ---------------------------------------------------- Representantes
INSERT INTO representante (nome, cpf, telefone, email, setor_id, percentual_comissao, data_admissao)
VALUES ('Carlos Eduardo Lima', '90709836481', '(45) 99911-2233', 'carlos.lima@coffeecandy.com.br',
        (SELECT id FROM setor WHERE nome = 'Oeste do Paraná'), 5.00, DATE '2023-03-01');
INSERT INTO representante (nome, cpf, telefone, email, setor_id, percentual_comissao, data_admissao)
VALUES ('Fernanda Souza Ribeiro', '89910440261', '(45) 99822-3344', 'fernanda.ribeiro@coffeecandy.com.br',
        (SELECT id FROM setor WHERE nome = 'Oeste do Paraná'), 4.50, DATE '2024-07-15');
INSERT INTO representante (nome, cpf, telefone, email, setor_id, percentual_comissao, data_admissao)
VALUES ('Ricardo Alves Pereira', '37168330535', '(46) 99733-4455', 'ricardo.pereira@coffeecandy.com.br',
        (SELECT id FROM setor WHERE nome = 'Sudoeste do Paraná'), 6.00, DATE '2022-01-10');
INSERT INTO representante (nome, cpf, telefone, email, setor_id, percentual_comissao, data_admissao)
VALUES ('Juliana Martins Costa', '40560441045', '(43) 99644-5566', 'juliana.costa@coffeecandy.com.br',
        (SELECT id FROM setor WHERE nome = 'Norte do Paraná'), 5.50, DATE '2025-02-03');

-- ---------------------------------------------------------- Clientes
INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro, cidade, uf, cep, setor_id, data_cadastro, observacoes)
VALUES ('Ana Paula Ferreira', '87526238158', '(45) 3268-1010', 'ana.ferreira@email.com', 'Rua Paraná', '120', 'Centro',  -- Roteiro Victor: Ana Paula (CLI-000001) possui pedidos; demonstra inativação em vez de exclusão.
        'Santa Helena', 'PR', '85892000', (SELECT id FROM setor WHERE nome = 'Oeste do Paraná'), DATE '2025-05-10', 'Mercearia no centro');
INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro, cidade, uf, cep, setor_id, data_cadastro, observacoes)
VALUES ('João Batista Moreira', '78617768916', '(45) 3264-2020', 'joao.moreira@email.com', 'Av. Brasília', '845', 'Jardim Irene',
        'Medianeira', 'PR', '85884000', (SELECT id FROM setor WHERE nome = 'Oeste do Paraná'), DATE '2025-06-22', NULL);
INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro, cidade, uf, cep, setor_id, data_cadastro, observacoes)
VALUES ('Mariana Oliveira Santos', '45087183379', '(45) 3252-3030', 'mariana.santos@email.com', 'Rua Barão do Rio Branco', '77', 'Centro',
        'Toledo', 'PR', '85900000', (SELECT id FROM setor WHERE nome = 'Oeste do Paraná'), DATE '2025-08-01', 'Prefere entregas pela manhã');
INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro, cidade, uf, cep, setor_id, data_cadastro, observacoes)
VALUES ('Pedro Henrique Rocha', '15124307650', '(45) 3224-4040', 'pedro.rocha@email.com', 'Rua Souza Naves', '1500', 'Country',
        'Cascavel', 'PR', '85810000', (SELECT id FROM setor WHERE nome = 'Oeste do Paraná'), DATE '2025-09-14', NULL);
INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro, cidade, uf, cep, setor_id, data_cadastro, observacoes)
VALUES ('Luciana Almeida Prado', '44995401512', '(46) 3225-5050', 'luciana.prado@email.com', 'Rua Tamoio', '230', 'Centro',
        'Pato Branco', 'PR', '85501000', (SELECT id FROM setor WHERE nome = 'Sudoeste do Paraná'), DATE '2025-03-18', NULL);
INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro, cidade, uf, cep, setor_id, data_cadastro, observacoes)
VALUES ('Roberto Carlos Nunes', '09421844246', '(46) 3523-6060', 'roberto.nunes@email.com', 'Av. Júlio Assis Cavalheiro', '410', 'Centro',
        'Francisco Beltrão', 'PR', '85601000', (SELECT id FROM setor WHERE nome = 'Sudoeste do Paraná'), DATE '2025-11-02', NULL);
INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro, cidade, uf, cep, setor_id, data_cadastro, observacoes)
VALUES ('Patrícia Gomes Duarte', '16214535458', '(43) 3321-7070', 'patricia.duarte@email.com', 'Rua Sergipe', '980', 'Centro',
        'Londrina', 'PR', '86010000', (SELECT id FROM setor WHERE nome = 'Norte do Paraná'), DATE '2026-01-20', NULL);
INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro, cidade, uf, cep, setor_id, data_cadastro, observacoes)
VALUES ('Gustavo Henrique Silva', '14409585991', '(44) 3262-8080', 'gustavo.silva@email.com', 'Av. Brasil', '3200', 'Zona 01',
        'Maringá', 'PR', '87013000', (SELECT id FROM setor WHERE nome = 'Norte do Paraná'), DATE '2026-02-11', 'Cliente atacadista');

-- Gera o codigo do cliente (CLI-000001, CLI-000002, ...) a partir do id  -- Roteiro Victor: código legível derivado do id técnico.
UPDATE cliente SET codigo = 'CLI-' || LPAD(CAST(id AS VARCHAR), 6, '0') WHERE codigo IS NULL;

-- ------------------------------------------------------- Fornecedores
INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, telefone, email, logradouro, numero, bairro, cidade, uf, cep)
VALUES ('Doces Paraná Indústria de Alimentos Ltda', 'Doces Paraná', '04879698000118', '(45) 3277-1000', 'vendas@docesparana.com.br',
        'Rodovia PR-317', 'km 12', 'Distrito Industrial', 'Toledo', 'PR', '85919899');
INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, telefone, email, logradouro, numero, bairro, cidade, uf, cep)
VALUES ('Café Serra Azul Torrefação Ltda', 'Café Serra Azul', '65754405000160', '(43) 3339-2000', 'comercial@serraazul.com.br',
        'Av. Tiradentes', '5100', 'Jardim Rosicler', 'Londrina', 'PR', '86070545');
INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, telefone, email, logradouro, numero, bairro, cidade, uf, cep)
VALUES ('Laticínios Vale Verde S.A.', 'Vale Verde', '16882907000161', '(45) 3254-3000', 'pedidos@valeverde.com.br',
        'Rua Espírito Santo', '1880', 'Centro', 'Marechal Cândido Rondon', 'PR', '85960000');
INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, telefone, email, logradouro, numero, bairro, cidade, uf, cep)
VALUES ('Biscoitos Colonial Ltda', 'Colonial', '45932069000191', '(49) 3322-4000', 'sac@biscoitoscolonial.com.br',
        'Rua Marechal Bormann', '600', 'Centro', 'Chapecó', 'SC', '89802000');

-- ----------------------------------------------------------- Produtos
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('DP-001', 'Bala de goma sortida 1kg', 18.90, (SELECT id FROM fornecedor WHERE cnpj = '04879698000118'), DATE '2025-04-01', NULL);  -- Roteiro Victor: produto DP-001 usado no exemplo de alteração de preço.
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('DP-002', 'Pirulito de morango cx 50un', 22.50, (SELECT id FROM fornecedor WHERE cnpj = '04879698000118'), DATE '2025-04-01', NULL);
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('DP-003', 'Chocolate ao leite 90g', 6.75, (SELECT id FROM fornecedor WHERE cnpj = '04879698000118'), DATE '2025-06-15', 'Manter em local fresco');
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('CS-001', 'Café torrado e moído 500g', 19.90, (SELECT id FROM fornecedor WHERE cnpj = '65754405000160'), DATE '2025-04-10', 'Preço reajustado em out/2026');
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('CS-002', 'Café em grãos 1kg', 42.00, (SELECT id FROM fornecedor WHERE cnpj = '65754405000160'), DATE '2025-04-10', NULL);
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('CS-003', 'Cappuccino solúvel 200g', 14.30, (SELECT id FROM fornecedor WHERE cnpj = '65754405000160'), DATE '2025-09-05', NULL);
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('VV-001', 'Leite condensado 395g', 7.49, (SELECT id FROM fornecedor WHERE cnpj = '16882907000161'), DATE '2025-05-20', NULL);
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('VV-002', 'Creme de leite 200g', 3.89, (SELECT id FROM fornecedor WHERE cnpj = '16882907000161'), DATE '2025-05-20', NULL);
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('VV-003', 'Doce de leite 400g', 9.20, (SELECT id FROM fornecedor WHERE cnpj = '16882907000161'), DATE '2025-07-02', NULL);
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('BC-001', 'Biscoito amanteigado 400g', 8.60, (SELECT id FROM fornecedor WHERE cnpj = '45932069000191'), DATE '2025-08-12', NULL);
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('BC-002', 'Cookies com gotas de chocolate 200g', 6.10, (SELECT id FROM fornecedor WHERE cnpj = '45932069000191'), DATE '2025-08-12', NULL);
INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes)
VALUES ('BC-003', 'Rosquinha de coco 500g', 7.80, (SELECT id FROM fornecedor WHERE cnpj = '45932069000191'), DATE '2026-01-08', NULL);

-- ------------------------------------------------------------ Pedidos
-- Pedido 1: faturado em setembro (cafe vendido ao preco antigo de R$ 18,90)
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '87526238158'), (SELECT id FROM representante WHERE cpf = '90709836481'),
        DATE '2026-09-08', DATE '2026-09-10', 'FATURADO', 'Entrega pela manhã');
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'DP-001'), 20, 18.90, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'CS-001'), 30, 18.90, 5);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'VV-001'), 48, 7.49, 0);

-- Pedido 2
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '78617768916'), (SELECT id FROM representante WHERE cpf = '89910440261'),
        DATE '2026-09-15', DATE '2026-09-18', 'FATURADO', NULL);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'BC-001'), 40, 8.60, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'DP-003'), 60, 6.75, 3);

-- Pedido 3
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '44995401512'), (SELECT id FROM representante WHERE cpf = '37168330535'),
        DATE '2026-10-02', DATE '2026-10-05', 'FATURADO', NULL);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'CS-002'), 10, 42.00, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'VV-003'), 24, 9.20, 2);

-- Pedido 4
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '16214535458'), (SELECT id FROM representante WHERE cpf = '40560441045'),
        DATE '2026-10-12', DATE '2026-10-14', 'FATURADO', 'Pagamento em 28 dias');
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'CS-001'), 50, 19.90, 8);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'CS-003'), 20, 14.30, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'BC-002'), 36, 6.10, 0);

-- Pedido 5: cancelado
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '45087183379'), (SELECT id FROM representante WHERE cpf = '90709836481'),
        DATE '2026-10-20', NULL, 'CANCELADO', 'Cliente desistiu da compra');
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'DP-002'), 5, 22.50, 0);

-- Pedido 6
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '15124307650'), (SELECT id FROM representante WHERE cpf = '90709836481'),
        DATE '2026-11-04', DATE '2026-11-06', 'FATURADO', NULL);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'VV-002'), 100, 3.89, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'VV-001'), 60, 7.49, 4);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'BC-003'), 30, 7.80, 0);

-- Pedido 7
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '09421844246'), (SELECT id FROM representante WHERE cpf = '37168330535'),
        DATE '2026-11-11', DATE '2026-11-13', 'FATURADO', NULL);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'DP-001'), 15, 18.90, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'BC-001'), 25, 8.60, 5);

-- Pedido 8
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '14409585991'), (SELECT id FROM representante WHERE cpf = '40560441045'),
        DATE '2026-11-19', DATE '2026-11-21', 'FATURADO', NULL);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'CS-002'), 8, 42.00, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'DP-003'), 40, 6.75, 0);

-- Pedido 9: em aberto
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '87526238158'), (SELECT id FROM representante WHERE cpf = '89910440261'),
        DATE '2026-11-28', NULL, 'ABERTO', NULL);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'CS-003'), 12, 14.30, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'VV-003'), 10, 9.20, 0);

-- Pedido 10: em aberto
INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes)
VALUES ((SELECT id FROM cliente WHERE cpf = '44995401512'), (SELECT id FROM representante WHERE cpf = '37168330535'),
        DATE '2026-12-02', NULL, 'ABERTO', 'Aguardando confirmação do cliente');
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'BC-002'), 24, 6.10, 0);
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
VALUES ((SELECT MAX(id) FROM pedido), (SELECT id FROM produto WHERE codigo = 'CS-001'), 20, 19.90, 2);

-- Registra o percentual de comissao vigente nos pedidos ja faturados.
UPDATE pedido
SET percentual_comissao = (
    SELECT r.percentual_comissao FROM representante r WHERE r.id = pedido.representante_id
)
WHERE status = 'FATURADO' AND percentual_comissao IS NULL;
