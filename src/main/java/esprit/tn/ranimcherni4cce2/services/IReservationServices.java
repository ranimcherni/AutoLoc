package esprit.tn.ranimcherni4cce2.services;

import esprit.tn.ranimcherni4cce2.domain.Reservation;

import java.util.List;

public interface IReservationServices {
    Reservation addReservation(Reservation reservation);
    Reservation getReservation(Long id);
    List<Reservation> getAll();
    void deleteReservation(Long id);
}

