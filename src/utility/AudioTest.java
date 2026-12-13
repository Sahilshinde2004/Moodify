
package utility;

import java.io.File;
import javax.sound.sampled.*;

public class AudioTest {

    public static void main(String[] args) {

        try {

            File file = new File("music/test.wav");

            System.out.println("File path: " + file.getAbsolutePath());
            System.out.println("File exists: " + file.exists());

            AudioInputStream stream =
                AudioSystem.getAudioInputStream(file);

            System.out.println("Audio format: " + stream.getFormat());

            Clip clip = AudioSystem.getClip();

            System.out.println("Audio device found!");

            clip.open(stream);

            System.out.println("Playing audio now...");

            clip.start();

            Thread.sleep(6000);

            clip.stop();
            clip.close();
            stream.close();

            System.out.println("Test completed!");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
