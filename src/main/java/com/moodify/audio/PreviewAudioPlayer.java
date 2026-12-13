package com.moodify.audio;

import com.moodify.model.Song;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public final class PreviewAudioPlayer {
    private static final Map<Integer, String> DEMO_TRACKS = Map.of(
            1, "love_you_zindagi.wav",
            2, "uptown_funk.wav",
            3, "agar_tum_saath_ho.wav",
            4, "someone_like_you.wav",
            5, "photograph.wav",
            6, "perfect.wav",
            7, "believer.wav",
            8, "zinda.wav",
            9, "raataan_lambiyan.wav",
            10, "perfect_duet.wav");

    private Clip clip;

    public synchronized void play(Song song)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        stop();
        String fileName = DEMO_TRACKS.get(song.id());
        if (fileName == null) {
            throw new IOException("No bundled audio preview is available for this song.");
        }

        InputStream resource = PreviewAudioPlayer.class.getResourceAsStream("/music/" + fileName);
        if (resource == null) {
            throw new IOException("Bundled audio file is missing: " + fileName);
        }

        try (InputStream input = resource;
             AudioInputStream audio = AudioSystem.getAudioInputStream(input)) {
            Clip newClip = AudioSystem.getClip();
            try {
                newClip.open(audio);
            } catch (IOException | LineUnavailableException exception) {
                newClip.close();
                throw exception;
            }
            clip = newClip;
            clip.start();
        }
    }

    public synchronized void stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }
}
