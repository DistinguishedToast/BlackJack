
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
    private int pairGap = 60; //how far each card of a pair moves outward
    private int splitHandIndex = -1; //hand being offered a split, -1 = none
    private int currentGap = 0; //where the slide is right now
    private int targetGap = 0; //where the slide is heading
    private Timer gapTimer;

    //hidden card flip
    private boolean flipping = false;
    private int flipFrame = 0;
    private final int slideFrames = 8; //sliding out, and again sliding back
    private final int turnFrames = 22; //turning over

    private int visibleDealerCards = 0;
    private int[] visiblePlayerCards = new int[4];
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
                g.drawString("Dealer " + getVisibleDealerSum(), dealerStartX + + 15, getDealerY() - 10);
            }

            //draw hidden card
            if (hiddenCardVisible) {
                Image hiddenCardImage;

                int hiddenX = dealerStartX;
                int hiddenWidth = cardWidth;

                if (flipping) {
                    //0 = tucked in place, 1 = fully slid out to the left
                    int framesLeft = slideFrames * 2 + turnFrames - flipFrame;
                    double slide = Math.min(1.0, Math.min(flipFrame, framesLeft) / (double) slideFrames);

                    //0 = not turned yet, 1 = fully turned over
                    double turn = Math.max(0, Math.min(1.0, (flipFrame - slideFrames) / (double) turnFrames));

                    //full width, down to nothing, back to full width
                    hiddenWidth = (int) (cardWidth * Math.abs(1 - 2 * turn));
                    //keep the card centered while it gets narrower
                    hiddenX += (cardWidth - hiddenWidth) / 2 - (int) (slide * (cardWidth - cardSpacing + 5));
                }

                if (isHiddenFaceShowing()) {
                    hiddenCardImage = new ImageIcon(getClass().getResource(game.hiddenCard.getImagePath())).getImage();
                } else {
                    hiddenCardImage = new ImageIcon(getClass().getResource("/cards/Cardback.png")).getImage();
                }

                g.drawImage(hiddenCardImage, hiddenX, getDealerY(), hiddenWidth, cardHeight, this);
            };

            //draw dealer hand
            for (int i = 0; i < visibleDealerCards; i++) {
                BlackJack.Card card = game.dealerHand.get(i);
                Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();
                g.drawImage(cardImage, dealerStartX + ((i + 1) * cardSpacing), getDealerY(), cardWidth, cardHeight, this);
            }

            //draw player hands
            for (int handIndex = 0; handIndex < game.playerHands.size(); handIndex++) {
                int visibleCards = visiblePlayerCards[handIndex];

                if (visibleCards == 0) {
                    continue;
                }

                int playerStartX = getPlayerStartX(handIndex, visibleCards);

                for (int i = 0; i < visibleCards; i++) {
                    BlackJack.Card card = game.playerHands.get(handIndex).get(i);

                    Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();

                    int cardX = playerStartX + (i * cardSpacing);

                    //spread the pair apart to make room for the split button
                    if (handIndex == splitHandIndex && visibleCards == 2) {
                        cardX += (i == 0) ? -currentGap : currentGap;
                    }

                    g.drawImage(cardImage, cardX, getPlayerY(), cardWidth, cardHeight, this);
                }

                g.drawString("Player " + getVisiblePlayerSum(handIndex),
                        playerStartX + 15, getPlayerY() - 10);
            }

            //draw animated card
            if (animatingCard) {
                double progress = animationFrame / (double) animationFrames;

                int currentX = animationStartX + (int) ((animationEndX - animationStartX) * progress);
                int currentY = animationStartY + (int) ((animationEndY - animationStartY) * progress);

                g.drawImage(animatedCardImage, currentX, currentY, cardWidth, cardHeight, this);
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
    public int getPlayerStartX(int handIndex, int handCardCount) {
        if (game.playerHands.size() == 1) {
            return getPlayerStartX(handCardCount);
        }

        int playerHandWidth = cardWidth + (handCardCount - 1) * cardSpacing;
        int handCenterX = getWidth() * (handIndex + 1) / (game.playerHands.size() + 1);

        return handCenterX - playerHandWidth / 2;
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
        return (getHeight() - cardHeight) / 2 + 20;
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

    private int getVisiblePlayerSum(int handIndex) {
        int sum = 0;
        int aceCount = 0;

        for (int i = 0; i < visiblePlayerCards[handIndex]; i++) {
            BlackJack.Card card = game.playerHands.get(handIndex).get(i);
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

        if (hiddenCardVisible && isHiddenFaceShowing()) {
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

    //the face shows once the card is revealed and past the halfway point of its turn
    private boolean isHiddenFaceShowing() {
        return game.hiddenCardRevealed && (!flipping || flipFrame >= slideFrames + turnFrames / 2);
    }

    //flips the dealer's hidden card, then runs onComplete
    public void flipHiddenCard(Runnable onComplete) {
        flipping = true;
        flipFrame = 0;

        Timer flipTimer = new Timer(18, e -> {
            flipFrame++;

            if (flipFrame >= slideFrames * 2 + turnFrames) {
                ((Timer) e.getSource()).stop();
                flipping = false;
                onComplete.run();
            }
            repaint();
        });
        flipTimer.start();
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
        for (int i = 0; i < game.playerHands.size(); i++) {
            visiblePlayerCards[i] = count;
        }
    }
    public void setVisiblePlayerCards(int handIndex, int count) {
        visiblePlayerCards[handIndex] = count;
    }
    public void setVisibleDealerCards(int count) {
        visibleDealerCards = count;
    }
    public void setHiddenCardVisible(boolean visible) {
        hiddenCardVisible = visible;
    }

    //slides the pair apart, or back together when handIndex is -1
    public void setSplitHand(int handIndex) {
        if (handIndex >= 0) {
            if (handIndex != splitHandIndex) {
                currentGap = 0;
            }
            splitHandIndex = handIndex;
            targetGap = pairGap;
        } else {
            targetGap = 0;
        }

        if (gapTimer == null) {
            gapTimer = new Timer(18, e -> {
                //move 5 pixels per tick toward the target
                if (currentGap < targetGap) {
                    currentGap = Math.min(currentGap + 5, targetGap);
                } else {
                    currentGap = Math.max(currentGap - 5, targetGap);
                }

                if (currentGap == targetGap) {
                    gapTimer.stop();
                }
                repaint();
            });
        }
        gapTimer.start();
    }

    //calculates horizontal center between 2 cards
    public int getSplitButtonX(int handIndex) {
        return getPlayerStartX(handIndex, 2) + (cardWidth + cardSpacing) / 2 - 32;
    }
}
