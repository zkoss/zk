/* F110_ZK_6464_G4_SetMoldTest.java

	Purpose:

	Description:

	History:
		Wed Dec 30 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.ForkJVMTestOnly;
import org.zkoss.zktest.zats.TabletWebDriverTestCase;

@ForkJVMTestOnly
public class F110_ZK_6464_G4_SetMoldTest extends TabletWebDriverTestCase {
	private static final String PAGE = "/test2/F110-ZK-6464-G4-SetMold.zul";

	private void open() {
		connect(PAGE);
		waitResponse();
		assertEquals("true", getEval("'' + zk.tabletUIEnabled"), "tablet UI must be on");
	}

	private void setMoldOnServer(String id) {
		eval("zk.Widget.$('$" + id + "').$n().zk6464 = 'old'");
		click(jq("$" + id + "Mold"));
		waitResponse();
	}

	private String marker(String id) {
		return getEval("'' + zk.Widget.$('$" + id + "').$n().zk6464");
	}

	private String mold(String id) {
		return getEval("zk.Widget.$('$" + id + "').getMold()");
	}

	@Test
	public void listedWidgetsRerenderInTheNewMold() {
		open();
		setMoldOnServer("cb");
		assertEquals("switch", mold("cb"));
		assertEquals("undefined", marker("cb"), "checkbox must re-render");
		assertEquals(1, jq("$cb.z-checkbox-switch").length());

		setMoldOnServer("pg");
		assertEquals("os", mold("pg"));
		assertEquals("undefined", marker("pg"), "paging must re-render");
		assertEquals(1, jq("$pg.z-paging-os").length());

		setMoldOnServer("grid");
		assertEquals("paging", mold("grid"));
		assertEquals("undefined", marker("grid"), "grid must re-render");
		assertEquals(1, jq("$grid .z-paging").length());
		assertNoJSError();
	}

	@Test
	public void unlistedWidgetDoesNotRerender() {
		open();
		eval("(function () {"
				+ "var w = zk.Widget.$('$cbtn'), old = w.setMold;"
				+ "w.setMold = function (m) { window.zk6464Sent = m; return old.apply(this, arguments); };"
				+ "}())");
		setMoldOnServer("cbtn");
		assertEquals("toolbar", getEval("window.zk6464Sent"), "the mold update must reach the combobutton");
		assertEquals("default", mold("cbtn"));
		assertEquals("old", marker("cbtn"), "combobutton must not re-render");
		assertNoJSError();
	}

	// Grid re-renders by a server invalidate, so call each class's client setMold directly
	@Test
	public void clientSetMoldOfEachListedClass() {
		open();
		assertEquals("", getEval("['zul.sel.Select', 'zul.mesh.MeshWidget', 'zul.grid.Grid', 'zul.wgt.Checkbox',"
				+ " 'zul.wgt.Toolbar', 'zul.box.Box', 'zul.sel.Optgroup', 'zul.mesh.Paging',"
				+ " 'zul.wgt.Toolbarbutton', 'zul.sel.Option'].filter(function (name) {"
				+ "	var w = {_mold: 'default', count: 0, rerender: function () { this.count++; }},"
				+ "		proto = zk.$import(name).prototype;"
				+ "	proto.setMold.call(w, 'x');"
				+ "	proto.setMold.call(w, 'x');"
				+ "	return w._mold != 'x' || w.count != 1;"
				+ "}).join()"), "classes whose setMold does not re-render once");
	}
}
