/* HtmlNativeComponent.java

	Purpose:

	Description:

	History:
		Thu Jul 19 18:05:01     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.io.StringWriter;
import java.io.Writer;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.zkoss.html.HTMLs;
import org.zkoss.idom.Namespace;
import org.zkoss.lang.Strings;
import org.zkoss.zk.ui.ext.DynamicTag;
import org.zkoss.zk.ui.ext.Native;
import org.zkoss.zk.ui.ext.render.DirectContent;
import org.zkoss.zk.ui.ext.render.PrologAllowed;
import org.zkoss.zk.ui.impl.NativeHelpers;
import org.zkoss.zk.ui.sys.ComponentCtrl;
import org.zkoss.zk.ui.sys.ComponentsCtrl;
import org.zkoss.zk.ui.sys.ExecutionsCtrl;
import org.zkoss.zk.ui.sys.HtmlPageRenders;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;

/**
 * A component that represents an XML element in the native namespace
 * ({@code http://www.zkoss.org/2005/zk/native}).
 *
 * <p>Its content is sent to the client as is. When the page is rendered, it is
 * usually written directly as HTML; otherwise, such as in an Ajax update, it is
 * rendered by a {@code zk.Native} widget.
 * It has three parts: prolog, children and epilog.
 * The prolog ({@link #getPrologContent}) and epilog ({@link #getEpilogContent})
 * are both strings, sent without encoding.
 *
 * <p>When this component is rendered ({@link #redraw}), it generates
 * the start tag and the prolog first, then the children, and then the epilog and the end tag.
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class HtmlNativeComponent extends AbstractComponent implements DynamicTag, Native { //cannot be RawId since two native might have the same ID
	private static final Helper _helper = new HtmlHelper();
	private static final String ATTR_RENDER_CONTEXT = "org.zkoss.zk.native.renderContext";

	//structure: _prefix <_tag> _prolog children _epilog </_tag> _postifx

	private String _tag;
	private String _prolog = "", _epilog = "";
	/** The text before the tag name. */
	private String _prefix, _postfix;
	private Map<String, Object> _props;
	/** Declared namespaces ({@link Namespace}). */
	private List<Namespace> _dns;

	/** Constructs a native component representing plain text (no tag).
	 */
	public HtmlNativeComponent() {
	}

	/** Constructs a native component with the specified tag name.
	 *
	 * @param tag the tag name; if null or empty, plain text is assumed
	 */
	public HtmlNativeComponent(String tag) {
		setTag(tag);
	}

	/** Constructs a native component with the specified tag name,
	 * prolog and epilog.
	 * @param tag the tag name; if null or empty, plain text is assumed
	 * @param prolog the content right before the children; null means an empty string
	 * @param epilog the content right after the children; null means an empty string
	 */
	public HtmlNativeComponent(String tag, String prolog, String epilog) {
		this(tag);

		_prolog = prolog != null ? prolog : "";
		_epilog = epilog != null ? epilog : "";
	}

	/** Returns the widget class, "zk.Native".
	 * @since 5.0.0
	 */
	public String getWidgetClass() {
		return "zk.Native";
	}

	/** Returns the tag name, or null if this component represents plain text.
	 * @return the tag name, or null if this component represents plain text
	 * @see #setTag
	 */
	public String getTag() {
		return _tag;
	}

	public List<Namespace> getDeclaredNamespaces() {
		if (_dns != null)
			return _dns;
		return Collections.emptyList();
	}

	public void addDeclaredNamespace(Namespace ns) {
		if (ns == null)
			throw new IllegalArgumentException();

		if (_dns == null)
			_dns = new LinkedList<Namespace>();
		_dns.add(ns);
	}

	public String getPrologContent() {
		return _prolog;
	}

	/** Sets the content generated after the start tag and before the children.
	 * It is sent without encoding.
	 * @param prolog the prolog content; null means an empty string
	 * @see #getPrologContent
	 */
	public void setPrologContent(String prolog) {
		_prolog = prolog != null ? prolog : "";
	}

	/** Returns the content generated after the children and before the end tag.
	 * <p>Default: empty ("").
	 */
	public String getEpilogContent() {
		return _epilog;
	}

	/** Sets the content generated after the children and before the end tag.
	 * It is sent without encoding.
	 * @param epilog the epilog content; null means an empty string
	 * @see #getEpilogContent
	 */
	public void setEpilogContent(String epilog) {
		_epilog = epilog != null ? epilog : "";
	}

	public Helper getHelper() {
		return _helper;
	}

	/** Not supported: a native component cannot be hidden by this method.
	 * Use a client-side attribute instead, such as {@code style="display:none"}.
	 * @throws UnsupportedOperationException always
	 */
	public boolean setVisible(boolean visible) {
		throw new UnsupportedOperationException("Use client-dependent attribute, such as display:none");
	}

	public void redraw(Writer out) throws java.io.IOException {
		//Note: _tag == null can NOT be handled specially
		final Execution exec = Executions.getCurrent();
		final boolean root = getParent() == null && (getPage().isComplete()
				|| (exec != null && "complete".equals(ExecutionsCtrl.getPageRedrawControl(exec))));
		if (exec == null || exec.isAsyncUpdate(null) || (!root && !HtmlPageRenders.isDirectContent(exec))) {
			super.redraw(out); //renderProperties (assume in zscript)
			return;
		}

		Writer oldout = null;
		if (exec != null && !HtmlPageRenders.isZkTagsGenerated(exec) && exec.getAttribute(ATTR_TOP_NATIVE) == null) { //need to check topmost native only
			String tn;
			if (root || "html".equals(tn = _tag != null ? _tag.toLowerCase(java.util.Locale.ENGLISH) : "")
					|| "body".equals(tn) || "head".equals(tn)) {
				exec.setAttribute(ATTR_TOP_NATIVE, Boolean.TRUE);
				oldout = out;
				out = new StringWriter();
			}
		}

		out.write(getPrologHalf());

		Component child = getFirstChild();
		if (child == null) {
			//need to invoke outStandalone to generate response if any (Bug 3009925)
			//however, it is not required if not root (since others will invoke)
			if (root)
				HtmlPageRenders.outStandalone(exec, null, out);
		} else {
			if (root)
				HtmlPageRenders.setDirectContent(exec, true);
			do {
				Component next = child.getNextSibling();
				if (child instanceof Native || ((ComponentCtrl) child).getExtraCtrl() instanceof DirectContent) {
					((ComponentCtrl) child).redraw(out);
				} else {
					HtmlPageRenders.setDirectContent(exec, false);
					HtmlPageRenders.outStandalone(exec, child, out);
					HtmlPageRenders.setDirectContent(exec, true);
				}
				child = next;
			} while (child != null);
		}

		out.write(getEpilogHalf());

		if (oldout != null) {
			exec.removeAttribute(ATTR_TOP_NATIVE);

			//order: <html><head><zkhead><body>
			//1. replace <zkhead/> if found
			//2. insert before </head> if found
			//3. insert after <body> if found
			//4. insert after <html> if found
			//5. insert at the end if none of above found
			final StringBuffer sb = ((StringWriter) out).getBuffer();
			if (!HtmlPageRenders.isZkTagsGenerated(exec)) {
				int jhead = -1, //anchor of header
						junav = -1, //anchor of unavailable
						head = -1, //index of <head>
						heade = -1, //index of </head>
						html = -1; //index of <html>
				for (int j = 0, len = sb.length(); (j = sb.indexOf("<", j)) >= 0;) {
					++j;
					if (jhead < 0 && startsWith(sb, "zkhead", j)) {
						int l = Strings.indexOf(sb, '>', j) + 1;
						sb.delete(jhead = --j, l);
						len = sb.length();
					} else if (head < 0 && startsWith(sb, "head", j)) {
						head = Strings.indexOf(sb, '>', j) + 1;
					} else if (html < 0 && startsWith(sb, "html", j)) {
						html = Strings.indexOf(sb, '>', j) + 1;
					} else if (junav < 0 && startsWith(sb, "body", j)) {
						junav = Strings.indexOf(sb, '>', j) + 1;
						break;
					} else if (sb.charAt(j) == '/' && startsWith(sb, "head", ++j)) {
						heade = j - 2;
					}
				}

				boolean disableUnavailable = false;
				if (jhead < 0 && ((jhead = head) < 0) //use <head> if no <zkhead>
						&& ((jhead = heade) < 0) //use </head> if no <head> (though unlikely)
						&& ((jhead = junav) < 0) //use <body> if no </head>
						&& ((jhead = html) < 0)) { //use <html> if no <body>
					if (_tag != null) {
						final String tn = _tag.toLowerCase(java.util.Locale.ENGLISH);
						if ("div".equals(tn) || "span".equals(tn)) {
							l_loop: for (int j = 0, len = sb.length(); j < len; ++j)
								switch (sb.charAt(j)) {
								case '>':
									disableUnavailable = true; //make output cleaner
									jhead = j + 1;
									// fall through
								case '=': //it might have something depends on JS
								case '"':
									break l_loop;
								}
						}
					}
					if (jhead < 0)
						jhead = 0;
				}

				final String msg = HtmlPageRenders.outUnavailable(exec);
				//called if disableUnavailable (so it won't be generated later)
				if (msg != null && !disableUnavailable) {
					if (junav < 0) {
						if (html >= 0)
							junav = sb.lastIndexOf("</html");
					}
					if (junav >= 0)
						sb.insert(junav < jhead ? jhead : junav, msg);
					else
						sb.append(msg);
				}

				final String zktags = HtmlPageRenders.outHeaderZkTags(exec, getPage());
				if (zktags != null)
					sb.insert(jhead, zktags);
			}

			oldout.write(sb.toString());
		}
	}

	/** Used to indicate the redrawing of the top native is found. */
	private static final String ATTR_TOP_NATIVE = "zkHtmlTopNative";

	private static boolean startsWith(StringBuffer sb, String tag, int start) {
		int end = start + tag.length();
		char cc;
		return sb.length() > end && tag.equalsIgnoreCase(sb.substring(start, end))
				&& ((cc = sb.charAt(end)) < 'a' || cc > 'z') && (cc < 'A' || cc > 'Z');
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "prolog", getPrologHalf());
		render(renderer, "epilog", getEpilogHalf());
	}

	private String getPrologHalf() {
		final StringBuffer sb = new StringBuffer(128);
		final Helper helper = getHelper();
		//don't use _helper directly, since the derive might override it

		if (_prefix != null)
			sb.append(_prefix);

		helper.getFirstHalf(sb, _tag, _props, _dns);

		sb.append(_prolog); //no encoding
		return sb.toString();
	}

	private String getEpilogHalf() {
		final StringBuffer sb = new StringBuffer(128);
		final Helper helper = getHelper();

		sb.append(_epilog);

		helper.getSecondHalf(sb, _tag);

		if (_postfix != null)
			sb.append(_postfix);
		return sb.toString();
	}

	/** Sets the tag name.
	 *
	 * @param tag the tag name; if null or empty, plain text is assumed
	 * @see #getTag
	 */
	public void setTag(String tag) throws WrongValueException {
		_tag = tag != null && tag.length() > 0 ? tag : null;
	}

	/** Returns true: any tag name is allowed.
	 */
	public boolean hasTag(String tag) {
		return true;
	}

	/** Returns whether the name can be a dynamic property: true for any name
	 * except null and the ZUML attributes {@code use}, {@code if}, {@code unless},
	 * {@code apply} and {@code forEach}.
	 */
	public boolean hasDynamicProperty(String name) {
		return ComponentsCtrl.isReservedAttribute(name);
	}

	public Object getDynamicProperty(String name) {
		return _props != null ? _props.get(name) : null;
	}

	/** Returns the dynamic properties, which are generated as the attributes of the tag,
	 * or null if none has been set.
	 */
	public Map<String, Object> getDynamicProperties() {
		return _props;
	}

	/** Sets a dynamic property, which is generated as an attribute of the tag.
	 * A non-null value of {@code sclass} is stored as {@code class}.
	 * @param name the property name
	 * @param value the value; null removes the property stored under the given
	 * name (so pass {@code class}, not {@code sclass}, to remove the CSS class)
	 * @throws WrongValueException if name is null
	 */
	public void setDynamicProperty(String name, Object value) throws WrongValueException {
		if (name == null)
			throw new WrongValueException("name required");

		if (value == null) {
			if (_props != null)
				_props.remove(name);
		} else {
			if (_props == null)
				_props = new LinkedHashMap<String, Object>();
			if ("sclass".equals(name))
				_props.put("class", value);
			else
				_props.put(name, value);
		}
	}

	/** The {@link Native.Helper} that generates HTML.
	 * <p>Text is appended without encoding. When CSP nonces are enabled (the
	 * {@code csp-enabled} and {@code csp-strict-dynamic-enabled} settings are both on),
	 * a {@code script} or {@code style} start tag gets the CSP nonce attribute of the
	 * current execution unless the page specifies a {@code nonce} attribute itself.
	 */
	public static class HtmlHelper implements Helper {
		public Component newNative(String text) {
			final HtmlNativeComponent nc = new HtmlNativeComponent();
			if (text != null)
				nc.setPrologContent(text);
			return nc;
		}

		public void getFirstHalf(StringBuffer sb, String tag, Map<String, Object> props,
				Collection<Namespace> namespaces) {
			if (tag != null)
				sb.append('<').append(tag);

			NativeHelpers.getAttributes(sb, props, namespaces);

			if (tag != null) {
				final String tn = tag.toLowerCase(java.util.Locale.ENGLISH);
				//stamp the open tag here, never by scanning: the buffer carries application data.
				//Skipped when the page wrote its own — a parser drops the second nonce attribute
				if (("script".equals(tn) || "style".equals(tn)) && !hasNonce(props))
					sb.append(HtmlPageRenders.getCspNonceAttr());
				if ("zkhead".equals(tn) || HTMLs.isOrphanTag(tn))
					sb.append('/');
				sb.append('>');
			}
		}

		public void getSecondHalf(StringBuffer sb, String tag) {
			if (tag != null) {
				final String tn = tag.toLowerCase(java.util.Locale.ENGLISH);
				if ("zkhead".equals(tn) || HTMLs.isOrphanTag(tn))
					return;

				sb.append("</").append(tag).append('>');
			}
		}

		public void appendText(StringBuffer sb, String text) {
			sb.append(text); //don't encode (bug 2689443)
		}

		/** Returns whether the page supplied a nonce attribute itself (case-insensitively). */
		private static boolean hasNonce(Map<String, Object> props) {
			if (props != null)
				for (String name : props.keySet())
					if ("nonce".equalsIgnoreCase(name))
						return true;
			return false;
		}
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(5);

	static {
		_properties.put("id", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((HtmlNativeComponent) cmp).setId(value);
			}

			public String getValue(Component cmp) {
				return ((HtmlNativeComponent) cmp).getId();
			}
		});

		_properties.put("tag", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((HtmlNativeComponent) cmp).setTag(value);
			}

			public String getValue(Component cmp) {
				return ((HtmlNativeComponent) cmp).getTag();
			}
		});

		_properties.put("epilogContent", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((HtmlNativeComponent) cmp).setEpilogContent(value);
			}

			public String getValue(Component cmp) {
				return ((HtmlNativeComponent) cmp).getEpilogContent();
			}
		});
		_properties.put("prologContent", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((HtmlNativeComponent) cmp).setPrologContent(value);
			}

			public String getValue(Component cmp) {
				return ((HtmlNativeComponent) cmp).getPrologContent();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/** The extra controls of {@link HtmlNativeComponent}, returned by {@link #getExtraCtrl}.
	 * It is used only by component developers.
	 * <p>It implements {@link DirectContent}, so the component is rendered directly,
	 * and {@link PrologAllowed}, whose prolog content is generated before the start tag.
	 */
	protected class ExtraCtrl implements DirectContent, PrologAllowed {
		public void setPrologContent(String prolog) {
			_prefix = prolog;
			//Notice: it is used as prefix (shown before the tag and children)
			//while _prolog is the text shown after the tag and before the children
		}
	}
}
