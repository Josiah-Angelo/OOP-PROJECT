import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class CopyAssets {
    public static void main(String[] args) {
        try {
            Files.copy(Paths.get("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086098.jpg"),
                       Paths.get("src/main/resources/com/example/userprototype/icons/GirlNotifsSheet.jpg"),
                       StandardCopyOption.REPLACE_EXISTING);
                       
            Files.copy(Paths.get("C:/Users/Gelosan/.gemini/antigravity-ide/brain/9937bab5-2490-44c4-9b3a-47998b66b7bc/media__1781453086117.jpg"),
                       Paths.get("src/main/resources/com/example/userprototype/icons/BoyNotifsSheet.jpg"),
                       StandardCopyOption.REPLACE_EXISTING);
                       
            System.out.println("Copied successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
