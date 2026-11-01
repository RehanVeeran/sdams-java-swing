package sdams.model;

public class Student extends User {
	public Student(String id, String name, String email,
            String phone, String password, String status) {
 super(id, name, email, phone, password, status);
}

@Override
public Role getRole() {
 return Role.STUDENT;
}

@Override
public String getDashboardName() {
 return "Student Dashboard";
}
}
