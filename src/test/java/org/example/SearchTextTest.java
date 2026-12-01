package org.example;

import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class SearchTextTest {

    @Test
    void searchTextClearsAfterTimeout() throws Exception {

        CountDownLatch cleared = new CountDownLatch(1);

        SwingUtilities.invokeAndWait(() -> {
            SearchText searchText = new SearchText();

            searchText.addPropertyChangeListener("text", event -> {
                if ("".equals(event.getNewValue())) {
                    cleared.countDown();
                }
            });

            searchText.setText("example");

            assertEquals("example", searchText.getText());
            assertTrue(searchText.isVisible());
        });

        assertTrue(cleared.await(10, TimeUnit.SECONDS));
    }
}