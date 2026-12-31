/* B110_ZK_6464_G1SlideTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 15:17:30 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6464_G1SlideTest extends WebDriverTestCase {
	// the slide and anchor | per animate call: style | target | duration | the style after the animation
	private static final List<String> EXPECTED = List.of(
			"slideDown - | width: 100px; height: 0px; overflow: hidden; position: relative; | {\"height\":\"40px\"} | 250 | width: 100px; height: 40px;",
			"slideDown t | width: 100px; height: 0px; overflow: hidden; position: relative; | {\"height\":\"40px\"} | 250 | width: 100px; height: 40px;",
			"slideDown b | width: 100px; height: 0px; overflow: hidden; position: relative; top: 70px; | {\"height\":\"40px\",\"top\":\"30px\"} | 250 | width: 100px; height: 40px;",
			"slideDown l | width: 0px; height: 40px; overflow: hidden; position: relative; | {\"width\":\"100px\"} | 250 | width: 100px; height: 40px;",
			"slideDown r | width: 0px; height: 40px; overflow: hidden; position: relative; left: 120px; | {\"width\":\"100px\",\"left\":\"20px\"} | 250 | width: 100px; height: 40px;",
			"slideUp - | width: 100px; height: 40px; overflow: hidden; position: relative; | {\"height\":\"hide\"} | 250 | width: 100px; height: 40px; display: none;",
			"slideUp t | width: 100px; height: 40px; overflow: hidden; position: relative; | {\"height\":\"hide\"} | 250 | width: 100px; height: 40px; display: none;",
			"slideUp b | width: 100px; height: 40px; overflow: hidden; position: relative; | {\"height\":\"hide\",\"top\":\"70px\"} | 250 | width: 100px; height: 40px; display: none;",
			"slideUp l | width: 100px; height: 40px; overflow: hidden; position: relative; | {\"width\":\"hide\"} | 250 | width: 100px; height: 40px; display: none;",
			"slideUp r | width: 100px; height: 40px; overflow: hidden; position: relative; | {\"width\":\"hide\",\"left\":\"120px\"} | 250 | width: 100px; height: 40px; display: none;",
			"slideOut - | width: 100px; height: 40px; position: relative; | {\"top\":\"-10px\"} | 350 | width: 100px; height: 40px; display: none;",
			"slideOut t | width: 100px; height: 40px; position: relative; | {\"top\":\"-10px\"} | 350 | width: 100px; height: 40px; display: none;",
			"slideOut b | width: 100px; height: 40px; position: relative; | {\"top\":\"70px\"} | 350 | width: 100px; height: 40px; display: none;",
			"slideOut l | width: 100px; height: 40px; position: relative; | {\"left\":\"-80px\"} | 350 | width: 100px; height: 40px; display: none;",
			"slideOut r | width: 100px; height: 40px; position: relative; | {\"left\":\"120px\"} | 350 | width: 100px; height: 40px; display: none;",
			"slideIn - | width: 100px; height: 40px; position: relative; top: -10px; | {\"top\":\"30px\"} | 350 | width: 100px; height: 40px;",
			"slideIn t | width: 100px; height: 40px; position: relative; top: -10px; | {\"top\":\"30px\"} | 350 | width: 100px; height: 40px;",
			"slideIn b | width: 100px; height: 40px; position: relative; top: 70px; | {\"top\":\"30px\"} | 350 | width: 100px; height: 40px;",
			"slideIn l | width: 100px; height: 40px; position: relative; left: -80px; | {\"left\":\"20px\"} | 350 | width: 100px; height: 40px;",
			"slideIn r | width: 100px; height: 40px; position: relative; left: 120px; | {\"left\":\"20px\"} | 350 | width: 100px; height: 40px;",
			"queued | slideDown",
			"slideUp then slideDown | width: 100px; height: 40px; overflow: hidden; position: relative; | {\"height\":\"hide\"} | 250 || width: 100px; height: 0px; overflow: hidden; position: relative; | {\"height\":\"40px\"} | 250 | width: 100px; height: 40px;");

	@Test
	public void slideMethodsKeepTheirStylesTargetsAndDurations() {
		connect();
		waitResponse();
		click(jq("$run"));
		for (int i = 0; i < 100 && !"true".equals(getEval("'' + g1Slide.done")); i++)
			sleep(200);
		assertEquals(EXPECTED, Arrays.asList(getEval("g1Slide.lines.join('\\n')").split("\n")));
	}
}
