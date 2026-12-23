/* NavbarTest.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun 11 12:00:04 CST 2020, Created by rudyhuang

Copyright (C) 2020 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.wcag;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

/**
 * @author rudyhuang
 */
public class NavbarTest extends WcagTestCase {
	@Test
	public void testNormalHorizontal() {
		connect();

		click(jq("@navbar:eq(0) @nav:contains(Item 1)"));
		waitResponse(true);
		getActions().sendKeys(Keys.RIGHT, Keys.SPACE).perform();
		waitResponse(true);
		verifyA11y();
	}

	@Test
	public void testNormalVertical() {
		connect();

		click(jq("@navbar:eq(1) @nav:contains(Item 1)"));
		waitResponse(true);
		getActions().sendKeys(Keys.DOWN, Keys.SPACE).perform();
		waitResponse(true);
		verifyA11y();
	}

	@Test
	public void testCollapsedHorizontal() {
		connect();

		click(jq("@navbar:eq(2) @nav:contains(Item 1)").eq(0).find("> [role=\"menuitem\"]"));
		waitResponse(true);
		getActions().sendKeys(Keys.DOWN, Keys.DOWN, Keys.SPACE).perform();
		waitResponse(true);
		assertNestedNavOpen();
		verifyA11y();
	}

	@Test
	public void testCollapsedVertical() {
		connect();

		click(jq("@navbar:eq(3) @nav:contains(Item 1)").eq(0).find("> [role=\"menuitem\"]"));
		waitResponse(true);
		getActions().sendKeys(Keys.RIGHT, Keys.DOWN, Keys.SPACE).perform();
		waitResponse(true);
		getActions().sendKeys(Keys.DOWN, Keys.SPACE).perform();
		waitResponse();
		assertNestedNavOpen();
		verifyA11y();
	}

	private void assertNestedNavOpen() {
		assertTrue(jq(".z-nav-popup .z-nav-open:contains(Item 1-2)").exists(), "the keys should have opened Item 1-2");
	}
}
