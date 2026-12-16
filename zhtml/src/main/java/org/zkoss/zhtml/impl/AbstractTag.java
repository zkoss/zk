/* AbstractTag.java

	Purpose:

	Description:

	History:
		Tue Oct  4 09:15:59     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml.impl;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.owasp.encoder.Encode;

import org.zkoss.html.HTMLs;
import org.zkoss.image.Images;
import org.zkoss.lang.Objects;
import org.zkoss.zk.au.DeferredValue;
import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.ext.DynamicPropertied;
import org.zkoss.zk.ui.ext.RawId;
import org.zkoss.zk.ui.ext.render.DirectContent;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.ComponentCtrl;
import org.zkoss.zk.ui.sys.ComponentsCtrl;
import org.zkoss.zk.ui.sys.HtmlPageRenders;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;

/**
 * The base class of the ZHTML components, each of which represents one HTML element. The
 * attributes of the element are kept as dynamic properties ({@link #setDynamicProperty}) and
 * rendered as HTML attributes; a subclass passes its tag name to {@link #AbstractTag(String)}
 * and adds typed accessors for the attributes of its element. Each typed setter calls
 * {@link #setDynamicProperty}, which describes how a change reaches an element already rendered.
 *
 * <p>To use ZHTML components in a ZUL page, declare the {@code xhtml} namespace. Each element in
 * that namespace becomes a component on the server, so it can listen to events and take part in
 * data binding. For example, where the view model has a {@code selected} command that takes an
 * {@code item} parameter:
 * <pre>{@code
 * <window apply="org.zkoss.bind.BindComposer"
 *     viewModel="@id('vm') @init('foo.ItemsViewModel')" xmlns:h="xhtml">
 *     <div children="@load(vm.items)">
 *         <template name="children">
 *             <div>${each}</div>
 *             <h:button onClick="@command('selected', item=each)">Select</h:button>
 *         </template>
 *     </div>
 * </window>
 * }</pre>
 *
 * @author tomyeh
 */
public class AbstractTag extends AbstractComponent implements DynamicPropertied, RawId {
	static {
		addClientEvent(AbstractTag.class, Events.ON_CLICK, 0);
	}

	/**
	 * The tag name, such as {@code "div"}; {@code null} if the no-argument constructor is used and
	 * the subclass has not set it yet.
	 */
	protected String _tagnm;
	private Map<String, Object> _props;

	/**
	 * Creates a component for the given HTML element.
	 * @param tagname the tag name, such as {@code "div"}
	 * @throws IllegalArgumentException if {@code tagname} is null or empty
	 */
	protected AbstractTag(String tagname) {
		if (tagname == null || tagname.length() == 0)
			throw new IllegalArgumentException("A tag name is required");
		_tagnm = tagname;
	}

	/**
	 * Creates a component without a tag name. The subclass must set {@link #_tagnm} before the
	 * component is rendered, or {@link #redraw} throws {@link UiException}.
	 */
	protected AbstractTag() {
	}

	/**
	 * Returns the CSS class names of this element (the HTML {@code class} attribute). It is not
	 * named {@code getClass} because {@link Object#getClass} cannot be overridden.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 */
	public String getSclass() {
		return (String) getDynamicProperty("class");
	}

	/**
	 * Sets the CSS class names of this element (the HTML {@code class} attribute).
	 * @param sclass the class names separated by spaces, or {@code null} to remove the attribute; once rendered,
	 * {@code null} sets the class to the text {@code "null"} instead
	 * @see #getSclass
	 */
	public void setSclass(String sclass) {
		setDynamicProperty("class", sclass);
	}

	/**
	 * Returns the inline CSS style of this element (the HTML {@code style} attribute).
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @see #setStyle
	 */
	public String getStyle() {
		return (String) getDynamicProperty("style");
	}

	/**
	 * Sets the inline CSS style of this element (the HTML {@code style} attribute).
	 *
	 * <p>The style and the visibility stay consistent: if the style specifies {@code display},
	 * the visibility ({@link #isVisible}) is set to whether {@code display} is not {@code none};
	 * otherwise, if this component is not visible, {@code display:none;} is appended to the style.
	 * @param style the CSS style
	 * @see #getStyle
	 * @see #setVisible
	 */
	public void setStyle(String style) {
		setDynamicProperty("style", style);
	}

	/**
	 * Returns the {@code accesskey} attribute, a keyboard shortcut hint for focusing or activating
	 * this element.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getAccesskey() {
		return (String) getDynamicProperty("accesskey");
	}

	/**
	 * Sets the {@code accesskey} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param accesskey the value, or {@code null} to remove the attribute
	 * @see #getAccesskey
	 * @since 8.0.3
	 */
	public void setAccesskey(String accesskey) throws WrongValueException {
		setDynamicProperty("accesskey", accesskey);
	}
	/**
	 * Returns whether the {@code contenteditable} attribute is rendered, as
	 * {@code contenteditable="true"}, which lets the user edit the content of this element.
	 * Without it, the element is still editable if an ancestor is.
	 * <p>Default: {@code false}.
	 * @return whether the attribute is rendered as {@code true}
	 * @since 8.0.3
	 */
	public boolean isContenteditable() {
		final Boolean b = (Boolean) getDynamicProperty("contenteditable");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether to render the {@code contenteditable} attribute, as
	 * {@code contenteditable="true"}.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param contenteditable whether to render the attribute; {@code false} removes it
	 * @see #isContenteditable
	 * @since 8.0.3
	 */
	public void setContenteditable(boolean contenteditable) throws WrongValueException {
		setDynamicProperty("contenteditable", contenteditable ? Boolean.valueOf(contenteditable) : null);
	}
	/**
	 * Returns the {@code dir} attribute, the text direction: {@code "ltr"}, {@code "rtl"} or
	 * {@code "auto"}.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getDir() {
		return (String) getDynamicProperty("dir");
	}

	/**
	 * Sets the {@code dir} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param dir the value, or {@code null} to remove the attribute
	 * @see #getDir
	 * @since 8.0.3
	 */
	public void setDir(String dir) throws WrongValueException {
		setDynamicProperty("dir", dir);
	}
	/**
	 * Returns whether the {@code draggable} attribute is rendered, as {@code draggable="true"},
	 * which lets the user drag this element. Without it, the browser default applies: images and
	 * links with an {@code href} are draggable anyway.
	 * <p>Default: {@code false}.
	 * @return whether the attribute is rendered as {@code true}
	 * @since 8.0.3
	 */
	public boolean isDraggable() {
		final Boolean b = (Boolean) getDynamicProperty("draggable");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether to render the {@code draggable} attribute, as {@code draggable="true"}.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param draggable whether to render the attribute; {@code false} removes it
	 * @see #isDraggable
	 * @since 8.0.3
	 */
	public void setDraggable(boolean draggable) throws WrongValueException {
		setDynamicProperty("draggable", draggable ? Boolean.valueOf(draggable) : null);
	}
	/**
	 * Returns whether this element is hidden (the {@code hidden} attribute).
	 * <p>Default: {@code false}.
	 * @return whether the attribute is rendered as {@code true}
	 * @since 8.0.3
	 */
	public boolean isHidden() {
		final Boolean b = (Boolean) getDynamicProperty("hidden");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether this element is hidden (the {@code hidden} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param hidden whether to render the attribute; {@code false} removes it
	 * @see #isHidden
	 * @since 8.0.3
	 */
	public void setHidden(boolean hidden) throws WrongValueException {
		setDynamicProperty("hidden", hidden ? Boolean.valueOf(hidden) : null);
	}
	/**
	 * Returns the {@code lang} attribute, the language of the content, such as {@code "en"} or
	 * {@code "zh-TW"}.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getLang() {
		return (String) getDynamicProperty("lang");
	}

	/**
	 * Sets the {@code lang} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param lang the value, or {@code null} to remove the attribute
	 * @see #getLang
	 * @since 8.0.3
	 */
	public void setLang(String lang) throws WrongValueException {
		setDynamicProperty("lang", lang);
	}
	/**
	 * Returns whether the {@code spellcheck} attribute is rendered, as {@code spellcheck="true"},
	 * which asks the browser to check the content of this element for spelling errors. Without it,
	 * the browser decides, and usually checks editable content anyway.
	 * <p>Default: {@code false}.
	 * @return whether the attribute is rendered as {@code true}
	 * @since 8.0.3
	 */
	public boolean isSpellcheck() {
		final Boolean b = (Boolean) getDynamicProperty("spellcheck");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether to render the {@code spellcheck} attribute, as {@code spellcheck="true"}.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param spellcheck whether to render the attribute; {@code false} removes it
	 * @see #isSpellcheck
	 * @since 8.0.3
	 */
	public void setSpellcheck(boolean spellcheck) throws WrongValueException {
		setDynamicProperty("spellcheck", spellcheck ? Boolean.valueOf(spellcheck) : null);
	}
	/**
	 * Returns the {@code tabindex} attribute, the position of this element in the sequential
	 * keyboard navigation (tab order); a negative value makes it focusable but skipped by the Tab
	 * key.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public Integer getTabindex() {
		return (Integer) getDynamicProperty("tabindex");
	}

	/**
	 * Sets the {@code tabindex} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param tabindex the value, or {@code null} to remove the attribute
	 * @see #getTabindex
	 * @since 8.0.3
	 */
	public void setTabindex(Integer tabindex) throws WrongValueException {
		setDynamicProperty("tabindex", tabindex);
	}
	/**
	 * Returns the {@code title} attribute, the advisory information about this element, which
	 * browsers usually show as a tooltip.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.0.3
	 */
	public String getTitle() {
		return (String) getDynamicProperty("title");
	}

	/**
	 * Sets the {@code title} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param title the value, or {@code null} to remove the attribute
	 * @see #getTitle
	 * @since 8.0.3
	 */
	public void setTitle(String title) throws WrongValueException {
		setDynamicProperty("title", title);
	}

	/**
	 * Returns the tag name of the HTML element, such as {@code "div"}.
	 * @return the tag name, or {@code null} if it is not set yet
	 */
	public String getTag() {
		return _tagnm;
	}

	/**
	 * Returns whether the given name can be used as an attribute of this element: any name except
	 * {@code null} and the ZK attributes {@code use}, {@code if}, {@code unless}, {@code apply}
	 * and {@code forEach}.
	 */
	public boolean hasDynamicProperty(String name) {
		return ComponentsCtrl.isReservedAttribute(name);
	}

	/**
	 * Returns the attributes of this element in the order they were added, or {@code null} if no
	 * attribute has ever been set; once one is set, the map stays, empty after all are removed.
	 * Changing a value keeps its place; removing an attribute and setting it again moves it to the
	 * end. The returned map is the internal one, not a copy.
	 */
	public Map<String, Object> getDynamicProperties() {
		return _props;
	}

	/**
	 * Returns the value of the given attribute, or {@code null} if it is not set.
	 * <p>The value is the object passed to {@link #setDynamicProperty}, such as a {@link Boolean}
	 * or an {@link Integer}, except that {@code style} and {@code textContent} are a
	 * {@link String}, and {@code src} is an internal wrapper that encodes the URL when the tag is
	 * rendered.
	 */
	public Object getDynamicProperty(String name) {
		return _props != null ? _props.get(name) : null;
	}

	/**
	 * Sets the given attribute of this element. A {@code null} value removes the attribute.
	 *
	 * <p>The value is kept as is and rendered by {@link Objects#toString}, except for:
	 * <ul>
	 * <li>{@code style}: kept consistent with the visibility; see {@link #setStyle}.</li>
	 * <li>{@code src}: the URL is encoded by {@link Execution#encodeURL} when the tag is rendered;
	 * {@code null} does not remove the attribute but sets it to the data URL of a blank
	 * 1x1 GIF image.</li>
	 * <li>{@code textContent}: not rendered as an attribute but as the encoded text right after the
	 * start tag; setting it redraws this component if it has children.</li>
	 * </ul>
	 * <p>If this component is already rendered, the change is sent to the client, which assigns
	 * the value to the DOM property of the same name ({@code element[name] = value}); only
	 * {@code checked}, {@code value}, {@code style}, {@code class}, {@code disabled} and
	 * {@code readOnly} are handled separately. So the rendered element changes only if the name is
	 * also a DOM property that reflects the attribute, such as {@code title}, but not
	 * {@code tabindex}, whose DOM property is {@code tabIndex}; and a {@code null} value does not
	 * remove the attribute but assigns {@code null} to the property, which a string property such
	 * as {@code title} or {@code class} turns into the text {@code "null"}. The server state, and so the next
	 * rendering, always changes.
	 * @param name the attribute name
	 * @param value the value
	 * @throws WrongValueException if {@code name} is null or not allowed
	 * ({@link #hasDynamicProperty})
	 */
	public void setDynamicProperty(String name, Object value) throws WrongValueException {
		if (name == null)
			throw new WrongValueException("name is required");
		if (!hasDynamicProperty(name))
			throw new WrongValueException("Attribute not allowed: " + name
					+ "\nSpecify the ZK namespace if you want to use special ZK attributes");

		String sval = Objects.toString(value);
		if ("style".equals(name)) {
			sval = filterStyle(sval);
			setDynaProp(name, sval);
		} else if ("src".equals(name)) {
			// ZK-3011: should defer until render
			EncodedURL url = new EncodedURL(sval);
			setDynaProp(name, url);
			sval = (String) url.getValue();
		} else if ("textContent".equals(name)) {
			setDynaProp(name, sval);
			if (!getChildren().isEmpty())
				invalidate();
		} else
			setDynaProp(name, value);
		// B80-ZK-2716: style and textContent are both dynamiccProperty
		smartUpdate("dynamicProperty", new String[] { name, sval }, true);
	}

	private String getEncodedURL(String src) {
		if (src == null)
			return Images.BASE64SPACERIMAGE;

		final Desktop dt = getDesktop(); // it might not belong to any desktop
		return dt != null ? dt.getExecution().encodeURL(src) : "";
	}

	private String filterStyle(String style) {
		if (style != null) {
			final int j = HTMLs.getSubstyleIndex(style, "display");
			if (j >= 0) {
				super.setVisible(!"none".equals(HTMLs.getSubstyleValue(style, j)));
				return style;
			}
		}

		if (!isVisible()) {
			int len = style != null ? style.length() : 0;
			if (len == 0)
				return "display:none;";
			if (style.charAt(len - 1) != ';')
				style += ';';
			style += "display:none;";
		}
		return style;
	}

	/** Set the dynamic property 'blindly'. */
	private void setDynaProp(String name, Object value) {
		if (value == null) {
			if (_props != null)
				_props.remove(name);
		} else {
			if (_props == null)
				_props = new LinkedHashMap<String, Object>();
			_props.put(name, value);
		}
	}

	/**
	 * Returns whether to hide the id attribute of this element.
	 * <p>Default: {@code false}; {@link org.zkoss.zhtml.Html}, {@link org.zkoss.zhtml.Head} and
	 * {@link org.zkoss.zhtml.Title} return {@code true}.
	 * <p>The rendering no longer calls this method, whatever it returns. When the page is rendered
	 * as HTML, the id attribute is written only if an id is assigned ({@link #setId}); when the
	 * element is rendered at the client, as in an Ajax update, the id attribute is always written,
	 * with the UUID if no id is assigned.
	 * @return whether to hide the id attribute
	 */
	protected boolean shallHideId() {
		return false;
	}

	/**
	 * Changes the visibility of this component and keeps the style ({@link #getStyle})
	 * consistent: hiding it sets {@code display:none} in the style, and showing it removes
	 * {@code display:none} from the style.
	 *
	 * @return the previous visibility
	 */
	public boolean setVisible(boolean visible) {
		final boolean old = super.setVisible(visible);
		if (old != visible) {
			final String style = getStyle();
			if (visible) {
				if (style != null) {
					final int j = HTMLs.getSubstyleIndex(style, "display");
					if (j >= 0) {
						final String val = HTMLs.getSubstyleValue(style, j);
						if ("none".equals(val)) {
							String newstyle = style.substring(0, j);
							final int k = style.indexOf(';', j + 7);
							if (k >= 0)
								newstyle += style.substring(k + 1);
							setDynaProp("style", newstyle);
						}
					}
				}
			} else {
				if (style == null) {
					setDynaProp("style", "display:none;");
				} else {
					final int j = HTMLs.getSubstyleIndex(style, "display");
					if (j >= 0) {
						final String val = HTMLs.getSubstyleValue(style, j);
						if (!"none".equals(val)) {
							String newstyle = style.substring(0, j) + "display:none;";
							final int k = style.indexOf(';', j + 7);
							if (k >= 0)
								newstyle += style.substring(k + 1);
							setDynaProp("style", newstyle);
						}
					} else {
						final int len = style.length();
						String newstyle = len > 0 && style.charAt(len - 1) != ';' ? style + ';'
								: style;
						setDynaProp("style", style + "display:none;");
					}
				}
			}
		}
		return old;
	}

	/**
	 * Returns the widget class, {@code "zhtml.Widget"}.
	 *
	 * @return {@code "zhtml.Widget"}
	 * @since 5.0.0
	 */
	public String getWidgetClass() {
		return "zhtml.Widget";
	}

	/**
	 * Renders this component. When the page is rendered as HTML (such as a ZHTML page), the
	 * element is written as HTML tags, and a {@code <script>} or {@code <style>} element without a
	 * {@code nonce} attribute gets the Content Security Policy nonce of the page, if one is
	 * configured. Otherwise, such as in an Ajax update, the JavaScript code that creates the
	 * widget is written.
	 * @throws UiException if the tag name is not set
	 */
	public void redraw(java.io.Writer out) throws java.io.IOException {
		if (_tagnm == null)
			throw new UiException("The tag name is not initialized yet");

		final Execution exec = Executions.getCurrent();
		if (exec == null || exec.isAsyncUpdate(null) || !HtmlPageRenders.isDirectContent(exec)) {
			super.redraw(out); // generate JavaScript
			return;
		}

		TagRenderContext rc = PageRenderer.getTagRenderContext(exec);
		final boolean rcRequired = rc == null;
		Object ret = null;
		if (rcRequired) {
			ret = PageRenderer.beforeRenderTag(exec);
			rc = PageRenderer.getTagRenderContext(exec);
		}

		String prologHalf = getPrologHalf(false);
		if (("script".equalsIgnoreCase(_tagnm) || "style".equalsIgnoreCase(_tagnm)) && !hasNonce(_props)) {
			//insert after the tag name, never by scanning: the attribute values that follow are
			//application data. Skipped when the tag has one — a parser drops the second nonce
			final int at = 1 + _tagnm.length();
			prologHalf = prologHalf.substring(0, at) + HtmlPageRenders.getCspNonceAttr() + prologHalf.substring(at);
		}
		out.write(prologHalf);
		rc.renderBegin(this, getClientEvents(), getSpecialRendererOutput(this), false);

		redrawChildrenDirectly(rc, exec, out);

		out.write(getEpilogHalf());
		rc.renderEnd(this);

		if (rcRequired) {
			out.write(rc.complete());
			PageRenderer.afterRenderTag(exec, ret);
		}
	}

	/**
	 * Renders the children as HTML tags to the given output. It is called only when
	 * {@link #redraw} writes this element as HTML tags; when {@link #redraw} writes JavaScript
	 * code instead, {@link #redrawChildren} is called.
	 * <p>Override this method if the subclass renders more content between the start and end tags.
	 *
	 * @param rc the context that renders the HTML tags
	 * @param exec the current execution
	 * @param out the writer to write the HTML tags to
	 * @throws java.io.IOException if it fails to write to {@code out}
	 * @since 5.0.7
	 */
	protected void redrawChildrenDirectly(TagRenderContext rc, Execution exec, java.io.Writer out)
			throws java.io.IOException {
		for (Component child = getFirstChild(); child != null;) {
			Component next = child.getNextSibling();
			if (((ComponentCtrl) child).getExtraCtrl() instanceof DirectContent) {
				((ComponentCtrl) child).redraw(out);
			} else {
				HtmlPageRenders.setDirectContent(exec, false);
				rc.renderBegin(child, null, getSpecialRendererOutput(child), true);
				HtmlPageRenders.outStandalone(exec, child, out);
				rc.renderEnd(child);
				HtmlPageRenders.setDirectContent(exec, true);
			}
			child = next;
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer)
			throws java.io.IOException {
		super.renderProperties(renderer);
		render(renderer, "prolog", getPrologHalf(false));
		render(renderer, "epilog", getEpilogHalf());
	}

	private static boolean hasNonce(Map<String, Object> props) {
		if (props != null)
			for (String name : props.keySet())
				if ("nonce".equalsIgnoreCase(name))
					return true;
		return false;
	}

	String getPrologHalf(boolean hideUuidIfNoId) {
		final StringBuilder sb = new StringBuilder(128).append('<').append(_tagnm);

//		Do this at client side for ZK-5270
//		if ((!hideUuidIfNoId && !shallHideId()) || getId().length() > 0)
//			sb.append(" id=\"").append(getUuid()).append('"');
		if (!getId().isEmpty()) // ZK-5841: self-defined id should be rendered
			sb.append(" id=\"").append(getUuid()).append('"');

		if (_props != null) {
			for (Iterator it = _props.entrySet().iterator(); it.hasNext();) {
				final Map.Entry me = (Map.Entry) it.next();
				if (!"textContent".equals(me.getKey())) {
					// ZK-3011: should getValue if it's a deferredValue
					Object v = me.getValue();
					if (v instanceof DeferredValue) {
						v = ((DeferredValue) v).getValue();
					}
					sb.append(' ').append(me.getKey()).append("=\"")
							.append(Encode.forHtmlAttribute(Objects.toString(v))).append('"');
				}
			}
		}

		if (!isOrphanTag())
			sb.append('/');

		sb.append('>');

		Object textContent = getDynamicProperty("textContent");
		if (textContent != null)
			sb.append(Encode.forHtml((String) textContent));
		return sb.toString();
	}

	String getEpilogHalf() {
		return isOrphanTag() ? "</" + _tagnm + '>' : "";
	}

	/**
	 * Returns {@link #isOrphanTag}: a void element that {@link HTMLs#isOrphanTag} lists, such as
	 * {@code <br>}, cannot have children.
	 * @return {@code true} if this element can have children, {@code false} for a void
	 * element such as {@code <br>}
	 */
	protected boolean isChildable() {
		return isOrphanTag();
	}

	/**
	 * Returns whether this element is rendered with an end tag, as {@code <tag>...</tag>}.
	 * It returns {@code false} for the void elements that
	 * {@link HTMLs#isOrphanTag} lists, such as {@code <br>}, {@code <img>} or
	 * {@code <input>}, which are rendered as {@code <tag/>}.
	 *
	 * @return {@code true} if this element is rendered with an end tag
	 * @since 5.0.8
	 */
	protected boolean isOrphanTag() {
		return !HTMLs.isOrphanTag(_tagnm);
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(
			5);

	static {
		_properties.put("id", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((AbstractTag) cmp).setId(value);
			}

			public String getValue(Component cmp) {
				return ((AbstractTag) cmp).getId();
			}
		});
		_properties.put("sclass", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((AbstractTag) cmp).setSclass(value);
			}

			public String getValue(Component cmp) {
				return ((AbstractTag) cmp).getSclass();
			}
		});
		_properties.put("style", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((AbstractTag) cmp).setStyle(value);
			}

			public String getValue(Component cmp) {
				return ((AbstractTag) cmp).getStyle();
			}
		});
		_properties.put("visible", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean value) {
				((AbstractTag) cmp).setVisible(value);
			}

			public Boolean getValue(Component cmp) {
				return ((AbstractTag) cmp).isVisible();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	public Object clone() {
		final AbstractTag clone = (AbstractTag) super.clone();
		if (clone._props != null)
			clone._props = new LinkedHashMap<String, Object>(clone._props);
		return clone;
	}

	public String toString() {
		return "[" + _tagnm + ' ' + super.toString() + ']';
	}

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/**
	 * The extra controls of this component, returned by {@link #getExtraCtrl}. It implements
	 * {@link DirectContent}, so a parent ZHTML component renders this component as HTML tags
	 * directly. A subclass that needs more controls can extend it and override
	 * {@link #getExtraCtrl}.
	 */
	protected class ExtraCtrl implements DirectContent {
	}

	// ZK-3097
	private class EncodedURL implements org.zkoss.zk.au.DeferredValue, Serializable {
		private String _src;

		public EncodedURL(String src) {
			_src = src;
		}

		public Object getValue() {
			return getEncodedURL(_src);
		}
	}
}
