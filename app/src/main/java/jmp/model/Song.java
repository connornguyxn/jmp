package jmp.model;

import java.io.File;

public class Song {
    private final String title;
    private final String filePath;
    private final String mediaUri;

    public Song(File file) {
        this.filePath = file.getAbsolutePath();
        this.mediaUri = file.toURI().toString();
        
        // lấy tên file làm title, bỏ phần mở rộng sau dấu chấm
        String name = file.getName();
        int dotIndex = name.lastIndexOf('.');
        this.title = (dotIndex > 0) ? name.substring(0, dotIndex) : name;
    }

    public Song(String title, String filePath) {
        this.title = title;
        this.filePath = filePath;
        this.mediaUri = new File(filePath).toURI().toString();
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

    @Override
    public String toString() {
        return title;
    }
}