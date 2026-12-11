package ui;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import model.Category;

/**
 * A picture from src/ui/images/, shown at a fixed size.
 * The path is relative, like DataStore's "data" folder: run.sh and run.bat start in the project folder.
 * The full image is drawn scaled down, so it stays sharp on Retina screens.
 * If a file is missing, load returns null and the app just shows no picture.
 */
public class Picture implements Icon {
    public static final String FOLDER = "src/ui/images/";

    /** Each file is read only once. */
    private static HashMap<String, BufferedImage> loaded = new HashMap<>();

    private BufferedImage image;
    private int width;
    private int height;

    private Picture(BufferedImage image, int height) {
        this.image = image;
        this.height = height;
        this.width = image.getWidth() * height / image.getHeight();   // keep the shape
    }

    /** The picture in images/fileName, the given number of pixels high. null if it cannot be read. */
    public static Picture load(String fileName, int height) {
        BufferedImage image = image(fileName);
        if (image == null) {
            return null;
        }
        return new Picture(image, height);
    }

    /** The picture for a drink type ("cold_coffee.png"), or null (OTHER has none). */
    public static Picture forCategory(Category category, int height) {
        return load(category.name().toLowerCase() + ".png", height);
    }

    /** The whole image file, or null if it is missing or broken. */
    public static BufferedImage image(String fileName) {
        if (!loaded.containsKey(fileName)) {
            BufferedImage image = null;
            File file = new File(FOLDER + fileName);
            if (file.exists()) {
                try {
                    image = ImageIO.read(file);
                } catch (Exception e) {
                    // A broken file: show no picture.
                }
            }
            loaded.put(fileName, image);
        }
        return loaded.get(fileName);
    }

    /** Draws an image so it fills the whole area (cut off at the sides if needed), like CSS "cover". */
    public static void paintCover(Graphics g, Image image, int areaWidth, int areaHeight) {
        int imageWidth = image.getWidth(null);
        int imageHeight = image.getHeight(null);
        double scale = Math.max((double) areaWidth / imageWidth, (double) areaHeight / imageHeight);
        int w = (int) (imageWidth * scale);
        int h = (int) (imageHeight * scale);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(image, (areaWidth - w) / 2, (areaHeight - h) / 2, w, h, null);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return width;
    }

    @Override
    public int getIconHeight() {
        return height;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(image, x, y, width, height, null);
        g2.dispose();
    }
}
