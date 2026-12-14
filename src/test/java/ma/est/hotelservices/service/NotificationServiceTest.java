package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    @DisplayName("Une notification simulée est conservée avec son destinataire et son message")
    void simulerDoitConserverUneNotification() {
        service.simuler("C01", "Confirmation R01");

        Notification notification = service.getNotifications().get(0);
        assertAll("notification enregistrée",
                () -> assertEquals(1, service.getNotifications().size()),
                () -> assertEquals("C01", notification.getDestinataire()),
                () -> assertEquals("Confirmation R01", notification.getMessage()));
    }

    @Test
    @DisplayName("Sans appel à simuler, la liste est vide")
    void listeInitialeDoitEtreVide() {
        assertTrue(service.getNotifications().isEmpty());
    }

    @Test
    @DisplayName("La liste retournée est non modifiable")
    void listeDesNotificationsDoitEtreNonModifiable() {
        service.simuler("C01", "Confirmation R01");

        assertThrows(UnsupportedOperationException.class,
                () -> service.getNotifications().clear());
    }
}
