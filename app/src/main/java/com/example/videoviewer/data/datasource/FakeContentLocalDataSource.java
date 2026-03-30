package com.example.videoviewer.data.datasource;

import androidx.annotation.NonNull;

import com.example.videoviewer.domain.model.Category;
import com.example.videoviewer.domain.model.Channel;
import com.example.videoviewer.domain.model.ContentItem;
import com.example.videoviewer.domain.model.HomeSection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dữ liệu giả lập trong bộ nhớ — thay bằng API/room sau.
 * Một số URL HLS công khai dùng cho demo (cần mạng).
 */
public final class FakeContentLocalDataSource {

    /** Apple HLS sample */
    public static final String HLS_APPLE =
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8";
    /** Unified Streaming demo */
    public static final String HLS_TEARS =
            "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8";
    /** Mux test */
    public static final String HLS_MUX =
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8";

    private static final String CAT_MOVIES = "cat_movies";
    private static final String CAT_SPORTS = "cat_sports";
    private static final String CAT_NEWS = "cat_news";

    private final List<Category> categories = Arrays.asList(
            new Category(CAT_MOVIES, "Phim"),
            new Category(CAT_SPORTS, "Thể thao"),
            new Category(CAT_NEWS, "Tin tức")
    );

    private final Map<String, List<ContentItem>> byCategory = new HashMap<>();

    private final List<Channel> channels = new ArrayList<>();

    public FakeContentLocalDataSource() {
        seedContent();
        seedChannels();
    }

    private void seedContent() {
        List<ContentItem> movies = Arrays.asList(
                item("m1", "BipBop trailer", CAT_MOVIES, HLS_APPLE),
                item("m2", "Tears of Steel", CAT_MOVIES, HLS_TEARS),
                item("m3", "Mux test", CAT_MOVIES, HLS_MUX),
                item("m4", "Phim 4", CAT_MOVIES, HLS_APPLE),
                item("m5", "Phim 5", CAT_MOVIES, HLS_TEARS)
        );
        List<ContentItem> sports = Arrays.asList(
                item("s1", "Trận 1", CAT_SPORTS, HLS_MUX),
                item("s2", "Trận 2", CAT_SPORTS, HLS_APPLE),
                item("s3", "Trận 3", CAT_SPORTS, HLS_TEARS),
                item("s4", "Trận 4", CAT_SPORTS, HLS_MUX)
        );
        List<ContentItem> news = Arrays.asList(
                item("n1", "Bản tin sáng", CAT_NEWS, HLS_TEARS),
                item("n2", "Bản tin tối", CAT_NEWS, HLS_APPLE),
                item("n3", "Thời sự", CAT_NEWS, HLS_MUX)
        );
        byCategory.put(CAT_MOVIES, movies);
        byCategory.put(CAT_SPORTS, sports);
        byCategory.put(CAT_NEWS, news);
    }

    private static ContentItem item(String id, String title, String cat, String url) {
        return new ContentItem(id, title, cat, url);
    }

    private void seedChannels() {
        String[] names = {
                "VTV1", "VTV2", "VTV3", "HTV",
                "HBO", "CNN", "BBC", "ESPN",
                "Fox", "NHK", "K+", "Discovery"
        };
        String[] urls = {
                HLS_APPLE, HLS_TEARS, HLS_MUX, HLS_APPLE,
                HLS_MUX, HLS_TEARS, HLS_APPLE, HLS_MUX,
                HLS_TEARS, HLS_APPLE, HLS_MUX, HLS_TEARS
        };
        for (int i = 0; i < names.length; i++) {
            channels.add(new Channel("ch_" + i, names[i], urls[i % urls.length]));
        }
    }

    @NonNull
    public List<HomeSection> getHomeSections() {
        List<HomeSection> sections = new ArrayList<>();
        for (Category c : categories) {
            List<ContentItem> items = byCategory.getOrDefault(c.getId(), Collections.emptyList());
            sections.add(new HomeSection(c, items));
        }
        return sections;
    }

    @NonNull
    public List<Channel> getChannels() {
        return Collections.unmodifiableList(channels);
    }

    @NonNull
    public List<ContentItem> getItemsByCategoryId(@NonNull String categoryId) {
        return new ArrayList<>(byCategory.getOrDefault(categoryId, Collections.emptyList()));
    }
}
