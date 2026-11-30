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
    //random object kinda like a world seed
    //don't know if ill use that knowledge, but we'll see
    Random random = new Random();
    //when does the deck reshuffle
    int cutCardPosition;
    //dealer
    Card hiddenCard;
    boolean hiddenCardRevealed;
    private boolean roundOver;
    ArrayList<Card> dealerHand;
    int dealerSum;
    int dealerAceCount; //useful for blackjack and ace logic

    //player + contingency for multiple hands cause by split
    ArrayList<ArrayList<Card>> playerHands;
    ArrayList<Integer> playerSums;
    ArrayList<Integer> playerAceCounts;

    //betting
    private int playerMoney = 5000;
    private int currentBet = 0;
    private boolean betInProgress = false;
    private ArrayList<Integer> playerBets;

    BlackJack() {
        startGame();
    }

    public void startGame() {
        //initalize deck
        buildDeck();
        shuffleDeck();
        setCutCard();

        dealerHand = new ArrayList<>();
        playerHands = new ArrayList<>();
        playerSums = new ArrayList<>();
        playerAceCounts = new ArrayList<>();

        dealerSum = 0;
        dealerAceCount = 0;

        playerHands.add(new ArrayList<>());
        playerSums.add(0);
        playerAceCounts.add(0);

        playerBets = new ArrayList<>();
        playerBets.add(currentBet);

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
        dealerHand = new ArrayList<>();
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
        playerBets = new ArrayList<>();
        playerBets.add(currentBet);
        playerHands = new ArrayList<>();
        playerSums = new ArrayList<>();
        playerAceCounts = new ArrayList<>();

        playerHands.add(new ArrayList<>());
        //make list that contains 0
        playerSums.add(0);
        playerAceCounts.add(0);

        //draw 2 cards
        for (int i = 0; i < 2; i++) {
            card = deck.remove(deck.size() - 1);
            playerSums.set(0, playerSums.get(0) + card.getRank());

            if (card.isAce()) {
                playerAceCounts.set(0, playerAceCounts.get(0) + 1);
            }
            playerHands.get(0).add(card);
        }
        reduceDealerAce();
        reducePlayerAce(0);
    }

    public void buildDeck() {
        deck = new ArrayList<>();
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

    public int reducePlayerAce(int handIndex) {
        //using handIndex bc you dont know which cand you are calling this for
        //if hand over 21 and has an ace, reduce sum by 10, acecount decrement
        while (playerSums.get(handIndex) > 21 && playerAceCounts.get(handIndex) > 0) {
            playerSums.set(handIndex, playerSums.get(handIndex) - 10);
            playerAceCounts.set(handIndex, playerAceCounts.get(handIndex) - 1);
        }

        return playerSums.get(handIndex);
    }

    public int reduceDealerAce() {
        while(dealerSum > 21 && dealerAceCount > 0) {
            dealerSum -= 10;
            dealerAceCount--;
        }
        return dealerSum;
    }

    public void hitPlayer(int handIndex) {
        if (roundOver) {
            return;
        }

        Card card = deck.remove(deck.size() - 1);
        playerSums.set(handIndex, playerSums.get(handIndex) + card.getRank());

        if (card.isAce()) {
            playerAceCounts.set(handIndex, playerAceCounts.get(handIndex) + 1);
        }
        playerHands.get(handIndex).add(card);
        reducePlayerAce(handIndex);
    }

    public boolean playerBusted(int handIndex) {
        return playerSums.get(handIndex) > 21;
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

    public void doubleDown(int handIndex) {
        if (roundOver) {
            return;
        }
        if (playerHands.get(handIndex).size() != 2) {
            return;
        } else if (playerMoney < currentBet) {
            return;
        }

        //money decreases cause it was put into bet, and bet doubles
        playerMoney -= currentBet;
        playerBets.set(handIndex, playerBets.get(handIndex) + currentBet);

        hitPlayer(handIndex);
    }

    public void split(int handIndex) {
        //need 2 cards, need to be the same rank, 4 hand limit, you gotta have enough money to split
        if (playerHands.get(handIndex).size() != 2) {
            return;
        } else if (!sameRank(playerHands.get(handIndex))) {
            return;
        } else if (playerHands.size() >= 4) {
            return;
        } else if (playerMoney < currentBet) {
            return;
        }
        playerMoney -= currentBet;
        playerBets.add(currentBet);

        //make second hand
        ArrayList<Card> newHand = new ArrayList<>();

        //move secondcard into new hand
        Card secondCard = playerHands.get(handIndex).get(1);
        playerHands.get(handIndex).remove(1);
        newHand.add(secondCard);

        //add new hand to player hands
        playerHands.add(newHand);
        //need newIndex cause the last one is linked to hand that was just split with
        int newHandIndex = playerHands.size() - 1;

        //update og hand score + ace count
        Card firstCard = playerHands.get(handIndex).get(0);

        playerSums.set(handIndex, firstCard.getRank());
        playerAceCounts.set(handIndex, 0);

        if (firstCard.isAce()) {
            playerAceCounts.set(handIndex, 1);
        }

        //update new hand score + ace count
        playerSums.add(secondCard.getRank());
        playerAceCounts.add(0);

        if (secondCard.isAce()) {
            playerAceCounts.set(newHandIndex, 1);
        }

        //deal a new card to og hand
        Card card = deck.remove(deck.size() - 1);
        playerHands.get(handIndex).add(card);
        playerSums.set(handIndex, playerSums.get(handIndex) + card.getRank());

        if (card.isAce()) {
            playerAceCounts.set(handIndex, playerAceCounts.get(handIndex) + 1);
        }
        reducePlayerAce(handIndex);

        //deal a new card to second hand
        card = deck.remove(deck.size() - 1); //dont draw the same card
        playerHands.get(newHandIndex).add(card);
        playerSums.set(newHandIndex, playerSums.get(newHandIndex) + card.getRank());

        if (card.isAce()) {
            playerAceCounts.set(newHandIndex, playerAceCounts.get(newHandIndex) + 1);
        }
        reducePlayerAce(newHandIndex);
    }

    public boolean hasBlackjack(ArrayList<Card> hand) {
        //weird edge case for dealer bc of hidden card
        //blackjack only if it's the hidden card + one face up card
        if (hand == dealerHand) {
            return hand.size() == 1 && hiddenCard.getRank() + hand.get(0).getRank() == 21;
        }

        if (hand.size() != 2) {
            return false;
        }

        //after a split, an ace + ten is just a normal 21
        if (hand != dealerHand && playerHands.size() > 1) {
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

    public String determineWinner(int handIndex) {
        if (playerBusted(handIndex)) {
            return "Bust";
        } else if (hasBlackjack(playerHands.get(handIndex)) && !hasBlackjack(dealerHand)) {
            return "You Won! Blackjack";
        } else if (hasBlackjack(dealerHand) && !hasBlackjack(playerHands.get(handIndex))) {
            return "Dealer Won! Blackjack";
        } else if (hasBlackjack(playerHands.get(handIndex)) && hasBlackjack(dealerHand)) {
            return "Push";
        } else if (dealerSum > 21) {
            return "You Won";
        } else if (playerSums.get(handIndex) > dealerSum) {
            return "You Won";
        } else if (playerSums.get(handIndex) < dealerSum) {
            return "Dealer Won";
        } else {
            return "Push";
        }
    }
    public String determineWinners() {
        if (playerHands.size() == 1) {
            return determineWinner(0);
        }

        int wins = 0;
        int losses = 0;
        int pushes = 0;

        for (int i = 0; i < playerHands.size(); i++) {
            String result = determineWinner(i);

            if (result.startsWith("You Won")) {
                wins++;
            } else if (result.startsWith("Dealer Won") || result.equals("Bust")) {
                losses++;
            } else if (result.equals("Push")) {
                pushes++;
            }
        }

        return "Wins: " + wins + " | Losses: " + losses + " | Pushes: " + pushes;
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
    //everything bet this round, including splits and doubles
    public int getTotalBet() {
        int total = 0;
        for (int bet : playerBets) {
            total += bet;
        }
        return total;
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
    public void payout(int handIndex) {
        if (!betInProgress || !roundOver) {
            return;
        }

        for (handIndex = 0; handIndex < playerHands.size(); handIndex++) {
            String result = determineWinner(handIndex);
            int handBet = playerBets.get(handIndex);

            if (result.equals("You Won! Blackjack")) {
                playerMoney += (handBet * 5 + 1) / 2;
            } else if (result.equals("You Won")) {
                playerMoney += handBet * 2;
            } else if (result.equals("Push")) {
                playerMoney += handBet;
            }
        }

        betInProgress = false;
        currentBet = 0;
    }

    public boolean sameRank(ArrayList<Card> hand) {
        if (hand.size() != 2) {
            return false;
        }

        return hand.get(0).rank.equals(hand.get(1).rank);
    }
}