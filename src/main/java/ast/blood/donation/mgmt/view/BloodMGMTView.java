package ast.blood.donation.mgmt.view;

import java.util.List;

import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;

public interface BloodMGMTView {

	void showAvailableBloodUnits(List<BloodUnit> bloodUnits);

	void showReservedBloodUnits(List<BloodUnit> bloodUnits);

	void showError(String message, BloodUnit bloodUnit);

	void bloodUnitAdded(BloodUnit bloodUnit);

	void bloodUnitRemoved(BloodUnit bloodUnit);

	void reservationAdded(Reservation reservation);

	void reservationRemoved(Reservation reservation);
}