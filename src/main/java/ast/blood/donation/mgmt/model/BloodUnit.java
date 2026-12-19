package ast.blood.donation.mgmt.model;

import java.time.LocalDate;
import java.util.Objects;

public class BloodUnit {

	private String id;
	private String donorName;
	private String bloodType;
	private int volumeML;
	private LocalDate expiryDate;

	public BloodUnit() {

	}

	public BloodUnit(String id, String donorName, String bloodType, int volumeML, LocalDate expiryDate) {
		this.id = id;
		this.donorName = donorName;
		this.bloodType = bloodType;
		this.volumeML = volumeML;
		this.expiryDate = expiryDate;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDonorName() {
		return donorName;
	}

	public void setDonorName(String donorName) {
		this.donorName = donorName;
	}

	public String getBloodType() {
		return bloodType;
	}

	public void setBloodType(String bloodType) {
		this.bloodType = bloodType;
	}

	public int getVolumeML() {
		return volumeML;
	}

	public void setVolumeML(int volumeML) {
		this.volumeML = volumeML;
	}

	public LocalDate getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(LocalDate expiryDate) {
		this.expiryDate = expiryDate;
	}

	@Override
	public int hashCode() {
		return Objects.hash(bloodType, donorName, expiryDate, id, Integer.valueOf(volumeML));
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BloodUnit other = (BloodUnit) obj;
		return Objects.equals(bloodType, other.bloodType) && Objects.equals(donorName, other.donorName)
				&& Objects.equals(expiryDate, other.expiryDate) && Objects.equals(id, other.id)
				&& volumeML == other.volumeML;
	}

	@Override
	public String toString() {
		return "BloodUnit [id=" + id + ", donorName=" + donorName + ", bloodType=" + bloodType + ", volumeML="
				+ volumeML + ", expiryDate=" + expiryDate + "]";
	}

}
