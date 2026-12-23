package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    /** Retourne les chambres disponibles répondant aux critères de la demande. */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (parametresInvalides(chambres, demande, disponibiliteService)) {
            return resultat;
        }

        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    /** Convertit une capacité textuelle en entier, ou retourne 0 si invalide. */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private boolean parametresInvalides(List<Chambre> chambres, Demande demande,
                                        DisponibiliteService disponibiliteService) {
        return chambres == null
                || disponibiliteService == null
                || demande == null
                || !demande.datesValides();
    }
}
