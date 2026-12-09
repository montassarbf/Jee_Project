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
3. Ouvrir http://localhost:8080/WEB-CLIENT/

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

Les données sont en mémoire dans le serveur RMI (perdues à l'arrêt, recréées au démarrage).
