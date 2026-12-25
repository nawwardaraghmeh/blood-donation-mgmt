package ast.blood.donation.mgmt.app.swing;

import java.awt.EventQueue;
import java.util.concurrent.Callable;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import ast.blood.donation.mgmt.controller.BloodMGMTController;
import ast.blood.donation.mgmt.repository.mongo.BloodUnitMongoRepo;
import ast.blood.donation.mgmt.repository.mongo.ReservationMongoRepo;
import ast.blood.donation.mgmt.view.swing.BloodMGMTSwingView;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class BloodDonationMGMTSwingApp implements Callable<Void> {

	@Option(names = { "--mongo-host" }, description = "MongoDB host address")
	private String mongoHost = "localhost";

	@Option(names = { "--mongo-port" }, description = "MongoDB host port")
	private int mongoPort = 27017;

	@Option(names = { "--db-name" }, description = "Database name")
	private String databaseName = BloodUnitMongoRepo.DB_NAME;

	@Option(names = { "--blood-unit-collection" }, description = "Blood unit collection name")
	private String bloodUnitCollection = BloodUnitMongoRepo.COLLECTION_NAME;

	@Option(names = { "--reservation-collection" }, description = "Reservation collection name")
	private String reservationCollection = ReservationMongoRepo.COLLECTION_NAME;

	public static void main(String[] args) {
		new CommandLine(new BloodDonationMGMTSwingApp()).execute(args);
	}

	@Override
	public Void call() throws Exception {
		EventQueue.invokeLater(() -> {
			try {
				MongoClient client = new MongoClient(new ServerAddress(mongoHost, mongoPort));

				BloodUnitMongoRepo bloodUnitRepo = new BloodUnitMongoRepo(client, databaseName, bloodUnitCollection);

				ReservationMongoRepo reservationRepo = new ReservationMongoRepo(client, databaseName,
						reservationCollection);

				BloodMGMTSwingView view = new BloodMGMTSwingView();

				BloodMGMTController controller = new BloodMGMTController(bloodUnitRepo, reservationRepo, view);

				view.setBloodMGMTController(controller);
				view.setVisible(true);

				controller.allAvailableBloodUnits();
				controller.allReservations();

			} catch (Exception e) {
				Logger.getLogger(getClass().getName()).log(Level.SEVERE, "Exception", e);
			}
		});

		return null;
	}
}
