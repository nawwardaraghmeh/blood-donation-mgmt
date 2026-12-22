package ast.blood.donation.mgmt.view.swing;

import java.net.InetSocketAddress;

import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import ast.blood.donation.mgmt.controller.BloodMGMTController;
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
}