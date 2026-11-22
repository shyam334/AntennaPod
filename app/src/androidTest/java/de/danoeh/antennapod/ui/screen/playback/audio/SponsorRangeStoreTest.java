package de.danoeh.antennapod.ui.screen.playback.audio;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import de.danoeh.antennapod.model.feed.FeedMedia;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class SponsorRangeStoreTest {
    @Test
    public void savesRangeForThisDownloadOnly() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SponsorRangeStore store = new SponsorRangeStore(context);
        FeedMedia media = new FeedMedia(null, "https://example.org/episode.mp3", 10, "audio/mpeg");
        media.setId(Long.MAX_VALUE);
        media.setLocalFileUrl("/episode.mp3");
        media.setDownloaded(true, 1);
        try {
            SponsorRangeStore.Range range = new SponsorRangeStore.Range(1000, 2000);
            store.save(media, range);

            SponsorRangeStore.Range restored = new SponsorRangeStore(context).get(media);
            assertEquals(range, restored);
            assertFalse(restored.contains(999));
            assertTrue(restored.contains(1000));
            assertTrue(restored.contains(1999));
            assertFalse(restored.contains(2000));

            media.setDownloaded(false, 0);
            assertFalse(store.get(media).contains(1500));
            media.setDownloaded(true, 2);
            assertFalse(store.get(media).contains(1500));

            store.save(media, range);
            store.clear(media);
            assertFalse(store.get(media).contains(1500));
        } finally {
            store.clear(media);
        }
    }
}
