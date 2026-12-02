package sk.upjs.ics;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

public enum TestFactory {
    INSTANCE;

    public static String uniqueSuffix() {
        return Long.toHexString(System.nanoTime());
    }

    private final Object lock = new Object();

    private PostgreSQLContainer postgres;

    public PostgreSQLContainer getPostgres() {
        if (this.postgres == null) {
            synchronized (this.lock) {
                if (this.postgres == null) {
                    var postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:16"))
                            .withDatabaseName("crypto-edu-db")
                            .withCopyFileToContainer(
                                    MountableFile.forHostPath("./src/main/resources/db/schema.sql"),
                                    "/docker-entrypoint-initdb.d/01-schema.sql"
                            );
                    postgres.start();
                    this.postgres = (PostgreSQLContainer) postgres;
                }
            }
        }

        return this.postgres;
    }
}
