package jmp.model;

public class PlaybackSettings {
    public enum RepeatMode {
        OFF,         // Hết danh sách thì dừng
        REPEAT_ALL,  // Lặp lại toàn bộ queue
        REPEAT_ONE   // Lặp lại duy nhất bài hiện tại
    }
    private boolean shuffle;
    private RepeatMode repeatMode;
    
    public PlaybackSettings() {
        this.shuffle = false;
        this.repeatMode = RepeatMode.OFF;
    }
    
    public boolean isShuffle() {
        return shuffle;
    }
    
    public void setShuffle(boolean shuffle) {
        this.shuffle = shuffle;
    }
    
    public RepeatMode getRepeatMode() {
        return repeatMode;
    }
    
    public void setRepeatMode(RepeatMode repeatMode) {
        this.repeatMode = (repeatMode != null) ? repeatMode : RepeatMode.OFF;
    }
    
    // Chuyển vòng nhanh chế độ repeat: OFF -> REPEAT_ALL -> REPEAT_ONE -> OFF
    public RepeatMode cycleRepeatMode() {
        this.repeatMode = switch (this.repeatMode) {
            case OFF -> RepeatMode.REPEAT_ALL;
            case REPEAT_ALL -> RepeatMode.REPEAT_ONE;
            case REPEAT_ONE -> RepeatMode.OFF;
        };
        return this.repeatMode;
    }
}