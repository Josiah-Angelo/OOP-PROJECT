import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class CropAllIcons {
    public static void main(String[] args) throws Exception {
        String baseDir = "f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/";
        String[] icons = {
            "register_icon.png",
            "bottle_dark.png",
            "badge_icon.png",
            "Greengift.png",
            "chart_icon.png",
            "leaf_icon.png.png"
        };
        
        for (String iconName : icons) {
            String path = baseDir + iconName;
            File f = new File(path);
            if (!f.exists()) continue;
            
            BufferedImage img = ImageIO.read(f);
            if (img == null) continue;
            
            int minX = img.getWidth(), minY = img.getHeight(), maxX = -1, maxY = -1;
            
            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int alpha = (img.getRGB(x, y) >> 24) & 0xFF;
                    if (alpha > 10) {
                        int r = (img.getRGB(x, y) >> 16) & 0xFF;
                        int g = (img.getRGB(x, y) >> 8) & 0xFF;
                        int b = img.getRGB(x, y) & 0xFF;
                        // Avoid cropping out nearly white pixels if they are part of the image, 
                        // but usually icons have transparent padding.
                        if (r < 250 || g < 250 || b < 250) {
                            if (x < minX) minX = x;
                            if (y < minY) minY = y;
                            if (x > maxX) maxX = x;
                            if (y > maxY) maxY = y;
                        }
                    }
                }
            }
            
            if (maxX >= minX && maxY >= minY) {
                int pad = 2; // small padding
                minX = Math.max(0, minX - pad);
                minY = Math.max(0, minY - pad);
                maxX = Math.min(img.getWidth() - 1, maxX + pad);
                maxY = Math.min(img.getHeight() - 1, maxY + pad);
                
                BufferedImage cropped = img.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
                ImageIO.write(cropped, "png", f);
                System.out.println("Cropped and saved " + iconName);
            } else {
                System.out.println("Could not find bounds to crop for " + iconName);
            }
        }
    }
}
