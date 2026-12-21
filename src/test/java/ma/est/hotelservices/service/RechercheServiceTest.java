package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RechercheServiceTest {
    private RechercheService service;
    private DisponibiliteService disponibiliteService;

    @BeforeEach
    void preparer() {
        service = new RechercheService();
        disponibiliteService = new DisponibiliteService();
    }

    @Test
    @DisplayName("Seule la chambre sans conflit doit être retournée")
    void seuleLaChambreSansConflitDoitEtreRetournee() {
        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Reservation reservation = new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, 5), LocalDate.of(2027, 6, 10));
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        // Act
        List<Chambre> resultat = service.rechercher(List.of(ch101, ch102),
                demande, List.of(reservation), disponibiliteService);

        // Assert
        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }

    @Test
    @DisplayName("Une liste de chambres nulle doit retourner une liste vide")
    void listeDeChambresAbsenteDoitRetournerUneListeVide() {
        // Arrange
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        // Act
        List<Chambre> resultat = service.rechercher(null, demande,
                List.of(), disponibiliteService);

        // Assert
        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Un service de disponibilité nul doit retourner une liste vide")
    void disponibiliteServiceNulDoitRetournerUneListeVide() {
        // Arrange
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        // Act
        List<Chambre> resultat = service.rechercher(List.of(ch101), demande,
                List.of(), null);

        // Assert
        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("convertirCapacite avec un texte valide doit retourner l'entier correspondant")
    void convertirCapaciteValideDoitRetournerEntier() {
        // Act
        int resultat = service.convertirCapacite("4");

        // Assert
        assertEquals(4, resultat);
    }

    @Test
    @DisplayName("convertirCapacite avec un texte invalide doit retourner 0 sans exception")
    void convertirCapaciteInvalideDoitRetournerZero() {
        // Act
        int resultat = service.convertirCapacite("invalide");

        // Assert
        assertEquals(0, resultat);
    }
}
