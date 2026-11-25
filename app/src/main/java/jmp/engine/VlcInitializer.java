package jmp.engine;

import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery;

import java.io.File;
import java.util.List;

public class VlcInitializer {
    private static boolean initialized = false;
    private static boolean available = false;
    private static final List<String> LOCAL_PATHS = List.of(
            "vlc-libs",
            "app/vlc-libs",
            "../vlc-libs",
            "C:\\Program Files\\VideoLAN\\VLC",
            "C:\\Program Files (x86)\\VideoLAN\\VLC"
    );

    public static synchronized boolean init(){
        if (initialized) {
            return available;
        }

        // Quét tìm thư mục cục bộ
        for(String path: LOCAL_PATHS){
            File dir = new File(path);
            if(dir.exists() && dir.isDirectory()){
                File dll = new File(dir, "libvlc.dll");
                File so = new File(dir, "libvlc.so");
                if(dll.exists() || so.exists()){
                    System.out.println("[VlcInitializer] Tìm thấy thư mục VLC cục bộ: " + dir.getAbsolutePath());
                    System.setProperty("jna.library.path", dir.getAbsolutePath());

                    File plugins = new File(dir, "plugins");
                    if(plugins.exists()){
                        System.setProperty("VLC_PLUGIN_PATH",plugins.getAbsolutePath());
                    }
                    break;
                }
            }
        }
        // Chạy phát hiện tự động của VLCJ
        NativeDiscovery discovery = new NativeDiscovery();
        available = discovery.discover();

        initialized = true;

        if(available){
            System.out.println("[VlcInitializer] VLC đã được khởi tạo thành công.");
        } else {
            System.out.println("[VlcInitializer] CẢNH BÁO: Không tìm thấy thư viện VLC(libvlc) trên hệ thống!");
        }

        return available;
    }

    public static boolean isAvailable() {
        if(!initialized) {
            init();
        }
        return available;
    }
}


