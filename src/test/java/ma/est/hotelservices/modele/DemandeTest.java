package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemandeTest {
    private LocalDate dateDebut;
    private LocalDate dateFin;

    @BeforeEach
    void preparer() {
        dateDebut = LocalDate.of(2027, 6, 8);
        dateFin = LocalDate.of(2027, 6, 10);
    }

    @Test
    @DisplayName("Cas 1 : arrivée nulle doit retourner false")
    void arriveeNulleDoitRetournerFalse() {
        // Arrange
        Demande demande = new Demande(null, dateFin, 2);

        // Act
        boolean valide = demande.datesValides();

        // Assert
        assertFalse(valide);
    }

    @Test
    @DisplayName("Cas 2 : départ nul doit retourner false")
    void departNulDoitRetournerFalse() {
        // Arrange
        Demande demande = new Demande(dateDebut, null, 2);

        // Act
        boolean valide = demande.datesValides();

        // Assert
        assertFalse(valide);
    }

    @Test
    @DisplayName("Cas 3 : arrivée égale au départ (0 nuit) doit retourner false")
    void arriveeEgaleDepartDoitRetournerFalse() {
        // Arrange
        Demande demande = demande(10, 10, 2);

        // Act
        boolean valide = demande.datesValides();

        // Assert
        assertFalse(valide);
    }

    @Test
    @DisplayName("Cas 4 : arrivée postérieure au départ (dates inversées) doit retourner false")
    void arriveeApresDepartDoitRetournerFalse() {
        // Arrange
        Demande demande = demande(12, 10, 2);

        // Act
        boolean valide = demande.datesValides();

        // Assert
        assertFalse(valide);
    }

    @Test
    @DisplayName("Cas valide : arrivée strictement antérieure au départ doit retourner true")
    void datesValidesDoitRetournerTrue() {
        // Arrange
        Demande demande = new Demande(dateDebut, dateFin, 2);

        // Act
        boolean valide = demande.datesValides();

        // Assert
        assertTrue(valide);
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
