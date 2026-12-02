-- Rode no MySQL Workbench. Troque "academia" pelo nome do SEU banco, se for outro.
CREATE DATABASE IF NOT EXISTS academia;
USE academia;

-- As 5 tabelas do modelo (CREATE IF NOT EXISTS: se já existirem, nada muda)
CREATE TABLE IF NOT EXISTS aluno (
    matricula INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    data_nascimento DATE,
    telefone VARCHAR(20)
) AUTO_INCREMENT = 1001;

CREATE TABLE IF NOT EXISTS modalidade (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(60) NOT NULL,
    valor_mensal DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS instrutor (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    especializacao VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS aluno_modalidade (
    matricula INT NOT NULL,
    codigo_modalidade INT NOT NULL,
    PRIMARY KEY (matricula, codigo_modalidade),
    FOREIGN KEY (matricula) REFERENCES aluno(matricula),
    FOREIGN KEY (codigo_modalidade) REFERENCES modalidade(codigo)
);

CREATE TABLE IF NOT EXISTS instrutor_modalidade (
    codigo_instrutor INT NOT NULL,
    codigo_modalidade INT NOT NULL,
    PRIMARY KEY (codigo_instrutor, codigo_modalidade),
    FOREIGN KEY (codigo_instrutor) REFERENCES instrutor(codigo),
    FOREIGN KEY (codigo_modalidade) REFERENCES modalidade(codigo)
);

-- Se as SUAS tabelas já existiam SEM AUTO_INCREMENT, rode estes comandos:
-- ALTER TABLE aluno MODIFY matricula INT NOT NULL AUTO_INCREMENT;
-- ALTER TABLE instrutor MODIFY codigo INT NOT NULL AUTO_INCREMENT;
-- ALTER TABLE modalidade MODIFY codigo INT NOT NULL AUTO_INCREMENT;

-- Tabela nova, necessária para a tela de login
CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha CHAR(64) NOT NULL
);
INSERT IGNORE INTO usuario (login, senha) VALUES ('admin', SHA2('admin123', 256));
