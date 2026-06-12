package com.example.camunda_engine.config;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import javax.xml.parsers.DocumentBuilderFactory;

import org.camunda.bpm.engine.RepositoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

@Component
public class CamundaDeploymentConfig {

    private static final Logger log = LoggerFactory.getLogger(CamundaDeploymentConfig.class);
    private static final String TENANT_ID = "rflow";

    @Autowired
    private RepositoryService repositoryService;

    @EventListener(ApplicationReadyEvent.class)
    public void deployWithTenant() throws Exception {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

        // --- 1. Déployer tous les vrais BPMNs ---
        Set<String> deployedProcessIds = new HashSet<>();
        Set<String> calledElements = new HashSet<>();
        Set<String> calledDecisions = new HashSet<>();

        int count = 0;
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true); // nécessaire pour getElementsByTagNameNS

        Resource[] bpmnResources = resolver.getResources("classpath:bpmn/*.bpmn");
        for (Resource resource : bpmnResources) {
            String filename = resource.getFilename();
            if (filename == null || filename.equals("poc_worker_demo.bpmn")) continue;

            byte[] bytes = resource.getInputStream().readAllBytes();
            bytes = sanitizeXmlBytes(bytes); // Tronquer au premier </definitions>

            // Extraire process IDs et calledElements depuis ce BPMN (DOM)
            Set<String> fileProcessIds = new HashSet<>();
            try {
                Document doc = dbf.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));
                // Utiliser "*" comme namespace pour trouver quelle que soit le préfixe (bpmn:process, process, etc.)
                NodeList processes = doc.getElementsByTagNameNS("*", "process");
                for (int i = 0; i < processes.getLength(); i++) {
                    String id = processes.item(i).getAttributes().getNamedItem("id") != null
                            ? processes.item(i).getAttributes().getNamedItem("id").getNodeValue() : null;
                    if (id != null) fileProcessIds.add(id);
                }
                NodeList callActivities = doc.getElementsByTagNameNS("*", "callActivity");
                for (int i = 0; i < callActivities.getLength(); i++) {
                    org.w3c.dom.Node ce = callActivities.item(i).getAttributes().getNamedItem("calledElement");
                    if (ce != null) calledElements.add(ce.getNodeValue());
                }
                // Extraire les références DMN des businessRuleTask
                NodeList businessRuleTasks = doc.getElementsByTagNameNS("*", "businessRuleTask");
                for (int i = 0; i < businessRuleTasks.getLength(); i++) {
                    org.w3c.dom.NamedNodeMap attrs = businessRuleTasks.item(i).getAttributes();
                    for (int j = 0; j < attrs.getLength(); j++) {
                        String attrName = attrs.item(j).getLocalName();
                        if ("decisionRef".equals(attrName)) {
                            calledDecisions.add(attrs.item(j).getNodeValue());
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("[DEPLOY] Impossible de parser {}: {}", filename, e.getMessage());
            }

            try {
                repositoryService.createDeployment()
                        .tenantId(TENANT_ID)
                        .name(filename)
                        .addInputStream(filename, new ByteArrayInputStream(bytes))
                        .deploy();
                deployedProcessIds.addAll(fileProcessIds);
                log.debug("[DEPLOY] {} -> tenant={}", filename, TENANT_ID);
                count++;
            } catch (Exception e) {
                log.warn("[DEPLOY] SKIP {} - erreur de parsing Camunda : {}", filename, e.getMessage());
            }
        }
        log.info("[DEPLOY] {} BPMN(s) réels déployés sous tenant '{}'", count, TENANT_ID);

        // --- 2. Déployer tous les vrais DMNs ---
        Set<String> deployedDecisionIds = new HashSet<>();
        int dmnCount = 0;
        Resource[] dmnResources = resolver.getResources("classpath:dmn/*.dmn");
        for (Resource resource : dmnResources) {
            String filename = resource.getFilename();
            if (filename == null) continue;
            byte[] bytes = resource.getInputStream().readAllBytes();
            bytes = sanitizeXmlBytes(bytes); // Tronquer au premier </definitions>

            // Extraire decision IDs depuis ce DMN (DOM)
            Set<String> fileDecisionIds = new HashSet<>();
            try {
                Document doc = dbf.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));
                NodeList decisions = doc.getElementsByTagName("decision");
                for (int i = 0; i < decisions.getLength(); i++) {
                    org.w3c.dom.Node idAttr = decisions.item(i).getAttributes().getNamedItem("id");
                    if (idAttr != null) fileDecisionIds.add(idAttr.getNodeValue());
                }
            } catch (Exception e) {
                log.warn("[DEPLOY-DMN] Impossible de parser {}: {}", filename, e.getMessage());
            }

            try {
                repositoryService.createDeployment()
                        .tenantId(TENANT_ID)
                        .name(filename)
                        .addInputStream(filename, new ByteArrayInputStream(bytes))
                        .deploy();
                deployedDecisionIds.addAll(fileDecisionIds);
                log.debug("[DEPLOY-DMN] {} -> tenant={}", filename, TENANT_ID);
                dmnCount++;
            } catch (Exception e) {
                log.warn("[DEPLOY-DMN] SKIP {} - erreur : {}", filename, e.getMessage());
            }
        }
        if (dmnCount > 0) {
            log.info("[DEPLOY-DMN] {} DMN(s) réels déployés sous tenant '{}'", dmnCount, TENANT_ID);
        }

        // --- 3. Vérification des dépendances BPMN/DMN manquantes ---
        Set<String> missingCalledElements = new HashSet<>(calledElements);
        missingCalledElements.removeAll(deployedProcessIds);
        for (String processId : missingCalledElements) {
            log.debug("[MISSING-BPMN] calledElement '{}' référencé mais non déployé sous tenant '{}'", processId, TENANT_ID);
        }

        Set<String> missingDecisionKeys = new HashSet<>(calledDecisions);
        missingDecisionKeys.removeIf(decisionKey -> decisionKey == null || decisionKey.isBlank() || deployedDecisionIds.contains(decisionKey));
        for (String decisionKey : missingDecisionKeys) {
            log.debug("[MISSING-DMN] decisionRef '{}' référencé mais non déployé sous tenant '{}'", decisionKey, TENANT_ID);
        }

        log.info("[DEPLOY] Résumé tenant='{}' : {} BPMN, {} DMN, {} calledElement manquant(s), {} decisionRef manquant(s)",
                TENANT_ID,
                deployedProcessIds.size(),
                deployedDecisionIds.size(),
                missingCalledElements.size(),
                missingDecisionKeys.size());
    }

    /**
     * Tronque un fichier BPMN/XML qui contient plusieurs documents XML concaténés
     * en ne gardant que le premier (jusqu'à la première </definitions>).
     */
    private byte[] sanitizeXmlBytes(byte[] bytes) {
        String content = new String(bytes, StandardCharsets.UTF_8);
        // Trouver la fin du premier document XML (</definitions> ou </bpmn:definitions>)
        int endIdx = -1;
        for (String tag : new String[]{"</bpmn:definitions>", "</definitions>"}) {
            int idx = content.indexOf(tag);
            if (idx != -1) {
                endIdx = idx + tag.length();
                break;
            }
        }
        if (endIdx != -1 && endIdx < content.length()) {
            log.debug("[DEPLOY] Contenu XML supplémentaire détecté et tronqué après position {}", endIdx);
            return content.substring(0, endIdx).getBytes(StandardCharsets.UTF_8);
        }
        return bytes;
    }

}
