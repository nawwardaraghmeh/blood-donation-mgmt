package ast.blood.donation.mgmt.mvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import org.testcontainers.containers.MongoDBContainer;

import ast.blood.donation.mgmt.controller.BloodMGMTController;
import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;
import ast.blood.donation.mgmt.repository.mongo.BloodUnitMongoRepo;
import ast.blood.donation.mgmt.repository.mongo.ReservationMongoRepo;
import ast.blood.donation.mgmt.view.swing.BloodMGMTSwingView;

@RunWith(GUITestRunner.class)
public class ModelViewControllerIT extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	private MongoClient mongoClient;

	private FrameFixture window;
	private BloodMGMTController bloodMGMTController;
	private BloodUnitMongoRepo bloodUnitRepo;
	private ReservationMongoRepo reservationRepo;

	@Override
	protected void onSetUp() {

		mongoClient = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getMappedPort(27017)));

		bloodUnitRepo = new BloodUnitMongoRepo(mongoClient, BloodUnitMongoRepo.DB_NAME,
				BloodUnitMongoRepo.COLLECTION_NAME);
		reservationRepo = new ReservationMongoRepo(mongoClient, ReservationMongoRepo.DB_NAME,
				ReservationMongoRepo.COLLECTION_NAME);

		for (BloodUnit bloodUnit : bloodUnitRepo.findAll()) {
			bloodUnitRepo.deleteById(bloodUnit.getId());
		}

		for (Reservation reservation : reservationRepo.findAll()) {
			reservationRepo.deleteById(reservation.getId());
		}

		window = new FrameFixture(robot(), GuiActionRunner.execute(() -> {
			BloodMGMTSwingView bloodMGMTSwingView = new BloodMGMTSwingView();

			bloodMGMTController = new BloodMGMTController(bloodUnitRepo, reservationRepo, bloodMGMTSwingView);

			bloodMGMTSwingView.setBloodMGMTController(bloodMGMTController);

			return bloodMGMTSwingView;
		}));

		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	public void testAddBloodUnit() {
		window.textBox("bloodUnitIdTextBox").enterText("1");
		window.textBox("donorNameTextBox").enterText("Robin");
		window.textBox("typeTextBox").enterText("A+");
		window.textBox("volumeTextBox").enterText("450");
		window.textBox("expiryDateTextBox").enterText("2027/05/10");

		window.button(JButtonMatcher.withText("Add Blood Unit")).click();

		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));

		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(bloodUnitRepo.findById("1")).isEqualTo(bloodUnit));
	}

	@Test
	public void testDeleteBloodUnit() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));

		bloodUnitRepo.save(bloodUnit);

		bloodMGMTController.allAvailableBloodUnits();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("bloodUnitsList").contents()).containsExactly(bloodUnit.toString()));

		window.list("bloodUnitsList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected Blood Unit")).click();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(bloodUnitRepo.findById("1")).isNull());
	}

	@Test
	public void testAddReservation() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));

		bloodUnitRepo.save(bloodUnit);

		bloodMGMTController.allAvailableBloodUnits();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("bloodUnitsList").contents()).containsExactly(bloodUnit.toString()));

		window.list("bloodUnitsList").selectItem(0);

		window.textBox("reservationIdTextBox").enterText("res1");
		window.textBox("reservationBloodUnitIdTextBox").enterText("1");
		window.textBox("requestingWardNameTextBox").enterText("ward1");

		window.button(JButtonMatcher.withText("Add Reservation")).click();

		Reservation reservation = new Reservation("res1", "1", "ward1");

		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(reservationRepo.findByBloodUnitId("1")).isEqualTo(reservation));
	}

	@Test
	public void testDeleteReservation() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		reservationRepo.save(reservation);

		bloodMGMTController.allReservations();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("reservationsList").contents()).containsExactly(reservation.toString()));

		window.list("reservationsList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected Reservation")).click();

		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(reservationRepo.findByBloodUnitId("1")).isNull());
	}
}