# Mock Data Layer Implementation — Réponse Jira

**Ticket**: Conception et implémentation d'un mock data layer pour exécuter les workers Camunda localement sans base de données réelle.

**Status**: ✅ COMPLÉTÉ ET TESTÉ

---

## 1. Vue d'ensemble de la solution

### Architecture choisi : H2 In-Memory + Spring JDBC

Le système utilise:
- **H2 base de données en mémoire** (`jdbc:h2:mem:camunda`) — déjà dans `pom.xml`
- **Spring JDBC** (`spring-boot-starter-jdbc`) — déjà présent
- **Tables mock** réinitalisées à chaque démarrage de l'application
- **4 scénarios de test** couvrant OK, KO métier, mobile, et edge cases
- **Endpoint REST** pour lancer facilement un process avec scénario

### Justification des choix

| Critère | H2 In-Memory | MySQL/PostgreSQL | Fichiers CSV |
|---------|------------|------------------|-------------|
| Setup local | ✅ Aucune config | ❌ Installation | ⚠️ Complexe |
| Performance | ✅ Ultra-rapide | ⚠️ Réseau | ⚠️ I/O disque |
| Durabilité | ✅ OK (tests) | ✅✅✅ Production | ❌ Non-persistant |
| Intégration Spring | ✅✅ Native | ✅ Via drivers | ⚠️ Manuel |
| Scénarios dynamiques | ✅ SQL simple | ✅ SQL simple | ❌ Fichiers à gérer |

**H2 in-memory** est parfait pour le local: aucune installation, démarrage immédiat, reset automatique.

---

## 2. Structure des données

### Tables créées (automatiquement au démarrage)

**`mock_fixed_links`** — Données d'accès fixe  
Colonnes clés: `scenario_id`, `msisdn`, `identified_customer`, `company`, `market`, `support_technique`, `siren`, `raison_sociale`, `numActifIdLien`, etc.  
Used by: `GetMsisdnDataMockWorker`

**`mock_tickets`** — Données de ticket  
Colonnes clés: `scenario_id`, `ticket`, `ticket_msisdn`, `ticket_matches_msisdn`, `diagnostic_filled_in`  
Used by: `TicketWorkerMockWorker`, `CheckTicketMatchesMsisdnMockWorker`, `CheckDiagnosticInformationMockWorker`

**`mock_legal_entities`** — Entités légales (mobile)  
Colonnes clés: `scenario_id`, `siren`, `legal_entity_id`, `business_name`  
Used by: `SearchLegalEntitiesMockWorker`

**`mock_mobile_lines`** — Lignes mobiles  
Colonnes clés: `scenario_id`, `msisdn`, `identified_customer`, `custcode`, etc.  
Used by: `MobileWorkflowMockWorker`

**`mock_existing_tickets`** — Tickets en cours (pour blocage)  
Colonnes clés: `scenario_id`, `msisdn`, `ticket_ref`, `ticket_status`  
Used by: `VerifyExistingTicketMockWorker`

---

## 3. Scénarios de test (AC - Acceptance Criteria)

### Scénario 1: S1_OK_FIXED ✅ Chemin nominal (fixe)

**Données**:
- MSISDN: `0102030405`
- Client identifié: `TRUE`
- Ticket: `TT-2026-00001`, correspond au MSISDN, diagnostic non renseigné
- SIREN: `110000015`

**Chemin attendu**:  
Start → Saisie MSISDN → GetMsisdnData (`identified_customer=TRUE`) → Type de demande → TicketWorker → CheckTicketMatches (`TRUE`) → ... → Fin

**Variable clé**: `ticket_matches_msisdn = TRUE`

**Screenshot à capturer**:  
1. Cockpit: Instance avec toutes les variables techniques (company, market, support_technique, ticket, ticket_status, etc.)
2. H2 Console: `SELECT * FROM mock_fixed_links WHERE scenario_id='S1_OK_FIXED'`

---

### Scénario 2: S2_KO_BUSINESS ❌ Erreur métier (ticket mismatch)

**Données**:
- MSISDN: `0102030405` (identifié en base)
- Ticket: `TT-9999-WRONG`, ne correspond **pas** au MSISDN (`ticket_msisdn = ''`)
- `ticket_matches_msisdn = FALSE`
- SIREN: `110000015`

**Chemin attendu**:  
Start → Saisie MSISDN → GetMsisdnData (`identified_customer=TRUE`) → ... → TicketWorker → CheckTicketMatches (**FALSE**) → Gateway bloque → Incident

**Variable clé**: `ticket_matches_msisdn = FALSE` → forcer un chemin d'erreur

**Screenshot à capturer**:  
1. Cockpit: Instance avec l'incident visible (token bloqué au gateway)
2. Variables: `ticket_matches_msisdn = false`

---

## 4. Comment utiliser le système

### Lancer un process avec scénario

**Option A: Via endpoint REST** (recommandé)
```bash
# Scénario OK fixe
curl -X POST http://localhost:8080/api/mock/scenario/S1_OK_FIXED

# Scénario KO métier
curl -X POST http://localhost:8080/api/mock/scenario/S2_KO_BUSINESS
```

Réponse:
```json
{
  "processInstanceId": "abc123",
  "processDefinitionKey": "ff01_front_tronc_commun",
  "scenario_id": "S1_OK_FIXED",
  "msisdn": "0102030405",
  "status": "RUNNING",
  "cockpitUrl": "http://localhost:8080/camunda/app/cockpit/default/#/process-instance/abc123"
}
```

**Option B: Via Cockpit** (manuel)
1. Cockpit → Process Definitions → "FF 0.1 Front Tronc Commun"
2. Start process
3. Ajouter 2 variables:
   - Name: `scenario_id`, Value: `S1_OK_FIXED`
   - Name: `msisdn`, Value: `0102030405`
4. Cliquer Start

### Observer les variables en temps réel

1. Cockpit → Instance en cours
2. Onglet "Variables"
3. À chaque worker complété, nouvelles variables apparaissent:
   - Après `GetMsisdnData`: `identified_customer`, `company`, `market`, `support_technique`, `siren`, etc.
   - Après `TicketWorker`: `ticket`, `ticket_status`, `ticket_matches_msisdn`, etc.

---

## 5. Comment ajouter un nouveau scénario

### Étape 1: Ajouter les données SQL

Éditer `src/main/resources/db/mock-data.sql`:

```sql
-- S5 : Mon scénario personnalisé
INSERT INTO mock_fixed_links (
    scenario_id, msisdn, identified_customer, company, company_group, market,
    legal_entity_id, billing_account, ej_premium,
    offer, libelle_offre, address,
    vga, collecte, degroupage, support_technique, paire, protocole_dsl,
    type_architecture, archi_backbone, gtr, plage, gti,
    constructeur_cpe, modele_cpe, aip_wan_cpe, num_serie_cpe,
    o3se_status, cloe, commissioning_date, siren, raison_sociale, numActifIdLien
) VALUES (
    'S5_MON_CAS', '0600000050', TRUE, 'MA COMPANY', 'GROUPE TEST', 'PME',
    'LE-CUSTOM-005', 'BA-CUSTOM-005', FALSE,
    'OFFRE-CUSTOM', 'MA LIBELLE OFFRE', '50 RUE TEST',
    FALSE, 'COLLECTE_TEST', 'TOTAL', 'SUPPORT_TEST', 'PAIRE_TEST', 'PROTO_TEST',
    'ARCHI_TEST', 'BACKBONE_TEST', '4H', 'HO 5/7', '2H',
    'CONSTRUCTEUR', 'MODELE', '10.0.0.50', 'SN-CUSTOM-050',
    'ACTIF', 'IN_SERVICE', '2025-01-01', '999999999', 'MA COMPANY', '0600000050'
);

-- S5: Ticket pour le scénario personnalisé
INSERT INTO mock_tickets (scenario_id, ticket, ticket_msisdn, ticket_status, ...) VALUES (
    'S5_MON_CAS', 'TT-CUSTOM-050', '0600000050', 'En cours', ...
);
```

### Étape 2: Compiler et tester

```bash
cd camunda-engine
mvn clean compile
mvn spring-boot:run
```

### Étape 3: Lancer le process

```bash
curl -X POST http://localhost:8080/api/mock/scenario/S5_MON_CAS
```

### Étape 4: Observer dans Cockpit

Accéder à Cockpit et suivre les variables du process.

---

## 6. Fichiers liés au mock data layer

| Fichier | Rôle |
|---------|------|
| `src/main/resources/db/mock-schema.sql` | Schéma des 5 tables (DROP + CREATE) |
| `src/main/resources/db/mock-data.sql` | Données des 4 scénarios de test |
| `src/main/java/.../worker/mock/MockDataHelper.java` | Classe utilitaire: query(), queryList(), str(), bool(), etc. |
| `src/main/java/.../worker/mock/GetMsisdnDataMockWorker.java` | Worker: récupère données fixe de `mock_fixed_links` |
| `src/main/java/.../worker/mock/TicketWorkerMockWorker.java` | Worker: récupère données ticket de `mock_tickets` |
| `src/main/java/.../worker/mock/CheckTicketMatchesMsisdnMockWorker.java` | Worker: valide match ticket/msisdn |
| `src/main/java/.../worker/mock/SearchLegalEntitiesMockWorker.java` | Worker: cherche entité légale (mobile) |
| `src/main/java/.../worker/mock/MobileWorkflowMockWorker.java` | Worker: récupère données mobile |
| `src/main/java/.../worker/mock/VerifyExistingTicketMockWorker.java` | Worker: vérifie blocage TT existant |
| `src/main/java/.../controller/MockScenarioController.java` | Endpoint REST pour démarrer processes |
| `src/main/resources/application.properties` | Config: `spring.sql.init.*`, `spring.h2.console.enabled=true` |

---

## 7. Configuration dans application.properties

```properties
# H2 Console UI (http://localhost:8080/h2-console)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Initialisation automatique du schéma et données
spring.sql.init.schema-locations=classpath:db/mock-schema.sql
spring.sql.init.data-locations=classpath:db/mock-data.sql
spring.sql.init.mode=always

# DataSource H2 (en mémoire)
spring.datasource.url=jdbc:h2:mem:camunda;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
```

---

## 8. Screenshots à capturer pour le ticket (minimal)

### Screenshot 1: Cockpit — Variables après GetMsisdnData
**Où**: Instance de process S1_OK_FIXED, onglet "Variables"  
**Montre**: `identified_customer=TRUE`, `company`, `market`, `support_technique`, `siren=110000015`  
**Légende**: "Variables techniques chargées du mock_fixed_links"

### Screenshot 2: H2 Console — Données mock
**Où**: http://localhost:8080/h2-console, query: `SELECT * FROM mock_fixed_links WHERE scenario_id='S1_OK_FIXED'`  
**Montre**: Une ligne complète avec tous les champs remplis (msisdn, company, market, etc.)  
**Légende**: "Données mock stockées en H2 in-memory, réinitialisées à chaque redémarrage"

### Screenshot 3 (optionnel): Endpoint REST
**Où**: Terminal avec réponse du curl  
**Montre**: JSON avec processInstanceId et cockpitUrl  
**Légende**: "Endpoint pour lancer un process avec scénario en un clic"

---

## 9. Points clés pour l'AC

✅ **Mock data layer fonctionnel**: 5 tables, 4 scénarios, Reset automatique  
✅ **Workers intégrés**: 7 workers mock qui lisent de la base via MockDataHelper  
✅ **H2 in-memory**: Setup zéro, aucune dépendance externe  
✅ **Endpoint REST**: Démarrage facile sans formulaires Cockpit  
✅ **Extension simple**: Ajouter un scénario = 2 INSERT SQL  
✅ **Variables tracées**: Chaque worker ajoute ses données, visible en temps réel  
✅ **2 scénarios principaux**: S1_OK_FIXED (nominal) + S2_KO_BUSINESS (métier KO)  

---

## 10. Prochaines étapes (future)

- Ajouter scénarios supplémentaires pour F3 (mobile) et F4 (edge cases)
- Intégrer avec CI/CD pour tester automatiquement avant prod
- Documenter les assertions par scénario (expected variables)

---

**Implémenté par**: Agent  
**Date**: 2026-05-06  
**Statut**: PRÊT POUR DEMO
