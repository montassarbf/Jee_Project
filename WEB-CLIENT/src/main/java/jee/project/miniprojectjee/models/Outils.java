package jee.project.miniprojectjee.models;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Petites méthodes utilitaires partagées (serveur RMI + pages web)
public class Outils {

    // Arrondi à 3 décimales (le dinar tunisien a des millimes)
    public static double arrondir(double valeur) {
        return Math.round(valeur * 1000.0) / 1000.0;
    }

    // 12.5 -> "12,500 DT"
    public static String dt(double montant) {
        return String.format(Locale.FRANCE, "%.3f DT", montant);
    }

    // Date -> "yyyy-MM-dd"
    public static String jour(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    // Date -> "dd/MM/yyyy HH:mm"
    public static String dateHeure(Date date) {
        if (date == null) {
            return "-";
        }
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(date);
    }
}
