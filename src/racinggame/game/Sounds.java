package racinggame.game;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class Sounds {

    private static final String[] ENGINE_FILES = {"engine_low.wav", "engine_mid.wav", "engine_high.wav"};
    private static final double ENGINE_VOLUME = 0.2;

    private static Map<String, AudioClip> clips = new HashMap<>();
    private static MediaPlayer music;
    private static MediaPlayer[][] engines = new MediaPlayer[2][3];   
    private static boolean muted = false;

    private static String path(String file) {
        return Sounds.class.getResource("/racinggame/sounds/" + file).toExternalForm();
    }
    public static void play(String file) {
        if (muted) {
            return;
        }
        try {
            AudioClip clip = clips.get(file);
            if (clip == null) {
                clip = new AudioClip(path(file));
                clips.put(file, clip);
            }
            clip.play();
        } catch (Exception e) {
            System.out.println("Cannot play " + file);
        }
    }

    public static void playMusic(String file, double volume) {
        stopMusic();
        try {
            music = new MediaPlayer(new Media(path(file)));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(volume);
            music.setMute(muted);
            music.play();
        } catch (Exception e) {
            System.out.println("Cannot play " + file);
        }
    }

    public static void stopMusic() {
        if (music != null) {
            music.stop();
            music.dispose();
            music = null;
        }
    }

    public static void startEngines() {
        stopEngines();
        try {
            for (int car = 0; car < 2; car++) {
                for (int i = 0; i < 3; i++) {
                    MediaPlayer p = new MediaPlayer(new Media(path(ENGINE_FILES[i])));
                    p.setCycleCount(MediaPlayer.INDEFINITE);
                    p.setVolume(0);
                    p.setBalance(car == 0 ? -0.6 : 0.6);   // player 1 on the left, player 2 on the right
                    p.setMute(muted);
                    p.play();
                    engines[car][i] = p;
                }
            }
        } catch (Exception e) {
            System.out.println("Cannot play the engine sounds");
        }
    }

    
    public static void updateEngine(int car, double speedRatio) {
        if (engines[car][0] == null) {
            return;
        }
        double r = Math.min(speedRatio, 1.3);
        double low = Math.max(0, 1 - r * 2.5);
        double mid = Math.max(0, 1 - Math.abs(r - 0.55) * 2.2);
        double high = Math.min(1, Math.max(0, (r - 0.45) * 1.6));
        engines[car][0].setVolume(low * ENGINE_VOLUME);
        engines[car][1].setVolume(mid * ENGINE_VOLUME);
        engines[car][2].setVolume(high * ENGINE_VOLUME);
    }

    public static void stopEngines() {
        for (int car = 0; car < 2; car++) {
            for (int i = 0; i < 3; i++) {
                if (engines[car][i] != null) {
                    engines[car][i].stop();
                    engines[car][i].dispose();
                    engines[car][i] = null;
                }
            }
        }
    }

    
    public static void toggleMute() {
        muted = !muted;
        if (music != null) {
            music.setMute(muted);
        }
        for (int car = 0; car < 2; car++) {
            for (int i = 0; i < 3; i++) {
                if (engines[car][i] != null) {
                    engines[car][i].setMute(muted);
                }
            }
        }
    }
}