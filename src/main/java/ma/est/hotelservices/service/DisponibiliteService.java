package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /** Indique si la chambre est disponible et compatible avec la demande. */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (!demandeCompatible(chambre, demande)) {
            return false;
        }
        return !contientConflit(chambre, demande, reservations);
    }

    private boolean demandeCompatible(Chambre chambre, Demande demande) {
        if (chambre == null || demande == null) {
            return false;
        }
        return demande.datesValides() && capaciteSuffisante(chambre, demande);
    }

    private boolean capaciteSuffisante(Chambre chambre, Demande demande) {
        int personnes = demande.getNombrePersonnes();
        return personnes > 0 && personnes <= chambre.getCapacite();
    }

    private boolean contientConflit(Chambre chambre, Demande demande,
                                    List<Reservation> reservations) {
        if (reservations == null) {
            return false;
        }
        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return true;
            }
        }
        return false;
    }
}
