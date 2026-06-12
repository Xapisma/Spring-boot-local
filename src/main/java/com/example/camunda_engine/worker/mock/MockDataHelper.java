package com.example.camunda_engine.worker.mock;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Helper partagé pour tous les workers mock.
 * Fournit l'accès aux tables mock H2 et des méthodes de lecture null-safe.
 *
 * Convention H2 : les clés de Map retournées par queryForMap() sont en MAJUSCULES.
 * Les méthodes str() et bool() normalisent automatiquement via toUpperCase().
 */
@Component
public class MockDataHelper {

    private static final Logger log = LoggerFactory.getLogger(MockDataHelper.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String DEFAULT_SCENARIO = "S1_OK_FIXED";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Retourne la ligne mock pour (table, scenarioId), ou une Map vide si absente.
     */
    public Map<String, Object> query(String table, String scenarioId) {
        try {
            return jdbcTemplate.queryForMap(
                    "SELECT * FROM " + table + " WHERE scenario_id = ?", scenarioId);
        } catch (EmptyResultDataAccessException e) {
            log.warn("[MockDataHelper] Aucune donnée pour table={} scenario_id={}. Valeurs par défaut appliquées.", table, scenarioId);
            return Collections.emptyMap();
        }
    }

    /**
     * Retourne toutes les lignes correspondant à (table, scenarioId, msisdn).
     */
    public List<Map<String, Object>> queryList(String table, String scenarioId, String msisdn) {
        return jdbcTemplate.queryForList(
                "SELECT * FROM " + table + " WHERE scenario_id = ? AND msisdn = ?",
                scenarioId, msisdn);
    }

    /**
     * Lecture String null-safe. Les clés H2 sont en majuscules.
     */
    public String str(Map<String, Object> row, String col) {
        Object v = row.get(col.toUpperCase());
        return v == null ? "" : v.toString();
    }

    /**
     * Lecture Boolean null-safe. Les clés H2 sont en majuscules.
     */
    public boolean bool(Map<String, Object> row, String col) {
        Object v = row.get(col.toUpperCase());
        if (v == null) return false;
        if (v instanceof Boolean) return (Boolean) v;
        return Boolean.parseBoolean(v.toString());
    }

    /**
     * Parse une colonne JSON stockée comme VARCHAR vers List&lt;String&gt;.
     * Retourne une liste vide si la colonne est absente, vide ou invalide.
     */
    public List<String> parseStringList(Map<String, Object> row, String col) {
        String json = str(row, col);
        if (json.isBlank() || "[]".equals(json.trim())) return new ArrayList<>();
        try {
            return MAPPER.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.warn("[MockDataHelper] Impossible de parser la colonne {} comme List<String> : {}", col, json);
            return new ArrayList<>();
        }
    }

    /**
     * Parse une colonne JSON stockée comme VARCHAR vers Map&lt;String, Object&gt;.
     * Retourne une Map vide si la colonne est absente, vide ou invalide.
     */
    public Map<String, Object> parseMap(Map<String, Object> row, String col) {
        String json = str(row, col);
        if (json.isBlank() || "{}".equals(json.trim())) return new HashMap<>();
        try {
            return MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.warn("[MockDataHelper] Impossible de parser la colonne {} comme Map : {}", col, json);
            return new HashMap<>();
        }
    }

    /**
     * Résout le scenario_id depuis une variable Camunda brute.
     * Retourne S1_OK_FIXED si la variable est absente ou vide.
     */
    public String resolveScenarioId(Object raw) {
        if (raw == null || raw.toString().isBlank()) return DEFAULT_SCENARIO;
        return raw.toString().trim();
    }
}
