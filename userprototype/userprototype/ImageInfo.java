import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class ImageInfo {
    public static void main(String[] args) {
        try {
            File f1 = new File("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086098.jpg");
            File f2 = new File("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086117.jpg");
            
            if (f1.exists()) {
                BufferedImage img = ImageIO.read(f1);
                System.out.println("f1: " + img.getWidth() + "x" + img.getHeight());
            }
            if (f2.exists()) {
                BufferedImage img = ImageIO.read(f2);
                System.out.println("f2: " + img.getWidth() + "x" + img.getHeight());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
