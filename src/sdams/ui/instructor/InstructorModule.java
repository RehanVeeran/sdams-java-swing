package sdams.ui.instructor;

import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;

import sdams.ui.common.RoleModule;

public class InstructorModule implements RoleModule {

    @Override
    public String getModuleTitle() {
        return "Instructor";
    }

    @Override
    public List<String> getMenuItems() {
        return List.of("My Class Schedule", "My Ratings", "Facility Problems");        
    }

    @Override
    public JPanel getScreen(String menuItem) {
    	switch (menuItem) {
        case "My Class Schedule":
            SchedulePanel schedule = new SchedulePanel();
            schedule.refresh();
            return schedule;
        case "My Ratings":
            RatingsPanel ratings = new RatingsPanel();
            ratings.refresh();
            return ratings;
        case "Facility Problems":
            FacilityPanel facility = new FacilityPanel();
            facility.refresh();
            return facility;
        default:
            return new JPanel();
    }
    }
}