package sdams.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.JTableHeader;

import sdams.ui.common.Logo;
import sdams.ui.common.Theme;

/**
 * "Save as image": turns a report into a PNG with the academy banner,
 * the summary lines and the WHOLE table (not only the rows visible on screen).
 */
public final class ImageExporter {

    private ImageExporter() { }

    /** Asks where to save, then writes the PNG. */
    public static void saveReport(Component parent, String title, List<String> summary,
                                  JTable table, String defaultFileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save report as image");
        chooser.setSelectedFile(new File(defaultFileName + ".png"));
        chooser.setFileFilter(new FileNameExtensionFilter("PNG image (*.png)", "png"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".png")) {
            file = new File(file.getParentFile(), file.getName() + ".png");
        }
        if (file.exists() && !Theme.confirm(parent, file.getName() + " already exists. Replace it?")) {
            return;
        }
        try {
            ImageIO.write(render(title, summary, table), "png", file);
            Theme.info(parent, "Report saved to:\n" + file.getAbsolutePath());
        } catch (IOException | RuntimeException ex) {
            Theme.error(parent, "Could not save the image: " + ex.getMessage());
        }
    }

    /** Draws the report into an image. Public so it can be tested without a file dialog. */
    public static BufferedImage render(String title, List<String> summary, JTable table) {
        int margin = 28;
        int bandHeight = 74;
        int tableWidth = Math.max(table.getWidth(), 640);
        int rowHeight = table.getRowHeight();
        int bodyHeight = table.getRowCount() * rowHeight;
        JTableHeader header = table.getTableHeader();
        int headerHeight = Math.max(header.getHeight(), 40);
        int summaryHeight = summary.size() * 24 + 20;
        int width = tableWidth + margin * 2;
        int height = bandHeight + 4 + 24 + summaryHeight + headerHeight + bodyHeight + 70;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // banner
        g.setColor(Theme.NAVY);
        g.fillRect(0, 0, width, bandHeight);
        g.setColor(Theme.ACCENT);
        g.fillRect(0, bandHeight, width, 4);
        int textX = margin;
        ImageIcon logo = Logo.icon(56);
        if (logo != null) {
            g.drawImage(logo.getImage(), margin, 9, null);
            textX = margin + 72;
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        g.drawString(Theme.APP_NAME, textX, 32);
        g.setColor(Theme.NAVY_TEXT);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        g.drawString(title, textX, 58);

        // summary lines
        int y = bandHeight + 4 + 34;
        g.setColor(Theme.TEXT);
        g.setFont(Theme.BODY);
        for (String line : summary) {
            g.drawString(line, margin, y);
            y += 24;
        }
        y += 4;

        // the table: clear the selection so no row is painted red, paint every row
        int[] selectedRows = table.getSelectedRows();
        Dimension oldSize = table.getSize();
        table.clearSelection();
        table.setSize(tableWidth, bodyHeight);

        header.setSize(tableWidth, headerHeight);
        Graphics2D headerGraphics = (Graphics2D) g.create(margin, y, tableWidth, headerHeight);
        header.paint(headerGraphics);
        headerGraphics.dispose();
        y += headerHeight;

        Graphics2D bodyGraphics = (Graphics2D) g.create(margin, y, tableWidth, bodyHeight + 1);
        table.paint(bodyGraphics);
        bodyGraphics.dispose();
        y += bodyHeight + 30;

        table.setSize(oldSize);
        for (int r : selectedRows) {
            table.addRowSelectionInterval(r, r);
        }

        // footer
        g.setColor(Theme.TEXT_MUTED);
        g.setFont(Theme.SMALL);
        g.drawString("Generated by SDAMS on "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")),
                margin, y);
        g.dispose();
        return image;
    }
}
