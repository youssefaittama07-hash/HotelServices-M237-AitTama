package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    @Test
    @DisplayName("Une chambre nulle doit être refusée")
    void chambreNulleDoitEtreRefusee() {
        // Arrange
        Demande demande = demande(8, 12, 2);

        // Act
        boolean resultat = service.disponible(null, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une demande nulle doit être refusée")
    void demandeNulleDoitEtreRefusee() {
        // Act
        boolean resultat = service.disponible(chambre, null, List.of());

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une liste vide rend la chambre disponible")
    void listeVideDoitRendreLaChambreDisponible() {
        // Arrange
        Demande demande = demande(8, 12, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertTrue(resultat);
    }

    @Test
    @DisplayName("Départ et arrivée le même jour ne créent pas de conflit")
    void departEtArriveeLeMemeJourNeDoiventPasEntrerEnConflit() {
        // Arrange
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(10, 12, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of(reservation));

        // Assert
        assertTrue(resultat);
    }

    @Test
    @DisplayName("Deux nuits communes doivent provoquer un refus")
    void deuxNuitsCommunesDoiventProvoquerUnRefus() {
        // Arrange
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(8, 12, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of(reservation));

        // Assert
        assertFalse(resultat);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3})
    @DisplayName("Une capacité invalide (<= 0 ou > capacité chambre) doit être refusée")
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        // Arrange
        Demande demande = demande(8, 12, nbPersonnes);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @ParameterizedTest
    @CsvSource({
            "10, 10",
            "12, 10"
    })
    @DisplayName("Des dates égales ou inversées doivent être refusées")
    void datesInvalidesDoiventEtreRefusees(int jourArrivee, int jourDepart) {
        // Arrange
        Demande demande = demande(jourArrivee, jourDepart, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une demande avec date d'arrivée nulle doit être refusée")
    void arriveeNulleDoitEtreRefusee() {
        // Arrange
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une demande avec date de départ nulle doit être refusée")
    void departNulDoitEtreRefuse() {
        // Arrange
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of());

        // Assert
        assertFalse(resultat);
    }

    @ParameterizedTest
    @CsvSource({
            "2, 5, true",
            "10, 12, true",
            "8, 12, false",
            "4, 11, false"
    })
    @DisplayName("Vérification des bornes de séjour face à une réservation du 5 au 10 juin")
    void bornesDeSejourFaceAUneReservationExistante(int jourArrivee, int jourDepart,
                                                   boolean attendu) {
        // Arrange
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(jourArrivee, jourDepart, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, List.of(reservation));

        // Assert
        assertEquals(attendu, resultat);
    }

    @Test
    @DisplayName("Une liste de réservations nulle doit retourner true sans exception")
    void listeReservationsNulleDoitRetournerTrue() {
        // Arrange
        Demande demande = demande(8, 12, 2);

        // Act
        boolean resultat = service.disponible(chambre, demande, null);

        // Assert
        assertTrue(resultat);
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart));
    }
}
