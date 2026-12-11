package jee.project.miniprojectjee.web;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import jee.project.miniprojectjee.services.IPhotocopie;

public class RmiClient {

    private static final String HOTE = "localhost";
    private static final int PORT = 1099;

    public static IPhotocopie getService() throws Exception {
        Registry registre = LocateRegistry.getRegistry(HOTE, PORT);
        return (IPhotocopie) registre.lookup("photocopie");
    }
}
