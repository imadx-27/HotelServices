package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTestIsole {

    @Mock
    DisponibiliteService mockDispo;

    @Mock
    NotificationService mockNotif;

    private ReservationService reservationService;
    private Chambre ch101;
    private Demande demande;

    @BeforeEach
    void prepare() {
        reservationService = new ReservationService(mockDispo, mockNotif);
        ch101 = new Chambre("CH101", 2);
        demande = new Demande(LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 12), 2);
    }

    @Test
    @DisplayName("Réservation acceptée : Reservation créée et exactement 1 notification")
    void reservationReussie_declencheUneNotification() {
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(true);

        Reservation r = reservationService.reserver(ch101, demande, "C01");

        assertNotNull(r);
        verify(mockNotif, times(1)).simuler(eq("C01"), anyString());
    }

    @Test
    @DisplayName("Scénario A : chambre occupée, null, liste vide, aucune notification")
    void reservationRefusee_neDeclencheAucuneNotification() {
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(false);

        Reservation r = reservationService.reserver(ch101, demande, "C01");

        assertNull(r);
        assertTrue(reservationService.getReservations().isEmpty());
        verify(mockNotif, never()).simuler(anyString(), anyString());
    }

    @Test
    @DisplayName("Scénario B : annulation, 2 notifications dont 1 « annulée »")
    void annulationReussie_declencheNotificationAnnulation() {
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(true);
        Reservation initiale = reservationService.reserver(ch101, demande, "C01");
        String id = initiale.getId();

        boolean annulee = reservationService.annuler(id, "C01", false);

        assertTrue(annulee);
        verify(mockNotif, times(2)).simuler(eq("C01"), anyString());
        verify(mockNotif, times(1)).simuler(eq("C01"), contains("annulée"));
    }
}
