package Audio;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;

public class AudioPlayer {
    private static Clip currentMusic;

    public static void playMusic(String path, float volume) {
        try {
            URL url = AudioPlayer.class.getResource("/audio/" + path);
            assert url != null;
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
            currentMusic = AudioSystem.getClip();
            currentMusic.open(audioIn);

            FloatControl gainControl = (FloatControl) currentMusic.getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(volume);

            currentMusic.loop(Clip.LOOP_CONTINUOUSLY);
            currentMusic.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    public static void stopMusic(){
        if(currentMusic != null && currentMusic.isRunning()){
            currentMusic.stop();
            currentMusic.close();
            currentMusic = null;
        }
    }

    public static void playSound(String path, float volume) {
        new Thread(() -> {
            try {
                URL url = AudioPlayer.class.getResource("/audio/" + path);
                assert url != null;
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);

                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                gainControl.setValue(volume);

                clip.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}