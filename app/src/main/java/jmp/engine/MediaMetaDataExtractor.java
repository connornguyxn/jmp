package jmp.engine;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.AudioHeader;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.images.Artwork;

import java.io.File;

public class MediaMetaDataExtractor {
    public record MediaMetaData(
        String title, 
        String artist, 
        String album, 
        long duration, 
        byte[] albumArt
    ) {}

    public static MediaMetaData extract(String filepath) {
        if (filepath == null || filepath.isBlank()){
            return new MediaMetaData(
                "Chưa chọn bài hát", 
                "Không rõ ca sĩ", 
                "Không rõ album", 
                0L, 
                null);
        }
        return extract(new File(filepath));
    }

    public static MediaMetaData extract(File file) {
        if (file == null || !file.exists()) {
            return new MediaMetaData(
                "Tệp không tồn tại", 
                "Không rõ ca sĩ", 
                "Không rõ album", 
                0L, 
                null);
        }

        String fileName = file.getName();
        int dot = fileName.lastIndexOf('.');
        String fallbackTitle = (dot>0) ? fileName.substring(0, dot) : fileName;

        String title = fallbackTitle;
        String artist = "Không rõ ca sĩ";
        String album = "Không rõ album";
        long duration = 0L;
        byte[] albumArt = null;

        try {
            AudioFile audioFile = AudioFileIO.read(file);
            AudioHeader header = audioFile.getAudioHeader();
            if(header != null) {
                duration = header.getTrackLength() * 1000L;
            }

            Tag tag = audioFile.getTag();
            if(tag != null) {
                String metaTitle = tag.getFirst(FieldKey.TITLE);
                if(metaTitle != null && !metaTitle.isBlank()) {
                    title  = metaTitle;
                }

                String metaArtist = tag.getFirst(FieldKey.ARTIST);
                if(metaArtist != null && !metaArtist.isBlank()) {
                    artist = metaArtist;
                }

                String metaAlbum = tag.getFirst(FieldKey.ALBUM);
                if(metaAlbum != null && !metaAlbum.isBlank()) {
                    album = metaAlbum;
                }

                Artwork artwork = tag.getFirstArtwork();
                if(artwork != null) {
                    albumArt = artwork.getBinaryData();
                }
            }
        } catch (Exception e) {
            System.err.println("[MediaMetaDataExtractor] Không đọc được tag cho: " + file.getName() + " (" + e.getMessage() + ")");
        }

        return new MediaMetaData(title, artist, album, duration, albumArt);
    }
    
}
