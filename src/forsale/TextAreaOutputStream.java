package forsale;

import javax.swing.*;
import java.io.OutputStream;
import java.io.IOException;

/**
 * OutputStream that appends written bytes to a JTextArea on the EDT.
 */
public final class TextAreaOutputStream extends OutputStream {
    private final JTextArea area;

    public TextAreaOutputStream(JTextArea area) {
        this.area = area;
    }

    @Override
    public void write(int b) throws IOException {
        write(new byte[] {(byte) b}, 0, 1);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        final String text = new String(b, off, len);
        SwingUtilities.invokeLater(() -> {
            area.append(text);
            area.setCaretPosition(area.getDocument().getLength());
        });
    }
}
