--liquibase formatted sql
--changeset author:khazar id:002-create-users

CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  group_id BIGINT REFERENCES groups(id)
);

