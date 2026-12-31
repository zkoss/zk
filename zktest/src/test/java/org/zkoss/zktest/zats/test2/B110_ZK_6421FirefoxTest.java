/* B110_ZK_6421FirefoxTest.java

		Purpose:

		Description:

		History:
				Thu Dec 31 09:51:01 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.FirefoxWebDriverTestCase;

public class B110_ZK_6421FirefoxTest extends FirefoxWebDriverTestCase {
	@Test
	public void withoutAutodisable() {
		openByKeyboard("plain", 1, Keys.ENTER);
		closeModal();
		assertFocused("plain", "");
	}

	@Test
	public void withAutodisable() {
		openByKeyboard("auto", 2, Keys.ENTER);
		closeModal();
		assertFocused("auto", "");
	}

	@Test
	public void withAutodisableByMouse() {
		openPage();
		holdClick("$auto");
		closeModal();
		assertFocused("auto", "");
	}

	@Test
	public void checkbox() {
		openByKeyboard("cb", 3, Keys.SPACE);
		waitUntilCheckboxEnabled("cb");
		closeModal();
		assertFocused("cb", "-real");
	}

	@Test
	public void combobutton() {
		openPage();
		holdClick("$combo");
		closeModal();
		assertFocused("combo", "");
	}

	@Test
	public void anchorModal() {
		openPage();
		focus("anchor");
		getActions().sendKeys(Keys.ENTER).perform();
		waitResponse();
		closeModal();
		assertFocused("anchor", "");
	}

	@Test
	public void otherListedWidgetBlursOnce() {
		openSecondPage();
		click(jq("$src"));
		waitResponse();
		focus("other");
		tabAway();
		assertBlurCount("other", 1);
	}

	@Test
	public void clickedWidgetNotListedBlursOnce() {
		openSecondPage();
		click(jq("$src"));
		waitResponse();
		tabAway();
		assertBlurCount("src", 1);
	}

	@Test
	public void widgetEnabledByServerBlursOnce() {
		openSecondPage();
		click(jq("$perm"));
		waitResponse();
		click(jq("$enable"));
		waitResponse();
		assertLaterBlursOnce("perm");
	}

	@Test
	public void disablingItselfIsNotABlur() {
		openSecondPage();
		click(jq("$own"));
		waitResponse();
		assertBlurCount("own", 0);
		focus("own");
		tabAway();
		assertBlurCount("own", 1);
	}

	@Test
	public void anchorBlursAfterReenable() {
		openSecondPage();
		click(jq("$link"));
		waitResponse();
		tabAway();
		assertBlurCount("link", 1);
	}

	@Test
	public void anchorDisabledForGoodReportsNoBlur() {
		activateByKeyboard("permLink");
		tabAway();
		assertBlurCount("permLink", 0);
	}

	@Test
	public void toolbarbuttonDisabledForGoodReportsNoBlur() {
		openSecondPage();
		focus("permTb");
		// Enter clicks a Toolbarbutton only through za11y, which a RUN_WITHOUT_A11Y run leaves out
		eval("jq('$permTb')[0].click()");
		waitResponse();
		tabAway();
		assertBlurCount("permTb", 0);
	}

	@Test
	public void anchorReportsNoBlurWhileResponseIsPending() {
		openSecondPage();
		focus("slowLink");
		getActions().sendKeys(Keys.ENTER).perform();
		tabAway();
		assertBlurCount("slowLink", 0);
	}

	@Test
	public void checkboxDisablingItselfIsNotABlur() {
		openSecondPage();
		focusCheckbox("cbx");
		getActions().sendKeys(Keys.SPACE).perform();
		waitResponse();
		waitUntilCheckboxEnabled("cbx");
		assertBlurCount("cbx", 0);
		focusCheckbox("cbx");
		tabAway();
		assertBlurCount("cbx", 1);
	}

	@Test
	public void combobuttonDisablingItselfIsNotABlur() {
		openSecondPage();
		holdClick("$cbtn .z-combobutton-text");
		assertBlurCount("cbtn", 0);
		focus("cbtn");
		tabAway();
		assertBlurCount("cbtn", 1);
	}

	@Test
	public void focusMovedByServerAfterAutodisable() { // the steps of B96_ZK_4865Test
		connect("/test2/B96-ZK-4865.zul");
		click(jq("@button:eq(0)"));
		waitResponse();
		assertTrue(jq("$title").is(":focus"));
		click(jq("@button:eq(1)"));
		waitResponse();
		assertTrue(jq("$title").is(":focus"));
	}

	private void openPage() {
		connect("/test2/B110-ZK-6421.zul");
		waitResponse();
	}

	private void openSecondPage() {
		connect("/test2/B110-ZK-6421-2.zul");
		waitResponse();
	}

	private void activateByKeyboard(String id) {
		openSecondPage();
		focus(id);
		getActions().sendKeys(Keys.ENTER).perform();
		waitResponse();
	}

	private void openByKeyboard(String id, int tabs, Keys key) {
		openPage();
		for (int i = 0; i < tabs; i++)
			getActions().sendKeys(Keys.TAB).perform();
		assertFocused(id, "cb".equals(id) ? "-real" : "");
		getActions().sendKeys(key).perform();
		waitResponse();
	}

	// an instant click blurs while zk._cfByMD is still set, which hides the bug in Firefox
	private void holdClick(String selector) {
		getActions().clickAndHold(toElement(jq(selector))).pause(Duration.ofMillis(200)).release().perform();
		waitResponse();
	}

	private void closeModal() {
		click(jq("$close"));
		waitResponse();
		sleep(500); // the focus is restored by a timer
	}

	private void focus(String id) {
		eval("zk.Widget.$(jq('$" + id + "')).$n().focus()");
		sleep(200);
	}

	// a Checkbox takes the focus on its input, not on $n()
	private void focusCheckbox(String id) {
		eval("jq('$" + id + " input')[0].focus()");
		sleep(200);
	}

	// without onClick, a timer re-enables it
	private void waitUntilCheckboxEnabled(String id) {
		new WebDriverWait(driver, Duration.ofSeconds(5)).withMessage("the checkbox is enabled again")
				.until(d -> "false".equals(getEval("jq('$" + id + " input')[0].disabled")));
	}

	private void tabAway() {
		getActions().sendKeys(Keys.TAB).perform();
		waitResponse();
	}

	private void assertFocused(String id, String subId) {
		assertEquals(getEval("zk.Widget.$(jq('$" + id + "')).uuid") + subId,
				getEval("document.activeElement.id"), "the focused element");
	}

	private void assertLaterBlursOnce(String name) {
		focus(name);
		String before = blurLog();
		tabAway();
		String log = blurLog();
		for (String entry : new String[] {name + " blur", name + " client blur"})
			assertEquals(1, StringUtils.countMatches(log, entry) - StringUtils.countMatches(before, entry), log);
	}

	private String blurLog() {
		sleep(500);
		waitResponse();
		return getZKLog();
	}

	private void assertBlurCount(String name, int count) {
		String log = blurLog();
		assertEquals(count, StringUtils.countMatches(log, name + " blur"), log);
		assertEquals(count, StringUtils.countMatches(log, name + " client blur"), log);
	}
}
