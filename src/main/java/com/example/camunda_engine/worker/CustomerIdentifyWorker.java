package com.example.camunda_engine.worker;

import java.util.Map;

import org.camunda.bpm.client.spring.annotation.ExternalTaskSubscription;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Worker External Task - topic: customer_identify
 *
 * Variables d'entrée :
 *   - scenario (string) : "OK" | "BPMN_ERROR" | "TECH_ERROR"
 *   - msisdn   (string) : identifiant du lien/ligne
 *
 * Variables de sortie (scénario OK) :
 *   - identified (boolean) : client identifié
 *   - company    (string)  : raison sociale
 *
 * Scénarios :
 *   OK         -> complete() avec identified=true
 *   BPMN_ERROR -> handleBpmnError("CUSTOMER_NOT_FOUND") → attrape par le boundary event
 *   TECH_ERROR -> handleFailure() avec retries décrémentés → incident après épuisement
 */
@Component
@ExternalTaskSubscription("customer_identify")
public class CustomerIdentifyWorker implements ExternalTaskHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomerIdentifyWorker.class);

    private static final String TOPIC = "customer_identify";
    private static final int INITIAL_RETRIES = 2;

    @Override
    public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {

        String scenario = externalTask.getVariable("scenario");
        String msisdn   = externalTask.getVariable("msisdn");

        log.info("[{}] >> Tache recue | processInstanceId={} | scenario={} | msisdn={}",
                TOPIC, externalTask.getProcessInstanceId(), scenario, msisdn);

        switch (String.valueOf(scenario).trim()) {

            case "BPMN_ERROR":
                log.warn("[{}] [BPMN_ERROR] Erreur metier -> CUSTOMER_NOT_FOUND | msisdn={}", TOPIC, msisdn);
                externalTaskService.handleBpmnError(
                        externalTask,
                        "CUSTOMER_NOT_FOUND",
                        "Client introuvable pour msisdn: " + msisdn
                );
                break;

            case "TECH_ERROR":
                int retriesLeft = externalTask.getRetries() == null
                        ? INITIAL_RETRIES
                        : externalTask.getRetries() - 1;
                log.error("[{}] [ERREUR TECH] Erreur technique simulee | retries restants={}", TOPIC, retriesLeft);
                externalTaskService.handleFailure(
                        externalTask,
                        "Erreur technique simulée - timeout appel API externe",
                        "java.lang.RuntimeException: Connection timeout (simulé)\n\tat com.example.camunda_engine.worker.CustomerIdentifyWorker.execute(CustomerIdentifyWorker.java:60)",
                        retriesLeft,
                        5000L
                );
                break;

            default: // "OK" ou toute autre valeur
                log.info("[{}] [OK] Completion OK | msisdn={} -> identified=true", TOPIC, msisdn);
                externalTaskService.complete(externalTask, Map.of(
                        "identified", true,
                        "company",    "Bytel DOP"
                ));
                break;
        }
    }
}
