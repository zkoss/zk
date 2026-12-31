/* F110_ZK_6464_G3_RodScrollTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 14:18:17 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;
import org.zkoss.test.webdriver.ztl.JQuery;

public class F110_ZK_6464_G3_RodScrollTest extends WebDriverTestCase {
	private static final int SIZE = 1000;

	@Test
	public void testGrid() {
		start();
		scrollSteps("grid", "z-row");
	}

	@Test
	public void testListbox() {
		start();
		scrollSteps("listbox", "z-listitem");
	}

	@Test
	public void testGridReplaceModel() {
		start();
		replaceModel("grid", "z-row", "replaceGrid");
	}

	@Test
	public void testListboxReplaceModel() {
		start();
		replaceModel("listbox", "z-listitem", "replaceListbox");
	}

	@Test
	public void testListboxFocus() {
		start();
		JQuery item2 = jq("$listbox .z-listitem:eq(2)");
		assertEquals("item 2", item2.text().trim());
		click(item2);
		waitResponse();
		String clicked = focusState();

		View v = view("listbox", "z-listitem");
		scroll("listbox", "z-listitem", "item", "half", v.scrollHeight / 2);
		String half = focusState();
		scroll("listbox", "z-listitem", "item", "top", 0);
		String top = focusState();

		assertEquals(List.of("item 2|anchor", "none|anchor", "item 2|anchor"), List.of(clicked, half, top));
	}

	private void start() {
		connect();
		waitResponse();
		eval("zWatch.listen({onResponse: {onResponse: function () { window.zk6464Resp = performance.now(); }}})");
	}

	private void scrollSteps(String id, String rowCls) {
		View v = view(id, rowCls);
		assertView(v, "item", "initial");
		View half = scroll(id, rowCls, "item", "half", v.scrollHeight / 2);
		View end = scroll(id, rowCls, "item", "end", half.scrollHeight);
		assertEquals("item " + (SIZE - 1), end.last, id + " end: " + end);
		View top = scroll(id, rowCls, "item", "top", 0);
		double loadedEnd = top.rows * top.h - top.clientHeight;
		scroll(id, rowCls, "item", "loaded end", loadedEnd);
		scroll(id, rowCls, "item", "back up", loadedEnd / 2);
	}

	private void replaceModel(String id, String rowCls, String button) {
		scroll(id, rowCls, "item", "half", view(id, rowCls).scrollHeight / 2);
		eval("window.zk6464Resp = 0, window.zk6464Start = performance.now()");
		click(jq("$" + button));
		sleep(2000);
		waitResponse();
		View v = log(id, rowCls, "replace model");
		assertView(v, "new", id + " replaced");
	}

	private View scroll(String id, String rowCls, String prefix, String step, double top) {
		eval("function () { window.zk6464Resp = 0; window.zk6464Start = performance.now(); zk.$('$" + id
				+ "').ebody.scrollTop = " + Math.round(top) + "; }()");
		sleep(2000);
		waitResponse();
		View v = log(id, rowCls, step);
		assertView(v, prefix, id + " " + step);
		return v;
	}

	private View log(String id, String rowCls, String step) {
		View v = view(id, rowCls);
		System.out.println("ZK-6464 G3 " + id + " " + step + ": "
				+ getEval("window.zk6464Resp ? Math.round(window.zk6464Resp - window.zk6464Start) + ' ms' : 'no response'")
				+ ", " + v);
		return v;
	}

	private void assertView(View v, String prefix, String step) {
		String msg = step + ": " + v;
		assertTrue(v.h > 0, msg);
		assertTrue(v.first.startsWith(prefix + " "), msg);
		int n = Integer.parseInt(v.first.substring(prefix.length() + 1));
		int expected = (int) Math.floor(v.scrollTop / v.h);
		assertTrue(Math.abs(n - expected) <= 1, msg + ", expected the first row " + prefix + " " + expected + " +/- 1");
		assertEquals("", v.gap, msg);
		assertTrue(v.rows < SIZE, msg + ", ROD is off");
		assertFalse(v.loading, msg + ", still loading");
		assertEquals(SIZE * v.h, v.scrollHeight, v.h, msg);
	}

	private View view(String id, String rowCls) {
		return new View(getEval("function () { var b = zk.$('$" + id + "').ebody, br = b.getBoundingClientRect(),"
				+ " top = br.top + b.clientTop, bottom = top + b.clientHeight, sum = 0, n = 0, vis = [], gap = '', lf = '', ll = '';"
				+ " jq(b).find('." + rowCls + "').each(function () {"
				+ "  var t = jq(this).text().replace(/\\s+/g, ' ').trim(), r = this.getBoundingClientRect();"
				+ "  if (!/^(item|new) [0-9]+$/.test(t)) return;"
				+ "  n++; sum += r.height; lf = lf || t; ll = t;"
				+ "  if (r.bottom > top && r.top < bottom) vis.push({t: r.top, b: r.bottom, l: t}); });"
				+ " vis.sort(function (x, y) { return x.t - y.t; });"
				+ " if (!vis.length) gap = 'no labelled row in view';"
				+ " else if (vis[0].t > top + 1) gap = 'gap above ' + vis[0].l;"
				+ " for (var i = 1; !gap && i < vis.length; i++)"
				+ "  if (vis[i].t > vis[i - 1].b + 1) gap = 'gap above ' + vis[i].l;"
				+ " if (!gap && vis[vis.length - 1].b < bottom - 1) gap = 'gap below ' + vis[vis.length - 1].l;"
				+ " return [b.scrollTop, b.scrollHeight, b.clientHeight, n ? sum / n : 0, n,"
				+ "  vis.length ? vis[0].l : '', vis.length ? vis[vis.length - 1].l : '', gap, lf + '..' + ll,"
				+ "  jq(b).hasClass(zk.$('$" + id + "').$s('loading'))].join('|'); }()"));
	}

	private String focusState() {
		return getEval("function () { var w = zk.$('$listbox'), a = document.activeElement,"
				+ " f = jq(w.ebody).find('.z-listitem-focus').map(function () { return jq(this).text().trim(); }).get();"
				+ " return (f.length ? f.join(',') : 'none') + '|'"
				+ "  + (a == w.$n('a') ? 'anchor' : jq(a).closest('.z-listitem').length ? 'row' : 'neither'); }()");
	}

	private static final class View {
		final double scrollTop, scrollHeight, clientHeight, h;
		final int rows;
		final String first, last, gap;
		final boolean loading;
		private final String raw;

		View(String raw) {
			this.raw = raw;
			String[] f = raw.split("\\|", -1);
			scrollTop = Double.parseDouble(f[0]);
			scrollHeight = Double.parseDouble(f[1]);
			clientHeight = Double.parseDouble(f[2]);
			h = Double.parseDouble(f[3]);
			rows = Integer.parseInt(f[4]);
			first = f[5];
			last = f[6];
			gap = f[7];
			loading = Boolean.parseBoolean(f[9]);
		}

		@Override
		public String toString() {
			return "scrollTop|scrollHeight|clientHeight|h|rows|first|last|gap|loaded|loading = " + raw;
		}
	}
}
