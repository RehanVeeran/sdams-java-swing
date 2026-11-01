package sdams.model;

public abstract class User implements Storable {
	private String id;
    private String name;
    private String email;
    private String phone;
    private String password;
    private String status;

    public User(String id, String name, String email,
                String phone, String password, String status) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.status = status;
}
    public abstract Role getRole();
    public abstract String getDashboardName();

    public String getId()       { return id; }
    public String getName()     { return name; }
    public String getEmail()    { return email; }
    public String getPhone()    { return phone; }
    public String getPassword() { return password; }
    public String getStatus()   { return status; }

    public void setId(String id)             { this.id = id; }
    public void setName(String name)         { this.name = name; }
    public void setEmail(String email)       { this.email = email; }
    public void setPhone(String phone)       { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }
    public void setStatus(String status)     { this.status = status; }

    @Override
    public String toFileString() {
        return String.join("|", id, name, email, phone, password, status, getRole().name());
    }
}
