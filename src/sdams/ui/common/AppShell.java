package sdams.ui.common;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * The whole window content shared by every role: a navy sidebar (logo, menu, profile, log out)
 * and a main area (page title, date chip, current screen).
 *
 * It has a no-argument constructor, so WindowBuilder can open it. BaseFrame creates one,
 * then calls configure(...). Role windows never use this class directly.
 */
public class AppShell extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter CLOCK_FORMAT =
            DateTimeFormatter.ofPattern("EEE, d MMM yyyy  \u00B7  HH:mm:ss", Locale.ENGLISH);

    private JPanel sidebar;
    private JLabel logoLabel;
    private JLabel appLabel;
    private JLabel academyLabel;
    private JPanel menuBox;
    private Avatar avatar;
    private JLabel userLabel;
    private JLabel roleLabel;
    private JButton changePasswordBtn;
    private JButton logoutBtn;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private DateChip dateChip;
    private JPanel screens;
    private CardLayout cards;

    private final List<MenuButton> menuButtons = new ArrayList<>();
    private final Map<String, Supplier<JPanel>> factories = new LinkedHashMap<>();
    private final Map<String, JPanel> shown = new HashMap<>();
    private String roleText = "";
    private Runnable onLogout;
    private Runnable onChangePassword;
    private Timer clock;

    public AppShell() {
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 0));

        // ---------------- sidebar
        sidebar = new JPanel();
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(250, 600));
        sidebar.setLayout(new BorderLayout(0, 0));
        add(sidebar, BorderLayout.WEST);

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(24, 20, 20, 20));
        brand.setLayout(new BorderLayout(12, 0));
        sidebar.add(brand, BorderLayout.NORTH);

        logoLabel = new JLabel();
        logoLabel.setIcon(Logo.icon(54));
        brand.add(logoLabel, BorderLayout.WEST);

        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new GridLayout(2, 1, 0, 0));
        brand.add(names, BorderLayout.CENTER);

        appLabel = new JLabel(Theme.APP_SHORT);
        appLabel.setFont(Theme.TITLE);
        appLabel.setForeground(Color.WHITE);
        names.add(appLabel);

        academyLabel = new JLabel("Self Defense Academy");
        academyLabel.setFont(Theme.SMALL);
        academyLabel.setForeground(Theme.NAVY_TEXT);
        names.add(academyLabel);

        menuBox = new JPanel();
        menuBox.setOpaque(false);
        menuBox.setBorder(new EmptyBorder(4, 14, 4, 14));
        menuBox.setLayout(new BoxLayout(menuBox, BoxLayout.Y_AXIS));
        sidebar.add(menuBox, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, Theme.NAVY_LINE),
                new EmptyBorder(18, 18, 20, 18)));
        bottom.setLayout(new BorderLayout(0, 14));
        sidebar.add(bottom, BorderLayout.SOUTH);

        JPanel profile = new JPanel();
        profile.setOpaque(false);
        profile.setLayout(new BorderLayout(12, 0));
        bottom.add(profile, BorderLayout.NORTH);

        avatar = new Avatar();
        profile.add(avatar, BorderLayout.WEST);

        JPanel who = new JPanel();
        who.setOpaque(false);
        who.setLayout(new GridLayout(2, 1, 0, 0));
        profile.add(who, BorderLayout.CENTER);

        userLabel = new JLabel("User name");
        userLabel.setFont(Theme.BODY_BOLD);
        userLabel.setForeground(Color.WHITE);
        who.add(userLabel);

        roleLabel = new JLabel("Role");
        roleLabel.setFont(Theme.SMALL);
        roleLabel.setForeground(Theme.NAVY_TEXT);
        who.add(roleLabel);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new GridLayout(2, 1, 0, 8));
        bottom.add(actions, BorderLayout.CENTER);

        changePasswordBtn = new JButton("Change password");
        actions.add(changePasswordBtn);

        logoutBtn = new JButton("Log out");
        actions.add(logoutBtn);

        // ---------------- main area
        JPanel main = new JPanel();
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(24, 28, 22, 28));
        main.setLayout(new BorderLayout(0, 18));
        add(main, BorderLayout.CENTER);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BorderLayout(0, 0));
        main.add(top, BorderLayout.NORTH);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        top.add(titles, BorderLayout.WEST);

        titleLabel = new JLabel("Page title");
        titles.add(titleLabel);

        subtitleLabel = new JLabel(" ");
        titles.add(subtitleLabel);

        JPanel chipBox = new JPanel();
        chipBox.setOpaque(false);
        chipBox.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        top.add(chipBox, BorderLayout.EAST);

        dateChip = new DateChip();
        dateChip.setText(LocalDateTime.now().format(CLOCK_FORMAT));
        chipBox.add(dateChip);

        screens = new JPanel();
        screens.setOpaque(false);
        cards = new CardLayout(0, 0);
        screens.setLayout(cards);
        main.add(screens, BorderLayout.CENTER);

        applyTheme();
        wireEvents();
    }

    private void applyTheme() {
        Theme.title(titleLabel);
        Theme.subtitle(subtitleLabel);
        Theme.ghost(changePasswordBtn);
        Theme.primary(logoutBtn);
    }

    private void wireEvents() {
        changePasswordBtn.addActionListener(e -> {
            if (onChangePassword != null) {
                onChangePassword.run();
            }
        });
        logoutBtn.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });
    }

    /** Fills in the logged-in user and starts the clock. Called once by BaseFrame. */
    public void configure(String userName, String role, Runnable onLogout, Runnable onChangePassword) {
        this.onLogout = onLogout;
        this.onChangePassword = onChangePassword;
        this.roleText = role;
        userLabel.setText(userName);
        roleLabel.setText(role);
        avatar.setName2(userName);
        if (clock == null) {
            clock = new Timer(1000, e -> dateChip.setText(LocalDateTime.now().format(CLOCK_FORMAT)));
            clock.start();
        }
    }

    /** Called when the window closes, so the clock does not keep running. */
    public void stopClock() {
        if (clock != null) {
            clock.stop();
        }
    }

    // ------------------------------------------------------------ menu API
    public void addMenuItem(String text, Supplier<JPanel> factory) {
        MenuButton button = new MenuButton(text);
        button.addActionListener(e -> showScreen(text));
        menuBox.add(button);
        menuBox.add(Box.createVerticalStrut(4));
        menuButtons.add(button);
        factories.put(text, factory);
        if (menuButtons.size() == 1) {
            showScreen(text);
        }
    }

    /** Builds a fresh screen for this menu item and shows it. */
    public void showScreen(String text) {
        Supplier<JPanel> factory = factories.get(text);
        if (factory == null) {
            return;
        }
        JPanel old = shown.remove(text);
        if (old != null) {
            screens.remove(old);
        }
        JPanel screen = factory.get();
        shown.put(text, screen);
        screens.add(screen, text);
        screens.revalidate();
        screens.repaint();
        cards.show(screens, text);

        titleLabel.setText(text);
        subtitleLabel.setText(roleText + " workspace");
        for (MenuButton b : menuButtons) {
            b.setCurrent(b.getText().equals(text));
        }
    }

    // ------------------------------------------------------------ small painted parts
    /** A sidebar menu entry: rounded highlight and a teal marker when selected. */
    private static final class MenuButton extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean current;
        private boolean hover;

        MenuButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(220, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setCurrent(boolean value) {
            current = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (current) {
                g2.setColor(Theme.NAVY_DARK);
                g2.fillRoundRect(0, 0, w, h, 12, 12);
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 10, 5, h - 20, 5, 5);
            } else if (hover) {
                g2.setColor(Theme.NAVY_HOVER);
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            }
            g2.setFont(current ? Theme.BODY_BOLD : Theme.BODY);
            g2.setColor(current ? Color.WHITE : Theme.NAVY_TEXT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 22, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Round teal badge with the user's first letter. */
    private static final class Avatar extends JComponent {
        private static final long serialVersionUID = 1L;
        private String letter = "U";

        Avatar() {
            setPreferredSize(new Dimension(42, 42));
        }

        void setName2(String name) {
            letter = name == null || name.trim().isEmpty() ? "?" : name.trim().substring(0, 1).toUpperCase();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.ACCENT);
            g2.fillOval(0, 0, 41, 41);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.HEADING);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(letter, (42 - fm.stringWidth(letter)) / 2,
                    (42 - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** The rounded date and time label in the top right corner. */
    private static final class DateChip extends JLabel {
        private static final long serialVersionUID = 1L;

        DateChip() {
            setFont(Theme.BODY);
            setForeground(Theme.TEXT_MUTED);
            setBorder(new EmptyBorder(7, 16, 7, 16));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            g2.setColor(Theme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth() - 1, h - 1, h, h);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, h - 1, h, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
