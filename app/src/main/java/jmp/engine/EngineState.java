package jmp.engine;

public enum EngineState {
    IDLE("Chờ phát"),
    PLAYING("Đang phát"),
    PAUSED("Tạm dừng"),
    STOPPED("Dừng phát"),
    ERROR("Lỗi");

    private final String description;

    EngineState(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
// Trạng thái 
