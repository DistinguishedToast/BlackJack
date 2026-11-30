import java.awt.*;
import javax.swing.*;
import java.util.function.Supplier;

/**
 * Card counting (Hi-Lo)
 * Calculates the running count and true count
 * Shows each one for a few seconds when its button is clicked
 */
public class CardCounter extends JPanel {
    private static final int SHOW_TIME = 3000; //milliseconds

    private BlackJack game;
    private Image buttonImage;

    public CardCounter(BlackJack game) {
        this.game = game;

        //button.png is 2448 x 2448, but the part you can see is only 2266 x 978 in the middle
        //to make the visible part 114 wide: 114 * 2448 / 2266 = 123
        //it comes out 49 tall, and the empty space just falls outside the button
        Image source = new ImageIcon(getClass().getResource("/Other-PNG/button.png")).getImage();
        buttonImage = source.getScaledInstance(123, 123, Image.SCALE_SMOOTH);

        setLayout(new GridLayout(2, 1, 0, 6)); //stacked
        setOpaque(false);

        add(createCountButton("Running", () -> String.format("%+d", getRunningCount())));
        add(createCountButton("True", () -> String.format("%+.1f", getTrueCount())));
    }

    //2-6 are +1, 7-9 are 0, tens and aces are -1
    private int countValue(BlackJack.Card card) {
        if (card.getRank() <= 6) {
            return 1;
        } else if (card.getRank() >= 10) {
            return -1;
        }
        return 0;
    }

    //the dealer's face down card hasn't been seen, so it can't be counted yet
    private boolean isHiddenCardUnseen() {
        return game.hiddenCard != null && !game.hiddenCardRevealed;
    }

    public int getRunningCount() {
        //a full shoe adds up to 0, so the dealt cards are the opposite of what's left
        int count = 0;
        for (BlackJack.Card card : game.deck) {
            count -= countValue(card);
        }

        if (isHiddenCardUnseen()) {
            count -= countValue(game.hiddenCard);
        }
        return count;
    }

    //running count divided by the number of decks not seen yet
    public double getTrueCount() {
        int unseenCards = game.deck.size() + (isHiddenCardUnseen() ? 1 : 0);
        return getRunningCount() / (unseenCards / 52.0);
    }

    //shows a count on the button, then hides it again
    private JButton createCountButton(String name, Supplier<String> count) {
        JButton button = new JButton(name);
        button.setIcon(new ImageIcon(buttonImage));
        //draw the text on top of the png
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.CENTER);
        button.setFont(new Font("Serif", Font.BOLD, 13));
        button.setForeground(new Color(255, 241, 208));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        Timer hideTimer = new Timer(SHOW_TIME, e -> button.setText(name));
        hideTimer.setRepeats(false);

        button.addActionListener(e -> {
            button.setText(name + ": " + count.get());
            hideTimer.restart();
        });

        return button;
    }
}