package ast.blood.donation.mgmt.repository.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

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

import ast.blood.donation.mgmt.model.BloodUnit;
import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class BloodUnitMongoTest {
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
		bloodUnitRepo = new BloodUnitMongoRepo(client, BloodUnitMongoRepo.DB_NAME, BloodUnitMongoRepo.COLLECTION_NAME);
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

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestBloodUnitToDatabse("1", "Robin", "AB+", 450, LocalDate.of(2030, 01, 01));
		addTestBloodUnitToDatabse("2", "Swift", "O-", 350, LocalDate.of(2030, 02, 01));

		assertThat(bloodUnitRepo.findAll()).containsExactly(
				new BloodUnit("1", "Robin", "AB+", 450, LocalDate.of(2030, 01, 01)),
				new BloodUnit("2", "Swift", "O-", 350, LocalDate.of(2030, 02, 01)));

	}

	@Test
	public void testFindByIdNotFound() {
		assertThat(bloodUnitRepo.findById("1")).isNull();
	}

	@Test
	public void testFindByIdFound() {
		addTestBloodUnitToDatabse("1", "Robin", "AB+", 450, LocalDate.of(2030, 01, 01));
		addTestBloodUnitToDatabse("2", "Swift", "O-", 350, LocalDate.of(2030, 02, 01));

		assertThat(bloodUnitRepo.findById("2"))
				.isEqualTo(new BloodUnit("2", "Swift", "O-", 350, LocalDate.of(2030, 02, 01)));
	}

	@Test
	public void testSave() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "AB+", 450, LocalDate.of(2030, 01, 01));
		bloodUnitRepo.save(bloodUnit);
		assertThat(readAllBloodUnitsFromDatabase()).containsExactly(bloodUnit);
	}

	@Test
	public void testDelete() {
		addTestBloodUnitToDatabse("1", "Robin", "AB+", 450, LocalDate.of(2030, 01, 01));
		bloodUnitRepo.deleteById("1");
		assertThat(readAllBloodUnitsFromDatabase()).isEmpty();
	}

	private void addTestBloodUnitToDatabse(String id, String donorName, String bloodType, int volumeML,
			LocalDate expiryDate) {
		bloodUnitCollection
				.insertOne(new Document().append("id", id).append("donorName", donorName).append("bloodType", bloodType)
						.append("volumeML", volumeML).append("expiryDate", expiryDate.toString()));
	}

	private List<BloodUnit> readAllBloodUnitsFromDatabase() {
		return StreamSupport.stream(bloodUnitCollection.find().spliterator(), false)
				.map(d -> new BloodUnit("" + d.get("id"), "" + d.get("donorName"), "" + d.get("bloodType"),
						(int) d.get("volumeML"), LocalDate.parse("" + d.get("expiryDate"))))
				.collect(Collectors.toList());
	}
}
