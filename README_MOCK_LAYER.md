# 🎯 Mock Data Layer — Guide Complet

## TL;DR (Test rapide)

```bash
# 1. Démarrer l'app
cd camunda-engine
mvn spring-boot:run

# 2. Dans un autre terminal, lancer un process
curl -X POST http://localhost:8080/api/mock/scenario/S1_OK_FIXED

# 3. Ouvrir Cockpit
# http://localhost:8080/camunda/app/cockpit/

# 4. Cliquer sur le processInstanceId retourné
# Regarder les variables s'ajouter en temps réel dans l'onglet "Variables"
```

---

## 📋 Réponse au ticket Jira

Voir le fichier: **`MOCK_DATA_LAYER_JIRA_RESPONSE.md`** (complet avec justifications, AC, et guide d'extension)

---

## 🚀 Lancer un process en 1 clic

### Endpoint REST
```bash
curl -X POST http://localhost:8080/api/mock/scenario/S1_OK_FIXED
```

**Réponse**:
```json
{
  "processInstanceId": "abc123def456",
  "processDefinitionKey": "ff01_front_tronc_commun",
  "scenario_id": "S1_OK_FIXED",
  "scenario_description": "Lien fixe nominal + ticket cohérent",
  "msisdn": "0102030405",
  "siren": "110000015",
  "status": "RUNNING",
  "expected_behavior": "Chemin OK complet → identified_customer=TRUE → ticket_matches_msisdn=TRUE",
  "cockpitUrl": "http://localhost:8080/camunda/app/cockpit/default/#/process-instance/abc123def456",
  "h2ConsoleUrl": "http://localhost:8080/h2-console"
}
```

Cliquer sur `cockpitUrl` pour voir le process en temps réel.

---

## 🧪 Les 2 scénarios principaux pour tester

### Scénario 1: S1_OK_FIXED ✅ (Nominal)
```bash
curl -X POST http://localhost:8080/api/mock/scenario/S1_OK_FIXED
```
**Résultat attendu**: 
- Toutes les variables techniques se remplissent
- `identified_customer = TRUE`
- `ticket_matches_msisdn = TRUE`
- Le process avance sans blocage

**Données**:
- MSISDN: `0102030405`
- Ticket: `TT-2026-00001` (correspond au MSISDN)
- SIREN: `110000015`

---

### Scénario 2: S2_KO_BUSINESS ❌ (Erreur métier)
```bash
curl -X POST http://localhost:8080/api/mock/scenario/S2_KO_BUSINESS
```
**Résultat attendu**:
- Variables techniques se remplissent
- `identified_customer = TRUE` (lien existe)
- `ticket_matches_msisdn = FALSE` ⚠️ (ticket ne correspond pas)
- Le process bloque au gateway qui teste `ticket_matches_msisdn`

**Données**:
- MSISDN: `0102030405` (identifié en base)
- Ticket: `TT-9999-WRONG` (ne correspond pas au MSISDN)
- SIREN: `110000015`

---

## 📸 Screenshots à capturer pour documentation

### Screenshot 1: Cockpit — Variables techniques (après S1)

**Chemin**:
1. Copier le `cockpitUrl` de la réponse `/api/mock/scenario/S1_OK_FIXED`
2. Onglet "Variables"

**Doit montrer**:
- `identified_customer` = TRUE
- `company` = BYTEL ENTREPRISES MOCK
- `market` = PME
- `support_technique` = NBT
- `ticket` = TT-2026-00001
- `ticket_matches_msisdn` = TRUE
- `siren` = 110000015

**Légende**: 
*"Variables métier chargées automatiquement depuis la base H2. Chaque worker ajoute ses données au process instance."*

---

### Screenshot 2: H2 Console — Données mock

**Chemin**:
1. http://localhost:8080/h2-console
2. Connexion: User = `sa`, Password = vide
3. JDBC URL: `jdbc:h2:mem:camunda`
4. Query: `SELECT * FROM mock_fixed_links WHERE scenario_id='S1_OK_FIXED'`

**Doit montrer**:
- Une ligne avec: msisdn, identified_customer, company, market, support_technique, siren, ticket, etc.

**Légende**: 
*"Données mock stockées en H2 in-memory. Réinitialisées automatiquement à chaque démarrage de l'application."*

---

## ➕ Ajouter un nouveau scénario en 5 min

### Étape 1: Ajouter les données

Éditer: `src/main/resources/db/mock-data.sql`

Ajouter 2-3 INSERT (exemple pour scénario S5):
```sql
-- S5 : Mon scénario de test personnalisé
INSERT INTO mock_fixed_links (
    scenario_id, msisdn, identified_customer, company, company_group, market,
    legal_entity_id, billing_account, ej_premium,
    offer, libelle_offre, address,
    vga, collecte, degroupage, support_technique, paire, protocole_dsl,
    type_architecture, archi_backbone, gtr, plage, gti,
    constructeur_cpe, modele_cpe, aip_wan_cpe, num_serie_cpe,
    o3se_status, cloe, commissioning_date, siren, raison_sociale, numActifIdLien
) VALUES (
    'S5_MON_CAS', '0700000050', TRUE, 'MON ENTREPRISE', 'MON GROUPE', 'PME',
    'LE-CUSTOM', 'BA-CUSTOM', FALSE,
    'OFFRE-PERSO', 'MA LIBELLE', '50 RUE TEST, 75050',
    FALSE, 'COLLECTE', 'TOTAL', 'SUPPORT', 'PAIRE', 'PROTO',
    'ARCHI', 'BACKBONE', '4H', 'HO 5/7', '2H',
    'MARQUE', 'MODELE', '10.0.0.50', 'SN-CUSTOM',
    'ACTIF', 'IN_SERVICE', '2025-06-01', '888888888', 'MON ENTREPRISE', '0700000050'
);

INSERT INTO mock_tickets (
    scenario_id, ticket, ticket_msisdn, ticket_status, ticket_company,
    ticket_offer, ticket_support, ticket_nature, ticket_locality, ticket_site,
    ticket_responsible, ticket_responsible_hotline_code, ticket_responsible_team,
    ticket_dispatch, ticket_flags, ticket_opening_date,
    identified_ticket, ticket_priority, diagnostic_filled_in, ticket_matches_msisdn,
    customer_availability
) VALUES (
    'S5_MON_CAS', 'TT-CUSTOM-050', '0700000050', 'En cours', 'MON ENTREPRISE',
    'OFFRE-PERSO', 'SUPPORT', 'NATURE', 'LOCALITY', '',
    '', '', '',
    '', '', '2026-01-15',
    TRUE, 'P3', FALSE, TRUE,
    '[]'
);
```

### Étape 2: Ajouter la config au controller

Éditer: `src/main/java/.../controller/MockScenarioController.java`

Dans la méthode `getScenarioConfig()`, ajouter:
```java
case "S5_MON_CAS":
    return new ScenarioConfig(
        "0700000050",
        "888888888",
        "Ma description personnalisée",
        "Comportement attendu du scénario"
    );
```

### Étape 3: Compiler et tester

```bash
mvn clean compile
mvn spring-boot:run
```

### Étape 4: Lancer le process

```bash
curl -X POST http://localhost:8080/api/mock/scenario/S5_MON_CAS
```

---

## 📁 Fichiers clés du mock layer

```
camunda-engine/
├── src/main/resources/db/
│   ├── mock-schema.sql          ← Schéma des 5 tables
│   └── mock-data.sql             ← Données des 4 scénarios
│
├── src/main/java/.../worker/mock/
│   ├── MockDataHelper.java       ← Classe helper (query, str, bool, etc.)
│   ├── GetMsisdnDataMockWorker.java
│   ├── TicketWorkerMockWorker.java
│   ├── CheckTicketMatchesMsisdnMockWorker.java
│   ├── SearchLegalEntitiesMockWorker.java
│   ├── MobileWorkflowMockWorker.java
│   └── VerifyExistingTicketMockWorker.java
│
├── src/main/java/.../controller/
│   └── MockScenarioController.java  ← Endpoint REST pour lancer processes
│
├── src/main/resources/
│   └── application.properties    ← Config H2 + SQL init
│
├── MOCK_DATA_LAYER_JIRA_RESPONSE.md  ← Réponse complète au ticket Jira
└── README.md                         ← Ce fichier
```

---

## 🔧 Commandes utiles

```bash
# Compiler
mvn clean compile

# Compiler + Run
mvn spring-boot:run

# Compiler + Tests unitaires
mvn clean test

# Compiler + Run avec logs détaillés
mvn spring-boot:run -X

# Consulter la base H2
# http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:camunda
# User: sa, Password: (vide)

# Accéder à Cockpit
# http://localhost:8080/camunda/app/cockpit/
```

---

## ✅ Checklist avant la démo

- [ ] Application démarrée: `mvn spring-boot:run`
- [ ] Endpoint accessible: `curl -X POST http://localhost:8080/api/mock/scenario/S1_OK_FIXED`
- [ ] Cockpit accessible: http://localhost:8080/camunda/app/cockpit/
- [ ] H2 Console accessible: http://localhost:8080/h2-console
- [ ] S1_OK_FIXED teste le chemin nominal (variables chargées, pas d'erreur)
- [ ] S2_KO_BUSINESS teste le chemin métier KO (blocage au gateway)
- [ ] Screenshots capturés (Variables Cockpit + H2 Console query)

---

## 🆘 Troubleshooting

**Q: "Cannot resolve identifier 'siren'"**  
A: Démarrer une nouvelle instance de l'app (`mvn spring-boot:run`). Les données mock sont réinitalisées à chaque démarrage.

**Q: "Process definition 'ff01_front_tronc_commun' not found"**  
A: Vérifier que le BPMN est dans le classpath et déployé. Les BPMNs dans `src/main/resources/` sont auto-déployés par Camunda.

**Q: Variables n'apparaissent pas dans Cockpit**  
A: Vérifier l'onglet "Variables" dans l'instance. Les workers complètent la tâche et les variables apparaissent dynamiquement.

**Q: H2 Console retourne "User sa is not allowed to login"**  
A: Vérifier les credentials: User = `sa`, Password = vide (rien).

---

## 📖 Documentation complète

Voir **`MOCK_DATA_LAYER_JIRA_RESPONSE.md`** pour:
- Justification des choix architecturaux
- Description complète des 4 scénarios
- Comment lire les variables par étapes
- Guide d'extension (5 minutes)
- Points clés pour l'AC
