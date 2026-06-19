import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class CropLoadingIcon {
    public static void main(String[] args) throws Exception {
        String path = "f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/LOADING (1).png";
        File f = new File(path);
        BufferedImage img = ImageIO.read(f);
        
        int minX = img.getWidth(), minY = img.getHeight(), maxX = -1, maxY = -1;
        
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int r = (img.getRGB(x, y) >> 16) & 0xFF;
                int g = (img.getRGB(x, y) >> 8) & 0xFF;
                int b = img.getRGB(x, y) & 0xFF;
                
                if (r < 240 || g < 240 || b < 240) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }
        
        if (maxX >= minX && maxY >= minY) {
            int width = maxX - minX;
            int height = maxY - minY;
            int size = Math.max(width, height) + 40;
            
            int cx = minX + width/2;
            int cy = minY + height/2;
            
            int cropMinX = Math.max(0, cx - size/2);
            int cropMinY = Math.max(0, cy - size/2);
            int cropMaxX = Math.min(img.getWidth(), cropMinX + size);
            int cropMaxY = Math.min(img.getHeight(), cropMinY + size);
            
            BufferedImage cropped = img.getSubimage(cropMinX, cropMinY, cropMaxX - cropMinX, cropMaxY - cropMinY);
            
            // Resize exactly to 256x256 for perfect ICO compatibility
            BufferedImage resized = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = resized.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.drawImage(cropped, 0, 0, 256, 256, null);
            g2d.dispose();
            
            ImageIO.write(resized, "png", new File("f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/cropped256.png"));
            System.out.println("Perfect 256x256 icon generated!");
        }
    }
}
