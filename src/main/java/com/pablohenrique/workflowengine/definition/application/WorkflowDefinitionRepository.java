package com.pablohenrique.workflowengine.definition.application;

import com.pablohenrique.workflowengine.definition.contract.VersionSnapshot;
import com.pablohenrique.workflowengine.definition.domain.WorkflowDefinition;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WorkflowDefinitionRepository {

    void save(WorkflowDefinition definition);

    boolean existsByKey(String key);

    Optional<WorkflowDefinition> findByKey(String key);

    Page<DefinitionSummary> findAll(Pageable pageable);

    Optional<VersionSnapshot> findActiveVersionSnapshot(String definitionKey);

    Optional<VersionSnapshot> findVersionSnapshot(UUID versionId);

    /** @param roles não vazio */
    Set<UUID> findVersionIdsWithTransitionsRequiring(Set<String> roles);
}
