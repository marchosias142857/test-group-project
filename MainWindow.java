import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.swing.*;

public final class MainWindow {
    private static final Color GREEN = new Color(0x245D49);
    private static final Color MUTED = new Color(0x53665D);
    private final TextFileStore store;
    private BookmarkBook book;
    private final JPanel root = new JPanel(new BorderLayout(0, 14));
    private final JPanel rows = new JPanel(new GridLayout(0, 1));
    private final JLabel count = new JLabel();

    MainWindow(TextFileStore store) throws IOException {
        this.store = store;
        book = store.open();
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));
        rows.setBackground(Color.WHITE);
        count.setForeground(MUTED);
        showHome();
    }

    private static JLabel title(String text) {
        JLabel title = new JLabel(text);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        title.setForeground(GREEN);
        return title;
    }

    private void showPage(JComponent header, JComponent body, JComponent footer) {
        root.removeAll();
        if (header != null) root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        if (footer != null) root.add(footer, BorderLayout.SOUTH);
        root.revalidate();
        root.repaint();
    }

    private void showHome() {
        JLabel top = title("My Bookmarks");

        JPanel list = new JPanel(new BorderLayout());
        list.setBackground(Color.WHITE);
        list.add(rows, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(list);
        refreshRows();
        showPage(top, scroll, count);
    }

    private void refreshRows() {
        List<Bookmark> matches = List.copyOf(book.bookmarks());
        count.setText("Bookmarks: " + matches.size());
        rows.removeAll();
        for (Bookmark bookmark : matches) rows.add(new JLabel(bookmark.name() + " (" + bookmark.category() + ")"));
        if (matches.isEmpty()) rows.add(new JLabel("No bookmarks found."));
        rows.revalidate();
        rows.repaint();
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.ENGLISH);
        SwingUtilities.invokeLater(() -> {
            UIManager.put("Panel.background", new Color(0xF6F8F6));
            JFrame window = new JFrame("Bookmark Organizer");
            try {
                window.setContentPane(new MainWindow(TextFileStore.forLaunch(args)).root);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(window, ex.getMessage(), "Bookmark Organizer", JOptionPane.ERROR_MESSAGE);
                window.dispose();
                return;
            }
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setMinimumSize(new Dimension(660, 440));
            window.setSize(740, 600);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}
