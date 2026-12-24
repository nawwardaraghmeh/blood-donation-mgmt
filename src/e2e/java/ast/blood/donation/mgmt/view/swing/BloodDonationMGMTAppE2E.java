package ast.blood.donation.mgmt.view.swing;

import org.junit.ClassRule;
import org.junit.runner.RunWith;

import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;

import javax.swing.JFrame;

import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.bson.Document;
import org.assertj.swing.finder.WindowFinder;

import static org.assertj.swing.launcher.ApplicationLauncher.application;

import java.time.LocalDate;

@RunWith(GUITestRunner.class)
public class BloodDonationMGMTAppE2E extends AssertJSwingJUnitTestCase {

	private static final String DB_NAME = "blood-donation-e2e";
	private static final String BLOOD_UNIT_COLLECTION = "blood-units";
	private static final String RESERVATION_COLLECTION = "reservations";

	private MongoClient mongoClient;
	private FrameFixture window;

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.18");

	@Override
	protected void onSetUp() {

		String containerIpAddress = mongo.getHost();
		Integer mappedPort = mongo.getFirstMappedPort();

		mongoClient = new MongoClient(containerIpAddress, mappedPort);

		mongoClient.getDatabase(DB_NAME).drop();

		addTestBloodUnitToDatabase("1", "Robin", "A+", 450, LocalDate.of(2030, 10, 10));
		addTestBloodUnitToDatabase("2", "Ramiz", "O-", 500, LocalDate.of(2030, 10, 01));

		application("ast.blood.donation.mgmt.app.swing.BloodDonationMGMTAppSwing")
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

	private void addTestBloodUnitToDatabase(String id, String donorName, String bloodType, int volumeML,
			LocalDate expiryDate) {

		mongoClient.getDatabase(DB_NAME).getCollection(BLOOD_UNIT_COLLECTION)
				.insertOne(new Document().append("id", id).append("donorName", donorName).append("bloodType", bloodType)
						.append("volumeML", volumeML).append("expiryDate", expiryDate.toString()));
	}
}