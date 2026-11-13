package sdams.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import sdams.exception.DataAccessException;
import sdams.model.Storable;
import sdams.util.FileHandler;

public abstract class BaseRepository<T extends Storable> {

    private final String fileName;
    private final String header;

    protected BaseRepository(String fileName, String header) {
        this.fileName = fileName;
        this.header = header;
    }

    /** The one step each subclass supplies: turn a file line into an object. */
    protected abstract T parseLine(String line);

    // ---------- READ ----------

    public List<T> findAll() throws DataAccessException {
        List<T> items = new ArrayList<>();
        for (String line : FileHandler.readLines(fileName, header)) {
            try {
                items.add(parseLine(line));
            } catch (RuntimeException e) {
                throw new DataAccessException("Bad record in " + fileName + ": " + line, e);
            }
        }
        return items;
    }

    public Optional<T> findById(String id) throws DataAccessException {
        return findAll().stream()
                .filter(item -> item.getId().equals(id))
                .findFirst();
    }

    public List<T> search(Predicate<T> condition) throws DataAccessException {
        return findAll().stream()
                .filter(condition)
                .collect(Collectors.toList());
    }

    public List<String> findAllIds() throws DataAccessException {   // used by IdGenerator in Step 6
        return findAll().stream().map(Storable::getId).collect(Collectors.toList());
    }

    // ---------- WRITE ----------

    public void add(T item) throws DataAccessException {
        if (findById(item.getId()).isPresent()) {
            throw new DataAccessException("A record with ID " + item.getId() + " already exists.");
        }
        FileHandler.appendLine(fileName, header, item.toFileString());
    }

    public void update(T item) throws DataAccessException {
        List<T> all = findAll();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(item.getId())) {
                all.set(i, item);      // swap the old record for the new one
                found = true;
                break;
            }
        }
        if (!found) {
            throw new DataAccessException("No record with ID " + item.getId() + " to update.");
        }
        saveAll(all);
    }

    /** @return true if a record was removed, false if the ID did not exist */
    public boolean delete(String id) throws DataAccessException {
        List<T> all = findAll();
        boolean removed = all.removeIf(item -> item.getId().equals(id));
        if (removed) {
            saveAll(all);
        }
        return removed;
    }

    private void saveAll(List<T> items) throws DataAccessException {
        List<String> lines = new ArrayList<>();
        for (T item : items) {
            lines.add(item.toFileString());
        }
        FileHandler.overwrite(fileName, header, lines);
    }
}
