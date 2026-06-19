import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class ImageMap {
    public static void main(String[] args) {
        try {
            File f2 = new File("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086117.jpg");
            if (!f2.exists()) return;
            BufferedImage img = ImageIO.read(f2);
            
            int startX = 127;
            int startY = 112;
            int width = 823;
            int height = 179;
            
            // Map the pill into a 40x10 ASCII grid
            int gridW = 80;
            int gridH = 15;
            
            for (int y = 0; y < gridH; y++) {
                for (int x = 0; x < gridW; x++) {
                    int imgX = startX + (x * width / gridW);
                    int imgY = startY + (y * height / gridH);
                    
                    int rgb = img.getRGB(imgX, imgY);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    
                    if (r < 240 || g < 240 || b < 240) {
                        System.out.print("#");
                    } else {
                        System.out.print(".");
                    }
                }
                System.out.println();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
