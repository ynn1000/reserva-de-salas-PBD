-- Tabela de Usuários (Professores, Técnicos e Alunos)
CREATE TABLE Usuario (
    id_usuario SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    matricula_siape VARCHAR(20) UNIQUE NOT NULL,
    tipo_usuario VARCHAR(20) NOT NULL CHECK (tipo_usuario IN ('Professor', 'Aluno', 'Tecnico'))
);

-- Tabela de Espaços (Salas, Laboratórios, Auditórios)
CREATE TABLE Espaco (
    id_espaco SERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    tipo_espaco VARCHAR(30) NOT NULL CHECK (tipo_espaco IN ('Sala de Aula', 'Laboratorio', 'Auditorio')),
    capacidade INTEGER NOT NULL CHECK (capacidade > 0),
    bloco VARCHAR(30) NOT NULL
);

-- Tabela de Equipamentos Fixos vinculados diretamente a cada Espaço
CREATE TABLE Equipamento (
    id_equipamento SERIAL PRIMARY KEY,
    nome VARCHAR(60) NOT NULL,
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    id_espaco INTEGER NOT NULL REFERENCES Espaco(id_espaco) ON DELETE CASCADE
);

-- Tabela de Blocos de Horários fixos para evitar conflitos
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

-- Tabela de Reservas (suporta reservas de Disciplina e Pontuais)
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
    
    -- Impede duas reservas no mesmo espaço, mesma data e mesmo horário
    CONSTRAINT uq_reserva_horario UNIQUE (id_espaco, data_reserva, id_horario),
    
    -- Garante coerência entre tipo_reserva e id_disciplina
    CONSTRAINT chk_tipo_disciplina CHECK (
        (tipo_reserva = 'Disciplina' AND id_disciplina IS NOT NULL) OR
        (tipo_reserva = 'Pontual' AND id_disciplina IS NULL)
    )
);

-- Usuários
INSERT INTO Usuario (nome, email, matricula_siape, tipo_usuario) VALUES
('Ana Silva', 'ana.silva@universidade.edu.br', '1045892', 'Professor'),
('Carlos Mendes', 'carlos.mendes@universidade.edu.br', '2098341', 'Tecnico'),
('Mariana Costa', 'mariana.costa@universidade.edu.br', '202410055', 'Aluno');

-- Espaços
INSERT INTO Espaco (nome, tipo_espaco, capacidade, bloco) VALUES
('Lab 01', 'Laboratorio', 30, 'Bloco A'),
('Sala 204', 'Sala de Aula', 45, 'Bloco B'),
('Auditorio Central', 'Auditorio', 120, 'Bloco C');

-- Equipamentos Fixos por Espaço
INSERT INTO Equipamento (nome, quantidade, id_espaco) VALUES
('Computador Desktop', 30, 1),
('Projetor Multimídia', 1, 1),
('Quadro Branco', 1, 2),
('Projetor Multimídia', 1, 2),
('Sistema de Som', 1, 3);

-- Grade de Horários
INSERT INTO Horario (turno, hora_inicio, hora_fim) VALUES
('Manha', '08:00', '09:40'),
('Manha', '10:00', '11:40'),
('Tarde', '13:30', '15:10'),
('Noite', '19:00', '20:40');

-- Disciplinas
INSERT INTO Disciplina (codigo, nome, semestre) VALUES
('CMP101', 'Projeto de Banco de Dados', '2026/2'),
('CMP205', 'Algoritmos e Estruturas de Dados', '2026/2');

-- Reservas (1 de Disciplina e 1 Pontual)
INSERT INTO Reserva (data_reserva, tipo_reserva, finalidade, status, id_usuario, id_espaco, id_horario, id_disciplina) VALUES
('2026-11-25', 'Disciplina', 'Aula prática de SQL', 'Confirmada', 1, 1, 1, 1),
('2026-11-26', 'Pontual', 'Palestra de Segurança da Informação', 'Confirmada', 2, 3, 3, NULL);

-- 1. Listar todas as reservas detalhadas (com usuário, espaço, horário e disciplina)
SELECT 
    r.data_reserva,
    h.turno,
    h.hora_inicio,
    h.hora_fim,
    e.nome AS espaco,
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

-- 2. Consultar quais equipamentos fixos existem em cada espaço
SELECT 
    e.nome AS espaco,
    e.bloco,
    eq.nome AS equipamento,
    eq.quantidade
FROM Espaco e
JOIN Equipamento eq ON e.id_espaco = eq.id_espaco
ORDER BY e.nome;

-- 3. Ver horários LIVRES de um espaço específico numa data (ex: Lab 01 em 25/11/2026)
SELECT h.turno, h.hora_inicio, h.hora_fim
FROM Horario h
WHERE h.id_horario NOT IN (
    SELECT r.id_horario
    FROM Reserva r
    WHERE r.id_espaco = 1 
      AND r.data_reserva = '2026-11-25'
      AND r.status <> 'Cancelada'
);