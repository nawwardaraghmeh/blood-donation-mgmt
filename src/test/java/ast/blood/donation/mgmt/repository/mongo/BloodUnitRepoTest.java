package ast.blood.donation.mgmt.repository.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;

import org.bson.Document;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class BloodUnitRepoTest {
	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient client;
	private BloodUnitMongoRepo bloodUnitRepo;
	private MongoCollection<Document> bloodUnitCollection;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());
		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Before
	public void setup() {
		client = new MongoClient(new ServerAddress(serverAddress));
		bloodUnitRepo = new BloodUnitMongoRepo(client);
		MongoDatabase database = client.getDatabase(BloodUnitMongoRepo.DB_NAME);
		database.drop();
		bloodUnitCollection = database.getCollection(BloodUnitMongoRepo.COLLECTION_NAME);
	}

	@After
	public void close() {
		client.close();
	}
	
	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(bloodUnitRepo.findAll().isEmpty());
	}
}
