import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApplyButtonGlow {
    public static void main(String[] args) throws Exception {
        File dir = new File("src/main/java/com/example/userprototype/views");
        if (!dir.exists() || !dir.isDirectory()) return;
        
        // Match existing dropshadow definitions
        String regexOldShadow = "-fx-effect:\\s*dropshadow\\([^\\)]+\\);?";
        
        // The new glow effect for normal and hover states
        String normalGlow = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);";
        String hoverGlow = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);";
        
        int modifiedFiles = 0;
        
        for (File f : dir.listFiles()) {
            if (f.isFile() && f.getName().endsWith(".java")) {
                String content = new String(Files.readAllBytes(f.toPath()));
                boolean changed = false;
                
                // We want to target lines where a button or pill gets a setStyle
                // Typical patterns: variableName.setStyle("... -fx-background-radius: 8px; ...")
                // Or setOnMouseEntered(e -> var.setStyle("..."))
                
                String[] lines = content.split("\n");
                for (int i = 0; i < lines.length; i++) {
                    String line = lines[i];
                    if (line.contains(".setStyle(") && (line.contains("Btn") || line.contains("btn") || line.contains("Pill") || line.contains("saveBtn"))) {
                        // It's likely a button styling line
                        if (line.contains("setOnMouseEntered") || line.contains("hover")) {
                            if (line.contains("-fx-effect")) {
                                line = line.replaceAll(regexOldShadow, hoverGlow);
                            } else {
                                line = line.replace("\"));", " " + hoverGlow + "\"));");
                                line = line.replace("\");", " " + hoverGlow + "\");");
                            }
                            changed = true;
                        } else {
                            if (line.contains("-fx-effect")) {
                                line = line.replaceAll(regexOldShadow, normalGlow);
                            } else {
                                line = line.replace("\"));", " " + normalGlow + "\"));");
                                line = line.replace("\");", " " + normalGlow + "\");");
                            }
                            changed = true;
                        }
                        lines[i] = line;
                    }
                }
                
                if (changed) {
                    Files.write(f.toPath(), String.join("\n", lines).getBytes());
                    modifiedFiles++;
                    System.out.println("Modified: " + f.getName());
                }
            }
        }
        
        System.out.println("Total files modified: " + modifiedFiles);
    }
}
