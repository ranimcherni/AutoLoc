# AutoLoc API — Atelier Vehicule : DTO, MapStruct, Keywords, jointures et validation

**Auteur :** Ranim Cherni (4CCE2)
**Cadre :** UP ASI — Architecture des Systèmes d'Information

## Lancement

- Base MySQL : `jdbc:mysql://localhost:3307/autoloc_db`
- Swagger UI : http://localhost:8082/api/swagger-ui.html

## Contenu de l'atelier

| Étape | Réalisation |
| :--- | :--- |
| 1 — Maven | MapStruct 1.6.3, processeurs d'annotations dans l'ordre Lombok → `lombok-mapstruct-binding` 0.2.0 → MapStruct |
| 2 — DTO | `VehiculeRequestDTO`, `VehiculeResponseDTO`, `VehiculeResumeDTO`, `NbVehiculesAgenceDTO` (records) |
| 3 — Mapper | `VehiculeMapper` (`@Mapper(componentModel = "spring")`) : `idVehicule → id`, `agence.nom → nomAgence`, équipements → libellés, statut `DISPONIBLE` à la création |
| 4 — Service / contrôleur | Agence résolue par `agenceId` dans le service (404 si inexistante), conversion dans la transaction, `POST` renvoie 201 |
| 5 — Validation | `@NotBlank`, `@Pattern`, `@Size`, `@NotNull`, `@Positive` sur `VehiculeRequestDTO`, `@Valid` dans le contrôleur, erreurs 400 par champ |
| 6 — Keywords | K1 à K10 dans `IVehiculeRepository` |
| 7 — Jointures JPQL | J1 à J8 (J7 : `JOIN FETCH` utilisé par `GET /vehicules/{id}`) |

## Réponses aux questions

### Question 1 — Pourquoi `VehiculeResponseDTO` contient l'id et le statut, alors que `VehiculeRequestDTO` ne les contient pas ?

Ces deux valeurs ne doivent pas être choisies par le client : elles sont fixées par le serveur. L'id est généré par la base de données (`@GeneratedValue`) et le statut est imposé à `DISPONIBLE` lors de la création, puis modifié uniquement par les règles métier (location, maintenance). Les mettre dans le DTO de requête permettrait au client d'envoyer un id ou un statut arbitraire. En revanche, le client en a besoin dans la réponse pour identifier le véhicule et connaître son état.

### Question 2 — Pourquoi la conversion `toDto` doit-elle s'exécuter dans la méthode `@Transactional` du service et pas dans le contrôleur ?

Les associations `agence` et `equipements` sont chargées en `LAZY`. Pour lire `agence.nom` et les libellés des équipements, la session Hibernate doit être ouverte, ce qui n'est le cas que pendant la transaction du service. Dans le contrôleur, la transaction est terminée et l'accès à ces associations provoque une `LazyInitializationException`. C'est aussi le respect de l'architecture en couches : le service renvoie des DTO et le contrôleur ne manipule jamais d'entités.

### Question 3 — Pourquoi place-t-on les contraintes de validation sur le DTO de requête plutôt que sur l'entité `Vehicule` ?

Le DTO de requête représente exactement les données saisies par le client : on rejette ainsi les données invalides dès l'entrée de l'API, avant d'atteindre le service et la base, avec une réponse 400 et un message par champ. L'entité représente le modèle de persistance : ses règles peuvent varier selon le cas d'usage (création, mise à jour) et certains champs n'existent que dans le DTO (par exemple `agenceId`). On évite donc de lier les règles de saisie de l'API au modèle de la base.
