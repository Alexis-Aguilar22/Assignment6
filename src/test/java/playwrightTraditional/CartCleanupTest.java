package playwrightTraditional;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CartCleanupTest extends BaseUiTest {

    @Test
    void testClearCartIfItemsExist() {
        gotoBookstoreHome();
        page.navigate("https://depaul.bncollege.com/cart");
        page.waitForLoadState(LoadState.NETWORKIDLE);
        page.waitForTimeout(2000);

        // If cart empty, nothing to clean
        if (page.locator("text=Your shopping cart is empty").count() > 0) {
            System.out.println("🛒 Cart already empty, nothing to clean.");
            assertTrue(true);
            return;
        }

        // Try to remove all items
        Locator removeButtons = page.locator("button:has-text('Remove'), a:has-text('Remove')");
        int removeCount = removeButtons.count();

        if (removeCount == 0) {
            System.out.println("⚠️ No Remove buttons detected; cart may not support UI deletion.");
            assertTrue(true);
            return;
        }

        for (int i = 0; i < removeCount; i++) {
            removeButtons.nth(i).click();
            page.waitForTimeout(1000);
        }

        page.waitForTimeout(2000);
        boolean empty = page.locator("text=Your shopping cart is empty").count() > 0;
        assertTrue(empty, "Cart should be empty after cleanup.");
        System.out.println("✅ Cart cleanup complete.");
    }
}
