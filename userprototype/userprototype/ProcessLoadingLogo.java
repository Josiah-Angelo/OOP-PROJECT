import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ProcessLoadingLogo {
    public static void main(String[] args) throws Exception {
        String baseDir = "f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/";
        String iconName = "LOADINGLOGO.png";
        
        String path = baseDir + iconName;
        File f = new File(path);
        if (!f.exists()) {
            System.out.println("Not found: " + path);
            return;
        }
        
        BufferedImage img = ImageIO.read(f);
        if (img == null) return;
        
        BufferedImage pngImg = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int minX = img.getWidth(), minY = img.getHeight(), maxX = -1, maxY = -1;
        
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                int a = (rgb >> 24) & 0xFF;
                
                // If pixel is very close to white, make it transparent
                if (a > 10 && r > 240 && g > 240 && b > 240) {
                    pngImg.setRGB(x, y, 0x00FFFFFF); // fully transparent
                } else if (a > 10) {
                    // Keep original pixel but fully opaque
                    pngImg.setRGB(x, y, 0xFF000000 | (r << 16) | (g << 8) | b);
                    
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                } else {
                    // already transparent
                    pngImg.setRGB(x, y, 0x00FFFFFF);
                }
            }
        }
        
        if (maxX >= minX && maxY >= minY) {
            int pad = 5;
            minX = Math.max(0, minX - pad);
            minY = Math.max(0, minY - pad);
            maxX = Math.min(img.getWidth() - 1, maxX + pad);
            maxY = Math.min(img.getHeight() - 1, maxY + pad);
            
            BufferedImage cropped = pngImg.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
            
            String outName = "LOADINGLOGO_transparent.png";
            File outF = new File(baseDir + outName);
            ImageIO.write(cropped, "png", outF);
            System.out.println("Processed, cropped, and saved " + outName);
        } else {
            System.out.println("Image was entirely white/transparent: " + iconName);
        }
    }
}
