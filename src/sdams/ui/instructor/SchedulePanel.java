package sdams.ui.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.ClassSession;
import sdams.repository.ClassSessionRepository;
import sdams.ui.common.Theme;
import sdams.util.Session;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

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
		
		titleLabel = new JLabel("My Class Schedule");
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
		buttonPanel.add(editBtn);
		
		addBtn = new JButton("Add Class");
		buttonPanel.add(addBtn);
		
		cancelClassBtn = new JButton("Cancel Class");
		cancelClassBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cancelSelectedClass();
			}
		});
		buttonPanel.add(cancelClassBtn);
		
		model = new DefaultTableModel(new String[] {"ID", "Discipline", "Date", "Start", "End", "Room", "Capacity", "Fee (RM)", "Status"}, 0);
		scheduleTable.setModel(model);
		
		
		applyTheme();
		
	}
		
	private void applyTheme() {	
		Theme.page(this);
		Theme.title(titleLabel);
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
			for(ClassSession c : repo.findAll()) {
				boolean isMine = c.getInstructorId().equals(myId);
				boolean matches = keyword.isEmpty()||c.getDiscipline().toLowerCase().contains(keyword)||c.getRoom().toLowerCase().contains(keyword);
				if(isMine && matches ) {
					model.addRow(new Object[] {c.getId(), c.getDiscipline(), c.getDate(), c.getStartTime(), c.getEndTime(), c.getRoom(), c.getCapacity(), c.getFee(), c.getStatus()});
					
				}
				}
			
		} catch (DataAccessException e) {
			Theme.error(this,  e.getMessage());
		}
	}
	private void cancelSelectedClass() {
		int row = scheduleTable.getSelectedRow();
		if (row == -1 ) {
			Theme.warn(this, "Select a class to cancel first");
			return;
		}
		
		String id = model.getValueAt(row,0).toString();
		if (Theme.confirm(this, "Cancel Class " + id + "?" )) { 
			try {
				ClassSession c = repo.findById(id).get();
				c.setStatus("CANCELLED");
				repo.update(c);
				refresh();
				Theme.info(this, "Class "+ id + "has been cancelled.");
			} catch (DataAccessException e) {
				Theme.error(this, e.getMessage());
			}
		}
	}
}
