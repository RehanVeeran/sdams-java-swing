package sdams.repository;

import java.util.Optional;

import sdams.exception.DataAccessException;
import sdams.model.*;

public class UserRepository extends BaseRepository<User> {

    public static final String FILE_NAME = "users.txt";
    public static final String HEADER = "ID|NAME|EMAIL|PHONE|PASSWORD|STATUS|ROLE";

    public UserRepository() {
        super(FILE_NAME, HEADER);
    }

    @Override
    protected User parseLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length != 7) {
            throw new IllegalArgumentException("Expected 7 fields but found " + p.length);
        }
        String id = p[0], name = p[1], email = p[2], phone = p[3];
        String password = p[4], status = p[5];
        Role role = Role.valueOf(p[6].trim());     // text -> enum

        return switch (role) {
            case MANAGER    -> new Manager(id, name, email, phone, password, status);
            case ADMIN      -> new Administrator(id, name, email, phone, password, status);
            case INSTRUCTOR -> new Instructor(id, name, email, phone, password, status);
            case STUDENT    -> new Student(id, name, email, phone, password, status);
            case FACILITY   -> new FacilitiesOfficer(id, name, email, phone, password, status);
            case ATTENDANCE -> new AttendanceOfficer(id, name, email, phone, password, status);
        };
    }

    /** Handy for login. */
    public Optional<User> findByEmail(String email) throws DataAccessException {
        return findAll().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }
}