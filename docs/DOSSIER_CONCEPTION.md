# AutoCare : dossier de conception (base du mini-rapport)

## Vision et périmètre
**Vision :** aider un particulier à suivre l'entretien et les dépenses de ses véhicules.
**Public :** propriétaires d'un ou plusieurs véhicules.
**MVP :** gestion des véhicules ; interventions ; historique et coût total ; appel du garage ; partage.
**Hors périmètre :** compte utilisateur, synchronisation en ligne, notifications, photos, suivi du carburant.

## User stories (En tant que conducteur, je veux ... afin de ...)
| # | Story | Critères d'acceptation | MoSCoW | Pts | Sprint |
|---|---|---|---|---|---|
|1|ajouter un véhicule afin de le suivre|il apparaît dans la liste ; champ vide refusé|Must|3|1|
|2|modifier un véhicule afin de corriger ses données|champs pré-remplis ; historique conservé|Must|2|1|
|3|supprimer un véhicule afin d'épurer ma liste|confirmation demandée ; interventions supprimées|Must|2|1|
|4|enregistrer une intervention afin de garder une trace|visible dans l'historique ; coût invalide refusé|Must|5|2|
|5|consulter l'historique afin de connaître les travaux faits|tri par date décroissante ; message si vide|Must|2|2|
|6|voir le coût total afin de maîtriser mon budget|somme exacte ; mise à jour immédiate|Must|3|2|
|7|appeler le garage afin de prendre rendez-vous|numéreur pré-rempli ; message sans numéro|Should|1|2|
|8|partager un résumé afin d'informer un tiers|texte avec total ; choix de l'application|Should|2|2|
|9|rechercher un véhicule afin de le trouver vite|filtre pendant la saisie ; message si aucun résultat|Could|2|3|
|10|choisir thème, tri et nom afin de personnaliser|réglages conservés ; appliqués immédiatement|Should|3|2|
|11|utiliser l'application en français ou anglais afin de la comprendre|suit la langue du téléphone ; aucun texte en dur|Must|2|3|

**Won't :** synchronisation cloud, rappels automatiques.

## Sprints
| Sprint | Objectif | Stories | Résultat démontrable |
|---|---|---|---|
|1|Socle et véhicules|1, 2, 3|CRUD persistant|
|2|Entretien|4, 5, 6, 7, 8, 10|calculs, Intents, réglages|
|3|Finition|9, 11|anglais, paysage, tests|

**Definition of Done :** compile ; testé sur émulateur en portrait et paysage ; aucune chaîne en dur ; aucune saisie invalide ne fait planter ; code commité ; carte Kanban en « Terminé ».

## Maquettes
```
Accueil              Détail               Formulaire
[Mes véhicules  ⚙]   [← Marque    ✎ 🗑]   [← Titre]
[Recherche......]    [Total, moyenne]     [champ]
[carte véhicule ]    [Appeler][Partager]  [champ]
[carte véhicule ]    [intervention]       [champ]
             (+)                    (+)   [Enregistrer]
Splash : logo + nom        Réglages : nom, thème, tri
```

## Navigation
```
Splash -> Accueil -> Réglages
             |-> Formulaire véhicule
             |-> Détail (extra VEHICLE_ID) -> Formulaire véhicule
                                           -> Formulaire intervention (VEHICLE_ID, INTERVENTION_ID)
```

## Schéma ER
```
vehicles(id PK, brand, model, plate, year, mileage, garageName, garagePhone)
   1 ----- N
interventions(id PK, vehicleId FK ON DELETE CASCADE, type, dateMillis, mileage, costMillimes, notes)
```

## Architecture
Activity -> ViewModel -> Repository -> DAO -> Database. Packages : ui, data (entity, model, dao, database, repository), viewmodel, util.

## Couverture du programme (Annexe B)
| Notion | Où |
|---|---|
|Cycle de vie, rotation, layout-land|SplashActivity, formulaires, layout-land/activity_vehicle_detail|
|Intent explicite et extras|MainActivity, VehicleDetailActivity|
|Intents implicites et échec|IntentHelper (ACTION_DIAL, ACTION_SEND)|
|Ressources|values, values-en, values-night, colors, dimens|
|ViewBinding|toutes les Activities et Adapters|
|RecyclerView, ListAdapter, DiffUtil|VehicleAdapter, InterventionAdapter|
|Room|Vehicle, Intervention, AutoCareDao, AppDatabase|
|ViewModel et LiveData|package viewmodel|
|SharedPreferences|Prefs, SettingsActivity|

## À compléter par l'étudiant
Page de garde, captures d'écran (FR/EN, portrait/paysage), captures Kanban, extraits de code, difficultés et rétrospective, lien Git.
