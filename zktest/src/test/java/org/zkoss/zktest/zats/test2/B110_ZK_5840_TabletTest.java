/* B110_ZK_5840_TabletTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 11:37:25 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.zkoss.zktest.zats.test2.B110_ZK_5840Test.PAGE;
import static org.zkoss.zktest.zats.test2.B110_ZK_5840Test.assertComboboxCloseResetsAriaExpanded;
import static org.zkoss.zktest.zats.test2.B110_ZK_5840Test.assertTreeAnchorLabelled;
import static org.zkoss.zktest.zats.test2.B110_ZK_5840Test.js;

import java.util.logging.Level;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
@Tag("WcagTestOnly")
public class B110_ZK_5840_TabletTest extends TabletWebDriverTestCase {
	private void open() {
		connect(PAGE);
		waitResponse();
		assertEquals("true", js(driver, "zk.touchEnabled && zk.tabletUIEnabled"), "touch and tablet UI must be on");
	}

	// a resource that fails to load is logged as SEVERE too; only script errors matter here
	private void assertNoScriptError() {
		assertEquals("0", js(driver, "jq('.z-error').length"), "ZK error box");
		for (LogEntry entry : driver.manage().logs().get(LogType.BROWSER)) {
			if (entry.getLevel().equals(Level.SEVERE) && !entry.getMessage().contains("Failed to load resource"))
				fail("script error in the browser console: " + entry.getMessage());
		}
	}

	@Test
	public void pageBindsWithoutScriptError() {
		open();
		assertNoScriptError();
	}

	@Test
	public void treeAnchorIsLabelled() {
		open();
		assertTreeAnchorLabelled(driver, "tree");
	}

	@Test
	public void legacyTreeAnchorIsLabelled() {
		open();
		assertEquals("true", js(driver, "zk.Widget.$('$legacy')._legacyBound"));
		assertTreeAnchorLabelled(driver, "legacy");
	}

	@Test
	public void comboboxCloseResetsAriaExpanded() {
		open();
		assertComboboxCloseResetsAriaExpanded(driver);
	}

	@Test
	public void dateboxTimeWheelsAreCreatedOncePerBind() {
		open();
		js(driver, "(function () {"
				+ "var c = window.zk5840 = {bar: {}, bind: {}};"
				+ "function count(proto, name, into) {"
				+ "	var old = proto[name];"
				+ "	proto[name] = function () { into[this.uuid] = (into[this.uuid] || 0) + 1; return old.apply(this, arguments); };"
				+ "}"
				+ "count(zul.db.Timebox.prototype, '_initBar', c.bar);"
				+ "count(zul.db.CalendarTime.prototype, 'bind_', c.bind);"
				+ "})()");
		String tm = "zk.Widget.$('$db')._tm.uuid";
		click(jq("$db").find(".z-datebox-button"));
		waitResponse();
		assertEquals("1", js(driver, "zk5840.bind[" + tm + "]"), "CalendarTime binds on the first open");
		assertEquals("1", js(driver, "zk5840.bar[" + tm + "]"), "time wheels after the first open");
		js(driver, "zk.Widget.$('$db').setOpen(false)");
		waitResponse();
		click(jq("$db").find(".z-datebox-button"));
		waitResponse();
		assertEquals(js(driver, "zk5840.bind[" + tm + "]"), js(driver, "zk5840.bar[" + tm + "]"), "time wheels per bind after reopening");
		assertNoScriptError();
	}
}
