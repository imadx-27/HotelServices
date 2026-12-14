package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class HotelServicesSystemTest {

    private static final int NB_CHAMBRES = 500;
    private static final int NB_RESERVATIONS = 200;
    private static final int CAPACITE = 2;
    private static final long SEUIL_MS = 500;
    private static final int NB_CHAMBRES_LIBRES = NB_CHAMBRES - NB_RESERVATIONS;

    @Test
    @DisplayName("Parcours complet : recherche, réservation C01, blocage C02, annulation, recherche")
    void parcoursCompletClientEtReception() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        List<Chambre> catalogue = List.of(new Chambre("CH101", 2), new Chambre("CH102", 4));
        Demande sejour = new Demande(LocalDate.of(2027, 8, 10), LocalDate.of(2027, 8, 15), 2);

        List<Chambre> dispoAvant = recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo);
        assertEquals(2, dispoAvant.size(), "Les deux chambres doivent être disponibles");
        Reservation r1 = reservationService.reserver(dispoAvant.get(0), sejour, "C01");
        assertNotNull(r1, "La première réservation doit être créée");
        Reservation r2 = reservationService.reserver(catalogue.get(0), sejour, "C02");
        boolean annulee = reservationService.annuler(r1.getId(), "REC01", true);
        List<Chambre> dispoApres = recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo);

        assertAll(
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size()));
    }

    @Test
    @DisplayName("Scénario A : erreurs de saisie de C03, puis réservation alternative")
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        List<Chambre> catalogue = List.of(ch101, ch102);
        Demande invalide = new Demande(LocalDate.of(2027, 9, 15), LocalDate.of(2027, 9, 10), 4);
        Demande corrigee = new Demande(LocalDate.of(2027, 9, 10), LocalDate.of(2027, 9, 14), 4);

        List<Chambre> rechercheInvalide = recherche.rechercher(catalogue, invalide,
                reservationService.getReservations(), dispo);
        List<Chambre> rechercheCorrigee = recherche.rechercher(catalogue, corrigee,
                reservationService.getReservations(), dispo);
        Reservation surCh101 = reservationService.reserver(ch101, corrigee, "C03");
        Reservation surCh102 = reservationService.reserver(ch102, corrigee, "C03");

        assertAll(
                () -> assertEquals(0, rechercheInvalide.size()),
                () -> assertEquals(List.of(ch102), rechercheCorrigee),
                () -> assertNull(surCh101),
                () -> assertNotNull(surCh102),
                () -> assertEquals(1, notif.getNotifications().size()));
    }

    @Test
    @Tag("performance")
    @DisplayName("Recherche sur un catalogue de 500 chambres dans le délai prévu")
    void performanceRechercheCatalogueVolumineux() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        Demande periode = new Demande(LocalDate.of(2027, 10, 1), LocalDate.of(2027, 10, 5), 2);

        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= NB_CHAMBRES; i++) {
            catalogue.add(new Chambre(String.format("CH%03d", i), CAPACITE));
        }
        for (int i = 0; i < NB_RESERVATIONS; i++) {
            assertNotNull(reservationService.reserver(catalogue.get(i), periode, "C" + i));
        }

        List<Chambre> resultat = assertTimeout(Duration.ofMillis(SEUIL_MS),
                () -> recherche.rechercher(catalogue, periode,
                        reservationService.getReservations(), dispo));

        assertEquals(NB_CHAMBRES_LIBRES, resultat.size());
    }
}
