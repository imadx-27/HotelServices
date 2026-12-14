package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

/** Gère les réservations dans une liste locale et isolée. */
public class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();
    private final DisponibiliteService disponibiliteService;
    private final NotificationService notificationService;
    private int prochainNumero = 1;

    /**
     * Crée un service de réservation.
     * @param disponibiliteService service de disponibilité
     * @param notificationService service de notification
     */
    public ReservationService(DisponibiliteService disponibiliteService,
                              NotificationService notificationService) {
        this.disponibiliteService = disponibiliteService;
        this.notificationService = notificationService;
    }

    /**
     * Enregistre une réservation si la chambre est disponible.
     * @param chambre chambre demandée
     * @param demande demande de séjour
     * @param idClient identifiant du client
     * @return la réservation créée ou null si la demande est refusée
     * @throws IllegalArgumentException si l’identifiant client est invalide
     */
    public Reservation reserver(Chambre chambre, Demande demande, String idClient) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException("Le client générique est obligatoire.");
        }
        if (!disponibiliteService.disponible(chambre, demande, reservations)) {
            return null;
        }

        String id = String.format("R%02d", prochainNumero);
        prochainNumero++;
        Reservation reservation = new Reservation(id, idClient, chambre.getNumero(),
                demande.getArrivee(), demande.getDepart());
        reservations.add(reservation);
        notificationService.simuler(idClient, "Réservation confirmée : " + id);
        return reservation;
    }

    /**
     * Consulte une réservation si l’acteur y est autorisé.
     * @param idReservation identifiant de la réservation
     * @param idActeur identifiant de l’acteur
     * @param reception true si l’acteur est la réception
     * @return la réservation ou null si la consultation est refusée
     */
    public Reservation consulter(String idReservation, String idActeur,
                                 boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return null;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return null;
        }
        return reservation;
    }

    /**
     * Annule une réservation si l’acteur y est autorisé.
     * @param idReservation identifiant de la réservation
     * @param idActeur identifiant de l’acteur
     * @param reception true si l’acteur est la réception
     * @return true si la réservation a été annulée
     */
    public boolean annuler(String idReservation, String idActeur, boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return false;
        }
        if (!reception && !reservation.appartientA(idActeur)) {
            return false;
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return false;
        }

        reservation.annuler();
        notificationService.simuler(idActeur, "Réservation annulée : " + idReservation);
        return true;
    }

    /**
     * Retourne une vue non modifiable des réservations.
     * @return une vue non modifiable des réservations
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private Reservation trouver(String idReservation) {
        if (reservations.size() == 0) {
            return null;
        }
        for (Reservation reservation : reservations) {
            if (reservation.getId().equals(idReservation)) {
                return reservation;
            }
        }
        return null;
    }
}
