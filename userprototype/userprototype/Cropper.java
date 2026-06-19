import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.util.*;

public class Cropper {
    public static void main(String[] args) throws Exception {
        process("C:\\Users\\Gelosan\\.gemini\\antigravity-ide\\brain\\9937bab5-2490-44c4-9b3a-47998b66b7bc\\media__1781447127200.jpg", "LeftNotif");
        process("C:\\Users\\Gelosan\\.gemini\\antigravity-ide\\brain\\9937bab5-2490-44c4-9b3a-47998b66b7bc\\media__1781447127214.jpg", "RightNotif");
    }

    static void process(String file, String prefix) throws Exception {
        BufferedImage img = ImageIO.read(new File(file));
        int w = img.getWidth();
        int h = img.getHeight();
        
        boolean[] isBgRow = new boolean[h];
        for(int y=0; y<h; y++){
            boolean isBg = true;
            for(int x=0; x<w; x++){
                Color c = new Color(img.getRGB(x, y));
                if(c.getRed() < 235 || c.getGreen() < 235 || c.getBlue() < 235) {
                    isBg = false;
                    break;
                }
            }
            isBgRow[y] = isBg;
        }
        
        List<int[]> ranges = new ArrayList<>();
        int start = -1;
        for(int y=0; y<h; y++){
            if(!isBgRow[y]) {
                if(start == -1) start = y;
            } else {
                if(start != -1) {
                    ranges.add(new int[]{start, y-1});
                    start = -1;
                }
            }
        }
        if(start != -1) ranges.add(new int[]{start, h-1});
        
        int count = 1;
        for(int[] r : ranges) {
            int minY = r[0];
            int maxY = r[1];
            if(maxY - minY < 20) continue; // ignore noise
            
            int minX = w, maxX = 0;
            for(int y=minY; y<=maxY; y++){
                for(int x=0; x<w; x++){
                    Color c = new Color(img.getRGB(x, y));
                    if(c.getRed() < 240 || c.getGreen() < 240 || c.getBlue() < 240) {
                        if(x < minX) minX = x;
                        if(x > maxX) maxX = x;
                    }
                }
            }
            
            minX = Math.max(0, minX - 5);
            maxX = Math.min(w-1, maxX + 5);
            minY = Math.max(0, minY - 5);
            maxY = Math.min(h-1, maxY + 5);
            
            BufferedImage sub = img.getSubimage(minX, minY, maxX-minX+1, maxY-minY+1);
            
            // Background to transparent
            BufferedImage out = new BufferedImage(sub.getWidth(), sub.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for(int y=0; y<sub.getHeight(); y++){
                for(int x=0; x<sub.getWidth(); x++){
                    Color c = new Color(sub.getRGB(x, y));
                    // The background in the image is #F8F8F8 or #FFFFFF. We can use a threshold.
                    // But wait, the inner pill is #F4F4F4!
                    // If we just extract the bounding box and use it AS IS without making transparent,
                    // we can display it! Since we'll show the IMAGE instead of the JavaFX pill!
                    // Let's just output the exact subimage!
                    out.setRGB(x, y, c.getRGB() | 0xFF000000);
                }
            }
            
            File outFile = new File("f:\\OOP PROJECT\\userprototype\\userprototype\\src\\main\\resources\\com\\example\\userprototype\\icons\\" + prefix + count + ".png");
            ImageIO.write(out, "png", outFile);
            System.out.println("Saved " + outFile.getName());
            count++;
        }
    }
}
