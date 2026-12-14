package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemandeTest {

    private static LocalDate juin(int jour) {
        return LocalDate.of(2027, 6, jour);
    }

    @Test
    @DisplayName("Cas 1 : arrivée null -> dates invalides")
    void arriveeNulleDoitEtreInvalide() {
        assertFalse(new Demande(null, juin(10), 2).datesValides());
    }

    @Test
    @DisplayName("Cas 2 : départ null -> dates invalides")
    void departNulDoitEtreInvalide() {
        assertFalse(new Demande(juin(8), null, 2).datesValides());
    }

    @Test
    @DisplayName("Cas 3 : arrivée == départ (0 nuit) -> dates invalides (isBefore est strict)")
    void arriveeEgaleAuDepartDoitEtreInvalide() {
        assertFalse(new Demande(juin(10), juin(10), 2).datesValides());
    }

    @Test
    @DisplayName("Cas 4 : arrivée après le départ -> dates invalides")
    void datesInverseesDoiventEtreInvalides() {
        assertFalse(new Demande(juin(12), juin(10), 2).datesValides());
    }

    @Test
    @DisplayName("Cas complémentaire : arrivée avant le départ -> dates valides")
    void datesOrdonneesDoiventEtreValides() {
        assertTrue(new Demande(juin(8), juin(12), 2).datesValides());
    }
}
