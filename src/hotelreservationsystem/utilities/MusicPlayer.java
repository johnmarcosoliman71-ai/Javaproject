package hotelreservationsystem.utilities;

import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class MusicPlayer {

    private static final String MUSIC_FILE = "music.wav";  
    private static Clip clip;

   
    public static void play() {
        stop();
        File f = new File(MUSIC_FILE);
        if (!f.exists()) {
            System.out.println("Music file not found: " + f.getAbsolutePath());
            return;
        }

        new Thread(() -> {   
            try (AudioInputStream in = AudioSystem.getAudioInputStream(f)) {
                Clip c = AudioSystem.getClip();
                c.open(in);
                c.start();
                clip = c;
            } catch (Exception ex) {
                System.out.println("Could not play music: " + ex.getMessage());
            }
        }).start();
    }

    public static void stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }
}