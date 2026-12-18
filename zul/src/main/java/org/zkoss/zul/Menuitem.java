/* Menuitem.java

	Purpose:
		
	Description:
		
	History:
		Thu Sep 22 10:58:23     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.CheckEvent;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.ext.Uploads;
import org.zkoss.zul.impl.LabelImageElement;

/**
 * A single choice in a {@link Menupopup} element.
 * It acts much like a button but it is rendered on a menu.
 * It can be a child of a {@link Menupopup} or a {@link Menubar}, and it cannot
 * have children.
 *
 * <p>Events:
 * <ul>
 * <li>onClick: sent when the user clicks an enabled menuitem that has no href
 * and a listener is registered.</li>
 * <li>onCheck ({@link org.zkoss.zk.ui.event.CheckEvent}): sent when the user selects
 * the item and the client toggles its checked state, see {@link #setAutocheck}.</li>
 * <li>onUpload ({@link org.zkoss.zk.ui.event.UploadEvent}): sent after a file is
 * uploaded, if {@link #setUpload} is specified.</li>
 * </ul>
 *
 * <p>Default {@link #getZclass}: z-menuitem. (since 3.5.0)
 * @author tomyeh
 */
public class Menuitem extends LabelImageElement implements org.zkoss.zk.ui.ext.Disable,
		org.zkoss.zk.ui.ext.Uploadable {
	private AuxInfo _auxinf;

	static {
		addClientEvent(Menuitem.class, Events.ON_CHECK, CE_IMPORTANT);
		addClientEvent(Menuitem.class, Events.ON_UPLOAD, 0);
	}

	/** Creates a menuitem with no label and no image.
	 */
	public Menuitem() {
	}

	/** Creates a menuitem with the specified label.
	 * @param label the label of the menuitem
	 */
	public Menuitem(String label) {
		super(label);
	}

	/** Creates a menuitem with the specified label and image.
	 * @param label the label of the menuitem
	 * @param src the URI of the image of the menuitem
	 */
	public Menuitem(String label, String src) {
		super(label, src);
	}

	/** Returns whether the check mark shall be displayed in front
	 * of each item.
	 * <p>Default: false.
	 * @return whether the check mark is displayed
	 * @see #setCheckmark
	 * @since 3.5.0
	 */
	public boolean isCheckmark() {
		return _auxinf != null && _auxinf.checkmark;
	}

	/** Sets whether the check mark shall be displayed in front
	 * of each item.
	 * <p>Whether the mark is shown checked is decided by {@link #isChecked};
	 * {@link #setChecked} with true turns the check mark on as well.
	 * If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param checkmark whether to display the check mark
	 * @see #isCheckmark
	 * @since 3.5.0
	 */
	public void setCheckmark(boolean checkmark) {
		if ((_auxinf != null && _auxinf.checkmark) != checkmark) {
			initAuxInfoForMenuitem().checkmark = checkmark;
			smartUpdate("checkmark", isCheckmark());
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-menuitem" : _zclass;
	}

	/**
	 * Sets whether it is disabled.
	 * <p>A disabled menuitem ignores clicks. If the value is changed, it is sent
	 * to the client with {@link #smartUpdate}.
	 * @param disabled whether the menuitem is disabled
	 * @see #isDisabled
	 * @since 3.0.1
	 */
	public void setDisabled(boolean disabled) {
		if ((_auxinf != null && _auxinf.disabled) != disabled) {
			initAuxInfoForMenuitem().disabled = disabled;
			smartUpdate("disabled", isDisabled());
		}
	}

	/** Returns whether it is disabled.
	 * <p>Default: false.
	 * @return whether the menuitem is disabled
	 * @see #setDisabled
	 * @since 3.0.1
	 */
	public boolean isDisabled() {
		return _auxinf != null && _auxinf.disabled;
	}

	/** Returns a list of component IDs that shall be disabled when the user
	 * clicks this menuitem.
	 * <p>Default: null.
	 * @return the comma-separated list of component IDs, or null if not set
	 * @see #setAutodisable
	 * @since 5.0.7
	 */
	public String getAutodisable() {
		return _auxinf != null ? _auxinf.autodisable : null;
	}

	/** Sets a list of component IDs that shall be disabled when the user
	 * clicks this menuitem.
	 *
	 * <p>To represent the menuitem itself, the developer can specify <code>self</code>.
	 * For example, <code>&lt;menuitem id="ok" autodisable="self,cancel"/&gt;</code>
	 * is the same as <code>&lt;menuitem id="ok" autodisable="ok,cancel"/&gt;</code>
	 * that will disable
	 * both the ok and cancel menuitem when an user clicks it.
	 *
	 * <p>The menuitem being disabled will be enabled automatically
	 * once the client receives a response from the server.
	 * In other words, the server doesn't notice if a menuitem is disabled
	 * with this method.
	 *
	 * <p>However, if you prefer to enable them later manually, you can
	 * prefix with '+'. For example,
	 * <code>&lt;menuitem id="ok" autodisable="+self,+cancel"/&gt;</code>
	 *
	 * <p>Then, you have to enable them manually such as
	 * <pre><code>if (something_happened){
	 *  ok.setDisabled(false);
	 *  cancel.setDisabled(false);
	 *}</code></pre>
	 *
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * <p>Default: null.
	 * @param autodisable a comma-separated list of component IDs, each optionally
	 * prefixed with '+'; {@code self} stands for this menuitem. Null or empty
	 * disables nothing.
	 * @see #getAutodisable
	 * @since 5.0.7
	 */
	public void setAutodisable(String autodisable) {
		if (!Objects.equals(_auxinf != null ? _auxinf.autodisable : null, autodisable)) {
			initAuxInfoForMenuitem().autodisable = autodisable;
			smartUpdate("autodisable", getAutodisable());
		}
	}

	/** Returns the value.
	 * <p>Default: "".
	 * @return the value, never null
	 * @see #setValue
	 */
	public String getValue() {
		return _auxinf != null ? _auxinf.value : "";
	}

	/** Sets the value.
	 * <p>The value is application data attached to the menuitem; it is sent to the
	 * client with {@link #smartUpdate} when it is changed.
	 * @param value the value; null is treated as an empty string
	 * @see #getValue
	 */
	public void setValue(String value) {
		if (value == null)
			value = "";
		if (!Objects.equals(_auxinf != null ? _auxinf.value : "", value)) {
			initAuxInfoForMenuitem().value = value;
			smartUpdate("value", getValue());
		}
	}

	/** Returns whether it is checked.
	 * <p>Default: false.
	 * @return whether the menuitem is checked
	 * @see #setChecked
	 */
	public boolean isChecked() {
		return _auxinf != null && _auxinf.checked;
	}

	/** Sets whether it is checked.
	 * <p>The check mark is displayed only when {@link #isCheckmark()} is true. Setting
	 * the menuitem checked also turns {@link #setCheckmark the check mark} on
	 * (since 3.5.0).
	 * If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param checked whether the menuitem is checked
	 * @see #isChecked
	 */
	public void setChecked(boolean checked) {
		if ((_auxinf != null && _auxinf.checked) != checked) {
			initAuxInfoForMenuitem().checked = checked;
			if (_auxinf.checked)
				_auxinf.checkmark = true;
			smartUpdate("checked", isChecked());
		}
	}

	/** Returns whether the menuitem check mark will update each time
	 * the menu item is selected.
	 * <p>Default: false.
	 * @return whether the checked state toggles when the user selects the item
	 * @see #setAutocheck
	 */
	public boolean isAutocheck() {
		return _auxinf != null && _auxinf.autocheck;
	}

	/** Sets whether the menuitem check mark will update each time
	 * the menu item is selected.
	 * <p>When the user selects the item, the client toggles its checked state and
	 * sends the onCheck event, which updates {@link #isChecked} at the server.
	 * The check mark is displayed only when {@link #isCheckmark()} is true. (since 3.5.0)
	 * The state is not toggled if the menuitem has an {@link #getHref href}.
	 * If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param autocheck whether the checked state toggles when the user selects the item
	 * @see #isAutocheck
	 */
	public void setAutocheck(boolean autocheck) {
		if ((_auxinf != null && _auxinf.autocheck) != autocheck) {
			initAuxInfoForMenuitem().autocheck = autocheck;
			smartUpdate("autocheck", isAutocheck());
		}
	}

	/** Returns the href.
	 * <p>Default: null. If null, the menuitem has no function unless you
	 * specify the onClick handler.
	 * @return the href, or null if not set
	 * @see #setHref
	 */
	public String getHref() {
		return _auxinf != null ? _auxinf.href : null;
	}

	/** Sets the href.
	 * <p>If it is not null, the menuitem is rendered as a link to it. The href is
	 * encoded by {@link org.zkoss.zk.ui.Execution#encodeURL} before it is sent to
	 * the client. If the value is changed, it is sent to the client with
	 * {@link #smartUpdate}.
	 * @param href the URL the browser shall jump to. Null or an empty string
	 * clears it.
	 * @see #getHref
	 */
	public void setHref(String href) throws WrongValueException {
		if (href != null && href.length() == 0)
			href = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.href : null, href)) {
			initAuxInfoForMenuitem().href = href;
			smartUpdate("href", new EncodedHref()); //Bug 1850895
		}
	}

	/** Returns the target frame or window.
	 *
	 * <p>Note: it is useful only if href ({@link #setHref}) is specified
	 * (i.e., use the onClick listener).
	 *
	 * <p>Default: null.
	 * @return the target, or null if not set
	 * @see #setTarget
	 */
	public String getTarget() {
		return _auxinf != null ? _auxinf.target : null;
	}

	/** Sets the target frame or window.
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param target the name of the frame or window to hyperlink. Null or an
	 * empty string clears it.
	 * @see #getTarget
	 */
	public void setTarget(String target) {
		if (target != null && target.length() == 0)
			target = null;

		if (!Objects.equals(_auxinf != null ? _auxinf.target : null, target)) {
			initAuxInfoForMenuitem().target = target;
			smartUpdate("target", getTarget());
		}
	}

	/** Returns whether this is a top-level menuitem, i.e., not owned
	 * by a {@link Menupopup}.
	 * @return false if the parent is a {@link Menupopup}, otherwise true
	 */
	public boolean isTopmost() {
		return !(getParent() instanceof Menupopup);
	}

	/** Returns the upload setting.
	 * <p>Default: null.
	 * @return the upload setting, or null if this menuitem is not used for file upload
	 * @see #setUpload
	 */
	public String getUpload() {
		return _auxinf != null ? _auxinf.upload : null;
	}

	/** Sets the JavaScript class at the client to handle the upload, and the
	 * options of the upload, if this menuitem is used for file upload.
	 * Refer to {@link org.zkoss.zk.ui.ext.Uploadable#setUpload} for the format.
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate},
	 * with the default maximal size appended if {@code maxsize} is not specified.
	 * The value is stored before it is validated.
	 * @param upload the upload setting. Null, an empty string or "false"
	 * turns the file upload off.
	 * @throws org.zkoss.zk.ui.UiException if {@code maxsize} is not an integer
	 * @see #getUpload
	 */
	public void setUpload(String upload) {
		if (upload != null && (upload.length() == 0 || "false".equals(upload)))
			upload = null;
		if (!Objects.equals(upload, _auxinf != null ? _auxinf.upload : null)) {
			initAuxInfoForMenuitem().upload = upload;
			Uploads.parseUpload(this, upload);
			smartUpdate("upload", Uploads.getRealUpload(this, getUpload()));
		}
	}

	//Bug #2871082
	private String getEncodedHref() {
		final Desktop dt = getDesktop();
		return _auxinf != null && _auxinf.href != null && dt != null ? dt.getExecution().encodeURL(_auxinf.href) : null;
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Menupopup) && !(parent instanceof Menubar))
			throw new UiException("Unsupported parent for menuitem: " + parent);
		super.beforeParentChanged(parent);
	}

	public Object clone() {
		final Menuitem clone = (Menuitem) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	/** Not childable. */
	protected boolean isChildable() {
		return false;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "checkmark", isCheckmark());
		render(renderer, "disabled", isDisabled());
		render(renderer, "checked", isChecked());
		render(renderer, "autocheck", isAutocheck());
		render(renderer, "autodisable", getAutodisable());
		final String href;
		render(renderer, "href", href = getEncodedHref()); //Bug #2871082
		render(renderer, "target", getTarget());
		render(renderer, "upload", Uploads.getRealUpload(this, getUpload()));
		render(renderer, "value", getValue());

		org.zkoss.zul.impl.Utils.renderCrawlableA(href, getLabel());
	}

	protected void renderCrawlable(String label) throws java.io.IOException {
		//does nothing since generated in renderProperties
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link LabelImageElement#service},
	 * it also handles onCheck.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHECK)) {
			CheckEvent evt = CheckEvent.getCheckEvent(request);
			initAuxInfoForMenuitem().checked = evt.isChecked();
			if (_auxinf.checked)
				_auxinf.checkmark = true;
			Events.postEvent(evt);
		} else if (Events.ON_UPLOAD.equals(cmd)) {
			Events.postEvent(UploadEvent.getUploadEvent(cmd, this, request));
		} else
			super.service(request, everError);
	}

	//Bug #2871082
	private class EncodedHref implements org.zkoss.zk.au.DeferredValue {
		public Object getValue() {
			return getEncodedHref();
		}
	}

	protected void updateByClient(String name, Object value) {
		if ("disabled".equals(name))
			setDisabled(value instanceof Boolean ? ((Boolean) value).booleanValue()
					: "true".equals(Objects.toString(value)));
		else
			super.updateByClient(name, value);
	}

	private AuxInfo initAuxInfoForMenuitem() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	private static class AuxInfo implements java.io.Serializable, Cloneable {
		private String value = "";
		private String href, target;
		private String autodisable;
		protected String upload;
		private boolean disabled;
		private boolean autocheck, checked;
		private boolean checkmark;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}
