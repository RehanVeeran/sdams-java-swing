package sdams.ui.instructor;

import sdams.ui.common.Theme;

import javax.swing.JPanel;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;

public class ProblemFormPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTextField titleField;
	private JTextField locationField;
	private JTextField descriptionField;
	private JLabel lblNewLabel_2;
	private JLabel lblNewLabel_1;
	private JLabel lblNewLabel;
	private JComboBox priorityBox;

	/**
	 * Create the panel.
	 */
	public ProblemFormPanel() {
		setLayout(new GridLayout(0, 2, 10, 10));
		
		lblNewLabel = new JLabel("Title");
		add(lblNewLabel);
		
		titleField = new JTextField();
		add(titleField);
		titleField.setColumns(10);
		
		lblNewLabel_1 = new JLabel("Location (room)");
		add(lblNewLabel_1);
		
		locationField = new JTextField();
		add(locationField);
		locationField.setColumns(10);
		
		lblNewLabel_2 = new JLabel("Priority");
		add(lblNewLabel_2);
		
		priorityBox = new JComboBox();
		priorityBox.setModel(new DefaultComboBoxModel(new String[] {"LOW", "MEDIUM", "HIGH", "CRITICAL"}));
		add(priorityBox);
		
		JLabel lblNewLabel_3 = new JLabel("Description");
		add(lblNewLabel_3);
		
		descriptionField = new JTextField();
		add(descriptionField);
		descriptionField.setColumns(10);

		Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
	}

	

	public JTextField getTitleField() {
		return titleField;
	}

	public JTextField getLocationField() {
		return locationField;
	}

	public JTextField getDescriptionField() {
		return descriptionField;
	}

	public JLabel getLblNewLabel_2() {
		return lblNewLabel_2;
	}

	public JLabel getLblNewLabel_1() {
		return lblNewLabel_1;
	}

	public JLabel getLblNewLabel() {
		return lblNewLabel;
	}



	public JComboBox getPriorityBox() {
		return priorityBox;
	}



	public void setPriorityBox(JComboBox priorityBox) {
		this.priorityBox = priorityBox;
	}

}
