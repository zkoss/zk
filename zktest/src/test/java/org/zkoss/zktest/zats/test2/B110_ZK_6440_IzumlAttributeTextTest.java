/* B110_ZK_6440_IzumlAttributeTextTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 19:00:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_IzumlAttributeTextTest extends WebDriverTestCase {
	// a package is loaded in the background: wait for what it brings, six seconds at most
	private void waitUntil(String js) {
		for (int i = 0; i < 60 && !"true".equals(getEval("'' + !!(" + js + ")")); i++)
			sleep(100);
	}

	@Test
	public void attributeElementOfIZUMLSetsItsText() {
		connect();
		waitResponse();
		click(jq("$btn"));
		waitResponse();
		waitUntil("zk.Widget.$('$host').nChildren");
		assertEquals("1", getEval("'' + zk.Widget.$('$host').nChildren"), "the label is created");
		assertEquals("hello iZUML", getEval("zk.Widget.$('$host').firstChild.getValue()"));
		assertEquals("hello iZUML", jq("$host").find(".z-label").text());
	}

	@Test
	public void getElementValueReadsTextAndCDATA() {
		connect();
		waitResponse();
		eval("zk.load('zk.xml')");
		waitUntil("zk.xml && zk.xml.Utl && zk.xml.Utl.parseXML");
		String js = "zk.xml.Utl.getElementValue(zk.xml.Utl.parseXML("
				+ "'<a>one <!-- a comment --><b>skipped</b><![CDATA[<two>]]></a>').documentElement)";
		assertEquals("one <two>", getEval(js));
	}
}
