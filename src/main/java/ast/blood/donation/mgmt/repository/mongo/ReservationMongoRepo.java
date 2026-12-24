package ast.blood.donation.mgmt.repository.mongo;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;

import ast.blood.donation.mgmt.model.Reservation;
import ast.blood.donation.mgmt.repository.ReservationRepo;

public class ReservationMongoRepo implements ReservationRepo {

	public static final String DB_NAME = "donationMGMT";
	public static final String COLLECTION_NAME = "reservation";

	private MongoCollection<Document> reservationCollection;

	public ReservationMongoRepo(MongoClient client, String databaseName, String collectionName) {
		reservationCollection = client.getDatabase(databaseName).getCollection(collectionName);
	}

	@Override
	public List<Reservation> findAll() {
		return StreamSupport.stream(reservationCollection.find().spliterator(), false)
				.map(this::fromDocumentToReservation).collect(Collectors.toList());
	}

	private Reservation fromDocumentToReservation(Document d) {
		return new Reservation("" + d.get("id"), "" + d.get("bloodUnitId"), "" + d.get("requestingWardName"));
	}

	@Override
	public Reservation findByBloodUnitId(String bloodUnitId) {
		Document d = reservationCollection.find(Filters.eq("bloodUnitId", bloodUnitId)).first();

		if (d != null)
			return fromDocumentToReservation(d);
		return null;
	}

	@Override
	public void save(Reservation reservation) {
		reservationCollection.insertOne(
				new Document().append("id", reservation.getId()).append("bloodUnitId", reservation.getBloodUnitId())
						.append("requestingWardName", reservation.getRequestingWardName()));
	}

	@Override
	public void deleteById(String id) {
		reservationCollection.deleteOne(Filters.eq("id", id));
	}

}
