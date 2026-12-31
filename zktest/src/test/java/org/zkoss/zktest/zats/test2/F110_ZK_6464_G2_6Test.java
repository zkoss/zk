/* F110_ZK_6464_G2_6Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 17:12:40 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G2_6Test extends WebDriverTestCase {
	// Captured before the width writes were moved, under the default theme; one line per mesh.
	private static final String LOADED = """
			gmin n=288px tbl=286px/100%,286px/100%,286px/100% hd=73px,80px,73px,60px,0.001px bd=73px,80px,73px,60px ft=73px,80px,73px,60px,0.001px th=,,,, cave=,,, fc=,,,,
			lmin n=288px tbl=286px/100%,286px/100%,286px/100% hd=73px,80px,73px,60px,0.001px bd=73px,80px,73px,60px ft=73px,80px,73px,60px,0.001px th=,,,, cave=,,, fc=,,,,
			tmin n=312px tbl=310px/100%,310px/100%,310px/100% hd=97px,80px,73px,60px,0.001px bd=97px,80px,73px,60px ft=97px,80px,73px,60px,0.001px th=,,,60px, cave=,,, fc=,,,,
			gsbc n=600px tbl=598px/100%,592px/100%,592px/100% hd=198px,198px,0.001px,196px,6px bd=198px,198px,0.001px,196px ft=198px,198px,0.001px,196px,6px th=,,,, cave=,,, fc=,,,,
			lsbc n=600px tbl=598px/100%,592px/100%,592px/100% hd=198px,198px,0.001px,196px,6px bd=198px,198px,0.001px,196px ft=198px,198px,0.001px,196px,6px th=,,,, cave=,,, fc=,,,,
			tsbc n=600px tbl=598px/100%,592px/100%,592px/100% hd=234px,180px,0.001px,178px,6px bd=234px,180px,0.001px,178px ft=234px,180px,0.001px,178px,6px th=,,,, cave=,,, fc=,,,,
			gspan1 n=600px tbl=598px/100%,598px/100%,598px/100% hd=73px,452px,73px,0.001px bd=73px,452px,73px ft=73px,452px,73px,0.001px th=,,, cave=,, fc=,,,
			lspan1 n=600px tbl=598px/100%,598px/100%,598px/100% hd=73px,452px,73px,0.001px bd=73px,452px,73px ft=73px,452px,73px,0.001px th=,,, cave=,, fc=,,,
			tspan1 n=600px tbl=598px/100%,598px/100%,598px/100% hd=97px,428px,73px,0.001px bd=97px,428px,73px ft=97px,428px,73px,0.001px th=,,, cave=,, fc=,,,
			gfrz n=500px tbl=240px/100%,240px/100%,240px/100% hd=120px,0.001px,0px,120px,0.001px bd=120px,0.001px,0px,120px ft=120px,0.001px,0px,120px,0.001px th=,0.001px,0px,120px, cave=,,, fc=,0.001px,0px,120px,
			lfrz n=500px tbl=240px/100%,240px/100%,240px/100% hd=120px,0.001px,0px,120px,0.001px bd=120px,0.001px,0px,120px ft=120px,0.001px,0px,120px,0.001px th=,0.001px,0px,120px, cave=,,, fc=,,,,
			tfrz n=500px tbl=240px/100%,240px/100%,240px/100% hd=120px,0.001px,0px,120px,0.001px bd=120px,0.001px,0px,120px ft=120px,0.001px,0px,120px,0.001px th=120px,0.001px,0px,120px, cave=,,, fc=,,,,
			gfrzmin n=500px tbl=286px/100%,286px/100%,286px/100% hd=73px,80px,73px,60px,0.001px bd=73px,80px,73px,60px ft=73px,80px,73px,60px,0.001px th=,,,, cave=,,, fc=,,,,
			lfrzmin n=500px tbl=286px/100%,286px/100%,286px/100% hd=73px,80px,73px,60px,0.001px bd=73px,80px,73px,60px ft=73px,80px,73px,60px,0.001px th=,,,, cave=,,, fc=,,,,
			tfrzmin n=500px tbl=310px/100%,310px/100%,310px/100% hd=97px,80px,73px,60px,0.001px bd=97px,80px,73px,60px ft=97px,80px,73px,60px,0.001px th=,,,60px, cave=,,, fc=,,,,
			gflex n=500px tbl=100%/100%,100%/100%,100%/100% hd=,,100px,0px bd=132.672px,265.328px,100px ft=132.672px,265.328px,100px,0.001px th=,,, cave=,, fc=,,,
			lflex n=500px tbl=100%/100%,100%/100%,100%/100% hd=,,100px,0px bd=132.672px,265.328px,100px ft=132.672px,265.328px,100px,0.001px th=,,, cave=,, fc=,,,
			tflex n=500px tbl=100%/100%,100%/100%,100%/100% hd=,,100px,0px bd=132.672px,265.328px,100px ft=132.672px,265.328px,100px,0.001px th=,,100px, cave=,, fc=,,,
			""";
	private static final String ACTED = """
			gmin n=308px tbl=306px/100%,306px/100%,306px/100% hd=73px,80px,73px,80px,0.001px bd=73px,80px,73px,80px ft=73px,80px,73px,80px,0.001px th=73px,80px,73px,, cave=,,, fc=,,,,
			lmin n=308px tbl=306px/100%,306px/100%,306px/100% hd=73px,80px,73px,80px,0.001px bd=73px,80px,73px,80px ft=73px,80px,73px,80px,0.001px th=73px,80px,73px,, cave=,,, fc=,,,,
			tmin n=332px tbl=330px/100%,330px/100%,330px/100% hd=97px,80px,73px,80px,0.001px bd=97px,80px,73px,80px ft=97px,80px,73px,80px,0.001px th=97px,80px,73px,80px, cave=,,, fc=,,,,
			gsbc n=600px tbl=598px/100%,592px/100%,592px/100% hd=297px,0.001px,0.001px,295px,6px bd=297px,0.001px,0.001px,295px ft=297px,0.001px,0.001px,295px,6px th=,,,, cave=,,, fc=,,,,
			lsbc n=600px tbl=598px/100%,592px/100%,592px/100% hd=297px,0.001px,0.001px,295px,6px bd=297px,0.001px,0.001px,295px ft=297px,0.001px,0.001px,295px,6px th=,,,, cave=,,, fc=,,,,
			tsbc n=600px tbl=598px/100%,592px/100%,592px/100% hd=335px,0.001px,0.001px,257px,6px bd=335px,0.001px,0.001px,257px ft=335px,0.001px,0.001px,257px,6px th=,,,, cave=,,, fc=,,,,
			gspan1 n=600px tbl=700px/100%,700px/100%,700px/100% hd=73px,452px,73px,0.001px bd=73px,452px,73px ft=73px,452px,73px,0.001px th=,,, cave=,, fc=,,,
			lspan1 n=600px tbl=700px/100%,700px/100%,700px/100% hd=73px,452px,73px,0.001px bd=73px,452px,73px ft=73px,452px,73px,0.001px th=,,, cave=,, fc=,,,
			tspan1 n=600px tbl=700px/100%,700px/100%,700px/100% hd=97px,428px,73px,0.001px bd=97px,428px,73px ft=97px,428px,73px,0.001px th=,,, cave=,, fc=,,,
			gfrz n=450px tbl=448px/100%,448px/100%,448px/100% hd=120px,0.001px,0px,120px,0.001px bd=120px,0.001px,0px,120px ft=120px,0.001px,0px,120px,0.001px th=,0.001px,0px,120px, cave=,,, fc=,0.001px,0px,120px,
			lfrz n=450px tbl=448px/100%,448px/100%,448px/100% hd=120px,0.001px,0px,120px,0.001px bd=120px,0.001px,0px,120px ft=120px,0.001px,0px,120px,0.001px th=,0.001px,0px,120px, cave=,,, fc=,,,,
			tfrz n=450px tbl=240px/100%,240px/100%,240px/100% hd=120px,0.001px,0px,120px,0.001px bd=120px,0.001px,0px,120px ft=120px,0.001px,0px,120px,0.001px th=120px,0.001px,0px,120px, cave=,,, fc=,,,,
			gfrzmin n=500px tbl=206px/100%,206px/100%,206px/100% hd=73px,0.001px,73px,60px,0.001px bd=73px,0.001px,73px,60px ft=73px,0.001px,73px,60px,0.001px th=73px,80px,73px,, cave=,,, fc=,,,,
			lfrzmin n=500px tbl=206px/100%,206px/100%,206px/100% hd=73px,0.001px,73px,60px,0.001px bd=73px,0.001px,73px,60px ft=73px,0.001px,73px,60px,0.001px th=73px,80px,73px,, cave=,,, fc=,,,,
			tfrzmin n=500px tbl=230px/100%,230px/100%,230px/100% hd=97px,0.001px,73px,60px,0.001px bd=97px,0.001px,73px,60px ft=97px,0.001px,73px,60px,0.001px th=97px,80px,73px,60px, cave=,,, fc=,,,,
			gflex n=400px tbl=100%/100%,100%/100%,100%/100% hd=,,100px,0px bd=99.3281px,198.672px,100px ft=99.3281px,198.672px,100px,0.001px th=,,, cave=,, fc=,,,
			lflex n=400px tbl=100%/100%,100%/100%,100%/100% hd=,,100px,0px bd=99.3281px,198.672px,100px ft=99.3281px,198.672px,100px,0.001px th=,,, cave=,, fc=,,,
			tflex n=400px tbl=100%/100%,100%/100%,100%/100% hd=,,100px,0px bd=99.3281px,198.672px,100px ft=99.3281px,198.672px,100px,0.001px th=,,100px, cave=,, fc=,,,
			""";

	private static final String RECORD = """
			function () {
				var w = function (n) {return n ? n.style.width : '-';},
					all = function (ns) {return ns ? jq.map(jq.makeArray(ns), w).join(',') : '-';},
					table = function (t) {return t ? t.style.width + '/' + t.getAttribute('width') : '-';},
					out = [];
				jq('.z-grid, .z-listbox, .z-tree').each(function () {
					var m = zk.Widget.$(this), head = m.head, caves = [],
						footrow = m.efootrows && m.efootrows.rows[0];
					for (var h = head && head.firstChild; h; h = h.nextSibling)
						caves.push(w(h.$n('cave')));
					out.push(m.id + ' n=' + m.$n().style.width
						+ ' tbl=' + [m.eheadtbl, m.ebodytbl, m.efoottbl].map(table).join(',')
						+ ' hd=' + all(m.ehdfaker && m.ehdfaker.children)
						+ ' bd=' + all(m.ebdfaker && m.ebdfaker.children)
						+ ' ft=' + all(m.eftfaker && m.eftfaker.children)
						+ ' th=' + all(head && head.$n().cells)
						+ ' cave=' + caves.join(',')
						+ ' fc=' + all(footrow && footrow.cells));
				});
				return out.join('\\n') + '\\n';
			}()""";

	@Test
	public void test() {
		connect();
		sleep(500);
		assertEquals(LOADED, record("loaded"));
		click(jq("$act"));
		waitResponse();
		sleep(500);
		assertEquals(ACTED, record("acted"));
	}

	private String record(String name) {
		String record = getEval(RECORD);
		System.out.println(name + ":\n" + record);
		return record;
	}
}
