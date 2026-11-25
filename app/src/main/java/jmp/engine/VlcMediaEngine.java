package jmp.engine;

import uk.co.caprica.vlcj.factory.MediaPlayerFactory;
import uk.co.caprica.vlcj.player.base.MediaPlayer;
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter;
import java.awt.Component;

public class VlcMediaEngine extends AbstractMediaEngine {
    private final MediaPlayerFactory factory;
    private final MediaPlayer mediaPlayer;


    public VlcMediaEngine() {
        // Đảm bảo thư viện gốc được khởi tạo trước
        VlcInitializer.init();
        this.factory = new MediaPlayerFactory();
        this.mediaPlayer = factory.mediaPlayers().newMediaPlayer();

        // Đăng ký các sự kiện của MediaPlayer để thông báo cho các listener
        this.mediaPlayer.events().addMediaPlayerEventListener(new MediaPlayerEventAdapter(){
            @Override 
            public void playing(MediaPlayer mp) {
                setState(EngineState.PLAYING);
            }

            @Override 
            public void paused(MediaPlayer mp) {
                setState(EngineState.PAUSED);
            }

            @Override
            public void finished(MediaPlayer mp) {
                notifyMediaFinished();
            }

            @Override
            public void error(MediaPlayer mp) {
                notifyErrorOccurred("Lỗi phát media với VLC.");
            }

            @Override
            public void timeChanged(MediaPlayer mp, long newTime) {
                long totalTime = mp.media().info().duration();
                notifyTimeChanged(newTime, totalTime);
            }
        });
    }

    @Override 
    public void load(String filePath) {
        if(filePath != null && !filePath.isBlank()) {
            mediaPlayer.media().play(filePath);
        }
    }

    @Override 
    public void play() {
        mediaPlayer.controls().play();
    }

    @Override 
    public void pause() {
        mediaPlayer.controls().pause();
    }

    @Override 
    public void stop() {
        mediaPlayer.controls().stop();
    }

    @Override 
    public void seek(long position) {
        mediaPlayer.controls().setTime(position);
    }

    @Override
    public void setVolume(int volume) {
        super.setVolume(volume);
        mediaPlayer.audio().setVolume(getVolume());
    }

    @Override
    public void mute(boolean mute) {
        super.mute(mute);
        mediaPlayer.audio().setMute(mute);
    }

    @Override
    public long getCurrentTime() {
        return mediaPlayer.status().time();
    }

    @Override
    public long getDuration() {
        return mediaPlayer.media().info().duration();
    }

    @Override
    public Component getVideoSurface() {
        return null;
    } 

    @Override 
    public void release() {
        mediaPlayer.release();
        factory.release();
    }
}
