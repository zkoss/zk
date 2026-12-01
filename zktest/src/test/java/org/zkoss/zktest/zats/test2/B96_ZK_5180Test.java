package org.zkoss.zktest.zats.test2;

import org.junit.jupiter.api.Test;
import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.Widget;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class B96_ZK_5180Test extends WebDriverTestCase {

	@Test
	public void test() {
		connect();

		final Widget bandbox = jq("@bandbox").toWidget();
		click(bandbox.$n("btn"));
		waitResponse();
		assertOpen(bandbox);

		final Widget datebox = jq("@datebox").toWidget();
		click(datebox.$n("btn"));
		waitResponse();
		assertOpen(bandbox);
		assertOpen(datebox);

		final Widget calendar = jq("@calendar").toWidget();
		click(calendar.$n("w0-p0"));
		waitResponse();
		assertOpen(bandbox);
		assertClosed(datebox);

		click(datebox.$n("btn"));
		waitResponse();
		assertOpen(bandbox);
		assertOpen(datebox);

		click(calendar.$n("left"));
		waitResponse();
		assertOpen(bandbox);
		assertOpen(datebox);

		click(calendar.$n("title"));
		waitResponse();
		assertOpen(bandbox);
		assertOpen(datebox);

		click(calendar.$n("y0"));
		waitResponse();
		assertOpen(bandbox);
		assertOpen(datebox);

		click(calendar.$n("m0"));
		waitResponse();
		assertOpen(bandbox);
		assertOpen(datebox);

		click(calendar.$n("w0-p0"));
		waitResponse();
		assertOpen(bandbox);
		assertClosed(datebox);
	}

	void assertOpen(Widget widget) {
		assertTrue(widget.is("open"));
	}

	void assertClosed(Widget widget) {
		assertFalse(widget.is("open"));
	}
}
