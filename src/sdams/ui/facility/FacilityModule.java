package sdams.ui.facility;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import sdams.ui.common.RoleModule;

public class FacilityModule implements RoleModule {

    private static final String EQUIPMENT = "Equipment Inventory";
    private static final String PROBLEMS = "Facility Problems";
    private static final String REPORT = "Stock Report";

    @Override
    public String getModuleTitle() {
        return "Facilities";
    }

    @Override
    public List<String> getMenuItems() {
        return List.of(EQUIPMENT, PROBLEMS, REPORT);
    }

    @Override
    public JPanel getScreen(String menuItem) {
        switch (menuItem) {
            case EQUIPMENT:
                return new EquipmentPanel();
            case PROBLEMS:
                return new FacilityProblemPanel();
            case REPORT:
                return new StockReportPanel();
            default:
                return unknown(menuItem);
        }
    }

    private JPanel unknown(String name) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Unknown screen: " + name, SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }
}
