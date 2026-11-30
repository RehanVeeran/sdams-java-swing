package sdams.ui.student;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import sdams.exception.DataAccessException;
import sdams.util.FileHandler;

/** Read-only access to data/classes.txt through FileHandler (the Student module never edits classes). */
public class ClassCatalog {
    public static final String FILE_NAME = "classes.txt";
    public static final String HEADER = "CLASS_ID|NAME|DISCIPLINE|INSTRUCTOR_ID|FEE";

    public List<ClassInfo> findAll() throws DataAccessException {
        List<ClassInfo> list = new ArrayList<>();
        for (String line : FileHandler.readLines(FILE_NAME, HEADER)) {
            try {
                list.add(ClassInfo.fromLine(line));
            } catch (RuntimeException badLine) {
                // skip a malformed line instead of breaking every screen
            }
        }
        return list;
    }

    public Optional<ClassInfo> findById(String id) throws DataAccessException {
        return findAll().stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    public List<ClassInfo> search(Predicate<ClassInfo> condition) throws DataAccessException {
        List<ClassInfo> list = new ArrayList<>();
        for (ClassInfo c : findAll()) if (condition.test(c)) list.add(c);
        return list;
    }
}
