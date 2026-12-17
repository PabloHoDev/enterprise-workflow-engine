package com.pablohenrique.workflowengine.definition.infrastructure.persistence;

import com.pablohenrique.workflowengine.definition.domain.VersionStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

interface DefinitionVersionJpaRepository extends Repository<DefinitionVersionEntity, UUID> {

    Optional<DefinitionVersionEntity> findById(UUID id);

    Optional<DefinitionVersionEntity> findByDefinitionKeyAndStatus(String key, VersionStatus status);

    List<DefinitionVersionEntity> findByDefinitionIdInAndStatus(Collection<UUID> definitionIds, VersionStatus status);

    @Query("select distinct t.version.id from TransitionEntity t where t.requiredRole in :roles")
    Set<UUID> findIdsWithTransitionsRequiring(@Param("roles") Collection<String> roles);
}
