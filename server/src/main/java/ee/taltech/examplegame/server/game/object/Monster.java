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

    private float x = 100f;
    private float y = 100f;
    private int lives = MONSTER_LIVES_COUNT;

    public Monster() {
    }


    public void move() {
        Random random = new Random();
        x += 100;
        y += 200;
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
