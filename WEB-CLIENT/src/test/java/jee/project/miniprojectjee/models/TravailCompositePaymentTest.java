package jee.project.miniprojectjee.models;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class TravailCompositePaymentTest {

    @Test
    public void globalPaymentIsAppliedSequentiallyAcrossLines() throws Exception {
        TravailComposite travail = travailComposite();

        travail.enregistrerPaiement(paiement(12, 0));

        assertEquals(5, travail.getLigne(1).getMontantPaye(), 0.001);
        assertEquals(7, travail.getLigne(2).getMontantPaye(), 0.001);
        assertEquals(0, travail.getLigne(3).getMontantPaye(), 0.001);
    }

    @Test
    public void explicitLinePaymentRemainsTargeted() throws Exception {
        TravailComposite travail = travailComposite();

        travail.enregistrerPaiement(paiement(4, 2));

        assertEquals(0, travail.getLigne(1).getMontantPaye(), 0.001);
        assertEquals(4, travail.getLigne(2).getMontantPaye(), 0.001);
        assertEquals(0, travail.getLigne(3).getMontantPaye(), 0.001);
    }

    @Test
    public void paidWorkCannotBeCancelledByEmployee() throws Exception {
        TravailComposite travail = travailComposite();
        travail.enregistrerPaiement(paiement(1, 0));

        assertThrows(MetierException.class, travail::annulerParEmploye);
    }

    @Test
    public void centreSequencesAreIndependentAndPaymentReferenceUsesItsCentreSequence() {
        Centre monastir = new Centre(1, "MON", "Monastir", "Monastir", "", "73000001");
        Centre tunis = new Centre(2, "TUN", "Tunis", "Tunis", "", "71000002");

        assertEquals(1, monastir.prochainIdTravail());
        assertEquals(2, monastir.prochainIdTravail());
        assertEquals(1, tunis.prochainIdTravail());
        assertEquals(1, monastir.prochainIdPaiement());

        Paiement paiement = new Paiement(100, 1, monastir.getCode(), "TRV-MON-0001", "Nom Prenom", 0, 1,
                ModePaiement.ESPECES);
        assertEquals("PAY-MON-0001", paiement.getReference());
    }

    private TravailComposite travailComposite() {
        Client client = new Client(1, "Nom", "Prenom", "client@example.com", "12345678", "password");
        Centre centre = new Centre(2, "MON", "Monastir", "Monastir", "", "73000001");
        TravailComposite travail = new TravailComposite(3, "TRV-MON-0001", "Travail", client, centre, null);
        travail.ajouterLigne(new LigneTravail("Ligne 1", 1, 5, Priorite.NORMALE));
        travail.ajouterLigne(new LigneTravail("Ligne 2", 1, 10, Priorite.NORMALE));
        travail.ajouterLigne(new LigneTravail("Ligne 3", 1, 7, Priorite.NORMALE));
        return travail;
    }

    private Paiement paiement(double montant, int numeroLigne) {
        return new Paiement(1, 1, "MON", "TRV-MON-0001", "Nom Prenom", numeroLigne, montant, ModePaiement.ESPECES);
    }
}
