/* F110_ZK_6373_ThemeOverrideTest.java

		Purpose:

		Description:

		History:
				Tue Dec 22 17:07:16 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zktest.zats.test2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import org.zkoss.html.StyleSheet;
import org.zkoss.lang.Library;
import org.zkoss.web.fn.ThemeFns;
import org.zkoss.web.servlet.xel.RequestContext;
import org.zkoss.web.servlet.xel.RequestContexts;
import org.zkoss.web.theme.StandardTheme;
import org.zkoss.web.theme.StandardTheme.ThemeOrigin;
import org.zkoss.web.theme.Theme;
import org.zkoss.web.theme.ThemeRegistry;
import org.zkoss.web.theme.ThemeResolver;
import org.zkoss.web.util.resource.ClassWebResource;
import org.zkoss.web.util.resource.ServletContextLocator;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.http.WebManager;
import org.zkoss.zk.ui.util.Configuration;
import org.zkoss.zk.ui.util.SimpleThemeURIModifier;
import org.zkoss.zkmax.theme.ResponsiveThemeRegistry;
import org.zkoss.zkmax.theme.ThemePackURIHandler;
import org.zkoss.zkmax.theme.ThemePackWebAppInit;
import org.zkoss.zul.theme.DesktopThemeRegistry;

public class F110_ZK_6373_ThemeOverrideTest {
	private static final String WCS = "~./zul/css/zk.wcs";
	private static final String ADDON_SHEET = "~./js/zkex/wgt/css/skeleton.css.dsp";
	private static final String APP_SHEET = "~./app/brand.css";
	private static final String NORM = "/zul/css/norm.css.dsp";
	private static final String FONT_AWESOME = "/zul/font/font-awesome.css.dsp";
	private static final String BUTTON = "/js/zul/wgt/css/button.css.dsp";
	private static final String RESOURCE_DIR = "/WEB-INF/cwr";
	private static final String PREFERRED_THEME = "org.zkoss.theme.preferred";
	private static final String TABLET_UI_DISABLED = "org.zkoss.zkmax.tablet.ui.disabled";

	// the application's WEB-INF/classes
	@TempDir
	Path _classes;
	private ServletContext _ctx;
	private WebApp _wapp;
	private ClassWebResource _resources;
	private HttpServletRequest _request;
	private ThemeResolver _resolver;
	private ThemeRegistry _originalRegistry;
	private ThemeResolver _originalResolver;
	private ClassLoader _originalLoader;
	private String _originalPreferred;
	private String _originalTabletUiDisabled;

	@BeforeEach
	public void setUp() throws Exception {
		_originalRegistry = ThemeFns.getThemeRegistry();
		_originalResolver = ThemeFns.getThemeResolver();
		_originalLoader = Thread.currentThread().getContextClassLoader();
		_originalPreferred = Library.setProperty(PREFERRED_THEME, null);
		// zktest's zk.xml turns it on for the whole JVM once another test has started the server
		_originalTabletUiDisabled = Library.setProperty(TABLET_UI_DISABLED, null);
		ThemeFns.setThemeRegistry(new ResponsiveThemeRegistry());
		_resolver = mock(ThemeResolver.class);
		ThemeFns.setThemeResolver(_resolver);
		Thread.currentThread().setContextClassLoader(
				new URLClassLoader(new URL[] {_classes.toUri().toURL()}, _originalLoader));

		_ctx = mock(ServletContext.class);
		_resources = ClassWebResource.getInstance(_ctx, "/zkau");
		// as WebManager does for org.zkoss.web.util.resource.dir
		_resources.setExtraLocator(
				new ServletContextLocator(_ctx, null, RESOURCE_DIR, false, ClassWebResource.PATH_PREFIX));
		WebManager manager = mock(WebManager.class);
		when(manager.getClassWebResource()).thenReturn(_resources);
		when(_ctx.getAttribute("javax.zkoss.zk.ui.WebManager")).thenReturn(manager);
		_wapp = mock(WebApp.class);
		when(_wapp.getServletContext()).thenReturn(_ctx);
		when(_wapp.getConfiguration()).thenReturn(mock(Configuration.class));
		when(_wapp.getResource(anyString()))
				.thenAnswer(call -> _resources.getResource(call.<String>getArgument(0).substring(2)));
		new ThemePackWebAppInit().init(_wapp);

		// only now: an application starts without a request
		_request = mock(HttpServletRequest.class);
		RequestContext context = mock(RequestContext.class);
		when(context.getRequest()).thenReturn(_request);
		RequestContexts.push(context);
	}

	@AfterEach
	public void tearDown() {
		Thread.currentThread().setContextClassLoader(_originalLoader);
		ThemeFns.setThemeRegistry(_originalRegistry);
		ThemeFns.setThemeResolver(_originalResolver);
		Library.setProperty(PREFERRED_THEME, _originalPreferred);
		Library.setProperty(TABLET_UI_DISABLED, _originalTabletUiDisabled);
		RequestContexts.pop();
	}

	@Test
	public void testPaletteComesRightAfterZkWcs() {
		assertEquals(themeSheetsOf("amber"), sheetsOf("amber"));
	}

	@Test
	public void testFolderThemeOfTheSameNameGetsNoSheet() {
		ThemeFns.getThemeRegistry().register(new StandardTheme("material", ThemeOrigin.FOLDER));
		assertEquals(Arrays.asList(WCS, ADDON_SHEET, APP_SHEET), sheetsOf("material"));
	}

	@Test
	public void testThemeRegisteredEarlierStays() throws Exception {
		ThemeRegistry registry = new ResponsiveThemeRegistry();
		ThemeFns.setThemeRegistry(registry);
		Theme own = new StandardTheme("material", ThemeOrigin.FOLDER);
		Theme ownForTablet = new StandardTheme("tablet:olive", ThemeOrigin.FOLDER);
		registry.register(own);
		registry.register(ownForTablet);
		new ThemePackWebAppInit().init(_wapp);
		assertSame(own, registry.getTheme("material"));
		assertTrue(registry.hasTheme("olive"));
		when(_request.getHeader("user-agent")).thenReturn("Mozilla/5.0 (iPad) AppleWebKit/605.1.15");
		assertSame(ownForTablet, registry.getTheme("olive"));
		assertTrue(registry.hasTheme("material"));
	}

	@Test
	public void testThemeRegisteredEarlierStaysInOtherRegistry() throws Exception {
		ThemeRegistry registry = new DesktopThemeRegistry();
		ThemeFns.setThemeRegistry(registry);
		Theme own = new StandardTheme("material", ThemeOrigin.FOLDER);
		registry.register(own);
		new ThemePackWebAppInit().init(_wapp);
		assertSame(own, registry.getTheme("material"));
		assertTrue(registry.hasTheme("olive"));
	}

	@Test
	public void testRegistryThatCannotAnswerAtStartup() throws Exception {
		ThemeRegistry registry = new DesktopThemeRegistry() {
			@Override
			public boolean hasTheme(String themeName) {
				throw new IllegalStateException("no request");
			}
		};
		ThemeFns.setThemeRegistry(registry);
		new ThemePackWebAppInit().init(_wapp);
		assertNotNull(registry.getTheme("olive"));
	}

	@Test
	public void testPreferredPropertySelectsTheme() {
		Library.setProperty(PREFERRED_THEME, "amber");
		assertEquals("amber", ThemeFns.getCurrentTheme());
		Library.setProperty(PREFERRED_THEME, "wcag_c");
		assertEquals("wcag_c", ThemeFns.getCurrentTheme());
	}

	@Test
	public void testIceBlueIsTheDefaultWithoutMarble() throws Exception {
		new org.zkoss.theme.iceblue.ThemeWebAppInit().init(_wapp);
		ThemeFns.getThemeRegistry().deregister(new StandardTheme());
		assertEquals("iceblue", ThemeFns.getCurrentTheme());
	}

	@Test
	public void testWarnsWhenIceBlueIsMissing() throws Exception {
		Library.setProperty(PREFERRED_THEME, "amber_c");
		// iceblue_c of ZK 10.1 has no Font Awesome sheet
		when(_wapp.getResource("~./amber_c" + FONT_AWESOME)).thenReturn(null);
		assertWarnings(0);
		try (MockedStatic<ClassWebResource> classPath = mockStatic(ClassWebResource.class, CALLS_REAL_METHODS)) {
			classPath.when(() -> ClassWebResource.getClassResource("/iceblue_c" + NORM)).thenReturn(null);
			ThemeFns.setThemeRegistry(new ResponsiveThemeRegistry());
			assertWarnings(1);
			// its own colors alone do not make it a theme
			addToClassPath("/web/amber_c" + NORM, "own");
			assertWarnings(1);
			ThemeFns.getThemeRegistry().register(new StandardTheme("amber_c", ThemeOrigin.FOLDER));
			assertWarnings(0);
		}
	}

	@Test
	public void testFileOnTheClassPathWins() throws Exception {
		addToClassPath("/web/olive" + BUTTON, "own");
		assertServed("/web/olive" + BUTTON, "/olive" + BUTTON);
		try (InputStream is = _resources.getResourceAsStream("/olive" + BUTTON)) {
			assertEquals("own", new String(is.readAllBytes(), StandardCharsets.UTF_8));
		}
		assertServed("/web/iceblue" + NORM, "/olive" + NORM);
		assertEquals(themeSheetsOf("olive"), sheetsOf("olive"));
	}

	@Test
	public void testNormOnTheClassPathReplacesThePalette() throws Exception {
		addToClassPath("/web/ruby" + NORM, "own");
		assertServed("/web/ruby" + NORM, "/ruby" + NORM);
		assertServed("/web/iceblue" + BUTTON, "/ruby" + BUTTON);
		assertEquals(Arrays.asList("~./ruby" + FONT_AWESOME, WCS, ADDON_SHEET, APP_SHEET), sheetsOf("ruby"));
	}

	@Test
	public void testNormInTheResourceDirReplacesThePalette() throws Exception {
		when(_ctx.getResource(RESOURCE_DIR + "/zen" + NORM)).thenReturn(new URL("file:" + RESOURCE_DIR + "/zen" + NORM));
		assertServed(RESOURCE_DIR + "/zen" + NORM, "/zen" + NORM);
		assertServed("/web/iceblue" + BUTTON, "/zen" + BUTTON);
		assertEquals(Arrays.asList("~./zen" + FONT_AWESOME, WCS, ADDON_SHEET, APP_SHEET), sheetsOf("zen"));
	}

	@Test
	public void testPathOutsideTheWebFolderIsNotServed() throws Exception {
		addToClassPath("/secret.txt", "secret");
		assertThrows(IllegalArgumentException.class, () -> _resources.getResource("/amber/../../secret.txt"));
		assertThrows(IllegalArgumentException.class, () -> _resources.getResourceAsStream("/amber/../../secret.txt"));
		// the name is cut at the last '?' once; a second cut would turn "..?" into ".."
		assertNull(_resources.getResource("/amber/../..?/x?y"));
		assertNull(_resources.getResourceAsStream("/amber/../..?/x?y"));
	}

	private void addToClassPath(String name, String content) throws Exception {
		Path file = _classes.resolve(name.substring(1));
		Files.createDirectories(file.getParent());
		Files.writeString(file, content);
	}

	private void assertServed(String expectedFile, String name) {
		String url = String.valueOf(_resources.getResource(name));
		assertTrue(url.endsWith(expectedFile), url);
	}

	private void assertWarnings(int expected) throws Exception {
		Logger logger = Logger.getLogger(ThemePackWebAppInit.class.getName());
		Handler handler = mock(Handler.class);
		logger.addHandler(handler);
		try {
			new ThemePackWebAppInit().init(_wapp);
		} finally {
			logger.removeHandler(handler);
		}
		verify(handler, times(expected)).publish(any());
	}

	private static List<String> themeSheetsOf(String theme) {
		return Arrays.asList("~./" + theme + FONT_AWESOME, WCS,
				"~./zkmax/css/themepack/" + theme + ".css.dsp", ADDON_SHEET, APP_SHEET);
	}

	private List<String> sheetsOf(String theme) {
		when(_resolver.getTheme(any())).thenReturn(theme);
		Desktop desktop = mock(Desktop.class);
		when(desktop.getWebApp()).thenReturn(_wapp);
		Execution exec = mock(Execution.class);
		when(exec.getDesktop()).thenReturn(desktop);

		List<StyleSheet> sheets = Stream.of(WCS, ADDON_SHEET, APP_SHEET)
				.map(href -> new StyleSheet(href, "text/css")).collect(Collectors.toList());
		new ThemePackURIHandler().modifyThemeURIs(exec, new SimpleThemeURIModifier(sheets));
		return sheets.stream().map(StyleSheet::getHref).collect(Collectors.toList());
	}
}
