package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RechercheIntegrationTest {

    @Test
    @DisplayName("Scénario A : la recherche exclut la chambre réservée et filtre par capacité")
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2), "C01");

        // Act
        List<Chambre> dispo2Pers = recherche.rechercher(
                catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2),
                reservationService.getReservations(),
                dispo);
        List<Chambre> dispo3Pers = recherche.rechercher(
                catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 3),
                reservationService.getReservations(),
                dispo);

        // Assert
        assertAll(
                () -> assertEquals(2, dispo2Pers.size()),
                () -> assertEquals(List.of("CH102", "CH103"),
                        dispo2Pers.stream().map(Chambre::getNumero).toList()),
                () -> assertEquals(1, dispo3Pers.size()),
                () -> assertEquals("CH102", dispo3Pers.get(0).getNumero())
        );
    }

    @Test
    @DisplayName("Scénario B : une chambre annulée réapparaît immédiatement dans la recherche")
    void annulationReintegreLaChambreDansLaRecherche() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Reservation r1 = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2), "C01");

        // Act
        boolean annulee = reservationService.annuler(r1.getId(), "C01", false);
        List<Chambre> dispoApres = recherche.rechercher(
                catalogue,
                new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2),
                reservationService.getReservations(),
                dispo);

        // Assert
        assertAll(
                () -> assertTrue(annulee),
                () -> assertEquals(3, dispoApres.size()),
                () -> assertEquals(List.of("CH101", "CH102", "CH103"),
                        dispoApres.stream().map(Chambre::getNumero).toList())
        );
    }
}
