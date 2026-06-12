package com.example.camunda_engine.worker.mock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
 * MOCK — topic: verify_existing_ticket
 * Processus : process1Claosx | Tâche : In Progress Ticket
 *
 * Input  : msisdn (string), scenario_id (string)
 * Output : existing_ticket (boolean), existing_ticket_data (List)
 *
 * Données chargées depuis mock_existing_tickets (H2 in-memory).
 * Si aucune ligne trouvée : existing_ticket=false, existing_ticket_data=[].
 */
@Component
@ExternalTaskSubscription("verify_existing_ticket")
public class VerifyExistingTicketMockWorker implements ExternalTaskHandler {

    private static final Logger log = LoggerFactory.getLogger(VerifyExistingTicketMockWorker.class);

    @Autowired
    private MockDataHelper mock;

    @Override
    public void execute(ExternalTask task, ExternalTaskService service) {
        String msisdn     = task.getVariable("msisdn");
        String scenarioId = mock.resolveScenarioId(task.getVariable("scenario_id"));
        log.info("[verify_existing_ticket] processInstanceId={} | msisdn={} | scenario_id={}",
                task.getProcessInstanceId(), msisdn, scenarioId);

        List<Map<String, Object>> rows = mock.queryList(
                "mock_existing_tickets", scenarioId, msisdn != null ? msisdn : "");

        List<Map<String, Object>> ticketData = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("ref",      mock.str(row, "ticket_ref"));
            entry.put("status",   mock.str(row, "ticket_status"));
            entry.put("openedAt", mock.str(row, "opened_at"));
            ticketData.add(entry);
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("existing_ticket",      !ticketData.isEmpty());
        variables.put("existing_ticket_data", ticketData);

        service.complete(task, variables);
    }
}
