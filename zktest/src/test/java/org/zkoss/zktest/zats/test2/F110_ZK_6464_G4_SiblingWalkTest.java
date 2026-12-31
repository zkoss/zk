/* F110_ZK_6464_G4_SiblingWalkTest.java

	Purpose:

	Description:

	History:
		Wed Dec 30 18:03:26 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import org.zkoss.test.webdriver.WebDriverTestCase;

@Tag("WcagTestOnly")
public class F110_ZK_6464_G4_SiblingWalkTest extends WebDriverTestCase {
	private static final Map<String, Keys> KEYS = Map.of("ArrowLeft", Keys.ARROW_LEFT, "ArrowRight", Keys.ARROW_RIGHT,
			"ArrowUp", Keys.ARROW_UP, "ArrowDown", Keys.ARROW_DOWN, "Enter", Keys.ENTER, "Space", Keys.SPACE);

	// Each line is "<start> <key> -> <focus afterwards>[ prevented][ onKeyDown(<toolbar>)]": the start is a widget id, or id-part for $n(part)
	private void assertWalks(String... lines) {
		List<String> actual = new ArrayList<>();
		for (String line : lines) {
			String[] press = line.substring(0, line.indexOf(" -> ")).split(" ");
			assertEquals(press[0], getEval("g42.focus('" + press[0] + "')"), "focus " + press[0]);
			getActions().sendKeys(KEYS.get(press[1])).perform();
			waitResponse();
			actual.add(press[0] + " " + press[1] + " -> " + getEval("g42.record()"));
		}
		assertEquals(String.join("\n", lines), String.join("\n", actual));
	}

	private void open() {
		connect();
		waitResponse();
	}

	@Test
	public void toolbar() {
		open();
		assertWalks(
				"ta1 ArrowLeft -> ta5 prevented",
				"ta1 ArrowRight -> ta3 prevented",
				"ta1 ArrowUp -> ta5 prevented",
				"ta1 ArrowDown -> ta3 prevented",
				"ta5 ArrowLeft -> ta3 prevented",
				"ta5 ArrowRight -> ta1 prevented",
				"ta5 ArrowUp -> ta3 prevented",
				"ta5 ArrowDown -> ta1 prevented",
				"to1 ArrowLeft -> to1 prevented",
				"to1 ArrowRight -> to1 prevented",
				"to1 ArrowUp -> to1 prevented",
				"to1 ArrowDown -> to1 prevented",
				"ts1 ArrowLeft -> ts1 prevented",
				"ts1 ArrowRight -> ts1 prevented",
				"ts1 ArrowUp -> ts1 prevented",
				"ts1 ArrowDown -> ts1 prevented",
				"tn1 ArrowLeft -> tn3 prevented",
				"tn1 ArrowRight -> tnd prevented",
				"tn1 ArrowUp -> tn3 prevented",
				"tn1 ArrowDown -> tnd prevented",
				"tnb1 ArrowLeft -> tn3 prevented",
				"tnb1 ArrowRight -> tnb2 prevented",
				"tnb1 ArrowUp -> tn3 prevented",
				"tnb1 ArrowDown -> tnb2 prevented",
				"tnb2 ArrowLeft -> tnb1 prevented",
				"tnb2 ArrowRight -> tn1 prevented",
				"tnb2 ArrowUp -> tnb1 prevented",
				"tnb2 ArrowDown -> tn1 prevented",
				"tn3 ArrowLeft -> tnd prevented",
				"tn3 ArrowRight -> tn1 prevented",
				"tn3 ArrowUp -> tnd prevented",
				"tn3 ArrowDown -> tn1 prevented");
	}

	// ZK-6443: the walk used to loop forever here; the toolbar now handles the key as if it had no child
	@Test
	public void toolbarWithNoAcceptedChildStops() {
		open();
		assertWalks(
				"tx1 ArrowLeft -> tx1 onKeyDown(tbX)",
				"tx1 ArrowRight -> tx1 onKeyDown(tbX)",
				"txb ArrowLeft -> txb onKeyDown(tbXN)",
				"txb ArrowRight -> txb onKeyDown(tbXN)");
	}

	@Test
	public void tab() {
		open();
		assertWalks(
				"tA1 ArrowLeft -> tA5 prevented",
				"tA1 ArrowRight -> tA3 prevented",
				"tA1 ArrowUp -> tA1",
				"tA1 ArrowDown -> tA1",
				"tA5 ArrowLeft -> tA3 prevented",
				"tA5 ArrowRight -> tA1 prevented",
				"tA5 ArrowUp -> tA5",
				"tA5 ArrowDown -> tA5",
				"tO1 ArrowLeft -> tO1 prevented",
				"tO1 ArrowRight -> tO1 prevented",
				"tO1 ArrowUp -> tO1",
				"tO1 ArrowDown -> tO1",
				"tS1 ArrowLeft -> tS1 prevented",
				"tS1 ArrowRight -> tS1 prevented",
				"tS1 ArrowUp -> tS1",
				"tS1 ArrowDown -> tS1");
	}

	@Test
	public void meshHeaderAndCell() {
		open();
		assertWalks(
				"gc1 ArrowLeft -> gc1 prevented",
				"gc1 ArrowRight -> gc3 prevented",
				"gc3 ArrowLeft -> gc1 prevented",
				"gc3 ArrowRight -> gc5 prevented",
				"gc5 ArrowLeft -> gc3 prevented",
				"gc5 ArrowRight -> gc5 prevented",
				"go1 ArrowLeft -> go1 prevented",
				"go1 ArrowRight -> go1 prevented",
				"lc1 ArrowLeft -> lc1",
				"lc1 ArrowRight -> lc2",
				"lc3 ArrowLeft -> lc2",
				"lc3 ArrowRight -> lc3",
				"tce1 ArrowRight -> tce2",
				"tce3 ArrowLeft -> tce2",
				"tce3 ArrowRight -> tce3");
	}

	@Test
	public void listheaderCheckmark() {
		open();
		assertWalks(
				"lh1 ArrowLeft -> lh1-cm",
				"lh1-cm ArrowLeft -> lh1-cm",
				"lh1-cm ArrowRight -> lh1",
				"lh1-cm Enter -> lh1-cm");
		assertEquals("1", getEval("jq('@listitem.z-listitem-selected').length"));
		assertWalks("lh1-cm Space -> lh1-cm");
		assertEquals("0", getEval("jq('@listitem.z-listitem-selected').length"));
		assertWalks(
				"lh1 ArrowRight -> lh3 prevented",
				"lh3 ArrowLeft -> lh1 prevented",
				"lh3 ArrowRight -> lh3 prevented");
	}

	@Test
	public void treecolCheckmark() {
		open();
		assertWalks(
				"tc1 ArrowLeft -> tc1-cm",
				"tc1-cm ArrowLeft -> tc1-cm",
				"tc1-cm ArrowRight -> tc1",
				"tc1-cm Enter -> tc1-cm");
		assertEquals("1", getEval("jq('@treerow.z-treerow-selected').length"));
		assertWalks("tc1-cm Space -> tc1-cm");
		assertEquals("0", getEval("jq('@treerow.z-treerow-selected').length"));
		assertWalks(
				"tc1 ArrowRight -> tc3 prevented",
				"tc3 ArrowLeft -> tc1 prevented",
				"tc3 ArrowRight -> tc3 prevented");
	}

	@Test
	public void orgitem() {
		open();
		assertWalks(
				"o1 ArrowLeft -> o1",
				"o1 ArrowRight -> o3 prevented",
				"o3 ArrowLeft -> o1 prevented",
				"o3 ArrowRight -> o4 prevented",
				"o5 ArrowLeft -> o4 prevented",
				"o5 ArrowRight -> o5",
				"oRoot ArrowLeft -> oRoot",
				"oRoot ArrowRight -> oRoot",
				"oRoot ArrowDown -> o1 prevented");
	}

	@Test
	public void linelayout() {
		open();
		assertWalks(
				"ll ArrowLeft -> la2 prevented",
				"ll ArrowRight -> la2 prevented",
				"ll ArrowUp -> la2 prevented",
				"ll ArrowDown -> la2 prevented",
				"ll-focus ArrowLeft -> la2 prevented",
				"ll-focus ArrowRight -> la2 prevented",
				"ll-focus ArrowUp -> la2 prevented",
				"ll-focus ArrowDown -> la2 prevented",
				"la1 ArrowLeft -> la2 prevented",
				"la1 ArrowRight -> lc prevented",
				"la1 ArrowUp -> la2 prevented",
				"la1 ArrowDown -> lc prevented",
				"la2 ArrowLeft -> la2",
				"la2 ArrowRight -> la1 prevented",
				"la2 ArrowUp -> la2",
				"la2 ArrowDown -> la1 prevented",
				"ld2 ArrowLeft -> lc prevented",
				"ld2 ArrowRight -> ld2 prevented",
				"ld2 ArrowUp -> lc prevented",
				"ld2 ArrowDown -> ld2 prevented",
				"le1 ArrowLeft -> ld2 prevented",
				"le1 ArrowRight -> le2 prevented",
				"le1 ArrowUp -> ld2 prevented",
				"le1 ArrowDown -> le2 prevented",
				"le2 ArrowLeft -> le1 prevented",
				"le2 ArrowRight -> le2",
				"le2 ArrowUp -> le1 prevented",
				"le2 ArrowDown -> le2",
				"llO ArrowLeft -> lo1 prevented",
				"llO ArrowRight -> lo1 prevented",
				"llO ArrowUp -> lo1 prevented",
				"llO ArrowDown -> lo1 prevented",
				"lo1 ArrowLeft -> lo1",
				"lo1 ArrowRight -> lo1",
				"lo1 ArrowUp -> lo1",
				"lo1 ArrowDown -> lo1");
	}

	@Test
	public void navbar() {
		open();
		assertWalks(
				"n1-a ArrowLeft -> n5-a prevented",
				"n1-a ArrowRight -> n3-a prevented",
				"n1-a ArrowUp -> n5-a prevented",
				"n1-a ArrowDown -> n1-a prevented",
				"n3-a ArrowLeft -> n1-a prevented",
				"n3-a ArrowRight -> n4-a prevented",
				"n3-a ArrowUp -> n1-a prevented",
				"n3-a ArrowDown -> n3-a prevented",
				"n5-a ArrowLeft -> n4-a prevented",
				"n5-a ArrowRight -> n1-a prevented",
				"n5-a ArrowUp -> n4-a prevented",
				"n5-a ArrowDown -> n5-a prevented",
				"no1-a ArrowLeft -> no1-a prevented",
				"no1-a ArrowRight -> no1-a prevented",
				"no1-a ArrowUp -> no1-a prevented",
				"no1-a ArrowDown -> no1-a prevented",
				"ns1-a ArrowLeft -> ns1-a prevented",
				"ns1-a ArrowRight -> ns1-a prevented",
				"ns1-a ArrowUp -> ns1-a prevented",
				"ns1-a ArrowDown -> ns1-a prevented");
	}

	@Test
	public void fisheye() {
		open();
		assertWalks(
				"f1 ArrowLeft -> f5 prevented",
				"f1 ArrowRight -> f3 prevented",
				"f1 ArrowUp -> f5 prevented",
				"f1 ArrowDown -> f3 prevented",
				"f5 ArrowLeft -> f3 prevented",
				"f5 ArrowRight -> f1 prevented",
				"f5 ArrowUp -> f3 prevented",
				"f5 ArrowDown -> f1 prevented",
				"fo1 ArrowLeft -> fo1 prevented",
				"fo1 ArrowRight -> fo1 prevented",
				"fo1 ArrowUp -> fo1 prevented",
				"fo1 ArrowDown -> fo1 prevented",
				"fs1 ArrowLeft -> fs1 prevented",
				"fs1 ArrowRight -> fs1 prevented",
				"fs1 ArrowUp -> fs1 prevented",
				"fs1 ArrowDown -> fs1 prevented");
	}

	@Test
	public void stepbar() {
		open();
		assertWalks(
				"s1-content ArrowLeft -> s5-content prevented",
				"s1-content ArrowRight -> s3-content prevented",
				"s1-content ArrowUp -> s5-content prevented",
				"s1-content ArrowDown -> s3-content prevented",
				"s5-content ArrowLeft -> s3-content prevented",
				"s5-content ArrowRight -> s1-content prevented",
				"s5-content ArrowUp -> s3-content prevented",
				"s5-content ArrowDown -> s1-content prevented",
				"so1-content ArrowLeft -> so1-content prevented",
				"so1-content ArrowRight -> so1-content prevented",
				"so1-content ArrowUp -> so1-content prevented",
				"so1-content ArrowDown -> so1-content prevented",
				"ss1-content ArrowLeft -> ss1-content prevented",
				"ss1-content ArrowRight -> ss1-content prevented",
				"ss1-content ArrowUp -> ss1-content prevented",
				"ss1-content ArrowDown -> ss1-content prevented");
	}
}
