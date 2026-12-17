-- Callback do Flyway: roda depois de cada migração, inclusive quando não há migration pendente (#110).
--
-- Dá ao usuário da aplicação (${app_role}, o mesmo de spring.datasource.username) só o necessário para ler
-- e gravar dados: nada de DDL, nada no histórico do Flyway, e nem UPDATE nem DELETE no History e na
-- auditoria. Quando a aplicação e as migrations usam o mesmo usuário, ele é o dono das tabelas e não há o
-- que conceder: o bloco não faz nada, e só os triggers da V8 protegem as tabelas só de inserção.
-- Roda a cada inicialização, então tabelas criadas por migrations novas recebem as permissões sozinhas.

do
$$
declare
    app_role constant text := '${app_role}';
begin
    if app_role = current_user or not exists (select 1 from pg_roles where rolname = app_role) then
        return;
    end if;

    execute format('grant usage on schema %I to %I', current_schema(), app_role);
    execute format('grant select, insert, update, delete on all tables in schema %I to %I',
                   current_schema(), app_role);
    execute format('grant usage, select on all sequences in schema %I to %I', current_schema(), app_role);
    execute format('revoke all on table flyway_schema_history from %I', app_role);
    execute format('revoke update, delete, truncate on table audit_record, workflow_history from %I', app_role);
end;
$$;
