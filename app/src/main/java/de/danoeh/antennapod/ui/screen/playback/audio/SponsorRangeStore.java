package de.danoeh.antennapod.ui.screen.playback.audio;

import android.content.Context;
import android.content.SharedPreferences;

import de.danoeh.antennapod.model.feed.FeedMedia;

final class SponsorRangeStore {
    private final SharedPreferences preferences;

    SponsorRangeStore(Context context) {
        preferences = context.getSharedPreferences("sponsor_ranges", Context.MODE_PRIVATE);
    }

    Range get(FeedMedia media) {
        String key = Long.toString(media.getId());
        if (!media.localFileAvailable() || media.getDownloadDate() <= 0
                || preferences.getLong(key + ".download", 0) != media.getDownloadDate()) {
            return new Range(-1, -1);
        }
        return new Range(preferences.getLong(key + ".start", -1), preferences.getLong(key + ".end", -1));
    }

    void save(FeedMedia media, Range range) {
        String key = Long.toString(media.getId());
        preferences.edit()
                .putLong(key + ".download", media.getDownloadDate())
                .putLong(key + ".start", range.start())
                .putLong(key + ".end", range.end())
                .apply();
    }

    void clear(FeedMedia media) {
        String key = Long.toString(media.getId());
        preferences.edit().remove(key + ".download").remove(key + ".start").remove(key + ".end").apply();
    }

    record Range(long start, long end) {
        boolean contains(long position) {
            return start >= 0 && end > start && position >= start && position < end;
        }
    }
}
