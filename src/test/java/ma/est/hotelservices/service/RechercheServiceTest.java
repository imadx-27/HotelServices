package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

class RechercheServiceTest {

    private RechercheService service;
    private DisponibiliteService disponibiliteService;
    private Chambre chambre101;
    private Chambre chambre102;
    private List<Chambre> chambres;
    private List<Reservation> reservations;

    @BeforeEach
    void preparer() {
        service = new RechercheService();
        disponibiliteService = new DisponibiliteService();
        chambre101 = new Chambre("101", 2);
        chambre102 = new Chambre("102", 4);
        chambres = List.of(chambre101, chambre102);
        reservations = new ArrayList<>();
    }

    private static Demande demande(int arrivee, int depart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, arrivee),
                LocalDate.of(2027, 6, depart), personnes);
    }

    @Test
    @DisplayName("Toutes les chambres libres et assez grandes sont retournées")
    void rechercheDoitRetournerToutesLesChambresDisponibles() {
        List<Chambre> resultat = service.rechercher(chambres, demande(8, 12, 2),
                reservations, disponibiliteService);

        assertEquals(List.of(chambre101, chambre102), resultat);
    }

    @Test
    @DisplayName("Seules les chambres de capacité suffisante sont retournées")
    void rechercheDoitFiltrerSelonLaCapacite() {
        List<Chambre> resultat = service.rechercher(chambres, demande(8, 12, 3),
                reservations, disponibiliteService);

        assertEquals(List.of(chambre102), resultat);
    }

    @Test
    @DisplayName("Une chambre déjà réservée sur la période est exclue")
    void rechercheDoitExclureLesChambresEnConflit() {
        reservations.add(new Reservation("R01", "C01", "101",
                LocalDate.of(2027, 6, 5), LocalDate.of(2027, 6, 10)));

        List<Chambre> resultat = service.rechercher(chambres, demande(8, 12, 2),
                reservations, disponibiliteService);

        assertEquals(List.of(chambre102), resultat);
    }

    @Test
    @DisplayName("Liste de chambres null : liste vide")
    void chambresNullesDoiventDonnerUneListeVide() {
        List<Chambre> resultat = service.rechercher(null, demande(8, 12, 2),
                reservations, disponibiliteService);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("disponibiliteService null : liste vide")
    void disponibiliteServiceNulDoitDonnerUneListeVide() {
        List<Chambre> resultat = service.rechercher(chambres, demande(8, 12, 2),
                reservations, null);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("convertirCapacite(\"4\") retourne 4")
    void convertirCapaciteValideDoitRetournerLEntier() {
        assertEquals(4, service.convertirCapacite("4"));
    }

    @Test
    @DisplayName("convertirCapacite(\"invalide\") retourne 0 sans propager d'exception")
    void convertirCapaciteInvalideDoitRetournerZero() {
        assertEquals(0, service.convertirCapacite("invalide"));
    }

    @Test
    @DisplayName("Demande null : liste vide sans exception")
    void demandeNulleDoitDonnerUneListeVide() {
        List<Chambre> resultat = service.rechercher(chambres, null,
                reservations, disponibiliteService);

        assertTrue(resultat.isEmpty());
    }
}
