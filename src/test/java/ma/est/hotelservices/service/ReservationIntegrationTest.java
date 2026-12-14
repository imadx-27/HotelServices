package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private ReservationService reservationService;

    @BeforeEach
    void assembler() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        reservationService = new ReservationService(dispo, notif);
    }

    private static Demande demande(int moisArrivee, int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, moisArrivee, jourArrivee),
                LocalDate.of(2027, moisArrivee, jourDepart), personnes);
    }

    @Test
    @DisplayName("Deux clients sur des dates chevauchantes : la seconde réservation est bloquée")
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = demande(7, 10, 15, 2);
        Demande demandeC02 = demande(7, 12, 14, 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    @DisplayName("Scénario A : l'annulation libère la chambre pour un autre client")
    void annulationLibereLaChambre_pourUnAutreClient() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = demande(7, 10, 15, 2);
        Demande demandeC02 = demande(7, 12, 14, 2);
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNotNull(r1, "La première réservation doit être créée");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");
        boolean annulee = reservationService.annuler(r1.getId(), "C01", false);

        Reservation r3 = reservationService.reserver(ch101, demandeC02, "C02");

        List<Reservation> actives = reservationService.getReservations().stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .collect(Collectors.toList());
        assertAll(
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertNotNull(r3),
                () -> assertTrue(reservationService.getReservations().contains(r3)),
                () -> assertEquals(1, actives.size()),
                () -> assertTrue(actives.contains(r3)),
                () -> assertEquals(3, notif.getNotifications().size()));
    }

    @Test
    @DisplayName("Scénario B : consultation client filtrée vs vue globale de la réception")
    void consultationClient_filtreUniquementSesReservations() {
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        reservationService.reserver(ch101, demande(7, 10, 15, 2), "C01");
        reservationService.reserver(ch101, demande(7, 20, 25, 2), "C01");
        reservationService.reserver(ch102, demande(7, 10, 15, 2), "C02");

        List<Reservation> vueC01 = consultationPour("C01");
        List<Reservation> vueC02 = consultationPour("C02");

        assertAll(
                () -> assertEquals(2, vueC01.size()),
                () -> assertTrue(vueC01.stream().allMatch(r -> r.appartientA("C01"))),
                () -> assertEquals(1, vueC02.size()),
                () -> assertTrue(vueC02.stream().allMatch(r -> r.appartientA("C02"))),
                () -> assertEquals(3, reservationService.getReservations().size()));
    }

    @Test
    @DisplayName("Deux séjours consécutifs dans la même chambre sont autorisés")
    void deuxSejoursConsecutifsDoiventEtreAcceptes() {
        Chambre chambre = new Chambre("CH101", 2);
        Demande premierSejour = demande(7, 10, 15, 2);
        Demande secondSejour = demande(7, 15, 18, 2);

        Reservation r1 = reservationService.reserver(chambre, premierSejour, "C01");
        Reservation r2 = reservationService.reserver(chambre, secondSejour, "C02");

        assertAll(
                () -> assertNotNull(r1),
                () -> assertNotNull(r2),
                () -> assertEquals(2, reservationService.getReservations().size()),
                () -> assertEquals(2, notif.getNotifications().size()));
    }

    private List<Reservation> consultationPour(String idClient) {
        return reservationService.getReservations().stream()
                .map(r -> reservationService.consulter(r.getId(), idClient, false))
                .filter(r -> r != null)
                .collect(Collectors.toList());
    }
}
