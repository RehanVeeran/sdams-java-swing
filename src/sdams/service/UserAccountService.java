package sdams.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import sdams.exception.DataAccessException;
import sdams.exception.ValidationException;
import sdams.model.AttendanceOfficer;
import sdams.model.Administrator;
import sdams.model.FacilitiesOfficer;
import sdams.model.Instructor;
import sdams.model.Manager;
import sdams.model.Role;
import sdams.model.Student;
import sdams.model.User;
import sdams.repository.UserRepository;
import sdams.util.IdGenerator;
import sdams.util.Validator;

/**
 * Shared add / view / search / update / delete logic for user accounts kept in users.txt.
 *
 * Subclasses only say WHICH roles they manage, which ID prefix each role uses and
 * when an account may not be deleted. Everything else (validation, ID generation,
 * file access) is written once here. StaffService and StudentService extend it.
 */
public abstract class UserAccountService {

    public static final String ACTIVE = "ACTIVE";
    public static final String INACTIVE = "INACTIVE";

    /** Letters plus space . ' / - (e.g. "Ravi a/l Kumar", "Nur 'Aina"), 2-50 characters. */
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'/-]{1,49}$");

    protected final UserRepository repository;

    protected UserAccountService() {
        this(new UserRepository());
    }

    protected UserAccountService(UserRepository repository) {
        this.repository = repository;
    }

    // ---------- What each subclass must supply ----------

    /** "Staff" or "Student": used in screen titles and messages. */
    public abstract String getEntityName();

    /** Screen title, e.g. "Manage Staff". Subclasses may override. */
    public String getScreenTitle() {
        return "Manage " + getEntityName();
    }

    /** The roles this service is allowed to see and change. */
    public abstract List<Role> getManagedRoles();

    /** ID prefix for new accounts of the given role, e.g. "INS". */
    protected abstract String idPrefix(Role role);

    /**
     * @return null if the account can be deleted, otherwise a message explaining why not
     *         (for example, an instructor who still teaches classes).
     */
    public abstract String deleteBlockReason(User user) throws DataAccessException;

    // ---------- View & search ----------

    public List<User> findAll() throws DataAccessException {
        return repository.search(this::isManaged);
    }

    /**
     * @param keyword matched against ID, name, email and phone (blank = everything)
     * @param role    null = all managed roles
     * @param status  null or "All" = any status
     */
    public List<User> search(String keyword, Role role, String status) throws DataAccessException {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        return findAll().stream()
                .filter(u -> role == null || u.getRole() == role)
                .filter(u -> status == null || "All".equals(status) || u.getStatus().equalsIgnoreCase(status))
                .filter(u -> key.isEmpty()
                        || u.getId().toLowerCase().contains(key)
                        || u.getName().toLowerCase().contains(key)
                        || u.getEmail().toLowerCase().contains(key)
                        || u.getPhone().contains(key))
                .collect(Collectors.toList());
    }

    public long countActive(Role role) throws DataAccessException {
        return findAll().stream()
                .filter(u -> u.getRole() == role && ACTIVE.equalsIgnoreCase(u.getStatus()))
                .count();
    }

    /** The ID the next new account of this role will get (shown in the form before saving). */
    public String previewNextId(Role role) throws DataAccessException {
        return IdGenerator.nextId(idPrefix(role), repository.findAllIds());
    }

    // ---------- Add ----------

    public User create(Role role, String name, String email, String phone,
                       String password, String status) throws ValidationException, DataAccessException {
        if (role == null || !getManagedRoles().contains(role)) {
            throw new ValidationException("Choose a valid role.");
        }
        List<String> problems = validateDetails(name, email, phone, status, null);
        String passwordProblem = checkPassword(password);
        if (passwordProblem != null) {
            problems.add(passwordProblem);
        }
        if (!problems.isEmpty()) {
            throw new ValidationException(problems);
        }
        String id = previewNextId(role);
        User user = buildUser(role, id, name.trim(), email.trim(), phone.trim(), password, status);
        repository.add(user);
        return user;
    }

    // ---------- Update ----------

    /** @param newPassword leave blank to keep the current password */
    public User update(String id, String name, String email, String phone,
                       String newPassword, String status) throws ValidationException, DataAccessException {
        User user = getManaged(id);
        List<String> problems = validateDetails(name, email, phone, status, id);
        boolean changePassword = newPassword != null && !newPassword.isEmpty();
        if (changePassword) {
            String passwordProblem = checkPassword(newPassword);
            if (passwordProblem != null) {
                problems.add(passwordProblem);
            }
        }
        if (!problems.isEmpty()) {
            throw new ValidationException(problems);
        }
        user.setName(name.trim());
        user.setEmail(email.trim());
        user.setPhone(phone.trim());
        user.setStatus(status);
        if (changePassword) {
            user.setPassword(newPassword);
        }
        repository.update(user);
        return user;
    }

    /** Soft delete: the account stays in the file (history is kept) but can no longer be used. */
    public void deactivate(String id) throws ValidationException, DataAccessException {
        User user = getManaged(id);
        user.setStatus(INACTIVE);
        repository.update(user);
    }

    // ---------- Delete ----------

    public void delete(String id) throws ValidationException, DataAccessException {
        User user = getManaged(id);
        String reason = deleteBlockReason(user);
        if (reason != null) {
            throw new ValidationException(reason);
        }
        repository.delete(id);
    }

    // ---------- Helpers ----------

    protected boolean isManaged(User user) {
        return getManagedRoles().contains(user.getRole());
    }

    private User getManaged(String id) throws ValidationException, DataAccessException {
        Optional<User> found = repository.findById(id);
        if (found.isEmpty() || !isManaged(found.get())) {
            throw new ValidationException("No " + getEntityName().toLowerCase() + " account with ID " + id + ".");
        }
        return found.get();
    }

    /** Checks the fields shared by add and update. excludeId = the record being edited (null when adding). */
    private List<String> validateDetails(String name, String email, String phone,
                                         String status, String excludeId) throws DataAccessException {
        List<String> problems = new ArrayList<>();

        String required = Validator.required(name, "Name");
        if (required != null) {
            problems.add(required);
        } else if (!NAME.matcher(name.trim()).matches()) {
            problems.add("Name must be 2-50 letters (spaces, . ' / - allowed).");
        }

        String emailProblem = Validator.email(email);
        if (emailProblem != null) {
            problems.add(emailProblem);
        } else if (emailTaken(email.trim(), excludeId)) {
            problems.add("Email " + email.trim() + " is already used by another account.");
        }

        String phoneProblem = Validator.phone(phone);
        if (phoneProblem != null) {
            problems.add(phoneProblem);
        }

        if (!ACTIVE.equals(status) && !INACTIVE.equals(status)) {
            problems.add("Status must be ACTIVE or INACTIVE.");
        }
        return problems;
    }

    private String checkPassword(String password) {
        String problem = Validator.password(password);
        if (problem != null) {
            return problem;
        }
        if (password.contains("|")) {
            return "Password cannot contain the | character.";
        }
        if (!password.equals(password.trim())) {
            return "Password cannot start or end with a space.";
        }
        return null;
    }

    /** Email is the login key, so it must be unique across ALL roles, not only the managed ones. */
    private boolean emailTaken(String email, String excludeId) throws DataAccessException {
        return repository.findAll().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email) && !u.getId().equals(excludeId));
    }

    /** Factory method: creates the right User subclass for a role. */
    protected static User buildUser(Role role, String id, String name, String email,
                                    String phone, String password, String status) {
        return switch (role) {
            case MANAGER    -> new Manager(id, name, email, phone, password, status);
            case ADMIN      -> new Administrator(id, name, email, phone, password, status);
            case INSTRUCTOR -> new Instructor(id, name, email, phone, password, status);
            case STUDENT    -> new Student(id, name, email, phone, password, status);
            case FACILITY   -> new FacilitiesOfficer(id, name, email, phone, password, status);
            case ATTENDANCE -> new AttendanceOfficer(id, name, email, phone, password, status);
        };
    }

    /** Friendly label for a role, e.g. FACILITY -> "Facilities Officer". */
    public static String roleLabel(Role role) {
        return switch (role) {
            case MANAGER    -> "Manager";
            case ADMIN      -> "Administrator";
            case INSTRUCTOR -> "Instructor";
            case STUDENT    -> "Student";
            case FACILITY   -> "Facilities Officer";
            case ATTENDANCE -> "Attendance Officer";
        };
    }
}
