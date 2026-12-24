/* B110_ZK_6415Test.java

		Purpose:

		Description:

		History:
				Tue Dec 15 13:18:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6415Test extends WebDriverTestCase {
	@Test
	public void firstColumnKeepsItsWidthWhileSliding() {
		connect();
		// one sample per frame for 2s: "w" while the slide wrapper is present, "d" after, then the cave width
		eval("(function(){window._frames=[];var t=performance.now();(function s(){"
				+ "var c=document.querySelector('.z-cascader-popup .z-cascader-cave');"
				+ "if(c&&c.getBoundingClientRect().height>0)"
				+ "_frames.push((c.closest('.ui-effects-wrapper')?'w':'d')+c.getBoundingClientRect().width);"
				+ "if(performance.now()-t<2000)requestAnimationFrame(s);})();})()");
		click(jq("@cascader"));
		waitResponse();
		sleep(2100);
		List<Double> during = new ArrayList<>(), after = new ArrayList<>();
		for (String f : getEval("_frames.join(',')").split(","))
			(f.charAt(0) == 'w' ? during : after).add(Double.parseDouble(f.substring(1)));
		assertFalse(during.isEmpty(), "frames sampled while the popup slides");
		assertFalse(after.isEmpty(), "frames sampled after the slide");
		double last = after.get(after.size() - 1);
		for (double w : during)
			assertEquals(last, w, 1, "first column width while sliding");
	}
}
