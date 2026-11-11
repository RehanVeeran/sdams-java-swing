package sdams.model;

public class Rating {

    private String ratingId;
    private String studentId;
    private String instructorId;
    private String classId;
    private int score;        // 1 to 5
    private String comment;   // max 200 characters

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

    public String getRatingId() { return ratingId; }
    public String getStudentId() { return studentId; }
    public String getInstructorId() { return instructorId; }
    public String getClassId() { return classId; }
    public int getScore() { return score; }
    public String getComment() { return comment; }
}
