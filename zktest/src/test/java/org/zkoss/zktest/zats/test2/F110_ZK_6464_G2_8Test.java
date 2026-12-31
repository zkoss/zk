/* F110_ZK_6464_G2_8Test.java

		Purpose:

		Description:

		History:
				Wed Dec 30 17:46:02 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class F110_ZK_6464_G2_8Test extends WebDriverTestCase {
	private static final String CE_MANAGER = "zul.UploadViewer.flman";
	private static final String EE_MANAGER = "zkmax.wgt.DropUploadViewer.fileManager";
	private static final String OPEN_PANEL = ".z-fileupload-manager.z-popup-open";

	@Test
	public void testUploadViewer() {
		connect();
		addUploadViewer("ce0", "a.txt");
		addUploadViewer("ce1", "b.txt");
		eval("ce0.viewer.update(30, 3000)");
		eval("ce1.viewer.update(70, 5000)");
		waitResponse();
		assertTrue(jq(OPEN_PANEL).exists());
		assertEquals(1, jq(OPEN_PANEL).length());
		assertRow(CE_MANAGER, "ce0", "a.txt:", "30", fileSize(3));
		assertRow(CE_MANAGER, "ce1", "b.txt:", "70", fileSize(5));
		eval("ce0.viewer.update(60, 3000)");
		assertRow(CE_MANAGER, "ce0", "a.txt:", "60", fileSize(3));
		assertPlacement(CE_MANAGER, "$btn");
		assertStaysOpenOnOutsideClick();
		assertRemove(CE_MANAGER);
	}

	@Test
	public void testDropUploadViewer() {
		connect();
		addDropUploadViewer("ee0", "a.txt", "b.txt");
		addDropUploadViewer("ee1", "c.txt");
		eval("ee0.viewer.update(512, 2048)");
		eval("ee1.viewer.update(300, 1000)");
		waitResponse();
		assertEquals(1, jq(OPEN_PANEL).length());
		// Dropupload's total argument is parseFloat of the size text, so NaN; recorded as rendered today.
		assertRow(EE_MANAGER, "ee0", "a.txt,b.txt:", "25", "NaN");
		assertRow(EE_MANAGER, "ee1", "c.txt:", "30", "NaN");
		assertEquals("number", getEval("typeof " + totalLabel(EE_MANAGER, "ee0") + ".getValue()"));
		assertPlacement(EE_MANAGER, "$drop");
		assertStaysOpenOnOutsideClick();
		assertRemove(EE_MANAGER);
	}

	@Test
	public void testPanelsUploadFirst() {
		connect();
		addUploadViewer("ce0", "a.txt");
		addDropUploadViewer("ee0", "b.txt");
		assertPanels();
	}

	@Test
	public void testPanelsDropUploadFirst() {
		connect();
		addDropUploadViewer("ee0", "b.txt");
		addUploadViewer("ce0", "a.txt");
		assertPanels();
	}

	private void assertPanels() {
		eval("ce0.viewer.update(10, 1024)");
		eval("ee0.viewer.update(512, 1024)");
		waitResponse();
		assertEquals(2, jq(OPEN_PANEL).length());
		assertEquals("false", getEval(CE_MANAGER + " === " + EE_MANAGER));
		assertEquals("z-fileupload-manager z-fileupload-manager",
				getEval(CE_MANAGER + ".getSclass() + ' ' + " + EE_MANAGER + ".getSclass()"));
		assertEquals("zul.wgt.Popup zkmax.wgt.DropUploadManager",
				getEval(CE_MANAGER + ".className + ' ' + " + EE_MANAGER + ".className"));
		assertEquals("true", getEval(CE_MANAGER + " instanceof zul.UploadManager"));
		assertEquals("true", getEval(EE_MANAGER + " instanceof zkmax.wgt.DropUploadManager"));
		assertEquals("false", getEval(CE_MANAGER + " instanceof zkmax.wgt.DropUploadManager"));
		assertRow(CE_MANAGER, "ce0", "a.txt:", "10", fileSize(1));
		assertRow(EE_MANAGER, "ee0", "b.txt:", "50", "NaN");
		// ZK-6464: the stated change of G2.8; a DropUploadManager is a zul.UploadManager
		assertEquals("true", getEval(EE_MANAGER + " instanceof zul.UploadManager"));
	}

	private void addUploadViewer(String name, String flnm) {
		eval("function () {var wgt = zk.$('$btn'), u = window." + name + " = {id: wgt.uuid + '_uplder_" + name
				+ "', flnm: '" + flnm + "', getWidget: function () {return wgt;},"
				+ " cancel: function () {u.viewer.destroy();}};"
				+ " u.viewer = new zul.UploadViewer(u, u.flnm);}()");
		waitForRow(CE_MANAGER, name);
	}

	private void addDropUploadViewer(String name, String... files) {
		eval("function () {var wgt = zk.$('$drop'), u = window." + name + " = {id: wgt.uuid + '_uplder_" + name
				+ "', file: '" + String.join(",", files) + "'.split(',').map(function (n) {return {name: n};}),"
				+ " getWidget: function () {return wgt;}, cancel: function () {u.viewer.destroy();}};"
				+ " u.viewer = new zkmax.wgt.DropUploadViewer(u, u.file);}()");
		waitForRow(EE_MANAGER, name);
	}

	private void waitForRow(String manager, String name) {
		String row = "!!(" + manager + " && " + manager + ".getFileItem(" + name + ".id))";
		for (int i = 0; i < 50 && !"true".equals(getEval(row)); i++)
			sleep(100);
		assertEquals("true", getEval(row), name);
	}

	private String row(String manager, String name) {
		return manager + ".getFileItem(" + name + ".id)";
	}

	private String totalLabel(String manager, String name) {
		return row(manager, name) + ".lastChild.previousSibling";
	}

	private void assertRow(String manager, String name, String label, String progress, String total) {
		String row = row(manager, name),
				nameLabel = row + ".firstChild",
				meter = row + ".firstChild.nextSibling.firstChild",
				totalLabel = totalLabel(manager, name);
		assertEquals(label + "|" + label, getEval(nameLabel + ".getValue() + '|' + " + nameLabel + ".$n().textContent"), name);
		assertEquals(progress, getEval(meter + ".getValue()"), name);
		assertEquals("z-fileupload-progress", getEval(meter + ".getSclass()"), name);
		assertEquals(total + "|" + total, getEval(totalLabel + ".getValue() + '|' + " + totalLabel + ".$n().textContent"), name);
	}

	private void assertRemove(String manager) {
		assertEquals(2, jq(".z-fileupload-manager .z-fileupload-remove").length());
		click(jq(".z-fileupload-manager .z-fileupload-remove:eq(0)"));
		waitResponse();
		assertEquals(1, jq(".z-fileupload-manager .z-fileupload-remove").length());
		assertTrue(jq(OPEN_PANEL).exists());
		click(jq(".z-fileupload-manager .z-fileupload-remove"));
		waitResponse();
		assertFalse(jq(".z-fileupload-manager .z-fileupload-remove").exists());
		assertFalse(jq(OPEN_PANEL).exists());
		assertEquals("false", getEval(manager + ".isOpen()"));
		assertEquals("true", getEval("!!" + manager + ".desktop"));
	}

	// after_start: below the anchor, left aligned
	private void assertPlacement(String manager, String anchor) {
		assertEquals("0,0", getEval("function () {var p = " + manager + ".$n().getBoundingClientRect(),"
				+ " a = zk.$('" + anchor + "').$n().getBoundingClientRect();"
				+ " return Math.round(p.top - a.bottom) + ',' + Math.round(p.left - a.left);}()"), anchor);
	}

	private void assertStaysOpenOnOutsideClick() {
		click(jq("$outside"));
		waitResponse();
		assertTrue(jq(OPEN_PANEL).exists(), "a click outside keeps the panel open");
	}

	private String fileSize(int kb) {
		return getEval("msgzk.FILE_SIZE + " + kb + " + msgzk.KBYTES");
	}
}
