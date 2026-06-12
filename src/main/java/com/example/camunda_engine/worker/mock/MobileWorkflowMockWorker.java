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
 * MOCK — topic: mobile_workflow_topic (process: mobile_workflow)
 *
 * Entrée  : msisdn, scenario_id
 * Sorties : custcode, coId, etat, dateEtat, msisdn, iccid, imei, turnover,
 *           emm, referenceEquipement, gencodeEquipement, sapEquipement,
 *           dateAchatEquipement, civiliteUtilisateur, nomUtilisateur,
 *           prenomUtilisateur, typeLigne, mode, createdAt, libelle,
 *           raisonSociale, identifiant, siren, civiliteGestionnaire,
 *           nomGestionnaire, prenomGestionnaire, emailGestionnaire,
 *           telephoneGestionnaire, marche, modele, marque, type, codetac,
 *           identified_customer, groupe, services, product_insurance,
 *           atd_mobile, techno, ej_premium, premium_account_manager,
 *           flag_list, femto, das, celfi, proPerso, supportSim, parosLink,
 *           atd, fixed_atd_info, mobile_atd_info, legalEntityId, coIdPrecedent, dateTo
 *
 * Données chargées depuis mock_mobile_lines (H2 in-memory).
 * scenario_id par défaut : S1_OK_FIXED.
 */
@Component
@ExternalTaskSubscription("mobile_workflow_topic")
public class MobileWorkflowMockWorker implements ExternalTaskHandler {

    private static final Logger log = LoggerFactory.getLogger(MobileWorkflowMockWorker.class);
    private static final String TOPIC = "mobile_workflow_topic";

    @Autowired
    private MockDataHelper mock;

    @Override
    public void execute(ExternalTask externalTask, ExternalTaskService externalTaskService) {

        String msisdn     = externalTask.getVariable("msisdn");
        String scenarioId = mock.resolveScenarioId(externalTask.getVariable("scenario_id"));

        log.info("[{}] >> Tache recue | processInstanceId={} | msisdn={} | scenario_id={}",
                TOPIC, externalTask.getProcessInstanceId(), msisdn, scenarioId);

        Map<String, Object> row          = mock.query("mock_mobile_lines", scenarioId);
        List<String>        flagList     = mock.parseStringList(row, "flag_list");
        Map<String, Object> fixedAtdInfo  = mock.parseMap(row, "fixed_atd_info");
        Map<String, Object> mobileAtdInfo = mock.parseMap(row, "mobile_atd_info");

        Map<String, Object> variables = new HashMap<>();

        // Identité ligne
        variables.put("msisdn",               msisdn != null ? msisdn : mock.str(row, "msisdn"));
        variables.put("custcode",             mock.str(row,  "custcode"));
        variables.put("coId",                 mock.str(row,  "co_id"));
        variables.put("etat",                 mock.str(row,  "etat"));
        variables.put("dateEtat",             mock.str(row,  "date_etat"));
        variables.put("coIdPrecedent",        mock.str(row,  "co_id_precedent"));
        variables.put("dateTo",               mock.str(row,  "date_to"));
        variables.put("iccid",                mock.str(row,  "iccid"));
        variables.put("imei",                 mock.str(row,  "imei"));

        // Équipement
        variables.put("referenceEquipement",  mock.str(row, "reference_equipement"));
        variables.put("gencodeEquipement",    mock.str(row, "gencode_equipement"));
        variables.put("sapEquipement",        mock.str(row, "sap_equipement"));
        variables.put("dateAchatEquipement",  mock.str(row, "date_achat_equipement"));
        variables.put("modele",               mock.str(row, "modele"));
        variables.put("marque",               mock.str(row, "marque"));
        variables.put("type",                 mock.str(row, "type_equipement"));
        variables.put("codetac",              mock.str(row, "codetac"));

        // Utilisateur
        variables.put("civiliteUtilisateur",  mock.str(row, "civilite_utilisateur"));
        variables.put("nomUtilisateur",       mock.str(row, "nom_utilisateur"));
        variables.put("prenomUtilisateur",    mock.str(row, "prenom_utilisateur"));

        // Gestionnaire
        variables.put("civiliteGestionnaire", mock.str(row, "civilite_gestionnaire"));
        variables.put("nomGestionnaire",      mock.str(row, "nom_gestionnaire"));
        variables.put("prenomGestionnaire",   mock.str(row, "prenom_gestionnaire"));
        variables.put("emailGestionnaire",    mock.str(row, "email_gestionnaire"));
        variables.put("telephoneGestionnaire",mock.str(row, "telephone_gestionnaire"));

        // Entité / marché
        variables.put("raisonSociale",        mock.str(row,  "raison_sociale"));
        variables.put("identifiant",          mock.str(row,  "identifiant"));
        variables.put("siren",                mock.str(row,  "siren"));
        variables.put("marche",               mock.str(row,  "marche"));
        variables.put("groupe",               mock.str(row,  "groupe"));
        variables.put("legalEntityId",        mock.str(row,  "legal_entity_id"));
        variables.put("turnover",             mock.str(row,  "turnover"));
        variables.put("ej_premium",           mock.bool(row, "ej_premium"));
        variables.put("premium_account_manager", mock.bool(row, "premium_account_manager"));
        variables.put("identified_customer",  mock.bool(row, "identified_customer"));

        // Ligne
        variables.put("typeLigne",            mock.str(row,  "type_ligne"));
        variables.put("mode",                 mock.str(row,  "mode_ligne"));
        variables.put("techno",               mock.str(row,  "techno"));
        variables.put("libelle",              mock.str(row,  "libelle"));
        variables.put("createdAt",            mock.str(row,  "created_at"));
        variables.put("services",             mock.str(row,  "services"));
        variables.put("product_insurance",    mock.str(row,  "product_insurance"));
        variables.put("proPerso",             mock.bool(row, "pro_perso"));
        variables.put("supportSim",           mock.str(row,  "support_sim"));
        variables.put("parosLink",            mock.str(row,  "paros_link"));

        // Flags
        variables.put("emm",                  mock.bool(row, "emm"));
        variables.put("femto",                mock.bool(row, "femto"));
        variables.put("das",                  mock.bool(row, "das"));
        variables.put("celfi",                mock.bool(row, "celfi"));
        variables.put("flag_list",            Variables.objectValue(new ArrayList<>(flagList)).serializationDataFormat("application/json").create());

        // ATD
        variables.put("atd",                  mock.str(row, "atd"));
        variables.put("atd_mobile",           mock.str(row, "atd_mobile"));
        variables.put("fixed_atd_info",       Variables.objectValue(new HashMap<>(fixedAtdInfo)).serializationDataFormat("application/json").create());
        variables.put("mobile_atd_info",      Variables.objectValue(new HashMap<>(mobileAtdInfo)).serializationDataFormat("application/json").create());

        log.info("[{}] [MOCK-OK] scenario_id={} msisdn={} -> identified_customer={} | etat={} | marche={}",
                TOPIC, scenarioId, msisdn, variables.get("identified_customer"), variables.get("etat"), variables.get("marche"));

        externalTaskService.complete(externalTask, variables);
    }
}
