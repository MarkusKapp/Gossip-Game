package ee.taltech.examplegame.server.game.object;

import ee.taltech.examplegame.server.game.GameInstance;
import ee.taltech.examplegame.server.listener.PlayerShootingListener;
import lombok.Getter;
import lombok.Setter;
import message.dto.MonsterState;

import static constant.Constants.*;

@Getter
@Setter
public class Monster {

    private float x = 200;
    private float y = 200;
    private int lives = MONSTER_LIVES_COUNT;

    public Monster() {
    }

    public MonsterState getState() {
        MonsterState monsterState = new MonsterState();
        monsterState.setX(x);
        monsterState.setY(y);
        monsterState.setLives(lives);
        return monsterState;
    }

    public void decreaseLives() {
        if (lives > 0) {
            setLives(getLives() - 1);
        }
    }
}
