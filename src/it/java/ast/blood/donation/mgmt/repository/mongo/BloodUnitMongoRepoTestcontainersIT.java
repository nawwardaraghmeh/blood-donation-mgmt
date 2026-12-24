package ast.blood.donation.mgmt.repository.mongo;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import ast.blood.donation.mgmt.model.BloodUnit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

public class BloodUnitMongoRepoTestcontainersIT {

	@ClassRule

	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	private MongoClient client;
	private BloodUnitMongoRepo bloodUnitRepo;
	private MongoCollection<Document> bloodUnitCollection;

	@Before
	public void setup() {
		client = new MongoClient(new ServerAddress(mongo.getHost(), mongo.getMappedPort(27017)));

		bloodUnitRepo = new BloodUnitMongoRepo(client, BloodUnitMongoRepo.DB_NAME, BloodUnitMongoRepo.COLLECTION_NAME);

		MongoDatabase database = client.getDatabase(BloodUnitMongoRepo.DB_NAME);

		database.drop();

		bloodUnitCollection = database.getCollection(BloodUnitMongoRepo.COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testFindAll() {
		addTestBloodUnitToDatabase("1", "Robin", "A+", 450, LocalDate.of(2030, 01, 01));
		addTestBloodUnitToDatabase("2", "Swift", "O-", 350, LocalDate.of(2028, 01, 01));

		assertThat(bloodUnitRepo.findAll()).containsExactly(
				new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2030, 01, 01)),
				new BloodUnit("2", "Swift", "O-", 350, LocalDate.of(2028, 01, 01)));
	}

	@Test
	public void testFindById() {
		addTestBloodUnitToDatabase("1", "Robin", "A+", 450, LocalDate.of(2030, 01, 01));
		addTestBloodUnitToDatabase("2", "Swift", "O-", 350, LocalDate.of(2028, 01, 01));

		assertThat(bloodUnitRepo.findById("2"))
				.isEqualTo(new BloodUnit("2", "Swift", "O-", 350, LocalDate.of(2028, 01, 01)));
	}

	@Test
	public void testSave() {
		BloodUnit bloodUnit = new BloodUnit("1", "Robin", "A+", 450, LocalDate.of(2027, 12, 31));

		bloodUnitRepo.save(bloodUnit);

		assertThat(readAllBloodUnitsFromDatabase()).containsExactly(bloodUnit);
	}

	@Test
	public void testDelete() {
		addTestBloodUnitToDatabase("1", "Robin", "A+", 450, LocalDate.of(2027, 01, 01));

		bloodUnitRepo.deleteById("1");

		assertThat(readAllBloodUnitsFromDatabase()).isEmpty();
	}

	private void addTestBloodUnitToDatabase(String id, String donorName, String bloodType, int volumeML,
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