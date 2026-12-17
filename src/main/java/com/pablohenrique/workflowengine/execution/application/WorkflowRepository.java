package com.pablohenrique.workflowengine.execution.application;

import com.pablohenrique.workflowengine.execution.domain.Workflow;
import com.pablohenrique.workflowengine.execution.domain.WorkflowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowRepository {

    void save(Workflow workflow);

    Optional<Workflow> findById(UUID id);

    /** O Workflow, se ele estiver no escopo; o filtro fica na consulta, e não depois de carregar. */
    Optional<Workflow> findVisible(UUID id, WorkflowScope scope);

    Page<WorkflowSummary> search(WorkflowSearchCriteria criteria, WorkflowScope scope, Pageable pageable);

    Map<WorkflowStatus, Long> countByStatus(WorkflowScope scope);
}
