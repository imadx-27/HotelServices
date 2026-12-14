package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;
    private Chambre ch101;
    private Chambre ch102;
    private Chambre ch103;
    private List<Chambre> catalogue;
    private Reservation reservationC01;

    private static Demande aout(int arrivee, int depart, int personnes) {
        return new Demande(LocalDate.of(2027, 8, arrivee), LocalDate.of(2027, 8, depart), personnes);
    }

    @BeforeEach
    void assembler() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
        ch101 = new Chambre("CH101", 2);
        ch102 = new Chambre("CH102", 4);
        ch103 = new Chambre("CH103", 2);
        catalogue = List.of(ch101, ch102, ch103);
        reservationC01 = reservationService.reserver(ch101, aout(1, 5, 2), "C01");
    }

    @Test
    @DisplayName("Scénario A : chambre réservée exclue, filtre de capacité appliqué")
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        assertNotNull(reservationC01);

        List<Chambre> pour2 = recherche.rechercher(catalogue, aout(2, 4, 2),
                reservationService.getReservations(), dispo);
        List<Chambre> pour3 = recherche.rechercher(catalogue, aout(2, 4, 3),
                reservationService.getReservations(), dispo);

        assertEquals(List.of(ch102, ch103), pour2);
        assertEquals(List.of(ch102), pour3);
    }

    @Test
    @DisplayName("Scénario B : après annulation, la chambre réapparaît dans la recherche")
    void annulationReintegreLaChambreDansLaRecherche() {
        boolean annulee = reservationService.annuler(reservationC01.getId(), "C01", false);

        List<Chambre> resultat = recherche.rechercher(catalogue, aout(2, 4, 2),
                reservationService.getReservations(), dispo);

        assertTrue(annulee);
        assertEquals(List.of(ch101, ch102, ch103), resultat);
    }
}
