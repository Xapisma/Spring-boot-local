-- ============================================================
--  MOCK DATA — Jeux de données par scénario
--
--  S1_OK_FIXED         : Lien fixe nominal + ticket cohérent           → chemin OK complet
--  S2_KO_BUSINESS      : Lien fixe identifié + ticket KO (mismatch)   → erreur métier ticket
--  S3_OK_MOBILE_ENTITY : Entité légale + ligne mobile nominale         → chemin OK mobile
--  S4_KO_EXISTING_TT   : Lien fixe identifié + TT déjà en cours       → blocage verify_existing_ticket
--
--  Pour ajouter un scénario : ajouter les INSERT correspondants,
--  puis passer scenario_id=<valeur> au démarrage du process.
-- ============================================================

-- ============================================================
--  mock_fixed_links
-- ============================================================

-- S1 : lien fixe nominal
INSERT INTO mock_fixed_links (
    scenario_id, msisdn, identified_customer, company, company_group, market,
    legal_entity_id, billing_account, ej_premium,
    offer, libelle_offre, address,
    vga, collecte, degroupage, support_technique, paire, protocole_dsl,
    type_architecture, archi_backbone, gtr, plage, gti,
    constructeur_cpe, modele_cpe, aip_wan_cpe, num_serie_cpe,
    o3se_status, cloe, commissioning_date, siren, raison_sociale, numActifIdLien
) VALUES (
    'S1_OK_FIXED', '0102030405', TRUE, 'BYTEL ENTREPRISES MOCK', 'BOUYGUES TELECOM', 'PME',
    'LE-MOCK-001', 'BA-MOCK-001', FALSE,
    'LPT-FIXED-10240-1024-E-9C', 'SDSL PRO 10M ENTREPRISES', '12 RUE DE LA PAIX, 75001 PARIS',
    FALSE, 'FTTO', 'TOTAL', 'NBT', 'MONO', 'EFM',
    'ETHERNET', 'ETHERNET_PE', '4H', 'HO 5/7', '4H',
    'Cisco', 'RV345P', '10.0.0.1', 'SN-MOCK-CPE-001',
    'ACTIF', 'IN_SERVICE', '2021-05-20', '110000015', 'BYTEL ENTREPRISES MOCK', '0102030405'
);

-- S2 : lien fixe identifié mais ticket KO — données fixe identiques à S1
INSERT INTO mock_fixed_links (
    scenario_id, msisdn, identified_customer, company, company_group, market,
    legal_entity_id, billing_account, ej_premium,
    offer, libelle_offre, address,
    vga, collecte, degroupage, support_technique, paire, protocole_dsl,
    type_architecture, archi_backbone, gtr, plage, gti,
    constructeur_cpe, modele_cpe, aip_wan_cpe, num_serie_cpe,
    o3se_status, cloe, commissioning_date, siren, raison_sociale, numActifIdLien
) VALUES (
    'S2_KO_BUSINESS', '0102030405', TRUE, 'BYTEL ENTREPRISES MOCK', 'BOUYGUES TELECOM', 'PME',
    'LE-MOCK-001', 'BA-MOCK-001', FALSE,
    'LPT-FIXED-10240-1024-E-9C', 'SDSL PRO 10M ENTREPRISES', '12 RUE DE LA PAIX, 75001 PARIS',
    FALSE, 'FTTO', 'TOTAL', 'NBT', 'MONO', 'EFM',
    'ETHERNET', 'ETHERNET_PE', '4H', 'HO 5/7', '4H',
    'Cisco', 'RV345P', '10.0.0.1', 'SN-MOCK-CPE-001',
    'ACTIF', 'IN_SERVICE', '2021-05-20', '110000015', 'BYTEL ENTREPRISES MOCK', '0102030405'
);

-- S4 : lien fixe identifié mais TT déjà en cours
INSERT INTO mock_fixed_links (
    scenario_id, msisdn, identified_customer, company, company_group, market,
    legal_entity_id, billing_account, ej_premium,
    offer, libelle_offre, address,
    vga, collecte, degroupage, support_technique, paire, protocole_dsl,
    type_architecture, archi_backbone, gtr, plage, gti,
    constructeur_cpe, modele_cpe, aip_wan_cpe, num_serie_cpe,
    o3se_status, cloe, commissioning_date, siren, raison_sociale, numActifIdLien
) VALUES (
    'S4_KO_EXISTING_TT', '0102030405', TRUE, 'BYTEL ENTREPRISES MOCK', 'BOUYGUES TELECOM', 'PME',
    'LE-MOCK-001', 'BA-MOCK-001', FALSE,
    'LPT-FIXED-10240-1024-E-9C', 'SDSL PRO 10M ENTREPRISES', '12 RUE DE LA PAIX, 75001 PARIS',
    FALSE, 'FTTO', 'TOTAL', 'NBT', 'MONO', 'EFM',
    'ETHERNET', 'ETHERNET_PE', '4H', 'HO 5/7', '4H',
    'Cisco', 'RV345P', '10.0.0.1', 'SN-MOCK-CPE-001',
    'ACTIF', 'IN_SERVICE', '2021-05-20', '110000015', 'BYTEL ENTREPRISES MOCK', '0102030405'
);

-- ============================================================
--  mock_tickets
-- ============================================================

-- S1 : ticket identifié, correspond au msisdn, diagnostic non renseigné → chemin nominal
INSERT INTO mock_tickets (
    scenario_id, ticket, ticket_msisdn, ticket_status, ticket_company,
    ticket_offer, ticket_support, ticket_nature, ticket_locality, ticket_site,
    ticket_responsible, ticket_responsible_hotline_code, ticket_responsible_team,
    ticket_dispatch, ticket_flags, ticket_opening_date,
    identified_ticket, ticket_priority, diagnostic_filled_in, ticket_matches_msisdn,
    customer_availability
) VALUES (
    'S1_OK_FIXED', 'TT-2026-00001', '0102030405', 'En cours', 'MOCK COMPANY',
    'MOCK OFFER', 'MOCK SUPPORT', 'MOCK NATURE', 'MOCK LOCALITY', '',
    '', '', '',
    '', '', '2026-01-01',
    TRUE, 'P3', FALSE, TRUE,
    '[]'
);

-- S2 : ticket non identifié, ne correspond pas au msisdn → erreur métier mismatch
INSERT INTO mock_tickets (
    scenario_id, ticket, ticket_msisdn, ticket_status, ticket_company,
    ticket_offer, ticket_support, ticket_nature, ticket_locality, ticket_site,
    ticket_responsible, ticket_responsible_hotline_code, ticket_responsible_team,
    ticket_dispatch, ticket_flags, ticket_opening_date,
    identified_ticket, ticket_priority, diagnostic_filled_in, ticket_matches_msisdn,
    customer_availability
) VALUES (
    'S2_KO_BUSINESS', 'TT-9999-WRONG', '', 'Fermé', 'INCONNU',
    '', '', '', '', '',
    '', '', '',
    '', '', '2026-01-01',
    FALSE, '', FALSE, FALSE,
    '[]'
);

-- ============================================================
--  mock_legal_entities
-- ============================================================

-- S3 : entité légale trouvée, pas d'erreur de recherche
INSERT INTO mock_legal_entities (
    scenario_id, siren, legal_entity_id, business_name, group_name,
    market, cust_code_list, ej_premium, search_error
) VALUES (
    'S3_OK_MOBILE_ENTITY', '123456789', 'LE-MOCK-001', 'BYTEL ENTREPRISES MOCK', 'BOUYGUES TELECOM',
    'PME', '["CUST001","CUST002"]', FALSE, ''
);

-- ============================================================
--  mock_mobile_lines
-- ============================================================

-- S3 : ligne mobile active, équipement identifié
INSERT INTO mock_mobile_lines (
    scenario_id, msisdn, custcode, co_id, etat, date_etat, co_id_precedent, date_to,
    iccid, imei,
    reference_equipement, gencode_equipement, sap_equipement, date_achat_equipement,
    modele, marque, type_equipement, codetac,
    civilite_utilisateur, nom_utilisateur, prenom_utilisateur,
    civilite_gestionnaire, nom_gestionnaire, prenom_gestionnaire,
    email_gestionnaire, telephone_gestionnaire,
    raison_sociale, identifiant, siren, marche, groupe, legal_entity_id,
    turnover, ej_premium, premium_account_manager, identified_customer,
    type_ligne, mode_ligne, techno, libelle, created_at,
    services, product_insurance, pro_perso, support_sim,
    flag_list, fixed_atd_info, mobile_atd_info
) VALUES (
    'S3_OK_MOBILE_ENTITY', '0600000001', 'CUST001', 'CO-MOCK-001', 'A', '2023-01-15', '', '',
    '89330120181234567890', '358000000000001',
    'REF-MOCK-001', '1234567890123', 'SAP-MOCK-001', '2022-06-01',
    'Galaxy S23', 'Samsung', 'smartphone', '35800000',
    'M', 'DUPONT', 'Jean',
    'M', 'MARTIN', 'Paul',
    'p.martin@entreprise.fr', '0600000002',
    'BYTEL ENTREPRISES MOCK', '123456789', '123456789', 'PME', 'BOUYGUES TELECOM', 'LE-MOCK-001',
    'GOLD', FALSE, FALSE, TRUE,
    'Lien', 'postpaid', 'mobile', 'Forfait Pro 5G 100Go', '2021-03-10T08:00:00Z',
    'OPTION_ROAMING;OPTION_5G', 'ASSURANCE_MOBILE', TRUE, 'nanoSIM',
    '[]', '{}', '{}'
);

-- ============================================================
--  mock_existing_tickets
-- ============================================================

-- S4 : un TT en cours sur le msisdn → existing_ticket=true
INSERT INTO mock_existing_tickets (scenario_id, msisdn, ticket_ref, ticket_status, opened_at)
VALUES ('S4_KO_EXISTING_TT', '0102030405', 'TT-2026-00001', 'En cours', '2026-04-01');
