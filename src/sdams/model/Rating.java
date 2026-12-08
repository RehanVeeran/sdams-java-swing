package sdams.model;

public class Rating implements Storable {

    private String ratingId;
    private String studentId;
    private String instructorId;
    private String classId;
    private int score;
    private String comment;

    public Rating(String ratingId, String studentId, String instructorId,
                  String classId, int score, String comment) {
        if (score < 1 || score > 5)
            throw new IllegalArgumentException("Score must be 1 to 5.");
        if (comment != null && comment.length() > 200)
            throw new IllegalArgumentException("Comment must be 200 characters or less.");
        this.ratingId = ratingId;
        this.studentId = studentId;
        this.instructorId = instructorId;
        this.classId = classId;
        this.score = score;
        this.comment = comment == null ? "" : comment;
    }

    @Override
    public String getId() { return ratingId; }

    public String getRatingId() { return ratingId; }
    public String getStudentId() { return studentId; }
    public String getInstructorId() { return instructorId; }
    public String getClassId() { return classId; }
    public int getScore() { return score; }
    public String getComment() { return comment; }

    @Override
    public String toFileString() {
        // "|" and line breaks in a comment would break the file format
        String safe = comment.replace("|", "/").replace("\r", " ").replace("\n", " ");
        return String.join("|", ratingId, studentId, instructorId, classId,
                String.valueOf(score), safe);
    }

    /** Rebuilds a Rating from one line written by toFileString(). */
    public static Rating fromFileString(String line) {
        String[] p = line.split("\\|", 6);
        String comment = p.length > 5 ? p[5] : "";
        return new Rating(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]), comment);
    }
}