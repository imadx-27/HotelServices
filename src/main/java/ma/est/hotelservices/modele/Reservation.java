package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Une réservation conservée uniquement en mémoire. */
public class Reservation {
    private final String id;
    private final String idClient;
    private final String numeroChambre;
    private final LocalDate arrivee;
    private final LocalDate depart;
    private StatutReservation statut;

    /**
     * Crée une réservation confirmée.
     * @param id identifiant de la réservation
     * @param idClient identifiant du client
     * @param numeroChambre numéro de la chambre
     * @param arrivee date d’arrivée
     * @param depart date de départ
     */
    public Reservation(String id, String idClient, String numeroChambre,
                       LocalDate arrivee, LocalDate depart) {
        this.id = id;
        this.idClient = idClient;
        this.numeroChambre = numeroChambre;
        this.arrivee = arrivee;
        this.depart = depart;
        this.statut = StatutReservation.CONFIRMEE;
    }

    /**
     * Retourne l’identifiant de la réservation.
     * @return l’identifiant de la réservation
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne l’identifiant du client.
     * @return l’identifiant du client
     */
    public String getIdClient() {
        return idClient;
    }

    /**
     * Retourne le numéro de la chambre réservée.
     * @return le numéro de la chambre réservée
     */
    public String getNumeroChambre() {
        return numeroChambre;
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
     * Retourne le statut actuel de la réservation.
     * @return le statut actuel de la réservation
     */
    public StatutReservation getStatut() {
        return statut;
    }

    /**
     * Marque la réservation comme annulée.
     */
    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
    }

    /**
     * Vérifie si la réservation appartient au client.
     * @param idClient identifiant du client
     * @return true si le client est propriétaire
     */
    public boolean appartientA(String idClient) {
        return this.idClient.equals(idClient);
    }

    /** Les intervalles utilisés sont de la forme [arrivée, départ[. */
    public boolean chevauche(Demande demande) {
        return arrivee.isBefore(demande.getDepart())
                && demande.getArrivee().isBefore(depart);
    }

    /**
     * Vérifie si une réservation active entre en conflit avec la demande.
     * @param chambre chambre recherchée
     * @param demande demande de séjour
     * @return true en cas de conflit
     */
    public boolean estEnConflit(Chambre chambre, Demande demande) {
        if (statut == StatutReservation.ANNULEE) {
            return false;
        }
        if (!numeroChambre.equals(chambre.getNumero())) {
            return false;
        }
        return chevauche(demande);
    }
}
