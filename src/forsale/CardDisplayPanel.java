package forsale;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Creative visual display of available property cards.
 * Shows cards in a card-like format with colors and values.
 */
public final class CardDisplayPanel extends JPanel {
    private List<Integer> availableCards = List.of();
    private static final int CARD_WIDTH = 50;
    private static final int CARD_HEIGHT = 80;
    private static final int CARD_MARGIN = 10;

    public CardDisplayPanel() {
        setBackground(new Color(34, 139, 34)); // Dark green felt
        setPreferredSize(new Dimension(300, 100));
    }

    public void setAvailableCards(List<Integer> cards) {
        this.availableCards = cards;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Title
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.drawString("Available Cards", 10, 25);

        if (availableCards.isEmpty()) {
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString("(none)", 10, 50);
            return;
        }

        // Draw cards
        int x = CARD_MARGIN;
        int y = 45;
        int cardsPerRow = (getWidth() - 20) / (CARD_WIDTH + CARD_MARGIN);
        if (cardsPerRow < 1) cardsPerRow = 1;

        for (int i = 0; i < availableCards.size(); i++) {
            if (i > 0 && i % cardsPerRow == 0) {
                y += CARD_HEIGHT + CARD_MARGIN;
                x = CARD_MARGIN;
            }

            int card = availableCards.get(i);
            drawCard(g2, x, y, card);
            x += CARD_WIDTH + CARD_MARGIN;
        }
    }

    private void drawCard(Graphics2D g, int x, int y, int cardValue) {
        // Card background with gradient
        Color cardColor = getCardColor(cardValue);
        g.setColor(cardColor);
        g.fillRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, 5, 5);

        // Card border
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, 5, 5);

        // Card value
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        String value = String.valueOf(cardValue);
        FontMetrics fm = g.getFontMetrics();
        int textX = x + (CARD_WIDTH - fm.stringWidth(value)) / 2;
        int textY = y + ((CARD_HEIGHT - fm.getAscent() + fm.getDescent()) / 2) + fm.getAscent();
        g.drawString(value, textX, textY);

        // Decorative corners
        g.setColor(new Color(255, 255, 255, 100));
        g.fillRect(x + 2, y + 2, 6, 6);
        g.fillRect(x + CARD_WIDTH - 8, y + CARD_HEIGHT - 8, 6, 6);
    }

    private Color getCardColor(int value) {
        // Color gradient based on card value
        if (value <= 5) return new Color(70, 130, 180);      // Steel blue - low value
        if (value <= 10) return new Color(0, 128, 0);        // Green - medium
        if (value <= 15) return new Color(184, 134, 11);     // Dark goldenrod - higher
        return new Color(139, 0, 0);                          // Dark red - high value
    }
}
