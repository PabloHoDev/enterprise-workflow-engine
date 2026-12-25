package com.pablohenrique.workflowengine.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import com.pablohenrique.workflowengine.support.AbstractIntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * O banco protege o History e a auditoria mesmo que um erro ou uma injeção chegue a ele com a credencial da
 * aplicação (#110, BR-030, BR-033).
 */
class DatabasePrivilegesIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void historyAndAuditCannotBeChangedOrErased() throws Exception {
        String workflowId = createWorkflow(activeDefinition(), 500);
        UUID id = UUID.fromString(workflowId);

        assertThatThrownBy(() ->
                        jdbc.update("update audit_record set detail = 'tampered' where resource_id = ?", workflowId))
                .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("delete from audit_record where resource_id = ?", workflowId))
                .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() ->
                        jdbc.update("update workflow_history set actor_id = 'someone-else' where workflow_id = ?", id))
                .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("delete from workflow_history where workflow_id = ?", id))
                .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.execute("truncate audit_record")).isInstanceOf(DataAccessException.class);

        assertThat(jdbc.queryForObject(
                        "select count(*) from workflow_history where workflow_id = ? and actor_id = 'user'",
                        Long.class,
                        id))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject(
                        "select count(*) from audit_record where resource_id = ? and detail <> 'tampered'",
                        Long.class,
                        workflowId))
                .isEqualTo(1);
    }

    @Test
    void appendOnlyTablesAreGuardedByTriggersForEveryUser() {
        // Os triggers valem até para o dono das tabelas, inclusive quando a aplicação e as migrations
        // usam o mesmo usuário.
        assertThat(jdbc.queryForObject("""
                select count(*) from pg_trigger t join pg_class c on c.oid = t.tgrelid
                where c.relname in ('audit_record', 'workflow_history') and not t.tgisinternal and t.tgenabled = 'O'
                """, Long.class)).isEqualTo(4);
    }

    @Test
    void theApplicationRoleOnlyReadsAndWritesData() {
        // Só o banco externo usa um usuário para tudo; no container e no embutido, a separação é obrigatória.
        assumeFalse(
                System.getenv("EWE_TEST_DB_URL") != null, "banco externo: aplicação e migrations usam o mesmo usuário");

        assertThat(applicationOwnsTheSchema()).isFalse();
        assertThat(jdbc.queryForObject("select rolsuper from pg_roles where rolname = current_user", Boolean.class))
                .isFalse();

        assertThat(privilege("audit_record", "INSERT")).isTrue();
        assertThat(privilege("audit_record", "UPDATE")).isFalse();
        assertThat(privilege("audit_record", "DELETE")).isFalse();
        assertThat(privilege("workflow_history", "INSERT")).isTrue();
        assertThat(privilege("workflow_history", "UPDATE")).isFalse();
        assertThat(privilege("workflow", "UPDATE")).isTrue();
        assertThat(privilege("flyway_schema_history", "SELECT")).isFalse();

        assertThatThrownBy(() -> jdbc.execute("create table not_allowed (id integer)"))
                .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.execute("alter table audit_record disable trigger all"))
                .isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.execute("drop table workflow_history")).isInstanceOf(DataAccessException.class);
    }

    private boolean privilege(String table, String privilege) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject("select has_table_privilege(?, ?)", Boolean.class, table, privilege));
    }

    private boolean applicationOwnsTheSchema() {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "select tableowner = current_user from pg_tables where tablename = 'audit_record'", Boolean.class));
    }
}
