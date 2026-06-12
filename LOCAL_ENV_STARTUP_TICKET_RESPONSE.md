Titre
Validation ticket: commande unique de demarrage local

Resume de la solution
Nous avons mis en place un lanceur unique pour Windows via CamundaLocalEnv.exe.
Ce lanceur demarre l application locale complete (moteur Camunda + workers + acces mock data H2), puis ouvre les interfaces utiles.

Commande/script unique
- Demarrage environnement local complet: double-clic sur dist/CamundaLocalEnv/CamundaLocalEnv.exe

Ce que le lancement couvre
- Moteur Camunda local demarre dans la meme application Spring Boot
- Workers demarres avec l application (configuration client Camunda active)
- Mock data accessible via H2 in-memory (schema + data initialises au demarrage)

Pre requis documentes
- Windows
- JDK 17+ (jpackage)
- Maven 3.9+ (mvn)
- Documentation mise a jour dans HELP.md

Validation machine neuve
Teste avec la procedure:
1. Cloner le repo
2. Executer build-exe.cmd
3. Double-cliquer CamundaLocalEnv.exe
4. Verifier status running
5. Verifier acces Tasklist/Cockpit/H2
6. Lancer POST /api/mock/scenario/S1_OK_FIXED
7. Verifier HTTP 200 et processInstanceId

Couverture AC
AC1: Un seul script/commande permet de demarrer l environnement local complet
- OK: demarrage par CamundaLocalEnv.exe

AC2: Un dev non implique peut lancer l env et executer un scenario via la doc
- OK: prerequis + procedure + verification scenario documentes dans HELP.md

Captures ecran a joindre
Capture 1 - Launcher pret
- Ecran CamundaLocalEnv avec statut running
- Montrer boutons Ouvrir Tasklist/Ouvrir Cockpit/Ouvrir H2 actifs

Capture 2 - Tasklist ouverte
- URL Tasklist filtree ouverte automatiquement
- Liste des taches visible

Capture 3 - H2 console
- URL h2-console ouverte
- Requete: SELECT * FROM mock_fixed_links WHERE scenario_id='S1_OK_FIXED'
- Une ligne resultat visible

Capture 4 - Scenario lance
- Reponse HTTP 200 du POST /api/mock/scenario/S1_OK_FIXED
- processInstanceId visible

Capture 5 - Cockpit instance
- Instance de process ouverte
- Variables visibles

Points de controle techniques
- application.properties: spring.sql.init.mode=always, schema/data mock charges au boot
- LocalEnvLauncher: attente readiness HTTP avant activation boutons navigateur
- MockScenarioController: endpoint scenario fonctionnel

Statut
Pret pour cloture ticket apres ajout des captures ci-dessus.
