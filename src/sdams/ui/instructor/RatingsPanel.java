package sdams.ui.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Optional;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import sdams.exception.DataAccessException;
import sdams.model.ClassSession;
import sdams.model.Rating;
import sdams.repository.ClassSessionRepository;
import sdams.repository.RatingRepository;
import sdams.ui.common.Theme;
import sdams.util.Session;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class RatingsPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTextField searchField;
	private JTable ratingTable;
	private JPanel topPanel;
	private JLabel titleLabel;
	private JPanel filterPanel;
	private JComboBox scoreBox;
	private JButton searchBtn;
	private JScrollPane scrollPane;
	private JPanel bottomPanel;
	private JLabel summaryLabel;
	private DefaultTableModel model;

	/**
	 * Create the panel.
	 */
	public RatingsPanel() {
		setLayout(new BorderLayout(0, 0));

		topPanel = new JPanel();
		add(topPanel, BorderLayout.NORTH);
		topPanel.setLayout(new BorderLayout(0, 0));

		titleLabel = new JLabel("What students said about your classes.");
		topPanel.add(titleLabel, BorderLayout.WEST);

		filterPanel = new JPanel();
		topPanel.add(filterPanel, BorderLayout.EAST);

		searchField = new JTextField();
		filterPanel.add(searchField);
		searchField.setColumns(15);

		scoreBox = new JComboBox();
		scoreBox.setModel(new DefaultComboBoxModel(new String[] { "All scores", "5", "4", "3", "2", "1" }));
		filterPanel.add(scoreBox);

		searchBtn = new JButton("Search");
		searchBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) { 
				refresh();
			}
		});
		filterPanel.add(searchBtn);

		ratingTable = new JTable();
		scrollPane = new JScrollPane();
		add(scrollPane, BorderLayout.CENTER);
		scrollPane.setViewportView(ratingTable);

		bottomPanel = new JPanel();
		FlowLayout fl_bottomPanel = (FlowLayout) bottomPanel.getLayout();
		fl_bottomPanel.setAlignment(FlowLayout.LEFT);
		add(bottomPanel, BorderLayout.SOUTH);

		summaryLabel = new JLabel("no ratings yet");
		bottomPanel.add(summaryLabel);

		model = new DefaultTableModel(
				new String[] { "Class ID", "Discipline", "Class Date", "Score", "Comment", "Rating ID" }, 0);
		ratingTable.setModel(model);
		ratingTable.setDefaultEditor(Object.class, null);
		applyTheme();

	}

	private void applyTheme() {
		Theme.page(this);
		Theme.subtitle(titleLabel);   // the window already shows the page title
		Theme.field(searchField);
		Theme.combo(scoreBox);
		Theme.secondary(searchBtn);
		Theme.table(ratingTable);
		Theme.scroll(scrollPane);
		Theme.transparent(topPanel);
		Theme.transparent(filterPanel);
		Theme.transparent(bottomPanel);
		Theme.label(summaryLabel);

	}
	public void refresh() {
		model.setRowCount(0);
		String myId = Session.getCurrentUser().getId();
		String keyword = searchField.getText().trim().toLowerCase();
		String scoreChoice = scoreBox.getSelectedItem().toString();
		RatingRepository ratingRepo = new RatingRepository();
		ClassSessionRepository classRepo = new ClassSessionRepository();
		int count = 0;
		int total = 0;
		try {
		    for ( Rating r : ratingRepo.findByInstructor(myId)) {
		    	String discipline = "-";
		    	String classDate = "-";
		    	Optional<ClassSession> found = classRepo.findById(r.getClassId());
		    	if (found.isPresent()) {
		    	    discipline = found.get().getDiscipline();
		    	    classDate = found.get().getDate().toString();
		    	}
		    	boolean matchesScore = scoreChoice.equals("All scores") || scoreChoice.equals(String.valueOf(r.getScore()));
		    	boolean matchesText = keyword.isEmpty() || r.getClassId().toLowerCase().contains(keyword)
		    	        || discipline.toLowerCase().contains(keyword) || classDate.contains(keyword);
		    	if (matchesScore && matchesText) {
		    	    model.addRow(new Object[] { r.getClassId(), discipline, classDate, r.getScore(), r.getComment(), r.getRatingId() });
		    	    count++;
		    	    total += r.getScore();
		    	}
		    }
		} catch (DataAccessException e) {
		    Theme.error(this, e.getMessage());
		}
		if (count == 0) {
		    summaryLabel.setText("No ratings found.");
		} else {
		    double average = (double) total / count;
		    summaryLabel.setText(String.format("Average score: %.1f / 5 from %d rating(s)", average, count));
		}
	}

}
