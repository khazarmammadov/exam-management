--liquibase formatted sql
--changeset author:khazar id:004-create-exams

CREATE TABLE exams (
  id BIGSERIAL PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  teacher_id BIGINT NOT NULL REFERENCES users(id),
  group_id BIGINT NOT NULL REFERENCES groups(id),
  duration_minutes INT NOT NULL,
  start_time TIMESTAMP NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'INACTIVE'
);

CREATE TABLE exam_questions (
  exam_id BIGINT NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
  question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
  PRIMARY KEY (exam_id, question_id)
);

