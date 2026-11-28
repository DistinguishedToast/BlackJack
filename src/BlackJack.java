import java.util.*;
import java.awt.*;
import java.awt.event.*;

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


    BlackJack() {
        startGame();
    }

    public void startGame() {
        //initalize deck
        buildDeck();
        shuffleDeck();
        setCutCard();
        startRound();
    }

    public void startRound() {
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

        IO.println("Dealer:");
        IO.println(hiddenCard);
        IO.println(dealerHand);
        IO.println(dealerSum);
        IO.println(dealerAceCount);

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

        IO.println("Player:");
        IO.println(playerHand);
        IO.println(playerSum);
        IO.println(playerAceCount);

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

        IO.println("Built Deck");
        IO.println(deck);

    }

    public void setCutCard() {
        cutCardPosition = random.nextInt(14) + 39;
        //so shoe reshuffles when .75-1 deck left
    }

    public void shuffleDeck() {
        Collections.shuffle(deck, random); //thank you built in java

        IO.println("Shuffled");
        IO.println(deck);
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

    public String determineWinner() {
        if (playerBusted()) {
            return "Bust";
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



}
