package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /**
     * Recherche les chambres disponibles pour une demande.
     * @param chambres catalogue des chambres
     * @param demande demande de séjour
     * @param reservations réservations existantes
     * @param disponibiliteService service de disponibilité
     * @return les chambres disponibles ou une liste vide
     */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (!parametresValides(chambres, demande, disponibiliteService)) {
            return resultat;
        }

        // Conserver les chambres qui satisfont la demande.
        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    /**
     * Convertit une capacité textuelle en entier.
     * @param texte texte à convertir
     * @return la capacité ou 0 si le texte est invalide
     */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    private boolean parametresValides(List<Chambre> chambres, Demande demande,
                                      DisponibiliteService disponibiliteService) {
        return chambres != null
                && disponibiliteService != null
                && demande != null
                && demande.datesValides();
    }
}
