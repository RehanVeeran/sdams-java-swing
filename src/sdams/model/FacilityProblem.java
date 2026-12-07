package sdams.model;

import java.time.LocalDate;

public class FacilityProblem implements Storable {

    public enum Priority { LOW, MEDIUM, HIGH, CRITICAL }

    public enum Status { OPEN, IN_PROGRESS, RESOLVED, INACTIVE }

    private String problemId;
    private String title;
    private String description;
    private String location;
    private Priority priority;
    private Status status;
    private String reportedBy;
    private LocalDate reportedDate;
    private String remarks;

    public FacilityProblem(String problemId, String title, String description,
                           String location, Priority priority, Status status,
                           String reportedBy, LocalDate reportedDate, String remarks) {
        this.problemId = problemId;
        this.title = title;
        this.description = description;
        this.location = location;
        this.priority = priority;
        this.status = status;
        this.reportedBy = reportedBy;
        this.reportedDate = reportedDate;
        this.remarks = (remarks == null) ? "" : remarks;
    }

    @Override
    public String getId() {
        return problemId;
    }

    @Override
    public String toFileString() {
        return problemId + "|" + clean(title) + "|" + clean(description) + "|"
                + clean(location) + "|" + priority.name() + "|" + status.name() + "|"
                + reportedBy + "|" + reportedDate + "|" + clean(remarks);
    }

    // a "|" or a line break inside a field would break the text file
    private String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("|", "/").replace("\n", " ").replace("\r", " ");
    }

    public String getProblemId() { return problemId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public Priority getPriority() { return priority; }
    public Status getStatus() { return status; }
    public String getReportedBy() { return reportedBy; }
    public LocalDate getReportedDate() { return reportedDate; }
    public String getRemarks() { return remarks; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public void setStatus(Status status) { this.status = status; }
    public void setRemarks(String remarks) { this.remarks = (remarks == null) ? "" : remarks; }
}
