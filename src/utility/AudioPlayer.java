
package utility;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class AudioPlayer {

    private Clip clip;

    // Play audio
    public void playAudio(String filePath)
            throws UnsupportedAudioFileException,
                   IOException,
                   LineUnavailableException {

        stopAudio();

        File audioFile = new File(filePath);

        AudioInputStream audioStream =
            AudioSystem.getAudioInputStream(audioFile);

        try {
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();

        } finally {
            audioStream.close();
        }
    }

    // Stop audio
    public void stopAudio() {

        if (clip != null) {

            clip.stop();
            clip.close();
            clip = null;
        }
    }

    // Check playback status
    public boolean isPlaying() {

        return clip != null && clip.isRunning();
    }

    // Get current song position in seconds
    public double getCurrentPosition() {

        if (clip != null) {
            return clip.getMicrosecondPosition() / 1000000.0;
        }

        return 0;
    }

    // Get total audio duration in seconds
    public double getDuration() {

        if (clip != null) {
            return clip.getMicrosecondLength() / 1000000.0;
        }

        return 0;
    }
}
