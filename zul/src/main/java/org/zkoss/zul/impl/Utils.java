/* Utils.java

	Purpose:

	Description:

	History:
		Wed Mar 14 15:30:49     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import java.io.IOException;
import java.io.Writer;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.owasp.encoder.Encode;

import org.zkoss.lang.Library;
import org.zkoss.lang.Strings;
import org.zkoss.mesg.Messages;
import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.WebApps;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.sys.HtmlPageRenders;
import org.zkoss.zul.mesg.MZul;

/**
 * Utilities shared by the ZUL components, used mainly by component developers:
 * parsing and formatting comma-separated lists, reading a setting from a component
 * attribute or a library property, and rendering crawlable text.
 *
 * @author tomyeh
 */
public class Utils {
	/** Validates an enumerated string value against a fixed set of accepted
	 * tokens, as the enumerated setters of the ZUL components (shape, size,
	 * severity, placement, orient, effect, ...) do.
	 *
	 * @param value the incoming value.
	 * @param defaultValue the value returned when {@code value} is {@code null};
	 * pass the component's default to reset-on-null, or {@code null} to keep a
	 * nullable "no override" value.
	 * @param message the {@link WrongValueException} message prefix; the rejected
	 * value is appended to it.
	 * @param allowed the accepted (non-null) tokens.
	 * @return {@code value} when it is accepted, or {@code defaultValue} when
	 * {@code value} is {@code null}.
	 * @throws WrongValueException if {@code value} is non-null and not one of
	 * {@code allowed}.
	 * @since 11.0.0
	 */
	public static String checkEnum(String value, String defaultValue, String message, String... allowed)
	throws WrongValueException {
		if (value == null)
			return defaultValue;
		for (String a : allowed)
			if (a.equals(value))
				return value;
		throw new WrongValueException(message + value);
	}

	/** Parses a comma-separated list of integers.
	 *
	 * @param numbers the list, such as "1,2,3"; null gives null
	 * @param defaultValue the value of an empty item; an empty last item is dropped
	 * instead. For example, if defaultValue is 1, ",2" gives {1, 2}, "1," gives {1}
	 * and "," gives {1}
	 * @return an array of int, or null if {@code numbers} is null, empty or blank
	 * @throws WrongValueException if an item is not an integer
	 * @see #intsToString
	 */
	public static final int[] stringToInts(String numbers, int defaultValue) throws WrongValueException {
		if (numbers == null)
			return null;

		List<Integer> list = new LinkedList<Integer>();
		for (int j = 0;;) {
			int k = numbers.indexOf(',', j);
			final String s = (k >= 0 ? numbers.substring(j, k) : numbers.substring(j)).trim();
			if (s.length() == 0) {
				if (k < 0)
					break;
				list.add(null);
			} else {
				try {
					list.add(Integer.valueOf(s));
				} catch (Throwable ex) {
					throw new WrongValueException("Not a valid number list: " + numbers);
				}
			}

			if (k < 0)
				break;
			j = k + 1;
		}

		int[] ary;
		final int sz = list.size();
		if (sz > 0) {
			ary = new int[sz];
			int j = 0;
			for (Iterator<Integer> it = list.iterator(); it.hasNext(); ++j) {
				final Integer i = it.next();
				ary[j] = i != null ? i.intValue() : defaultValue;
			}
		} else {
			ary = null;
		}
		return ary;
	}

	/** Converts an array of integers to a comma-separated list.
	 * @param ary the integers, or null
	 * @return the list, or "" if {@code ary} is null or empty
	 * @see #stringToInts
	 */
	public static final String intsToString(int[] ary) {
		if (ary == null || ary.length == 0)
			return "";

		final StringBuffer sb = new StringBuffer(50);
		for (int j = 0; j < ary.length; ++j) {
			if (j > 0)
				sb.append(',');
			sb.append(ary[j]);
		}
		return sb.toString();
	}

	/** Parses a comma-separated list of strings; each item is trimmed.
	 *
	 * @param src the list, such as "a,b,c"
	 * @param defaultValue the value of an empty item; an empty last item is dropped
	 * instead. For example, if defaultValue is "1", ",2" gives {"1", "2"} and "1,"
	 * gives {"1"}
	 * @return an array of strings, or null if {@code src} is null
	 * @see #arrayToString
	 */
	public static final String[] stringToArray(String src, String defaultValue) {
		if (src == null)
			return null;

		List<String> list = new LinkedList<String>();
		for (int j = 0;;) {
			int k = src.indexOf(',', j);
			final String s = (k >= 0 ? src.substring(j, k) : src.substring(j)).trim();
			if (s.length() == 0) {
				if (k < 0)
					break;
				list.add(defaultValue);
			} else {
				list.add(s);
			}

			if (k < 0)
				break;
			j = k + 1;
		}

		return list.toArray(new String[list.size()]);
	}

	/** Converts an array of objects to a comma-separated list.
	 * @param ary the objects, or null; a null element becomes an empty item
	 * @return the list, or "" if {@code ary} is null or empty
	 * @see #stringToArray
	 */
	public static final String arrayToString(Object[] ary) {
		if (ary == null || ary.length == 0)
			return "";

		final StringBuffer sb = new StringBuffer(50);
		for (int j = 0; j < ary.length; ++j) {
			if (j > 0)
				sb.append(',');
			if (ary[j] != null)
				sb.append(ary[j]);
		}
		return sb.toString();
	}

	/** Returns the encoded URL of content that a component generates dynamically,
	 * such as an image set by {@link LabelImageElement#setImageContent(org.zkoss.image.Image)}.
	 *
	 * @param comp the component that generates the content
	 * @param version the version of the content, so the browser loads a new version
	 * instead of a cached one
	 * @param name the name of the content; null or empty uses the component's ID,
	 * except that with null and a null {@code format} the URL has no name at all
	 * @param format the format of the content, such as "png", appended as the extension
	 * if the name has none; or null
	 * @return the encoded URL, or "" if the component does not belong to any desktop
	 * @since 3.0.2
	 */
	public static String getDynamicMediaURI(AbstractComponent comp, int version, String name, String format) {
		final Desktop desktop = comp.getDesktop();
		if (desktop == null)
			return ""; //no avail at client

		final StringBuffer sb = new StringBuffer(64).append('/');
		Strings.encode(sb, version & 0xffff);
		if (name != null || format != null) {
			sb.append('/');
			boolean bExtRequired = true;
			if (name != null && name.length() != 0) {
				name = name.replace('\\', '/');
				if (name.charAt(0) == '/') {
					name = name.substring(1);
					if (name.length() == 0)
						name = "ua";
				}
				sb.append(name);
				bExtRequired = name.lastIndexOf('.') < 0;
			} else {
				sb.append(comp.getId());
			}
			if (bExtRequired && format != null)
				sb.append('.').append(format);
		}
		return desktop.getDynamicMediaURI(comp, sb.toString()); //already encoded
	}

	/**
	 * Returns the JavaScript code that defines {@code zk.feature}, which tells
	 * the client whether the CE, PE or EE edition runs.
	 * @return the JavaScript code
	 * @since 6.5.1
	 */
	public static final String outFeature() {
		final StringBuffer sb = new StringBuffer(32);
		sb.append("if(!zk.feature)zk.feature = {standard:true");
		if (WebApps.getFeature("ee"))
			sb.append(",ee:true");
		else if (WebApps.getFeature("pe"))
			sb.append(",pe:true");
		sb.append("};");
		return sb.toString();
	}

	/** Returns the JavaScript code that adds the server messages of the current
	 * locale to the client messages ({@code msgzul}), keeping any message already
	 * defined, such as one set by the {@code msgzul*.js} bundle loaded before it.
	 * <p>It is called by {@link ZulMessageLoader}, which loads the messages for
	 * {@code zul/lang/zk.wpd}.
	 * @return the JavaScript code
	 */
	public static final String outLocaleJavaScript() {
		final StringBuffer sb = new StringBuffer(1024).append("zk.$default(msgzul, {");

		addLocaleJS(sb, "VALUE_NOT_MATCHED", MZul.VALUE_NOT_MATCHED);
		addLocaleJS(sb, "EMPTY_NOT_ALLOWED", MZul.EMPTY_NOT_ALLOWED);
		addLocaleJS(sb, "INTEGER_REQUIRED", MZul.INTEGER_REQUIRED);
		addLocaleJS(sb, "NUMBER_REQUIRED", MZul.NUMBER_REQUIRED);
		addLocaleJS(sb, "DATE_REQUIRED", MZul.DATE_REQUIRED);

		addLocaleJS(sb, "NO_POSITIVE_NEGATIVE_ZERO", MZul.NO_POSITIVE_NEGATIVE_ZERO);
		addLocaleJS(sb, "NO_POSITIVE_NEGATIVE", MZul.NO_POSITIVE_NEGATIVE);
		addLocaleJS(sb, "NO_POSITIVE_ZERO", MZul.NO_POSITIVE_ZERO);
		addLocaleJS(sb, "NO_POSITIVE", MZul.NO_POSITIVE);
		addLocaleJS(sb, "NO_NEGATIVE_ZERO", MZul.NO_NEGATIVE_ZERO);
		addLocaleJS(sb, "NO_NEGATIVE", MZul.NO_NEGATIVE);
		addLocaleJS(sb, "NO_ZERO", MZul.NO_ZERO);

		addLocaleJS(sb, "NO_FUTURE_PAST_TODAY", MZul.NO_FUTURE_PAST_TODAY);
		addLocaleJS(sb, "NO_FUTURE_PAST", MZul.NO_FUTURE_PAST);
		addLocaleJS(sb, "NO_FUTURE_TODAY", MZul.NO_FUTURE_TODAY);
		addLocaleJS(sb, "NO_FUTURE", MZul.NO_FUTURE);
		addLocaleJS(sb, "NO_PAST_TODAY", MZul.NO_PAST_TODAY);
		addLocaleJS(sb, "NO_PAST", MZul.NO_PAST);
		addLocaleJS(sb, "NO_TODAY", MZul.NO_TODAY);

		addLocaleJS(sb, "FIRST", MZul.FIRST);
		addLocaleJS(sb, "LAST", MZul.LAST);
		addLocaleJS(sb, "PREV", MZul.PREV);
		addLocaleJS(sb, "NEXT", MZul.NEXT);
		addLocaleJS(sb, "CURRENT", MZul.CURRENT);
		addLocaleJS(sb, "CURRENT_DESCRIPTION", MZul.CURRENT_DESCRIPTION);
		addLocaleJS(sb, "DETAILED_DESCRIPTION", MZul.DETAILED_DESCRIPTION);

		addLocaleJS(sb, "GRID_GROUP", MZul.GRID_GROUP);
		addLocaleJS(sb, "GRID_OTHER", MZul.GRID_OTHER);
		addLocaleJS(sb, "GRID_ASC", MZul.GRID_ASC);
		addLocaleJS(sb, "GRID_DESC", MZul.GRID_DESC);
		addLocaleJS(sb, "GRID_COLUMNS", MZul.GRID_COLUMNS);
		addLocaleJS(sb, "GRID_UNGROUP", MZul.GRID_UNGROUP);

		addLocaleJS(sb, "WS_HOME", MZul.WS_HOME);
		addLocaleJS(sb, "WS_PREV", MZul.WS_PREV);
		addLocaleJS(sb, "WS_NEXT", MZul.WS_NEXT);
		addLocaleJS(sb, "WS_END", MZul.WS_END);

		addLocaleJS(sb, "OK", MZul.OK);
		addLocaleJS(sb, "CANCEL", MZul.CANCEL);
		addLocaleJS(sb, "YES", MZul.YES);
		addLocaleJS(sb, "NO", MZul.NO);
		addLocaleJS(sb, "RETRY", MZul.RETRY);
		addLocaleJS(sb, "ABORT", MZul.ABORT);
		addLocaleJS(sb, "IGNORE", MZul.IGNORE);
		addLocaleJS(sb, "RELOAD", MZul.RELOAD);

		addLocaleJS(sb, "UPLOAD_CANCEL", MZul.UPLOAD_CANCEL);
		addLocaleJS(sb, "ILLEGAL_VALUE", MZul.ILLEGAL_VALUE);

		addLocaleJS(sb, "PANEL_CLOSE", MZul.PANEL_CLOSE);
		addLocaleJS(sb, "PANEL_MAXIMIZE", MZul.PANEL_MAXIMIZE);
		addLocaleJS(sb, "PANEL_MINIMIZE", MZul.PANEL_MINIMIZE);
		addLocaleJS(sb, "PANEL_EXPAND", MZul.PANEL_EXPAND);
		addLocaleJS(sb, "PANEL_COLLAPSE", MZul.PANEL_COLLAPSE);
		addLocaleJS(sb, "PANEL_RESTORE", MZul.PANEL_RESTORE);

		addLocaleJS(sb, "PDFVIEWER_ROTATE_RIGHT", MZul.PDFVIEWER_ROTATE_RIGHT);
		addLocaleJS(sb, "PDFVIEWER_ROTATE_LEFT", MZul.PDFVIEWER_ROTATE_LEFT);
		addLocaleJS(sb, "PDFVIEWER_ZOOM_IN", MZul.PDFVIEWER_ZOOM_IN);
		addLocaleJS(sb, "PDFVIEWER_ZOOM_OUT", MZul.PDFVIEWER_ZOOM_OUT);
		addLocaleJS(sb, "PDFVIEWER_ZOOM_LEVEL", MZul.PDFVIEWER_ZOOM_LEVEL);
		addLocaleJS(sb, "PDFVIEWER_ZOOM_FIT_WIDTH", MZul.PDFVIEWER_ZOOM_FIT_WIDTH);
		addLocaleJS(sb, "PDFVIEWER_ZOOM_FIT_HEIGHT", MZul.PDFVIEWER_ZOOM_FIT_HEIGHT);
		addLocaleJS(sb, "PDFVIEWER_TOGGLE_FULLSCREEN", MZul.PDFVIEWER_TOGGLE_FULLSCREEN);

		addLocaleJS(sb, "UPLOAD_ERROR_EXCEED_MAXSIZE", MZul.UPLOAD_ERROR_EXCEED_MAXSIZE);

		addLocaleJS(sb, "UPLOAD_ERROR_UNACCEPTED_FILE_TYPE", MZul.UPLOAD_ERROR_UNACCEPTED_FILE_TYPE);

		addLocaleJS(sb, "COLORBOX_PALETTE_BUTTON_LABEL", MZul.COLORBOX_PALETTE_BUTTON_LABEL);
		addLocaleJS(sb, "COLORBOX_PICKER_BUTTON_LABEL", MZul.COLORBOX_PICKER_BUTTON_LABEL);
		addLocaleJS(sb, "COLORBOX_COLOR_PALETTE", MZul.COLORBOX_COLOR_PALETTE);
		addLocaleJS(sb, "COLORBOX_COLOR_PICKER", MZul.COLORBOX_COLOR_PICKER);
		addLocaleJS(sb, "COLORBOX_COLOR_R", MZul.COLORBOX_COLOR_R);
		addLocaleJS(sb, "COLORBOX_COLOR_G", MZul.COLORBOX_COLOR_G);
		addLocaleJS(sb, "COLORBOX_COLOR_B", MZul.COLORBOX_COLOR_B);
		addLocaleJS(sb, "COLORBOX_HUE", MZul.COLORBOX_HUE);
		addLocaleJS(sb, "COLORBOX_SATURATION", MZul.COLORBOX_SATURATION);
		addLocaleJS(sb, "COLORBOX_VALUE", MZul.COLORBOX_VALUE);
		addLocaleJS(sb, "COLORBOX_COLOR_HEX", MZul.COLORBOX_COLOR_HEX);
		addLocaleJS(sb, "COLORBOX_COLOR_FIELD", MZul.COLORBOX_COLOR_FIELD);
		addLocaleJS(sb, "COLORBOX_COLOR_SPECTRUM_BAR", MZul.COLORBOX_COLOR_SPECTRUM_BAR);
		addLocaleJS(sb, "COLORBOX_SELECT_COLOR_BUTTON", MZul.COLORBOX_SELECT_COLOR_BUTTON);
		addLocaleJS(sb, "COLORBOX_CURRENT_COLOR", MZul.COLORBOX_CURRENT_COLOR);

		addLocaleJS(sb, "LISTBOX_SELECT_ALL", MZul.LISTBOX_SELECT_ALL);

		addLocaleJS(sb, "NOTIFICATION_INFO", MZul.NOTIFICATION_INFO);
		addLocaleJS(sb, "NOTIFICATION_WARNING", MZul.NOTIFICATION_WARNING);
		addLocaleJS(sb, "NOTIFICATION_ERROR", MZul.NOTIFICATION_ERROR);

		addLocaleJS(sb, "CHOSENBOX_SELECTION", MZul.CHOSENBOX_SELECTION);
		addLocaleJS(sb, "CHOSENBOX_CREATE_MESSAGE", MZul.CHOSENBOX_CREATE_MESSAGE);

		addLocaleJS(sb, "ITEMWIDGET_SELECTED", MZul.ITEMWIDGET_SELECTED);

		addLocaleJS(sb, "TREE_SELECT_ALL", MZul.TREE_SELECT_ALL);

		addLocaleJS(sb, "RANGE_CLEAR", MZul.RANGE_CLEAR);
		// RANGE_SEPARATOR / RANGE_MIN_NIGHTS / RANGE_MAX_NIGHTS are server-side only
		// (separator is a component property; min/max-nights are thrown server-side),
		// so they are not shipped in the per-page client locale bundle.
		// CALENDAR_TODAY is NOT shipped globally: it already has a per-component
		// home (Datebox/Calendar render it as the todayLinkLabel property), and
		// Daterangebox now mirrors that via its own todayLinkLabel property —
		// so a per-page global constant would be a redundant second owner.

		int j = sb.length() - 1;
		if (sb.charAt(j) == ',')
			sb.setLength(j);

		return sb.append("});").toString();
	}

	private static void addLocaleJS(StringBuffer sb, String name, int mesgCode) {
		sb.append('\n').append(name).append(":'");
		sb.append(Encode.forJavaScript(Messages.get(mesgCode)));
		sb.append("',");
	}

	/** Renders an HTML {@code a} tag for search engines to crawl.
	 * Nothing is generated if crawlable output is not enabled.
	 * <p>Unlike {@link #renderCrawlableText}, it writes {@code href} and {@code label}
	 * as is, without encoding, so the caller must pass values that are safe in HTML.
	 *
	 * @param href the hyperlink; if null or empty, nothing is generated
	 * @param label the label to show; null is considered empty
	 * @throws IOException if writing fails
	 * @since 5.0.0
	 */
	public static void renderCrawlableA(String href, String label) throws IOException {
		if (href != null && href.length() > 0) {
			final HtmlPageRenders.RenderContext rc = HtmlPageRenders.getRenderContext(null);
			if (rc != null && rc.crawlable) {
				final Writer cwout = rc.temp;
				cwout.write("<a href=\"");
				cwout.write(href);
				cwout.write("\">");
				cwout.write(label != null ? label : "");
				cwout.write("</a>\n");
			}
		}
	}

	/** Renders a text, HTML-encoded, for search engines to crawl.
	 * Nothing is generated if crawlable output is not enabled.
	 * @param text the text; if null or empty, nothing is generated
	 * @throws IOException if writing fails
	 * @since 5.0.0
	 */
	public static void renderCrawlableText(String text) throws IOException {
		if (text != null && text.length() > 0) {
			final HtmlPageRenders.RenderContext rc = HtmlPageRenders.getRenderContext(null);
			if (rc != null && rc.crawlable) {
				final Writer cwout = rc.temp;
				cwout.write("<div>");
				cwout.write(Encode.forHtmlContent(text));
				//encode required since it might not be valid HTML
				cwout.write("</div>\n");
			}
		}
	}

	/** Returns the component with the given ID or UUID.
	 * @param comp the component whose ID space is searched for an ID, or whose
	 * desktop (or else the current one) is searched for a UUID
	 * @param id the ID of a fellow of {@code comp}, or a UUID in the format
	 * {@code uuid(comp_uuid)}
	 * @return the component, or null if not found
	 * @since 5.0.4
	 */
	public static Component getComponentById(Component comp, String id) {
		final int len = id.length();
		if (id.startsWith("uuid(") && id.charAt(len - 1) == ')') {
			Desktop dt = comp.getDesktop();
			if (dt == null) {
				final Execution exec = Executions.getCurrent();
				if (exec == null)
					return null;
				dt = exec.getDesktop();
			}
			return dt != null ? dt.getComponentByUuidIfAny(id.substring(5, len - 1)) : null;
		}
		return comp.getFellowIfAny(id);
	}

	/** Returns the boolean value of a setting, given by a component attribute or,
	 * without one, by the library property of the same name.
	 * @param comp the component to look up the attribute on
	 * @param name the name of the attribute and the library property
	 * @param defValue the value if neither the attribute nor the library property is defined
	 * @param recurse whether to look up the ancestors' attributes too
	 * @return true if the value is a {@link Boolean} true or the string "true", false
	 * for any other value, and defValue if neither the attribute nor the library
	 * property is defined
	 * @since 5.0.7
	 */
	public static final boolean testAttribute(Component comp, String name, boolean defValue, boolean recurse) {
		return org.zkoss.zk.ui.impl.Utils.testAttribute(comp, name, defValue, recurse);
	}

	/** Returns the integer value of a setting, given by a component attribute or,
	 * without one, by the library property of the same name.
	 * @param comp the component to look up the attribute on
	 * @param name the name of the attribute and the library property
	 * @param defValue the value if neither the attribute nor the library property is
	 * defined, or the value is a string that is not an integer
	 * @param recurse whether to look up the ancestors' attributes too
	 * @return the value
	 * @throws ClassCastException if the attribute is neither an {@link Integer} nor a
	 * string
	 * @since 5.0.8
	 */
	public static final int getIntAttribute(Component comp, String name, int defValue, boolean recurse) {
		Object val = comp.getAttribute(name, recurse);
		if (val == null)
			val = Library.getProperty(name);
		if (val instanceof Integer)
			return ((Integer) val).intValue();

		try {
			return Integer.parseInt((String) val);
		} catch (NumberFormatException e) {
			return defValue;
		}
	}

	/** Returns the string value of a setting, given by a component attribute or,
	 * without one, by the library property of the same name.
	 * @param comp the component to look up the attribute on
	 * @param name the name of the attribute and the library property
	 * @param defValue the value if neither the attribute nor the library property is defined
	 * @param recurse whether to look up the ancestors' attributes too
	 * @return the value
	 * @since 10.3.0
	 */
	public static final String getStringAttribute(Component comp, String name, String defValue, boolean recurse) {
		Object val = comp.getAttribute(name, recurse);
		if (val == null)
			val = Library.getProperty(name);
		if (val == null)
			return defValue;
		return String.valueOf(val);
	}
}
