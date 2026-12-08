package sdams.ui.common;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Supplier;

import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * The window used by EVERY role (Manager, Administrator, Instructor, Student...).
 * It shows an AppShell: navy sidebar with the logo and menu, page title, date and the current screen.
 *
 * A role window only does this:
 *
 *     public class ManagerFrame extends BaseFrame {
 *         public ManagerFrame(String userName) {
 *             super(userName, "Manager");
 *             addModule(new ManagerModule(userName));
 *         }
 *         protected void logout() { LoginFrame.logout(this); }
 *     }
 */
public abstract class BaseFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final AppShell shell;

    /** Each role passes the logged-in user's name and its own role name. */
    protected BaseFrame(String userName, String role) {
        setTitle("SDAMS - " + role);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1320, 780);
        setMinimumSize(new Dimension(1080, 660));
        setLocationRelativeTo(null);
        Image icon = Logo.windowIcon();
        if (icon != null) {
            setIconImage(icon);
        }

        shell = new AppShell();
        shell.configure(userName, role, this::logout, this::onChangePassword);
        setContentPane(shell);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                shell.stopClock();
            }
        });
    }

    /** Adds a menu item whose screen is one fixed panel. */
    protected void addMenuItem(String text, JPanel screen) {
        shell.addMenuItem(text, () -> screen);
    }

    /** Adds a menu item whose screen is built NEW on every click (fresh data). */
    protected void addMenuItem(String text, Supplier<JPanel> screenFactory) {
        shell.addMenuItem(text, screenFactory);
    }

    /** Adds every menu item of a RoleModule. */
    protected void addModule(RoleModule module) {
        for (String item : module.getMenuItems()) {
            shell.addMenuItem(item, () -> module.getScreen(item));
        }
    }

    /** Lets a screen jump to another menu item (the dashboard chart uses this). */
    public void navigateTo(String menuItem) {
        shell.showScreen(menuItem);
    }

    protected void showScreen(String text) {
        shell.showScreen(text);
    }

    /** Override to go back to the login screen. */
    protected void logout() {
        dispose();
    }

    /** Override to open a change-password dialog. */
    protected void onChangePassword() {
        Theme.info(this, "Change password is not connected yet.");
    }
}
