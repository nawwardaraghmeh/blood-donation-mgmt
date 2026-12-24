package ast.blood.donation.mgmt.view.swing;

import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.client.model.Filters;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.bson.Document;
import org.assertj.swing.finder.WindowFinder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.launcher.ApplicationLauncher.application;

import java.time.LocalDate;
import java.util.regex.Pattern;

@RunWith(GUITestRunner.class)
public class BloodDonationMGMTAppE2E extends AssertJSwingJUnitTestCase {

	private static final String DB_NAME = "blood-donation-e2e";
	private static final String BLOOD_UNIT_COLLECTION = "blood-units";
	private static final String RESERVATION_COLLECTION = "reservations";

	private MongoClient mongoClient;
	private FrameFixture window;

	private static final String BLOOD_UNIT_FIXTURE_1_ID = "1";
	private static final String BLOOD_UNIT_FIXTURE_1_DONOR = "Robin";

	private static final String BLOOD_UNIT_FIXTURE_2_ID = "2";
	private static final String BLOOD_UNIT_FIXTURE_2_DONOR = "Ramiz";

	private static final String RESERVATION_FIXTURE_1_ID = "res1";
	private static final String RESERVATION_FIXTURE_1_WARD = "Careggi Ospedale";

	private static final String RESERVATION_FIXTURE_2_ID = "res2";
	private static final String RESERVATION_FIXTURE_2_WARD = "Santa Maria Nuova";

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.18");

	@Override
	protected void onSetUp() {

		String containerIpAddress = mongo.getHost();
		Integer mappedPort = mongo.getFirstMappedPort();

		mongoClient = new MongoClient(containerIpAddress, mappedPort);

		mongoClient.getDatabase(DB_NAME).drop();

		addTestBloodUnitToDatabase(BLOOD_UNIT_FIXTURE_1_ID, BLOOD_UNIT_FIXTURE_1_DONOR, "A+", 450,
				LocalDate.of(2027, 06, 15));

		addTestBloodUnitToDatabase(BLOOD_UNIT_FIXTURE_2_ID, BLOOD_UNIT_FIXTURE_2_DONOR, "O-", 500,
				LocalDate.of(2027, 07, 20));

		addTestReservationToDatabase(RESERVATION_FIXTURE_1_ID, BLOOD_UNIT_FIXTURE_1_ID, RESERVATION_FIXTURE_1_WARD);

		addTestReservationToDatabase(RESERVATION_FIXTURE_2_ID, BLOOD_UNIT_FIXTURE_2_ID, RESERVATION_FIXTURE_2_WARD);

		application("ast.blood.donation.mgmt.app.swing.BloodDonationMGMTSwingApp")
				.withArgs("--mongo-host=" + containerIpAddress, "--mongo-port=" + mappedPort, "--db-name=" + DB_NAME,
						"--blood-unit-collection=" + BLOOD_UNIT_COLLECTION,
						"--reservation-collection=" + RESERVATION_COLLECTION)
				.start();

		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
			@Override
			protected boolean isMatching(JFrame frame) {
				return "Blood Donation Management".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	@GUITest
	public void testOnStartAllBloodUnitsAreShown() {
		assertThat(window.list("bloodUnitsList").contents())
				.anySatisfy(e -> assertThat(e).contains(BLOOD_UNIT_FIXTURE_1_ID, BLOOD_UNIT_FIXTURE_1_DONOR))
				.anySatisfy(e -> assertThat(e).contains(BLOOD_UNIT_FIXTURE_2_ID, BLOOD_UNIT_FIXTURE_2_DONOR));
	}

	@Test
	@GUITest
	public void testAddBloodUnitSuccess() {
		window.textBox("bloodUnitIdTextBox").enterText("10");
		window.textBox("donorNameTextBox").enterText("New Donor");
		window.textBox("typeTextBox").enterText("B+");
		window.textBox("volumeTextBox").enterText("450");
		window.textBox("expiryDateTextBox").enterText("2027/10/10");
		assertThat(window.button(JButtonMatcher.withText("Add Blood Unit")).isEnabled()).isTrue();

		window.button(JButtonMatcher.withText("Add Blood Unit")).click();
		System.out.println("Error label: " + window.label("errorMessageLabel").text());

		assertThat(window.list("bloodUnitsList").contents()).anySatisfy(e -> assertThat(e).contains("10", "New Donor"));
	}

	@Test
	@GUITest
	public void testAddBloodUnitError() {
		window.textBox("bloodUnitIdTextBox").enterText(BLOOD_UNIT_FIXTURE_1_ID);

		window.textBox("donorNameTextBox").enterText("Another Donor");
		window.textBox("typeTextBox").enterText("B+");
		window.textBox("volumeTextBox").enterText("450");
		window.textBox("expiryDateTextBox").enterText("2027/08/15");

		window.button(JButtonMatcher.withText("Add Blood Unit")).click();

		assertThat(window.label("errorMessageLabel").text()).contains(BLOOD_UNIT_FIXTURE_1_ID,
				BLOOD_UNIT_FIXTURE_1_DONOR);
	}

	@Test
	@GUITest
	public void testDeleteBloodUnitSuccess() {

		window.list("bloodUnitsList").selectItem(Pattern.compile(".*" + BLOOD_UNIT_FIXTURE_1_DONOR + ".*"));

		window.button(JButtonMatcher.withText("Delete Selected Blood Unit")).click();

		assertThat(window.list("bloodUnitsList").contents()).noneMatch(e -> e.contains(BLOOD_UNIT_FIXTURE_1_DONOR));
	}

	@Test
	@GUITest
	public void testDeleteBloodUnitError() {

		window.list("bloodUnitsList").selectItem(Pattern.compile(".*" + BLOOD_UNIT_FIXTURE_1_DONOR + ".*"));

		removeTestBloodUnitFromDatabase(BLOOD_UNIT_FIXTURE_1_ID);

		window.button(JButtonMatcher.withText("Delete Selected Blood Unit")).click();

		assertThat(window.label("errorMessageLabel").text()).contains(BLOOD_UNIT_FIXTURE_1_ID,
				BLOOD_UNIT_FIXTURE_1_DONOR);
	}

	@Test
	@GUITest
	public void testOnStartAllReservationsAreShown() {

		assertThat(window.list("reservationsList").contents())
				.anySatisfy(e -> assertThat(e).contains(RESERVATION_FIXTURE_1_ID, RESERVATION_FIXTURE_1_WARD));

		assertThat(window.list("reservationsList").contents())
				.anySatisfy(e -> assertThat(e).contains(RESERVATION_FIXTURE_2_ID, RESERVATION_FIXTURE_2_WARD));
	}

	@Test
	@GUITest
	public void testAddReservationSuccess() {
		window.list("bloodUnitsList").selectItem(Pattern.compile(".*" + BLOOD_UNIT_FIXTURE_1_DONOR + ".*"));

		window.textBox("reservationIdTextBox").enterText("res1");
		window.textBox("reservationBloodUnitIdTextBox").enterText(BLOOD_UNIT_FIXTURE_1_ID);
		window.textBox("requestingWardNameTextBox").enterText("Careggi Ospedale");

		window.button(JButtonMatcher.withText("Add Reservation")).click();

		assertThat(window.list("reservationsList").contents())
				.anySatisfy(e -> assertThat(e).contains("res1", "Careggi Ospedale"));
	}

	@Test
	@GUITest
	public void testAddReservationForAlreadyReservedBloodUnitShouldShowError() {
		window.list("bloodUnitsList").clickItem(Pattern.compile(".*" + BLOOD_UNIT_FIXTURE_1_DONOR + ".*"));

		window.textBox("reservationIdTextBox").enterText("res3");
		window.textBox("reservationBloodUnitIdTextBox").enterText(BLOOD_UNIT_FIXTURE_1_ID);
		window.textBox("requestingWardNameTextBox").enterText("Santa Maria Nuova");

		window.button(JButtonMatcher.withText("Add Reservation")).click();

		assertThat(window.label("errorMessageLabel").text()).contains(BLOOD_UNIT_FIXTURE_1_ID);
	}

	@Test
	@GUITest
	public void testDeleteReservationSuccess() {
		window.list("reservationsList").selectItem(Pattern.compile(".*" + RESERVATION_FIXTURE_1_WARD + ".*"));

		window.button(JButtonMatcher.withText("Delete Selected Reservation")).click();

		assertThat(window.list("reservationsList").contents()).noneMatch(e -> e.contains(RESERVATION_FIXTURE_1_WARD));
	}

	@Test
	@GUITest
	public void testDeleteReservationError() {
		window.list("reservationsList").selectItem(Pattern.compile(".*" + RESERVATION_FIXTURE_1_WARD + ".*"));

		removeTestReservationFromDatabase(RESERVATION_FIXTURE_1_ID);

		window.button(JButtonMatcher.withText("Delete Selected Reservation")).click();

		assertThat(window.label("errorMessageLabel").text()).contains(BLOOD_UNIT_FIXTURE_1_ID);
	}

	private void addTestBloodUnitToDatabase(String id, String donorName, String bloodType, int volumeML,
			LocalDate expiryDate) {

		mongoClient.getDatabase(DB_NAME).getCollection(BLOOD_UNIT_COLLECTION)
				.insertOne(new Document().append("id", id).append("donorName", donorName).append("bloodType", bloodType)
						.append("volumeML", volumeML).append("expiryDate", expiryDate.toString()));
	}

	private void removeTestBloodUnitFromDatabase(String id) {

		mongoClient.getDatabase(DB_NAME).getCollection(BLOOD_UNIT_COLLECTION).deleteOne(Filters.eq("id", id));
	}

	private void addTestReservationToDatabase(String id, String bloodUnitId, String requestingWardName) {

		mongoClient.getDatabase(DB_NAME).getCollection(RESERVATION_COLLECTION).insertOne(new Document().append("id", id)
				.append("bloodUnitId", bloodUnitId).append("requestingWardName", requestingWardName));
	}

	private void removeTestReservationFromDatabase(String id) {
		mongoClient.getDatabase(DB_NAME).getCollection(RESERVATION_COLLECTION).deleteOne(Filters.eq("id", id));
	}
}