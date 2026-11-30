package sdams.repository;

import java.time.LocalDate;
import java.util.List;

import sdams.exception.DataAccessException;
import sdams.model.FacilityProblem;
import sdams.model.FacilityProblem.Priority;
import sdams.model.FacilityProblem.Status;

public class FacilityProblemRepository extends BaseRepository<FacilityProblem> {

    public static final String FILE_NAME = "facility_problems.txt";
    public static final String HEADER =
            "id|title|description|location|priority|status|reportedBy|reportedDate|remarks";

    public FacilityProblemRepository() {
        super(FILE_NAME, HEADER);
    }

    @Override
    protected FacilityProblem parseLine(String line) {
        // the -1 keeps empty fields at the end, such as blank remarks
        String[] p = line.split("\\|", -1);
        return new FacilityProblem(
                p[0], p[1], p[2], p[3],
                Priority.valueOf(p[4]),
                Status.valueOf(p[5]),
                p[6],
                LocalDate.parse(p[7]),
                p.length > 8 ? p[8] : "");
    }

    public List<FacilityProblem> findByStatus(Status status) throws DataAccessException {
        return search(fp -> fp.getStatus() == status);
    }

    public List<FacilityProblem> findByPriority(Priority priority) throws DataAccessException {
        return search(fp -> fp.getPriority() == priority);
    }

    public List<FacilityProblem> searchByKeyword(String keyword) throws DataAccessException {
        String k = keyword.toLowerCase();
        return search(fp -> fp.getTitle().toLowerCase().contains(k)
                || fp.getLocation().toLowerCase().contains(k)
                || fp.getDescription().toLowerCase().contains(k));
    }
}