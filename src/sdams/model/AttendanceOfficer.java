package sdams.model;

public class AttendanceOfficer extends User {
	public AttendanceOfficer(String id,String name, String email,
            String phone, String password, String status) {
		super(id, name, email, phone, password, status);
	}

	@Override
	public Role getRole() {
		return Role.ATTENDANCE;
	}
	
	@Override
	public String getDashboardName() {
		return "Attendance Dashboard";
	}
}
