-- ============================================================
--  MOCK DATA LAYER — Schema H2 in-memory
--  Conventions :
--    - scenario_id pilote le jeu de données actif par worker
--    - Valeur par défaut si absent : S1_OK_FIXED
--    - DROP/CREATE à chaque démarrage (H2 in-memory)
-- ============================================================

DROP TABLE IF EXISTS mock_existing_tickets;
DROP TABLE IF EXISTS mock_mobile_lines;
DROP TABLE IF EXISTS mock_legal_entities;
DROP TABLE IF EXISTS mock_tickets;
DROP TABLE IF EXISTS mock_fixed_links;

-- ---- Lien fixe (worker: get_msisdn_data) --------------------
CREATE TABLE mock_fixed_links (
    scenario_id                  VARCHAR(50)  NOT NULL PRIMARY KEY,
    msisdn                       VARCHAR(30)  DEFAULT '',
    identified_customer          BOOLEAN      DEFAULT FALSE,
    company                      VARCHAR(100) DEFAULT '',
    company_group                VARCHAR(100) DEFAULT '',
    market                       VARCHAR(20)  DEFAULT '',
    legal_entity_id              VARCHAR(50)  DEFAULT '',
    billing_account              VARCHAR(50)  DEFAULT '',
    ej_premium                   BOOLEAN      DEFAULT FALSE,
    offer                        VARCHAR(100) DEFAULT '',
    libelle_offre                VARCHAR(200) DEFAULT '',
    address                      VARCHAR(200) DEFAULT '',
    vga                          BOOLEAN      DEFAULT FALSE,
    collecte                     VARCHAR(30)  DEFAULT '',
    degroupage                   VARCHAR(30)  DEFAULT '',
    support_technique            VARCHAR(30)  DEFAULT '',
    paire                        VARCHAR(20)  DEFAULT '',
    protocole_dsl                VARCHAR(20)  DEFAULT '',
    type_architecture            VARCHAR(30)  DEFAULT '',
    archi_backbone               VARCHAR(50)  DEFAULT '',
    gtr                          VARCHAR(10)  DEFAULT '',
    plage                        VARCHAR(20)  DEFAULT '',
    gti                          VARCHAR(10)  DEFAULT '',
    constructeur_cpe             VARCHAR(50)  DEFAULT '',
    modele_cpe                   VARCHAR(50)  DEFAULT '',
    aip_wan_cpe                  VARCHAR(20)  DEFAULT '',
    num_serie_cpe                VARCHAR(50)  DEFAULT '',
    constructeur_ec2             VARCHAR(50)  DEFAULT '',
    modele_ec2                   VARCHAR(50)  DEFAULT '',
    ip_ec2                       VARCHAR(20)  DEFAULT '',
    num_serie_ec2                VARCHAR(50)  DEFAULT '',
    constructeur_ec3             VARCHAR(50)  DEFAULT '',
    modele_ec3                   VARCHAR(50)  DEFAULT '',
    ip_ec3                       VARCHAR(20)  DEFAULT '',
    num_serie_ec3                VARCHAR(50)  DEFAULT '',
    constructeur_cpe_oa          VARCHAR(50)  DEFAULT '',
    modele_cpe_oa                VARCHAR(50)  DEFAULT '',
    modele_paros                 VARCHAR(50)  DEFAULT '',
    marque_paros                 VARCHAR(50)  DEFAULT '',
    o3se_status                  VARCHAR(20)  DEFAULT '',
    cloe                         VARCHAR(20)  DEFAULT '',
    atd                          VARCHAR(50)  DEFAULT '',
    commissioning_date           VARCHAR(20)  DEFAULT '',
    option_utm                   VARCHAR(50)  DEFAULT '',
    msisdn_4g                    VARCHAR(30)  DEFAULT '',
    continuity_4g                BOOLEAN      DEFAULT FALSE,
    quick_start                  BOOLEAN      DEFAULT FALSE,
    ticketing_offer              VARCHAR(50)  DEFAULT '',
    porte_collecte               VARCHAR(50)  DEFAULT '',
    flags_secondaires            VARCHAR(200) DEFAULT '',
    additional_flags             VARCHAR(200) DEFAULT '',
    wholesales_technical_offer   VARCHAR(100) DEFAULT '',
    degroupage_wholesales        VARCHAR(30)  DEFAULT '',
    wholesales_technical_support VARCHAR(30)  DEFAULT '',
    paire_wholesales             VARCHAR(20)  DEFAULT '',
    siren                            VARCHAR(20)  DEFAULT '',
    raison_sociale                   VARCHAR(200) DEFAULT '',
    numActifIdLien                   VARCHAR(50)  DEFAULT ''
);

-- ---- Ticket (workers: ticket_worker_topic, check_ticket_matches_msisdn, check_diagnostic_information)
CREATE TABLE mock_tickets (
    scenario_id                      VARCHAR(50)  NOT NULL PRIMARY KEY,
    ticket                           VARCHAR(50)  DEFAULT '',
    ticket_msisdn                    VARCHAR(30)  DEFAULT '',
    ticket_status                    VARCHAR(30)  DEFAULT '',
    ticket_company                   VARCHAR(100) DEFAULT '',
    ticket_offer                     VARCHAR(100) DEFAULT '',
    ticket_support                   VARCHAR(50)  DEFAULT '',
    ticket_nature                    VARCHAR(50)  DEFAULT '',
    ticket_locality                  VARCHAR(100) DEFAULT '',
    ticket_site                      VARCHAR(50)  DEFAULT '',
    ticket_responsible               VARCHAR(100) DEFAULT '',
    ticket_responsible_hotline_code  VARCHAR(50)  DEFAULT '',
    ticket_responsible_team          VARCHAR(50)  DEFAULT '',
    ticket_dispatch                  VARCHAR(50)  DEFAULT '',
    ticket_flags                     VARCHAR(200) DEFAULT '',
    ticket_opening_date              VARCHAR(20)  DEFAULT '',
    identified_ticket                BOOLEAN      DEFAULT FALSE,
    ticket_priority                  VARCHAR(5)   DEFAULT '',
    diagnostic_filled_in             BOOLEAN      DEFAULT FALSE,
    ticket_matches_msisdn            BOOLEAN      DEFAULT FALSE,
    customer_availability            VARCHAR(500) DEFAULT '[]'
);

-- ---- Entité légale (worker: search_legal_entities) ----------
CREATE TABLE mock_legal_entities (
    scenario_id     VARCHAR(50)  NOT NULL PRIMARY KEY,
    siren           VARCHAR(20)  DEFAULT '',
    legal_entity_id VARCHAR(50)  DEFAULT '',
    business_name   VARCHAR(100) DEFAULT '',
    group_name      VARCHAR(100) DEFAULT '',
    market          VARCHAR(20)  DEFAULT '',
    cust_code_list  VARCHAR(200) DEFAULT '[]',
    ej_premium      BOOLEAN      DEFAULT FALSE,
    search_error    VARCHAR(200) DEFAULT ''
);

-- ---- Ligne mobile (worker: mobile_workflow_topic) -----------
CREATE TABLE mock_mobile_lines (
    scenario_id              VARCHAR(50)  NOT NULL PRIMARY KEY,
    msisdn                   VARCHAR(30)  DEFAULT '',
    custcode                 VARCHAR(30)  DEFAULT '',
    co_id                    VARCHAR(30)  DEFAULT '',
    etat                     VARCHAR(5)   DEFAULT '',
    date_etat                VARCHAR(20)  DEFAULT '',
    co_id_precedent          VARCHAR(30)  DEFAULT '',
    date_to                  VARCHAR(20)  DEFAULT '',
    iccid                    VARCHAR(30)  DEFAULT '',
    imei                     VARCHAR(20)  DEFAULT '',
    reference_equipement     VARCHAR(50)  DEFAULT '',
    gencode_equipement       VARCHAR(20)  DEFAULT '',
    sap_equipement           VARCHAR(20)  DEFAULT '',
    date_achat_equipement    VARCHAR(20)  DEFAULT '',
    modele                   VARCHAR(50)  DEFAULT '',
    marque                   VARCHAR(50)  DEFAULT '',
    type_equipement          VARCHAR(20)  DEFAULT '',
    codetac                  VARCHAR(20)  DEFAULT '',
    civilite_utilisateur     VARCHAR(5)   DEFAULT '',
    nom_utilisateur          VARCHAR(50)  DEFAULT '',
    prenom_utilisateur       VARCHAR(50)  DEFAULT '',
    civilite_gestionnaire    VARCHAR(5)   DEFAULT '',
    nom_gestionnaire         VARCHAR(50)  DEFAULT '',
    prenom_gestionnaire      VARCHAR(50)  DEFAULT '',
    email_gestionnaire       VARCHAR(100) DEFAULT '',
    telephone_gestionnaire   VARCHAR(20)  DEFAULT '',
    raison_sociale           VARCHAR(100) DEFAULT '',
    identifiant              VARCHAR(30)  DEFAULT '',
    siren                    VARCHAR(20)  DEFAULT '',
    marche                   VARCHAR(20)  DEFAULT '',
    groupe                   VARCHAR(100) DEFAULT '',
    legal_entity_id          VARCHAR(50)  DEFAULT '',
    turnover                 VARCHAR(20)  DEFAULT '',
    ej_premium               BOOLEAN      DEFAULT FALSE,
    premium_account_manager  BOOLEAN      DEFAULT FALSE,
    identified_customer      BOOLEAN      DEFAULT FALSE,
    type_ligne               VARCHAR(20)  DEFAULT '',
    mode_ligne               VARCHAR(20)  DEFAULT '',
    techno                   VARCHAR(20)  DEFAULT '',
    libelle                  VARCHAR(100) DEFAULT '',
    created_at               VARCHAR(30)  DEFAULT '',
    services                 VARCHAR(200) DEFAULT '',
    product_insurance        VARCHAR(50)  DEFAULT '',
    pro_perso                BOOLEAN      DEFAULT FALSE,
    support_sim              VARCHAR(20)  DEFAULT '',
    paros_link               VARCHAR(50)  DEFAULT '',
    emm                      BOOLEAN      DEFAULT FALSE,
    femto                    BOOLEAN      DEFAULT FALSE,
    das                      BOOLEAN      DEFAULT FALSE,
    celfi                    BOOLEAN      DEFAULT FALSE,
    flag_list                VARCHAR(500) DEFAULT '[]',
    atd                      VARCHAR(50)  DEFAULT '',
    atd_mobile               VARCHAR(50)  DEFAULT '',
    fixed_atd_info           VARCHAR(500) DEFAULT '{}',
    mobile_atd_info          VARCHAR(500) DEFAULT '{}'
);

-- ---- Tickets existants (worker: verify_existing_ticket) -----
-- Plusieurs lignes possibles par (scenario_id, msisdn)
CREATE TABLE mock_existing_tickets (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    scenario_id   VARCHAR(50) NOT NULL,
    msisdn        VARCHAR(30) DEFAULT '',
    ticket_ref    VARCHAR(50) DEFAULT '',
    ticket_status VARCHAR(30) DEFAULT '',
    opened_at     VARCHAR(20) DEFAULT ''
);
CREATE INDEX idx_existing_tickets_sc_msisdn ON mock_existing_tickets(scenario_id, msisdn);
