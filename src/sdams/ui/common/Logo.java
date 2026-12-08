package sdams.ui.common;
 
import java.awt.Image;
import java.awt.MediaTracker;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
 
import javax.swing.ImageIcon;
 
/**
 * The academy logo. Two files are used:
 *   logo.png       white logo with a transparent background (for dark backgrounds)
 *   logo_icon.png  square logo with a black background (for window and taskbar icons)
 *
 * Each file is looked for in this order:
 *   1. on the classpath:  /images/<file>          (the images folder inside src)
 *   2. next to the project: src/images/<file>, images/<file>, bin/images/<file>
 * If it is nowhere, the methods return null, so a screen still opens, and the
 * Console tab prints once where the file should be.
 */
public final class Logo {
 
    private static final Map<String, Image> IMAGES = new HashMap<>();
    private static final Map<Integer, ImageIcon> ICONS = new HashMap<>();
    private static boolean warned = false;
 
    private Logo() { }
 
    /** The logo scaled to size x size pixels, or null if the file is missing. */
    public static ImageIcon icon(int size) {
        ImageIcon cached = ICONS.get(size);
        if (cached != null) {
            return cached;
        }
        Image base = load("logo.png");
        if (base == null) {
            return null;
        }
        ImageIcon icon = new ImageIcon(base.getScaledInstance(size, size, Image.SCALE_SMOOTH));
        ICONS.put(size, icon);
        return icon;
    }
 
    /** The picture for the window title bar and the taskbar, or null. */
    public static Image windowIcon() {
        return load("logo_icon.png");
    }
 
    private static Image load(String name) {
        Image cached = IMAGES.get(name);
        if (cached != null) {
            return cached;
        }
        Image found = null;
 
        URL url = Logo.class.getResource("/images/" + name);
        if (url != null) {
            found = fromIcon(new ImageIcon(url));
        }
        if (found == null) {
            String[] folders = {"src/images/", "images/", "bin/images/"};
            for (String folder : folders) {
                File file = new File(folder + name);
                if (file.isFile()) {
                    found = fromIcon(new ImageIcon(file.getPath()));
                    if (found != null) {
                        break;
                    }
                }
            }
        }
        if (found == null) {
            if (!warned) {
                warned = true;
                System.err.println("Logo not found. Put logo.png and logo_icon.png in the images folder "
                        + "inside src (src/images), then refresh the project. Working folder: "
                        + new File(".").getAbsolutePath());
            }
            return null;
        }
        IMAGES.put(name, found);
        return found;
    }
 
    private static Image fromIcon(ImageIcon icon) {
        return icon.getImageLoadStatus() == MediaTracker.COMPLETE ? icon.getImage() : null;
    }
}
 
