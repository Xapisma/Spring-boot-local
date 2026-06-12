package com.example.camunda_engine.worker.mock;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.client.spring.annotation.ExternalTaskSubscription;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * MOCK — topic: check_diagnostic_information
 * Processus : ff020_back_tronc_commun | Tâche : Check diagnostic information
 *
 * Input  : ticket (string), scenario_id (string)
 * Output : diagnostic_filled_in (boolean)
 *
 * Données chargées depuis mock_tickets (H2 in-memory).
 * scenario_id par défaut : S1_OK_FIXED.
 */
@Component
@ExternalTaskSubscription("check_diagnostic_information")
public class CheckDiagnosticInformationMockWorker implements ExternalTaskHandler {

    private static final Logger log = LoggerFactory.getLogger(CheckDiagnosticInformationMockWorker.class);

    @Autowired
    private MockDataHelper mock;

    @Override
    public void execute(ExternalTask task, ExternalTaskService service) {
        String ticket     = task.getVariable("ticket");
        String scenarioId = mock.resolveScenarioId(task.getVariable("scenario_id"));
        log.info("[check_diagnostic_information] processInstanceId={} | ticket={} | scenario_id={}",
                task.getProcessInstanceId(), ticket, scenarioId);

        Map<String, Object> row       = mock.query("mock_tickets", scenarioId);
        Map<String, Object> variables = new HashMap<>();
        variables.put("diagnostic_filled_in", mock.bool(row, "diagnostic_filled_in"));

        service.complete(task, variables);
    }
}
