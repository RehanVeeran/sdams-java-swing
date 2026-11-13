package sdams.ui.student;

import java.util.List;

import javax.swing.JPanel;

import sdams.ui.common.RoleModule;

public class StudentModule implements RoleModule {

    @Override
    public String getModuleTitle() {
        return "Student";
    }

    @Override
    public List<String> getMenuItems() {
        return List.of();        // teammate fills this in
    }

    @Override
    public JPanel getScreen(String menuItem) {
        return new JPanel();     // teammate fills this in
    }
}
