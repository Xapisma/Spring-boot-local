package com.example.camunda_engine.worker.mock;

import org.camunda.bpm.client.spring.annotation.ExternalTaskSubscription;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * MOCK — topic: ticket_worker_topic
 * Processus : ff020_back_tronc_commun | Tâche : Get ticket data
 *
 * Input  : ticket (string), scenario_id (string)
 * Output : ticket_status, ticket_company, ticket_offer, ticket_support,
 *          ticket_nature, ticket_locality, ticket_site, ticket_responsible,
 *          ticket_responsible_hotline_code, ticket_responsibleTeam, ticket_dispatch,
 *          ticket_flags, ticket_opening_date, identified_ticket, ticket_msisdn,
 *          ticket_priority, customerAvailability
 *
 * Données chargées depuis mock_tickets (H2 in-memory).
 * scenario_id par défaut : S1_OK_FIXED.
 */
@Component
@ExternalTaskSubscription("ticket_worker_topic")
public class TicketWorkerMockWorker implements ExternalTaskHandler {

    private static final Logger log = LoggerFactory.getLogger(TicketWorkerMockWorker.class);

    @Autowired
    private MockDataHelper mock;

    @Override
    public void execute(ExternalTask task, ExternalTaskService service) {
        String ticket     = task.getVariable("ticket");
        String scenarioId = mock.resolveScenarioId(task.getVariable("scenario_id"));
        log.info("[ticket_worker_topic] processInstanceId={} | ticket={} | scenario_id={}",
                task.getProcessInstanceId(), ticket, scenarioId);

        Map<String, Object> row       = mock.query("mock_tickets", scenarioId);
        Map<String, Object> variables = new HashMap<>();

        variables.put("ticket_status",                   mock.str(row,  "ticket_status"));
        variables.put("ticket_company",                  mock.str(row,  "ticket_company"));
        variables.put("ticket_offer",                    mock.str(row,  "ticket_offer"));
        variables.put("ticket_support",                  mock.str(row,  "ticket_support"));
        variables.put("ticket_nature",                   mock.str(row,  "ticket_nature"));
        variables.put("ticket_locality",                 mock.str(row,  "ticket_locality"));
        variables.put("ticket_site",                     mock.str(row,  "ticket_site"));
        variables.put("ticket_responsible",              mock.str(row,  "ticket_responsible"));
        variables.put("ticket_responsible_hotline_code", mock.str(row,  "ticket_responsible_hotline_code"));
        variables.put("ticket_responsibleTeam",          mock.str(row,  "ticket_responsible_team"));
        variables.put("ticket_dispatch",                 mock.str(row,  "ticket_dispatch"));
        variables.put("ticket_flags",                    mock.str(row,  "ticket_flags"));
        variables.put("ticket_opening_date",             mock.str(row,  "ticket_opening_date"));
        variables.put("identified_ticket",               mock.bool(row, "identified_ticket"));
        variables.put("ticket_msisdn",                   mock.str(row,  "ticket_msisdn"));
        variables.put("ticket_priority",                 mock.str(row,  "ticket_priority"));
        variables.put("customerAvailability",            new ArrayList<>());

        service.complete(task, variables);
    }
}
