package ast.blood.donation.mgmt.repository;

import java.util.List;

import ast.blood.donation.mgmt.model.Reservation;

public interface ReservationRepo {
	List<Reservation> findAll();

	Reservation findByBloodUnitId(String bloodUnitId);

	void save(Reservation reservation);

	void deleteById(String id);
}
