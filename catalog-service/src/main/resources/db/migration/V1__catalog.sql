CREATE TABLE movie (
  id           BIGSERIAL    PRIMARY KEY,
  title        VARCHAR(200) NOT NULL,
  language     VARCHAR(30)  NOT NULL,
  duration_min INT          NOT NULL,
  UNIQUE (title, language)
);

CREATE TABLE theatre (
  id   BIGSERIAL    PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  city VARCHAR(100) NOT NULL,
  UNIQUE (name, city)
);

CREATE TABLE screen (
  id         BIGSERIAL   PRIMARY KEY,
  theatre_id BIGINT      NOT NULL REFERENCES theatre(id),
  name       VARCHAR(50) NOT NULL,
  UNIQUE (theatre_id, name)
);

CREATE TABLE seat (
  id        BIGSERIAL   PRIMARY KEY,
  screen_id BIGINT      NOT NULL REFERENCES screen(id),
  row_label VARCHAR(2)  NOT NULL,
  number    INT         NOT NULL,
  type      VARCHAR(10) NOT NULL,
  UNIQUE (screen_id, row_label, number)
);

CREATE TABLE shows (
  id            BIGSERIAL    PRIMARY KEY,
  movie_id      BIGINT       NOT NULL REFERENCES movie(id),
  screen_id     BIGINT       NOT NULL REFERENCES screen(id),
  start_time    TIMESTAMPTZ  NOT NULL,
  price_regular NUMERIC(8,2) NOT NULL,
  price_premium NUMERIC(8,2) NOT NULL
);