import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FixButtonGlow {
    public static void main(String[] args) throws Exception {
        File dir = new File("src/main/java/com/example/userprototype/views");
        if (!dir.exists() || !dir.isDirectory()) return;
        
        int modifiedFiles = 0;
        
        for (File f : dir.listFiles()) {
            if (f.isFile() && f.getName().endsWith(".java")) {
                String content = new String(Files.readAllBytes(f.toPath()));
                boolean changed = false;
                
                // Fix mangled dropshadows (e.g. "...0, 0, 0);, 10, 0, 0, 5);")
                String mangledRegex1 = "-fx-effect:\\s*dropshadow\\(gaussian,\\s*rgba\\(0,0,0,0\\.4\\),\\s*20,\\s*0,\\s*0,\\s*0\\);[^\"]*";
                String mangledRegex2 = "-fx-effect:\\s*dropshadow\\(gaussian,\\s*rgba\\(0,0,0,0\\.7\\),\\s*30,\\s*0,\\s*0,\\s*0\\);[^\"]*";
                
                String fixedNormal = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);";
                String fixedHover = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);";
                
                String newContent = content;
                if (newContent.matches("(?s).*" + mangledRegex1 + ".*")) {
                    newContent = newContent.replaceAll(mangledRegex1, fixedNormal);
                    changed = true;
                }
                if (newContent.matches("(?s).*" + mangledRegex2 + ".*")) {
                    newContent = newContent.replaceAll(mangledRegex2, fixedHover);
                    changed = true;
                }
                
                // Also remove -fx-effect from Lbl instances
                String[] lines = newContent.split("\n");
                for (int i = 0; i < lines.length; i++) {
                    String line = lines[i];
                    if (line.contains("Lbl") || line.contains("lbl")) {
                        if (line.contains("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);")) {
                            lines[i] = line.replace("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);", "");
                            // cleanup leftover spaces
                            lines[i] = lines[i].replace("  ", " ");
                            changed = true;
                        }
                    }
                }
                newContent = String.join("\n", lines);
                
                if (changed) {
                    Files.write(f.toPath(), newContent.getBytes());
                    modifiedFiles++;
                    System.out.println("Fixed: " + f.getName());
                }
            }
        }
        
        System.out.println("Total files fixed: " + modifiedFiles);
    }
}
