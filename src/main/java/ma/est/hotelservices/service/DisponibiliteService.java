package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /**
     * Vérifie la disponibilité d’une chambre pour un séjour.
     * @param chambre chambre à vérifier
     * @param demande demande de séjour
     * @param reservations réservations existantes
     * @return true si la chambre est disponible
     */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (!parametresValides(chambre, demande)) {
            return false;
        }
        if (reservations != null) {
            for (Reservation reservation : reservations) {
                if (reservation.estEnConflit(chambre, demande)) {
                    return false;
                }
            }
        }
        return true;
    }
    private boolean parametresValides(Chambre chambre, Demande demande) {
        return chambre != null
                && demande != null
                && demande.datesValides()
                && demande.getNombrePersonnes() > 0
                && demande.getNombrePersonnes() <= chambre.getCapacite();
    }
}
