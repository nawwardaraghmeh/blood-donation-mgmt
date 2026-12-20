package ast.blood.donation.mgmt.controller;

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
		// TODO Auto-generated method stub
		
	}

}
