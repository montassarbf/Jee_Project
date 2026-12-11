package jee.project.miniprojectjee.web;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertThrows;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

import javax.servlet.http.HttpServletRequest;

import org.junit.Test;

import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.ModePaiement;
import jee.project.miniprojectjee.models.Paiement;
import jee.project.miniprojectjee.services.IPhotocopie;

public class ResponsableServletTest {

    @Test
    public void searchMatchesPaymentWorkAndClientReferencesCaseInsensitively() throws Exception {
        Vector<Paiement> paiements = new Vector<Paiement>();
        paiements.add(paiement(10, "TRV-1", "Sarra Client", ModePaiement.CHEQUE,
                date("2026-12-10", LocalTime.NOON)));
        paiements.add(paiement(11, "TRV-SARRA", null, ModePaiement.CHEQUE,
                date("2026-12-10", LocalTime.NOON)));
        paiements.add(paiement(42, "TRV-3", null, ModePaiement.CHEQUE,
                date("2026-12-10", LocalTime.NOON)));

        assertIds(filtrer(paiements, params("q", " CLIENT ")), 10L);
        assertIds(filtrer(paiements, params("q", "trv-sarra")), 11L);
        assertIds(filtrer(paiements, params("q", "pay-test-0042")), 42L);
    }

    @Test
    public void modeFilterIncludesOnlyPaymentsWithThatExactModeIncludingRefunds() throws Exception {
        Vector<Paiement> paiements = new Vector<Paiement>();
        paiements.add(paiement(1, "TRV-CASH", "Client", ModePaiement.ESPECES,
                date("2026-12-10", LocalTime.of(11, 0))));
        paiements.add(paiement(2, "TRV-CHEQUE", "Client", ModePaiement.CHEQUE,
                date("2026-12-10", LocalTime.NOON)));
        paiements.add(paiement(3, "TRV-REFUND", "Client", ModePaiement.ESPECES,
                date("2026-12-10", LocalTime.of(13, 0)), -5));

        assertIds(filtrer(paiements, params("mode", "ESPECES")), 3L, 1L);
    }

    @Test
    public void dateBoundsAreInclusiveAndCombinedFiltersAreAppliedTogether() throws Exception {
        Vector<Paiement> paiements = new Vector<Paiement>();
        paiements.add(paiement(1, "TRV-SARRA", "Sarra", ModePaiement.CHEQUE,
                date("2026-12-09", LocalTime.of(23, 59))));
        paiements.add(paiement(2, "TRV-SARRA", "Sarra", ModePaiement.CHEQUE,
                date("2026-12-11", LocalTime.of(23, 59))));
        paiements.add(paiement(3, "TRV-SARRA", "Sarra", ModePaiement.CHEQUE,
                date("2026-12-12", LocalTime.MIDNIGHT)));
        paiements.add(paiement(4, "TRV-SARRA", "Sarra", ModePaiement.ESPECES,
                date("2026-12-10", LocalTime.NOON)));
        paiements.add(paiement(5, "TRV-OTHER", "Other", ModePaiement.CHEQUE,
                date("2026-12-10", LocalTime.NOON)));

        Map<String, String> filtres = params("du", "2026-12-09", "au", "2026-12-11",
                "mode", "CHEQUE", "q", "sarra");
        assertIds(filtrer(paiements, filtres), 2L, 1L);
    }

    @Test
    public void emptyFiltersReturnAllPaymentsNewestFirst() throws Exception {
        Vector<Paiement> paiements = new Vector<Paiement>();
        paiements.add(paiement(1, "TRV-1", "Client", ModePaiement.CARTE,
                date("2026-12-09", LocalTime.NOON)));
        paiements.add(paiement(2, "TRV-2", "Client", ModePaiement.CARTE,
                date("2026-12-11", LocalTime.NOON)));

        assertIds(filtrer(paiements, new HashMap<String, String>()), 2L, 1L);
    }

    @Test
    public void invalidDateAndModeAreRejected() throws Exception {
        Vector<Paiement> paiements = new Vector<Paiement>();
        assertThrows(MetierException.class, () -> filtrer(paiements, params("du", "11/12/2026")));
        assertThrows(MetierException.class, () -> filtrer(paiements, params("mode", "cheque")));
    }

    private Vector<Paiement> filtrer(Vector<Paiement> paiements, Map<String, String> filtres) throws Exception {
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(), new Class<?>[] { HttpServletRequest.class },
                (proxy, method, args) -> method.getName().equals("getParameter") ? filtres.get(args[0]) : null);
        IPhotocopie service = (IPhotocopie) Proxy.newProxyInstance(IPhotocopie.class.getClassLoader(),
                new Class<?>[] { IPhotocopie.class },
                (proxy, method, args) -> method.getName().equals("listerPaiementsCentre") ? paiements : null);
        return new ResponsableServlet().filtrerPaiements(request, service, 7L);
    }

    private static Paiement paiement(long id, String referenceTravail, String nomClient, ModePaiement mode,
            Date date) {
        return paiement(id, referenceTravail, nomClient, mode, date, 10);
    }

    private static Paiement paiement(long id, String referenceTravail, String nomClient, ModePaiement mode, Date date,
            double montant) {
        Paiement paiement = new Paiement(id, id, "TEST", referenceTravail, nomClient, 0, montant, mode);
        paiement.setDate(date);
        return paiement;
    }

    private static Date date(String jour, LocalTime heure) {
        return Date.from(LocalDate.parse(jour).atTime(heure).atZone(ZoneId.systemDefault()).toInstant());
    }

    private static Map<String, String> params(String... valeurs) {
        Map<String, String> resultat = new HashMap<String, String>();
        for (int i = 0; i < valeurs.length; i += 2) {
            resultat.put(valeurs[i], valeurs[i + 1]);
        }
        return resultat;
    }

    private static void assertIds(Vector<Paiement> paiements, long... ids) {
        long[] resultats = new long[paiements.size()];
        for (int i = 0; i < paiements.size(); i++) {
            resultats[i] = paiements.get(i).getId();
        }
        assertArrayEquals(ids, resultats);
    }
}
