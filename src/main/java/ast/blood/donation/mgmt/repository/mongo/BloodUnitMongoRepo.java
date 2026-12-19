package ast.blood.donation.mgmt.repository.mongo;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.logging.Filter;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;

import ast.blood.donation.mgmt.model.BloodUnit;
import ast.blood.donation.mgmt.repository.BloodUnitRepo;

public class BloodUnitMongoRepo implements BloodUnitRepo {

	public static final String DB_NAME = "donationMGMT";
	public static final String COLLECTION_NAME = "bloodUnit";

	private MongoCollection<Document> bloodUnitCollection;

	public BloodUnitMongoRepo(MongoClient client) {
		bloodUnitCollection = client.getDatabase(DB_NAME).getCollection(COLLECTION_NAME);
	}

	@Override
	public List<BloodUnit> findAll() {
		return StreamSupport.stream(bloodUnitCollection.find().spliterator(), false).map(this::fromDocumentToBloodUnit)
				.collect(Collectors.toList());

	}

	@Override
	public BloodUnit findById(String id) {
		Document d = bloodUnitCollection.find(Filters.eq("id", id)).first();
		if (d != null)
			return fromDocumentToBloodUnit(d);
		return null;
	}

	private BloodUnit fromDocumentToBloodUnit(Document d) {
		return new BloodUnit("" + d.get("id"), "" + d.get("donorName"), "" + d.get("bloodType"),
				(int) d.get("volumeML"), LocalDate.parse("" + d.get("expiryDate")));
	}

	@Override
	public void save(BloodUnit bloodUnit) {
		bloodUnitCollection.insertOne(new Document().append("id", bloodUnit.getId())
				.append("donorName", bloodUnit.getDonorName()).append("bloodType", bloodUnit.getBloodType())
				.append("volumeML", bloodUnit.getVolumeML()).append("expiryDate", bloodUnit.getExpiryDate().toString()));
	}

	@Override
	public void deleteById(String id) {
		bloodUnitCollection.deleteOne(Filters.eq("id", id));

	}

}
