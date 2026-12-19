package ast.blood.donation.mgmt.repository.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.time.LocalDate;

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
import ast.blood.donation.mgmt.model.Reservation;
import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class ReservationMongoTest {

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient client;
	private ReservationMongoRepo reservationRepo;
	private MongoCollection<Document> reservationCollection;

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
		reservationRepo = new ReservationMongoRepo(client);
		MongoDatabase database = client.getDatabase(ReservationMongoRepo.DB_NAME);
		database.drop();
		reservationCollection = database.getCollection(ReservationMongoRepo.COLLECTION_NAME);
	}

	@After
	public void close() {
		client.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(reservationRepo.findAll().isEmpty());
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestReservationToDatabse("res1", "1", "ward1");
		addTestReservationToDatabse("res2", "2", "ward2");

		assertThat(reservationRepo.findAll()).containsExactly(new Reservation("res1", "1", "ward1"),
				new Reservation("res2", "2", "ward2"));

	}

	@Test
	public void testFindByBloodUnitIdNotFound() {
		assertThat(reservationRepo.findByBloodUnitId("1")).isNull();
	}

	@Test
	public void testFindByBloodUnitIdFound() {
		addTestReservationToDatabse("res1", "1", "ward1");
		addTestReservationToDatabse("res2", "2", "ward2");

		assertThat(reservationRepo.findByBloodUnitId("2")).isEqualTo(new Reservation("res2", "2", "ward2"));
	}

	private void addTestReservationToDatabse(String id, String bloodUnitId, String requestingWardName) {
		reservationCollection.insertOne(new Document().append("id", id).append("bloodUnitId", bloodUnitId)
				.append("requestingWardName", requestingWardName));
	}
}
