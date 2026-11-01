package sdams.model;

public class FacilitiesOfficer extends User {
	
	public FacilitiesOfficer(String id,String name, String email,
            String phone, String password, String status) {
		super(id, name, email, phone, password, status);
	}

	@Override
	public Role getRole() {
		return Role.FACILITY;
	}
	
	@Override
	public String getDashboardName() {
		return "Facility Dashboard";
	}
}
