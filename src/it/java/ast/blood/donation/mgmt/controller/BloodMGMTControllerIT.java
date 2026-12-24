package ast.blood.donation.mgmt.controller;

import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import static java.util.Arrays.asList;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;
import ast.blood.donation.mgmt.repository.mongo.BloodUnitMongoRepo;
import ast.blood.donation.mgmt.repository.mongo.ReservationMongoRepo;
import ast.blood.donation.mgmt.view.BloodMGMTView;

/*
 * to run this test from Eclipse outside of Maven, start a MongoDB container manually:
 * docker run -p 27017:27017 --rm mongo:4.4.3
 * the Docker Maven Plugin starts the container automatically during the Maven build.
 */

public class BloodMGMTControllerIT {

	@Mock
	private BloodMGMTView bloodMGMTView;

	private MongoClient client;
	private BloodUnitMongoRepo bloodUnitRepo;
	private ReservationMongoRepo reservationRepo;
	private BloodMGMTController bloodMGMTController;
	private AutoCloseable closeable;

	private static int mongoPort = Integer.parseInt(System.getProperty("mongo.port", "27017"));

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);

		client = new MongoClient(new ServerAddress("localhost", mongoPort));

		bloodUnitRepo = new BloodUnitMongoRepo(client, BloodUnitMongoRepo.DB_NAME, BloodUnitMongoRepo.COLLECTION_NAME);
		reservationRepo = new ReservationMongoRepo(client, ReservationMongoRepo.DB_NAME,
				ReservationMongoRepo.COLLECTION_NAME);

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

	@Test
	public void testAllAvailableBloodUnits() {
		BloodUnit bloodUnit1 = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));
		BloodUnit bloodUnit2 = new BloodUnit("2", "Ramiz", "O-", 500, LocalDate.of(2027, 6, 15));

		bloodUnitRepo.save(bloodUnit1);
		bloodUnitRepo.save(bloodUnit2);

		bloodMGMTController.allAvailableBloodUnits();

		verify(bloodMGMTView).showAvailableBloodUnits(asList(bloodUnit1, bloodUnit2));
	}

	@Test
	public void testAllReservations() {
		Reservation reservation1 = new Reservation("res1", "1", "ward1");
		Reservation reservation2 = new Reservation("res2", "2", "ward2");

		reservationRepo.save(reservation1);
		reservationRepo.save(reservation2);

		bloodMGMTController.allReservations();

		verify(bloodMGMTView).showReservations(asList(reservation1, reservation2));
	}

	@Test
	public void testNewBloodUnit() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));

		bloodMGMTController.newBloodUnit(bloodUnit);

		verify(bloodMGMTView).bloodUnitAdded(bloodUnit);
	}

	@Test
	public void testNewReservation() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		bloodMGMTController.newReservation(reservation);

		verify(bloodMGMTView).reservationAdded(reservation);
	}

	@Test
	public void testDeleteBloodUnit() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));

		bloodUnitRepo.save(bloodUnit);

		bloodMGMTController.deleteBloodUnit(bloodUnit);

		verify(bloodMGMTView).bloodUnitRemoved(bloodUnit);
	}

	@Test
	public void testDeleteReservation() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		reservationRepo.save(reservation);

		bloodMGMTController.deleteReservation(reservation);

		verify(bloodMGMTView).reservationRemoved(reservation);
	}
}