/* B110_ZK_6437Test.java

	Purpose:

	Description:

	History:
		Wed Dec 23 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

@Tag("WcagTestOnly")
public class B110_ZK_6437Test extends WebDriverTestCase {
	private static final String NAV_POPUP = ".z-nav-popup";
	// longer than the onChanging delay and the popup's delayed close
	private static final Duration SETTLE = Duration.ofMillis(600);

	// the virtual pointer survives page loads and may already be over a nav
	private void connectAndParkPointer() {
		connect();
		waitResponse();
		hover("$away");
	}

	private void hover(String selector) {
		getActions().moveToElement(toElement(jq(selector))).perform();
		waitResponse();
	}

	// to the focused element: type(widget, ...) would focus the widget again and hide a lost focus
	private void press(CharSequence keys) {
		getActions().sendKeys(keys).pause(SETTLE).perform();
		waitResponse();
	}

	private JQuery link(String id) {
		return jq("$" + id).find("> [role=\"menuitem\"]");
	}

	@Test
	public void hoverAndEscapeLeaveTheFocusInTheTextbox() {
		connectAndParkPointer();
		click(jq("$plain"));
		press("abc");

		hover("$popupNav");
		assertTrue(jq(NAV_POPUP).isVisible(), "hovering a collapsed nav should open its popup");
		press("def");
		assertEquals("abcdef", jq("$plain").val(), "hover should not take the focus");

		press(Keys.ESCAPE);
		assertFalse(jq(NAV_POPUP).exists(), "Escape should close the popup");
		assertTrue(jq("$plain").is(":focus"), "closing the popup should not take the focus");
	}

	@Test
	public void badgeUpdateLeavesTheFocusInTheTextbox() {
		connectAndParkPointer();
		click(jq("$updater"));
		press("a");
		press("b");
		press("c");

		assertEquals("abc", jq("$updater").val(), "every character should arrive");
		assertEquals("abc", jq("$openNav").find(".z-nav-info").text());
		// past the collapsed navbar
		press(Keys.TAB);
		press(Keys.TAB);
		assertTrue(link("openNav").is(":focus"), "Tab should still reach the nav after its badge changed");
	}

	@Test
	public void navInsertedInFrontTakesOverTheOneTabStop() {
		connectAndParkPointer();
		click(jq("$addNav"));
		waitResponse();
		click(jq("$updater"));

		// past the collapsed navbar
		press(Keys.TAB);
		press(Keys.TAB);
		assertTrue(link("addedNav").is(":focus"), "Tab should reach the new first nav");
		press(Keys.TAB);
		assertTrue(jq(".native-field").is(":focus"), "the expanded navbar should have one Tab stop");
	}

	@Test
	public void navRemovedFromTheFrontHandsTheOneTabStopBack() {
		connectAndParkPointer();
		click(jq("$addNav"));
		waitResponse();
		click(jq("$removeNav"));
		waitResponse();
		assertFalse(jq("$addedNav").exists(), "the server should remove the added nav");
		click(jq("$updater"));

		// past the collapsed navbar
		press(Keys.TAB);
		press(Keys.TAB);
		assertTrue(link("openNav").is(":focus"), "Tab should reach the nav that is first again");
		press(Keys.TAB);
		assertTrue(jq(".native-field").is(":focus"), "the expanded navbar should have one Tab stop");
	}

	@Test
	public void hidingTheFrontNavHandsTheOneTabStopOn() {
		connectAndParkPointer();
		click(jq("$addNav"));
		waitResponse();
		click(jq("$toggleAddedNav"));
		waitResponse();
		assertFalse(jq("$addedNav").isVisible(), "the server should hide the added nav");
		click(jq("$updater"));

		// past the collapsed navbar
		press(Keys.TAB);
		press(Keys.TAB);
		assertTrue(link("openNav").is(":focus"), "Tab should reach the first visible nav");
		press(Keys.TAB);
		assertTrue(jq(".native-field").is(":focus"), "the expanded navbar should have one Tab stop");

		click(jq("$toggleAddedNav"));
		waitResponse();
		click(jq("$updater"));
		press(Keys.TAB);
		press(Keys.TAB);
		assertTrue(link("addedNav").is(":focus"), "Tab should reach the nav shown again in front");
		press(Keys.TAB);
		assertTrue(jq(".native-field").is(":focus"), "the expanded navbar should still have one Tab stop");
	}

	@Test
	public void arrowKeyAlongTheBarClosesThePopupItLeaves() {
		connectAndParkPointer();
		click(link("popupNav"));
		waitResponse();
		assertTrue(jq(NAV_POPUP).isVisible(), "the popup should be open");

		press(Keys.ARROW_DOWN);
		assertTrue(link("nextNav").is(":focus"), "the arrow key should move to the next icon");
		assertFalse(jq(NAV_POPUP).exists(), "the popup the focus left should be closed");
	}

	@Test
	public void arrowKeyIntoThePopupClosesTheHoveredOne() {
		connectAndParkPointer();
		// two textboxes come first
		press(Keys.TAB);
		press(Keys.TAB);
		press(Keys.TAB);
		press(Keys.ARROW_DOWN);
		assertTrue(link("nextNav").is(":focus"), "the arrow key should move to the next icon");

		hover("$popupNav");
		assertTrue(jq(NAV_POPUP).find("$popupChild").isVisible(), "the hovered popup should be open");
		press(Keys.ARROW_RIGHT);
		assertTrue(link("nextChild").is(":focus"), "the arrow key should enter the popup of the focused icon");
		assertEquals(1, jq(NAV_POPUP).length(), "the hovered popup should be closed");
		assertTrue(jq(NAV_POPUP).find("$nextChild").exists(), "the open popup should be the focused icon's");
	}

	@Test
	public void badgeUpdateLeavesTheFocusInTheNativeField() {
		connectAndParkPointer();
		click(link("openNav"));
		waitResponse();
		press(Keys.TAB);
		assertTrue(jq(".native-field").is(":focus"), "Tab should reach the native field");

		press("a");
		press("b");
		press("c");
		assertEquals("abc", jq(".native-field").val(), "every character should arrive");
		assertEquals("abc", jq("$openNav").find(".z-nav-info").text());
	}

	@Test
	public void badgeUpdateKeepsTheFocusOnTheNavReachedByTab() {
		connectAndParkPointer();
		// two textboxes and the collapsed navbar come first
		press(Keys.TAB);
		press(Keys.TAB);
		press(Keys.TAB);
		press(Keys.TAB);
		assertTrue(link("openNav").is(":focus"), "Tab should reach the nav");

		eval("zk.Widget.$('$openNav').setBadgeText('1')");
		waitResponse();
		assertEquals("1", jq("$openNav").find(".z-nav-info").text());
		assertTrue(link("openNav").is(":focus"), "the nav should keep the focus after its badge changed");
	}

	@Test
	public void badgeUpdateWithTheFocusInThePopupReturnsItToTheIcon() {
		connectAndParkPointer();
		press(Keys.TAB);
		press(Keys.TAB);
		press(Keys.TAB);
		press(Keys.ARROW_RIGHT);
		assertTrue(link("popupChild").is(":focus"), "the arrow key should enter the popup");

		eval("zk.Widget.$('$popupNav').setBadgeText('1')");
		waitResponse();
		assertTrue(link("popupNav").is(":focus"), "the focus of the closed popup should go to its icon");
	}

	@Test
	public void openNavDoesNotTakeTheFocusOnLoadAndTheArrowKeyEntersIt() {
		connectAndParkPointer();
		assertEquals("BODY", getEval("document.activeElement.tagName"), "nothing should be focused on load");

		// two textboxes and the collapsed navbar come first
		press(Keys.TAB);
		press(Keys.TAB);
		press(Keys.TAB);
		press(Keys.TAB);
		assertTrue(link("openNav").is(":focus"), "Tab should reach the nav");
		press(Keys.ARROW_RIGHT);
		assertTrue(link("closeItem").is(":focus"), "the arrow key should enter the open nav");
	}

	@Test
	public void focusStaysInTheNavOnBadgeUpdateAndReturnsToItOnClose() {
		connectAndParkPointer();
		click(jq("$badgeItem"));
		waitResponse();
		assertEquals("1", jq("$openNav").find(".z-nav-info").text());
		assertTrue(link("badgeItem").is(":focus"), "a badge update should keep the focus on the clicked item");

		click(jq("$closeItem"));
		waitResponse();
		assertFalse(jq("$closeItem").isVisible(), "the server should close the nav");
		assertTrue(link("openNav").is(":focus"), "the focus inside a closing nav should go to the nav");
	}

	@Test
	public void keysEnterAndLeaveTheClickedPopup() {
		connectAndParkPointer();
		click(link("popupNav"));
		waitResponse();
		assertTrue(jq(NAV_POPUP).isVisible(), "the popup should be open");
		assertTrue(link("popupNav").is(":focus"), "the clicked icon should have the focus");

		press(Keys.ARROW_RIGHT);
		assertTrue(link("popupChild").is(":focus"), "the arrow key should enter the popup");
		press(Keys.ESCAPE);
		assertFalse(jq(NAV_POPUP).exists(), "Escape should close the popup");
		assertTrue(link("popupNav").is(":focus"), "the focus should return to the icon");
	}
}
