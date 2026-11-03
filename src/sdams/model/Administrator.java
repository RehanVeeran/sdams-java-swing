package sdams.model;

public class Administrator extends User {

public Administrator(String id,String name, String email,
            String phone, String password, String status) {
		super(id,name,email,phone,password,status);
	}
	
@Override
public Role getRole() {
	return Role.ADMIN;
	}
	
@Override
public String getDashboardName() {
	return "Administrator Dashboard";
	}
}
