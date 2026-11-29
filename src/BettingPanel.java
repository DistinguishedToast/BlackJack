import java.awt.*;
import javax.swing.*;
import java.util.ArrayList;

/**
 * Displays chip rack
 * Displays chips
 * Handles chip selection/deselection
 * Handles places bets
 */
public class BettingPanel extends JPanel {
    private BlackJack game;

    private Image rackImage;
    private Image balanceImage;
    private Image[] chipImages;
    private int[] chipValues = {5, 10, 50, 100, 250, 500, 1000, 5000};
    private int chipHeight = 55;
    private int chipWidth = chipHeight;
    private int chipGap = 6;
    private int handYOffset = 35;

    //chips in center
    private ArrayList<Integer> betChips = new ArrayList<>();
    //chip animation (payout)
    private Timer chipAnimationTimer;
    private int chipAnimationFrame = 0;
    private int chipAnimationFrames = 30;
    private boolean animatingBetChips = false;
    private boolean returnChipsToPlayer;
    private boolean betChipAnimationFinished = false;

    //more chip animation (betting)
    private Timer newChipAnimationTimer;
    private int newChipAnimationFrame = 0;
    private int newChipAnimationFrames = 20;
    private boolean animatingNewChip = false;

    private int newChipValue;
    private int newChipStartX;
    private int newChipStartY;


    public BettingPanel(BlackJack game) {
        this.game = game;

        setLayout(null);
        setOpaque(false);

        loadImages();
        createChipButtons();
    }

    private void loadImages() {
        chipImages = new Image[8];

        chipImages[0] = new ImageIcon(getClass().getResource("/chipset/chip_5.png")).getImage();
        chipImages[1] = new ImageIcon(getClass().getResource("/chipset/chip_10.png")).getImage();
        chipImages[2] = new ImageIcon(getClass().getResource("/chipset/chip_50.png")).getImage();
        chipImages[3] = new ImageIcon(getClass().getResource("/chipset/chip_100.png")).getImage();
        chipImages[4] = new ImageIcon(getClass().getResource("/chipset/chip_250.png")).getImage();
        chipImages[5] = new ImageIcon(getClass().getResource("/chipset/chip_500.png")).getImage();
        chipImages[6] = new ImageIcon(getClass().getResource("/chipset/chip_1000.png")).getImage();
        chipImages[7] = new ImageIcon(getClass().getResource("/chipset/chip_5000.png")).getImage();

        rackImage = new ImageIcon(getClass().getResource("/Other-PNG/dealer_chip_rack.png")).getImage();
        balanceImage = new ImageIcon(getClass().getResource("/Other-PNG/balance_background.png")).getImage();
    }

    //create a button for each chip
    private void createChipButtons() {
        JPanel playerPanel = new JPanel(new GridLayout(8, 1, 0, chipGap));
        playerPanel.setOpaque(false);

        //find height of panel
        int panelHeight = (chipHeight * chipImages.length) + (chipGap * (chipImages.length - 1));

        for (int i = 0; i < chipImages.length; i++) {
            final int value = chipValues[i];

            JButton chipButton = new JButton();
            //resize image
            Image scaledImage = chipImages[i].getScaledInstance(chipWidth, chipHeight, Image.SCALE_SMOOTH);
            //add image to button
            chipButton.setIcon(new ImageIcon(scaledImage));
            //remove java swing default look
            chipButton.setPreferredSize(new Dimension(chipWidth, chipHeight));
            chipButton.setContentAreaFilled(false);
            chipButton.setBorderPainted(false);
            chipButton.setFocusPainted(false);

            //when button is clicked add the chip value to current bet
            final int index = i;
            chipButton.addActionListener(e -> {
                if (!animatingNewChip && !animatingBetChips) {
                    if (game.addToBet(value)) {
                        newChipValue = value;

                        newChipStartX = 50;
                        newChipStartY = 675 - panelHeight + index * (chipHeight + chipGap);

                        newChipAnimationFrame = 0;
                        animatingNewChip = true;

                        newChipAnimationTimer = new Timer(18, e2 -> {
                            newChipAnimationFrame++;

                            if (newChipAnimationFrame >= newChipAnimationFrames) {
                                newChipAnimationTimer.stop();
                                animatingNewChip = false;
                                betChips.add(newChipValue);
                            }

                            repaint();
                        });

                        newChipAnimationTimer.start();
                    }
                }
            });

            playerPanel.add(chipButton);
        }
        //positions entire column of buttons
        playerPanel.setBounds(50, 675 - panelHeight, chipWidth, panelHeight);
        add(playerPanel);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        //draw rack
        g.drawImage(rackImage, getWidth() - 375, 70, 330, 110, this);

        //draw balance
        g.drawImage(balanceImage, 20, 40, 375, 160, this);
        g.setColor(new Color(255, 241, 208));
        g.setFont(new Font("Bodoni MT", Font.BOLD, 65));
        //add spaces between numbers + formatting balance to always have 6 digits
        String balance = String.format("%06d", game.getPlayerMoney());
        balance = String.join(" ", balance.split(""));
        g.drawString(balance, 70, 140);

        //just some variables for centering the text
            //offset String... get # of digits and the offset is based off how many digits there are
            //note - 45 is accounting for the other part of the string
        int betXOffset = (String.valueOf(game.getCurrentBet()).length() * 7) - 45;
        int betX = getWidth() / 2 - betXOffset + 80;
        int betY = getHeight() / 2 + handYOffset;
        //draw current bet
        g.setColor(new Color(255, 241, 208));
        g.setFont(new Font ("Serif", Font.BOLD, 24));
        g.drawString("Current Bet: $" + game.getCurrentBet(), betX, betY);
        //draw bet chips
        for (int i = 0; i < betChips.size(); i++) {
            int chipIndex = 0;

            for (int j = 0; j < chipValues.length; j++) {
                if (betChips.get(i) == chipValues[j]) {
                    chipIndex = j;
                    break;
                }
            }

            //move the cip slightly up so they arent stacked directly ontop of one another
            int chipX = getWidth() / 2 - chipWidth / 2 + (i % 4) * 3;
            int chipY = getHeight() / 2 + handYOffset - chipHeight / 2 - (i / 4) * 3; //match card offset

            if (animatingBetChips) {
                double progress = (double) chipAnimationFrame / chipAnimationFrames;

                int targetX;
                int targetY;

                //numbers from paintComponent location of balance and rack
                if (returnChipsToPlayer) {
                    targetX = 20 + 375 / 2 - chipWidth / 2;
                    targetY = 40 + 160 / 2 - chipHeight / 2;
                } else {
                    targetX = getWidth() - 375 + 330 / 2 - chipWidth / 2;
                    targetY = 70 + 110 / 2 - chipHeight / 2;
                }

                chipX = chipX + (int) ((targetX - chipX) * progress);
                chipY = chipY + (int) ((targetY - chipY) * progress);
            }

            g.drawImage(chipImages[chipIndex], chipX, chipY, chipWidth, chipHeight, this);
        }

        if (animatingNewChip) {
            int chipIndex = 0;

            for (int i = 0; i < chipValues.length; i++) {
                if (newChipValue == chipValues[i]) {
                    chipIndex = i;
                    break;
                }
            }

            double progress = (double) newChipAnimationFrame / newChipAnimationFrames;

            int targetX = getWidth() / 2 - chipWidth / 2 + (betChips.size() % 4) * 3;
            int targetY = getHeight() / 2 + handYOffset - chipHeight / 2 - (betChips.size() / 4) * 3;

            int chipX = newChipStartX + (int) ((targetX - newChipStartX) * progress);
            int chipY = newChipStartY + (int) ((targetY - newChipStartY) * progress);

            g.drawImage(chipImages[chipIndex], chipX, chipY, chipWidth, chipHeight, this);
        }
    }

    public void clearBetChips() {
        betChips.clear();
        repaint();
    }

    public void animateBetChips(boolean returnToPlayer) {
        betChipAnimationFinished = false;
        this.returnChipsToPlayer = returnToPlayer;

        chipAnimationFrame = 0;
        animatingBetChips = true;

        chipAnimationTimer = new Timer(18, e -> {
            chipAnimationFrame++;

            if (chipAnimationFrame >= chipAnimationFrames) {
                chipAnimationTimer.stop();
                animatingBetChips = false;
                clearBetChips();
                betChipAnimationFinished = true;
            }
            repaint();
        });

        chipAnimationTimer.start();
    }

    public boolean isBetChipAnimationFinished() {
        return betChipAnimationFinished;
    }
}
