--liquibase formatted sql

--changeset urmaev:V1_0_0
CREATE TABLE test_table (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);
