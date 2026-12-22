package ast.blood.donation.mgmt.repository.mongo;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;

import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import org.bson.Document;

public class ReservationMongoRepoTestcontainersIT {

	@ClassRule

	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	private MongoClient client;
	private ReservationMongoRepo reservationRepo;
	private MongoCollection<Document> reservationCollection;

	@Before
	public void setup() {
		client = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getMappedPort(27017)));

		reservationRepo = new ReservationMongoRepo(client);

		MongoDatabase database = client.getDatabase(ReservationMongoRepo.DB_NAME);

		database.drop();

		reservationCollection = database.getCollection(ReservationMongoRepo.COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

}
