package com.pablohenrique.workflowengine.support;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * PostgreSQL dos testes de integração, compartilhado por toda a suíte. A origem é escolhida nesta ordem:
 *
 * <ol>
 *   <li>banco existente e descartável, se {@code EWE_TEST_DB_URL} estiver definida
 *       (com {@code EWE_TEST_DB_USERNAME} e {@code EWE_TEST_DB_PASSWORD});</li>
 *   <li>container (Testcontainers), se houver Docker;</li>
 *   <li>PostgreSQL embutido ({@link EmbeddedDatabase}), sem Docker ou com {@code EWE_TEST_DB=embedded},
 *       como na CI (#121).</li>
 * </ol>
 *
 * Os testes de integração rodam sempre; nenhuma das opções exige instalação manual.
 *
 * <p>No container e no banco embutido, as migrations rodam com o superusuário e a aplicação com o papel
 * {@link ApplicationRole}, só com permissão de dados, como em produção (#110). No banco externo, o mesmo
 * usuário faz as duas coisas.
 */
final class TestDatabase {

    private static final String EXTERNAL_URL = System.getenv("EWE_TEST_DB_URL");
    private static final boolean FORCE_EMBEDDED = "embedded".equalsIgnoreCase(System.getenv("EWE_TEST_DB"));
    private static final String IMAGE = "postgres:18-alpine";

    private static PostgreSQLContainer container;
    private static EmbeddedPostgres embedded;

    private TestDatabase() {
    }

    static synchronized void register(DynamicPropertyRegistry registry) {
        if (EXTERNAL_URL != null) {
            registry.add("spring.datasource.url", () -> EXTERNAL_URL);
            registry.add("spring.datasource.username", () -> System.getenv("EWE_TEST_DB_USERNAME"));
            registry.add("spring.datasource.password", () -> System.getenv("EWE_TEST_DB_PASSWORD"));
            return;
        }
        if (container == null && embedded == null) {
            if (!FORCE_EMBEDDED && DockerClientFactory.instance().isDockerAvailable()) {
                container = new PostgreSQLContainer(IMAGE);
                container.start();
            } else {
                embedded = EmbeddedDatabase.startEphemeral();
            }
        }
        String url;
        String adminUser;
        String adminPassword;
        if (container != null) {
            url = container.getJdbcUrl();
            adminUser = container.getUsername();
            adminPassword = container.getPassword();
        } else {
            // Sem o "?user=" que getJdbcUrl acrescenta: ele prevalece sobre o usuário informado e a aplicação
            // conectaria como superusuário.
            url = "jdbc:postgresql://localhost:" + embedded.getPort() + "/postgres";
            adminUser = "postgres";
            adminPassword = "";
        }
        ApplicationRole.ensureExists(url, adminUser, adminPassword);
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> ApplicationRole.NAME);
        registry.add("spring.datasource.password", () -> ApplicationRole.PASSWORD);
        registry.add("spring.flyway.user", () -> adminUser);
        registry.add("spring.flyway.password", () -> adminPassword);
    }
}
