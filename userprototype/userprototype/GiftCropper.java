import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class GiftCropper {
    public static void main(String[] args) throws Exception {
        String path = "C:\\Users\\Gelosan\\.gemini\\antigravity-ide\\brain\\9937bab5-2490-44c4-9b3a-47998b66b7bc\\media__1781484709257.png";
        File f = new File(path);
        BufferedImage img = ImageIO.read(f);
        
        int w = img.getWidth();
        int h = img.getHeight();
        
        // Create an image with an alpha channel
        BufferedImage outImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        
        int minX = w, minY = h, maxX = -1, maxY = -1;
        
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                // If the pixel is mostly white/grey background
                if (r > 240 && g > 240 && b > 240) {
                    outImg.setRGB(x, y, 0x00FFFFFF); // fully transparent
                } else {
                    outImg.setRGB(x, y, rgb | 0xFF000000); // keep original color, fully opaque
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }
        
        if (maxX >= minX && maxY >= minY) {
            BufferedImage cropped = outImg.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
            File outFile = new File("f:/OOP PROJECT/userprototype/userprototype/src/main/resources/com/example/userprototype/icons/solid_gift.png");
            ImageIO.write(cropped, "png", outFile);
            System.out.println("Saved solid_gift.png successfully!");
        } else {
            System.out.println("No non-white pixels found.");
        }
    }
}
