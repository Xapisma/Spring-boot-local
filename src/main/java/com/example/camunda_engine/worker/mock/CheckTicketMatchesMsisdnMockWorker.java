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
 * MOCK — topic: check_ticket_matches_msisdn
 * Processus : ff07_suivi_ticket | Tâche : Check ticket matches Msisdn
 *
 * Input  : ticket (string), msisdn (string), scenario_id (string)
 * Output : ticket_matches_msisdn (boolean)
 *
 * Données chargées depuis mock_tickets (H2 in-memory).
 * scenario_id par défaut : S1_OK_FIXED.
 */
@Component
@ExternalTaskSubscription("check_ticket_matches_msisdn")
public class CheckTicketMatchesMsisdnMockWorker implements ExternalTaskHandler {

    private static final Logger log = LoggerFactory.getLogger(CheckTicketMatchesMsisdnMockWorker.class);

    @Autowired
    private MockDataHelper mock;

    @Override
    public void execute(ExternalTask task, ExternalTaskService service) {
        String ticket     = task.getVariable("ticket");
        String msisdn     = task.getVariable("msisdn");
        String scenarioId = mock.resolveScenarioId(task.getVariable("scenario_id"));
        log.info("[check_ticket_matches_msisdn] processInstanceId={} | ticket={} | msisdn={} | scenario_id={}",
                task.getProcessInstanceId(), ticket, msisdn, scenarioId);

        Map<String, Object> row       = mock.query("mock_tickets", scenarioId);
        Map<String, Object> variables = new HashMap<>();
        variables.put("ticket_matches_msisdn", mock.bool(row, "ticket_matches_msisdn"));

        service.complete(task, variables);
    }
}
