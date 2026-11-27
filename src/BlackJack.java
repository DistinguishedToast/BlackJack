import java.util.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

public class BlackJack {
    private class Card {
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
    }

    ArrayList<Card> deck;
    Random random = new Random();
    //random object kinda like a world seed
    //don't know if ill use that knowledge, but we'll see

    BlackJack() {
        startGame();
    }

    public void startGame() {
        buildDeck();
        shuffleDeck();
    }

    public void buildDeck() {
        deck = new ArrayList<Card>();
        String[] rank = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
        String[] suit = {"C", "D", "H", "S"};

        //later
        int shoeSize = 1; //change later to make counting cards harder :)

        for (int d = 0; d < shoeSize; d++) {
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

    public void shuffleDeck() {
        Collections.shuffle(deck, random);

        IO.println("Shuffled");
        IO.println(deck);
    }

}
