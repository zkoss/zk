/* MarbleColorScheme.java

		Purpose:

		Description:

		History:
				Wed Dec 09 13:30:00 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.theme;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Library;
import org.zkoss.web.servlet.http.Https;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuService;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.sys.PageCtrl;
import org.zkoss.zk.ui.util.Clients;

/**
 * Switches Marble between its light and dark color schemes without the caller
 * having to know the underlying DOM detail.
 *
 * <p>The color scheme in Marble is a declarative knob: a {@code data-color-scheme}
 * attribute on the document root ({@code <html>}). {@code dark} re-points the color
 * role tokens ({@code --zk-color-*}) to the dark palette, {@code auto} follows the
 * operating system's {@code prefers-color-scheme}, and no attribute (the default)
 * keeps the light palette whatever the operating system prefers. The component
 * theme variables ({@code --zk-<comp>-*}) derive from the role tokens, so they follow.
 *
 * <p><b>Whole-app only.</b> The dark palette is declared at {@code :root}, like the
 * brand presets of {@link MarbleBrand}, so the attribute has an effect on the
 * document root only.
 *
 * <p><b>When to use this vs. the library property.</b> This API is for <em>runtime</em>
 * switching (a user picking light or dark). For a fixed whole-app scheme, prefer the
 * {@code org.zkoss.theme.marble.colorScheme} library property in {@code zk.xml}
 * ({@code light}, {@code dark} or {@code auto}), rendered with the page. The property
 * applies only when ZK renders the whole HTML document (a top-level ZUL page); a page
 * that owns its {@code <html>} tag puts {@code data-color-scheme} there instead.
 * Calling {@link #apply(Scheme)} while a top-level ZUL page is created (in
 * {@code doAfterCompose}, say) renders the scheme with that page, unless the page's
 * {@code <?root-attributes?>} sets one; a call in a later request runs after the first paint
 * and can cause a brief flash of the other scheme.
 *
 * <p><b>The user's choice persists.</b> {@link #apply(Scheme)} also stores the scheme in
 * the {@code zkColorScheme} cookie (30 days; HttpOnly over an HTTP AU response, not under
 * the EE WebSocket AU, whose client script sets it), and every later top-level ZUL
 * page renders it on {@code <html>}, so the choice survives a reload. The scheme a page
 * renders is, from the highest precedence: the page's own
 * {@code <?root-attributes data-color-scheme="…"?>}, the cookie, then the library
 * property. A cookie holding {@code light} renders no attribute even when the library
 * property says {@code dark}; a cookie holding any other value is ignored. The cookie's
 * path is the application's context path, so an application deployed at the root context
 * ({@code /}) shares it with every other application on the same host, and each of them
 * that uses Marble renders the choice stored in that browser too; the {@code zktheme}
 * cookie of {@link CookieThemeResolver} behaves the same way.
 *
 * <p><b>Reading the scheme.</b> {@link #getScheme()} returns the scheme configured for the
 * current desktop and {@link #getResolvedScheme()} the palette the browser actually paints,
 * which under {@link Scheme#AUTO} is known only once the browser has reported its
 * {@code prefers-color-scheme} with a request. Both know only the schemes ZK sets: the one
 * {@link #apply(Scheme)} sets, and the one a top-level ZUL page renders. They do not see a
 * {@code data-color-scheme} that a page puts on its own {@code <html>} tag; there, until
 * {@link #apply(Scheme)} is called, they return the scheme the cookie or the library property
 * names, {@link Scheme#LIGHT} when neither does, whatever the browser paints.
 *
 * @since 11.0.0
 */
public final class MarbleColorScheme {
	private static final Logger log = LoggerFactory.getLogger(MarbleColorScheme.class);
	private static final String PROPERTY = "org.zkoss.theme.marble.colorScheme";
	private static final String COOKIE_NAME = "zkColorScheme";
	private static final String SCHEME_ATTR = MarbleColorScheme.class.getName() + ".scheme";
	private static final String REPORT_ATTR = MarbleColorScheme.class.getName() + ".report";
	// Sent by zul/dom.ts
	private static final String REPORT_COMMAND = "colorScheme";
	private static final Pattern ROOT_ATTRIBUTE_PATTERN = Pattern
			.compile("(?i)(?:^|\\s)data-color-scheme\\s*=(?:\\s*\"([^\"]*)\")?");

	private MarbleColorScheme() {
	}

	/** A color scheme. The token is what lands in the DOM as {@code data-color-scheme}. */
	public enum Scheme {
		/** The light palette, whatever the operating system prefers (the default). */
		LIGHT("light"),
		/** The dark palette, whatever the operating system prefers. */
		DARK("dark"),
		/** Follows the operating system's {@code prefers-color-scheme}. */
		AUTO("auto");

		private final String token;

		Scheme(String token) {
			this.token = token;
		}

		/** The {@code data-color-scheme} attribute value for this scheme. */
		public String token() {
			return token;
		}
	}

	/**
	 * Applies the color scheme to the whole application by setting
	 * {@code data-color-scheme} on the document root ({@code <html>}). Covers
	 * body-appended popups (menus, modal windows, notifications) too, since they
	 * inherit from the root.
	 *
	 * <p>{@link Scheme#LIGHT} removes the attribute, which is the default light
	 * rendering. The root is not a ZK component, so this goes through
	 * {@link Clients#evalJavaScript(String)} and must run within an active ZK
	 * execution (e.g. inside an event listener or MVVM command).
	 *
	 * <p>The scheme is also stored in the {@code zkColorScheme} cookie of the response,
	 * {@link Scheme#LIGHT} as {@code light}, so that later pages render it (see the class
	 * description).
	 *
	 * <p>Afterwards {@link #getScheme()} returns {@code scheme} for the current desktop.
	 *
	 * @param scheme the color scheme to apply; never {@code null}.
	 */
	public static void apply(Scheme scheme) {
		String js = scheme == Scheme.LIGHT
				? "document.documentElement.removeAttribute('data-color-scheme')"
				: "document.documentElement.setAttribute('data-color-scheme','" + scheme.token() + "')";
		Clients.evalJavaScript(js);
		final Execution exec = Executions.getCurrent();
		setScheme(exec.getDesktop(), scheme);
		final Object request = exec.getNativeRequest(), response = exec.getNativeResponse();
		if (request instanceof HttpServletRequest && response instanceof HttpServletResponse)
			CookieThemeResolver.addCookie((HttpServletRequest) request, (HttpServletResponse) response, COOKIE_NAME,
					scheme.token());
	}

	/**
	 * Returns the color scheme configured for the current desktop; never {@code null}.
	 *
	 * <p>It is the scheme last passed to {@link #apply(Scheme)} on this desktop. Before that, it
	 * is the scheme the page renders on {@code <html>}, from the highest precedence: the page's
	 * {@code <?root-attributes data-color-scheme="…"?>}, the {@code zkColorScheme} cookie, then the
	 * {@code org.zkoss.theme.marble.colorScheme} library property. A {@code data-color-scheme}
	 * value that is not exactly {@code light}, {@code dark} or {@code auto} counts as
	 * {@link Scheme#LIGHT}, since the theme paints it light. The scheme the page renders is kept
	 * per desktop, so a cookie written later by another desktop does not change it. A
	 * {@code data-color-scheme} on a page's own {@code <html>} tag is not seen (see the class
	 * description).
	 *
	 * <p>Default: {@link Scheme#LIGHT}. It must be called within an active ZK execution.
	 *
	 * @return the configured scheme, {@link Scheme#AUTO} included; see
	 * {@link #getResolvedScheme()} for the palette the browser paints.
	 * @since 11.0.0
	 */
	public static Scheme getScheme() {
		final Execution exec = Executions.getCurrent();
		final Desktop desktop = exec.getDesktop();
		Scheme scheme = (Scheme) desktop.getAttribute(SCHEME_ATTR);
		if (scheme == null) {
			final Page page = desktop.getFirstPage();
			scheme = resolve(page != null ? ((PageCtrl) page).getRootAttributes() : null, parseProperty(),
					getCookie(exec));
			if (page != null)
				setScheme(desktop, scheme);
		}
		return scheme;
	}

	/**
	 * Returns the palette the browser paints for the current desktop: {@link Scheme#LIGHT} or
	 * {@link Scheme#DARK}, or {@code null} if it is not known yet.
	 *
	 * <p>For {@link Scheme#LIGHT} and {@link Scheme#DARK} it is {@link #getScheme()}. For
	 * {@link Scheme#AUTO} it is the browser's {@code prefers-color-scheme}, which the client
	 * reports when the page loads, when the preference changes and after
	 * {@code apply(Scheme.AUTO)}. The report adds no request of its own: it rides the next
	 * request to the server, so this method returns {@code null} until then, for example while
	 * the page is created or in a server push that precedes any request from the page.
	 *
	 * <p>It must be called within an active ZK execution.
	 *
	 * @return {@link Scheme#LIGHT}, {@link Scheme#DARK} or {@code null}; never {@link Scheme#AUTO}.
	 * @since 11.0.0
	 */
	public static Scheme getResolvedScheme() {
		final Scheme scheme = getScheme();
		if (scheme != Scheme.AUTO)
			return scheme;
		final ReportService report = (ReportService) Executions.getCurrent().getDesktop().getAttribute(REPORT_ATTR);
		return report != null ? report._reported : null;
	}

	private static void setScheme(Desktop desktop, Scheme scheme) {
		desktop.setAttribute(SCHEME_ATTR, scheme);
		if (scheme == Scheme.AUTO && desktop.getAttribute(REPORT_ATTR) == null) {
			final ReportService report = new ReportService();
			desktop.setAttribute(REPORT_ATTR, report);
			desktop.addListener(report);
		}
	}

	/** The cookie is client-controlled, so a value that is not a scheme is ignored. */
	static Scheme resolve(String rootAttrs, Scheme configured, String cookie) {
		if (rootAttrs != null) {
			final Matcher m = ROOT_ATTRIBUTE_PATTERN.matcher(rootAttrs);
			if (m.find()) {
				final Scheme s = m.group(1) != null ? find(m.group(1), false) : null;
				return s != null ? s : Scheme.LIGHT;
			}
		}
		final Scheme s = cookie != null ? find(cookie.trim(), true) : null;
		if (s != null)
			return s;
		if (cookie != null)
			log.debug("Ignored an invalid {} cookie", COOKIE_NAME);
		return configured != null ? configured : Scheme.LIGHT;
	}

	static Scheme parseProperty() {
		String value = Library.getProperty(PROPERTY);
		if (value == null || (value = value.trim()).isEmpty())
			return null;
		final Scheme s = find(value, true);
		if (s == null)
			log.warn("Ignored {}={}: expected light, dark or auto", PROPERTY, value);
		return s;
	}

	private static String getCookie(Execution exec) {
		final Object request = exec.getNativeRequest();
		return request instanceof HttpServletRequest
				? Https.getCookieValue((HttpServletRequest) request, COOKIE_NAME) : null;
	}

	// The theme matches the attribute value case-sensitively; the cookie and the property are normalized.
	private static Scheme find(String token, boolean ignoreCase) {
		for (Scheme s : Scheme.values())
			if (ignoreCase ? s.token().equalsIgnoreCase(token) : s.token().equals(token))
				return s;
		return null;
	}

	/** Stores the prefers-color-scheme the client reports under AUTO; no event reaches the application. */
	private static class ReportService implements AuService, java.io.Serializable {
		private static final long serialVersionUID = 20261214L;
		private Scheme _reported;

		public boolean service(AuRequest request, boolean everError) {
			if (!REPORT_COMMAND.equals(request.getCommand()))
				return false;
			final Object value = request.getData().get("scheme");
			if (Scheme.LIGHT.token().equals(value))
				_reported = Scheme.LIGHT;
			else if (Scheme.DARK.token().equals(value))
				_reported = Scheme.DARK;
			return true;
		}
	}
}
