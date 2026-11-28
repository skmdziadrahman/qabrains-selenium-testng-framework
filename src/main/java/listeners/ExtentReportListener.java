package listeners;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

/**
 * Builds an HTML test report with a screenshot of EVERY test.
 *
 * After a run, open:  reports/TestReport.html
 * Screenshots are saved next to it in:  reports/screenshots/
 *
 * Registered in testng.xml. Works with any test class that has a public getDriver() method.
 */
public class ExtentReportListener implements ISuiteListener, ITestListener, IInvokedMethodListener {

	private static final Path REPORT_FOLDER = Paths.get("reports");
	private static final Path SCREENSHOT_FOLDER = REPORT_FOLDER.resolve("screenshots");
	private static final String REPORT_FILE = "TestReport.html";
	private static final String SCREENSHOT_ATTRIBUTE = "screenshotPath";

	private static ExtentReports extent;

	// ---------- whole run ----------

	@Override
	public void onStart(ISuite suite) {
		deleteOldScreenshots();

		ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_FOLDER.resolve(REPORT_FILE).toString());
		spark.config().setDocumentTitle("Automation Test Report");
		spark.config().setReportName(suite.getName());
		spark.config().setTheme(Theme.STANDARD);
		spark.config().setTimeStampFormat("dd MMM yyyy, hh:mm:ss a");

		extent = new ExtentReports();
		extent.attachReporter(spark);
		extent.setSystemInfo("Application", "https://practice.qabrains.com");
		extent.setSystemInfo("Browser", "Google Chrome");
		extent.setSystemInfo("Headless", System.getProperty("headless", "false"));
		extent.setSystemInfo("OS", System.getProperty("os.name"));
		extent.setSystemInfo("Java", System.getProperty("java.version"));
		extent.setSystemInfo("Tester", System.getProperty("user.name"));
	}

	@Override
	public void onFinish(ISuite suite) {
		if (extent != null) {
			extent.flush();
			System.out.println("HTML report: " + REPORT_FOLDER.resolve(REPORT_FILE).toAbsolutePath());
		}
	}

	// ---------- take the screenshot right after each test, before the browser is closed ----------

	@Override
	public void afterInvocation(IInvokedMethod method, ITestResult result) {
		if (method.isTestMethod()) {
			String path = takeScreenshot(result);
			if (path != null) {
				result.setAttribute(SCREENSHOT_ATTRIBUTE, path);
			}
		}
	}

	// ---------- write each result into the report ----------

	@Override
	public void onTestSuccess(ITestResult result) {
		ExtentTest test = createTest(result);
		test.log(Status.PASS, "Test passed");
		attachScreenshot(test, result, Status.PASS);
	}

	@Override
	public void onTestFailure(ITestResult result) {
		ExtentTest test = createTest(result);
		test.log(Status.FAIL, result.getThrowable());
		attachScreenshot(test, result, Status.FAIL);
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		ExtentTest test = createTest(result);
		if (result.wasRetried()) {
			// the first attempt failed and TestNG ran the test again
			test.log(Status.WARNING, "First attempt failed - the test was run again (see the next entry)");
			if (result.getThrowable() != null) {
				test.log(Status.WARNING, result.getThrowable());
			}
			attachScreenshot(test, result, Status.WARNING);
		} else {
			test.log(Status.SKIP, result.getThrowable() != null ? result.getThrowable().getMessage() : "Test skipped");
			attachScreenshot(test, result, Status.SKIP);
		}
	}

	// ---------- helpers ----------

	private ExtentTest createTest(ITestResult result) {
		String className = result.getTestClass().getRealClass().getSimpleName();
		String name = className + " - " + result.getMethod().getMethodName();
		if (result.getParameters().length > 0) {
			name += " " + Arrays.toString(result.getParameters());
		}
		String description = result.getMethod().getDescription();

		ExtentTest test = extent.createTest(name, description == null ? "" : description);
		test.assignCategory(className);
		test.getModel().setStartTime(new Date(result.getStartMillis()));
		test.getModel().setEndTime(new Date(result.getEndMillis()));
		return test;
	}

	private void attachScreenshot(ExtentTest test, ITestResult result, Status status) {
		Object path = result.getAttribute(SCREENSHOT_ATTRIBUTE);
		if (path == null) {
			path = takeScreenshot(result); // e.g. a skipped test that never ran
		}
		if (path == null) {
			test.log(Status.INFO, "No screenshot (browser was not available)");
			return;
		}
		try {
			test.log(status, "Screenshot", MediaEntityBuilder.createScreenCaptureFromPath(path.toString()).build());
		} catch (Exception e) {
			test.log(Status.INFO, "Could not attach screenshot: " + e.getMessage());
		}
	}

	// saves a PNG and returns its path relative to the report (e.g. "screenshots/LoginTest_login_....png")
	private String takeScreenshot(ITestResult result) {
		WebDriver driver = findDriver(result.getInstance());
		if (driver == null) {
			return null;
		}
		try {
			File image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
			String fileName = result.getTestClass().getRealClass().getSimpleName() + "_"
					+ result.getMethod().getMethodName() + "_"
					+ new SimpleDateFormat("HHmmss_SSS").format(new Date()) + ".png";
			Files.createDirectories(SCREENSHOT_FOLDER);
			Files.copy(image.toPath(), SCREENSHOT_FOLDER.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
			return "screenshots/" + fileName;
		} catch (IOException | RuntimeException e) {
			return null; // browser closed or crashed
		}
	}

	// calls getDriver() on the test class (works for every base class in these projects)
	private WebDriver findDriver(Object testInstance) {
		if (testInstance == null) {
			return null;
		}
		try {
			Method getDriver = testInstance.getClass().getMethod("getDriver");
			return (WebDriver) getDriver.invoke(testInstance);
		} catch (Exception e) {
			return null;
		}
	}

	private void deleteOldScreenshots() {
		File[] oldFiles = SCREENSHOT_FOLDER.toFile().listFiles();
		if (oldFiles != null) {
			for (File file : oldFiles) {
				file.delete();
			}
		}
	}
}
