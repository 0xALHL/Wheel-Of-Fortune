package org.wheeloffortune.backend.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class GamePenaltyTest {

    @Test
    void losingTurnAdvancesPlayerWithoutChangingRoundEarnings() {
        Player playerOne = new Player("Alex", "One");
        Player playerTwo = new Player("Sam", "Two");
        Player playerThree = new Player("Lee", "Three");
        playerOne.updateRoundEarnings(900);
        playerTwo.updateRoundEarnings(450);

        Game game = new Game();
        game.startGame(
                playerOne,
                playerTwo,
                playerThree,
                new Puzzle("WHEEL OF FORTUNE", "PHRASE"));

        game.loseCurrentTurn();

        assertSame(playerTwo, game.getCurrentPlayer());
        assertEquals(900, playerOne.getRoundEarnings());
        assertEquals(450, playerTwo.getRoundEarnings());

        game.loseCurrentTurn();
        game.loseCurrentTurn();

        assertSame(playerOne, game.getCurrentPlayer());
        assertEquals(900, playerOne.getRoundEarnings());
    }
}
