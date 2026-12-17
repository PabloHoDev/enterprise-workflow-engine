-- ADR-010: quem criou o Workflow pode iniciá-lo e cancelá-lo (BR-036, BR-051). A coluna também é a base do
-- modelo de visibilidade da issue #108.

alter table workflow add column created_by varchar(128);

-- Workflows existentes: o criador é o Actor do registro CREATED, que todo Workflow tem desde a criação
-- (BR-029). Se algum não tiver, o not null abaixo falha e a migration é revertida, em vez de inventar um dono.
update workflow w
   set created_by = h.actor_id
  from workflow_history h
 where h.workflow_id = w.id
   and h.event_type = 'CREATED';

alter table workflow alter column created_by set not null;

create index ix_workflow_created_by on workflow (created_by);
