package playwrightTraditional;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SmokeTest extends BaseUiTest {

    @Test
    void testSearchBoxAppears() {
        gotoBookstoreHome();

        // Wait for the search box to appear
        Locator search = page.locator("input[type='search'], input[aria-label='Search'], input[placeholder*='Search']");
        search.waitFor(new Locator.WaitForOptions().setTimeout(10000));

        assertTrue(search.count() > 0, "Search box should exist");

        // Verify page title contains 'DePaul'
        assertTrue(page.title().toLowerCase().contains("depaul"));
    }
}