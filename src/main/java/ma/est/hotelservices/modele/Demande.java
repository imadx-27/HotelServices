package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Les informations d'une demande de séjour. */
public class Demande {
    private final LocalDate arrivee;
    private final LocalDate depart;
    private final int nombrePersonnes;

    /**
     * Crée une demande de séjour.
     * @param arrivee date d’arrivée
     * @param depart date de départ
     * @param nombrePersonnes nombre de personnes
     */
    public Demande(LocalDate arrivee, LocalDate depart, int nombrePersonnes) {
        this.arrivee = arrivee;
        this.depart = depart;
        this.nombrePersonnes = nombrePersonnes;
    }

    /**
     * Retourne la date d’arrivée.
     * @return la date d’arrivée
     */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /**
     * Retourne la date de départ.
     * @return la date de départ
     */
    public LocalDate getDepart() {
        return depart;
    }

    /**
     * Retourne le nombre de personnes.
     * @return le nombre de personnes
     */
    public int getNombrePersonnes() {
        return nombrePersonnes;
    }

    /** Une arrivée doit être strictement antérieure au départ. */
    public boolean datesValides() {
        return arrivee != null && depart != null && arrivee.isBefore(depart);
    }
}
