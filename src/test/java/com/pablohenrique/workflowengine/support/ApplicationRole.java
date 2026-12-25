package com.pablohenrique.workflowengine.support;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Papel de banco da aplicação, separado do dono do schema que roda as migrations (#110). Os testes e o
 * ambiente local usam a mesma separação da produção, para que uma permissão faltando apareça aqui.
 */
public final class ApplicationRole {

    /** Nome e senha valem só para testes e desenvolvimento local. */
    public static final String NAME = "workflow_app";

    public static final String PASSWORD = "workflow_app";

    private ApplicationRole() {}

    /** Cria o papel, se ainda não existir, conectado como um usuário que pode criar papéis. */
    public static void ensureExists(String jdbcUrl, String adminUser, String adminPassword) {
        try (Connection connection = DriverManager.getConnection(jdbcUrl, adminUser, adminPassword);
                Statement statement = connection.createStatement()) {
            boolean exists = statement
                    .executeQuery("select 1 from pg_roles where rolname = '" + NAME + "'")
                    .next();
            if (!exists) {
                statement.execute("create role " + NAME + " login password '" + PASSWORD + "'");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not create the application database role", e);
        }
    }
}
