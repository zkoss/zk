/* A.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Sep 22, 2009 4:05:38 PM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.impl.LabelImageElement;

/**
 * An anchor that is rendered as an HTML <code>a</code> element, with an optional
 * label and image.
 * <p>Default {@link #getZclass}: z-a.
 * @author jumperchen
 * @since 5.0.0
 */
public class A extends LabelImageElement implements org.zkoss.zk.ui.ext.Disable {
	private AuxInfo _auxinf;

	static {
		addClientEvent(A.class, Events.ON_FOCUS, CE_DUPLICATE_IGNORE);
		addClientEvent(A.class, Events.ON_BLUR, CE_DUPLICATE_IGNORE);
	}

	/** Constructs an anchor with neither label nor image.
	 */
	public A() {
	}

	/** Constructs an anchor with the given label.
	 * @param label the label, or null for no label.
	 */
	public A(String label) {
		super(label);
	}

	/** Constructs an anchor with the given label and image.
	 * @param label the label, or null for no label.
	 * @param image the URI of the image, or null for no image.
	 * @see #setImage
	 */
	public A(String label, String image) {
		super(label, image);
	}

	/** Returns whether it is disabled.
	 * A disabled anchor ignores the user's click on the client.
	 * <p>Default: false.
	 */
	public boolean isDisabled() {
		return _auxinf != null && _auxinf.disabled;
	}

	/** Sets whether it is disabled.
	 * <p>If the value changes, the client is updated.
	 * @param disabled true to disable the anchor.
	 * @see #isDisabled
	 */
	public void setDisabled(boolean disabled) {
		if ((_auxinf != null && _auxinf.disabled) != disabled) {
			initAuxInfoForA().disabled = disabled;
			smartUpdate("disabled", isDisabled());
		}
	}

	/** Returns a list of component IDs that shall be disabled when the user
	 * clicks this anchor.
	 * <p>Default: null.
	 * @return the comma-separated list, or null if not set.
	 * @see #setAutodisable
	 * @since 7.0.2
	 */
	public String getAutodisable() {
		return _auxinf != null ? _auxinf.autodisable : null;
	}

	/** Sets a list of component IDs that shall be disabled when the user
	 * clicks this anchor.
	 *
	 * <p>To represent the anchor itself, the developer can specify <code>self</code>.
	 * For example, <code>&lt;a id="ok" autodisable="self,cancel"/&gt;</code>
	 * is the same as <code>&lt;a id="ok" autodisable="ok,cancel"/&gt;</code>
	 * that will disable
	 * both the ok and cancel anchor when an user clicks it.
	 *
	 * <p>The anchor being disabled will be enabled automatically
	 * once the client receives a response from the server.
	 * In other words, the server doesn't notice if a anchor is disabled
	 * with this method.
	 *
	 * <p>However, if you prefer to enable them later manually, you can
	 * prefix with '+'. For example,
	 * <code>&lt;a id="ok" autodisable="+self,+cancel"/&gt;</code>
	 *
	 * <p>Then, you have to enable them manually such as
	 * <pre><code>if (something_happened){
	 *  ok.setDisabled(false);
	 *  cancel.setDisabled(false);
	 * }
	 * </code></pre>
	 *
	 * <p>If the value changes, the client is updated.
	 * @param autodisable a comma-separated list of component IDs, or null to
	 * disable nothing. An empty string is kept as is.
	 * @see #getAutodisable
	 * @since 7.0.2
	 */
	public void setAutodisable(String autodisable) {
		if (!Objects.equals(_auxinf != null ? _auxinf.autodisable : null, autodisable)) {
			initAuxInfoForA().autodisable = autodisable;
			smartUpdate("autodisable", getAutodisable());
		}
	}

	/** Returns the direction of the layout between the label and the image.
	 * <p>Default: "normal".
	 * @return "normal" or "reverse".
	 */
	public String getDir() {
		return _auxinf != null ? _auxinf.dir : "normal";
	}

	/** Sets the direction to layout with image.
	 * <p>If the value changes, the client is updated.
	 * @param dir either "normal" or "reverse".
	 * @throws WrongValueException if dir is neither "normal" nor "reverse"
	 * (null included).
	 * @see #getDir
	 */
	public void setDir(String dir) throws WrongValueException {
		if (!"normal".equals(dir) && !"reverse".equals(dir))
			throw new WrongValueException(dir);

		if (!Objects.equals(_auxinf != null ? _auxinf.dir : "normal", dir)) {
			initAuxInfoForA().dir = dir;
			smartUpdate("dir", getDir());
		}
	}

	/** Returns the href that the browser shall jump to, if an user clicks
	 * this anchor.
	 * <p>Default: null. If null, the anchor has no function unless you
	 * specify the onClick event listener.
	 * @return the href as set, or null if not set. The client receives it
	 * encoded by {@link org.zkoss.zk.ui.Execution#encodeURL}.
	 */
	public String getHref() {
		return _auxinf != null ? _auxinf.href : null;
	}

	/** Sets the href.
	 * <p>If the value changes, the client is updated.
	 * @param href the href, or null or an empty string to clear it.
	 * @see #getHref
	 */
	public void setHref(String href) {
		if (href != null && href.length() == 0)
			href = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.href : null, href)) {
			initAuxInfoForA().href = href;
			smartUpdate("href", new EncodedHref()); //Bug 1850895
		}
	}

	/** Returns the target frame or window.
	 *
	 * <p>Note: it is useful only if href ({@link #setHref}) is specified.
	 *
	 * <p>Default: null.
	 * @return the target frame or window, or null if not set.
	 */
	public String getTarget() {
		return _auxinf != null ? _auxinf.target : null;
	}

	/** Sets the target frame or window.
	 * <p>If the value changes, the client is updated.
	 * @param target the name of the frame or window to hyperlink, or null or an
	 * empty string to clear it.
	 * @see #getTarget
	 */
	public void setTarget(String target) {
		if (target != null && target.length() == 0)
			target = null;

		if (!Objects.equals(_auxinf != null ? _auxinf.target : null, target)) {
			initAuxInfoForA().target = target;
			smartUpdate("target", getTarget());
		}
	}

	private String getEncodedHref() {
		final Desktop dt = getDesktop();
		return _auxinf != null && _auxinf.href != null && dt != null ? dt.getExecution().encodeURL(_auxinf.href) : null;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		String s;
		if (!"normal".equals(s = getDir()))
			render(renderer, "dir", s);

		render(renderer, "disabled", isDisabled());
		render(renderer, "autodisable", getAutodisable());
		final String href;
		render(renderer, "href", href = getEncodedHref());
		render(renderer, "target", getTarget());

		org.zkoss.zul.impl.Utils.renderCrawlableA(href, getLabel());
	}

	@Override
	protected void renderCrawlable(String label) throws java.io.IOException {
		//does nothing since generated in renderProperties
	}

	private AuxInfo initAuxInfoForA() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	@Override
	public String getZclass() {
		return _zclass != null ? _zclass : "z-a";
	}

	private class EncodedHref implements org.zkoss.zk.au.DeferredValue {
		public Object getValue() {
			return getEncodedHref();
		}
	}

	private static class AuxInfo implements java.io.Serializable, Cloneable {
		private String dir = "normal";
		private String href, target;
		private String autodisable;
		protected String upload;
		private boolean disabled;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}
