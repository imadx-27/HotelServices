package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /**
     * Crée une notification locale.
     * @param destinataire identifiant du destinataire
     * @param message contenu de la notification
     */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /**
     * Retourne le destinataire de la notification.
     * @return le destinataire de la notification
     */
    public String getDestinataire() {
        return destinataire;
    }

    /**
     * Retourne le message de la notification.
     * @return le message de la notification
     */
    public String getMessage() {
        return message;
    }
}
