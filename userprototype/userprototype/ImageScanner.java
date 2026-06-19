import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class ImageScanner {
    public static void main(String[] args) {
        try {
            File f1 = new File("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086098.jpg");
            File f2 = new File("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086117.jpg");
            
            scanImage(f1, "Girl Notifications");
            scanImage(f2, "Boy Notifications");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void scanImage(File file, String name) throws Exception {
        if (!file.exists()) return;
        BufferedImage img = ImageIO.read(file);
        System.out.println("Scanning " + name + " (" + img.getWidth() + "x" + img.getHeight() + ")");
        
        int w = img.getWidth();
        int h = img.getHeight();
        
        // Find distinct rows (pills)
        boolean inRow = false;
        int rowStartY = -1;
        
        for (int y = 0; y < h; y++) {
            boolean hasNonWhite = false;
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                // If not white or very close to white
                if (r < 250 || g < 250 || b < 250) {
                    hasNonWhite = true;
                    break;
                }
            }
            
            if (hasNonWhite && !inRow) {
                inRow = true;
                rowStartY = y;
            } else if (!hasNonWhite && inRow) {
                inRow = false;
                // We found a row from rowStartY to y-1
                int rowEndY = y - 1;
                // Now find the X bounds for this row
                int minX = w;
                int maxX = 0;
                for (int cy = rowStartY; cy <= rowEndY; cy++) {
                    for (int cx = 0; cx < w; cx++) {
                        int rgb = img.getRGB(cx, cy);
                        int r = (rgb >> 16) & 0xFF;
                        int g = (rgb >> 8) & 0xFF;
                        int b = rgb & 0xFF;
                        if (r < 250 || g < 250 || b < 250) {
                            if (cx < minX) minX = cx;
                            if (cx > maxX) maxX = cx;
                        }
                    }
                }
                
                if (rowEndY - rowStartY > 20) { // filter out noise
                    System.out.println("  Found notification at X=" + minX + " Y=" + rowStartY + " W=" + (maxX - minX + 1) + " H=" + (rowEndY - rowStartY + 1));
                }
            }
        }
    }
}
