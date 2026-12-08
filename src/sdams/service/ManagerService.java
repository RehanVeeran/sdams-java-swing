package sdams.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sdams.exception.DataAccessException;
import sdams.model.Administrator;
import sdams.model.Role;
import sdams.model.User;
import sdams.repository.UserRepository;

/**
 * Everything the Manager and the Login screen need from the user file.
 * All reading and writing goes through the core UserRepository.
 */
public class ManagerService {

    private static final Pattern ID = Pattern.compile("^([A-Za-z]+)(\\d+)$");

    private final UserRepository repository = new UserRepository();

    // ------------------------------------------------------------ reading
    public List<UserView> all() throws DataAccessException {
        List<UserView> views = new ArrayList<>();
        for (User u : repository.findAll()) {
            views.add(new UserView(u));
        }
        return views;
    }

    public List<UserView> administrators() throws DataAccessException {
        List<UserView> result = new ArrayList<>();
        for (UserView v : all()) {
            if (v.role == Role.ADMIN) {
                result.add(v);
            }
        }
        return result;
    }

    /** Administrators, instructors, facilities officers and attendance officers. */
    public List<UserView> staff() throws DataAccessException {
        List<UserView> result = new ArrayList<>();
        for (UserView v : all()) {
            for (Role r : UserView.STAFF_ROLES) {
                if (v.role == r) {
                    result.add(v);
                    break;
                }
            }
        }
        return result;
    }

    /** Login: returns the user if the email and password match, otherwise null. */
    public UserView authenticate(String email, String password) throws DataAccessException {
        Optional<User> found = repository.findByEmail(email);
        if (!found.isPresent()) {
            return null;
        }
        UserView view = new UserView(found.get());
        return view.password.equals(password) ? view : null;
    }

    /** True if another user (not exceptId) already has this email. */
    public boolean emailTaken(String email, String exceptId) throws DataAccessException {
        for (UserView v : all()) {
            if (v.email.equalsIgnoreCase(email) && !v.id.equals(exceptId)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------ writing (administrators only)
    /** Adds an administrator with a new ID and returns that ID. */
    public String addAdministrator(String name, String email, String phone,
                                   String password, String status) throws DataAccessException {
        String id = nextAdministratorId();
        repository.add(new Administrator(id, name, email, phone, password, status));
        return id;
    }

    /** Updates an administrator. A blank password keeps the old one. */
    public void updateAdministrator(String id, String name, String email, String phone,
                                    String password, String status) throws DataAccessException {
        UserView existing = requireAdministrator(id);
        String newPassword = password.isEmpty() ? existing.password : password;
        repository.update(new Administrator(id, name, email, phone, newPassword, status));
    }

    public void deleteAdministrator(String id) throws DataAccessException {
        requireAdministrator(id);
        repository.delete(id);
    }

    private UserView requireAdministrator(String id) throws DataAccessException {
        Optional<User> found = repository.findById(id);
        if (!found.isPresent()) {
            throw new DataAccessException("No user with ID " + id + ".");
        }
        UserView view = new UserView(found.get());
        if (view.role != Role.ADMIN) {
            throw new DataAccessException("Only administrator accounts can be changed here.");
        }
        return view;
    }

    /** Follows the file's own pattern, e.g. ADM001 -> ADM002 (default prefix ADM, 3 digits). */
    private String nextAdministratorId() throws DataAccessException {
        String prefix = "ADM";
        int width = 3;
        for (UserView v : administrators()) {
            Matcher m = ID.matcher(v.id);
            if (m.matches()) {
                prefix = m.group(1);
                width = m.group(2).length();
                break;
            }
        }
        int max = 0;
        for (String id : repository.findAllIds()) {
            Matcher m = ID.matcher(id);
            if (m.matches() && m.group(1).equals(prefix)) {
                max = Math.max(max, Integer.parseInt(m.group(2)));
            }
        }
        return prefix + String.format("%0" + width + "d", max + 1);
    }
}
