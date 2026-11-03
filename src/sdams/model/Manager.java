package sdams.model;

public class Manager extends User {
	public Manager(String id, String name, String email,
            String phone, String password, String status) {
 super(id, name, email, phone, password, status);
}

@Override
public Role getRole() {
 return Role.MANAGER;
}

@Override
public String getDashboardName() {
 return "Manager Dashboard";
}
}
