package com.example.camunda_engine.worker.mock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.camunda.bpm.client.spring.annotation.ExternalTaskSubscription;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.camunda.bpm.engine.variable.Variables;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * MOCK -- topic: search_legal_entities (process: process1Claosx)
 *
 * Input  : siren, cf_root, cf, scenario_id
 * Output : companyBusinessName, companyGroupName, companyMarket,
 *          companyCustCodeList, siren, ej_premium, legalEntityId,
 *          legalEntitySearchError
 *
 * Data loaded from mock_legal_entities (H2 in-memory).
 * Default scenario_id: S1_OK_FIXED.
 */
@Component
@ExternalTaskSubscription("search_legal_entities")
public class SearchLegalEntitiesMockWorker implements ExternalTaskHandler {

    private static final Logger log = LoggerFactory.getLogger(SearchLegalEntitiesMockWorker.class);
    private static final String TOPIC = "search_legal_entities";

    @Autowired
    private MockDataHelper mock;

    @Override
    public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {

        String siren      = externalTask.getVariable("siren");
        String cfRoot     = externalTask.getVariable("cf_root");
        String cf         = externalTask.getVariable("cf");
        String scenarioId = mock.resolveScenarioId(externalTask.getVariable("scenario_id"));

        log.info("[{}] >> Tache recue | processInstanceId={} | siren={} | cf_root={} | cf={} | scenario_id={}",
                TOPIC, externalTask.getProcessInstanceId(), siren, cfRoot, cf, scenarioId);

        Map<String, Object> row          = mock.query("mock_legal_entities", scenarioId);
        List<String>        custCodeList = mock.parseStringList(row, "cust_code_list");

        Map<String, Object> variables = new HashMap<>();
        variables.put("companyBusinessName",    mock.str(row,  "business_name"));
        variables.put("companyGroupName",       mock.str(row,  "group_name"));
        variables.put("companyMarket",          mock.str(row,  "market"));
        variables.put("companyCustCodeList",    Variables.objectValue(new ArrayList<>(custCodeList)).serializationDataFormat("application/json").create());
        variables.put("siren",                  siren != null ? siren : mock.str(row, "siren"));
        variables.put("ej_premium",             mock.bool(row, "ej_premium"));
        variables.put("legalEntityId",          mock.str(row,  "legal_entity_id"));
        variables.put("legalEntitySearchError", mock.str(row,  "search_error"));

        log.info("[{}] [MOCK-OK] scenario_id={} siren={} -> companyBusinessName={} | market={}",
                TOPIC, scenarioId, siren, variables.get("companyBusinessName"), variables.get("companyMarket"));

        externalTaskService.complete(externalTask, variables);
    }
}
