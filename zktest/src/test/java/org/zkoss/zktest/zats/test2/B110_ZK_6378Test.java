/* B110_ZK_6378Test.java

		Purpose:

		Description:

		History:
				Fri Dec 25 10:00:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import org.zkoss.math.RoundingModes;
import org.zkoss.util.media.AMedia;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.ext.Uploadable;
import org.zkoss.zkmax.au.websocket.RequestWrapper;
import org.zkoss.zkmax.ui.http.FacadeHttpServletRequest;
import org.zkoss.zul.Filedownload;

public class B110_ZK_6378Test {
	private Locale _defaultLocale;

	@BeforeEach
	public void setTurkishLocale() {
		_defaultLocale = Locale.getDefault();
		Locale.setDefault(new Locale("tr", "TR"));
	}

	@AfterEach
	public void restoreLocale() {
		Locale.setDefault(_defaultLocale);
	}

	@Test
	public void uploadableError() {
		assertEquals(Arrays.asList("missing-required-component", "illegal-upload", "server-out-of-service",
						"size-limit-exceeded", "server-exception"),
				Arrays.stream(Uploadable.Error.values()).map(String::valueOf).collect(Collectors.toList()));
	}

	@Test
	public void roundingModesValueOf() {
		assertEquals(BigDecimal.ROUND_CEILING, RoundingModes.valueOf("ceiling"));
		assertEquals(BigDecimal.ROUND_HALF_EVEN, RoundingModes.valueOf("half_even"));
		assertEquals(BigDecimal.ROUND_UNNECESSARY, RoundingModes.valueOf("unnecessary"));
	}

	@Test
	public void saveAsZipKeepsZipExtension() {
		Map<Media, String> files = new LinkedHashMap<>();
		files.put(new AMedia("a.txt", "txt", "text/plain", "a"), null);
		try (MockedStatic<Filedownload> filedownload = mockStatic(Filedownload.class, CALLS_REAL_METHODS)) {
			filedownload.when(() -> Filedownload.save(any(Media.class), anyString())).thenAnswer(invocation -> null);
			Filedownload.saveAsZip(files, "REPORT.ZIP");
			filedownload.verify(() -> Filedownload.save(any(Media.class), eq("REPORT.ZIP")));
		}
	}

	@Test
	public void pdfviewerZoomMode() throws Exception {
		Object[] modes = Class.forName("org.zkoss.zkex.zul.Pdfviewer$ZoomMode").getEnumConstants();
		assertEquals(Arrays.asList("normal", "fit-page-width", "fit-page-height"),
				Arrays.stream(modes).map(String::valueOf).collect(Collectors.toList()));
	}

	@Test
	public void requestWrapperHeader() {
		FacadeHttpServletRequest handshake = mock(FacadeHttpServletRequest.class);
		when(handshake.getHeaders(anyString())).thenAnswer(invocation -> Collections.emptyEnumeration());
		Map<String, String> headers = new HashMap<>();
		headers.put("x-request-id", "r-1");
		RequestWrapper request = new RequestWrapper(handshake, headers);

		assertEquals("r-1", request.getHeader("X-Request-ID"));
		assertEquals(List.of("r-1"), Collections.list(request.getHeaders("X-Request-ID")));
	}

	@Test
	public void facadeRequestHeader() {
		HttpServletRequest original = mock(HttpServletRequest.class);
		when(original.getHeaderNames()).thenAnswer(
				invocation -> Collections.enumeration(List.of("x-request-id", "If-None-Match")));
		when(original.getHeader("x-request-id")).thenReturn("r-1");
		when(original.getHeader("If-None-Match")).thenReturn("\"v1\"");
		when(original.getLocales()).thenAnswer(invocation -> Collections.emptyEnumeration());
		FacadeHttpServletRequest request = new FacadeHttpServletRequest(original, false);

		assertEquals("r-1", request.getHeader("X-Request-ID"));
		assertEquals(List.of("r-1"), Collections.list(request.getHeaders("X-Request-ID")));
		assertEquals(Set.of("x-request-id", "if-none-match"), new HashSet<>(Collections.list(request.getHeaderNames())));
	}
}
