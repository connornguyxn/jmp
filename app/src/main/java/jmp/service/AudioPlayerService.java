package jmp.service;

import javafx.util.Duration;
import jmp.engine.EngineState;
import jmp.engine.IMediaEngine;
import jmp.engine.MediaEngineListener;
import jmp.engine.VlcMediaEngine;
import jmp.model.Song;

import java.util.function.Consumer;

public class AudioPlayerService {
    private IMediaEngine mediaEngine;
    private EngineState currentState = EngineState.IDLE;
    private double currentVolume = 0.7;
    private long lastDuration = -1;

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

    private void initEngineIfNeeded() {
        if (mediaEngine != null) return;

        mediaEngine = new VlcMediaEngine();
        mediaEngine.setVolume((int) Math.round(currentVolume * 100));

        mediaEngine.addListener(new MediaEngineListener() {
            @Override
            public void onTimeChanged(long currentTime, long totalTime) {
                if (totalTime > 0 && totalTime != lastDuration) {
                    lastDuration = totalTime;
                    if (onDurationReady != null) {
                        onDurationReady.accept(Duration.millis(totalTime));
                    }
                }
                if (onTimeChanged != null) {
                    onTimeChanged.accept(Duration.millis(currentTime));
                }
            }

            @Override
            public void onStateChanged(EngineState state) {
                currentState = state;
            }

            @Override
            public void onMediaFinished() {
                currentState = EngineState.STOPPED;
                if (onEndOfMedia != null) {
                    onEndOfMedia.run();
                }
            }

            @Override
            public void onError(String errorMessage) {
                currentState = EngineState.ERROR;
                System.err.println("[AudioPlayerService] " + errorMessage);
            }
        });
    }

    public void loadAndPlay(Song song) {
        if (song == null) return;
        initEngineIfNeeded();
        lastDuration = -1;
        mediaEngine.load(song.getFilePath());
        mediaEngine.setVolume((int) Math.round(currentVolume * 100));
    }

    public void play() {
        if (mediaEngine != null) {
            mediaEngine.play();
        }
    }

    public void pause() {
        if (mediaEngine != null) {
            mediaEngine.pause();
        }
    }

    public boolean isPlaying() {
        return mediaEngine != null && currentState == EngineState.PLAYING;
    }

    public void seek(Duration duration) {
        if (mediaEngine != null && duration != null) {
            mediaEngine.seek((long) duration.toMillis());
        }
    }

    public void setVolume(double volume) {
        this.currentVolume = Math.max(0.0, Math.min(1.0, volume));
        if (mediaEngine != null) {
            mediaEngine.setVolume((int) Math.round(this.currentVolume * 100));
        }
    }

    public void dispose() {
        if (mediaEngine != null) {
            mediaEngine.stop();
            mediaEngine.release();
            mediaEngine = null;
        }
        currentState = EngineState.STOPPED;
        lastDuration = -1;
    }
}

