package sdams.ui.admin;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import sdams.model.Role;
import sdams.repository.UserRepository;
import sdams.ui.common.RoleModule;
import sdams.ui.common.Theme;
import sdams.util.Session;

/**
 * DEVELOPMENT ONLY: opens the Administrator module in a simple window so it can be
 * tested before the team's login screen and main window exist.
 * Run it from the project root (Eclipse: Run As > Java Application) so data/ is found.
 * Delete this class once the real main window is merged.
 */
public class AdminPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminPreview::open);
    }

    private static void open() {
        try {
            new UserRepository().search(u -> u.getRole() == Role.ADMIN).stream()
                    .findFirst().ifPresent(Session::setCurrentUser);
        } catch (Exception e) {
            // no admin in users.txt: the dashboard just shows a generic title
        }

        RoleModule module = new AdminModule();
        JFrame frame = new JFrame("SDAMS - " + module.getModuleTitle() + " (preview)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout());
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(200, 10));
        JLabel heading = new JLabel(module.getModuleTitle());
        heading.setFont(Theme.FONT_HEADING);
        heading.setForeground(java.awt.Color.WHITE);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
        sidebar.add(heading, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 2));
        menu.setOpaque(false);
        for (String item : module.getMenuItems()) {
            JButton button = new JButton(item);
            Theme.primary(button);
            button.setBackground(Theme.NAVY);
            button.setHorizontalAlignment(JButton.LEFT);
            button.addActionListener(e -> show(content, module.getScreen(item)));
            menu.add(button);
        }
        JPanel menuWrap = new JPanel(new BorderLayout());
        menuWrap.setOpaque(false);
        menuWrap.add(menu, BorderLayout.NORTH);
        sidebar.add(menuWrap, BorderLayout.CENTER);

        frame.add(sidebar, BorderLayout.WEST);
        frame.add(content, BorderLayout.CENTER);
        show(content, module.getScreen(module.getMenuItems().get(0)));
        frame.setSize(1280, 760);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void show(JPanel content, JPanel screen) {
        content.removeAll();
        content.add(screen, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }
}
