package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChambreTest {

    @Test
    @DisplayName("Une chambre conserve son numéro et sa capacité")
    void chambreConserveSesInformations() {
        Chambre chambre = new Chambre("CH101", 2);

        assertAll(
                () -> assertEquals("CH101", chambre.getNumero()),
                () -> assertEquals(2, chambre.getCapacite()));
    }
}
