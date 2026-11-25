package jmp.engine;

public interface MediaEngineListener {
    void onTimeChanged(long currentTime, long totalTime);
    void onStateChanged(EngineState state);
    void onMediaFinished();
    void onError(String errorMessage);
}
