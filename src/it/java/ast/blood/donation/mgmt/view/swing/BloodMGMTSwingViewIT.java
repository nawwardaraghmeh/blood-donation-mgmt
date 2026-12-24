package ast.blood.donation.mgmt.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import ast.blood.donation.mgmt.controller.BloodMGMTController;
import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.model.Reservation;
import ast.blood.donation.mgmt.repository.mongo.BloodUnitMongoRepo;
import ast.blood.donation.mgmt.repository.mongo.ReservationMongoRepo;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;

@RunWith(GUITestRunner.class)
public class BloodMGMTSwingViewIT extends AssertJSwingJUnitTestCase {

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient mongoClient;

	private FrameFixture window;
	private BloodMGMTSwingView bloodMGMTSwingView;
	private BloodMGMTController bloodMGMTController;
	private BloodUnitMongoRepo bloodUnitRepo;
	private ReservationMongoRepo reservationRepo;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());
		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Override
	protected void onSetUp() {
		mongoClient = new MongoClient(new ServerAddress(serverAddress));

		bloodUnitRepo = new BloodUnitMongoRepo(mongoClient, BloodUnitMongoRepo.DB_NAME,
				BloodUnitMongoRepo.COLLECTION_NAME);
		reservationRepo = new ReservationMongoRepo(mongoClient, ReservationMongoRepo.DB_NAME,
				ReservationMongoRepo.COLLECTION_NAME);

		for (var bloodUnit : bloodUnitRepo.findAll()) {
			bloodUnitRepo.deleteById(bloodUnit.getId());
		}

		for (var reservation : reservationRepo.findAll()) {
			reservationRepo.deleteById(reservation.getId());
		}

		GuiActionRunner.execute(() -> {
			bloodMGMTSwingView = new BloodMGMTSwingView();

			bloodMGMTController = new BloodMGMTController(bloodUnitRepo, reservationRepo, bloodMGMTSwingView);

			bloodMGMTSwingView.setBloodMGMTController(bloodMGMTController);

			return bloodMGMTSwingView;
		});

		window = new FrameFixture(robot(), bloodMGMTSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	@GUITest
	public void testAllAvailableBloodUnits() {
		BloodUnit bloodUnit1 = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));
		BloodUnit bloodUnit2 = new BloodUnit("2", "Ramiz", "O-", 500, LocalDate.of(2027, 6, 15));

		bloodUnitRepo.save(bloodUnit1);
		bloodUnitRepo.save(bloodUnit2);

		bloodMGMTController.allAvailableBloodUnits();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list("bloodUnitsList").contents())
				.containsExactly(bloodUnit1.toString(), bloodUnit2.toString()));
	}

	@Test
	@GUITest
	public void testAllReservations() {
		Reservation reservation1 = new Reservation("res1", "1", "ward1");
		Reservation reservation2 = new Reservation("res2", "2", "ward2");

		reservationRepo.save(reservation1);
		reservationRepo.save(reservation2);

		bloodMGMTController.allReservations();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(window.list("reservationsList").contents())
				.containsExactly(reservation1.toString(), reservation2.toString()));
	}

	@Test
	@GUITest
	public void testAddBloodUnitButtonSuccess() {
		window.textBox("bloodUnitIdTextBox").enterText("1");
		window.textBox("donorNameTextBox").enterText("Robin");
		window.textBox("typeTextBox").enterText("A+");
		window.textBox("volumeTextBox").enterText("450");
		window.textBox("expiryDateTextBox").enterText("2027/01/21");

		window.button(JButtonMatcher.withText("Add Blood Unit")).click();

		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 1, 21));

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("bloodUnitsList").contents()).containsExactly(bloodUnit.toString()));
	}

	@Test
	@GUITest
	public void testAddBloodUnitButtonError() {
		BloodUnit existingBloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 1, 21));

		bloodUnitRepo.save(existingBloodUnit);

		window.textBox("bloodUnitIdTextBox").enterText("1");
		window.textBox("donorNameTextBox").enterText("Ramiz");
		window.textBox("typeTextBox").enterText("O-");
		window.textBox("volumeTextBox").enterText("500");
		window.textBox("expiryDateTextBox").enterText("2027/01/01");

		window.button(JButtonMatcher.withText("Add Blood Unit")).click();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
			assertThat(window.list("bloodUnitsList").contents()).isEmpty();

			window.label("errorMessageLabel")
					.requireText("Already existing blood unit with id 1: " + existingBloodUnit);
		});
	}

	@Test
	@GUITest
	public void testAddReservationButtonSuccess() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 1, 21));

		bloodMGMTController.newBloodUnit(bloodUnit);

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("bloodUnitsList").contents()).containsExactly(bloodUnit.toString()));

		window.list("bloodUnitsList").selectItem(0);

		window.textBox("reservationIdTextBox").enterText("res1");
		window.textBox("reservationBloodUnitIdTextBox").enterText("1");
		window.textBox("requestingWardNameTextBox").enterText("ward1");

		window.button(JButtonMatcher.withText("Add Reservation")).click();

		Reservation reservation = new Reservation("res1", "1", "ward1");

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("reservationsList").contents()).containsExactly(reservation.toString()));
	}

	@Test
	@GUITest
	public void testAddReservationButtonError() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 1, 21));

		Reservation existingReservation = new Reservation("res1", "1", "ward1");

		bloodMGMTController.newBloodUnit(bloodUnit);

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("bloodUnitsList").contents()).containsExactly(bloodUnit.toString()));

		reservationRepo.save(existingReservation);

		window.list("bloodUnitsList").selectItem(0);

		window.textBox("reservationIdTextBox").enterText("res2");
		window.textBox("reservationBloodUnitIdTextBox").enterText("1");
		window.textBox("requestingWardNameTextBox").enterText("ward2");

		window.button(JButtonMatcher.withText("Add Reservation")).click();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
			assertThat(window.list("reservationsList").contents()).isEmpty();

			window.label("errorMessageLabel").requireText("Blood unit with id 1 is already reserved: null");
		});
	}

	@Test
	@GUITest
	public void testDeleteBloodUnitButtonSuccess() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));

		bloodMGMTController.newBloodUnit(bloodUnit);

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("bloodUnitsList").contents()).containsExactly(bloodUnit.toString()));

		window.list("bloodUnitsList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected Blood Unit")).click();

		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("bloodUnitsList").contents()).isEmpty());
	}

	@Test
	@GUITest
	public void testDeleteBloodUnitButtonError() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 5, 10));

		GuiActionRunner.execute(() -> bloodMGMTSwingView.getBloodUnitsListModel().addElement(bloodUnit));

		window.list("bloodUnitsList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected Blood Unit")).click();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
			assertThat(window.list("bloodUnitsList").contents()).containsExactly(bloodUnit.toString());

			window.label("errorMessageLabel").requireText("No existing blood unit with id 1: " + bloodUnit);
		});
	}

	@Test
	@GUITest
	public void testDeleteReservationButtonSuccess() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		bloodMGMTController.newReservation(reservation);

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(
				() -> assertThat(window.list("reservationsList").contents()).containsExactly(reservation.toString()));

		window.list("reservationsList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected Reservation")).click();

		await().atMost(5, TimeUnit.SECONDS)
				.untilAsserted(() -> assertThat(window.list("reservationsList").contents()).isEmpty());
	}

	@Test
	@GUITest
	public void testDeleteReservationButtonError() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		GuiActionRunner.execute(() -> bloodMGMTSwingView.getReservationsListModel().addElement(reservation));

		window.list("reservationsList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected Reservation")).click();

		await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
			assertThat(window.list("reservationsList").contents()).containsExactly(reservation.toString());

			window.label("errorMessageLabel").requireText("No existing reservation for blood unit with id 1: null");
		});
	}
}