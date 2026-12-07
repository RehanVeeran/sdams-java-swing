package sdams.repository;

import java.time.LocalDate;
import java.time.LocalTime;

import sdams.model.ClassSession;

public class ClassSessionRepository extends BaseRepository<ClassSession> {

    public static final String FILE_NAME = "classes.txt";
    public static final String HEADER = "CLASS_ID|DISCIPLINE|INSTRUCTOR_ID|DATE|START|END|ROOM|CAPACITY|FEE|STATUS";

    public ClassSessionRepository() {
        super(FILE_NAME, HEADER);
    }

	@Override
	protected ClassSession parseLine(String line) {
		String[] p = line.split("\\|", -1);
        if (p.length != 10) {
            throw new IllegalArgumentException("Expected 10 fields but found " + p.length);
        }
		return new ClassSession(p[0], p[1], p[2], LocalDate.parse(p[3]), LocalTime.parse(p[4]), LocalTime.parse(p[5]), p[6], Integer.parseInt(p[7]), Double.parseDouble(p[8]), p[9]);
	}
	
}
