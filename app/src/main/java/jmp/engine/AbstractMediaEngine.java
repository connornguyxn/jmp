package jmp.engine;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class AbstractMediaEngine implements IMediaEngine {
    protected final List<MediaEngineListener> listeners = new CopyOnWriteArrayList<>();
    // danh sach các listener để tránh lỗi ConcurrentModificationException khi thêm hoặc xóa listener trong quá trình phát media
    private EngineState state = EngineState.IDLE;
    // trạng thái hiện tại của media engine
    private int volume = 50;
    // mức âm lượng hiện tại (0-100)
    private boolean muted = false;
    // trạng thái tắt tiếng hiện tại

    // ** QUẢN LÝ LISTENER **
    public void addListener(MediaEngineListener listener) {
        if (listener!=null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    // thêm listener vào danh sách các listener
    public void removeListener(MediaEngineListener listener) {
        listeners.remove(listener);
    }
    // xóa listener khỏi danh sách các listener 

    // ** QUẢN LÝ TRẠNG THÁI **
    @Override 
    public int getVolume() {
        return volume;
    }
    // lấy mức âm lượng hiện tại
    @Override 
    public void setVolume(int volume) {
        this.volume = Math.max(0, Math.min(volume, 100));
    }
    // đặt mức âm lượng hiện tại
    @Override 
    public boolean isMuted() {
        return muted;
    }
    // kiểm tra trạng thái tắt tiếng hiện tại
    @Override 
    public void mute(boolean mute) {
        this.muted = mute;
    }
    // đặt trạng thái tắt tiếng hiện tại
    public EngineState getState() {
        return state;
    }
    // lấy trạng thái hiện tại của media engine
    protected void setState(EngineState newState) {
        this.state = newState;
        notifyStateChanged(newState);
    }

    // ** THÔNG BÁO SỰ KIỆN **
    protected void notifyTimeChanged(long currentTime, long totalTime) {
        for (MediaEngineListener listener : listeners) {
            try {
                listener.onTimeChanged(currentTime, totalTime);
            } catch (Exception e) {
                System.err.println("Error occurred while notifying time change: " + e.getMessage());
            }
        }
    }
    protected void notifyStateChanged(EngineState newState) {
        for (MediaEngineListener listener : listeners) {
            try {
                listener.onStateChanged(newState);
            } catch (Exception e) {
                System.err.println("Error occurred while notifying state change: " + e.getMessage());
            }
        }
    }
    protected void notifyErrorOccurred(String errorMessage) {
        for (MediaEngineListener listener : listeners) {
            try {
                listener.onError(errorMessage);
            } catch (Exception e) {
                System.err.println("Error occurred while notifying error: " + e.getMessage());
            }
        }
    }
    protected void notifyMediaFinished() {
        for (MediaEngineListener listener : listeners) {
            try {
                listener.onMediaFinished();
            } catch (Exception e) {
                System.err.println("Error occurred while notifying media finished: " + e.getMessage());
            }
        }
    }
}

