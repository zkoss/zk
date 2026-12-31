/* F110_ZK_6464_G4_SetMoldPageScriptTest.java

	Purpose:

	Description:

	History:
		Thu Dec 31 17:30:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G4_SetMoldPageScriptTest extends WebDriverTestCase {
	private void open() {
		connect();
		waitResponse();
		assertEquals("true false", getEval("zk.tabletUIEnabled + ' ' + zk.touchEnabled"));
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
	public void pageMounts() {
		open();
		for (String id : new String[] {"box", "cb", "pg", "grid"})
			assertTrue(jq("$" + id).exists(), id + " must be mounted");
		assertNoAnyError();
	}

	@Test
	public void setMoldRerendersInTheNewMold() {
		open();
		setMoldOnServer("box");
		assertEquals("vertical", mold("box"));
		assertEquals("undefined", marker("box"), "box must re-render");
		assertEquals(1, jq("$box.z-vbox").length());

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
		assertNoAnyError();
	}

	@Test
	public void clientSetMoldOfEachListedClass() {
		open();
		assertEquals("", getEval("['zul.sel.Select', 'zul.mesh.MeshWidget', 'zul.grid.Grid', 'zul.wgt.Checkbox',"
				+ " 'zul.wgt.Toolbar', 'zul.box.Box', 'zul.sel.Optgroup', 'zul.mesh.Paging',"
				+ " 'zul.wgt.Toolbarbutton', 'zul.sel.Option'].filter(function (name) {"
				+ "	var w = {_mold: 'default', count: 0, rerender: function () { this.count++; }},"
				+ "		proto = zk.$import(name).prototype;"
				+ "	try {"
				+ "		proto.setMold.call(w, 'x');"
				+ "		proto.setMold.call(w, 'x');"
				+ "	} catch (e) {"
				+ "		return true;"
				+ "	}"
				+ "	return w._mold != 'x' || w.count != 1;"
				+ "}).join()"), "classes whose setMold does not re-render once");
	}
}
