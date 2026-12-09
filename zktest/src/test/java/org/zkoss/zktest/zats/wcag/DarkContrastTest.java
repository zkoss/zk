/* DarkContrastTest.java

		Purpose:

		Description:

		History:
				Wed Dec  9 17:17:28 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.wcag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.deque.html.axecore.args.AxeRunOnlyOptions;
import com.deque.html.axecore.args.AxeRunOptions;
import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.selenium.AxeBuilder;
import com.deque.html.axecore.selenium.AxeReporter;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;

public class DarkContrastTest extends WcagTestCase {
	private static final Set<String> FRAGMENTS = Set.of("include_inner.zul", "iframe-1.zul");
	private static final Map<String, String> PAGE_OWNED = Map.of(
			"rating.zul", "links Bootstrap 3, whose unlayered body { background-color: #fff } outranks Marble's layered one");
	private static final Map<String, Excluded> EXCLUDED = Map.of(
			"borderlayout.zul", new Excluded(".z-label[style*=\"color:white\"]", "inline color:white on the page's #b8d335 and #e6d92c panels"),
			"breadcrumb.zul", new Excluded(".z-breadcrumbitem-disabled", "a disabled item dimmed by opacity; no aria-disabled tells axe it is inactive"),
			"cardlayout.zul", new Excluded(".z-div[style*=\"yellow\"]", "an inline yellow background under the theme's text color"),
			"chip.zul", new Excluded(".z-chip-disabled", "a disabled chip dimmed by opacity; no aria-disabled tells axe it is inactive"),
			"grid.zul", new Excluded(".z-label[style*=\"color:green\"]", "inline color:green on the grid's surface"),
			"rowlayout.zul", new Excluded(".z-rowchildren[style*=\"skyblue\"]", "an inline skyblue background under the theme's text color"));
	private static final double DARK_LUMINANCE = 0.05;

	private record Excluded(String selector, String reason) {
	}

	@Test
	public void test() throws IOException {
		List<String> failures = new ArrayList<>();
		for (String page : pages()) {
			connect("/wcag/" + page);
			waitResponse();
			// Read the settled colors, not a 250ms color transition caught mid-flight.
			((JavascriptExecutor) getWebDriver()).executeAsyncScript("var done = arguments[arguments.length - 1];"
					+ " var s = document.createElement('style'); s.textContent = '*,*::before,*::after{transition:none !important}';"
					+ " document.head.appendChild(s); document.documentElement.setAttribute('data-color-scheme', 'dark');"
					+ " requestAnimationFrame(function () { requestAnimationFrame(function () { done(); }); });");
			double body = Double.parseDouble(getEval(BackgroundLuminance.script("document.body")));
			if (body >= DARK_LUMINANCE) {
				failures.add(page + ": body background luminance " + body + " is not dark");
				continue;
			}
			String contrast = colorContrastViolations(EXCLUDED.get(page));
			if (contrast != null)
				failures.add(page + ": " + contrast);
		}
		assertEquals(List.of(), failures, String.join("\n\n", failures));
	}

	// Only color-contrast: the other axe rules do not depend on the color scheme and the per-page wcag tests gate them.
	private String colorContrastViolations(Excluded excluded) {
		AxeRunOnlyOptions runOnly = new AxeRunOnlyOptions();
		runOnly.setType("rule");
		runOnly.setValues(List.of("color-contrast"));
		AxeRunOptions options = new AxeRunOptions();
		options.setRunOnly(runOnly);
		AxeBuilder axe = new AxeBuilder().withOptions(options);
		if (excluded != null)
			axe.exclude(excluded.selector());
		Results results = axe.analyze(getWebDriver());
		if (results.violationFree())
			return null;
		AxeReporter.getReadableAxeResults("WCAG", getWebDriver(), results.getViolations());
		return AxeReporter.getAxeResultString();
	}

	private static List<String> pages() throws IOException {
		try (Stream<Path> files = Files.list(Paths.get("src/main/webapp/wcag"))) {
			return files.map(p -> p.getFileName().toString())
					.filter(n -> n.endsWith(".zul") && !FRAGMENTS.contains(n) && !PAGE_OWNED.containsKey(n))
					.sorted()
					.collect(Collectors.toList());
		}
	}
}
