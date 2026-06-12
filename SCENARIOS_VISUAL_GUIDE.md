# 📊 Scénarios Mock — Guide visuel

## Scénario S1: OK_FIXED ✅

```
┌─────────────────────────────────────────────────────────┐
│ Process: FF 0.1 Front Tronc Commun                      │
│ Scenario: S1_OK_FIXED                                   │
│ MSISDN: 0102030405                                      │
│ SIREN: 110000015                                        │
│ Expected: CHEMIN COMPLET SANS BLOCAGE                   │
└─────────────────────────────────────────────────────────┘

START
  ↓
[GetMsisdnDataMockWorker]
  ├─ Query: SELECT * FROM mock_fixed_links WHERE scenario_id='S1_OK_FIXED'
  ├─ Output: identified_customer=TRUE ✅
  ├─ Output: company=BYTEL ENTREPRISES MOCK
  ├─ Output: market=PME
  ├─ Output: support_technique=NBT
  ├─ Output: siren=110000015
  └─ Output: raison_sociale=BYTEL ENTREPRISES MOCK
  
  ↓ [Gateway: identified_customer == TRUE?] ✅
  
[Type de demande → TicketWorkerMockWorker]
  ├─ Query: SELECT * FROM mock_tickets WHERE scenario_id='S1_OK_FIXED'
  ├─ Output: ticket=TT-2026-00001
  ├─ Output: ticket_status=En cours
  ├─ Output: ticket_matches_msisdn=TRUE ✅
  ├─ Output: diagnostic_filled_in=FALSE
  └─ Output: identified_ticket=TRUE
  
  ↓ [Gateway: ticket_matches_msisdn == TRUE?] ✅
  
[CheckDiagnosticInformationMockWorker]
  ├─ Query: SELECT diagnostic_filled_in FROM mock_tickets WHERE scenario_id='S1_OK_FIXED'
  └─ Output: diagnostic_filled_in=FALSE
  
  ↓ [Gateway: diagnostic_filled_in == TRUE?] ❌ → brancher à handling diagnostic manquant
  
[... Continue workflow ...]
  
  ↓
END ✅ (Succès complet)

VARIABLES EN SORTIE:
- identified_customer = TRUE
- company = BYTEL ENTREPRISES MOCK
- market = PME
- support_technique = NBT
- ticket = TT-2026-00001
- ticket_status = En cours
- ticket_matches_msisdn = TRUE ✅
- siren = 110000015
```

---

## Scénario S2: KO_BUSINESS ❌

```
┌─────────────────────────────────────────────────────────┐
│ Process: FF 0.1 Front Tronc Commun                      │
│ Scenario: S2_KO_BUSINESS                                │
│ MSISDN: 0102030405 (IDENTIFIÉ)                          │
│ SIREN: 110000015                                        │
│ Expected: BLOCAGE MÉTIER AU GATEWAY TICKET_MATCHES     │
└─────────────────────────────────────────────────────────┘

START
  ↓
[GetMsisdnDataMockWorker]
  ├─ Query: SELECT * FROM mock_fixed_links WHERE scenario_id='S2_KO_BUSINESS'
  ├─ Output: identified_customer=TRUE ✅ (client trouvé)
  ├─ Output: company=BYTEL ENTREPRISES MOCK
  ├─ Output: market=PME
  ├─ Output: support_technique=NBT
  ├─ Output: siren=110000015
  └─ Output: raison_sociale=BYTEL ENTREPRISES MOCK
  
  ↓ [Gateway: identified_customer == TRUE?] ✅ (Passe)
  
[Type de demande → TicketWorkerMockWorker]
  ├─ Query: SELECT * FROM mock_tickets WHERE scenario_id='S2_KO_BUSINESS'
  ├─ Output: ticket=TT-9999-WRONG
  ├─ Output: ticket_status=Nouveau
  ├─ Output: ticket_msisdn='' ⚠️ (MISMATCH!)
  ├─ Output: ticket_matches_msisdn=FALSE ❌ (NE CORRESPOND PAS)
  ├─ Output: diagnostic_filled_in=FALSE
  └─ Output: identified_ticket=FALSE
  
  ↓ [Gateway: ticket_matches_msisdn == TRUE?] ❌ BLOQUE ICI
  
┌─────────────────────────────┐
│ INCIDENT / ERREUR MÉTIER    │
│ Raison: Ticket mismatch     │
│ Token bloqué au gateway     │
│ Action requise: Manuel      │
└─────────────────────────────┘

VARIABLES AU BLOCAGE:
- identified_customer = TRUE ✅ (mais...)
- company = BYTEL ENTREPRISES MOCK
- ticket = TT-9999-WRONG ⚠️ (mauvais ticket)
- ticket_matches_msisdn = FALSE ❌ (RAISON DU BLOCAGE)
- siren = 110000015
```

---

## Fluxe général (tous scénarios)

```
                    ┌─────────────────────────┐
                    │   FF 0.1 Front Tronc    │
                    │     Commun Process      │
                    └────────────┬────────────┘
                                 │
                   ┌─────────────┴─────────────┐
                   ▼                           ▼
            ┌─────────────┐          ┌──────────────┐
            │  S1_OK_FIXED│          │ S2_KO_BUSINESS│
            │    (Nominal)│          │   (Métier KO) │
            └──────┬──────┘          └───────┬──────┘
                   │                         │
        ┌──────────┴──────────┐         ┌────┴─────────┐
        ▼                     ▼         ▼               ▼
   ┌─────────┐         ┌─────────┐  ┌────────┐  ┌──────────┐
   │ GetData │         │ GetData │  │Identify│  │GetData   │
   │ OK ✅  │         │  OK ✅  │  │  FALSE │  │  OK ✅   │
   └────┬────┘         └────┬────┘  └────┬───┘  └────┬─────┘
        │                   │            │           │
        ▼                   ▼            ▼           ▼
    ┌─────────┐         ┌────────┐  ┌────────┐  ┌─────────┐
    │ Ticket  │         │Ticket  │  │ Gestion│  │ Ticket  │
    │ Check ✅│         │ Check  │  │ Mobile │  │ Check ❌│
    │ Match   │         │ Match❌│  │  Spec  │  │Mismatch │
    └────┬────┘         └───┬────┘  └────────┘  └─────────┘
         │                  │
         ▼                  ▼
    ┌─────────┐         ┌────────┐
    │ Diagnostic│       │ INCIDENT│
    │ Check   │         │  MÉTIER │
    └────┬────┘         └────────┘
         │
         ▼
    ┌─────────┐
    │ Workflow │
    │Continue  │
    │  → END   │
    └──────────┘
```

---

## Mapping: Scénarios → Workers → Tables

```
┌─────────────────────────────────────────────────────────┐
│                   S1_OK_FIXED                           │
│             (Lien fixe nominal)                         │
└─────────────────────────────────────────────────────────┘
  ↓
┌─────────────────────────────────────────────────────────┐
│ Worker: GetMsisdnDataMockWorker                         │
│ Table:  mock_fixed_links                                │
│ WHERE:  scenario_id = 'S1_OK_FIXED'                    │
│ Variables out: identified_customer, company, market...  │
└─────────────────────────────────────────────────────────┘
  ↓
┌─────────────────────────────────────────────────────────┐
│ Worker: TicketWorkerMockWorker                          │
│ Table:  mock_tickets                                    │
│ WHERE:  scenario_id = 'S1_OK_FIXED'                    │
│ Variables out: ticket, ticket_matches_msisdn=TRUE      │
└─────────────────────────────────────────────────────────┘
  ↓
┌─────────────────────────────────────────────────────────┐
│ [Gateway: ticket_matches_msisdn == TRUE?]               │
│ → TRUE: Continue                                         │
│ → FALSE: Incident (S2)                                  │
└─────────────────────────────────────────────────────────┘

─────────────────────────────────────────────────────────

┌─────────────────────────────────────────────────────────┐
│                  S2_KO_BUSINESS                         │
│           (Lien fixe + ticket KO)                       │
└─────────────────────────────────────────────────────────┘
  ↓
[Même que S1 jusqu'au TicketWorkerMockWorker]
  ↓
┌─────────────────────────────────────────────────────────┐
│ Worker: TicketWorkerMockWorker                          │
│ Table:  mock_tickets                                    │
│ WHERE:  scenario_id = 'S2_KO_BUSINESS'                │
│ Variables out: ticket, ticket_matches_msisdn=FALSE ❌  │
└─────────────────────────────────────────────────────────┘
  ↓
┌─────────────────────────────────────────────────────────┐
│ [Gateway: ticket_matches_msisdn == TRUE?]               │
│ → FALSE: INCIDENT MÉTIER ❌                             │
└─────────────────────────────────────────────────────────┘
```

---

## Données mock par scénario

```
╔═════════════════════════════════════════════════════════════════════╗
║ Scénario    │ MSISDN      │ Customer │ Ticket         │ Match?     ║
╠═════════════════════════════════════════════════════════════════════╣
║ S1_OK_FIXED │ 0102030405  │ TRUE ✅  │ TT-2026-00001  │ TRUE ✅   ║
║ S2_KO_BUSINESS
             │ 0102030405  │ TRUE ✅  │ TT-9999-WRONG  │ FALSE ❌  ║
║ S3_OK_MOBILE_ENTITY (mobile)
             │ 0600000001  │ TRUE ✅  │ (mobile flow)  │ N/A        ║
║ S4_KO_EXISTING_TT
             │ 0102030405  │ TRUE ✅  │ (existing TT)  │ TRUE ✅   ║
║             │             │ (mais existing=TRUE) │ → BLOCKED ║
╚═════════════════════════════════════════════════════════════════════╝
```

---

## Checklist de test pour chaque scénario

### S1: OK_FIXED ✅

- [ ] Endpoint: `curl -X POST http://localhost:8080/api/mock/scenario/S1_OK_FIXED`
- [ ] Process instance created
- [ ] Cockpit: Variables section shows:
  - [ ] `identified_customer = true`
  - [ ] `company = BYTEL ENTREPRISES MOCK`
  - [ ] `ticket = TT-2026-00001`
  - [ ] `ticket_matches_msisdn = true`
  - [ ] `siren = 110000015`
- [ ] Process avance sans blocage (peut atteindre d'autres workers)

### S2: KO_BUSINESS ❌

- [ ] Endpoint: `curl -X POST http://localhost:8080/api/mock/scenario/S2_KO_BUSINESS`
- [ ] Process instance created
- [ ] Cockpit: Variables section shows:
  - [ ] `identified_customer = true`
  - [ ] `ticket = TT-9999-WRONG`
  - [ ] `ticket_matches_msisdn = false` ← KEY
- [ ] Process bloque au gateway `ticket_matches_msisdn == true?`
- [ ] Token visible dans Cockpit (frozen at gateway)

---

## Commandes de test rapide

```bash
# Terminal 1: Démarrer l'app
cd camunda-engine
mvn spring-boot:run

# Terminal 2: Tester S1
curl -X POST http://localhost:8080/api/mock/scenario/S1_OK_FIXED | jq .

# Copier le processInstanceId
# Aller à: http://localhost:8080/camunda/app/cockpit/default/#/process-instance/{ID}
# Voir les variables s'ajouter en temps réel

# Terminal 2: Tester S2
curl -X POST http://localhost:8080/api/mock/scenario/S2_KO_BUSINESS | jq .

# Voir le processus s'arrêter au gateway
```

---

## Troubleshooting visuel

```
Symptôme: "Variables apparaissent pas dans Cockpit"
  → Solution: Attendre 1-2 sec pour que le worker complète
  → Vérifier: Onglet "Variables" (pas "Details")
  → Recharger: F5 page Cockpit

Symptôme: "Gateway ne bloque pas pour S2"
  → Vérifier: ticket_matches_msisdn = false
  → Vérifier: BPMN condition est bien `#{ticket_matches_msisdn == true}`
  → Redémarrer: mvn spring-boot:run (réinitialiser H2)

Symptôme: "Process instance pas créé"
  → Vérifier: Application running sur http://localhost:8080
  → Vérifier: BPMN ff01_front_tronc_commun est déployé
  → Logs: mvn spring-boot:run -X (mode verbose)
```
