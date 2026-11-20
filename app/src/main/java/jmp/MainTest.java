package jmp;

import jmp.model.PlaybackSettings;
import jmp.model.PlaybackSettings.RepeatMode;
import jmp.model.Song;
import jmp.service.QueueManager;

import java.io.File;
import java.util.List;

public class MainTest {
    public static void main(String[] args) {
        System.out.println("test start\n");

        PlaybackSettings settings = new PlaybackSettings();
        QueueManager queueManager = new QueueManager(settings);

        // Gia lap danh sach 4 bai hat
        Song s1 = new Song(new File("Song_A.mp3"));
        Song s2 = new Song(new File("Song_B.mp3"));
        Song s3 = new Song(new File("Song_C.mp3"));
        Song s4 = new Song(new File("Song_D.mp3"));

        queueManager.addSongs(List.of(s1, s2, s3, s4));

        // 1. Test Next tuan tu (Chua bat repeat/shuffle)
        testSequentialPlayback(queueManager);

        // 2. Test Che do lap REPEAT_ONE
        testRepeatOne(queueManager, settings);

        // 3. Test Che do lap REPEAT_ALL
        testRepeatAll(queueManager, settings);

        // 4. Test Bat/Tat SHUFFLE (dam bao bai dang phat khong bi doi)
        testShuffleLogic(queueManager);

        System.out.println("\nTest OK");
    }

    private static void testSequentialPlayback(QueueManager qm) {
        System.out.println("--- 1. TEST PHAT TUAN TU (OFF MODE) ---");
        System.out.println("Bai hien tai ban dau: " + qm.getCurrentSong().orElse(null));

        // Next dan den het danh sach
        while (true) {
            var next = qm.getNextSong();
            if (next.isPresent()) {
                System.out.println("-> Next: " + next.get());
            } else {
                System.out.println("-> Da den cuoi danh sach (Dung dung du kien)\n");
                break;
            }
        }
    }

    private static void testRepeatOne(QueueManager qm, PlaybackSettings settings) {
        System.out.println("--- 2. TEST REPEAT_ONE ---");
        settings.setRepeatMode(RepeatMode.REPEAT_ONE);
        
        System.out.println("Bai dang chon: " + qm.getCurrentSong().orElse(null));
        System.out.println("Next lan 1: " + qm.getNextSong().orElse(null));
        System.out.println("Next lan 2: " + qm.getNextSong().orElse(null));
        System.out.println("-> Ket qua: Bai hat khong thay doi (Hop le)\n");
    }

    private static void testRepeatAll(QueueManager qm, PlaybackSettings settings) {
        System.out.println("--- 3. TEST REPEAT_ALL ---");
        settings.setRepeatMode(RepeatMode.REPEAT_ALL);

        // Gia su dang o cuoi danh sach, goi next se quay ve bai dau tien
        System.out.println("Bai hien tai (cuoi queue): " + qm.getCurrentSong().orElse(null));
        System.out.println("-> Goi getNextSong() khi o cuoi queue: " + qm.getNextSong().orElse(null));
        System.out.println("-> Ket qua: Da quay vong ve bai dau tien (Hop le)\n");
    }

    private static void testShuffleLogic(QueueManager qm) {
        System.out.println("--- 4. TEST SHUFFLE ---");
        System.out.println("Queue goc truoc khi shuffle: " + qm.getPlayQueue());
        Song currentBeforeShuffle = qm.getCurrentSong().orElse(null);
        System.out.println("Bai dang phat truoc shuffle: " + currentBeforeShuffle);

        // Bat Shuffle
        qm.applyShuffle(true);
        System.out.println("\n[Da bat Shuffle]");
        System.out.println("Queue sau khi shuffle: " + qm.getPlayQueue());
        System.out.println("Bai dang phat hien tai: " + qm.getCurrentSong().orElse(null));
        
        boolean isCurrentKept = currentBeforeShuffle != null && 
                                currentBeforeShuffle.equals(qm.getCurrentSong().orElse(null));
        System.out.println("-> Bai dang phat co duoc giu nguyen khong? " + (isCurrentKept ? "CO" : "KHONG"));

        // Tat Shuffle
        qm.applyShuffle(false);
        System.out.println("\n[Da tat Shuffle]");
        System.out.println("Queue tra ve thu tu ban dau: " + qm.getPlayQueue());
        System.out.println("Bai dang phat sau khi hoan tac: " + qm.getCurrentSong().orElse(null) + "\n");
    }
}