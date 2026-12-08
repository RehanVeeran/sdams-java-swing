package sdams.repository;

import java.util.List;

import sdams.exception.DataAccessException;
import sdams.model.Equipment;
import sdams.model.Equipment.Status;

public class EquipmentRepository extends BaseRepository<Equipment> {

    public static final String FILE_NAME = "equipment.txt";
    public static final String HEADER =
            "id|name|category|quantity|minimumStock|location|status";

    public EquipmentRepository() {
        super(FILE_NAME, HEADER);
    }

    @Override
    protected Equipment parseLine(String line) {
        String[] p = line.split("\\|", -1);
        return new Equipment(
                p[0], p[1], p[2],
                Integer.parseInt(p[3]),
                Integer.parseInt(p[4]),
                p[5],
                Status.valueOf(p[6]));
    }

    public List<Equipment> findActive() throws DataAccessException {
        return search(e -> e.getStatus() == Status.ACTIVE);
    }

    public List<Equipment> findLowStock() throws DataAccessException {
        return search(e -> e.getStatus() == Status.ACTIVE && e.isLowStock());
    }

    public List<Equipment> searchByKeyword(String keyword) throws DataAccessException {
        String k = keyword.toLowerCase();
        return search(e -> e.getName().toLowerCase().contains(k)
                || e.getCategory().toLowerCase().contains(k)
                || e.getLocation().toLowerCase().contains(k));
    }
}