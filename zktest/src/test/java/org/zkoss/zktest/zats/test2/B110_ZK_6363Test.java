/* B110_ZK_6363Test.java

		Purpose:

		Description:

		History:
				Mon Dec 7 14:29:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6363Test extends WebDriverTestCase {
	private static final double TOLERANCE_PX = 1;

	@Test
	public void untitledExpandIconIsCentred() {
		connect();
		Rects north = rects("north"), south = rects("south"), east = rects("east");
		boolean northPainted = iconPaintedAtBarCentre("north"), southPainted = iconPaintedAtBarCentre("south");
		assertAll(
				() -> assertEquals((north.bar[0] + north.bar[1]) / 2, (north.icon[0] + north.icon[1]) / 2, TOLERANCE_PX,
						"north expand icon is off the collapsed bar's horizontal centre"),
				() -> assertEquals((south.bar[0] + south.bar[1]) / 2, (south.icon[0] + south.icon[1]) / 2, TOLERANCE_PX,
						"south expand icon is off the collapsed bar's horizontal centre"),
				() -> assertEquals((east.bar[2] + east.bar[3]) / 2, (east.icon[2] + east.icon[3]) / 2, TOLERANCE_PX,
						"east expand icon is off the collapsed bar's vertical centre"),
				() -> assertTrue(northPainted, "north expand icon is not painted at the collapsed bar's centre"),
				() -> assertTrue(southPainted, "south expand icon is not painted at the collapsed bar's centre"));
	}

	@Test
	public void titledExpandIconStaysBeforeTitle() {
		connect();
		for (String id : new String[] {"titledNorth", "titledSouth"}) {
			Rects r = rects(id);
			assertTrue(r.title[1] > r.title[0], id + " title must be shown");
			assertTrue(r.icon[1] <= r.title[0], id + " expand icon must sit before the title");
			assertTrue((r.icon[0] + r.icon[1]) / 2 < (r.bar[0] + r.bar[1]) / 2,
					id + " expand icon must stay at the leading side");
		}
	}

	private boolean iconPaintedAtBarCentre(String id) {
		return Boolean.parseBoolean(getEval("(function(){var w=zk.Widget.$('$" + id + "'),"
				+ "b=w.$n('colled').getBoundingClientRect();"
				+ "return document.elementsFromPoint(b.left+b.width/2,b.top+b.height/2).indexOf(w.$n('btned'))>=0;})()"));
	}

	private Rects rects(String id) {
		String[] parts = getEval("(function(){var w=zk.Widget.$('$" + id + "'),r=[];"
				+ "['colled','btned','title'].forEach(function(s){var b=w.$n(s).getBoundingClientRect();"
				+ "r.push(b.left,b.right,b.top,b.bottom);});return r.join(',');})()").split(",");
		double[] v = new double[parts.length];
		for (int i = 0; i < parts.length; i++)
			v[i] = Double.parseDouble(parts[i]);
		return new Rects(v);
	}

	// each rect is {left, right, top, bottom}
	private static class Rects {
		final double[] bar = new double[4];
		final double[] icon = new double[4];
		final double[] title = new double[4];

		Rects(double[] v) {
			System.arraycopy(v, 0, bar, 0, 4);
			System.arraycopy(v, 4, icon, 0, 4);
			System.arraycopy(v, 8, title, 0, 4);
		}
	}
}
