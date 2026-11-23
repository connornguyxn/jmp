package jmp.service;

import jmp.model.PlaybackSettings;
import jmp.model.Song;

import java.util.*;


/*
QueueManager quản lý danh sách bài hát (queue) và trạng thái phát nhạc (playback settings)
Bao gồm:
- Danh sách bài hát gốc chưa shuffle (originalQueue) và danh sách phát hiện tại (playQueue)
- Trạng thái phát nhạc (PlaybackSettings) bao gồm chế độ shuffle và repeat
- Vị trí bài hát hiện tại (currentIndex) trong danh sách playQueue
Tính năng:
- Thêm/xóa bài hát vào queue: addSong(Song), addSongs(List<Song>), clear()
- Xử lý shuffle: applyShuffle(boolean enabled)
- Điều hướng bài hát: getCurrentSong(), getNextSong(), getPreviousSong()
*/
public class QueueManager {
    private final List<Song> originalQueue = new ArrayList<>();
    private final List<Song> playQueue = new ArrayList<>();
    private final PlaybackSettings settings;
    private int currentIndex = -1;
    ///////////////////////////////////////////////////////////////////
    public QueueManager(PlaybackSettings settings) {
        this.settings = Objects.requireNonNull(settings, "Settings không được null");
    }
    public List<Song> getPlayQueue() {
        return Collections.unmodifiableList(playQueue);
    }
    
    public PlaybackSettings getSettings() {
        return settings;
    }
    /////////////////////////////////////////////////////////////////////
    // Quản lý danh sách bài hát (add/remove/clear)
    /////////////////////////////////////////////////////////////////////
    public void addSong(Song song) {
        if (song == null) return;
        originalQueue.add(song);
        playQueue.add(song);
        
        // Nếu mới thêm bài đầu tiên vào queue trống
        if (currentIndex == -1) {
            currentIndex = 0;
        }
    }
    
    public void addSongs(List<Song> songs) {
        if (songs == null || songs.isEmpty()) return;
        for (Song s : songs) {
            addSong(s);
        }
    }
    
    public void removeSong(Song song) {
        if (song == null) return;
        int indexInPlayQueue = playQueue.indexOf(song);
        if (indexInPlayQueue != -1) {
            playQueue.remove(indexInPlayQueue);
            originalQueue.remove(song);
            // nếu bài bị xóa là bài hiện tại, cần cập nhật currentIndex
            if (indexInPlayQueue == currentIndex) {
                // Nếu còn bài khác trong queue, giữ currentIndex ở vị trí hiện tại
                // nếu không còn bài nào, đặt currentIndex về -1
                if (!playQueue.isEmpty()) {
                    currentIndex = Math.min(currentIndex, playQueue.size() - 1);
                } else {
                    currentIndex = -1;
                }
            } else if (indexInPlayQueue < currentIndex) {
                // nếu bài bị xóa nằm trước bài hiện tại, giảm currentIndex đi 1
                currentIndex--;
            }
        }
    }
    
    public void clear() {
        originalQueue.clear();
        playQueue.clear();
        currentIndex = -1;
    }

<<<<<<< HEAD
    public boolean removeSong(Song song) {
        if (song == null) {
            return false;
        }
        int removeIndex = this.playQueue.indexOf(song);
        if (removeIndex == -1) {
            return false;
        }

        this.originalQueue.remove(song);
        this.playQueue.remove(removeIndex);

        if (this.playQueue.isEmpty()) {
            this.currentIndex = -1;
        } else if (removeIndex < this.currentIndex) {
            this.currentIndex--;
        } else if (removeIndex == this.currentIndex && this.currentIndex >= this.playQueue.size()) {
            this.currentIndex = 0;
        }
        return true;
    }


=======
    
>>>>>>> 0d7675d048043831aaf3cd505fe6f5e063b1f753
    public boolean isEmpty() {
        return playQueue.isEmpty();
    }
    
    public int size() {
        return playQueue.size();
    }
    /////////////////////////////////////////////////////////////////////
    // Xử lý Shuffle
    /////////////////////////////////////////////////////////////////////
    // applyShuffle(boolean enabled) nhận vào trạng thái shuffle mới
    // nếu enabled = true -> xáo trộn danh sách playQueue
    // nếu enabled = false -> trả về danh sách playQueue theo thứ tự ban đầu theo originalQueue
    // giữ nguyên bài đang phát (current song) ở đầu danh sách nếu đang bật shuffle
    public void applyShuffle(boolean enabled) {
        settings.setShuffle(enabled);
        if (playQueue.isEmpty()) return;

        Song currentSong = getCurrentSong().orElse(null);

        playQueue.clear();
        if (enabled) {
            // Copy từ danh sách gốc rồi shuffle
            playQueue.addAll(originalQueue);
            Collections.shuffle(playQueue);

            // Đảm bảo bài đang phát được đưa lên đầu danh sách xáo trộn
            if (currentSong != null) {
                playQueue.remove(currentSong);
                playQueue.add(0, currentSong);
                currentIndex = 0;
            }
        } else {
            // Trả lại thứ tự ban đầu
            playQueue.addAll(originalQueue);
            if (currentSong != null) {
                currentIndex = playQueue.indexOf(currentSong);
            }
        }
    }
    /////////////////////////////////////////////////////////////////////
    //  Điều hướng (Next/Previous/Current)
    /////////////////////////////////////////////////////////////////////
    public Optional<Song> getCurrentSong() {
        if (currentIndex >= 0 && currentIndex < playQueue.size()) {
            return Optional.of(playQueue.get(currentIndex));
        }
        return Optional.empty();
    }

    public Optional<Song> getNextSong() {
        if (playQueue.isEmpty()) return Optional.empty();
        
        // Nếu đang bật REPEAT_ONE -> giữ nguyên bài hiện tại
        if (settings.getRepeatMode() == PlaybackSettings.RepeatMode.REPEAT_ONE) {
            return getCurrentSong();
        }
        
        // Kiểm tra nếu chưa chạm tới cuối queue
        if (currentIndex + 1 < playQueue.size()) {
            currentIndex++;
            return Optional.of(playQueue.get(currentIndex));
        }
        
        // Nếu đã ở cuối queue: xét REPEAT_ALL
        if (settings.getRepeatMode() == PlaybackSettings.RepeatMode.REPEAT_ALL) {
            currentIndex = 0;
            return Optional.of(playQueue.get(currentIndex));
        }
        
        // Hết danh sách và không lặp -> dừng
        return Optional.empty();
    }

    public Optional<Song> getPreviousSong() {
        if (playQueue.isEmpty()) return Optional.empty();

        // Nếu đang REPEAT_ONE -> return bài hiện tại
        if (settings.getRepeatMode() == PlaybackSettings.RepeatMode.REPEAT_ONE) {
            return getCurrentSong();
        }

        // Lùi lại 1 bài nếu chưa ở vị trí đầu
        if (currentIndex - 1 >= 0) {
            currentIndex--;
            return Optional.of(playQueue.get(currentIndex));
        }
        
        // Nếu ở đầu queue và có REPEAT_ALL -> vòng xuống bài cuối
        if (settings.getRepeatMode() == PlaybackSettings.RepeatMode.REPEAT_ALL) {
            currentIndex = playQueue.size() - 1;
            return Optional.of(playQueue.get(currentIndex));
        }

        // Không lặp -> giữ ở bài đầu
        currentIndex = 0;
        return Optional.of(playQueue.get(0));
    }

    // 1. Dùng khi người dùng click chọn bài trực tiếp trên ListView
    public Optional<Song> selectSong(int index) {
        if (index >= 0 && index < playQueue.size()) {
            this.currentIndex = index;
            return Optional.of(playQueue.get(currentIndex));
        }
        return Optional.empty();
    }

    // 2. Dùng cho nút bấm Next trên UI (bỏ qua REPEAT_ONE để không bị kẹt)
    public Optional<Song> nextManual() {
        if (playQueue.isEmpty()) return Optional.empty();
        if (currentIndex + 1 < playQueue.size()) {
            currentIndex++;
            return Optional.of(playQueue.get(currentIndex));
        }
        if (settings.getRepeatMode() == PlaybackSettings.RepeatMode.REPEAT_ALL) {
            currentIndex = 0;
            return Optional.of(playQueue.get(currentIndex));
        }
        return Optional.empty();
    }

    // 3. Dùng cho nút bấm Prev trên UI (bỏ qua REPEAT_ONE)
    public Optional<Song> previousManual() {
        if (playQueue.isEmpty()) return Optional.empty();
        if (currentIndex - 1 >= 0) {
            currentIndex--;
            return Optional.of(playQueue.get(currentIndex));
        }
        if (settings.getRepeatMode() == PlaybackSettings.RepeatMode.REPEAT_ALL) {
            currentIndex = playQueue.size() - 1;
            return Optional.of(playQueue.get(currentIndex));
        }
        currentIndex = 0;
        return Optional.of(playQueue.get(0));
    }

}