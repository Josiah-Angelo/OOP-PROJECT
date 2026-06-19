import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class CropTransparent {
    public static void main(String[] args) throws Exception {
        String path = "f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/Greengift.png";
        File f = new File(path);
        BufferedImage img = ImageIO.read(f);
        
        int minX = img.getWidth(), minY = img.getHeight(), maxX = -1, maxY = -1;
        
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int alpha = (img.getRGB(x, y) >> 24) & 0xFF;
                // Consider anything not fully transparent and not white as part of the image
                if (alpha > 10) {
                    int r = (img.getRGB(x, y) >> 16) & 0xFF;
                    int g = (img.getRGB(x, y) >> 8) & 0xFF;
                    int b = img.getRGB(x, y) & 0xFF;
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
            BufferedImage cropped = img.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
            File outFile = new File(path); // overwrite
            ImageIO.write(cropped, "png", outFile);
            System.out.println("Cropped and saved " + path);
        } else {
            System.out.println("Could not find bounds to crop.");
        }
    }
}
