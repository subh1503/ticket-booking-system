-- Users who can sign up and log in. Created in the "auth" schema (spring.flyway.schemas).
CREATE TABLE users (
  id          BIGSERIAL    PRIMARY KEY,
  email       VARCHAR(150) NOT NULL UNIQUE,
  password    VARCHAR(255) NOT NULL,              -- BCrypt hash, never the plain password
  role        VARCHAR(20)  NOT NULL DEFAULT 'USER',
  created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
