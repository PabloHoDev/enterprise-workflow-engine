package com.pablohenrique.workflowengine.definition.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface WorkflowDefinitionJpaRepository extends JpaRepository<WorkflowDefinitionEntity, UUID> {

    boolean existsByKey(String key);

    Optional<WorkflowDefinitionEntity> findByKey(String key);
}
