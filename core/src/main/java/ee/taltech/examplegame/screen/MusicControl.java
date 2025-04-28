package ee.taltech.examplegame.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.audio.Music;


public class MusicControl {
    Music backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("tacatá-official-video.mp3"));


    public void playMusic(Music music) {
        music.play();
    }



    public float getMusicVolume(Music music) {
        return music.getVolume();
    }

    public void playSound(Sound sound, float volume) {
        sound.play(volume);
    }


    public void disposeMusic(Music music) {
        music.dispose();
    }


    public void disposeSound(Sound sound) {
        sound.dispose();
    }


    public void increaseMusicVolume(Music music, float volume) {
        float lastVolume = this.getMusicVolume(music);
        music.setVolume(lastVolume + volume);
    }


    public void decreaseMusicVolume(Music music, float volume) {
        float lastVolume = this.getMusicVolume(music);
        if (lastVolume > volume) {
            music.setVolume(lastVolume - volume);
        } else {
            music.setVolume(0f);
        }

    }


    public void stopMusic(Music music) {
        music.stop();
    }


    public void setMusicVolume(Music music, float volume) {
        music.setVolume(volume);
    }


    public void setSoundVolume(Sound sound, float volume, long l) {
        sound.setVolume(l, volume);
    }


    public void setMusicLooping(Music music, boolean looping) {
        music.setLooping(looping);
    }
}
