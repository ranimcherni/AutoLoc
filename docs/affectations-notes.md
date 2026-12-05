# Atelier 8 : Gestion des relations (affectation, désaffectation et ajout en cascade)
**Auteur :** Ranim Cherni (4CCE2)  
**Projet :** AutoLoc API (`autoloc-api`)  
**Cadre :** UP ASI — Architecture des Systèmes d'Information

---

## 1. Tableau des relations traitées

| Entité Parent | Entité Enfant / Cible | Type d'association | Côté propriétaire | `mappedBy` (côté inverse) | `cascade` | `orphanRemoval` | Stratégie de chargement |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Agence** | **Employe** | `@OneToMany` / `@ManyToOne` | `Employe` (colonne `agence_id`) | `Agence.employes` (`mappedBy = "agence"`) | Aucun | `false` | `LAZY` (sur `@ManyToOne`) |
| **Vehicule** | **Equipement** | `@ManyToMany` | `Vehicule` (table `vehicule_equipement`) | `Equipement.vehicules` (`mappedBy = "equipements"`) | Aucun | `false` | `LAZY` par défaut |
| **Reservation** | **Contrat** | `@OneToOne` | `Reservation` (colonne `contrat_id`) | `Contrat.reservation` (`mappedBy = "contrat"`) | Aucun | `false` | `LAZY` (sur `@OneToOne`) |
| **Contrat** | **Paiement** | `@OneToMany` (Composition) | `Paiement` (colonne `contrat_id`) | `Contrat.paiements` (`mappedBy = "contrat"`) | `CascadeType.ALL` | `true` | `LAZY` (sur `@ManyToOne`) |
| **Agence** | **Vehicule** | `@OneToMany` / `@ManyToOne` | `Vehicule` (colonne `id_agence`) | `Agence.vehicules` (`mappedBy = "agence"`) | Aucun | `false` | `LAZY` |
| **Vehicule** | **Maintenance** | `@OneToMany` / `@ManyToOne` | `Maintenance` (colonne `vehicule_id`) | `Vehicule.maintenances` (`mappedBy = "vehicule"`) | Aucun | `false` | `LAZY` |

---

## 2. Tableau des résultats des dix scénarios de test

| N° | Scénario | Méthode & Endpoint | Code HTTP | Résultat & Comportement observé |
| :---: | :--- | :--- | :---: | :--- |
| **1** | Affecter un employé à une agence, puis lire l'agence | `POST /api/agences/1/employes/1`<br>`GET /api/agences/1` | `200 OK` | L'employé apparaît dans la collection `employes` de l'agence et l'agence est présente dans `employe.agence`. |
| **2** | Affecter deux fois le même employé à la même agence | `POST /api/agences/1/employes/1` | `400 Bad Request` | Refus explicite : message *"L'employé est déjà affecté à cette agence."* Aucune duplication. |
| **3** | Désaffecter l'employé, puis lire l'employé | `DELETE /api/agences/1/employes/1`<br>`GET /api/employes/1` | `200 OK` | L'employé existe toujours en base de données avec `agence: null`. |
| **4** | Affecter puis retirer un équipement à un véhicule | `POST /api/vehicules/1/equipements/1`<br>`DELETE /api/vehicules/1/equipements/1` | `200 OK` | Ligne insérée puis supprimée dans la table de jointure `vehicule_equipement`. L'équipement et le véhicule sont conservés. |
| **5** | Créer un contrat avec trois paiements en un seul appel | `POST /api/reservations/1/contrat` | `200 OK` | Un `INSERT` dans la table `contrat` suivi immédiatement de 3 `INSERT` dans la table `paiement` grâce à `CascadeType.ALL`. |
| **6** | Retirer un paiement du contrat | `DELETE /api/contrats/1/paiements/1` | `200 OK` | Le paiement retiré de la collection `paiements` est automatiquement supprimé de la table `paiement` grâce à `orphanRemoval = true`. |
| **7** | Établir un second contrat pour la même réservation | `POST /api/reservations/1/contrat` | `400 Bad Request` | Refus explicite : message *"Cette réservation possède déjà un contrat."* La contrainte d'unicité OneToOne est respectée. |
| **8** | Supprimer un contrat | `DELETE /api/contrats/1` | `200 OK` | Suppression en cascade : tous les paiements associés sont supprimés en premier, puis le contrat est supprimé. |
| **9** | Provoquer une erreur au milieu d'une opération (paiement invalide) | `POST /api/reservations/2/contrat` *(avec un paiement à montant <= 0)* | `400 Bad Request` | Déclenchement de l'exception métier, rollback complet de la transaction `@Transactional` : aucun contrat ni paiement n'est persisté. |
| **10** | Utiliser un identifiant inexistant | `GET /api/agences/999` ou `POST /api/agences/999/employes/1` | `404 Not Found` | Exception `ResourceNotFoundException` interceptée par le `GlobalExceptionHandler`, renvoyant un statut 404 clair. |

---

## 3. Requêtes SQL observées et interprétation (Scénarios 4, 5, 6 et 9)

### Scénario 4 : Affecter puis retirer un équipement à un véhicule
- **Affectation :**
  ```sql
  SELECT v.id_vehicule, ... FROM vehicule v WHERE v.id_vehicule = ?;
  SELECT e.id_equipement, ... FROM equipement e WHERE e.id_equipement = ?;
  INSERT INTO vehicule_equipement (vehicule_id, equipement_id) VALUES (?, ?);
  ```
- **Retrait :**
  ```sql
  DELETE FROM vehicule_equipement WHERE vehicule_id = ? AND equipement_id = ?;
  ```
- **Interprétation :** Dans une association `@ManyToMany`, seule la table de jointure `vehicule_equipement` est modifiée. Ni le véhicule ni l'équipement ne sont supprimés de leurs tables respectives.

### Scénario 5 : Créer un contrat avec trois paiements en un seul appel (Cascade)
- **Requêtes SQL :**
  ```sql
  INSERT INTO contrat (date_signature, montant_total, valide) VALUES (?, ?, ?);
  INSERT INTO paiement (contrat_id, date_paiement, mode_paiement, montant) VALUES (?, ?, ?, ?);
  INSERT INTO paiement (contrat_id, date_paiement, mode_paiement, montant) VALUES (?, ?, ?, ?);
  INSERT INTO paiement (contrat_id, date_paiement, mode_paiement, montant) VALUES (?, ?, ?, ?);
  UPDATE reservation SET contrat_id = ? WHERE id_reservation = ?;
  ```
- **Interprétation :** Grâce à `cascade = CascadeType.ALL` sur la relation `Contrat -> paiements`, Hibernate persiste d'abord le contrat parent, récupère sa clé primaire générée, puis insère automatiquement les trois entités enfants `Paiement` avec la clé étrangère `contrat_id`.

### Scénario 6 : Retirer un paiement du contrat (`orphanRemoval = true`)
- **Requêtes SQL :**
  ```sql
  SELECT c.id_contrat, ... FROM contrat c WHERE c.id_contrat = ?;
  DELETE FROM paiement WHERE id_paiement = ?;
  ```
- **Interprétation :** La composition forte via `orphanRemoval = true` garantit qu'un paiement retiré de la collection `contrat.getPaiements()` devient un orphelin. Hibernate émet immédiatement un `DELETE FROM paiement` sans avoir besoin d'appeler explicitement `paiementRepository.delete()`.

### Scénario 9 : Atomicité et Rollback complet (`@Transactional`)
- **Comportement SQL :**
  ```sql
  START TRANSACTION;
  -- Tentative d'insertion ou validation métier
  -- Détection d'un paiement avec montant <= 0
  -- Levée de BusinessRuleException (RuntimeException)
  ROLLBACK;
  ```
- **Interprétation :** La méthode de service annotée avec `@Transactional` garantit l'atomicité (tout ou rien). Lorsqu'une exception non contrôlée survient, Spring déclenche un `ROLLBACK`. Aucune ligne n'est insérée dans `contrat` ni dans `paiement`.

---

## 4. Réponses aux questions pédagogiques

### (1) Pourquoi synchroniser les deux côtés d'une relation bidirectionnelle ?
En JPA/Hibernate, la persistance en base est pilotée uniquement par le **côté propriétaire** (qui porte la clé étrangère ou la table de jointure). Cependant, en mémoire (dans le contexte de persistance et au sein de la même transaction Java), les entités ne sont pas automatiquement synchronisées des deux côtés. Si l'on modifie un seul côté, naviguer depuis l'autre côté (`agence.getEmployes()`) renverrait une collection obsolète ou vide. Les méthodes utilitaires (`addEmploye`, `removeEmploye`, etc.) maintiennent la cohérence du graphe d'objets en mémoire avant le commit en base.

### (2) Quelle est la différence entre désaffecter et supprimer ?
- **Désaffecter :** Consiste à rompre le lien entre deux entités indépendantes (mettre la clé étrangère à `NULL` ou supprimer la ligne dans la table de jointure). L'entité cible (ex: `Employe`, `Equipement`) continue d'exister en base de données.
- **Supprimer :** Consiste à effacer définitivement l'entité de la table via un `DELETE`. Dans le cas d'une composition forte (`Contrat` - `Paiement`), désaffecter un paiement entraîne sa suppression physique car aucun paiement ne peut exister sans son contrat parent (`orphanRemoval = true`).

### (3) Que garantit `@Transactional` sur ces opérations ?
- **Atomicité (All-or-Nothing) :** Si une erreur survient au milieu de l'affectation ou de la cascade, l'ensemble des modifications est annulé (`ROLLBACK`).
- **Gestion du Dirty Checking :** Toute entité managée modifiée dans la transaction voit ses changements automatiquement synchronisés avec la base lors du commit, évitant des appels explicites redondants à `save()`.
- **Session ouverte pour le Lazy Loading :** Permet d'accéder aux collections et associations configurées en `FetchType.LAZY` sans déclencher de `LazyInitializationException`.
- **Isolation et intégrité :** Évite les lectures sales et les états intermédiaires incohérents.

### (4) Quel côté possède la relation ManyToMany et quelle table en résulte ?
- **Côté propriétaire :** L'entité `Vehicule` possède l'annotation `@JoinTable(name = "vehicule_equipement", joinColumns = ..., inverseJoinColumns = ...)`.
- **Côté inverse :** L'entité `Equipement` porte `mappedBy = "equipements"`.
- **Table résultante :** La table intermédiaire de jointure s'appelle **`vehicule_equipement`** avec deux clés étrangères : `vehicule_id` et `equipement_id` formant la clé primaire composée.

---

## 5. Bonnes pratiques Clean Code et SonarQube appliquées
- **Injection par constructeur :** Utilisation de `@RequiredArgsConstructor` avec des champs `private final` pour tous les services et contrôleurs.
- **Lombok ciblé :** Utilisation ciblée de `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor` (sans `@Data` pour préserver les `equals`/`hashCode` et éviter les boucles mémoire).
- **Prévention des boucles infinies JSON :** Utilisation de `@JsonIgnoreProperties` sur toutes les associations bidirectionnelles.
- **Transactions isolées :** `@Transactional(readOnly = true)` sur les méthodes de consultation et `@Transactional` sur les modifications.

