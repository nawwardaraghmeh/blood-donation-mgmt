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

import ast.blood.donation.mgmt.model.Reservation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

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

		reservationRepo = new ReservationMongoRepo(client, ReservationMongoRepo.DB_NAME,
				ReservationMongoRepo.COLLECTION_NAME);

		MongoDatabase database = client.getDatabase(ReservationMongoRepo.DB_NAME);

		database.drop();

		reservationCollection = database.getCollection(ReservationMongoRepo.COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testFindAll() {
		addTestReservationToDatabase("res1", "1", "ward1");
		addTestReservationToDatabase("res2", "2", "ward2");

		assertThat(reservationRepo.findAll()).containsExactly(new Reservation("res1", "1", "ward1"),
				new Reservation("res2", "2", "ward2"));
	}

	@Test
	public void testFindByBloodUnitId() {
		addTestReservationToDatabase("res1", "1", "ward1");
		addTestReservationToDatabase("res2", "2", "ward2");

		assertThat(reservationRepo.findByBloodUnitId("2")).isEqualTo(new Reservation("res2", "2", "ward2"));
	}

	@Test
	public void testSave() {
		Reservation reservation = new Reservation("res1", "1", "ward1");

		reservationRepo.save(reservation);

		assertThat(readAllReservationsFromDatabase()).containsExactly(reservation);
	}

	@Test
	public void testDelete() {
		addTestReservationToDatabase("res1", "1", "ward1");

		reservationRepo.deleteById("res1");

		assertThat(readAllReservationsFromDatabase()).isEmpty();
	}

	private void addTestReservationToDatabase(String id, String bloodUnitId, String requestingWardName) {
		reservationCollection.insertOne(new Document().append("id", id).append("bloodUnitId", bloodUnitId)
				.append("requestingWardName", requestingWardName));
	}

	private List<Reservation> readAllReservationsFromDatabase() {
		return StreamSupport.stream(reservationCollection.find().spliterator(), false).map(
				d -> new Reservation(d.getString("id"), d.getString("bloodUnitId"), d.getString("requestingWardName")))
				.collect(Collectors.toList());
	}

}
