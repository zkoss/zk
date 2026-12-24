/* B110_ZK_6406Test.java

		Purpose:

		Description:

		History:
				Tue Dec 22 18:52:43 CST 2026, Created by peggypeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import java.time.Duration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class B110_ZK_6406Test extends WebDriverTestCase {
	@Test
	public void testTooltip() {
		connect();

		for (String control : new String[] {"textbox", "combobox", "bandbox", "datebox", "timebox", "timepicker", "spinner",
				"doublespinner", "daterangebox", "button", "disabledToolbarbutton", "a", "checkbox", "switch", "toggle", "radio",
				"select", "combobutton", "tab", "listitem", "codeeditor", "rangeslider", "multislider"}) {
			getActions().moveToElement(toElement(jq("$" + control))).perform();
			waitForTip(true, control + ": the tooltip shows on hover");
			getActions().moveToElement(toElement(jq("@label:first"))).perform();
			waitForTip(false, control + ": the tooltip closes");
		}
	}

	@Test
	public void testClickOnDisabled() {
		connect();
		eval("zk.Widget.$('$tip').open = function () {}"); // the tooltip would cover the next control

		for (String part : new String[] {"$textbox", "$combobox .z-combobox-button", "$bandbox .z-bandbox-button",
				"$datebox .z-datebox-button", "$timebox .z-timebox-icon:first", "$spinner .z-spinner-icon:first",
				"$doublespinner .z-doublespinner-icon:first", "$daterangebox .z-daterangebox-button", "$button",
				"$disabledToolbarbutton", "$a", "$checkbox .z-checkbox-mold", "$checkbox .z-checkbox-content",
				"$switch .z-checkbox-mold", "$toggle .z-checkbox-mold", "$colorbox", "$selectbox",
				"$disabledPaging .z-paging-previous", "$timepicker .z-timepicker-button", "$radio input", "$radio .z-radio-content",
				"$select", "$combobutton .z-combobutton-content", "$combobutton .z-combobutton-button", "$tab .z-tab-text",
				"$tab .z-tab-icon", "$listitem .z-listcell-content:first", "$rangeslider .z-sliderbuttons-area",
				"$multislider .z-sliderbuttons-area", "$chosenbox", "$disabledCascader .z-cascader-icon"}) {
			click(jq(part));
			waitResponse(true);
			Assertions.assertEquals("", jq("$clicked").text(), part + " takes the click and does nothing");
		}
		for (String popup : new String[] {"combobox", "bandbox", "datebox", "timepicker", "daterangebox", "chosenbox", "cascader", "colorbox"})
			Assertions.assertFalse(jq(".z-" + popup + "-popup").isVisible(), popup + ": the popup stays closed");
		Assertions.assertFalse(jq("$combobuttonPopup").isVisible(), "combobutton: the popup stays closed");
		Assertions.assertTrue(jq("$tab").exists(), "the tab is not closed");
	}

	@Test
	public void testButtonInDisabledRow() {
		connect();

		click(jq("$rowButton"));
		waitResponse(true);
		Assertions.assertEquals("button in a row", jq("$clicked").text(), "a disabled row does not block the button in it");
		Assertions.assertEquals("1", jq("$rowButton").parents(".z-listitem").css("opacity"), "a disabled row does not fade the button in it");
	}

	@Test
	public void testClickOnLabelAndIcon() {
		connect();

		click(jq("$toolbarbutton .z-toolbarbutton-content"));
		waitResponse(true);
		Assertions.assertEquals("toolbarbutton", jq("$clicked").text(), "the label of the toolbarbutton takes the click");

		click(jq("$paging .z-icon-angle-right"));
		waitResponse(true);
		Assertions.assertEquals("2", jq("$paging .z-paging-input").val(), "the arrow of the paging button takes the click");

		click(jq("$menubar .z-icon-chevron-right"));
		waitResponse(true);
		Assertions.assertTrue(jq("$menubar .z-menubar-body").scrollLeft() > 0, "the arrow of the menubar takes the click");

		for (String header : new String[] {"listheader", "treecol"}) {
			click(jq("$" + header + " .z-" + header + "-sorticon"));
			waitResponse(true);
			Assertions.assertTrue(jq("$" + header + " .z-icon-caret-down").exists(), header + ": the sort arrow takes the click");
		}

		click(jq("$cascader .z-cascader-icon:first"));
		waitResponse(true);
		Assertions.assertTrue(jq(".z-cascader-popup").isVisible(), "the arrow of the cascader takes the click");

		click(jq("$menu .z-menu-icon"));
		waitResponse(true);
		Assertions.assertTrue(jq(".z-menupopup").isVisible(), "the arrow of the menu takes the click");
	}

	@Test
	public void testRangesliderMark() {
		connect();

		for (String slider : new String[] {"horizontal", "vertical"}) {
			eval("jq('$" + slider + "')[0].scrollIntoView({block: 'center'})");
			click(jq("$" + slider + " .z-rangeslider-mark-label:contains(40)"));
			waitResponse(true);
			Assertions.assertEquals("40", jq("$" + slider + " .z-sliderbuttons-tooltip:first").text(), slider + ": the mark takes the click");

			// between the marks 0 and 20: from 40 on, the area between the handles covers the track
			JQuery track = jq("$" + slider + " .z-rangeslider-track");
			boolean vertical = "vertical".equals(slider);
			getActions().moveToElement(toElement(track), vertical ? 0 : (int) (track.outerWidth() * -0.4),
					vertical ? (int) (track.outerHeight() * -0.4) : 0).click().perform();
			waitResponse(true);
			Assertions.assertNotEquals("40", jq("$" + slider + " .z-sliderbuttons-tooltip:first").text(), slider + ": the track takes the click");
		}
	}

	private void waitForTip(boolean visible, String message) {
		new WebDriverWait(driver, Duration.ofSeconds(5)).withMessage(message)
				.until(d -> jq("$tip").isVisible() == visible);
	}
}
