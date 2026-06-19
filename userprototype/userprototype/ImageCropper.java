import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;

public class ImageCropper {
    public static void main(String[] args) throws Exception {
        String path = "C:\\Users\\Gelosan\\.gemini\\antigravity-ide\\brain\\9937bab5-2490-44c4-9b3a-47998b66b7bc\\media__1781483776785.png";
        File f = new File(path);
        BufferedImage img = ImageIO.read(f);
        
        int w = img.getWidth() / 6;
        int h = img.getHeight();
        
        String outDir = "f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/";
        
        for (int i = 0; i < 6; i++) {
            BufferedImage slice = img.getSubimage(i * w, 0, w, h);
            
            // Now crop whitespace from slice to get just the icon bounding box
            int minX = w, minY = h, maxX = 0, maxY = 0;
            for(int y=0; y<h; y++) {
                for(int x=0; x<w; x++) {
                    int rgb = slice.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    
                    // non-white pixel (background is white/transparent)
                    // Let's just say anything that isn't almost white
                    if (r < 245 || g < 245 || b < 245) {
                        if (x < minX) minX = x;
                        if (y < minY) minY = y;
                        if (x > maxX) maxX = x;
                        if (y > maxY) maxY = y;
                    }
                }
            }
            
            if (maxX >= minX && maxY >= minY) {
                // To only get the icon (top part) and not the text below, we can limit maxY.
                // The icon is usually at the top, followed by some whitespace, then text.
                // Let's just crop the top half of the bounding box for now, or look for the first gap.
                int gapStart = -1;
                int consecutiveWhiteLines = 0;
                for(int y=minY; y<=maxY; y++) {
                    boolean allWhite = true;
                    for(int x=minX; x<=maxX; x++) {
                        int rgb = slice.getRGB(x, y);
                        if (((rgb >> 16) & 0xFF) < 245 || ((rgb >> 8) & 0xFF) < 245 || (rgb & 0xFF) < 245) {
                            allWhite = false;
                            break;
                        }
                    }
                    if (allWhite) consecutiveWhiteLines++;
                    else consecutiveWhiteLines = 0;
                    
                    if (consecutiveWhiteLines > 10) { // found a big gap between icon and text
                        gapStart = y - consecutiveWhiteLines;
                        break;
                    }
                }
                
                int cropH = (gapStart != -1) ? (gapStart - minY) : (maxY - minY + 1);
                
                BufferedImage icon = slice.getSubimage(minX, minY, maxX - minX + 1, cropH);
                File outFile = new File(outDir + "extracted_icon_" + (i+1) + ".png");
                ImageIO.write(icon, "png", outFile);
                System.out.println("Saved " + outFile.getName() + " size: " + icon.getWidth() + "x" + icon.getHeight());
            }
        }
    }
}
