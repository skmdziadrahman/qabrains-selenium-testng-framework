package listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Runs a failed test one more time before reporting it as failed.
 * The site under test is live, so a slow page load can fail a test that is otherwise fine.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

	private static final int MAX_RETRIES = 1;
	private int retries = 0;

	@Override
	public boolean retry(ITestResult result) {
		if (retries < MAX_RETRIES) {
			retries++;
			System.out.println("Retrying " + result.getMethod().getMethodName() + " (attempt " + (retries + 1) + ")");
			return true;
		}
		return false;
	}
}
