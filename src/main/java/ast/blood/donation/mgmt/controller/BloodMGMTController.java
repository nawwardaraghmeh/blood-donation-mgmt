package ast.blood.donation.mgmt.controller;

import java.util.ArrayList;
import java.util.List;

import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;
import ast.blood.donation.mgmt.repository.BloodUnitRepo;
import ast.blood.donation.mgmt.repository.ReservationRepo;
import ast.blood.donation.mgmt.view.BloodMGMTView;

public class BloodMGMTController {

	private BloodUnitRepo bloodUnitRepo;
	private ReservationRepo reservationRepo;
	private BloodMGMTView bloodMGMTView;

	public BloodMGMTController(BloodUnitRepo bloodUnitRepo, ReservationRepo reservationRepo,
			BloodMGMTView bloodMGMTView) {
		this.bloodUnitRepo = bloodUnitRepo;
		this.reservationRepo = reservationRepo;
		this.bloodMGMTView = bloodMGMTView;
	}

	public void allAvailableBloodUnits() {
		bloodMGMTView.showAvailableBloodUnits(bloodUnitRepo.findAll());
	}

	public void allReservedBloodUnits() {
		List<BloodUnit> bloodUnits = bloodUnitRepo.findAll();
		List<Reservation> reservations = reservationRepo.findAll();

		List<BloodUnit> reservedBloodUnits = new ArrayList<>();

		for (BloodUnit bloodUnit : bloodUnits) {
			for (Reservation reservation : reservations) {
				if (bloodUnit.getId().equals(reservation.getBloodUnitId())) {
					reservedBloodUnits.add(bloodUnit);
					break;
				}
			}
		}

		bloodMGMTView.showReservedBloodUnits(reservedBloodUnits);
	}

	public void newBloodUnit(BloodUnit bloodUnit) {
		BloodUnit existingBloodUnit = bloodUnitRepo.findById(bloodUnit.getId());

		if (existingBloodUnit != null) {
			bloodMGMTView.showError("Already existing blood unit with id " + bloodUnit.getId(), existingBloodUnit);
			return;
		}

		bloodUnitRepo.save(bloodUnit);
		bloodMGMTView.bloodUnitAdded(bloodUnit);
	}

	public void deleteBloodUnit(BloodUnit bloodUnit) {
		if (bloodUnitRepo.findById(bloodUnit.getId()) == null) {
			bloodMGMTView.showError("No existing blood unit with id " + bloodUnit.getId(), bloodUnit);
			return;
		}

		bloodUnitRepo.deleteById(bloodUnit.getId());
		bloodMGMTView.bloodUnitRemoved(bloodUnit);
	}

	public void newReservation(Reservation reservation) {
		Reservation existingReservation = reservationRepo.findByBloodUnitId(reservation.getBloodUnitId());

		if (existingReservation != null) {
			bloodMGMTView.showError("Blood unit with id " + reservation.getBloodUnitId() + " is already reserved",
					null);
			return;
		}

		reservationRepo.save(reservation);
		bloodMGMTView.reservationAdded(reservation);
	}

	public void deleteReservation(Reservation reservation) {
		if (reservationRepo.findByBloodUnitId(reservation.getBloodUnitId()) == null) {

			bloodMGMTView.showError("No existing reservation for blood unit with id " + reservation.getBloodUnitId(),
					null);
			return;
		}

		reservationRepo.deleteById(reservation.getId());
		bloodMGMTView.reservationRemoved(reservation);
	}
}
