package ast.blood.donation.mgmt.controller;

import org.junit.After;
import org.junit.Before;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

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

}