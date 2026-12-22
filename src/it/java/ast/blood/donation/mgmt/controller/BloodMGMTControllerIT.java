package ast.blood.donation.mgmt.controller;

import org.junit.After;
import org.junit.Before;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.mongodb.MongoClient;

import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;
import ast.blood.donation.mgmt.repository.mongo.BloodUnitMongoRepo;
import ast.blood.donation.mgmt.repository.mongo.ReservationMongoRepo;
import ast.blood.donation.mgmt.view.BloodMGMTView;

public class BloodMGMTControllerIT {

	@Mock
	private BloodMGMTView bloodMGMTView;

	private MongoClient client;
	private BloodUnitMongoRepo bloodUnitRepo;
	private ReservationMongoRepo reservationRepo;
	private BloodMGMTController bloodMGMTController;
	private AutoCloseable closeable;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);

		client = new MongoClient("localhost");

		bloodUnitRepo = new BloodUnitMongoRepo(client);
		reservationRepo = new ReservationMongoRepo(client);

		for (BloodUnit bloodUnit : bloodUnitRepo.findAll()) {
			bloodUnitRepo.deleteById(bloodUnit.getId());
		}

		for (Reservation reservation : reservationRepo.findAll()) {
			reservationRepo.deleteById(reservation.getId());
		}

		bloodMGMTController = new BloodMGMTController(bloodUnitRepo, reservationRepo, bloodMGMTView);
	}

	@After
	public void tearDown() throws Exception {
		client.close();
		closeable.close();
	}
}