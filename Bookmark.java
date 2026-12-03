import java.util.UUID;

public record Bookmark(String id, String name, String category, String url, String purpose,
                       String username, String password, long lastModified) {
    static Bookmark fromForm(Bookmark previous, String name, String category, String url,
                             String purpose, String username, String password) {
        String id = previous == null ? UUID.randomUUID().toString() : previous.id();
        return new Bookmark(id, name, category, url, purpose, username, password, System.currentTimeMillis());
    }
}
