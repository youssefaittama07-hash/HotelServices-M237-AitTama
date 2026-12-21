package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import ma.est.hotelservices.modele.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {
    private NotificationService service;

    @BeforeEach
    void preparer() {
        service = new NotificationService();
    }

    @Test
    @DisplayName("simuler doit enregistrer la notification avec le bon destinataire et le bon message")
    void simulerDoitAjouterNotificationAvecBonDestinataireEtMessage() {
        // Act
        service.simuler("C01", "Confirmation R01");

        // Assert
        List<Notification> notifications = service.getNotifications();
        assertAll(
                () -> assertEquals(1, notifications.size()),
                () -> assertEquals("C01", notifications.get(0).getDestinataire()),
                () -> assertEquals("Confirmation R01", notifications.get(0).getMessage())
        );
    }

    @Test
    @DisplayName("La liste retournée par getNotifications doit être non modifiable")
    void getNotificationsDoitRetournerUneListeNonModifiable() {
        // Arrange
        service.simuler("C01", "Confirmation R01");

        // Act & Assert
        assertThrows(UnsupportedOperationException.class,
                () -> service.getNotifications().clear());
    }
}
