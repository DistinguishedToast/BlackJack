import java.awt.*;
import javax.swing.*;

/**
 * Creates buttons
 * Handles button Clicks
 * Runs animation timers
 * Controls the game flow
 *      Decides what happens next during a round
 *      moves the game onto next step
 * Displays the game-over screen
 */

public class BlackJackGUI {

    private BlackJack game;
    private JFrame frame;

    private BlackJackTable backgroundPanel;
    private BettingPanel bettingPanel;

    private JButton hitButton;
    private JButton standButton;

    private JButton dealButton;
    private JButton clearButton;

    //gameover popup
    private JPanel gameOverOverlay;
    private JLabel gameOverLabel;
    private Timer gameOverTimer;
    private Timer bettingPhaseTimer;

    //variables for card animation
    private Timer cardAnimationTimer;
    private boolean animatingCard = false;
    private int animationFrame = 0;
    private int animationFrames = 24;
    private Image animatedCardImage;

    private int animationStartX;
    private int animationStartY;
    private int animationEndX;
    private int animationEndY;


    private int initialDealStep = 0;

    public BlackJackGUI() {
        game = new BlackJack();

        createGUI();
    }

    public void createGUI() {
        frame = new JFrame("Black Jack");
        frame.setSize(1024,768);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Load background image
        backgroundPanel = new BlackJackTable(game);
        backgroundPanel.setLayout(new BorderLayout());

        //make buttons
        hitButton = new JButton("Hit");
        standButton = new JButton("Stay");
        dealButton = new JButton("Deal");
        clearButton = new JButton("Clear");

        // Button styling
        hitButton.setFont(new Font("Serif", Font.BOLD, 25));
        standButton.setFont(new Font("Serif", Font.BOLD, 25));
        dealButton.setFont(new Font("Serif", Font.BOLD, 22));
        clearButton.setFont(new Font("Serif", Font.BOLD, 22));
        //load and scale button.png
        ImageIcon buttonIcon = new ImageIcon(getClass().getResource("/Other-PNG/button.png"));
        Image buttonImage = buttonIcon.getImage().getScaledInstance(140, 60, Image.SCALE_SMOOTH);
        ImageIcon scaledButtonIcon = new ImageIcon(buttonImage);
        //load and scale deal/clear buttons
        ImageIcon dealIcon = new ImageIcon(getClass().getResource("/Other-PNG/deal_button.png"));
        Image dealImage = dealIcon.getImage().getScaledInstance(140, 82, Image.SCALE_SMOOTH);
        ImageIcon scaledDealIcon = new ImageIcon(dealImage);

        ImageIcon clearIcon = new ImageIcon(getClass().getResource("/Other-PNG/clear_button.png"));
        Image clearImage = clearIcon.getImage().getScaledInstance(140, 82, Image.SCALE_SMOOTH);
        ImageIcon scaledClearIcon = new ImageIcon(clearImage);

        //add png to buttons
        hitButton.setIcon(scaledButtonIcon);
        standButton.setIcon(scaledButtonIcon);
        dealButton.setIcon(scaledDealIcon);
        clearButton.setIcon(scaledClearIcon);
        //size of buttons
        hitButton.setPreferredSize(new Dimension(140, 85));
        standButton.setPreferredSize(new Dimension(140, 85));
        dealButton.setPreferredSize(new Dimension(140, 105));
        clearButton.setPreferredSize(new Dimension(140, 105));
        //text color
        hitButton.setForeground(new Color(255, 241, 208));
        standButton.setForeground(new Color(255, 241, 208));
        dealButton.setForeground(new Color(255, 241, 208));
        clearButton.setForeground(new Color(255, 241, 208));
        //removing some swing things to make pngs look better
        hitButton.setFocusPainted(false);
        standButton.setFocusPainted(false);
        dealButton.setFocusPainted(false);
        clearButton.setFocusPainted(false);

        hitButton.setBorderPainted(false);
        standButton.setBorderPainted(false);
        dealButton.setBorderPainted(false);
        clearButton.setBorderPainted(false);

        hitButton.setContentAreaFilled(false);
        standButton.setContentAreaFilled(false);
        dealButton.setContentAreaFilled(false);
        clearButton.setContentAreaFilled(false);
        //keep text centered on png
        hitButton.setHorizontalTextPosition(SwingConstants.CENTER);
        hitButton.setVerticalTextPosition(SwingConstants.CENTER);

        standButton.setHorizontalTextPosition(SwingConstants.CENTER);
        standButton.setVerticalTextPosition(SwingConstants.CENTER);

        dealButton.setHorizontalTextPosition(SwingConstants.CENTER);
        dealButton.setVerticalTextPosition(SwingConstants.BOTTOM);

        clearButton.setHorizontalTextPosition(SwingConstants.CENTER);
        clearButton.setVerticalTextPosition(SwingConstants.BOTTOM);
        //make button panel to group together buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(hitButton);
        buttonPanel.add(standButton);
        buttonPanel.add(dealButton);
        buttonPanel.add(clearButton);
        backgroundPanel.add(buttonPanel, BorderLayout.SOUTH);
        //more vanity, space from bottom of screen
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 60, 0));

        //add actionlistener for buttons
        hitButton.addActionListener(e -> {
            if (animatingCard || game.isRoundOver()) {
                return;
            }

            hitButton.setEnabled(false);
            standButton.setEnabled(false);
            bettingPanel.setDoubleButtonVisible(false);

            game.hitPlayer();
            animatePlayerCard();

            //grayout other game buttons too once hit

            //reflects changes
            backgroundPanel.repaint();
        });

        standButton.addActionListener(e -> {
            if (animatingCard || game.isRoundOver()) {
                return;
            }

            hitButton.setEnabled(false);
            standButton.setEnabled(false);
            bettingPanel.setDoubleButtonVisible(false);

            game.stand();

            backgroundPanel.repaint();

            animateDealerCards(1);
        });

        dealButton.addActionListener(e -> {
            if (game.confirmBet()) {
                showPlayingPhase();
                game.startRound();
                startInitialDealAnimation();
                backgroundPanel.repaint();
            }
        });

        clearButton.addActionListener(e -> {
            game.clearBet();
            bettingPanel.clearBetChips();
        });

        //add background label to the default layer of the frame
        //add betting panel to the palette layer so that it'll lay on top of the default layer
        JLayeredPane layeredPane = new JLayeredPane() {
            @Override
            public void doLayout() {
                backgroundPanel.setBounds(0, 0, getWidth(), getHeight());
                bettingPanel.setBounds(0, 0, getWidth(), getHeight());
            }
        };

        layeredPane.setPreferredSize(new Dimension(1024, 768));

        layeredPane.add(backgroundPanel, JLayeredPane.DEFAULT_LAYER);

        bettingPanel = new BettingPanel(game);
        layeredPane.add(bettingPanel, JLayeredPane.PALETTE_LAYER);

        bettingPanel.getDoubleButton().addActionListener(e -> {
            if (animatingCard || game.isRoundOver()) {
                return;
            }

            hitButton.setEnabled(false);
            standButton.setEnabled(false);
            bettingPanel.setDoubleButtonVisible(false);

            game.doubleDown();

            backgroundPanel.repaint();
            animatePlayerCard();
        });

        frame.setContentPane(layeredPane);
        frame.pack();

        createGameOverOverlay();

        frame.setLocationRelativeTo(null);

        frame.setVisible(true);

        showBettingPhase();
    }

    private void animateCard(Image cardImage, int endX, int endY, Runnable onComplete) {
        if (cardAnimationTimer != null) {
            cardAnimationTimer.stop();
        }

        animatedCardImage = cardImage;

        animationStartX = backgroundPanel.getShoeX();
        animationStartY = backgroundPanel.getShoeY();

        animationEndX = endX;
        animationEndY = endY;

        animationFrame = 0;
        animatingCard = true;

        backgroundPanel.setAnimation(animatedCardImage, true, animationFrame, animationStartX, animationStartY, animationEndX, animationEndY);

        cardAnimationTimer = new Timer(18, e -> {
            animationFrame++;

            if (animationFrame >= animationFrames) {
                ((Timer) e.getSource()).stop();
                animatingCard = false;

                backgroundPanel.setAnimation(animatedCardImage, false, animationFrame, animationStartX, animationStartY, animationEndX, animationEndY);

                onComplete.run();
            } else {
                backgroundPanel.setAnimation(animatedCardImage, true, animationFrame, animationStartX, animationStartY, animationEndX, animationEndY);
            }
        });

        cardAnimationTimer.start();
    }

    private void startInitialDealAnimation() {
        initialDealStep = 0;

        hitButton.setEnabled(false);
        standButton.setEnabled(false);

        animateNextInitialCard();
    }

    private void animateNextInitialCard() {
        if (initialDealStep == 0) {
            Image cardImage = new ImageIcon(getClass().getResource("/cards/Cardback.png")).getImage();

            animateCard(cardImage, backgroundPanel.getDealerStartX(), backgroundPanel.getDealerY(), () -> {
                backgroundPanel.setHiddenCardVisible(true);
                initialDealStep++;
                animateNextInitialCard();
            });

        } else if (initialDealStep == 1) {
            BlackJack.Card card = game.playerHand.get(0);
            Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();

            animateCard(cardImage, backgroundPanel.getPlayerStartX(2), backgroundPanel.getPlayerY(), () -> {
                backgroundPanel.setVisiblePlayerCards(1);
                initialDealStep++;
                animateNextInitialCard();
            });

        } else if (initialDealStep == 2) {
            BlackJack.Card card = game.dealerHand.get(0);
            Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();

            animateCard(cardImage, backgroundPanel.getDealerStartX() + backgroundPanel.getCardSpacing(), backgroundPanel.getDealerY(), () -> {
                backgroundPanel.setVisibleDealerCards(1);
                initialDealStep++;
                animateNextInitialCard();
            });

        } else if (initialDealStep == 3) {
            BlackJack.Card card = game.playerHand.get(1);
            Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();

            animateCard(cardImage, backgroundPanel.getPlayerStartX(2) + backgroundPanel.getCardSpacing(), backgroundPanel.getPlayerY(), () -> {
                backgroundPanel.setVisiblePlayerCards(2);
                initialDealStep++;
                animateNextInitialCard();
            });

        } else {
            // Initial deal is finished
            if (game.playerSum == 21) {
                game.stand();
                backgroundPanel.setHiddenCardVisible(true);
                animateDealerCards(1);
            } else {
                hitButton.setEnabled(true);
                standButton.setEnabled(true);
                if (game.getPlayerMoney() >= game.getCurrentBet()) {
                    bettingPanel.setDoubleButtonVisible(true);
                }
            }
        }
    }

    private void animatePlayerCard() {
        int cardIndex = game.playerHand.size() - 1;
        BlackJack.Card card = game.playerHand.get(cardIndex);

        Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();

        int endX = backgroundPanel.getPlayerStartX(game.playerHand.size()) + (cardIndex * backgroundPanel.getCardSpacing());

        animateCard(cardImage, endX, backgroundPanel.getPlayerY(), () -> {
            backgroundPanel.setVisiblePlayerCards(game.playerHand.size());

            if (game.isRoundOver()) {
                backgroundPanel.setHiddenCardVisible(true);
                animateDealerCards(1);
            } else {
                hitButton.setEnabled(true);
                standButton.setEnabled(true);
            }
        });
    }

    private void animateDealerCards(int cardIndex) {
        if (cardIndex >= game.dealerHand.size()) {
            backgroundPanel.setVisibleDealerCards(game.dealerHand.size());

            hitButton.setEnabled(false);
            standButton.setEnabled(false);

            backgroundPanel.repaint();
            showGameOver();

            return;
        }

        BlackJack.Card card = game.dealerHand.get(cardIndex);

        Image cardImage = new ImageIcon(getClass().getResource(card.getImagePath())).getImage();

        int endX = backgroundPanel.getDealerStartX() + ((cardIndex + 1) * backgroundPanel.getCardSpacing());

        animateCard(cardImage, endX, backgroundPanel.getDealerY(), () -> {
            backgroundPanel.setVisibleDealerCards(cardIndex + 1);
            animateDealerCards(cardIndex + 1);
        });
    }

    private void createGameOverOverlay() {
        gameOverLabel = new JLabel("", SwingConstants.CENTER);
        gameOverLabel.setFont(new Font("Arial", Font.BOLD, 38));
        gameOverLabel.setForeground(Color.WHITE);
        gameOverLabel.setOpaque(false);

        gameOverOverlay = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                // Darken entire screen
                g2.setColor(new Color(0, 0, 0, 180));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }
        };

        gameOverOverlay.setOpaque(false);
        gameOverOverlay.add(gameOverLabel);

        frame.setGlassPane(gameOverOverlay);
        gameOverOverlay.setVisible(false);
    }
    private void showGameOver() {
        String result = game.determineWinner();
        game.payout();

        gameOverLabel.setText(result);

        Color outlineColor = Color.YELLOW;

        if (result.startsWith("You Win")) {
            outlineColor = new Color(50, 220, 100);
        } else if (result.startsWith("Dealer Wins")) {
            outlineColor = new Color(230, 65, 65);
        }

        gameOverLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(outlineColor, 4, true),
                BorderFactory.createEmptyBorder(20, 40, 20, 40)
        ));

        gameOverOverlay.setVisible(true);
        gameOverOverlay.repaint();

        if (gameOverTimer != null) {
            gameOverTimer.stop();
        }

        gameOverTimer = new Timer(4000, e -> {
            gameOverOverlay.setVisible(false);

            boolean returnToPlayer = result.startsWith("You Won") || result.equals("Push");

            bettingPanel.animateBetChips(returnToPlayer);

            //checks every 50ms if chip animation is done
            bettingPhaseTimer = new Timer(50, ev -> {
                if (bettingPanel.isBetChipAnimationFinished()) {
                    bettingPhaseTimer.stop();
                    showBettingPhase();
                }
            });

            bettingPhaseTimer.start();
        });

        gameOverTimer.setRepeats(false);
        gameOverTimer.start();
    }

    private void showBettingPhase() {
        bettingPanel.setDoubleButtonVisible(false);
        backgroundPanel.setVisibleDealerCards(0);
        backgroundPanel.setVisiblePlayerCards(0);
        backgroundPanel.setHiddenCardVisible(false);
        backgroundPanel.repaint();

        dealButton.setVisible(true);
        clearButton.setVisible(true);

        hitButton.setVisible(false);
        standButton.setVisible(false);
    }

    private void showPlayingPhase() {
        dealButton.setVisible(false);
        clearButton.setVisible(false);

        hitButton.setVisible(true);
        standButton.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlackJackGUI());

    }
}
