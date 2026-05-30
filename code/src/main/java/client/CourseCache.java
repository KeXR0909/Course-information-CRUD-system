package client;
import java.util.HashMap;
import java.util.Map;

// 客户端数据缓存（5分钟自动过期）
public class CourseCache {
    @SuppressWarnings("FieldMayBeFinal")
    private static Map<String, String> cache = new HashMap<>();
    private static final long EXPIRE = 5 * 60 * 1000; // 5分钟

    public static void put(String key, String data) {
        cache.put(key, data + "|" + System.currentTimeMillis());
    }

    public static String get(String key) {
        if (!cache.containsKey(key)) return null;
        String[] parts = cache.get(key).split("\\|");
        long time = Long.parseLong(parts[1]);
        if (System.currentTimeMillis() - time > EXPIRE) {
            cache.remove(key);
            return null;
        }
        return parts[0];
    }

    public static void clear() {
        cache.clear();
    }
}
