package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReservationServiceTest {

    private ReservationService service;
    private NotificationService notifications;
    private Chambre chambre;
    private Demande demande;

    @BeforeEach
    void preparer() {
        notifications = new NotificationService();
        service = new ReservationService(new DisponibiliteService(), notifications);
        chambre = new Chambre("101", 2);
        demande = new Demande(LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 12), 2);
    }

    @Test
    @DisplayName("Réservation disponible : confirmée et notifiée localement")
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        Reservation reservation = service.reserver(chambre, demande, "C01");

        assertNotNull(reservation);
        assertAll("état de la réservation créée",
                () -> assertEquals("R01", reservation.getId()),
                () -> assertEquals("C01", reservation.getIdClient()),
                () -> assertEquals("101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut()));
        assertAll("notification de confirmation",
                () -> assertEquals(1, notifications.getNotifications().size()),
                () -> assertEquals("C01",
                        notifications.getNotifications().get(0).getDestinataire()),
                () -> assertEquals("Réservation confirmée : R01",
                        notifications.getNotifications().get(0).getMessage()));
    }

    @Test
    @DisplayName("Chambre déjà réservée sur la période : refus (null)")
    void reservationEnConflitDoitEtreRefusee() {
        service.reserver(chambre, demande, "C01");

        Reservation deuxieme = service.reserver(chambre, demande, "C02");

        assertNull(deuxieme);
        assertEquals(1, service.getReservations().size());
    }

    @Test
    @DisplayName("idClient null : IllegalArgumentException et aucune réservation")
    void idClientNulDoitLeverUneException() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande, null));
        assertTrue(service.getReservations().isEmpty());
    }

    @ParameterizedTest(name = "idClient « {0} » : IllegalArgumentException")
    @ValueSource(strings = {"", "   "})
    void idClientVideOuBlancDoitLeverUneException(String idClient) {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande, idClient));
        assertTrue(service.getReservations().isEmpty());
    }

    @Test
    @DisplayName("Le propriétaire peut consulter sa réservation")
    void proprietaireDoitPouvoirConsulter() {
        Reservation reservation = service.reserver(chambre, demande, "C01");

        Reservation consultee = service.consulter(reservation.getId(), "C01", false);

        assertSame(reservation, consultee);
    }

    @Test
    @DisplayName("Un autre client (C02) ne peut pas consulter la réservation de C01")
    void autreClientNeDoitPasPouvoirConsulter() {
        Reservation reservation = service.reserver(chambre, demande, "C01");

        assertNull(service.consulter(reservation.getId(), "C02", false));
    }

    @Test
    @DisplayName("La réception (REC01) peut consulter la réservation de C01")
    void receptionDoitPouvoirConsulter() {
        Reservation reservation = service.reserver(chambre, demande, "C01");

        assertSame(reservation, service.consulter(reservation.getId(), "REC01", true));
    }

    @Test
    @DisplayName("Identifiant inexistant R99 sur une liste vide : null")
    void consultationInexistanteSurListeVideDoitRetournerNull() {
        assertNull(service.consulter("R99", "C01", false));
    }

    @Test
    @DisplayName("Identifiant inexistant R99 sur une liste non vide : null")
    void consultationInexistanteSurListeNonVideDoitRetournerNull() {
        service.reserver(chambre, demande, "C01");

        assertNull(service.consulter("R99", "C01", false));
    }

    @Test
    @DisplayName("Le propriétaire annule : true, statut ANNULEE, 2e notification")
    void proprietaireDoitPouvoirAnnuler() {
        Reservation reservation = service.reserver(chambre, demande, "C01");

        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertAll("annulation par le propriétaire",
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notifications.getNotifications().size()),
                () -> assertEquals("Réservation annulée : R01",
                        notifications.getNotifications().get(1).getMessage()));
    }

    @Test
    @DisplayName("La réception (REC01) peut annuler la réservation de C01")
    void receptionDoitPouvoirAnnuler() {
        Reservation reservation = service.reserver(chambre, demande, "C01");

        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        assertAll("annulation par la réception",
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()));
    }

    @Test
    @DisplayName("Un autre client (C02) ne peut pas annuler la réservation de C01")
    void autreClientNeDoitPasPouvoirAnnuler() {
        Reservation reservation = service.reserver(chambre, demande, "C01");

        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        assertAll("annulation refusée",
                () -> assertFalse(resultat),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut()),
                () -> assertEquals(1, notifications.getNotifications().size()));
    }

    @Test
    @DisplayName("Double annulation : false et aucune notification supplémentaire")
    void doubleAnnulationDoitEtreRefusee() {
        Reservation reservation = service.reserver(chambre, demande, "C01");
        service.annuler(reservation.getId(), "C01", false);

        boolean secondeTentative = service.annuler(reservation.getId(), "C01", false);

        assertFalse(secondeTentative);
        assertEquals(2, notifications.getNotifications().size());
    }

    @Test
    @DisplayName("Annulation d'un identifiant inexistant R99 : false")
    void annulationInexistanteDoitRetournerFalse() {
        assertFalse(service.annuler("R99", "C01", false));

        service.reserver(chambre, demande, "C01");

        assertFalse(service.annuler("R99", "C01", false));
    }

    @Test
    @DisplayName("Consultation avec l'identifiant littéral \"R01\"")
    void consultationAvecIdentifiantLitteralDevraitFonctionner() {
        service.reserver(chambre, demande, "C01");

        assertNotNull(service.consulter("R01", "C01", false));
    }

    @Test
    @DisplayName("Les paramètres invalides ne créent ni réservation ni notification")
    void parametresInvalidesDoiventEtreRefuses() {
        Demande datesInvalides = new Demande(
                LocalDate.of(2027, 6, 12), LocalDate.of(2027, 6, 8), 2);
        Demande capaciteDepassee = new Demande(demande.getArrivee(), demande.getDepart(), 3);

        assertAll(
                () -> assertNull(service.reserver(null, demande, "C01")),
                () -> assertNull(service.reserver(chambre, null, "C01")),
                () -> assertNull(service.reserver(chambre, datesInvalides, "C01")),
                () -> assertNull(service.reserver(chambre, capaciteDepassee, "C01")),
                () -> assertTrue(service.getReservations().isEmpty()),
                () -> assertTrue(notifications.getNotifications().isEmpty()));
    }
}
