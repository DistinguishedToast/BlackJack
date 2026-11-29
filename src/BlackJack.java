import java.util.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Create and Shuffles deck
 * Deals cards to player/dealer
 * Calculates score for player/dealer
 * Determines the winner
 */

public class BlackJack {
    private static final int DECKS_IN_SHOE = 6;
    private static final int CARDS_PER_DECK = 52;

    public static class Card {
        String rank;
        String suit;

        Card(String rank, String suit) {
            this.rank = rank;
            this.suit = suit;
        }

        @Override
        public String toString() {
            return rank + "-" + suit;
        }

        public int getRank() {
            switch (rank) {
                case "jack", "queen", "king" -> {
                    return 10;
                }
                case "ace" -> {
                    return 11;
                }
                default -> { //2-10
                    return Integer.parseInt(rank);
                }
            }
        }

        public boolean isAce() {
            return ("ace".equals(rank));
        }

        public String getImagePath() {
            return "/cards/" + rank + "_of_" + suit + ".png";
        }
    }

    ArrayList<Card> deck;
    Random random = new Random();
    //random object kinda like a world seed
    //don't know if ill use that knowledge, but we'll see
    int cutCardPosition;
    //dealer
    Card hiddenCard;
    boolean hiddenCardRevealed;
    private boolean roundOver;
    ArrayList<Card> dealerHand;
    int dealerSum;
    int dealerAceCount; //useful for blackjack and ace logic

    //player
    ArrayList<Card> playerHand;
    int playerSum;
    int playerAceCount;

    //betting
    private int playerMoney = 5000;
    private int currentBet = 0;
    private boolean betInProgress = false;

    BlackJack() {
        startGame();
    }

    public void startGame() {
        //initalize deck
        buildDeck();
        shuffleDeck();
        setCutCard();

        dealerHand = new ArrayList<Card>();
        playerHand = new ArrayList<Card>();

        dealerSum = 0;
        dealerAceCount = 0;
        playerSum = 0;
        playerAceCount = 0;

        roundOver = true;
        hiddenCardRevealed = false;
        //everything is set up now to start playing
    }

    public void startRound() {
        //cant run if bet isnt placed
        if (!betInProgress) {
            return;
        }

        roundOver = false;
        hiddenCardRevealed = false;

        //reshuffle shoe when .75-1 deck(s) remain
        if (deck.size() <= cutCardPosition) {
            buildDeck();
            shuffleDeck();
            setCutCard();
        }

        //dealer
        dealerHand = new ArrayList<Card>();
        dealerSum = 0;
        dealerAceCount = 0;

        hiddenCard = deck.remove(deck.size()-1);
        dealerSum += hiddenCard.getRank();
        if (hiddenCard.isAce()) {
            dealerAceCount++;
        }

        Card card = deck.remove(deck.size() - 1);
        dealerSum += card.getRank();
        if (card.isAce()) {
            dealerAceCount++;
        }
        dealerHand.add(card);

        //player time
        playerHand = new ArrayList<Card>();
        playerSum = 0;
        playerAceCount = 0;

        for (int i = 0; i < 2; i++) {
            card = deck.remove(deck.size() - 1);
            playerSum += card.getRank();
            if (card.isAce()) {
                playerAceCount++;
            }
            playerHand.add(card);
        }
        reduceDealerAce();
        reducePlayerAce();
    }

    public void buildDeck() {
        deck = new ArrayList<Card>();
        String[] rank = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "jack", "queen", "king", "ace"};
        String[] suit = {"clubs", "diamonds", "hearts", "spades"};

        for (int d = 0; d < DECKS_IN_SHOE; d++) {
            for (int i = 0; i < rank.length; i++) {
                for (int j = 0; j < suit.length; j++) {
                    Card card = new Card(rank[i], suit[j]);
                    deck.add(card);
                }
            }
        }
    }

    public void setCutCard() {
        cutCardPosition = random.nextInt(14) + 39;
        //so shoe reshuffles when .75-1 deck left
    }

    public void shuffleDeck() {
        Collections.shuffle(deck, random); //thank you built in java
    }

    public int reducePlayerAce() {
        while (playerSum > 21 && playerAceCount > 0) {
            playerSum -= 10;
            playerAceCount--;
        }

        return playerSum;
    }

    public int reduceDealerAce() {
        while(dealerSum > 21 && dealerAceCount > 0) {
            dealerSum -= 10;
            dealerAceCount--;
        }
        return dealerSum;
    }

    public void hitPlayer() {
        if (roundOver) {
            return;
        }

        Card card = deck.remove(deck.size() - 1);
        playerSum += card.getRank();

        if (card.isAce()) {
            playerAceCount++;
        }
        playerHand.add(card);
        reducePlayerAce();

        if (playerBusted()) {
            hiddenCardRevealed = true;
            roundOver = true;
        } else if (playerSum == 21) {
            stand();
        }
    }

    public boolean playerBusted() {
        return playerSum > 21;
    }

    public void stand() {
        if (roundOver) {
            return;
        }

        hiddenCardRevealed = true;

        while (dealerSum < 17) { //no hit on soft 17 on purpose
            Card card = deck.remove(deck.size() - 1);
            dealerSum += card.getRank();

            if (card.isAce()) {
                dealerAceCount++;
            }
            dealerHand.add(card);
            reduceDealerAce();
        }

        roundOver = true;
    }

    public void doubleDown() {
        if (roundOver) {
            return;
        }
        if (playerHand.size() != 2) {
            return;
        } else if (playerMoney < currentBet) {
            return;
        }

        playerMoney -= currentBet;
        currentBet += currentBet;

        hitPlayer();
        stand();
    }

    public boolean hasBlackjack(ArrayList<Card> hand) {
        //weird edge case for dealer bc of hidden card
        if (hand == dealerHand && hiddenCard != null) {
            if (hiddenCard.isAce() && hand.get(0).getRank() == 10) {
                return true;
            }
            if (hiddenCard.getRank() == 10 && hand.get(0).isAce()) {
                return true;
            }
        }

        if (hand.size() != 2) {
            return false;
        }

        boolean hasAce = false;
        boolean hasTen = false;

        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).isAce()) {
                hasAce = true;
            }
            if (hand.get(i).getRank() == 10) {
                hasTen = true;
            }
        }



        return hasAce && hasTen;
    }

    public String determineWinner() {
        if (playerBusted()) {
            return "Bust";
        } else if (hasBlackjack(playerHand) && !hasBlackjack(dealerHand)) {
            return "You Won! Blackjack";
        } else if (hasBlackjack(dealerHand) && !hasBlackjack(playerHand)) {
            return "Dealer Won! Blackjack";
        } else if (hasBlackjack(playerHand) && hasBlackjack(dealerHand)) {
            return "Push";
        } else if (dealerSum > 21) {
            return "You Won";
        } else if (playerSum > dealerSum) {
            return "You Won";
        } else if (playerSum < dealerSum) {
            return "Dealer Won";
        } else {
            return "Push";
        }
    }

    public boolean isRoundOver() {
        return roundOver;
    }

    public int getWholeDecksRemaining() {
        return (deck.size() + CARDS_PER_DECK - 1) / CARDS_PER_DECK;
    }

    public double getDecksRemaining() {
        return deck.size() / (double) CARDS_PER_DECK;
    }

    //betting
    public int getPlayerMoney() {
        return playerMoney;
    }
    public int getCurrentBet() {
        return currentBet;
    }
    public boolean canAddToBet(int amount) {
        return amount > 0 && !betInProgress && currentBet + amount <= playerMoney;
    }
    public boolean addToBet(int amount) {
        if (!canAddToBet(amount)) {
            return false;
        }
        currentBet += amount;
        return true;
    }
    public void clearBet() {
        if (!betInProgress) {
            currentBet = 0;
        }
    }
    public boolean confirmBet() {
        if (betInProgress || currentBet <= 0 || currentBet > playerMoney) {
            return false;
        }
        playerMoney -= currentBet;
        betInProgress = true;

        return true;
    }
    //money
    public void payout() {
        if (!betInProgress || !roundOver) {
            return;
        }

        String result = determineWinner();

        if (result.equals("You Won! Blackjack")) {
            playerMoney += (currentBet * 5 + 1) / 2; //3:2 payout and also rounds up if decimal
        } else if (result.equals("You Won")) {
            playerMoney += currentBet * 2;
        } else if (result.equals("Push")) {
            playerMoney += currentBet;
        }

        betInProgress = false;
        currentBet = 0;
    }
}