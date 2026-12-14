package com.campusloop.inventory;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/**
 * Starts the same MySQL version as compose.yaml, loaded with the real db/schema.sql and db/seed.sql,
 * so tests run against the production schema and seed data.
 */
@Testcontainers
public abstract class MySqlTestBase {

    @Container
    @ServiceConnection
    protected static final MySQLContainer MYSQL = new MySQLContainer(
            DockerImageName.parse("docker.io/library/mysql:8.4").asCompatibleSubstituteFor("mysql"))
            .withDatabaseName("campusloop")
            .withCopyFileToContainer(MountableFile.forHostPath("../../db/schema.sql"),
                    "/docker-entrypoint-initdb.d/01-schema.sql")
            .withCopyFileToContainer(MountableFile.forHostPath("../../db/seed.sql"),
                    "/docker-entrypoint-initdb.d/02-seed.sql");
}
