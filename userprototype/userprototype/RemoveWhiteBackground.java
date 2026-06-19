import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class RemoveWhiteBackground {
    public static void main(String[] args) throws Exception {
        String baseDir = "f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/";
        String[] icons = {
            "Privacy_Icon.jpg",
            "Notification_Icon.jpg",
            "Password_Icon.jpg",
            "NOTIF.jpg",
            "Star.jpg",
            "redeem.jpg",
            "tumpet.jpg"
        };
        
        for (String iconName : icons) {
            String path = baseDir + iconName;
            File f = new File(path);
            if (!f.exists()) {
                System.out.println("Not found: " + path);
                continue;
            }
            
            BufferedImage img = ImageIO.read(f);
            if (img == null) continue;
            
            // Create a new image with alpha channel
            BufferedImage pngImg = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
            
            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int rgb = img.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int g = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    
                    // If pixel is very close to white, make it transparent
                    if (r > 240 && g > 240 && b > 240) {
                        pngImg.setRGB(x, y, 0x00FFFFFF); // fully transparent
                    } else {
                        // Keep original pixel but fully opaque
                        pngImg.setRGB(x, y, 0xFF000000 | (r << 16) | (g << 8) | b);
                    }
                }
            }
            
            String outName = iconName.replace(".jpg", ".png");
            File outF = new File(baseDir + outName);
            ImageIO.write(pngImg, "png", outF);
            System.out.println("Converted " + iconName + " -> " + outName);
        }
    }
}
