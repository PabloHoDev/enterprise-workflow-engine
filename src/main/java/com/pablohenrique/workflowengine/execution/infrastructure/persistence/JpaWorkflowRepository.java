package com.pablohenrique.workflowengine.execution.infrastructure.persistence;

import com.pablohenrique.workflowengine.execution.application.WorkflowRepository;
import com.pablohenrique.workflowengine.execution.application.WorkflowScope;
import com.pablohenrique.workflowengine.execution.application.WorkflowSearchCriteria;
import com.pablohenrique.workflowengine.execution.application.WorkflowSummary;
import com.pablohenrique.workflowengine.execution.domain.HistoryEntry;
import com.pablohenrique.workflowengine.execution.domain.Workflow;
import com.pablohenrique.workflowengine.execution.domain.WorkflowStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
class JpaWorkflowRepository implements WorkflowRepository {

    private final WorkflowJpaRepository workflows;
    private final EntityManager entityManager;

    JpaWorkflowRepository(WorkflowJpaRepository workflows, EntityManager entityManager) {
        this.workflows = workflows;
        this.entityManager = entityManager;
    }

    @Override
    public void save(Workflow workflow) {
        WorkflowEntity entity = workflows.findById(workflow.id()).orElse(null);
        if (entity == null) {
            entity = new WorkflowEntity(
                    workflow.id(),
                    workflow.definitionKey(),
                    workflow.definitionVersionId(),
                    workflow.definitionVersionNumber(),
                    workflow.status(),
                    workflow.currentState(),
                    new LinkedHashMap<>(workflow.variables()),
                    workflow.createdBy(),
                    workflow.createdAt(),
                    workflow.updatedAt());
            workflow.history().stream().map(this::toEntity).forEach(entity::addHistory);
            workflows.save(entity);
            return;
        }

        entity.update(
                workflow.status(),
                workflow.currentState(),
                new LinkedHashMap<>(workflow.variables()),
                workflow.updatedAt());
        // O History é append-only: só os registros ainda não persistidos são acrescentados.
        workflow.history().stream()
                .skip(entity.getHistory().size())
                .map(this::toEntity)
                .forEach(entity::addHistory);
    }

    @Override
    public Optional<Workflow> findById(UUID id) {
        return workflows.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Workflow> findVisible(UUID id, WorkflowScope scope) {
        Specification<WorkflowEntity> specification = (root, query, builder) ->
                builder.and(builder.equal(root.get("id"), id), visibleTo(scope, root, builder));
        return workflows.findOne(specification).map(this::toDomain);
    }

    @Override
    public Page<WorkflowSummary> search(WorkflowSearchCriteria criteria, WorkflowScope scope, Pageable pageable) {
        Specification<WorkflowEntity> specification = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(visibleTo(scope, root, builder));
            if (criteria.definitionKey() != null) {
                predicates.add(builder.equal(root.get("definitionKey"), criteria.definitionKey()));
            }
            if (criteria.status() != null) {
                predicates.add(builder.equal(root.get("status"), criteria.status()));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return workflows
                .findAll(specification, pageable)
                .map(entity -> new WorkflowSummary(
                        entity.getId(),
                        entity.getDefinitionKey(),
                        entity.getDefinitionVersionNumber(),
                        entity.getStatus(),
                        entity.getCurrentState(),
                        entity.getCreatedAt(),
                        entity.getUpdatedAt()));
    }

    @Override
    public Map<WorkflowStatus, Long> countByStatus(WorkflowScope scope) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();
        Root<WorkflowEntity> root = query.from(WorkflowEntity.class);
        Path<WorkflowStatus> status = root.get("status");
        Expression<Long> count = builder.count(root);
        query.multiselect(status, count).where(visibleTo(scope, root, builder)).groupBy(status);

        Map<WorkflowStatus, Long> counts = new EnumMap<>(WorkflowStatus.class);
        for (Tuple row : entityManager.createQuery(query).getResultList()) {
            counts.put(row.get(status), row.get(count));
        }
        return counts;
    }

    /** Escopo de visibilidade (ADR-011) como parte do {@code WHERE}: quem criou ou quem atua no processo. */
    private static Predicate visibleTo(WorkflowScope scope, Root<WorkflowEntity> root, CriteriaBuilder builder) {
        if (scope.unrestricted()) {
            return builder.conjunction();
        }
        Predicate createdByActor = builder.equal(root.get("createdBy"), scope.actorId());
        if (scope.definitionVersionIds().isEmpty()) {
            return createdByActor;
        }
        return builder.or(createdByActor, root.get("definitionVersionId").in(scope.definitionVersionIds()));
    }

    private WorkflowHistoryEntity toEntity(HistoryEntry entry) {
        return new WorkflowHistoryEntity(
                entry.sequence(),
                entry.type(),
                entry.action(),
                entry.fromState(),
                entry.toState(),
                entry.actorId(),
                entry.occurredAt(),
                entry.comment());
    }

    private Workflow toDomain(WorkflowEntity entity) {
        List<HistoryEntry> history = entity.getHistory().stream()
                .map(entry -> new HistoryEntry(
                        entry.getSequence(),
                        entry.getType(),
                        entry.getAction(),
                        entry.getFromState(),
                        entry.getToState(),
                        entry.getActorId(),
                        entry.getOccurredAt(),
                        entry.getComment()))
                .toList();
        return Workflow.restore(
                entity.getId(),
                entity.getDefinitionKey(),
                entity.getDefinitionVersionId(),
                entity.getDefinitionVersionNumber(),
                entity.getStatus(),
                entity.getCurrentState(),
                entity.getVariables(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                history);
    }
}
