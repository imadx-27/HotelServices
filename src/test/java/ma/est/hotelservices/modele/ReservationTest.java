package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationTest {

    @Test
    @DisplayName("La réservation conserve les dates et accepte un séjour consécutif")
    void reservationRespecteLesBornesDuSejour() {
        LocalDate arrivee = LocalDate.of(2027, 7, 10);
        LocalDate depart = LocalDate.of(2027, 7, 15);
        Reservation reservation = new Reservation("R01", "C01", "CH101", arrivee, depart);
        Demande chevauchante = new Demande(arrivee.plusDays(1), depart, 2);
        Demande consecutive = new Demande(depart, depart.plusDays(3), 2);

        assertAll(
                () -> assertEquals(arrivee, reservation.getArrivee()),
                () -> assertEquals(depart, reservation.getDepart()),
                () -> assertTrue(reservation.chevauche(chevauchante)),
                () -> assertFalse(reservation.chevauche(consecutive)));
    }
}
