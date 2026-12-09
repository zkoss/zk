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

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Library;
import org.zkoss.util.Pair;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuService;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.sys.ExecutionCtrl;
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
 * cookie of {@link CookieThemeResolver} behaves the same way. The script that stores the cookie
 * under the EE WebSocket AU cannot replace an HttpOnly cookie an HTTP response stored earlier,
 * so the earlier choice can come back after a reload.
 *
 * <p><b>Reading the scheme.</b> {@link #getScheme()} returns the scheme configured for the current
 * desktop and {@link #getResolvedScheme()} the palette the browser paints. Under
 * {@link Scheme#AUTO} the latter is the {@code prefers-color-scheme} the browser reports,
 * {@code null} until a report arrives and again after each {@code apply(Scheme.AUTO)}. Both know
 * only the schemes ZK sets: the one {@link #apply(Scheme)} sets, and the one a top-level ZUL page
 * renders. They do not see a {@code data-color-scheme} that a page puts on its own {@code <html>}
 * tag. There, until {@link #apply(Scheme)} is called, {@code getScheme()} returns the scheme named
 * by the page's {@code <?root-attributes?>}, the cookie or the library property, in that order,
 * {@link Scheme#LIGHT} when none does, and {@code getResolvedScheme()} returns the same unless that
 * scheme is {@link Scheme#AUTO}.
 *
 * @since 11.0.0
 */
public final class MarbleColorScheme {
	private static final Logger log = LoggerFactory.getLogger(MarbleColorScheme.class);
	private static final String PROPERTY = "org.zkoss.theme.marble.colorScheme";
	private static final String COOKIE_NAME = "zkColorScheme";
	private static final String SCHEME_ATTR = MarbleColorScheme.class.getName() + ".scheme";
	private static final String REPORT_ATTR = MarbleColorScheme.class.getName() + ".report";
	private static final String APPLIED_ATTR = MarbleColorScheme.class.getName() + ".applied";
	// Sent by zul/dom.ts
	private static final String REPORT_COMMAND = "z_colorScheme";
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

		/**
		 * Returns the {@code data-color-scheme} attribute value for this scheme.
		 *
		 * @return the attribute value
		 */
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
	 * description). Storing needs an HTTP response to the browser: a call in a portlet, or in a
	 * thread attached with {@link Executions#activate} under the EE WebSocket transport, changes
	 * the page and stores nothing.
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
		exec.setAttribute(APPLIED_ATTR, new Pair<>(exec, scheme));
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
	 * per desktop until the desktop renders a page again (a page it forwards to, or a desktop
	 * reused by the EE {@code DesktopRecycle}), so a cookie written later by another desktop does
	 * not change it before that. A {@code data-color-scheme} on a page's own {@code <html>} tag
	 * is not seen (see the class description). In an {@code Initiator}'s {@code doInit} the page's
	 * {@code <?root-attributes?>} is not read yet, so it is the scheme of the cookie or the
	 * property there.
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
		final Page rendered = getRenderedPage(exec);
		// a DesktopCleanup's execution has no request to read the attribute from
		@SuppressWarnings("unchecked")
		final Pair<Execution, Scheme> applied = rendered != null
				? (Pair<Execution, Scheme>) exec.getAttribute(APPLIED_ATTR) : null;
		Scheme scheme = (Scheme) desktop.getAttribute(SCHEME_ATTR);
		// ZK-6361: a page being rendered (forwarded, desktop recycled) resolves again, unless apply() chose here
		if (scheme == null || rendered != null && (applied == null || applied.x.isVoided())) {
			final Page page = rendered != null ? rendered : desktop.getFirstPage();
			// apply() before a forward wrote its cookie to the response, so its scheme stands for the cookie
			scheme = resolve(page != null ? ((PageCtrl) page).getRootAttributes() : null, parseProperty(),
					applied != null ? applied.y : parseCookies(getCookies(exec)));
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
	 * {@link Scheme#AUTO} it is the {@code prefers-color-scheme} the browser reports, {@code null}
	 * until a report arrives and again after each {@code apply(Scheme.AUTO)}. The browser reports
	 * while {@code <html>} carries {@code data-color-scheme="auto"}: on load, when the preference
	 * changes, and after {@code apply(Scheme.AUTO)}. The report waits for the next request to the
	 * server, so this method returns {@code null} while the page is created, for example. On a page
	 * whose {@code <html>} ZUL's page renderer does not write (its own {@code <html>} tag, ZHTML,
	 * JSP, a portlet, an EE embedded page), it can stay {@code null} until
	 * {@code apply(Scheme.AUTO)}; on an EE stateless page in cloud mode it always is {@code null}.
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

	// Null in an update, in an included page other than the desktop's first, and in an execution voided by a
	// forward: the desktop's stored scheme holds there
	private static Page getRenderedPage(Execution exec) {
		final Desktop desktop = exec.getDesktop();
		Page rendered = ((ExecutionCtrl) exec).getCurrentPage(); // in Initiator.doInit the desktop does not list it yet
		for (Page page : desktop.getPages())
			if (!exec.isAsyncUpdate(page))
				rendered = page;
		return rendered == null || exec.isAsyncUpdate(rendered) || exec.isVoided()
				|| exec.isIncluded() && rendered != desktop.getFirstPage() ? null : rendered;
	}

	private static void setScheme(Desktop desktop, Scheme scheme) {
		desktop.setAttribute(SCHEME_ATTR, scheme);
		if (scheme != Scheme.AUTO)
			return;
		ReportService report = (ReportService) desktop.getAttribute(REPORT_ATTR);
		if (report == null) {
			report = new ReportService();
			desktop.setAttribute(REPORT_ATTR, report);
			desktop.addListener(report);
		} else {
			report._reported = null; // the client reports again
		}
	}

	static Scheme resolve(String rootAttrs, Scheme configured, Scheme cookie) {
		if (rootAttrs != null) {
			final Matcher m = ROOT_ATTRIBUTE_PATTERN.matcher(rootAttrs);
			if (m.find()) {
				final Scheme s = m.group(1) != null ? find(m.group(1), false) : null;
				return s != null ? s : Scheme.LIGHT;
			}
		}
		if (cookie != null)
			return cookie;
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

	/** The cookie is client-controlled, so a value that is not a scheme is ignored. */
	static Scheme parseCookies(Cookie[] cookies) {
		if (cookies != null)
			// ZK-6361: not Https.getCookieValue, which takes the last one, the one with the shortest path
			for (Cookie c : cookies)
				if (COOKIE_NAME.equals(c.getName())) {
					final String value = c.getValue();
					final Scheme s = value != null ? find(value.trim(), true) : null;
					if (s != null)
						return s;
					log.debug("Ignored an invalid {} cookie", COOKIE_NAME);
				}
		return null;
	}

	private static Cookie[] getCookies(Execution exec) {
		final Object request = exec.getNativeRequest();
		return request instanceof HttpServletRequest ? ((HttpServletRequest) request).getCookies() : null;
	}

	// The theme matches the attribute value case-sensitively; the cookie and the property are normalized.
	private static Scheme find(String token, boolean ignoreCase) {
		for (Scheme s : Scheme.values())
			if (ignoreCase ? s.token().equalsIgnoreCase(token) : s.token().equals(token))
				return s;
		return null;
	}

	/** Stores the prefers-color-scheme the client reports under AUTO, so that the report is not posted as an event. */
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
