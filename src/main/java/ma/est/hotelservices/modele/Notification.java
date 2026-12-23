package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /** Crée une notification simulée pour un destinataire donné. */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /** Retourne l'identifiant du destinataire. */
    public String getDestinataire() {
        return destinataire;
    }

    /** Retourne le contenu du message de notification. */
    public String getMessage() {
        return message;
    }
}
