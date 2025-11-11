package playwrightTraditional;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.microsoft.playwright.options.WaitForSelectorState;



public class BookstoreFlowTest extends BaseUiTest {

    @Test
    void testBookstoreSearchAndAddToCart() {
        gotoBookstoreHome();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        page.waitForTimeout(3000);

        // Find the real search box (ignore hidden cookie modals)
        Locator searchBox = page.locator("input[placeholder*='Enter your search'], input#searchBox, input[name='searchTerm']");
        searchBox = searchBox.filter(new Locator.FilterOptions().setHasText(""));

        // Wait until visible
        searchBox.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(15000));

        searchBox.first().click();
        searchBox.first().fill("earbuds");
        searchBox.first().press("Enter");

        page.waitForLoadState(LoadState.NETWORKIDLE);
        page.waitForTimeout(5000);

        // Ensure results load
        Locator results = page.locator(".product, .product-card, [data-testid='product-card'], .search-result-item");
        results.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(10000));

        assertTrue(results.count() > 0, "Search results should appear");

        // Scroll to the first result
        results.first().scrollIntoViewIfNeeded();
        page.mouse().move(results.first().boundingBox().x + 10, results.first().boundingBox().y + 10);

        // Multiple Add-to-Cart possibilities
        Locator addButtons = page.locator(
                "button:has-text('Add to Cart'), button:has-text('ADD TO CART'), " +
                        "input[value='Add to Cart'], a:has-text('Add to Cart'), " +
                        "input[value='ADD TO CART']");

        // Wait until at least one is attached and visible or retry click with force
        if (addButtons.count() > 0) {
            for (int i = 0; i < addButtons.count(); i++) {
                try {
                    addButtons.nth(i).scrollIntoViewIfNeeded();
                    addButtons.nth(i).click(new Locator.ClickOptions().setForce(true));
                    System.out.println("✅ Clicked Add-to-Cart #" + (i + 1));
                    break;
                } catch (Exception e) {
                    System.out.println("Retry Add-to-Cart #" + (i + 1) + ": " + e.getMessage());
                }
            }
        } else {
            fail("No Add-to-Cart button found after search");
        }

        // Wait for mini-cart or confirmation modal
        page.waitForTimeout(4000);

        // Go to full cart
        page.navigate("https://depaul.bncollege.com/cart");
        page.waitForLoadState(LoadState.NETWORKIDLE);
        page.waitForTimeout(3000);

        boolean cartEmpty = page.locator("text=Your shopping cart is empty").count() > 0;
        assertFalse(cartEmpty, "Cart should contain at least one item after add");

        System.out.println("✅ Verified item added and cart is not empty.");
    }
}
