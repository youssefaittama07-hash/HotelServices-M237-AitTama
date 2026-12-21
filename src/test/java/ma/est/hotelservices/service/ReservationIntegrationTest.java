package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationIntegrationTest {

    @Test
    @DisplayName("Un conflit entre deux clients bloque la seconde réservation")
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        // Act
        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    @DisplayName("Scénario A : l'annulation libère immédiatement la chambre pour un autre client")
    void annulationLibereLaChambre_pourUnAutreClient() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation refusC02 = reservationService.reserver(ch101, demandeC02, "C02");
        boolean annulee = reservationService.annuler(r1.getId(), "C01", false);

        // Act
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        // Assert
        List<Reservation> actives = reservationService.getReservations().stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .toList();

        assertAll(
                () -> assertNull(refusC02),
                () -> assertTrue(annulee),
                () -> assertNotNull(r2),
                () -> assertEquals(1, actives.size()),
                () -> assertTrue(actives.contains(r2)),
                () -> assertEquals(3, notif.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Scénario B : chaque client ne consulte que ses propres réservations")
    void consultationClient_filtreUniquementSesReservations() {
        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        // Act
        Reservation r1 = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 5), 2), "C01");
        Reservation r2 = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 14), 2), "C01");
        Reservation r3 = reservationService.reserver(ch102,
                new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 5), 2), "C02");

        List<Reservation> vueC01 = Stream.of(r1, r2, r3)
                .map(r -> reservationService.consulter(r.getId(), "C01", false))
                .filter(Objects::nonNull)
                .toList();
        List<Reservation> vueC02 = Stream.of(r1, r2, r3)
                .map(r -> reservationService.consulter(r.getId(), "C02", false))
                .filter(Objects::nonNull)
                .toList();

        // Assert
        assertAll(
                () -> assertEquals(2, vueC01.size()),
                () -> assertTrue(vueC01.containsAll(List.of(r1, r2))),
                () -> assertEquals(1, vueC02.size()),
                () -> assertTrue(vueC02.contains(r3)),
                () -> assertEquals(3, reservationService.getReservations().size())
        );
    }
}
