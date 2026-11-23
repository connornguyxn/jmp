//AudioPlayerService
package jmp.service;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import jmp.model.Song;

import java.util.function.Consumer;

public class AudioPlayerService {
    private MediaPlayer mediaPlayer;
    private double currentVolume = 0.7;

    private Runnable onEndOfMedia;
    private Consumer<Duration> onTimeChanged;
    private Consumer<Duration> onDurationReady;

    public void setOnEndOfMedia(Runnable onEndOfMedia) {
        this.onEndOfMedia = onEndOfMedia;
    }

    public void setOnTimeChanged(Consumer<Duration> onTimeChanged) {
        this.onTimeChanged = onTimeChanged;
    }

    public void setOnDurationReady(Consumer<Duration> onDurationReady) {
        this.onDurationReady = onDurationReady;
    }


    public void loadAndPlay(Song song) {
        if (song == null) return;
        dispose();

        Media media = new Media(song.getMediaUri());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setVolume(currentVolume);

        mediaPlayer.setOnReady(() -> {
            if (onDurationReady != null) {
                onDurationReady.accept(media.getDuration());
            }
            mediaPlayer.play();
        });

        mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (onTimeChanged != null) {
                onTimeChanged.accept(newTime);
            }
        });

        mediaPlayer.setOnEndOfMedia(() -> {
            if (onEndOfMedia != null) {
                onEndOfMedia.run();
            }
        });
    }

    public void play() {
        if (mediaPlayer != null) mediaPlayer.play();
    }

    public void pause() {
        if (mediaPlayer != null) mediaPlayer.pause();
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }

    public void seek(Duration duration) {
        if (mediaPlayer != null && duration != null) {
            mediaPlayer.seek(duration);
        }
    }

    public void setVolume(double volume) {
        this.currentVolume = Math.max(0.0, Math.min(1.0, volume));
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(this.currentVolume);
        }
    }

    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }
}

