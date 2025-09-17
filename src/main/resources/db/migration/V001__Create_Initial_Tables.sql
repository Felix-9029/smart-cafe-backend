CREATE TABLE users (
    id         BIGSERIAL    NOT NULL,
    first_name VARCHAR(50)  NOT NULL,
    last_name  VARCHAR(50)  NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
);

CREATE TABLE user_roles (
    user_id_fk BIGINT       NOT NULL,
    role       VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id_fk, role),
    FOREIGN KEY (user_id_fk) REFERENCES users (id)
);

