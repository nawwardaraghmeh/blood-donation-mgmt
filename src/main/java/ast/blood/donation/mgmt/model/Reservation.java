package ast.blood.donation.mgmt.model;

import java.util.Objects;

public class Reservation {
	private String id;
	private String bloodUnitId;
	private String requestingWardName;

	public Reservation() {
		super();
	}

	public Reservation(String id, String bloodUnitId, String requestingWardName) {
		this.id = id;
		this.bloodUnitId = bloodUnitId;
		this.requestingWardName = requestingWardName;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getBloodUnitId() {
		return bloodUnitId;
	}

	public void setBloodUnitId(String bloodUnitId) {
		this.bloodUnitId = bloodUnitId;
	}

	public String getRequestingWardName() {
		return requestingWardName;
	}

	public void setRequestingWardName(String requestingWardName) {
		this.requestingWardName = requestingWardName;
	}

	@Override
	public int hashCode() {
		return Objects.hash(bloodUnitId, id, requestingWardName);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Reservation other = (Reservation) obj;
		return Objects.equals(bloodUnitId, other.bloodUnitId) && Objects.equals(id, other.id)
				&& Objects.equals(requestingWardName, other.requestingWardName);
	}

	@Override
	public String toString() {
		return "Reservation [id=" + id + ", bloodUnitId=" + bloodUnitId + ", requestingWardName=" + requestingWardName
				+ "]";
	}

}
