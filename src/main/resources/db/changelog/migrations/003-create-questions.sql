--liquibase formatted sql
--changeset author:khazar id:003-create-questions

CREATE TABLE questions (
  id BIGSERIAL PRIMARY KEY,
  text TEXT NOT NULL,
  option_a VARCHAR(500) NOT NULL,
  option_b VARCHAR(500) NOT NULL,
  option_c VARCHAR(500) NOT NULL,
  option_d VARCHAR(500) NOT NULL,
  correct_answer CHAR(1) NOT NULL,
  teacher_id BIGINT NOT NULL REFERENCES users(id)
);

