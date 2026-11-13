package sdams.ui.common;

import java.util.List;
import javax.swing.JPanel;

public interface RoleModule {

    /** Title for the window or sidebar header, e.g. "Student". */
    String getModuleTitle();

    /** Names of the menu entries, in display order. */
    List<String> getMenuItems();

    /** The screen to show when the user clicks a menu entry. */
    JPanel getScreen(String menuItem);
}
