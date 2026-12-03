import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class TextFileStore {
    private static final String HEADER = "Folio 2";
    private final Path file;

    TextFileStore(Path file) {
        this.file = file.toAbsolutePath();
    }

    static TextFileStore forLaunch(String[] args) {
        Path file = args.length == 0
                ? Path.of(System.getProperty("user.home"), ".bookmark-organizer", "folio-bookmarks.txt")
                : Path.of(args[0]);
        return new TextFileStore(file);
    }

    BookmarkBook open() throws IOException {
        Map<String, Bookmark> bookmarks = new LinkedHashMap<>();
        if (Files.notExists(file)) return new BookmarkBook(bookmarks, 0);

        try (BufferedReader in = Files.newBufferedReader(file)) {
            if (!HEADER.equals(in.readLine())) throw new IOException("Unrecognized bookmark file.");
            long revision = Long.parseLong(field(in));
            if (revision < 1) throw new IOException("Invalid bookmark file revision.");

            String tag;
            while ((tag = in.readLine()) != null) {
                if (!tag.equals("BOOKMARK")) throw new IOException("Unknown bookmark file record.");
                Bookmark bookmark = new Bookmark(field(in), field(in), field(in), field(in),
                        field(in), field(in), field(in), Long.parseLong(field(in)));
                if (bookmarks.put(bookmark.id(), bookmark) != null) {
                    throw new IOException("Duplicate bookmark ID.");
                }
            }
            return new BookmarkBook(bookmarks, revision);
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid bookmark file record.", ex);
        }
    }

    private static String field(BufferedReader in) throws IOException {
        String line = in.readLine();
        if (line == null) throw new EOFException("Incomplete bookmark file record.");
        return line.translateEscapes();
    }
}
