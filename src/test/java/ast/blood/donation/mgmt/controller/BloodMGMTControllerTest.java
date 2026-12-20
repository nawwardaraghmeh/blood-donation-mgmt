package ast.blood.donation.mgmt.controller;

import java.util.List;
import java.time.LocalDate;
import java.util.Collections;

import static java.util.Arrays.asList;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.mockito.Mockito.inOrder;

import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.ignoreStubs;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;
import ast.blood.donation.mgmt.repository.BloodUnitRepo;
import ast.blood.donation.mgmt.repository.ReservationRepo;
import ast.blood.donation.mgmt.view.BloodMGMTView;

public class BloodMGMTControllerTest {

	@Mock
	private BloodUnitRepo bloodUnitRepo;

	@Mock
	private ReservationRepo reservationRepo;

	@Mock
	private BloodMGMTView bloodMGMTView;

	@InjectMocks
	private BloodMGMTController bloodMGMTController;

	private AutoCloseable closeable;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testAllAvailableBloodUnits() {
		List<BloodUnit> bloodUnits = asList(new BloodUnit());

		when(bloodUnitRepo.findAll()).thenReturn(bloodUnits);
		when(reservationRepo.findAll()).thenReturn(Collections.emptyList());

		bloodMGMTController.allAvailableBloodUnits();

		verify(bloodMGMTView).showAvailableBloodUnits(bloodUnits);
	}

	@Test
	public void testAllReservedBloodUnits() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "AB+", 350, LocalDate.of(2030, 02, 02));
		Reservation reservation = new Reservation("1", bloodUnit.getId(), "ward1");

		List<BloodUnit> bloodUnits = asList(bloodUnit);
		List<Reservation> reservations = asList(reservation);

		when(bloodUnitRepo.findAll()).thenReturn(bloodUnits);
		when(reservationRepo.findAll()).thenReturn(reservations);

		bloodMGMTController.allReservedBloodUnits();

		verify(bloodMGMTView).showReservedBloodUnits(bloodUnits);
	}

	@Test
	public void testNewBloodUnitWhenBloodUnitDoesNotAlreadyExist() {
		BloodUnit bloodUnit = new BloodUnit("2", "Swift", "O-", 450, LocalDate.of(2030, 01, 01));

		when(bloodUnitRepo.findById(bloodUnit.getId())).thenReturn(null);

		bloodMGMTController.newBloodUnit(bloodUnit);

		InOrder inOrder = inOrder(bloodUnitRepo, bloodMGMTView);
		inOrder.verify(bloodUnitRepo).save(bloodUnit);
		inOrder.verify(bloodMGMTView).bloodUnitAdded(bloodUnit);
	}

	@Test
	public void testNewBloodUnitWhenBloodUnitAlreadyExists() {
		BloodUnit bloodUnitToAdd = new BloodUnit("1", "Robin", "AB+", 350, LocalDate.of(2030, 02, 02));
		BloodUnit existingBloodUnit = new BloodUnit("1", "Ramiz", "O+", 350, LocalDate.of(2030, 02, 01));

		when(bloodUnitRepo.findById(bloodUnitToAdd.getId())).thenReturn(existingBloodUnit);

		bloodMGMTController.newBloodUnit(bloodUnitToAdd);

		verify(bloodMGMTView).showError("Already existing blood unit with id 1", existingBloodUnit);

		verifyNoMoreInteractions(ignoreStubs(bloodUnitRepo));
	}

	@Test
	public void testDeleteBloodUnitWhenBloodUnitExists() {
		BloodUnit bloodUnitToDelete = new BloodUnit("1", "Robin", "AB+", 350, LocalDate.of(2030, 02, 02));

		when(bloodUnitRepo.findById("1")).thenReturn(bloodUnitToDelete);

		bloodMGMTController.deleteBloodUnit(bloodUnitToDelete);

		InOrder inOrder = inOrder(bloodUnitRepo, bloodMGMTView);
		inOrder.verify(bloodUnitRepo).deleteById("1");
		inOrder.verify(bloodMGMTView).bloodUnitRemoved(bloodUnitToDelete);
	}

	@Test
	public void testDeleteBloodUnitWhenBloodUnitDoesNotExist() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "AB+", 350, LocalDate.of(2030, 02, 02));

		when(bloodUnitRepo.findById("1")).thenReturn(null);

		bloodMGMTController.deleteBloodUnit(bloodUnit);

		verify(bloodMGMTView).showError("No existing blood unit with id 1", bloodUnit);

		verifyNoMoreInteractions(ignoreStubs(bloodUnitRepo));
	}

	@Test
	public void testNewReservationWhenBloodUnitIsAvailable() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		when(reservationRepo.findByBloodUnitId("1")).thenReturn(null);

		bloodMGMTController.newReservation(reservation);

		InOrder inOrder = inOrder(reservationRepo, bloodMGMTView);
		inOrder.verify(reservationRepo).save(reservation);
		inOrder.verify(bloodMGMTView).reservationAdded(reservation);
	}

	@Test
	public void testNewReservationWhenBloodUnitIsAlreadyReserved() {
		Reservation reservation = new Reservation("res2", "1", "ward2");

		Reservation existingReservation = new Reservation("res1", "1", "ward1");

		when(reservationRepo.findByBloodUnitId("1")).thenReturn(existingReservation);

		bloodMGMTController.newReservation(reservation);

		verify(bloodMGMTView).showError("Blood unit with id 1 is already reserved", null);

		verifyNoMoreInteractions(ignoreStubs(reservationRepo));
	}

	@Test
	public void testDeleteReservationWhenReservationExists() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		when(reservationRepo.findByBloodUnitId("1")).thenReturn(reservation);

		bloodMGMTController.deleteReservation(reservation);

		InOrder inOrder = inOrder(reservationRepo, bloodMGMTView);
		inOrder.verify(reservationRepo).deleteById("1");
		inOrder.verify(bloodMGMTView).reservationRemoved(reservation);
	}

	@Test
	public void testDeleteReservationWhenReservationDoesNotExist() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		when(reservationRepo.findByBloodUnitId("1")).thenReturn(null);

		bloodMGMTController.deleteReservation(reservation);

		verify(bloodMGMTView).showError("No existing reservation for blood unit with id 1", null);

		verifyNoMoreInteractions(ignoreStubs(reservationRepo));
	}

}