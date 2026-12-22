package ast.blood.donation.mgmt.view.swing;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.time.LocalDate;

import org.assertj.swing.annotation.GUITest;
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

		bloodUnitRepo = new BloodUnitMongoRepo(mongoClient);
		reservationRepo = new ReservationMongoRepo(mongoClient);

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

		GuiActionRunner.execute(() -> bloodMGMTController.allAvailableBloodUnits());

		assertThat(window.list("bloodUnitsList").contents()).containsExactly(bloodUnit1.toString(),
				bloodUnit2.toString());
	}

	@Test
	@GUITest
	public void testAllReservations() {
		Reservation reservation1 = new Reservation("res1", "1", "ward1");
		Reservation reservation2 = new Reservation("res2", "2", "ward2");

		reservationRepo.save(reservation1);
		reservationRepo.save(reservation2);

		GuiActionRunner.execute(() -> bloodMGMTController.allReservations());

		assertThat(window.list("reservationsList").contents()).containsExactly(reservation1.toString(),
				reservation2.toString());
	}
}