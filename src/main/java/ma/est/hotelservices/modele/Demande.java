package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Les informations d'une demande de séjour. */
public class Demande {
    private final LocalDate arrivee;
    private final LocalDate depart;
    private final int nombrePersonnes;

    /** Crée une demande de séjour avec ses dates et son nombre de personnes. */
    public Demande(LocalDate arrivee, LocalDate depart, int nombrePersonnes) {
        this.arrivee = arrivee;
        this.depart = depart;
        this.nombrePersonnes = nombrePersonnes;
    }

    /** Retourne la date d'arrivée demandée. */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /** Retourne la date de départ demandée. */
    public LocalDate getDepart() {
        return depart;
    }

    /** Retourne le nombre de personnes indiqué dans la demande. */
    public int getNombrePersonnes() {
        return nombrePersonnes;
    }

    /** Une arrivée doit être strictement antérieure au départ. */
    public boolean datesValides() {
        return arrivee != null && depart != null && arrivee.isBefore(depart);
    }
}
