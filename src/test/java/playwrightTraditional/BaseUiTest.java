package playwrightTraditional;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import org.junit.jupiter.api.*;


import java.nio.file.Paths;
import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BaseUiTest {

    protected Playwright playwright;
    protected BrowserContext context;
    protected Page page;

    // Use a persistent user-data directory so cookies/cart survive across tests
    private static final String USER_DATA_DIR = "playwright-user-data";

    @BeforeAll
    void launchPersistentContext() {
        playwright = Playwright.create();

        BrowserType.LaunchPersistentContextOptions opts =
                new BrowserType.LaunchPersistentContextOptions()
                        .setHeadless(Boolean.parseBoolean(System.getProperty("HEADLESS", "true")))
                        .setViewportSize(1400, 900)
                        .setIgnoreHTTPSErrors(true)
                        .setRecordVideoDir(Paths.get("videos"));
        // .setSlowMo(50) // uncomment if you want to see steps slower in headful mode

        // Persistent Chromium context = shared session for all tests in this class/package
        context = playwright.chromium().launchPersistentContext(Paths.get(USER_DATA_DIR), opts);

        // Reuse existing page if present; otherwise create one
        List<Page> pages = context.pages();
        page = pages.isEmpty() ? context.newPage() : pages.get(0);

        System.out.println("✅ Persistent Chromium context launched (session will be reused across tests).");
    }

    protected void gotoBookstoreHome() {
        page.navigate("https://depaul.bncollege.com/");
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    @AfterAll
    void closeEverything() {
        if (context != null) {
            context.close();
            System.out.println("🧹 Closed persistent context (cookies/session saved in " + USER_DATA_DIR + ").");
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
