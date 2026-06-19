import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GreenIconCropper {
    public static void main(String[] args) throws Exception {
        String path = "C:\\Users\\Gelosan\\.gemini\\antigravity-ide\\brain\\9937bab5-2490-44c4-9b3a-47998b66b7bc\\media__1781483994100.png";
        File f = new File(path);
        BufferedImage img = ImageIO.read(f);
        
        int w = img.getWidth() / 6;
        int h = img.getHeight();
        
        String outDir = "f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/";
        
        for (int i = 0; i < 6; i++) {
            int minX = img.getWidth(), minY = img.getHeight(), maxX = -1, maxY = -1;
            
            int startX = i * w;
            int endX = startX + w;
            
            for(int y=0; y<h; y++) {
                for(int x=startX; x<endX; x++) {
                    int rgb = img.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    
                    // The icons are green (#60905c or similar).
                    // We check if green is significantly greater than red and blue.
                    if (g > r + 10 && g > b + 10 && g > 60) {
                        if (x < minX) minX = x;
                        if (y < minY) minY = y;
                        if (x > maxX) maxX = x;
                        if (y > maxY) maxY = y;
                    }
                }
            }
            
            if (maxX >= minX && maxY >= minY) {
                // Add a small padding
                int pad = 5;
                minX = Math.max(startX, minX - pad);
                minY = Math.max(0, minY - pad);
                maxX = Math.min(endX - 1, maxX + pad);
                maxY = Math.min(h - 1, maxY + pad);
                
                BufferedImage icon = img.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
                File outFile = new File(outDir + "extracted_icon_" + (i+1) + ".png");
                ImageIO.write(icon, "png", outFile);
                System.out.println("Saved " + outFile.getName() + " size: " + icon.getWidth() + "x" + icon.getHeight());
            } else {
                System.out.println("No green found in section " + (i+1));
            }
        }
    }
}
