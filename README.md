# MINI-PROJECT-JEE — Gestion des centres de photocopie

Deux projets séparés, comme en classe :

```
MINI-PROJECT-JEE/
├── RMI-SERVER/   (projet Java : serveur)
│   └── src/main/java/jee/project/miniprojectjee/
│       ├── models/     classes métier (Travail, Paiement, Centre, ...)
│       ├── services/   IPhotocopie (interface) + PhotocopieImpl (implémentation)
│       └── server/     ServeurRMI  <- main (registre port 1099)
│
└── WEB-CLIENT/   (Dynamic Web Project : client, déployé sur WildFly 26.1.3)
    ├── src/main/java/jee/project/miniprojectjee/
    │   ├── models/     MÊMES classes métier (copie)
    │   ├── services/   IPhotocopie (même interface, copie)
    │   └── web/        servlets + RmiClient (lookup RMI)
    └── src/main/webapp/   JSP, css, images, WEB-INF/web.xml
```
Important : le package et le contenu de `models/` et de `IPhotocopie` doivent être
identiques dans les deux projets (si vous modifiez un modèle, copiez-le dans l'autre).

## Lancer
1. **Serveur** : exécuter `ServeurRMI.java` (Run as Java Application) -> « Serveur RMI démarré ».
   (ou : `cd RMI-SERVER && mvnw package && java -cp target/classes jee.project.miniprojectjee.server.ServeurRMI`)
2. **Client** : `cd WEB-CLIENT && mvnw clean package`, copier `target/WEB-CLIENT.war`
   dans `WILDFLY_HOME/standalone/deployments/`, démarrer WildFly.
   (ou Eclipse : Run on Server)
3. Ouvrir http://localhost:8080/WEB-CLIENT/  (URL fixée par `WEB-INF/jboss-web.xml`, quel que soit le nom du .war)

## URLs
`/WEB-CLIENT/admin/centres`, `/admin/comptes`, `/admin/rapports`, `/responsable/caisse`,
`/employe/detail/12`, `/client/fidelite` ... (plus de `?page=`). Après une erreur de connexion,
l'URL reste `/login.jsp`.

Si le serveur RMI est sur une autre machine : changer `HOTE` dans `web/RmiClient.java`.

## Comptes de démonstration
| Rôle | E-mail | Mot de passe |
|---|---|---|
| Super administrateur | admin@photocopie.tn | admin123 |
| Responsable (Monastir) | resp.monastir@photocopie.tn | resp123 |
| Responsable (Tunis) | resp.tunis@photocopie.tn | resp123 |
| Employé (Monastir) | employe1@photocopie.tn | emp123 |
| Employé (Tunis) | employe2@photocopie.tn | emp123 |
| Client | client1@photocopie.tn | client123 |
| Client | client2@photocopie.tn | client123 |

## Fonctionnalités ajoutées dans cette version
- **Super admin** : modifier un responsable ou n'importe quel compte (nom, e-mail, téléphone, mot de passe,
  centre), créer des comptes responsables et employés, télécharger le rapport consolidé (CSV).
- **E-mail** : format vérifié (`prenom.nom@exemple.com`) et unicité, pour tous les comptes.
- **Caisse (responsable)** : historique des paiements avec filtres (période, mode, recherche) et
  téléchargement CSV des paiements filtrés.
- **Prépaiement** facultatif à la création d'un travail par l'employé.
- **État « Livré »** : l'employé marque un travail terminé (entièrement payé) comme livré.
- **Annulation par l'employé** : tant que le travail n'est pas terminé ; si le client avait payé,
  un remboursement (paiement négatif) est enregistré dans la caisse.
- La classe `Outils` a été supprimée.

Les données sont en mémoire dans le serveur RMI (perdues à l'arrêt, recréées au démarrage).
