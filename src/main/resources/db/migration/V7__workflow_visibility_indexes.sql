-- Visibilidade dos Workflows (ADR-011, BR-052): a consulta filtra por quem criou (ix_workflow_created_by, V6)
-- ou pelas versões de processo em que um papel do Actor atua. Estes índices atendem às duas partes novas.

create index ix_workflow_definition_version on workflow (definition_version_id);
create index ix_transition_required_role on workflow_transition (required_role) where required_role is not null;
