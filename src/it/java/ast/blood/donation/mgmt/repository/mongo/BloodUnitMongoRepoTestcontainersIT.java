package ast.blood.donation.mgmt.repository.mongo;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import org.testcontainers.containers.GenericContainer;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import org.bson.Document;

public class BloodUnitMongoRepoTestcontainersIT {

	@SuppressWarnings("rawtypes")
	@ClassRule
	public static final GenericContainer mongo = new GenericContainer("mongo:4.4.3").withExposedPorts(27017);

	private MongoClient client;
	private BloodUnitMongoRepo bloodUnitRepo;
	private MongoCollection<Document> bloodUnitCollection;

	@Before
	public void setup() {
		client = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getMappedPort(27017)));

		bloodUnitRepo = new BloodUnitMongoRepo(client);

		MongoDatabase database = client.getDatabase(BloodUnitMongoRepo.DB_NAME);

		database.drop();

		bloodUnitCollection = database.getCollection(BloodUnitMongoRepo.COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void test() {
	}
}