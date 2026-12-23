package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    @Test
    @DisplayName("Une réservation disponible doit être confirmée et notifiée localement")
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        // Arrange
        Demande demande = demande(5, 10, 2);

        // Act
        Reservation reservation = service.reserver(chambre, demande, "C01");

        // Assert
        assertNotNull(reservation);
        assertAll(
                () -> assertEquals("R01", reservation.getId()),
                () -> assertEquals("C01", reservation.getIdClient()),
                () -> assertEquals("CH101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut())
        );
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
        assertEquals("C01", notificationService.getNotifications().get(0)
                .getDestinataire());
    }

    @Test
    @DisplayName("Une réservation en conflit ne doit pas être ajoutée")
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        // Arrange
        service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), "C02");

        // Assert
        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Un client ne doit pas annuler la réservation d'un autre client")
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        // Assert
        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Le propriétaire doit pouvoir consulter sa réservation")
    void proprietaireDoitPouvoirConsulterSaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        Reservation resultat = service.consulter(reservation.getId(), "C01", false);

        // Assert
        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Un identifiant client vide doit être refusé")
    void identifiantClientVideDoitEtreRefuse() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), " "));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("Un identifiant client nul doit être refusé")
    void identifiantClientNulDoitEtreRefuse() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), null));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("Un autre client ne doit pas pouvoir consulter la réservation de C01")
    void autreClientNeDoitPasConsulterLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        Reservation resultat = service.consulter(reservation.getId(), "C02", false);

        // Assert
        assertNull(resultat);
    }

    @Test
    @DisplayName("La réception doit pouvoir consulter la réservation d'un client")
    void receptionDoitPouvoirConsulterLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        // Assert
        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Consulter un identifiant inexistant sur liste vide puis non vide retourne null")
    void consulterIdentifiantInexistantDoitRetournerNull() {
        // Act & Assert (liste vide)
        assertNull(service.consulter("R99", "C01", false));

        // Arrange (liste non vide)
        service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act & Assert (liste non vide)
        assertNull(service.consulter("R99", "C01", false));
    }

    @Test
    @DisplayName("Le propriétaire doit pouvoir annuler sa propre réservation")
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        // Assert
        assertAll(
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("La réception doit pouvoir annuler la réservation d'un client")
    void receptionDoitPouvoirAnnulerLaReservation() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        // Assert
        assertAll(
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Annuler une réservation déjà annulée doit retourner false sans nouvelle notification")
    void doubleAnnulationDoitRetournerFalse() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        service.annuler(reservation.getId(), "C01", false);

        // Act
        boolean deuxiemeAnnulation = service.annuler(reservation.getId(), "C01", false);

        // Assert
        assertFalse(deuxiemeAnnulation);
        assertEquals(2, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Annuler une réservation inexistante doit retourner false")
    void annulerReservationInexistanteDoitRetournerFalse() {
        // Arrange
        service.reserver(chambre, demande(5, 10, 2), "C01");

        // Act
        boolean resultat = service.annuler("R99", "C01", false);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Consulter et annuler fonctionnent avec une nouvelle instance String de l'identifiant")
    void consulterEtAnnulerAvecNouvelleInstanceStringFonctionnent() {
        // Arrange
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        String idCopie = new String(reservation.getId());

        // Act
        Reservation trouvee = service.consulter(idCopie, "C01", false);
        boolean annulee = service.annuler(idCopie, "C01", false);

        // Assert
        assertAll(
                () -> assertSame(reservation, trouvee),
                () -> assertEquals(LocalDate.of(2027, 6, 5), trouvee.getArrivee()),
                () -> assertEquals(LocalDate.of(2027, 6, 10), trouvee.getDepart()),
                () -> assertTrue(annulee)
        );
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
