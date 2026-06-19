import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.util.*;

public class TransparentBg {
    public static void main(String[] args) throws Exception {
        File dir = new File("f:\\OOP PROJECT\\userprototype\\userprototype\\src\\main\\resources\\com\\example\\userprototype\\icons");
        for(File f : dir.listFiles()) {
            if(f.getName().startsWith("LeftNotif") || f.getName().startsWith("RightNotif")) {
                BufferedImage img = ImageIO.read(f);
                BufferedImage out = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
                for(int y=0; y<img.getHeight(); y++) {
                    for(int x=0; x<img.getWidth(); x++) {
                        Color c = new Color(img.getRGB(x, y));
                        if(c.getRed() > 240 && c.getGreen() > 240 && c.getBlue() > 240) {
                            out.setRGB(x, y, 0x00FFFFFF);
                        } else {
                            out.setRGB(x, y, c.getRGB());
                        }
                    }
                }
                ImageIO.write(out, "png", f);
                System.out.println("Transparent: " + f.getName());
            }
        }
    }
}
