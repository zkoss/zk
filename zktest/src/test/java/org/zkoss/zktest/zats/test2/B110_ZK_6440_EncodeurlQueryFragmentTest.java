/* B110_ZK_6440_EncodeurlQueryFragmentTest.java

		Purpose:

		Description:

		History:
				Fri Dec 25 17:45:00 CST 2026, Created by jumperchen

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6440_EncodeurlQueryFragmentTest extends WebDriverTestCase {
	@Test
	public void encodeURLKeepsTheQueryAndTheFragment() {
		connect();
		waitResponse();
		assertEquals("p.zul?flag", getEval("zUtl.encodeURL('p.zul?flag')"));
		assertEquals("p.zul?a=b%3Dc", getEval("zUtl.encodeURL('p.zul?a=b=c')"));
		assertEquals("p.zul?x=1#top", getEval("zUtl.encodeURL('p.zul?x=1#top')"));
		assertEquals("p.zul?s=x%20y", getEval("zUtl.encodeURL('p.zul?s=x%20y')"));
		assertEquals("p.zul?name=John%20Doe&x=%3Cb%3E", getEval("zUtl.encodeURL('p.zul?name=John Doe&x=<b>')"));
		assertEquals("p.zul?q=it%27s", getEval("zUtl.encodeURL(\"p.zul?q=it's\")"));
	}

	@Test
	public void redirectKeepsTheQueryAndTheFragment() {
		connect();
		waitResponse();
		assertEquals("none", jq("$flag").text());
		click(jq("$btn"));
		// the browser leaves the page: read only after the target page has loaded
		sleep(3000);
		waitResponse();
		assertEquals("[]", jq("$flag").text());
		assertEquals("b=c", jq("$a").text());
		assertEquals("x y", jq("$s").text());
		assertEquals("it's", jq("$q").text());
		assertEquals("#top", getEval("location.hash"));
	}

	@Test
	public void secondRedirectToTheSameAddressKeepsThePageAlive() {
		connect();
		waitResponse();
		click(jq("$btn"));
		sleep(3000);
		waitResponse();
		// the address is already the target: the browser does not load the page again
		click(jq("$btn"));
		sleep(3000);
		waitResponse();
		assertEquals("?flag&a=b%3Dc&s=x%20y&q=it%27s#top", getEval("location.search + location.hash"));
		assertEquals("false", getEval("'' + !!zAu.disabledRequest"), "requests are still sent");
		click(jq("$ping"));
		waitResponse();
		assertEquals("pong", jq("$pong").text());
	}

	@Test
	public void redirectThatResolvesToTheSameAddressKeepsThePageAlive() {
		connect();
		waitResponse();
		click(jq("$btn"));
		sleep(3000);
		waitResponse();
		// "./" in front: the same address once the browser has resolved it
		click(jq("$dot"));
		sleep(3000);
		waitResponse();
		assertEquals("?flag&a=b%3Dc&s=x%20y&q=it%27s#top", getEval("location.search + location.hash"));
		assertEquals("false", getEval("'' + !!zAu.disabledRequest"), "requests are still sent");
		click(jq("$ping"));
		waitResponse();
		assertEquals("pong", jq("$pong").text());
	}

	@Test
	public void redirectFromTheRootThatResolvesToTheSameAddressLoadsThePageAgain() {
		connect();
		waitResponse();
		click(jq("$btn"));
		sleep(3000);
		waitResponse();
		eval("window.b110zkk4 = true");
		// "/./" in a path from the root: the same address once the browser has resolved it
		click(jq("$root"));
		sleep(3000);
		waitResponse();
		assertEquals("?flag&a=b%3Dc&s=x%20y&q=it%27s#top", getEval("location.search + location.hash"));
		assertEquals("undefined", getEval("typeof window.b110zkk4"), "the page is loaded again");
		click(jq("$ping"));
		waitResponse();
		assertEquals("pong", jq("$pong").text());
	}

	@Test
	public void urlFromTheRootWithoutAQueryStringChangesTheFragmentOnly() {
		connect();
		waitResponse();
		eval("window.b110zkk4 = true");
		// "/./" in a path from the root and no query string, as the href of a button passes it to zUtl.go
		eval("(function () { var p = location.pathname, i = p.lastIndexOf('/');"
				+ " zUtl.go(p.substring(0, i) + '/.' + p.substring(i) + '#x'); })()");
		sleep(3000);
		waitResponse();
		assertEquals("#x", getEval("location.hash"));
		assertEquals("boolean", getEval("typeof window.b110zkk4"), "the page is not loaded again");
		click(jq("$ping"));
		waitResponse();
		assertEquals("pong", jq("$pong").text());
	}
}
