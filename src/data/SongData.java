
package data;

import java.util.ArrayList;
import java.util.List;

import model.Song;

public class SongData {

    public static List<Song> getSongs() {

        List<Song> songs = new ArrayList<>();

        // HAPPY SONGS
        songs.add(new Song("Ilahi", "Arijit Singh",
                "HAPPY", "Bollywood", 230));

        songs.add(new Song("Love You Zindagi", "Jasleen Royal",
                "HAPPY", "Bollywood", 190));

        songs.add(new Song("Uptown Funk", "Bruno Mars",
                "HAPPY", "Pop", 270));

        // SAD SONGS
        songs.add(new Song("Channa Mereya", "Arijit Singh",
                "SAD", "Bollywood", 290));

        songs.add(new Song("Agar Tum Saath Ho", "Alka Yagnik",
                "SAD", "Bollywood", 340));

        songs.add(new Song("Someone Like You", "Adele",
                "SAD", "Pop", 285));

        // ENERGETIC SONGS
        songs.add(new Song("Zinda", "Siddharth Mahadevan",
                "ENERGETIC", "Bollywood", 240));

        songs.add(new Song("Believer", "Imagine Dragons",
                "ENERGETIC", "Rock", 204));

        songs.add(new Song("Hall of Fame", "The Script",
                "ENERGETIC", "Pop Rock", 202));

        // CALM SONGS
        songs.add(new Song("Kun Faya Kun", "A.R. Rahman",
                "CALM", "Bollywood", 470));

        songs.add(new Song("Perfect", "Ed Sheeran",
                "CALM", "Pop", 263));

        songs.add(new Song("Photograph", "Ed Sheeran",
                "CALM", "Pop", 258));

        // ROMANTIC SONGS
        songs.add(new Song("Tum Hi Ho", "Arijit Singh",
                "ROMANTIC", "Bollywood", 262));

        songs.add(new Song("Raataan Lambiyan", "Jubin Nautiyal",
                "ROMANTIC", "Bollywood", 230));

        songs.add(new Song("Perfect Duet", "Ed Sheeran",
                "ROMANTIC", "Pop", 260));

        return songs;
    }
}
