/* F111_ZK_5836Test.java

		Purpose:

		Description:

		History:
				Wed May 13 23:58:23 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.zkoss.test.webdriver.WebDriverTestCase;

public class F111_ZK_5836Test extends WebDriverTestCase {

    @Test
    public void testHorizontalWheelScroll() {
        connect();
        waitResponse();

        assertTrue(jq(".z-frozen").exists());
        int scrollWidth = Integer.parseInt(getEval(body("$grid") + ".scrollWidth"));
        int clientWidth = Integer.parseInt(getEval(body("$grid") + ".clientWidth"));
        assertTrue(scrollWidth > clientWidth, "body must overflow horizontally");
        assertEquals(0, scrollLeft("$grid"));
        double frozenLeft = frozenCellLeft("$grid");

        wheel("$grid", 120, 0, false);
        int afterWheel = scrollLeft("$grid");
        assertTrue(afterWheel > 0,
                "scrollLeft should increase after wheel event with deltaX; got " + afterWheel);
        assertEquals(frozenLeft, frozenCellLeft("$grid"), 1, "frozen columns must stay pinned");

        wheel("$grid", 0, 80, true);
        int afterShiftWheel = scrollLeft("$grid");
        assertTrue(afterShiftWheel > afterWheel,
                "scrollLeft should increase further after Shift+vertical wheel; got " + afterShiftWheel);

        wheel("$grid", 2, 40, false);
        assertEquals(afterShiftWheel, scrollLeft("$grid"));
        assertEquals("false", getEval("window._zk5836Prevented"));
    }

    @Test
    public void testLegacyFrozen() {
        connect();
        waitResponse();

        double frozenLeft = frozenCellLeft("$grid2");
        wheel("$grid2", 120, 0, false);
        assertEquals(0, scrollLeft("$grid2"));
        assertTrue(Integer.parseInt(getEval("zk.$('$grid2').frozen.getStart()")) > 0);
        assertEquals(frozenLeft, frozenCellLeft("$grid2"), 1, "frozen columns must stay pinned");
    }

    @Test
    public void testTouchSwipe() {
        connect();
        waitResponse();

        double frozenLeft = frozenCellLeft("$grid");
        swipe("$grid", 400, 150, 392, 100);
        assertEquals(0, scrollLeft("$grid"));

        swipe("$grid", 400, 100, 250, 102);
        assertTrue(scrollLeft("$grid") > 0);
        assertEquals(frozenLeft, frozenCellLeft("$grid"), 1, "frozen columns must stay pinned");
    }

    @Test
    public void testMultiTouch() {
        connect();
        waitResponse();

        touch("$grid", "touchstart", 400, 100);
        touch("$grid", "touchstart", 400, 100, 300, 100);
        touch("$grid", "touchmove", 290, 100);
        waitResponse();
        assertEquals(0, scrollLeft("$grid"), "no jump measured from the lifted finger");

        touch("$grid", "touchmove", 190, 100);
        touch("$grid", "touchend");
        waitResponse();
        assertTrue(scrollLeft("$grid") > 0);
    }

    @Test
    public void testNestedScroller() {
        connect();
        waitResponse();

        wheelOn("jq('$inner')[0]", 60, 0, false);
        assertEquals(0, scrollLeft("$grid"));
        assertEquals("false", getEval("window._zk5836Prevented"));
    }

    @Test
    public void testDetachFrozen() {
        connect();
        waitResponse();

        click(jq("$detach"));
        waitResponse();
        assertEquals("auto", getEval(body("$grid") + ".style.overflowX"));
    }

    @Test
    public void testDetachReplacedFrozen() {
        connect();
        waitResponse();

        click(jq("$invalidate"));
        waitResponse();
        click(jq("$detach"));
        waitResponse();
        assertEquals("auto", getEval(body("$grid") + ".style.overflowX"));
    }

    @Test
    public void testNativeScrollKeepsSwipe() {
        connect();
        waitResponse();

        // a touchmove is not cancelable once the browser scrolls natively
        touch("$grid", "touchstart", 400, 100);
        touch("$grid", "touchmove", false, 250, 102);
        touch("$grid", "touchend");
        waitResponse();
        assertEquals(0, scrollLeft("$grid"));
    }

    @Test
    public void testSwipeAtEnd() {
        connect();
        waitResponse();

        eval("zk.$('$grid').frozen.$n('scrollX').scrollLeft = 100000");
        waitResponse();
        int end = scrollLeft("$grid");
        assertTrue(end > 0);
        touch("$grid", "touchstart", 400, 100);
        touch("$grid", "touchmove", 250, 102);
        assertEquals("false", getEval("window._zk5836Prevented"), "an outer container must get the swipe");
        touch("$grid", "touchend");
        waitResponse();
        assertEquals(end, scrollLeft("$grid"));
    }

    @Test
    public void testNestedFrozen() {
        connect();
        waitResponse();

        touch("$inner3", "touchstart", 400, 100);
        for (int x = 397; x >= 340; x -= 3)
            touch("$inner3", "touchmove", x, 100);
        touch("$inner3", "touchend");
        waitResponse();
        assertTrue(scrollLeft("$inner3") > 0);
        assertEquals(0, scrollLeft("$grid3"), "a slow swipe must not scroll the outer grid");
    }

    private static String body(String grid) {
        return "jq('" + grid + "').find('.z-grid-body')[0]";
    }

    private int scrollLeft(String grid) {
        return (int) Math.round(Double.parseDouble(getEval(body(grid) + ".scrollLeft")));
    }

    private double frozenCellLeft(String grid) {
        return Double.parseDouble(getEval("jq('" + grid + "').find('.z-row:first').children()[0]"
                + ".getBoundingClientRect().left"));
    }

    private void wheel(String grid, int deltaX, int deltaY, boolean shiftKey) {
        wheelOn(body(grid), deltaX, deltaY, shiftKey);
    }

    private void wheelOn(String node, int deltaX, int deltaY, boolean shiftKey) {
        eval("(function () {"
                + " var e = new WheelEvent('wheel', {deltaX: " + deltaX + ", deltaY: " + deltaY
                + ", deltaMode: 0, shiftKey: " + shiftKey + ", bubbles: true, cancelable: true});"
                + " " + node + ".dispatchEvent(e);"
                + " window._zk5836Prevented = e.defaultPrevented;"
                + " })()");
        waitResponse();
    }

    private void swipe(String grid, int fromX, int fromY, int toX, int toY) {
        touch(grid, "touchstart", fromX, fromY);
        touch(grid, "touchmove", toX, toY);
        touch(grid, "touchend");
        waitResponse();
    }

    private void touch(String grid, String type, int... points) {
        touch(grid, type, true, points);
    }

    private void touch(String grid, String type, boolean cancelable, int... points) {
        StringBuilder touches = new StringBuilder();
        for (int i = 0; i < points.length; i += 2)
            touches.append(i == 0 ? "" : ", ").append("new Touch({identifier: ").append(i / 2 + 1)
                    .append(", target: n, clientX: ").append(points[i])
                    .append(", clientY: ").append(points[i + 1]).append("})");
        eval("(function () {"
                + " var n = " + body(grid) + ", ts = [" + touches + "],"
                + " e = new TouchEvent('" + type + "', {bubbles: true, cancelable: " + cancelable + ","
                + " touches: ts, targetTouches: ts, changedTouches: ts});"
                + " n.dispatchEvent(e);"
                + " window._zk5836Prevented = e.defaultPrevented;"
                + " })()");
    }
}
