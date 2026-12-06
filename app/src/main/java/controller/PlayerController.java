package jmp.controller;

//
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.ByteArrayInputStream;
import java.util.prefs.Preferences;
//

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import jmp.model.PlaybackSettings;
import jmp.model.PlaybackSettings.RepeatMode;
import jmp.model.Song;
import jmp.service.AudioPlayerService;
import jmp.service.QueueManager;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class PlayerController {
    //
    private static final String PREF_LAST_DIR = "last_media_dir";
    private final Preferences prefs = Preferences.userNodeForPackage(PlayerController.class);

    private File getLastDirectory() {
        String path = prefs.get(PREF_LAST_DIR, null);
        if (path != null) {
            File dir = new File(path);
            if (dir.exists() && dir.isDirectory()) {
                return dir;
            }
        }
        return null;
    }

    private void saveLastDirectory(File dir) {
        if (dir != null && dir.exists() && dir.isDirectory()) {
            prefs.put(PREF_LAST_DIR, dir.getAbsolutePath());
        }
    }
    //

    @FXML private ListView<Song> queueListView;
    @FXML private Label queueCountLabel;
    @FXML private Label audioTitleLabel;
    @FXML private Label audioSubtitleLabel;
    @FXML private Label nowPlayingLabel;
    @FXML private Label currentTimeLabel;
    @FXML private Label totalTimeLabel;
    @FXML private Slider seekBar;
    @FXML private Slider volumeSlider;
    @FXML private Button playPauseButton;
    @FXML private ToggleButton shuffleToggleButton;
    @FXML private Button repeatButton;
    @FXML private Button fullscreenButton;
    //
    @FXML private ImageView albumArtImageView;
    @FXML private Label defaultArtworkLabel;
    //

    private final PlaybackSettings settings = new PlaybackSettings();
    private final QueueManager queueManager = new QueueManager(settings);
    private final AudioPlayerService audioPlayer = new AudioPlayerService();

    private boolean isDraggingSeek = false;
    private boolean hasLoadedTrack = false;

    private static final String BTN_OFF_STYLE = "-fx-background-color: #2a2a2a; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 6;";
    private static final String BTN_ON_STYLE = "-fx-background-color: #1db954; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 6;";

    @FXML
    public void initialize() {
        setupAudioCallbacks();
        setupSliders();
        setupListView();
        updateRepeatButtonUI();
    }

    @FXML
    private void onFullScreen() {
        Stage stage = (Stage) fullscreenButton.getScene().getWindow();
        stage.setFullScreenExitHint("");
        stage.setFullScreen(!stage.isFullScreen());
    }

    private void setupAudioCallbacks() {
        audioPlayer.setOnDurationReady(duration -> Platform.runLater(() -> {
            seekBar.setMax(duration.toSeconds());
            totalTimeLabel.setText(formatTime(duration));
        }));

        audioPlayer.setOnTimeChanged(currentTime -> Platform.runLater(() -> {
            if (!isDraggingSeek) {
                seekBar.setValue(currentTime.toSeconds());
            }
            currentTimeLabel.setText(formatTime(currentTime));
        }));

        audioPlayer.setOnEndOfMedia(() -> Platform.runLater(this::handleAutoNext));
    }

    private void setupSliders() {
        seekBar.setOnMousePressed(e -> isDraggingSeek = true);
        seekBar.setOnMouseReleased(e -> {
            audioPlayer.seek(Duration.seconds(seekBar.getValue()));
            isDraggingSeek = false;
        });

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                audioPlayer.setVolume(newVal.doubleValue() / 100.0)
        );
    }

    private void setupListView() {
        queueListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                int selectedIndex = queueListView.getSelectionModel().getSelectedIndex();
                if (selectedIndex >= 0) {
                    queueManager.selectSong(selectedIndex).ifPresent(this::playSong);
                }
            }
        });
    }

    //
    private void updateAlbumArt(byte[] albumArt) {
        if(albumArt != null && albumArt.length > 0) {
            albumArtImageView.setImage(new Image(new ByteArrayInputStream(albumArt)));
            albumArtImageView.setVisible(true);
            defaultArtworkLabel.setVisible(false);
        }
        else {
            albumArtImageView.setImage(null);
            albumArtImageView.setVisible(false);
            defaultArtworkLabel.setVisible(true);
        }
    }
    @FXML
    private void handleAddSong() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn file nhạc");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.m4a", "*.flac")
        );
        //
        File lastDir = getLastDirectory();
        if (lastDir != null) {
            fileChooser.setInitialDirectory(lastDir);
        }
        //
        List<File> files = fileChooser.showOpenMultipleDialog(queueListView.getScene().getWindow());
        if (files != null && !files.isEmpty()) {
            saveLastDirectory(files.get(0).getParentFile());
            boolean wasEmpty = queueManager.isEmpty();
            for (File file : files) {
                queueManager.addSong(new Song(file));
            }
            refreshQueueUI();
            if (wasEmpty) {
                queueManager.getCurrentSong().ifPresent(this::playSong);
            }
        }
    }

    @FXML
    private void handleAddFolder() {
        DirectoryChooser dirChooser = new DirectoryChooser();
        dirChooser.setTitle("Chọn thư mục nhạc");
        //
        File lastDir = getLastDirectory();
        if (lastDir != null) {
            dirChooser.setInitialDirectory(lastDir);
        }
        //
        File folder = dirChooser.showDialog(queueListView.getScene().getWindow());
        if (folder != null && folder.isDirectory()) {
            saveLastDirectory(folder);
            File[] files = folder.listFiles((dir, name) -> {
                String lower = name.toLowerCase();
                return lower.endsWith(".mp3") || lower.endsWith(".wav") || lower.endsWith(".m4a") || lower.endsWith(".flac");
            });

            if (files != null && files.length > 0) {
                boolean wasEmpty = queueManager.isEmpty();
                for (File file : files) {
                    queueManager.addSong(new Song(file));
                }
                refreshQueueUI();
                if (wasEmpty) {
                    queueManager.getCurrentSong().ifPresent(this::playSong);
                }
            }
        }
    }

    @FXML
    private void handleClearQueue() {
        audioPlayer.dispose();
        queueManager.clear();
        hasLoadedTrack = false;
        updateAlbumArt(null);
        audioTitleLabel.setText("Chưa chọn bài hát");
        audioSubtitleLabel.setText("Bấm 'Thêm bài' hoặc 'Thư mục' để bắt đầu nghe nhạc");
        nowPlayingLabel.setText("🎵 Chưa chọn tệp phát");
        currentTimeLabel.setText("00:00");
        totalTimeLabel.setText("00:00");
        seekBar.setValue(0);
        playPauseButton.setText("▶ Play");
        refreshQueueUI();
    }

    @FXML
    private void handleRemoveSelectedSong() {
        Song selected = queueListView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        boolean isCurrentSong = queueManager.getCurrentSong()
                .map(current -> current.equals(selected))
                .orElse(false);

        queueManager.removeSong(selected);

        if (queueManager.isEmpty()) {
            handleClearQueue();
            return;
        }

        if (isCurrentSong) {
            audioPlayer.dispose();
            updateAlbumArt(null);
            hasLoadedTrack = false;
            playPauseButton.setText("▶ Play");
            audioTitleLabel.setText("Chưa chọn bài hát");
            audioSubtitleLabel.setText("Bấm Play hoặc double-click bài khác để phát");
            nowPlayingLabel.setText("🎵 Chưa chọn tệp phát");
            currentTimeLabel.setText("00:00");
            totalTimeLabel.setText("00:00");
            seekBar.setValue(0);
        }

        refreshQueueUI();
    }

    @FXML
    private void handlePlayPause() {
        if (queueManager.isEmpty()) return;

        if (!hasLoadedTrack) {
            queueManager.getCurrentSong().ifPresent(this::playSong);
            return;
        }

        if (audioPlayer.isPlaying()) {
            audioPlayer.pause();
            playPauseButton.setText("▶ Play");
            audioSubtitleLabel.setText("Đã tạm dừng");
        } else {
            audioPlayer.play();
            playPauseButton.setText("⏸ Pause");
            audioSubtitleLabel.setText("Đang phát...");
        }
    }

    // Tự động chuyển bài khi hát hết (giữ đúng logic REPEAT_ONE / REPEAT_ALL)
    private void handleAutoNext() {
        Optional<Song> nextSong = queueManager.getNextSong();
        if (nextSong.isPresent()) {
            playSong(nextSong.get());
        } else {
            audioPlayer.pause();
            playPauseButton.setText("▶ Play");
            audioSubtitleLabel.setText("Đã phát hết danh sách");
        }
    }

    // Người dùng chủ động bấm nút Next
    @FXML
    private void handleNext() {
        Optional<Song> nextSong = queueManager.nextManual();
        if (nextSong.isPresent()) {
            playSong(nextSong.get());
        } else {
            audioPlayer.pause();
            playPauseButton.setText("▶ Play");
            audioSubtitleLabel.setText("Đã phát hết danh sách");
        }
    }

    // Người dùng chủ động bấm nút Prev
    @FXML
    private void handlePrevious() {
        queueManager.previousManual().ifPresent(this::playSong);
    }


    @FXML
    private void handleToggleShuffle() {
        boolean enabled = shuffleToggleButton.isSelected();
        queueManager.applyShuffle(enabled);
        refreshQueueUI();
        shuffleToggleButton.setStyle(enabled ? BTN_ON_STYLE : BTN_OFF_STYLE);
    }

    @FXML
    private void handleCycleRepeat() {
        settings.cycleRepeatMode();
        updateRepeatButtonUI();
    }

    private void updateRepeatButtonUI() {
        RepeatMode mode = settings.getRepeatMode();
        switch (mode) {
            case OFF -> {
                repeatButton.setText("🔁 Repeat: Off");
                repeatButton.setStyle(BTN_OFF_STYLE);
            }
            case REPEAT_ALL -> {
                repeatButton.setText("🔁 Repeat: All");
                repeatButton.setStyle(BTN_ON_STYLE);
            }
            case REPEAT_ONE -> {
                repeatButton.setText("🔂 Repeat: One");
                repeatButton.setStyle(BTN_ON_STYLE);
            }
        }
    }

    private void playSong(Song song) {
        audioPlayer.loadAndPlay(song);
        hasLoadedTrack = true;
        audioTitleLabel.setText(song.getTitle());
        audioSubtitleLabel.setText(song.getArtist() + " - " + song.getAlbum());
        nowPlayingLabel.setText("🎵 " + song.getTitle()+" - " + song.getArtist());
        updateAlbumArt(song.getAlbumArt());
        //audioSubtitleLabel.setText("Đang phát...");
        //nowPlayingLabel.setText("🎵 " + song.getTitle());
        playPauseButton.setText("⏸ Pause");
        queueListView.getSelectionModel().select(song);
    }

    private void refreshQueueUI() {
        List<Song> queue = queueManager.getPlayQueue();
        queueListView.setItems(FXCollections.observableArrayList(queue));
        queueCountLabel.setText(queue.size() + " bài hát");
        queueManager.getCurrentSong().ifPresent(song -> queueListView.getSelectionModel().select(song));
    }

    private String formatTime(Duration duration) {
        if (duration == null || duration.isUnknown()) return "00:00";
        int totalSeconds = (int) Math.floor(duration.toSeconds());
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public void shutdown() {
        audioPlayer.dispose();
    }
}