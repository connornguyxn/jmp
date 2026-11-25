package jmp.engine;

public interface IMediaEngine {
    // Điều khiển phát media
    void load(String mediaPath);
    void play();
    void pause();
    void stop();
    void seek(long position);
    // Âm lượng
    void setVolume(int volume);//âm 0-100
    int getVolume();
    void mute(boolean mute);//bật tắt âm thanh
    boolean isMuted();
    // Trạng thái
    long getCurrentTime();//thời gian hiện tại
    long getDuration();//thời gian tổng
    // Tích hợp UI 
    java.awt.Component getVideoSurface();//thành phần bề mặt video
    void addListener(MediaEngineListener listener);
    void removeListener(MediaEngineListener listener);
    // Giải phóng bộ nhớ
    void release();
}
