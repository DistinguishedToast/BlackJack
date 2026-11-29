import java.awt.*;
import javax.swing.*;

/**\
 * Sets background
 * Displays cards
 * Displays scores
 * Calculates card positions
 * Displays the animated card
 * Displays the remaining dealing shoe
 */

public class BlackJackTable extends JPanel {
    private BlackJack game;
    private Image backgroundImage;
    private Image borderImage;
    private Image logoImage;

    private int cardWidth = 90;
    private int cardHeight = 126;
    private int cardSpacing = 40;
    private int cardSpaceFromCenter = 200; //tweak
    private int handOffset = 15;
    private int handYOffset = 35;
    private int shoeCardOffset = 4;

    private int visibleDealerCards = 0;
    private int visiblePlayerCards = 0;
    private boolean hiddenCardVisible = false;

    //starting animation variables
    private boolean animatingCard = false;
    private int animationFrame;
    private int animationFrames = 24;
    private Image animatedCardImage;
    private int animationStartX;
    private int animationStartY;
    private int animationEndX;
    private int animationEndY;


    public BlackJackTable(BlackJack game) {
        this.game = game;
        backgroundImage = new ImageIcon(getClass().getResource("/Other-PNG/background.png")).getImage();
        borderImage = new ImageIcon(getClass().getResource("/Other-PNG/gold_border.png")).getImage();
        logoImage = new ImageIcon(getClass().getResource("/Other-PNG/blackjack_logo.png")).getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        //in a try-catch just in case that images don't load
        try {
            //draw background + border + logo
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            g.drawImage(borderImage, 0, 0, getWidth(), getHeight(), this);
            g.drawImage(logoImage, getWidth() / 2 - 150, 60, 300, 117, this);
            //Score font
            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.setColor(Color.WHITE);

            //dealer card pos, slightly overcomplicated and uncessary, but it'll look pretty
            int dealerStartX = getDealerStartX();

            //dealer score
            if (visibleDealerCards > 0) {
                g.drawString("Dealer " + getVisibleDealerSum(), dealerStartX, getDealerY() - 10);
            }

            //draw hidden card
            if (hiddenCardVisible) {
                Image hiddenCardImage;

                if (game.hiddenCardRevealed) {
                    hiddenCardImage = new ImageIcon(getClass().getResource(game.hiddenCard.getImagePath())).getImage();
                } else {
                    hiddenCardImage = new ImageIcon(getClass().getResource("/cards/Cardback.png")).getImage();
                }

                g.drawImage(hiddenCardImage, dealerStartX, getDealerY(), cardWidth, cardHeight, this);
            };

            //draw dealer hand
            for (int i = 0; i < visibleDealerCards; i++) {
                BlackJack.Card card = game.dealerHand.get(i);
                Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();
                g.drawImage(cardImage, dealerStartX + ((i + 1) * cardSpacing), getDealerY(), cardWidth, cardHeight, this);
            }

            //player pos, same deal as dealer pos
            int playerStartX = getPlayerStartX(game.playerHand.size());

            //draw player hand
            for (int i = 0; i < visiblePlayerCards; i++) {
                BlackJack.Card card = game.playerHand.get(i);

                Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();

                g.drawImage(cardImage, playerStartX + (i * cardSpacing), getPlayerY(), cardWidth, cardHeight, this);
            }

            //draw animated card
            if (animatingCard) {
                double progress = animationFrame / (double) animationFrames;
                double easedProgress = 1 - Math.pow(1 - progress, 3);

                int currentX = animationStartX + (int) ((animationEndX - animationStartX) * easedProgress);
                int currentY = animationStartY + (int) ((animationEndY - animationStartY) * easedProgress);

                g.drawImage(animatedCardImage, currentX, currentY, cardWidth, cardHeight, this);
            }

            //player score
            if (visiblePlayerCards > 0) {
                g.drawString("Player " + getVisiblePlayerSum(), playerStartX, getPlayerY() - 10);
            }

            // Draw card shoe
            int shoeLayers = game.getWholeDecksRemaining();
            int shoeX = getShoeX();
            int shoeY = getShoeY();

            // Draw layers behind top card
            for (int i = shoeLayers; i >= 1; i--) {
                int stackOffset = i * shoeCardOffset;

                g.setColor(Color.WHITE);
                g.fillRoundRect(shoeX + stackOffset, shoeY + stackOffset, cardWidth, cardHeight, 8, 8);

                g.setColor(Color.LIGHT_GRAY);
                g.drawRoundRect(shoeX + stackOffset, shoeY + stackOffset, cardWidth, cardHeight, 8, 8);
            }

            // Draw top cardback
            Image shoeImage = new ImageIcon(getClass().getResource("/cards/Cardback.png")).getImage();
            g.drawImage(shoeImage, shoeX, shoeY, cardWidth, cardHeight, this);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int getPlayerStartX(int handCardCount) {
        int playerHandWidth = cardWidth + (handCardCount - 1) * cardSpacing;
        int playerOffset = 0;

        if (handCardCount > 2) {
            playerOffset = handOffset;
        }

        return (getWidth() - playerHandWidth) / 2 + playerOffset;
    }

    public int getDealerStartX() {
        int dealerhandCardCount = game.dealerHand.size() + 1;
        int dealerHandWidth = cardWidth + (dealerhandCardCount - 1) * cardSpacing;
        int dealerOffset = 0;

        if (dealerhandCardCount > 2) {
            dealerOffset = handOffset;
        }

        return (getWidth() - dealerHandWidth) / 2 + dealerOffset;
    }

    public int getShoeX() {
        return getWidth() - cardWidth - 75;
    }
    public int getShoeY() {
        return (getHeight() - cardHeight) / 2;
    }
    public int getDealerY() {
        return getHeight() / 2 - cardSpaceFromCenter + handYOffset;
    }
    public int getPlayerY() {
        return getHeight() / 2 + cardSpaceFromCenter - cardHeight + handYOffset;
    }
    public int getCardSpacing() {
        return cardSpacing;
    }

    private int getVisiblePlayerSum() {
        int sum = 0;
        int aceCount = 0;

        for (int i = 0; i < visiblePlayerCards; i++) {
            BlackJack.Card card = game.playerHand.get(i);
            sum += card.getRank();

            if (card.isAce()) {
                aceCount++;
            }
        }

        while (sum > 21 && aceCount > 0) {
            sum -= 10;
            aceCount--;
        }

        return sum;
    }

    private int getVisibleDealerSum() {
        int sum = 0;
        int aceCount = 0;

        if (hiddenCardVisible && game.hiddenCardRevealed) {
            sum += game.hiddenCard.getRank();

            if (game.hiddenCard.isAce()) {
                aceCount++;
            }
        }

        for (int i = 0; i < visibleDealerCards; i++) {
            BlackJack.Card card = game.dealerHand.get(i);
            sum += card.getRank();

            if (card.isAce()) {
                aceCount++;
            }
        }

        while (sum > 21 && aceCount > 0) {
            sum -= 10;
            aceCount--;
        }
        return sum;
    }

    //method for animation
    public void setAnimation(Image cardImage, boolean animating, int frame, int startX, int startY, int endX, int endY) {
        animatedCardImage = cardImage;
        animatingCard = animating;
        animationFrame = frame;
        animationStartX = startX;
        animationStartY = startY;
        animationEndX = endX;
        animationEndY = endY;
        repaint();
    }

    //setters
    public void setVisiblePlayerCards(int count) {
        visiblePlayerCards = count;
    }
    public void setVisibleDealerCards(int count) {
        visibleDealerCards = count;
    }
    public void setHiddenCardVisible(boolean visible) {
        hiddenCardVisible = visible;
    }
}
