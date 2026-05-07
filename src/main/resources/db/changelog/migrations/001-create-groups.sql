--liquibase formatted sql
--changeset author:khazar id:001-create-groups

CREATE TABLE groups (
  id BIGSERIAL PRIMARY KEY,
  group_number VARCHAR(20) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL
);

