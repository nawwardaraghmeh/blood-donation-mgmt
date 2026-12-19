package ast.blood.donation.mgmt.repository;

import java.util.List;

import ast.blood.donation.mgmt.model.BloodUnit;

public interface BloodUnitRepo {
	List<BloodUnit> findAll();

	BloodUnit findById(String id);

	void save(BloodUnit bloodUnit);
	
	void deleteById(String id);
}
