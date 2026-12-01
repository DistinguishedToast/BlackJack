
# Blackjack: $5K to $100K Challenge

A Java Blackjack game where players start with $5,000 in chips and attempt to reach $100,000 using strategy, betting, and card counting.

## The Problem

Blackjack combines luck, probability, and decision-making. I wanted to create a Blackjack game that would help me practice card counting. This project provides a challenge where players can test their Blackjack knowledge, manage their chips, and progress toward a $100,000 goal.

## How It Works

Players start with $5,000 in chips and attempt to reach $100,000 by playing Blackjack. Before each round, there is a betting phase which includes setting bets by clicking on chips, click on the clear button if you set it to more than you want, then hit deal when you are good with that bet. This moves the player onto the playing phase players choose whether they want to hit, stand, double, or split. 

Other features include:
- A six-deck card shoe with automatic reshuffling
- A Hi-Lo card-counting system
- A betting and chip management system: interactive chips to place bets and buttons for deal, an updating label for bet size, clear (reset bet), hit, stand, double, split
- A win screen
- GUI elements: all the buttons you can click for betting/chip system, a running count, a true count, background elements, cards, updating balance, popups for win/lose hand(s) 
- Card and chip animations

## Notes about Game
### Double and Split Buttons
Double will only appear if you have enough money, same goes for split. Another condition on split is that it will only appear when you have 2 of the same rank. (I know that some casinos make it, so you can split with 10s regardless of what the card actually is as long as the card's value equals 10. I did not implement that way on purpose.)
### Deal Button
You cannot start a hand of blackjack if you do not have a bet placed (appears as if the deal button won't work). This is an intended feature!!! I did not believe that this would be an issue because it is common sense, but when I let my friends playtest my game over half of them tried clicking the deal button without placing a bet. (Probably because they barely know how to play the game to start with ._.)

### System Diagram

![Blackjack System Diagram](BlackJack%20(2).drawio)

## Tech Stack

- **Language:** Java
- **GUI:** Java Swing
- **Graphics:** Java AWT and Graphics2D
- **Libraries:** Java standard libraries, including `ArrayList` and `Collections`
- **Development Environment:** IntelliJ IDEA
- **Version Control:** Git and GitHub

No external APIs or paid libraries are required.

### Requirements

- Java Development Kit (JDK)
- IntelliJ IDEA or another Java IDE
- Git

### Installation/Set Up

Run this in your Ubuntu terminal

```bash
git clone https://github.com/DistinguishedToast/BlackJack
cd Blackjack
cd src
java main.java
```


## Usage

Once implemented, the game will follow this general process:

1. Launch the application
3. You are in the betting phase now and you start with $5,000 in chips
4. Place a bet by clicking on the chips
5. When ready to start playing phase click deal button
6. Play Blackjack (hit, stand, split, double) (Use card-count reveals if you want)
8. Continue playing until reaching $100,000 or losing all chips

## Roadmap

- [x] Create the card and deck classes
- [x] Implement core Blackjack gameplay
- [x] Add player and dealer actions
- [x] Implement betting and chip management
- [ ] Add difficulty settings
- [x] Implement the Hi-Lo card-counting system
- [ ] Implement strategy recommendations
- [x] Create the Java Swing graphical interface
- [ ] Add card-count audits
- [x] Create the end-of-run popup
- [ ] Add a line graph for chip balance history
- [x] Test and polish the complete game

## Future Feature
- a start screen w/ a button for rules
- a difficulty selecion
- a player hint button that also explains why this is the statistically best move you can make 
- game sounds
- a statistic screen with a graph that tracks your bets
- an updated win/lose/push popup for hands
- updated true count and running count buttons 

## Author

James Monroe

[GitHub](https://github.com/DistinguishedToast)
