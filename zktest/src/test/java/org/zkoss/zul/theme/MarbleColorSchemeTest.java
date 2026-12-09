/* MarbleColorSchemeTest.java

		Purpose:
				
		Description:
				
		History:
				Mon Dec 14 15:10:32 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul.theme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.servlet.http.Cookie;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.jul.JDK14LoggerFactory;

import org.zkoss.lang.Library;
import org.zkoss.zul.theme.MarbleColorScheme.Scheme;

public class MarbleColorSchemeTest {
	private static final String COLOR_SCHEME = "org.zkoss.theme.marble.colorScheme";

	@AfterEach
	public void resetProperty() {
		Library.setProperty(COLOR_SCHEME, null);
	}

	@Test
	public void parseProperty() {
		Library.setProperty(COLOR_SCHEME, "dark");
		assertEquals(Scheme.DARK, MarbleColorScheme.parseProperty());
		Library.setProperty(COLOR_SCHEME, " Auto ");
		assertEquals(Scheme.AUTO, MarbleColorScheme.parseProperty());
		Library.setProperty(COLOR_SCHEME, "light");
		assertEquals(Scheme.LIGHT, MarbleColorScheme.parseProperty());
		Library.setProperty(COLOR_SCHEME, null);
		assertNull(MarbleColorScheme.parseProperty());
	}

	@Test
	public void parseInvalidPropertyIsIgnored() {
		for (String value : new String[] {"night", "dark;", "\"dark\""}) {
			Library.setProperty(COLOR_SCHEME, value);
			assertNull(MarbleColorScheme.parseProperty(), value);
		}
	}

	@Test
	public void parseInvalidPropertyLogsAWarning() {
		// MarbleColorScheme's slf4j logger is static final; zktest binds slf4j-jdk14, so its records reach JUL
		assertInstanceOf(JDK14LoggerFactory.class, LoggerFactory.getILoggerFactory());
		final Logger logger = Logger.getLogger(MarbleColorScheme.class.getName());
		final List<LogRecord> records = new CopyOnWriteArrayList<>();
		final Handler handler = new Handler() {
			@Override
			public void publish(LogRecord record) {
				records.add(record);
			}

			@Override
			public void flush() {
			}

			@Override
			public void close() {
			}
		};
		logger.addHandler(handler);
		try {
			Library.setProperty(COLOR_SCHEME, "night");
			assertNull(MarbleColorScheme.parseProperty());
		} finally {
			logger.removeHandler(handler);
		}
		final List<String> warnings = records.stream().filter(r -> r.getLevel() == Level.WARNING)
				.map(LogRecord::getMessage).collect(Collectors.toList());
		assertEquals(List.of("Ignored " + COLOR_SCHEME + "=night: expected light, dark or auto"), warnings);
	}

	@Test
	public void nothingConfiguredIsLight() {
		assertEquals(Scheme.LIGHT, MarbleColorScheme.resolve(null, null, null));
		assertEquals(Scheme.LIGHT, MarbleColorScheme.resolve("lang=\"en\"", null, null));
	}

	@Test
	public void cookieWinsOverTheProperty() {
		assertEquals(Scheme.DARK, MarbleColorScheme.resolve(null, null, Scheme.DARK));
		assertEquals(Scheme.LIGHT, MarbleColorScheme.resolve(null, Scheme.DARK, Scheme.LIGHT));
	}

	@Test
	public void noCookieKeepsTheProperty() {
		assertEquals(Scheme.AUTO, MarbleColorScheme.resolve(null, Scheme.AUTO, null));
	}

	@Test
	public void cookieValueIsTrimmedAndIgnoresCase() {
		assertEquals(Scheme.AUTO, parseCookies(" AUTO "));
		assertEquals(Scheme.DARK, parseCookies("dark"));
	}

	@Test
	public void invalidCookieIsIgnored() {
		for (String value : new String[] {"night", "", "dark\" onload=\"alert(1)", "\"dark\""})
			assertNull(parseCookies(value), value);
	}

	@Test
	public void firstValidCookieWins() {
		assertEquals(Scheme.DARK, parseCookies("night", "dark"));
		assertEquals(Scheme.LIGHT, parseCookies("light", "dark"));
	}

	@Test
	public void noCookieOfTheNameIsNull() {
		assertNull(MarbleColorScheme.parseCookies(null));
		assertNull(MarbleColorScheme.parseCookies(new Cookie[0]));
		assertNull(MarbleColorScheme.parseCookies(new Cookie[] {new Cookie("zktheme", "dark")}));
	}

	private static Scheme parseCookies(String... values) {
		return MarbleColorScheme.parseCookies(Stream.of(values).map(v -> new Cookie("zkColorScheme", v))
				.toArray(Cookie[]::new));
	}

	@Test
	public void rootAttributeWinsOverTheCookieAndTheProperty() {
		assertEquals(Scheme.DARK, MarbleColorScheme.resolve(" lang=\"en\" data-color-scheme=\"dark\"", Scheme.AUTO,
				Scheme.LIGHT));
		assertEquals(Scheme.LIGHT, MarbleColorScheme.resolve("Data-Color-Scheme=\"light\"", Scheme.DARK, Scheme.DARK));
	}

	@Test
	public void unknownRootAttributeValueIsLight() {
		for (String rootAttrs : new String[] {"data-color-scheme=\"night\"", "data-color-scheme=\"Dark\"",
				"data-color-scheme=\" dark\"", "data-color-scheme=dark"})
			assertEquals(Scheme.LIGHT, MarbleColorScheme.resolve(rootAttrs, Scheme.DARK, Scheme.DARK), rootAttrs);
	}
}
