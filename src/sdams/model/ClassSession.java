package sdams.model;
import java.time.LocalDate;
import java.time.LocalTime;

public class ClassSession implements Storable { 
	private String id;
	private String discipline;
	private String instructorId;
	private LocalDate date;
	private LocalTime startTime;
	private LocalTime endTime;
	private String room;
	private int capacity;
	private double fee;
	private String status;
	public ClassSession(String id, String discipline, String instructorId, LocalDate date, LocalTime startTime,
			LocalTime endTime, String room, int capacity, double fee, String status) {
		super();
		this.id = id;
		this.discipline = discipline;
		this.instructorId = instructorId;
		this.date = date;
		this.startTime = startTime;
		this.endTime = endTime;
		this.room = room;
		this.capacity = capacity;
		this.fee = fee;
		this.status = status;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getDiscipline() {
		return discipline;
	}
	public void setDiscipline(String discipline) {
		this.discipline = discipline;
	}
	public String getInstructorId() {
		return instructorId;
	}
	public void setInstructorId(String instructorId) {
		this.instructorId = instructorId;
	}
	public LocalDate getDate() {
		return date;
	}
	public void setDate(LocalDate date) {
		this.date = date;
	}
	public LocalTime getStartTime() {
		return startTime;
	}
	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}
	public LocalTime getEndTime() {
		return endTime;
	}
	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}
	public String getRoom() {
		return room;
	}
	public void setRoom(String room) {
		this.room = room;
	}
	public int getCapacity() {
		return capacity;
	}
	public void setCapacity(int capacity) {
		this.capacity = capacity;
	}
	public double getFee() {
		return fee;
	}
	public void setFee(double fee) {
		this.fee = fee;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	@Override
	public String toFileString() {
		return String.join("|", id, discipline, instructorId, date.toString(), startTime.toString(), endTime.toString(), room, String.valueOf(capacity), String.valueOf(fee), status);
	}
	

}
