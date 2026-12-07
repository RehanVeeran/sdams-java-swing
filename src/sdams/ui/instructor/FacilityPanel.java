package sdams.ui.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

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
import sdams.model.FacilityProblem;
import sdams.repository.FacilityProblemRepository;
import sdams.ui.common.Theme;
import sdams.util.IdGenerator;
import sdams.util.Session;
import sdams.util.Validator;

public class FacilityPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTextField searchField;
	private JTable problemTable;
	private JLabel titleLabel;
	private JButton searchBtn;
	private JScrollPane scrollPane;
	private JButton editBtn;
	private JButton addBtn;
	private JButton deleteBtn;
	private JPanel topPanel;
	private JPanel searchPanel;
	private JPanel buttonPanel;
	private DefaultTableModel model;
	private FacilityProblemRepository repo = new FacilityProblemRepository();

	/**
	 * Create the panel.
	 */
	public FacilityPanel() {
		setLayout(new BorderLayout(0, 0));

		topPanel = new JPanel();
		add(topPanel, BorderLayout.NORTH);
		topPanel.setLayout(new BorderLayout(0, 0));

		titleLabel = new JLabel("Facility problems you have reported.");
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

		problemTable = new JTable();
		scrollPane.setViewportView(problemTable);

		buttonPanel = new JPanel();
		FlowLayout fl_buttonPanel = (FlowLayout) buttonPanel.getLayout();
		fl_buttonPanel.setAlignment(FlowLayout.RIGHT);
		add(buttonPanel, BorderLayout.SOUTH);

		editBtn = new JButton("Edit");
		editBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				editSelectedProblem();
				
			}
		});
		buttonPanel.add(editBtn);

		addBtn = new JButton("Report Problem");
		addBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				openProblemForm(null);
			}
		});
		buttonPanel.add(addBtn);

		deleteBtn = new JButton("Delete");
		deleteBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				deleteSelectedProblem();
			}
		});
		buttonPanel.add(deleteBtn);

		model = new DefaultTableModel(
				new String[] { "ID", "Title", "Location", "Priority", "Status", "Reported On", "Remarks" },
				0);
		problemTable.setModel(model);
		problemTable.setDefaultEditor(Object.class, null);

		applyTheme();

	}

	private void applyTheme() {
		Theme.page(this);
		Theme.subtitle(titleLabel);   // the window already shows the page title
		Theme.field(searchField);
		Theme.secondary(searchBtn);
		Theme.secondary(editBtn);
		Theme.primary(addBtn);
		Theme.danger(deleteBtn);
		Theme.table(problemTable);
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
			for (FacilityProblem p : repo.findAll()) {
				boolean isMine = p.getReportedBy().equals(myId);
				boolean notDeleted = p.getStatus() != FacilityProblem.Status.INACTIVE;
				boolean matches = keyword.isEmpty() || p.getTitle().toLowerCase().contains(keyword)
				        || p.getLocation().toLowerCase().contains(keyword);
				if (isMine && notDeleted && matches) {
				    model.addRow(new Object[] { p.getId(), p.getTitle(), p.getLocation(),
				            p.getPriority(), p.getStatus(), p.getReportedDate(), p.getRemarks() });
				
				}
			}

		} catch (DataAccessException e) {
			Theme.error(this, e.getMessage());
		}
	}

	private void deleteSelectedProblem() {
		int row = problemTable.getSelectedRow();
		if (row == -1) {
			Theme.warn(this, "Select a problem to delete first");
			return;
		}

		String id = model.getValueAt(row, 0).toString();
		try {
		    FacilityProblem p = repo.findById(id).get();
		    if (p.getStatus() != FacilityProblem.Status.OPEN) {
		        Theme.warn(this, "Only OPEN problems can be deleted. This one is " + p.getStatus() + ".");
		        return;
		    }
		    if (!Theme.confirm(this, "Delete problem " + id + "?")) {
		        return;
		    }
		    p.setStatus(FacilityProblem.Status.INACTIVE);
		    repo.update(p);
		    refresh();
		    Theme.info(this, "Problem " + id + " has been deleted.");
		} catch (DataAccessException e) {
		    Theme.error(this, e.getMessage());
		}
	}

	private void openProblemForm(FacilityProblem existing) {
		ProblemFormPanel form = new ProblemFormPanel();
		String dialogTitle = "Report Problem";
		if (existing != null) {
		    dialogTitle = "Edit Problem";
		    form.getTitleField().setText(existing.getTitle());
		    form.getLocationField().setText(existing.getLocation());
		    form.getPriorityBox().setSelectedItem(existing.getPriority().name());
		    form.getDescriptionField().setText(existing.getDescription());
		}
		int result = JOptionPane.showConfirmDialog(this, form, dialogTitle,
		        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (result != JOptionPane.OK_OPTION) {
		    return;
		}

		String problemTitle = form.getTitleField().getText().trim();
		String location = form.getLocationField().getText().trim();
		String description = form.getDescriptionField().getText().trim();
		FacilityProblem.Priority priority =
		        FacilityProblem.Priority.valueOf(form.getPriorityBox().getSelectedItem().toString());

		String err = Validator.required(problemTitle, "Title");
		if (err != null) { Theme.warn(this, err); return; }
		err = Validator.required(location, "Location");
		if (err != null) { Theme.warn(this, err); return; }
		err = Validator.required(description, "Description");
		if (err != null) { Theme.warn(this, err); return; }
		try {
		    if (existing == null) {
		        String newId = IdGenerator.nextId("FP", repo.findAllIds());
		        String myId = Session.getCurrentUser().getId();
		        FacilityProblem p = new FacilityProblem(newId, problemTitle, description, location,
		                priority, FacilityProblem.Status.OPEN, myId, LocalDate.now(), "");
		        repo.add(p);
		        refresh();
		        Theme.info(this, "Problem " + newId + " has been reported.");
		    } else {
		        existing.setTitle(problemTitle);
		        existing.setLocation(location);
		        existing.setPriority(priority);
		        existing.setDescription(description);
		        repo.update(existing);
		        refresh();
		        Theme.info(this, "Problem " + existing.getId() + " has been updated.");
		    }
		} catch (DataAccessException e) {
		    Theme.error(this, e.getMessage());
		}

	}
	

	
	private void editSelectedProblem() {
		int row = problemTable.getSelectedRow();
		if (row == -1) {
			Theme.warn(this, "Select a Class to Edit");
		
			return;
		}	
		String id = model.getValueAt(row, 0).toString();
			
		try {
		    FacilityProblem p = repo.findById(id).get();
		    if (p.getStatus() != FacilityProblem.Status.OPEN) {
		        Theme.warn(this, "Only OPEN problems can be edited. This one is " + p.getStatus() + ".");
		        return;
		    }
		    openProblemForm(p);
		} catch (DataAccessException e) {
		    Theme.error(this, e.getMessage());
		}
		
	}
	
}
