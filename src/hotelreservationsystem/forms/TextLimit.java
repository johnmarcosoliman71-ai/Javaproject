package hotelreservationsystem.utilities;

import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;

/** Limits how many characters can be typed or pasted into a text field. */
public class TextLimit extends DocumentFilter {

    private final int max;

    private TextLimit(int max) {
        this.max = max;
    }

    public static void apply(JTextComponent field, int max) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new TextLimit(max));
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String text,
            AttributeSet attr) throws BadLocationException {
        if (text == null) {
            return;
        }
        int allowed = max - fb.getDocument().getLength();
        if (allowed <= 0) {
            return;
        }
        if (text.length() > allowed) {
            text = text.substring(0, allowed);
        }
        super.insertString(fb, offset, text, attr);
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length,
            String text, AttributeSet attrs) throws BadLocationException {
        if (text == null) {
            text = "";
        }
        int allowed = max - (fb.getDocument().getLength() - length);
        if (allowed < 0) {
            allowed = 0;
        }
        if (text.length() > allowed) {
            text = text.substring(0, allowed);
        }
        super.replace(fb, offset, length, text, attrs);
    }
}
