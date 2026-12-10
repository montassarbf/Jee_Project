package jee.project.miniprojectjee.web;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import jee.project.miniprojectjee.models.StatutTravail;

// Méthodes d'affichage utilisées par les pages JSP
public class Util {

    // Protège contre l'injection HTML
    public static String esc(String valeur) {
        if (valeur == null) {
            return "";
        }
        return valeur.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    // 12.5 -> "12,500 DT"
    public static String dt(double montant) {
        return String.format(Locale.FRANCE, "%.3f DT", montant);
    }

    // Date -> "dd/MM/yyyy HH:mm"
    public static String date(Date date) {
        if (date == null) {
            return "-";
        }
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(date);
    }

    // Date -> "yyyy-MM-dd" (format des champs <input type="date">)
    public static String jour(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    public static String roleLabel(String role) {
        if (role.equals("SUPER_ADMIN")) {
            return "Super administrateur";
        }
        if (role.equals("RESPONSABLE_CENTRE")) {
            return "Responsable de centre";
        }
        if (role.equals("EMPLOYEE")) {
            return "Employé";
        }
        return "Client";
    }

    public static String badge(StatutTravail statut) {
        String css;
        switch (statut) {
        case EN_ATTENTE:
            css = "b-attente";
            break;
        case EN_COURS:
            css = "b-cours";
            break;
        case PARTIELLEMENT_PAYE:
            css = "b-partiel";
            break;
        case ENTIEREMENT_PAYE:
            css = "b-paye";
            break;
        case TERMINE:
            css = "b-termine";
            break;
        case LIVRE:
            css = "b-livre";
            break;
        default:
            css = "b-annule";
        }
        return "<span class=\"badge " + css + "\">" + statut.getLabel() + "</span>";
    }
}
