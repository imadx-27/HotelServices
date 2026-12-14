package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {

    private DisponibiliteService service;
    private Chambre chambre;
    private List<Reservation> reservations;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("101", 2);
        reservations = new ArrayList<>();
    }

    private static LocalDate juin(int jour) {
        return LocalDate.of(2027, 6, jour);
    }

    private static Demande demande(int arrivee, int depart, int personnes) {
        return new Demande(juin(arrivee), juin(depart), personnes);
    }

    /** Réservation R01 de la chambre 101, du 5 au 10 juin. */
    private static Reservation reservationExistante() {
        return new Reservation("R01", "C01", "101", juin(5), juin(10));
    }

    // ---------- Cas déjà couverts au TP1 ----------

    @Test
    @DisplayName("Chambre null : indisponible")
    void chambreNulleDoitEtreRefusee() {
        assertFalse(service.disponible(null, demande(8, 12, 2), reservations));
    }

    @Test
    @DisplayName("Demande null : indisponible")
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, reservations));
    }

    @Test
    @DisplayName("Liste de réservations vide : disponible")
    void reservationsVidesDoiventAccepterLaDemande() {
        assertTrue(service.disponible(chambre, demande(8, 12, 2), reservations));
    }

    @Test
    @DisplayName("Chevauchement avec R01 : indisponible")
    void conflitAvecReservationExistanteDoitEtreRefuse() {
        reservations.add(reservationExistante());

        assertFalse(service.disponible(chambre, demande(8, 12, 2), reservations));
    }

    // ---------- Étape 2.1 : capacité invalide ----------

    @ParameterizedTest(name = "capacité {0} sur une chambre de 2 : refusée")
    @ValueSource(ints = {0, -1, 3})
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        assertFalse(service.disponible(chambre, demande(8, 12, nbPersonnes), reservations));
    }

    @Test
    @DisplayName("Capacité exactement égale à celle de la chambre : acceptée")
    void capaciteEgaleALaCapaciteDeLaChambreDoitEtreAcceptee() {
        assertTrue(service.disponible(chambre, demande(8, 12, 2), reservations));
    }

    // ---------- Étape 2.2 : dates invalides ----------

    @ParameterizedTest(name = "arrivée {0} / départ {1} : refusée")
    @CsvSource({"10, 10", "12, 10"})
    void datesNonOrdonneesDoiventEtreRefusees(int arrivee, int depart) {
        assertFalse(service.disponible(chambre, demande(arrivee, depart, 2), reservations));
    }

    @Test
    @DisplayName("Arrivée null : indisponible")
    void arriveeNulleDoitEtreRefusee() {
        Demande demande = new Demande(null, juin(10), 2);

        assertFalse(service.disponible(chambre, demande, reservations));
    }

    @Test
    @DisplayName("Départ null : indisponible")
    void departNulDoitEtreRefuse() {
        Demande demande = new Demande(juin(8), null, 2);

        assertFalse(service.disponible(chambre, demande, reservations));
    }

    // ---------- Étape 2.2 : bornes face à R01 (5 au 10 juin) ----------

    @ParameterizedTest(name = "séjour du {0} au {1} : disponible = {2}")
    @CsvSource({
        "2, 5, true",
        "10, 12, true",
        "8, 12, false",
        "4, 11, false"
    })
    void bornesDeSejourFaceAUneReservationExistante(int arrivee, int depart,
                                                    boolean attendu) {
        reservations.add(reservationExistante());

        boolean observe = service.disponible(chambre, demande(arrivee, depart, 2),
                reservations);

        assertEquals(attendu, observe);
    }

    // ---------- Étape 2.3 : reservations == null ----------

    @Test
    @DisplayName("Liste de réservations null : disponible, sans NullPointerException")
    void reservationsNullesNeDoiventPasLeverDException() {
        assertTrue(service.disponible(chambre, demande(8, 12, 2), null));
    }
}
