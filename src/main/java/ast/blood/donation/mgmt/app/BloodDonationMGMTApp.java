package ast.blood.donation.mgmt.app;

import java.awt.EventQueue;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import ast.blood.donation.mgmt.controller.BloodMGMTController;
import ast.blood.donation.mgmt.repository.mongo.BloodUnitMongoRepo;
import ast.blood.donation.mgmt.repository.mongo.ReservationMongoRepo;
import ast.blood.donation.mgmt.view.swing.BloodMGMTSwingView;

public class BloodDonationMGMTApp {

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				String mongoHost = "localhost";
				int mongoPort = 27017;

				if (args.length > 0)
					mongoHost = args[0];

				if (args.length > 1)
					mongoPort = Integer.parseInt(args[1]);

				MongoClient client = new MongoClient(new ServerAddress(mongoHost, mongoPort));

				BloodUnitMongoRepo bloodUnitRepo = new BloodUnitMongoRepo(client, BloodUnitMongoRepo.DB_NAME,
						BloodUnitMongoRepo.COLLECTION_NAME);

				ReservationMongoRepo reservationRepo = new ReservationMongoRepo(client, ReservationMongoRepo.DB_NAME,
						ReservationMongoRepo.COLLECTION_NAME);

				BloodMGMTSwingView view = new BloodMGMTSwingView();

				BloodMGMTController controller = new BloodMGMTController(bloodUnitRepo, reservationRepo, view);

				view.setBloodMGMTController(controller);
				view.setVisible(true);

				controller.allAvailableBloodUnits();
				controller.allReservations();

			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
