package com.example.camunda_engine.controller;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller pour lancer des process avec mock data scenarios.
 * 
 * Endpoints:
 * - POST /api/mock/scenario/{scenarioId}
 *   Lance FF 0.1 Front Tronc Commun avec le scenario et msisdn/siren associés
 * 
 * Exemples:
 * curl -X POST http://localhost:8080/api/mock/scenario/S1_OK_FIXED
 * curl -X POST http://localhost:8080/api/mock/scenario/S2_KO_BUSINESS
 * 
 * Réponse: JSON avec processInstanceId et lien direct vers Cockpit
 */
@RestController
@RequestMapping("/api/mock")
public class MockScenarioController {

    private static final Logger log = LoggerFactory.getLogger(MockScenarioController.class);

    @Autowired
    private ProcessEngine processEngine;

    /**
     * Lance un process FF 0.1 avec le scenario pré-configuré.
     * 
     * Scénarios supportés:
     * - S1_OK_FIXED: Lien fixe nominal + ticket cohérent (chemin OK complet)
     * - S2_KO_BUSINESS: Lien fixe + ticket KO mismatch (erreur métier)
     * - S3_OK_MOBILE_ENTITY: Entité légale + ligne mobile nominale (chemin mobile OK)
     * - S4_KO_EXISTING_TT: Lien fixe + TT déjà en cours (blocage verify_existing_ticket)
     * 
     * @param scenarioId S1_OK_FIXED, S2_KO_BUSINESS, S3_OK_MOBILE_ENTITY, ou S4_KO_EXISTING_TT
     * @return ProcessInstance avec ID et variables initiales
     */
    @PostMapping("/scenario/{scenarioId}")
    public ResponseEntity<?> startScenario(@PathVariable String scenarioId) {

        // Mapping scenario -> (msisdn, siren)
        ScenarioConfig config = getScenarioConfig(scenarioId);
        if (config == null) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Invalid scenario",
                "message", "scenarioId doit être: S1_OK_FIXED, S2_KO_BUSINESS, S3_OK_MOBILE_ENTITY, ou S4_KO_EXISTING_TT",
                "received", scenarioId
            ));
        }

        try {
            // Construire les variables initiales
            Map<String, Object> variables = new HashMap<>();
            variables.put("scenario_id", scenarioId);
            variables.put("msisdn", config.msisdn);

            // Lancer le process FF 0.1 Front Tronc Commun
            ProcessInstance pi = processEngine.getRuntimeService().startProcessInstanceByKey(
                "ff01_front_tronc_commun",
                scenarioId + "_" + System.currentTimeMillis(),  // businessKey unique
                variables
            );

            log.info("Process lancé | scenario={} | msisdn={} | siren={} | processInstanceId={}",
                scenarioId, config.msisdn, config.siren, pi.getId());

            return ResponseEntity.ok(Map.of(
                "processInstanceId", pi.getId(),
                "processDefinitionKey", pi.getProcessDefinitionId(),
                "scenario_id", scenarioId,
                "scenario_description", config.description,
                "msisdn", config.msisdn,
                "siren", config.siren,
                "status", "RUNNING",
                "expected_behavior", config.expectedBehavior,
                "cockpitUrl", "http://localhost:8080/camunda/app/cockpit/default/#/process-instance/" + pi.getId(),
                "h2ConsoleUrl", "http://localhost:8080/h2-console"
            ));

        } catch (Exception e) {
            log.error("Erreur au lancement du process", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Process launch failed",
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Retourne la configuration (msisdn, siren, description) pour chaque scénario.
     */
    private ScenarioConfig getScenarioConfig(String scenarioId) {
        switch (scenarioId) {
            case "S1_OK_FIXED":
                return new ScenarioConfig(
                    "0102030405",
                    "110000015",
                    "Lien fixe nominal + ticket cohérent",
                    "Chemin OK complet → identified_customer=TRUE → ticket_matches_msisdn=TRUE"
                );
            case "S2_KO_BUSINESS":
                return new ScenarioConfig(
                    "0102030405",
                    "110000015",
                    "Lien fixe identifié + ticket KO (mismatch)",
                    "Chemin métier KO → ticket_matches_msisdn=FALSE → blocage au gateway"
                );
            case "S3_OK_MOBILE_ENTITY":
                return new ScenarioConfig(
                    "0600000001",
                    "123456789",
                    "Entité légale + ligne mobile nominale",
                    "Chemin OK mobile → identified_customer=TRUE"
                );
            case "S4_KO_EXISTING_TT":
                return new ScenarioConfig(
                    "0102030405",
                    "110000015",
                    "Lien fixe identifié + TT déjà en cours",
                    "Chemin edge case → existing_ticket=TRUE → blocage verify_existing_ticket"
                );
            default:
                return null;
        }
    }

    /**
     * Classe helper pour encapsuler la config d'un scénario.
     */
    private static class ScenarioConfig {
        final String msisdn;
        final String siren;
        final String description;
        final String expectedBehavior;

        ScenarioConfig(String msisdn, String siren, String description, String expectedBehavior) {
            this.msisdn = msisdn;
            this.siren = siren;
            this.description = description;
            this.expectedBehavior = expectedBehavior;
        }
    }
}
