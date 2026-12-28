/* B110_ZK_6440_PackageLoadErrorTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:20:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_PackageLoadErrorTest extends WebDriverTestCase {
	// the script fails after a network round trip: wait for the report, six seconds at most
	private void waitForTheReport() {
		for (int i = 0; i < 60 && !(jq(".z-error").exists() && "0".equals(getEval("'' + zk.loading"))); i++)
			sleep(100);
	}

	@Test
	public void missingPackageIsReportedAndNotWaitedFor() {
		connect();
		waitResponse();
		eval("zk.load('b110zkk3.nosuch')");
		waitForTheReport();
		assertEquals("0", getEval("'' + zk.loading"));
		assertTrue(jq(".z-error").exists(), "the failure is reported");
		assertEquals("false", getEval("'' + zk.isLoaded('b110zkk3.nosuch', true)"));
	}

	@Test
	public void missingNamedScriptIsReportedAndNotWaitedFor() {
		connect();
		waitResponse();
		eval("zk.loadScript('/b110-zk-k3-no-such-context/nosuch.js', 'b110zkk3.script')");
		waitForTheReport();
		assertEquals("0", getEval("'' + zk.loading"));
		assertTrue(jq(".z-error").exists(), "the failure is reported");
	}

	@Test
	public void clicksAreSentAfterAPackageOfANewComponentFailed() {
		aBrokenPackageDoesNotHaltTheEngine("breakDb");
	}

	@Test
	public void clicksAreSentAfterAPackageThatAnotherOneNeedsFailed() {
		aBrokenPackageDoesNotHaltTheEngine("breakInp");
	}

	@Test
	public void clicksAreSentAfterAPackageWithASyntaxError() {
		aBrokenPackageDoesNotHaltTheEngine("syntaxError");
	}

	@Test
	public void clicksAreSentAfterAnHtmlPageCameInsteadOfAPackage() {
		aBrokenPackageDoesNotHaltTheEngine("htmlPage");
	}

	@Test
	public void siblingsOfAWidgetThatCannotBeCreatedAppear() {
		connect();
		waitResponse();
		click(jq("$breakDb"));
		click(jq("$addGroup"));
		waitForTheReport();
		assertEquals("first last", jq("$host").text().replace('\u00a0', ' '));
		theEngineAnswers();
	}

	@Test
	public void siblingsOfAWidgetThatCannotBeBoundAppear() {
		connect();
		waitResponse();
		assertEquals("false", getEval("'' + zk.isLoaded('zul.db', true)"), "the package must not be loaded yet");
		click(jq("$addUnbindable"));
		waitForTheReport();
		assertEquals("sibling", jq("$host").text());
		theEngineAnswers();
	}

	@Test
	public void contentStaysWhenItCannotBeRedrawn() {
		connect();
		waitResponse();
		click(jq("$redrawBroken"));
		waitForTheReport();
		assertEquals("old content", jq("$kept").text().replace('\u00a0', ' '));
		theEngineAnswers();
	}

	@Test
	public void firstPageAppearsWithoutTheWidgetThatCannotBeCreated() {
		connect("/test2/B110-ZK-6440-PackageLoadError-first.zul");
		waitForTheReport();
		assertEquals("true", getEval("'' + !!zk.booted"));
		assertEquals("before the datebox", jq("$before").text());
		assertEquals("after the datebox", jq("$after").text());
		theEngineAnswers();
	}

	@Test
	public void firstPageAppearsAfterAScriptThatUsesAMissingPackage() {
		connect("/test2/B110-ZK-6440-PackageLoadError-script.zul");
		waitForTheReport();
		assertEquals("true", getEval("'' + !!zk.booted"));
		theEngineAnswers();
	}

	private void theEngineAnswers() {
		assertTrue(jq(".z-error").exists(), "the failure is reported");
		assertEquals("0 false", getEval("zk.loading + ' ' + !!zk.mounting"), "nothing is waited for any more");
		eval("jq('.z-error').remove()");
		click(jq("$check"));
		waitResponse();
		assertEquals("alive", jq("$out").text());
	}

	private void aBrokenPackageDoesNotHaltTheEngine(String breakIt) {
		connect();
		waitResponse();
		assertEquals("false,false", getEval("zk.isLoaded('zul.db', true) + ',' + zk.isLoaded('zul.inp', true)"),
				"the page must not have loaded the packages of a datebox yet");
		click(jq("$" + breakIt));
		click(jq("$add"));
		waitForTheReport();
		theEngineAnswers();

		click(jq("$repair"));
		click(jq("$add"));
		waitResponse();
		for (int i = 0; i < 60 && !jq("@datebox").exists(); i++)
			sleep(100);
		assertTrue(jq("@datebox").exists(), "the packages are loaded again when they are needed");
		assertFalse(jq(".z-error").exists());
	}

	@Test
	public void missingPackageIsReportedBeforeTheMessagesAreLoaded() {
		connect();
		waitResponse();
		eval("window.msgzk = undefined");
		eval("zk.load('b110zkk3.early')");
		waitForTheReport();
		assertEquals("0", getEval("'' + zk.loading"));
		assertTrue(jq(".z-error").exists(), "the failure is reported");
		assertTrue(jq(".z-error").text().contains("b110zkk3"), "the report names the script");
	}
}
