package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

/**
 * @see org.zkoss.zktest.zats.test2.B96_ZK_5252Test
 */
public class B96_ZK_5258Test extends WebDriverTestCase {
	@Test
	public void test() {
		connect();
		waitResponse();
		click(jq("@button"));
		waitResponse();
		assertEquals("true", getEval("jq('.z-textbox')[0] === document.activeElement"));
	}
}
