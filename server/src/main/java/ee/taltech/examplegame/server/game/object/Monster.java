package ee.taltech.examplegame.server.game.object;

import ee.taltech.examplegame.server.game.GameInstance;
import ee.taltech.examplegame.server.listener.PlayerShootingListener;
import lombok.Getter;
import lombok.Setter;
import message.dto.MonsterState;

import java.util.Random;

import static constant.Constants.*;

@Getter
@Setter
public class Monster {

    private float x = 100;
    private float y = 100;
    private int lives = MONSTER_LIVES_COUNT;

    public Monster() {
    }


    public void move() {
        Random random = new Random();
        x = random.nextFloat(0, 300);
        y = random.nextFloat(0, 300);
    }

    /**
     * Follows player to greater lengths.
     */
    public void follow(Player player1, Player player2) {
        float player1x = player1.getX() - 5;
        float player2x = player2.getX() - 5;
        float player1y = player1.getY() + 5;
        float player2y = player2.getY() + 5;
        float difference = 10;

        float distanceToPlayer1 = (float) Math.sqrt(
            (player1x - this.x) * (player1x - this.x) +
                (player1y - this.y) * (player1y - this.y)
        );

        float distanceToPlayer2 = (float) Math.sqrt(
            (player2x - this.x) * (player2x - this.x) +
                (player2y - this.y) * (player2y - this.y)
        );

        if (distanceToPlayer1 < distanceToPlayer2) {
            if (player1x + difference > this.x || this.x > player1x + difference) {
                if (player1x > this.x) {
                    this.x += 0.2f;
                } else {
                    this.x -= 0.2f;
                }
            }
            if (player1y + difference > this.x || this.x > player1y + difference) {
                if (player1y > this.y) {
                    this.y += 0.2f;
                } else {
                    this.y -= 0.2f;
                }
            }
            System.out.println(1);
        } else {
            if (player2x + difference > this.x || this.x > player2x + difference) {
                if (player1x > this.x) {
                    this.x += 0.2f;
                } else {
                    this.x -= 0.2f;
                }
            }
            if (player2y + difference > this.x || this.x > player2y + difference) {
                if (player1y > this.y) {
                    this.y += 0.2f;
                } else {
                    this.y -= 0.2f;
                }
            }
        }
        System.out.println(2);
    }


    public void decreaseLives() {
        if (lives > 0) {
            lives--;
        }
    }

    /**
     * Returns the current state of the monster, consisting of their position and remaining lives.
     */
    public MonsterState getState() {
        MonsterState monsterState = new MonsterState();
        monsterState.setX(x);
        monsterState.setY(y);
        monsterState.setLives(lives);
        return monsterState;
    }
}
