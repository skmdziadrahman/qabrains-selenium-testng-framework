package base;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Properties;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

/**
 * Parent class for every test class.
 * Opens Chrome once per test class, loads test data, and closes the browser at the end.
 *
 * Run headless (no visible browser, used on GitHub Actions):  mvn test -Dheadless=true
 */
public class BaseTest {

	protected WebDriver driver;

	protected String url = "https://practice.qabrains.com/";

	protected Properties dataProperties;

	private static final Path TEST_DATA_FILE = Paths.get("src", "main", "resources", "testdata.properties");

	@BeforeClass
	public void setUp() {
		dataProperties = loadTestData();

		// hide Selenium's internal warnings
		java.util.logging.Logger.getLogger("org.openqa.selenium").setLevel(java.util.logging.Level.SEVERE);

		startBrowser();
	}

	// opens Chrome with the standard settings and goes to the site
	protected void startBrowser() {
		driver = new ChromeDriver(chromeOptions());
		if (!isHeadless()) {
			driver.manage().window().maximize();
		}
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60)); // wait up to 60s for slow pages
		driver.get(url);
	}

	// starts a brand-new browser (used when a test needs a completely clean browser)
	protected void restartBrowser() {
		try {
			if (driver != null) {
				driver.quit();
			}
		} catch (Exception ignored) {
			// the old browser may already be gone
		}
		startBrowser();
	}

	// if Chrome crashed or was closed during the previous test, open a new one
	@BeforeMethod(alwaysRun = true)
	public void recoverBrowserIfCrashed() {
		try {
			driver.getWindowHandle();
		} catch (WebDriverException e) {
			System.out.println("Browser was closed or crashed - starting a new one");
			restartBrowser();
		}
	}

	@AfterClass(alwaysRun = true)
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}

	// used by the screenshot listener
	public WebDriver getDriver() {
		return driver;
	}

	private Properties loadTestData() {
		Properties properties = new Properties();
		try (Reader reader = new InputStreamReader(Files.newInputStream(TEST_DATA_FILE), StandardCharsets.UTF_8)) {
			properties.load(reader);
		} catch (IOException e) {
			throw new RuntimeException("Test data file not found: " + TEST_DATA_FILE.toAbsolutePath(), e);
		}
		return properties;
	}

	private boolean isHeadless() {
		return Boolean.parseBoolean(System.getProperty("headless", "false"));
	}

	private ChromeOptions chromeOptions() {
		ChromeOptions options = new ChromeOptions();
		if (isHeadless()) {
			options.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
		}
		return options;
	}
}
