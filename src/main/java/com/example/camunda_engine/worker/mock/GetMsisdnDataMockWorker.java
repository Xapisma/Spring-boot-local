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
 * MOCK -- topic: get_msisdn_data (process: front_tronc_commun_v3)
 *
 * Input  : msisdn, scenario_id
 * Output : identified_customer, company, company_group, market, legalEntityId,
 *          billingAccount, ej_premium, offer, libelle_offre, address, vga,
 *          collecte, degroupage, support_technique, paire, protocole_dsl,
 *          type_architecture, archi_backbone, gtr, plage, gti,
 *          constructeur_cpe, modele_cpe, aip_wan_cpe, num_serie_cpe,
 *          (ec2/ec3/cpe_oa/paros fields), o3se_status, cloe, atd,
 *          commissioning_date, option_utm, msisdn_4g, continuity_4g,
 *          quick_start, ticketing_offer, porte_collecte, flags_secondaires,
 *          additional_flags, wholesales_* fields
 *
 * Data loaded from mock_fixed_links (H2 in-memory).
 * Default scenario_id: S1_OK_FIXED.
 */
@Component
@ExternalTaskSubscription("get_msisdn_data")
public class GetMsisdnDataMockWorker implements ExternalTaskHandler {

    private static final Logger log = LoggerFactory.getLogger(GetMsisdnDataMockWorker.class);
    private static final String TOPIC = "get_msisdn_data";

    @Autowired
    private MockDataHelper mock;

    @Override
    public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {

        String msisdn     = externalTask.getVariable("msisdn");
        String scenarioId = mock.resolveScenarioId(externalTask.getVariable("scenario_id"));

        log.info("[{}] >> Tache recue | processInstanceId={} | msisdn={} | scenario_id={}",
                TOPIC, externalTask.getProcessInstanceId(), msisdn, scenarioId);

        Map<String, Object> row       = mock.query("mock_fixed_links", scenarioId);
        Map<String, Object> variables = new HashMap<>();

        variables.put("identified_customer",          mock.bool(row, "identified_customer"));
        variables.put("company",                      mock.str(row,  "company"));
        variables.put("company_group",                mock.str(row,  "company_group"));
        variables.put("market",                       mock.str(row,  "market"));
        variables.put("legalEntityId",                mock.str(row,  "legal_entity_id"));
        variables.put("billingAccount",               mock.str(row,  "billing_account"));
        variables.put("ej_premium",                   mock.bool(row, "ej_premium"));
        variables.put("offer",                        mock.str(row,  "offer"));
        variables.put("libelle_offre",                mock.str(row,  "libelle_offre"));
        variables.put("address",                      mock.str(row,  "address"));
        variables.put("vga",                          mock.bool(row, "vga"));
        variables.put("collecte",                     mock.str(row,  "collecte"));
        variables.put("degroupage",                   mock.str(row,  "degroupage"));
        variables.put("support_technique",            mock.str(row,  "support_technique"));
        variables.put("paire",                        mock.str(row,  "paire"));
        variables.put("protocole_dsl",                mock.str(row,  "protocole_dsl"));
        variables.put("type_architecture",            mock.str(row,  "type_architecture"));
        variables.put("archi_backbone",               mock.str(row,  "archi_backbone"));
        variables.put("gtr",                          mock.str(row,  "gtr"));
        variables.put("plage",                        mock.str(row,  "plage"));
        variables.put("gti",                          mock.str(row,  "gti"));
        variables.put("constructeur_cpe",             mock.str(row,  "constructeur_cpe"));
        variables.put("modele_cpe",                   mock.str(row,  "modele_cpe"));
        variables.put("aip_wan_cpe",                  mock.str(row,  "aip_wan_cpe"));
        variables.put("num_serie_cpe",                mock.str(row,  "num_serie_cpe"));
        variables.put("constructeur_ec2",             mock.str(row,  "constructeur_ec2"));
        variables.put("modele_ec2",                   mock.str(row,  "modele_ec2"));
        variables.put("ip_ec2",                       mock.str(row,  "ip_ec2"));
        variables.put("num_serie_ec2",                mock.str(row,  "num_serie_ec2"));
        variables.put("constructeur_ec3",             mock.str(row,  "constructeur_ec3"));
        variables.put("modele_ec3",                   mock.str(row,  "modele_ec3"));
        variables.put("ip_ec3",                       mock.str(row,  "ip_ec3"));
        variables.put("num_serie_ec3",                mock.str(row,  "num_serie_ec3"));
        variables.put("constructeur_cpe_oa",          mock.str(row,  "constructeur_cpe_oa"));
        variables.put("modele_cpe_oa",                mock.str(row,  "modele_cpe_oa"));
        variables.put("modele_paros",                 mock.str(row,  "modele_paros"));
        variables.put("marque_paros",                 mock.str(row,  "marque_paros"));
        variables.put("o3se_status",                  mock.str(row,  "o3se_status"));
        variables.put("cloe",                         mock.str(row,  "cloe"));
        variables.put("atd",                          mock.str(row,  "atd"));
        variables.put("commissioning_date",           mock.str(row,  "commissioning_date"));
        variables.put("option_utm",                   mock.str(row,  "option_utm"));
        variables.put("msisdn_4g",                    mock.str(row,  "msisdn_4g"));
        variables.put("continuity_4g",                mock.bool(row, "continuity_4g"));
        variables.put("quick_start",                  mock.bool(row, "quick_start"));
        variables.put("ticketing_offer",              mock.str(row,  "ticketing_offer"));
        variables.put("porte_collecte",               mock.str(row,  "porte_collecte"));
        variables.put("flags_secondaires",            mock.str(row,  "flags_secondaires"));
        variables.put("additional_flags",             mock.str(row,  "additional_flags"));
        variables.put("wholesales_technical_offer",   mock.str(row,  "wholesales_technical_offer"));
        variables.put("degroupage_wholesales",        mock.str(row,  "degroupage_wholesales"));
        variables.put("wholesales_technical_support", mock.str(row,  "wholesales_technical_support"));
        variables.put("paire_wholesales",             mock.str(row,  "paire_wholesales"));
        variables.put("siren",                        mock.str(row,  "siren"));
        variables.put("raison_sociale",               mock.str(row,  "raison_sociale"));
        variables.put("numActifIdLien",               mock.str(row,  "numActifIdLien"));

        log.info("[{}] [MOCK-OK] scenario_id={} msisdn={} -> identified_customer={} | market={}",
                TOPIC, scenarioId, msisdn, variables.get("identified_customer"), variables.get("market"));

        externalTaskService.complete(externalTask, variables);
    }
}
