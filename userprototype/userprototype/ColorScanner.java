import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class ColorScanner {
    public static void main(String[] args) {
        try {
            File f1 = new File("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086098.jpg");
            BufferedImage img = ImageIO.read(f1);
            
            // Sample a point inside the Girl Avatar area (e.g. X=80, Y=180)
            int rgb = img.getRGB(80, 180);
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            System.out.println("Girl Avatar Background RGB: " + r + ", " + g + ", " + b);
            
            File f2 = new File("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086117.jpg");
            BufferedImage img2 = ImageIO.read(f2);
            int rgb2 = img2.getRGB(400, 150);
            int r2 = (rgb2 >> 16) & 0xFF;
            int g2 = (rgb2 >> 8) & 0xFF;
            int b2 = rgb2 & 0xFF;
            System.out.println("Boy Pill Background RGB: " + r2 + ", " + g2 + ", " + b2);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
