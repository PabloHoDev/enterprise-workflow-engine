-- History e auditoria são só de inserção (BR-030, BR-033). Até aqui isso dependia apenas do código; a partir
-- desta migration o próprio banco recusa UPDATE, DELETE e TRUNCATE nas duas tabelas, para qualquer usuário
-- que não desligue os triggers de forma deliberada (#110). Corrigir um registro passa a exigir o dono do
-- schema e um ALTER TABLE ... DISABLE TRIGGER, que fica evidente.
--
-- O usuário da aplicação, além disso, não recebe UPDATE nem DELETE nessas tabelas (afterMigrate.sql).

create function reject_append_only_change() returns trigger
    language plpgsql
as
$$
begin
    raise exception '% is append-only: % is not allowed', tg_table_name, tg_op
        using errcode = 'insufficient_privilege';
end;
$$;

create trigger tr_audit_record_append_only
    before update or delete on audit_record
    for each row execute function reject_append_only_change();

create trigger tr_audit_record_no_truncate
    before truncate on audit_record
    for each statement execute function reject_append_only_change();

create trigger tr_workflow_history_append_only
    before update or delete on workflow_history
    for each row execute function reject_append_only_change();

create trigger tr_workflow_history_no_truncate
    before truncate on workflow_history
    for each statement execute function reject_append_only_change();
