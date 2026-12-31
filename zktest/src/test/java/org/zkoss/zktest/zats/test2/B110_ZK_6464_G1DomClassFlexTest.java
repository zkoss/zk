/* B110_ZK_6464_G1DomClassFlexTest.java

		Purpose:

		Description:

		History:
				Wed Dec 30 14:50:35 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import org.zkoss.test.webdriver.WebDriverTestCase;

public class B110_ZK_6464_G1DomClassFlexTest extends WebDriverTestCase {
	private static final List<String> FLEX_CLASSES =
			List.of("z-flex", "z-flex-row", "z-flex-column", "z-flex-item", "z-flex-content");

	@Test
	public void sclassChangeKeepsEachFlexClassOnce() {
		Map<String, List<String>> expected = new LinkedHashMap<>();
		expected.put("col", List.of("z-flex", "z-flex-column"));
		expected.put("mid", List.of("z-flex", "z-flex-row", "z-flex-item"));
		expected.put("left", List.of("z-flex-item"));
		expected.put("natural", List.of("z-flex", "z-flex-column", "z-flex-content"));

		connect();
		waitResponse();
		expected.forEach((id, classes) ->
				assertEquals(classes, distinct(flexClassOccurrences(className(id))), id + " before the sclass change"));

		click(jq("$btn"));
		waitResponse();
		expected.forEach((id, classes) -> {
			String domClass = domClass(id), className = className(id);
			assertTrue(tokens(domClass).contains("changed"), id + " domClass_(): " + domClass);
			assertEquals(classes, distinct(flexClassOccurrences(domClass)), id + " domClass_(): " + domClass);
			assertEquals(classes, distinct(flexClassOccurrences(className)), id + " class: " + className);
		});
		assertAll(expected.entrySet().stream().flatMap(e -> {
			String id = e.getKey(), domClass = domClass(id), className = className(id);
			return Stream.<Executable>of(
					() -> assertEquals(e.getValue(), flexClassOccurrences(domClass), id + " domClass_(): " + domClass),
					() -> assertEquals(e.getValue(), flexClassOccurrences(className), id + " class: " + className));
		}));
	}

	private String domClass(String id) {
		return getEval("zk.Widget.$('$" + id + "').domClass_()");
	}

	private String className(String id) {
		return jq("$" + id).attr("class");
	}

	private static List<String> tokens(String classes) {
		return Arrays.asList(classes.trim().split("\\s+"));
	}

	private static List<String> flexClassOccurrences(String classes) {
		List<String> tokens = tokens(classes);
		return FLEX_CLASSES.stream().flatMap(cls -> tokens.stream().filter(cls::equals)).toList();
	}

	private static List<String> distinct(List<String> classes) {
		return classes.stream().distinct().toList();
	}
}
