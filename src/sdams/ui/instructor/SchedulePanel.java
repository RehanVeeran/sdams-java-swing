package sdams.ui.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.ClassSession;
import sdams.repository.ClassSessionRepository;
import sdams.ui.common.Theme;
import sdams.util.IdGenerator;
import sdams.util.Session;
import sdams.util.Validator;

public class SchedulePanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTextField searchField;
	private JTable scheduleTable;
	private JLabel titleLabel;
	private JButton searchBtn;
	private JScrollPane scrollPane;
	private JButton editBtn;
	private JButton addBtn;
	private JButton cancelClassBtn;
	private JPanel topPanel;
	private JPanel searchPanel;
	private JPanel buttonPanel;
	private DefaultTableModel model;
	private ClassSessionRepository repo = new ClassSessionRepository();

	/**
	 * Create the panel.
	 */
	public SchedulePanel() {
		setLayout(new BorderLayout(0, 0));

		topPanel = new JPanel();
		add(topPanel, BorderLayout.NORTH);
		topPanel.setLayout(new BorderLayout(0, 0));

		titleLabel = new JLabel("Classes you teach. Add, edit or cancel a class.");
		topPanel.add(titleLabel, BorderLayout.WEST);

		searchPanel = new JPanel();
		topPanel.add(searchPanel, BorderLayout.EAST);

		searchField = new JTextField();
		searchField.setColumns(15);
		searchPanel.add(searchField);

		searchBtn = new JButton("Search");
		searchBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				refresh();
			}
		});
		searchPanel.add(searchBtn);

		scrollPane = new JScrollPane();
		add(scrollPane, BorderLayout.CENTER);

		scheduleTable = new JTable();
		scrollPane.setViewportView(scheduleTable);

		buttonPanel = new JPanel();
		FlowLayout fl_buttonPanel = (FlowLayout) buttonPanel.getLayout();
		fl_buttonPanel.setAlignment(FlowLayout.RIGHT);
		add(buttonPanel, BorderLayout.SOUTH);

		editBtn = new JButton("Edit");
		editBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				editSelectedClass();
				
			}
		});
		buttonPanel.add(editBtn);

		addBtn = new JButton("Add Class");
		addBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				openClassForm(null);
			}
		});
		buttonPanel.add(addBtn);

		cancelClassBtn = new JButton("Cancel Class");
		cancelClassBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cancelSelectedClass();
			}
		});
		buttonPanel.add(cancelClassBtn);

		model = new DefaultTableModel(
				new String[] { "ID", "Discipline", "Date", "Start", "End", "Room", "Capacity", "Fee (RM)", "Status" },
				0);
		scheduleTable.setModel(model);
		scheduleTable.setDefaultEditor(Object.class, null);

		applyTheme();

	}

	private void applyTheme() {
		Theme.page(this);
		Theme.subtitle(titleLabel);   // the window already shows the page title
		Theme.field(searchField);
		Theme.secondary(searchBtn);
		Theme.secondary(editBtn);
		Theme.primary(addBtn);
		Theme.danger(cancelClassBtn);
		Theme.table(scheduleTable);
		Theme.scroll(scrollPane);
		Theme.transparent(topPanel);
		Theme.transparent(searchPanel);
		Theme.transparent(buttonPanel);
	}

	public void refresh() {
		model.setRowCount(0);
		String myId = Session.getCurrentUser().getId();
		String keyword = searchField.getText().trim().toLowerCase();
		try {
			for (ClassSession c : repo.findAll()) {
				boolean isMine = c.getInstructorId().equals(myId);
				boolean matches = keyword.isEmpty() || c.getDiscipline().toLowerCase().contains(keyword)
						|| c.getRoom().toLowerCase().contains(keyword);
				if (isMine && matches) {
					model.addRow(new Object[] { c.getId(), c.getDiscipline(), c.getDate(), c.getStartTime(),
							c.getEndTime(), c.getRoom(), c.getCapacity(), c.getFee(), c.getStatus() });

				}
			}

		} catch (DataAccessException e) {
			Theme.error(this, e.getMessage());
		}
	}

	private void cancelSelectedClass() {
		int row = scheduleTable.getSelectedRow();
		if (row == -1) {
			Theme.warn(this, "Select a class to cancel first");
			return;
		}

		String id = model.getValueAt(row, 0).toString();
		if (Theme.confirm(this, "Cancel Class " + id + "?\nStudents who booked it will have their booking cancelled and payment refunded.")) {
			try {
				ClassSession c = repo.findById(id).get();
				c.setStatus("CANCELLED");
				repo.update(c);
				// tell the Student module: cancel the bookings and refund the payments
				int cancelled = new sdams.ui.student.BookingService().cancelAllForClass(id);
				refresh();
				Theme.info(this, "Class " + id + " has been cancelled."
						+ (cancelled > 0 ? " " + cancelled + " booking(s) cancelled and refunded." : ""));
			} catch (DataAccessException e) {
				Theme.error(this, e.getMessage());
			}
		}
	}

	private void openClassForm(ClassSession existing) {
		ClassFormPanel form = new ClassFormPanel();
		String title = "Add Class";
		if (existing != null) {
			title = "Edit Class";
		}
		if (existing != null) {
			form.getDisciplineBox().setSelectedItem(existing.getDiscipline());
			form.getDateField().setText(existing.getDate().toString());
			form.getStartField().setText(existing.getStartTime().toString());
			form.getEndField().setText(existing.getEndTime().toString());
			form.getRoomField().setText(existing.getRoom());
			form.getCapacityField().setText(String.valueOf(existing.getCapacity()));
			form.getFeeField().setText(String.valueOf(existing.getFee()));
		}
		int result = JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		if (result != JOptionPane.OK_OPTION) {
			return;
		}
		String dateText = form.getDateField().getText().trim();
		String startText = form.getStartField().getText().trim();
		String endText = form.getEndField().getText().trim();
		String room = form.getRoomField().getText().trim();
		String capacityText = form.getCapacityField().getText().trim();
		String feeText = form.getFeeField().getText().trim();
		String discipline = form.getDisciplineBox().getSelectedItem().toString();

		String err = Validator.date(dateText);
		if (err != null) {
			Theme.warn(this, err);
			return;
		}
		err = Validator.time(startText);
		if (err != null) {
			Theme.warn(this, err);
			return;
		}
		err = Validator.time(endText);
		if (err != null) {
			Theme.warn(this, err);
			return;
		}
		err = Validator.required(room, "Room");
		if (err != null) {
			Theme.warn(this, err);
			return;
		}
		err = Validator.intInRange(capacityText, 1, 100, "Capacity");
		if (err != null) {
			Theme.warn(this, err);
			return;
		}
		err = Validator.required(feeText, "Fee");
		if (err != null) {
			Theme.warn(this, err);
			return;

		}
		LocalDate date = LocalDate.parse(dateText);
		LocalTime start = LocalTime.parse(startText);
		LocalTime end = LocalTime.parse(endText);
		int capacity = Integer.parseInt(capacityText);
		double fee;
		try {
			fee = Double.parseDouble(feeText);
		} catch (NumberFormatException e) {
			Theme.warn(this, "Fee must be a number, e.g. 50 or 49.90.");
			return;
		}
		if (date.isBefore(LocalDate.now())) {
			Theme.warn(this, "Date cannot be in the past");
			return;
		}
		if (!end.isAfter(start)) {
			Theme.warn(this, "End Time must be after start time");
			return;
		}
		if (fee < 0) {
			Theme.warn(this, "fee cannot be negative.");
			return;
		}

		try {
			String myId = Session.getCurrentUser().getId();
			String ignoreId = "";
			if (existing != null) {
				ignoreId = existing.getId();
			}
			String clash = findClash(date, start, end, room, myId, ignoreId);
			if (clash != null) {
				Theme.warn(this, clash);
				return;
			}
			if (existing == null) {
				String newId = IdGenerator.nextId("CLS", repo.findAllIds());
				ClassSession c = new ClassSession(newId, discipline, myId, date, start, end, room, capacity, fee,
						"SCHEDULED");
				repo.add(c);
				refresh();
				Theme.info(this, "Class " + newId + " has been added.");

			} else {

				existing.setDiscipline(discipline);
				existing.setDate(date);
				existing.setStartTime(start);
				existing.setEndTime(end);
				existing.setRoom(room);
				existing.setCapacity(capacity);
				existing.setFee(fee);
				repo.update(existing);
				refresh();
				Theme.info(this, "Class " + existing.getId() + " has been updated.");

			}

		} catch (DataAccessException e) {
			Theme.error(this, e.getMessage());
		}
	}

	private String findClash(LocalDate date, LocalTime start, LocalTime end, String room, String myId, String ignoreId)
			throws DataAccessException {
		for (ClassSession other : repo.findAll()) {
			if (other.getId().equals(ignoreId)) {
				continue;
			}
			if (other.getStatus().equals("CANCELLED")) {
				continue;
			}
			if (!other.getDate().equals(date)) {
				continue;
			}
			boolean overlaps = start.isBefore(other.getEndTime()) && other.getStartTime().isBefore(end);
			if (!overlaps) {
				continue;
			}
			if (other.getInstructorId().equals(myId)) {
				return "You already have class " + other.getId() + " at that time";
			}
			if (other.getRoom().equalsIgnoreCase(room)) {
				return "Room " + room + " is already booked by class " + other.getId() + " at that time.";
			}
		}
		return null;

	}
	private void editSelectedClass() {
		int row = scheduleTable.getSelectedRow();
		if (row == -1) {
			Theme.warn(this, "Select a Class to Edit");
		
			return;
		}	
		String id = model.getValueAt(row, 0).toString();
			
		try {
		    ClassSession c = repo.findById(id).get();
		    if (c.getStatus().equals("CANCELLED")) {
		        Theme.warn(this, "Cancelled classes cannot be edited.");
		        return;
		    }
		    openClassForm(c);
		} catch (DataAccessException e) {
		    Theme.error(this, e.getMessage());
		}
		
	}
	
}
