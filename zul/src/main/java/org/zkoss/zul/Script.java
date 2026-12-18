/* Script.java

{{IS_NOTE
	Purpose:

	Description:

	History:
		Sun Oct 15 12:15:47     2006, Created by tomyeh
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.Writer;

import org.owasp.encoder.Encode;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.sys.ComponentRedraws;
import org.zkoss.zk.ui.sys.HtmlPageRenders;

/**
 * A component to generate script codes that will be evaluated at the client.
 * It is similar to HTML SCRIPT tag, except the defer option ({@link #setDefer})
 * will cause the evaluation of JavaScript until the widget has been
 * instantiated and mounted to the DOM tree.
 *
 * <p>Note: it is the script codes running at the client, not at the
 * server. Don't confuse it with the <code>zscript</code> element.
 *
 * <p>There are several way to embed script codes in a ZUML page:
 *
 * <p>Approach 1: Specify the URL of the JS file without defer.
 * The JavaScript codes are evaluated as soon as the file is loaded.
 * <pre><code>&lt;script src="my.js"/&gt;
 * </code></pre>
 *
 * <p>Approach 2: Specify the JavaScript codes directly without defer.
 * The JavaScript codes are evaluated immediately before the widget is
 * instantiated, so you cannot access any widget. Rather, it is used to
 * do desktop-level initialization, such as defining a widget class, and
 * a global function.
 * <pre><code>&lt;script defer="true"&gt;
 * zk.$package('foo');
 * zk.load('zul.wgt', function () {
 * foo.Foo = zk.$extends(zul.Widget, {
 * //...
 *&lt;/script&gt;
 * </code></pre>
 *
 * <p>Approach 3: Specify the JavaScript codes directly with defer.
 * The JavaScipt codes are evaluated after the widget is instantiated and
 * mounted. Moreover, <code>this</code> references to the script widget,
 * so you can access the widgets as follows.
 * <pre><code>&lt;script defer="true"&gt;
 * this.getFellow('l').setValue('new value');
 * //...
 *&lt;/script&gt;
 * </code></pre>
 *
 * <p>Alternative to {@link Script}, you can use the script directive
 * as shown below..
 *
 * <pre>{@code <?script src="/js/mine.js"?>
 * <?script content="zk.useStackup='auto';"?>
 * }</pre>
 *
 * <p>The component has no child.
 *
 * @author tomyeh
 */
public class Script extends AbstractComponent {
	private String _src, _charset;
	private String _content;
	private String _packages;
	private boolean _defer;

	/** Constructs a script component with no source and no content.
	 */
	public Script() {
	}

	/** Constructs a script component with the specified content.
	 * @param content the content (the code snippet).
	 * @since 6.0.0
	 */
	public Script(String content) {
		setContent(content);
	}

	/** Returns the character encoding of the source.
	 * It is used with {@link #getSrc}.
	 *
	 * <p>Default: null. The client then loads the source as UTF-8, except that
	 * the browser decides for a source written into the page on the initial load
	 * ({@link #isDefer} is false).
	 * @return the character encoding, or null if not set.
	 */
	public String getCharset() {
		return _charset;
	}

	/** Sets the character encoding of the source.
	 * It is used with {@link #setSrc}.
	 * <p>If the value changes, the client is updated, but a source that has been
	 * loaded is not loaded again.
	 * @param charset the character encoding, such as "UTF-8". Null or an empty
	 * string clears it.
	 * @see #getCharset
	 */
	public void setCharset(String charset) {
		if (charset != null && charset.length() == 0)
			charset = null;

		if (!Objects.equals(_charset, charset)) {
			_charset = charset;
			smartUpdate("charset", _charset);
		}
	}

	/** Returns the URI of the source that contains the script codes.
	 * <p>Default: null.
	 * @return the URI as set. The client receives it encoded by
	 * {@link org.zkoss.zk.ui.Execution#encodeURL}.
	 */
	public String getSrc() {
		return _src;
	}

	/** Sets the URI of the source that contains the script codes.
	 *
	 * <p>The script codes of {@link #setContent} and the source can be used
	 * together.
	 * <p>If the value changes, the client is updated and loads the source.
	 *
	 * @param src the URI of the source that contains the script codes.
	 * Null or an empty string clears it.
	 * @see #getSrc
	 */
	public void setSrc(String src) {
		if (src != null && src.length() == 0)
			src = null;

		if (!Objects.equals(_src, src)) {
			_src = src;
			smartUpdate("src", new EncodedSrcURL());
		}
	}

	/** Returns whether to defer the execution of the script codes
	 * until the widget is instantiated and mounted.
	 *
	 * <p>Default: false.
	 *
	 * <p>Specifying false (default), if you want to do the desktop-level
	 * (or class-level) initialization, such as defining a widget class
	 * or a global function.
	 * <p>Specifying true, if you want to access widgets. Notice that
	 * <code>this</code> references to this script widget.
	 *
	 * <p>The value takes effect when the component is rendered.
	 * It also decides how a source ({@link #setSrc}) is loaded.
	 * @return true if the execution is deferred until the widget is mounted.
	 */
	public boolean isDefer() {
		return _defer;
	}

	/** Sets whether to defer the execution of the script codes.
	 * <p>It does not update the client, so it is meaningful only before the
	 * component is rendered.
	 * @param defer true to defer the execution until the widget is mounted.
	 * @see #isDefer
	 */
	public void setDefer(boolean defer) {
		_defer = defer;
		//no smart update nor invalidate, since it is meaningless if
		//the peer widget has been created
	}

	/** Returns the content of the script element.
	 * By content we mean the JavaScript codes that will be enclosed
	 * by the HTML SCRIPT element.
	 *
	 * <p>Default: null.
	 *
	 * <p>Deriving class can override this method to return whatever
	 * it prefers (ignored if null).
	 * @return the script codes, or null if none.
	 * @since 3.0.0
	 */
	public String getContent() {
		return _content;
	}

	/** Sets the content of the script element.
	 * By content we mean the JavaScript codes that will be enclosed
	 * by the HTML SCRIPT element.
	 * <p>If the content changes, the client is updated and evaluates the new
	 * script codes.
	 *
	 * @param content the script codes. Null or an empty string clears it.
	 * @see #getContent
	 * @since 3.0.0
	 */
	public void setContent(String content) {
		if (content != null && content.length() == 0)
			content = null;

		if (!Objects.equals(_content, content)) {
			_content = content;
			smartUpdate("content", getContent());
			//allow deriving to override getContent()
		}
	}

	/** Returns the list of packages to load before the script runs,
	 * i.e., before {@link #getContent} is evaluated or the {@link #getSrc} file is loaded.
	 * <p>When the component is rendered, this order is guaranteed only if {@link #isDefer}
	 * is true. If false, the content does not wait for the packages, and neither does
	 * a source written into the page on the initial load.
	 * <p>Default: null.
	 * @return the comma-separated list of packages, or null if none.
	 * @since 5.0.0
	 */
	public String getPackages() {
		return _packages;
	}

	/** Sets the list of packages to load before the script runs,
	 * i.e., before {@link #getContent} is evaluated or the {@link #getSrc} file is loaded.
	 * If more than a package to load, separate them with comma.
	 * <p>When the component is rendered, this order is guaranteed only if {@link #isDefer}
	 * is true (see {@link #getPackages}).
	 * <p>If the value changes, the client is updated.
	 * @param packages the packages to load. Null or an empty string clears it.
	 * @see #getPackages
	 * @since 5.0.0
	 */
	public void setPackages(String packages) {
		if (packages != null && packages.length() == 0)
			packages = null;

		if (!Objects.equals(_packages, packages)) {
			_packages = packages;
			smartUpdate("packages", _packages);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		final String cnt = getContent();
		//allow deriving to override getContent()
		if (cnt != null)
			if (_defer)
				renderer.renderDirectly("content", "function(){\n" + cnt + "\n}");
			else {
				Writer out = ComponentRedraws.getScriptBuffer();

				// B65-ZK-1836
				out.write(cnt.replaceAll("</(?i)(?=script>)", "<\\\\/"));
				out.write('\n');
			}

		if (_src != null) {
			final HtmlPageRenders.RenderContext rc = _defer ? null : HtmlPageRenders.getRenderContext(null);
			if (rc != null && rc.perm != null) {
				final Writer cwout = rc.perm;
				//stamp the open tag here: the buffer also carries src/charset, so scanning is unsafe
				cwout.write("\n<script");
				cwout.write(HtmlPageRenders.getCspNonceAttr());
				cwout.write(" id=\"");
				cwout.write(getUuid());
				cwout.write("\" type=\"text/javascript\" src=\"");
				//hand-built attribute: an unencoded quote would close the tag and open a new one
				cwout.write(Encode.forHtmlAttribute(getEncodedSrcURL()));
				cwout.write('"');
				if (_charset != null) {
					cwout.write(" charset=\"");
					cwout.write(Encode.forHtmlAttribute(_charset));
					cwout.write('"');
				}
				cwout.write(">\n</script>\n");
			} else
				render(renderer, "src", getEncodedSrcURL());
		}

		render(renderer, "charset", _charset);
		render(renderer, "packages", _packages);
	}

	/** Not childable. */
	protected boolean isChildable() {
		return false;
	}

	private String getEncodedSrcURL() {
		if (_src == null)
			return null;

		final Desktop dt = getDesktop();
		return dt != null ? dt.getExecution().encodeURL(_src) : null;
	}

	private class EncodedSrcURL implements org.zkoss.zk.au.DeferredValue {
		public Object getValue() {
			return getEncodedSrcURL();
		}
	}
}
