import java.util.*;

public final class BookmarkBook {
    private final Map<String, Bookmark> bookmarks;
    long revision;

    BookmarkBook(Map<String, Bookmark> bookmarks, long revision) {
        this.bookmarks = bookmarks;
        this.revision = revision;
    }

    Collection<Bookmark> bookmarks() { return Collections.unmodifiableCollection(bookmarks.values()); }

    void saveBookmark(Bookmark bookmark) {
        bookmarks.put(bookmark.id(), bookmark);
    }
}
