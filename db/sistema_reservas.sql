-- ============================================================================
-- PROJETO DE BANCO DE DADOS: CONTROLE DE RESERVAS DE SALAS E LABORATÓRIOS
-- SGBD: PostgreSQL
-- ============================================================================

-- ============================================================================
-- 1. LIMPEZA INICIAL (Permite executar o script completo do zero sem erros)
-- ============================================================================
DROP VIEW IF EXISTS vw_agenda_reservas CASCADE;
DROP TABLE IF EXISTS Reserva, Disciplina, Horario, Equipamento, Espaco, Usuario CASCADE;
DROP FUNCTION IF EXISTS fn_verificar_perfil_reserva() CASCADE;


-- ============================================================================
-- 2. CRIAÇÃO DAS TABELAS (DDL)
-- ============================================================================

-- Tabela de Usuários (Professores, Técnicos e Alunos)
CREATE TABLE Usuario (
    id_usuario SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    matricula_siape VARCHAR(20) UNIQUE NOT NULL,
    tipo_usuario VARCHAR(20) NOT NULL CHECK (tipo_usuario IN ('Professor', 'Aluno', 'Tecnico'))
);

-- Tabela de Espaços (Salas de Aula, Laboratórios e Auditórios em 4 andares)
CREATE TABLE Espaco (
    id_espaco SERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    tipo_espaco VARCHAR(30) NOT NULL CHECK (tipo_espaco IN ('Sala de Aula', 'Laboratorio', 'Auditorio')),
    capacidade INTEGER NOT NULL CHECK (capacidade > 0),
    bloco VARCHAR(30) NOT NULL,
    andar INTEGER NOT NULL CHECK (andar BETWEEN 1 AND 4)
);

-- Tabela de Equipamentos Fixos vinculados diretamente a cada Espaço (RN01)
CREATE TABLE Equipamento (
    id_equipamento SERIAL PRIMARY KEY,
    nome VARCHAR(60) NOT NULL,
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    id_espaco INTEGER NOT NULL REFERENCES Espaco(id_espaco) ON DELETE CASCADE
);

-- Tabela de Blocos de Horários Fixos (RF03)
CREATE TABLE Horario (
    id_horario SERIAL PRIMARY KEY,
    turno VARCHAR(15) NOT NULL CHECK (turno IN ('Manha', 'Tarde', 'Noite')),
    hora_inicio TIME NOT NULL,
    hora_fim TIME NOT NULL,
    CHECK (hora_fim > hora_inicio)
);

-- Tabela de Disciplinas
CREATE TABLE Disciplina (
    id_disciplina SERIAL PRIMARY KEY,
    codigo VARCHAR(20) UNIQUE NOT NULL,
    nome VARCHAR(100) NOT NULL,
    semestre VARCHAR(10) NOT NULL
);

-- Tabela de Reservas (Suporta reservas de Disciplina e Pontuais)
CREATE TABLE Reserva (
    id_reserva SERIAL PRIMARY KEY,
    data_reserva DATE NOT NULL,
    tipo_reserva VARCHAR(20) NOT NULL CHECK (tipo_reserva IN ('Disciplina', 'Pontual')),
    finalidade VARCHAR(200),
    status VARCHAR(20) NOT NULL DEFAULT 'Confirmada' CHECK (status IN ('Pendente', 'Confirmada', 'Cancelada')),
    id_usuario INTEGER NOT NULL REFERENCES Usuario(id_usuario),
    id_espaco INTEGER NOT NULL REFERENCES Espaco(id_espaco),
    id_horario INTEGER NOT NULL REFERENCES Horario(id_horario),
    id_disciplina INTEGER REFERENCES Disciplina(id_disciplina),

    -- RN03: Garante coerência entre tipo_reserva e id_disciplina
    CONSTRAINT chk_tipo_disciplina CHECK (
        (tipo_reserva = 'Disciplina' AND id_disciplina IS NOT NULL) OR
        (tipo_reserva = 'Pontual' AND id_disciplina IS NULL)
    )
);

-- RN02 + RF07: Índice único parcial que impede choque de horários apenas entre reservas ativas
-- (Se uma reserva for marcada como 'Cancelada', o horário fica automaticamente liberado)
CREATE UNIQUE INDEX uq_reserva_horario_ativa
ON Reserva (id_espaco, data_reserva, id_horario)
WHERE status <> 'Cancelada';


-- ============================================================================
-- 3. TRIGGER DE REGRA DE NEGÓCIO (RN04: Bloqueia reservas feitas por Alunos)
-- ============================================================================
CREATE OR REPLACE FUNCTION fn_verificar_perfil_reserva()
RETURNS TRIGGER AS $$
DECLARE
    v_tipo_usuario VARCHAR(20);
BEGIN
    SELECT tipo_usuario INTO v_tipo_usuario
    FROM Usuario
    WHERE id_usuario = NEW.id_usuario;

    IF v_tipo_usuario = 'Aluno' THEN
        RAISE EXCEPTION 'Acesso negado (RN04): Usuários com perfil Aluno não podem realizar reservas.';
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_verificar_perfil_reserva
BEFORE INSERT OR UPDATE ON Reserva
FOR EACH ROW
EXECUTE FUNCTION fn_verificar_perfil_reserva();


-- ============================================================================
-- 4. INSERÇÃO DE DADOS DE TESTE (DML - INSERT)
-- ============================================================================

-- Usuários
INSERT INTO Usuario (nome, email, matricula_siape, tipo_usuario) VALUES
('Ana Silva', 'ana.silva@ufpel.edu.br', '1045892', 'Professor'),
('Carlos Mendes', 'carlos.mendes@ufpel.edu.br', '2098341', 'Tecnico'),
('Mariana Costa', 'mariana.costa@ufpel.edu.br', '202410055', 'Aluno'),
('Roberto Lima', 'roberto.lima@ufpel.edu.br', '1059920', 'Professor');

-- Espaços (4 andares: 1xx = 1º andar, 2xx = 2º andar, 3xx = Labs 3º andar, 4xx = Auditórios 4º andar)
INSERT INTO Espaco (nome, tipo_espaco, capacidade, bloco, andar) VALUES
('Sala 104', 'Sala de Aula', 40, 'Bloco A', 1),
('Sala 204', 'Sala de Aula', 45, 'Bloco B', 2),
('Lab 301', 'Laboratorio', 30, 'Bloco A', 3),
('Lab 302', 'Laboratorio', 30, 'Bloco A', 3),
('Auditorio 401', 'Auditorio', 100, 'Bloco A', 4),
('Auditorio 402', 'Auditorio', 120, 'Bloco B', 4);

-- Equipamentos Fixos por Espaço (Apenas Projetores, Computadores e Quadro Branco)
INSERT INTO Equipamento (nome, quantidade, id_espaco) VALUES
('Quadro Branco', 1, 1),
('Projetor Multimídia', 1, 1),
('Quadro Branco', 1, 2),
('Projetor Multimídia', 1, 2),
('Computador Desktop', 30, 3),
('Projetor Multimídia', 1, 3),
('Quadro Branco', 1, 3),
('Computador Desktop', 30, 4),
('Projetor Multimídia', 1, 4),
('Quadro Branco', 1, 4),
('Projetor Multimídia', 1, 5),
('Computador Desktop', 1, 5),
('Projetor Multimídia', 1, 6),
('Computador Desktop', 1, 6);

-- Grade de Horários Fixos
INSERT INTO Horario (turno, hora_inicio, hora_fim) VALUES
('Manha', '08:00', '09:40'),
('Manha', '10:00', '11:40'),
('Tarde', '13:30', '15:10'),
('Noite', '19:00', '20:40');

-- Disciplinas
INSERT INTO Disciplina (codigo, nome, semestre) VALUES
('CMP101', 'Projeto de Banco de Dados', '2026/2'),
('CMP205', 'Algoritmos e Estruturas de Dados', '2026/2');

-- Reservas (Disciplina e Pontual)
-- IDs de Espaço: 1=Sala 104 | 2=Sala 204 | 3=Lab 301 | 4=Lab 302 | 5=Auditorio 401 | 6=Auditorio 402
INSERT INTO Reserva (data_reserva, tipo_reserva, finalidade, status, id_usuario, id_espaco, id_horario, id_disciplina) VALUES
('2026-11-25', 'Disciplina', 'Aula prática de SQL', 'Confirmada', 1, 3, 1, 1),
('2026-11-25', 'Disciplina', 'Aula de árvores binárias', 'Confirmada', 4, 2, 2, 2),
('2026-11-26', 'Pontual', 'Palestra de Segurança da Informação', 'Confirmada', 2, 5, 3, NULL),
('2026-11-27', 'Pontual', 'Reunião de colegiado (teste de cancelamento)', 'Confirmada', 1, 1, 4, NULL),
('2026-11-28', 'Pontual', 'Reserva temporária para teste de exclusão', 'Pendente', 2, 4, 4, NULL);


-- ============================================================================
-- 5. MANIPULAÇÃO DE DADOS (UPDATE e DELETE)
-- ============================================================================

-- Exemplo 1 (UPDATE - RF07): Cancelar a reserva 4 (libera o horário na Sala 104 automaticamente)
UPDATE Reserva
SET status = 'Cancelada'
WHERE id_reserva = 4;

-- Exemplo 2 (INSERT após cancelamento): Novo agendamento no mesmo espaço, data e horário da reserva cancelada
INSERT INTO Reserva (data_reserva, tipo_reserva, finalidade, status, id_usuario, id_espaco, id_horario, id_disciplina)
VALUES ('2026-11-27', 'Pontual', 'Oficina de Git e GitHub', 'Confirmada', 4, 1, 4, NULL);

-- Exemplo 3 (UPDATE): Atualizar a quantidade de computadores no Lab 301 após manutenção
UPDATE Equipamento
SET quantidade = 32
WHERE nome = 'Computador Desktop' AND id_espaco = 3;

-- Exemplo 4 (DELETE): Remover a reserva temporária de teste (id_reserva = 5)
DELETE FROM Reserva
WHERE id_reserva = 5;


-- ============================================================================
-- 6. VIEW (VISÃO DA AGENDA COMPLETA)
-- ============================================================================
CREATE VIEW vw_agenda_reservas AS
SELECT 
    r.id_reserva,
    r.data_reserva,
    h.turno,
    h.hora_inicio,
    h.hora_fim,
    e.nome AS espaco,
    e.bloco,
    e.andar,
    u.nome AS responsavel,
    u.tipo_usuario,
    r.tipo_reserva,
    COALESCE(d.nome, 'Uso Pontual') AS disciplina,
    r.finalidade,
    r.status
FROM Reserva r
JOIN Usuario u ON r.id_usuario = u.id_usuario
JOIN Espaco e ON r.id_espaco = e.id_espaco
JOIN Horario h ON r.id_horario = h.id_horario
LEFT JOIN Disciplina d ON r.id_disciplina = d.id_disciplina
ORDER BY r.data_reserva, h.hora_inicio;


-- ============================================================================
-- 7. CONSULTAS DE VERIFICAÇÃO (6 consultas SELECT, sendo 4+ com JOIN)
-- Selecione uma consulta por vez e aperte F5
-- ============================================================================

-- Consulta 1: Agenda completa usando a VIEW
SELECT * FROM vw_agenda_reservas;

-- Consulta 2 (JOIN): Equipamentos fixos disponíveis em cada espaço
SELECT 
    e.nome AS espaco,
    e.bloco,
    e.andar,
    eq.nome AS equipamento,
    eq.quantidade
FROM Espaco e
JOIN Equipamento eq ON e.id_espaco = eq.id_espaco
ORDER BY e.andar, e.nome;

-- Consulta 3 (Subconsulta): Horários LIVRES do Lab 301 (id_espaco = 3) no dia 25/11/2026 (RF06)
SELECT h.turno, h.hora_inicio, h.hora_fim
FROM Horario h
WHERE h.id_horario NOT IN (
    SELECT r.id_horario
    FROM Reserva r
    WHERE r.id_espaco = 3 
      AND r.data_reserva = '2026-11-25'
      AND r.status <> 'Cancelada'
);

-- Consulta 4 (LEFT JOIN + GROUP BY): Total de reservas ativas por espaço
SELECT 
    e.nome AS espaco,
    e.andar,
    e.tipo_espaco,
    COUNT(r.id_reserva) AS total_reservas_ativas
FROM Espaco e
LEFT JOIN Reserva r ON e.id_espaco = r.id_espaco AND r.status <> 'Cancelada'
GROUP BY e.id_espaco, e.nome, e.andar, e.tipo_espaco
ORDER BY total_reservas_ativas DESC;

-- Consulta 5 (JOIN múltiplo): Reservas vinculadas a disciplinas com professor, espaço e horário
SELECT 
    d.codigo AS codigo_disciplina,
    d.nome AS disciplina,
    u.nome AS professor,
    e.nome AS espaco,
    e.andar,
    r.data_reserva,
    h.hora_inicio,
    h.hora_fim
FROM Reserva r
JOIN Disciplina d ON r.id_disciplina = d.id_disciplina
JOIN Usuario u ON r.id_usuario = u.id_usuario
JOIN Espaco e ON r.id_espaco = e.id_espaco
JOIN Horario h ON r.id_horario = h.id_horario
WHERE r.status <> 'Cancelada'
ORDER BY r.data_reserva, h.hora_inicio;

-- Consulta 6 (JOIN + Filtro): Espaços equipados com Computador Desktop ordenados por quantidade
SELECT 
    e.nome AS espaco,
    e.tipo_espaco,
    e.bloco,
    e.andar,
    e.capacidade,
    eq.quantidade AS qtd_computadores
FROM Espaco e
JOIN Equipamento eq ON e.id_espaco = eq.id_espaco
WHERE eq.nome = 'Computador Desktop'
ORDER BY eq.quantidade DESC, e.nome;


-- ============================================================================
-- 8. TESTES DE BLOQUEIO PARA APRESENTAÇÃO (Comentados para não parar o script)
-- Para testar ao vivo, selecione apenas o comando INSERT (sem os '--') e aperte F5
-- ============================================================================

-- TESTE A (RN02 - Deve dar ERRO de chave única: Lab 301 já ocupado em 25/11 às 08:00):
-- INSERT INTO Reserva (data_reserva, tipo_reserva, finalidade, status, id_usuario, id_espaco, id_horario, id_disciplina)
-- VALUES ('2026-11-25', 'Pontual', 'Reunião extra', 'Confirmada', 2, 3, 1, NULL);

-- TESTE B (RN04 - Deve dar ERRO da Trigger: id_usuario = 3 é Aluno):
-- INSERT INTO Reserva (data_reserva, tipo_reserva, finalidade, status, id_usuario, id_espaco, id_horario, id_disciplina)
-- VALUES ('2026-11-29', 'Pontual', 'Grupo de estudos', 'Confirmada', 3, 3, 2, NULL);