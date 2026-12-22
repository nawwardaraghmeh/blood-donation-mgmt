package ast.blood.donation.mgmt.mvc;

import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.ClassRule;
import org.junit.runner.RunWith;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import org.testcontainers.containers.MongoDBContainer;

import ast.blood.donation.mgmt.controller.BloodMGMTController;
import ast.blood.donation.mgmt.model.BloodUnit;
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

		bloodUnitRepo = new BloodUnitMongoRepo(mongoClient);
		reservationRepo = new ReservationMongoRepo(mongoClient);

		for (BloodUnit bloodUnit : bloodUnitRepo.findAll()) {
			bloodUnitRepo.deleteById(bloodUnit.getId());
		}

		for (var reservation : reservationRepo.findAll()) {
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
}