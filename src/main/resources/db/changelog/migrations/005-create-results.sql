--liquibase formatted sql
--changeset author:khazar id:005-create-results

CREATE TABLE exam_results (
  id BIGSERIAL PRIMARY KEY,
  exam_id BIGINT NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
  student_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  answers TEXT NOT NULL,
  score INT NOT NULL,
  submitted_at TIMESTAMP NOT NULL,
  UNIQUE (exam_id, student_id)
);

