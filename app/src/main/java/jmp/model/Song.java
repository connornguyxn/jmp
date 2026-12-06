package jmp.model;

import java.io.File;
// Minh thêm
import jmp.engine.MediaMetaDataExtractor;
import jmp.engine.MediaMetaDataExtractor.MediaMetaData;
//

public class Song {
    private final String title;
    private final String filePath;
    private final String mediaUri;
    // Minh thêm
    private final String artist;
    private final String album;
    private final long durations;
    private final byte[] albumArt;
    //

    public Song(File file) {
        this.filePath = file.getAbsolutePath();
        this.mediaUri = file.toURI().toString();
        
        // lấy tên file làm title, bỏ phần mở rộng sau dấu chấm
        String name = file.getName();
        int dotIndex = name.lastIndexOf('.');
        String fallbackTitle = (dotIndex > 0) ? name.substring(0, dotIndex) : name;
        // sửa this.title = String fallbackTitle;
        // Minh thêm
        if(file.exists()) {
            MediaMetaData metaData = MediaMetaDataExtractor.extract(file);
            this.title = (metaData.title() != null && !metaData.title().isBlank()) ? metaData.title() : fallbackTitle;
            this.artist = metaData.artist();
            this.album = metaData.album();
            this.durations = metaData.duration();
            this.albumArt = metaData.albumArt();
        } else {
            this.title = fallbackTitle;
            this.artist = "Không rõ ca sĩ";
            this.album = "Không rõ album";
            this.durations = 0L;
            this.albumArt = null;
        }
        //
    }

    public Song(String title, String filePath) {
        this.title = title;
        this.filePath = filePath;
        this.mediaUri = new File(filePath).toURI().toString();
        // sửa
        this.artist = "Không rõ ca sĩ";
        this.album = "Không rõ album";
        this.durations = 0L;
        this.albumArt = null;
        //
    }

    public String getTitle() {
        return title;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getMediaUri() {
        return mediaUri;
    }
    // thêm
    public String getArtist() {
        return artist;
    }
    public String getAlbum() {
        return album;
    }
    public long getDurations() {
        return durations;
    }
    public byte[] getAlbumArt() {
        return albumArt;
    } 
    //

    @Override
    public String toString() {
        // thêm
        if(!"Không rõ ca sĩ".equals(artist)) {
            return title + " - " + artist;
        }
        //
        return title;
    }
}