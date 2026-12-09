package jee.project.miniprojectjee.server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import jee.project.miniprojectjee.services.PhotocopieImpl;

// Lance le serveur RMI sur le port 1099 et publie le service sous le nom "photocopie"
public class ServeurRMI {

    public static void main(String[] args) {
        try {
            Registry registre = LocateRegistry.createRegistry(1099);
            registre.rebind("photocopie", new PhotocopieImpl());
            System.out.println("Serveur RMI démarré sur le port 1099 (service : photocopie)");
        } catch (Exception e) {
            System.out.println("Erreur serveur : " + e.getMessage());
        }
    }
}
