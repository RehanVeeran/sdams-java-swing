package sdams.ui.instructor;

import sdams.ui.common.Theme;

import javax.swing.JPanel;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.DefaultComboBoxModel;

public class ClassFormPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTextField endField;
	private JTextField roomField;
	private JTextField feeField;
	private JComboBox disciplineBox;
	private JTextField startField;
	private JTextField dateField;
	private JTextField capacityField;

	/**
	 * Create the panel.
	 */
	public ClassFormPanel() {
		setLayout(new GridLayout(0, 2, 10, 10));
		
		JLabel lblNewLabel = new JLabel("Discipline");
		add(lblNewLabel);
		
		disciplineBox = new JComboBox();
		disciplineBox.setModel(new DefaultComboBoxModel(new String[] {"Karate", "Judo", "Taekwondo", "MMA", "Boxing", "Muay Thai"}));
		add(disciplineBox);
		
		JLabel lblNewLabel_1 = new JLabel("Date (yyyy-MM-dd)");
		add(lblNewLabel_1);
		
		dateField = new JTextField();
		add(dateField);
		dateField.setColumns(10);
		
		JLabel lblNewLabel_2 = new JLabel("Start time (HH:mm)");
		add(lblNewLabel_2);
		
		startField = new JTextField();
		add(startField);
		startField.setColumns(10);
		
		JLabel lblNewLabel_3 = new JLabel("End time (HH:mm)");
		add(lblNewLabel_3);
		
		endField = new JTextField();
		add(endField);
		endField.setColumns(10);
		
		JLabel lblNewLabel_4 = new JLabel("Room");
		add(lblNewLabel_4);
		
		roomField = new JTextField();
		add(roomField);
		roomField.setColumns(10);
		
		JLabel lblNewLabel_5 = new JLabel("Capacity");
		add(lblNewLabel_5);
		
		capacityField = new JTextField();
		add(capacityField);
		capacityField.setColumns(10);
		
		JLabel lblNewLabel_6 = new JLabel("Fee (RM)");
		add(lblNewLabel_6);
		
		feeField = new JTextField();
		add(feeField);
		feeField.setColumns(10);

		Theme.style(this);   // shared SDAMS look (UI_GUIDE.md)
	}

	

	public JTextField getEndField() {
		return endField;
	}

	public JTextField getRoomField() {
		return roomField;
	}

	public JTextField getFeeField() {
		return feeField;
	}

	public JComboBox getDisciplineBox() {
		return disciplineBox;
	}

	public JTextField getStartField() {
		return startField;
	}

	public JTextField getDateField() {
		return dateField;
	}

	public JTextField getCapacityField() {
		return capacityField;
	}

}
