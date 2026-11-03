package sdams.model;

public class Instructor extends User {
public Instructor(String id, String name, String email,
        String phone, String password, String status) {
	super(id,name,email, phone, password, status);
}

@Override
public Role getRole() {
	return Role.INSTRUCTOR;
}

@Override
public String getDashboardName() {
	return "Instructor Dashboard";
}
}
