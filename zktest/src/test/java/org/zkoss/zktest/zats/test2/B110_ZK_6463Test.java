/* B110_ZK_6463Test.java

	Purpose:

	Description:

	History:
		Wed Dec 30 13:06:21 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6463Test extends WebDriverTestCase {
	@Test
	public void testSplitAcrossForms() {
		assertNoTemplateExpression("<form><div>{</form><form>{constructor.constructor('alert(1)')()}</form>}",
				"CVE-2026-144292 and CVE-2026-140391");
	}

	@Test
	public void testSplitByRemovedElement() {
		assertNoTemplateExpression("<b><i>}<x></x>}{</i>{constructor.constructor('alert(1)')()}</b>}",
				"CVE-2026-140391");
	}

	private void assertNoTemplateExpression(String payload, String cve) {
		connect();
		waitResponse();
		// the brace pair only forms once the sanitized string is parsed again
		String text = getEval("(function () { var d = document.createElement('div');"
				+ " d.innerHTML = DOMPurify.sanitize(\"" + payload + "\", {SAFE_FOR_TEMPLATES: true});"
				+ " return d.textContent; })()");
		assertFalse(text.contains("{{") || text.contains("}}"), cve + ": a template expression survives: " + text);
	}
}
