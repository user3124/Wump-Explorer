DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS resources;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    login VARCHAR(20) PRIMARY KEY,
    hash  VARCHAR(64) NOT NULL,
    salt  VARCHAR(64) NOT NULL
);

CREATE TABLE resources (
    path       VARCHAR(100) PRIMARY KEY,
    max_volume INT NOT NULL
);

CREATE TABLE permissions (
    login    VARCHAR(20) NOT NULL,
    resource VARCHAR(100) NOT NULL,
    action   VARCHAR(10) NOT NULL,
    PRIMARY KEY (login, resource, action),
    FOREIGN KEY (login) REFERENCES users(login),
    FOREIGN KEY (resource) REFERENCES resources(path)
);

INSERT INTO users (login, hash, salt) VALUES
('alice', '077317626a29b193cf722eb4ac84e22ccd50a69e2d88072c1f3b33b154cfc9b8', 'salt1'),
('bob',   'e1f114c42c6a926c821b0f8ffe49b38f6b28f29dd2574869cd72455cb6253ab5', 'salt2'),
('aboba', '37ef143ac81c06d76b9ebf52d70bda466402af15cad6af6739df7b65aab3ca88', 'salt3');

INSERT INTO resources (path, max_volume) VALUES
('A', 100),
('A.B', 50),
('A.B.C', 10),
('X.Y', 1000);

INSERT INTO permissions (login, resource, action) VALUES
('alice', 'A', 'READ'),
('bob',   'A.B', 'WRITE'),
('aboba', 'A', 'READ');