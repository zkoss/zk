/* Button.java

	Purpose:

	Description:

	History:
		Wed Jun  8 10:31:02     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.ext.Uploads;
import org.zkoss.zul.impl.LabelImageElement;

/**
 * A button.
 *
 * <p>The button cannot have children. It sends the onClick event when it is
 * clicked and enabled, and, if {@link #setUpload} is specified, it opens the file
 * dialog and sends the onUpload event ({@link org.zkoss.zk.ui.event.UploadEvent}).
 * <p>Default {@link #getZclass}: z-button.(since 3.5.0)
 * @author tomyeh
 */
public class Button extends LabelImageElement implements org.zkoss.zk.ui.ext.Disable,
		org.zkoss.zk.ui.ext.Uploadable {
	private AuxInfo _auxinf;

	static {
		addClientEvent(Button.class, Events.ON_FOCUS, CE_DUPLICATE_IGNORE);
		addClientEvent(Button.class, Events.ON_BLUR, CE_DUPLICATE_IGNORE);
		addClientEvent(Button.class, Events.ON_UPLOAD, 0);
	}

	/** Creates a button with no label and no image.
	 */
	public Button() {
	}

	/** Creates a button with the specified label.
	 * @param label the label of the button
	 */
	public Button(String label) {
		super(label);
	}

	/** Creates a button with the specified label and image.
	 * @param label the label of the button
	 * @param image the URI of the image shown next to the label
	 */
	public Button(String label, String image) {
		super(label, image);
	}

	/** Returns whether it is disabled.
	 * <p>Default: false.
	 * @return whether the button is disabled
	 * @see #setDisabled
	 */
	public boolean isDisabled() {
		return _auxinf != null && _auxinf.disabled;
	}

	/** Sets whether it is disabled.
	 * <p>A disabled button ignores clicks. If the value is changed, it is sent
	 * to the client with {@link #smartUpdate}.
	 * @param disabled whether the button is disabled
	 * @see #isDisabled
	 * @see #setAutodisable
	 */
	public void setDisabled(boolean disabled) {
		if ((_auxinf != null && _auxinf.disabled) != disabled) {
			initAuxInfoForButton().disabled = disabled;
			smartUpdate("disabled", isDisabled());
		}
	}

	/** Returns a list of component IDs that shall be disabled when the user
	 * clicks this button.
	 * <p>Default: null.
	 * @return the comma-separated list of component IDs, or null if not set
	 * @see #setAutodisable
	 * @since 5.0.0
	 */
	public String getAutodisable() {
		return _auxinf != null ? _auxinf.autodisable : null;
	}

	/** Sets a list of component IDs that shall be disabled when the user
	 * clicks this button.
	 *
	 * <p>To represent the button itself, the developer can specify <code>self</code>.
	 * For example, <code>&lt;button id="ok" autodisable="self,cancel"/&gt;</code>
	 * is the same as <code>&lt;button id="ok" autodisable="ok,cancel"/&gt;</code>
	 * that will disable
	 * both the ok and cancel buttons when a user clicks it.
	 *
	 * <p>The button being disabled will be enabled automatically
	 * once the client receives a response from the server.
	 * In other words, the server doesn't notice if a button is disabled
	 * with this method.
	 *
	 * <p>However, if you prefer to enable them later manually, you can
	 * prefix with '+'. For example,
	 * <code>&lt;button id="ok" autodisable="+self,+cancel"/&gt;</code>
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
	 * prefixed with '+'; {@code self} stands for this button. Null or empty
	 * disables nothing.
	 * @see #getAutodisable
	 * @since 5.0.0
	 */
	public void setAutodisable(String autodisable) {
		if (!Objects.equals(_auxinf != null ? _auxinf.autodisable : null, autodisable)) {
			initAuxInfoForButton().autodisable = autodisable;
			smartUpdate("autodisable", getAutodisable());
		}
	}

	/** Returns the direction.
	 * <p>Default: "normal".
	 * @return "normal" or "reverse"
	 * @see #setDir
	 */
	public String getDir() {
		return _auxinf != null ? _auxinf.dir : NORMAL;
	}

	/** Sets the direction to layout image.
	 * <p>With "normal" the image (or icon) is shown before the label; with "reverse"
	 * it is shown after the label. It has no effect if the button has neither an
	 * image nor an icon. If the value is changed, it is sent to the client with
	 * {@link #smartUpdate}.
	 * @param dir either "normal" or "reverse".
	 * @throws WrongValueException if {@code dir} is null or neither of the two values
	 * @see #getDir
	 */
	public void setDir(String dir) throws WrongValueException {
		if (!NORMAL.equals(dir) && !"reverse".equals(dir))
			throw new WrongValueException(dir);

		if (!Objects.equals(_auxinf != null ? _auxinf.dir : NORMAL, dir)) {
			initAuxInfoForButton().dir = dir;
			smartUpdate("dir", getDir());
		}
	}

	/** Returns the orient.
	 * <p>Default: "horizontal".
	 * @return "horizontal" or "vertical"
	 * @see #setOrient
	 */
	public String getOrient() {
		return _auxinf != null ? _auxinf.orient : HORIZONTAL;
	}

	/** Sets the orient to layout image.
	 * <p>With "horizontal" the image (or icon) and the label are laid out on the same
	 * line; with "vertical" they are separated by a line break. It has no effect if
	 * the button has neither an image nor an icon. If the value is changed, it is
	 * sent to the client with {@link #smartUpdate}.
	 * @param orient either "horizontal" or "vertical".
	 * @throws WrongValueException if {@code orient} is null or neither of the two values
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		if (!HORIZONTAL.equals(orient) && !"vertical".equals(orient))
			throw new WrongValueException(orient);

		if (!Objects.equals(_auxinf != null ? _auxinf.orient : HORIZONTAL, orient)) {
			initAuxInfoForButton().orient = orient;
			smartUpdate("orient", getOrient());
		}
	}

	/** Returns the button type.
	 * <p>Default: "button".
	 * @return "button", "submit" or "reset"
	 * @see #setType
	 * @since 5.0.4
	 */
	public String getType() {
		return _auxinf != null ? _auxinf.type : BUTTON;
	}

	/** Sets the button type.
	 * <p>It is rendered as the {@code type} attribute of the HTML button, so it is
	 * meaningful only if it is used with a HTML form.
	 * Refer to the {@code type} attribute of the HTML {@code button} element
	 * for details. If the value is changed, it is sent to the client with
	 * {@link #smartUpdate}.
	 * @param type either "button", "submit" or "reset".
	 * @throws WrongValueException if {@code type} is null or none of the three values
	 * @see #getType
	 * @since 5.0.4
	 */
	public void setType(String type) throws WrongValueException {
		if (!BUTTON.equals(type) && !"submit".equals(type) && !"reset".equals(type))
			throw new WrongValueException(type);

		if (!Objects.equals(_auxinf != null ? _auxinf.type : BUTTON, type)) {
			initAuxInfoForButton().type = type;
			smartUpdate("type", getType());
		}
	}

	/** Returns the href that the browser shall jump to, if a user clicks
	 * this button.
	 * <p>Default: null. If null, the button has no function unless you
	 * specify the onClick event listener.
	 * <p>If it is not null, the browser jumps to it after the click is
	 * handled at the client. The onClick event is still sent to the server if
	 * a listener is registered, unless a client-side handler stops the event.
	 * @return the href, or null if not set
	 * @see #setHref
	 */
	public String getHref() {
		return _auxinf != null ? _auxinf.href : null;
	}

	/** Sets the href.
	 * <p>The href is encoded by {@link org.zkoss.zk.ui.Execution#encodeURL} before
	 * it is sent to the client. If the value is changed, it is sent to the client
	 * with {@link #smartUpdate}.
	 * @param href the URL the browser shall jump to. Null or an empty string
	 * clears it.
	 * @see #getHref
	 */
	public void setHref(String href) {
		if (href != null && href.length() == 0)
			href = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.href : null, href)) {
			initAuxInfoForButton().href = href;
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
			initAuxInfoForButton().target = target;
			smartUpdate("target", getTarget());
		}
	}

	/** Returns the upload setting.
	 * <p>Default: null.
	 * @return the upload setting, or null if this button is not used for file upload
	 * @see #setUpload
	 */
	public String getUpload() {
		return _auxinf != null ? _auxinf.upload : null;
	}

	/** Sets the JavaScript class at the client to handle the upload, and the
	 * options of the upload, if this button is used for file upload.
	 * Refer to {@link org.zkoss.zk.ui.ext.Uploadable#setUpload} for the format.
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate},
	 * with the default maximal size appended if {@code maxsize} is not specified.
	 * The value is stored before it is validated.
	 * A non-null value also changes the mold to "trendy", if the mold is not
	 * already "trendy" and the component definition has such a mold.
	 * @param upload the upload setting. Null, an empty string or "false"
	 * turns the file upload off.
	 * @throws org.zkoss.zk.ui.UiException if {@code maxsize} is not an integer
	 * @see #getUpload
	 */
	public void setUpload(String upload) {
		if (upload != null && (upload.length() == 0 || "false".equals(upload)))
			upload = null;
		if (!Objects.equals(upload, _auxinf != null ? _auxinf.upload : null)) {
			onUploadChanged(upload);
			initAuxInfoForButton().upload = upload;
			Uploads.parseUpload(this, upload);
			smartUpdate("upload", Uploads.getRealUpload(this, getUpload()));
		}
	}

	private void onUploadChanged(String upload) {
		if (upload != null && !"trendy".equals(getMold()) && getDefinition().getMoldNames().contains("trendy")) //Toolbarbutton doesn't support trendy
			setMold("trendy");
	}

	private String getEncodedHref() {
		final Desktop dt = getDesktop();
		return _auxinf != null && _auxinf.href != null && dt != null ? dt.getExecution().encodeURL(_auxinf.href) : null;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		String s;
		if (!NORMAL.equals(s = getDir()))
			render(renderer, "dir", s);
		if (!HORIZONTAL.equals(s = getOrient()))
			render(renderer, "orient", s);
		if (!BUTTON.equals(s = getType()))
			render(renderer, "type", s);

		render(renderer, "disabled", isDisabled());
		render(renderer, "autodisable", getAutodisable());
		final String href;
		render(renderer, "href", href = getEncodedHref());
		render(renderer, "target", getTarget());
		render(renderer, "upload", Uploads.getRealUpload(this, getUpload()));

		org.zkoss.zul.impl.Utils.renderCrawlableA(href, getLabel());
	}

	protected void renderCrawlable(String label) throws java.io.IOException {
		//does nothing since generated in renderProperties
	}

	public String getZclass() {
		return _zclass != null ? _zclass : "z-button";
	}

	public Object clone() {
		final Button clone = (Button) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	/** No child is allowed.
	 */
	protected boolean isChildable() {
		return false;
	}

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

	private AuxInfo initAuxInfoForButton() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	@Override
	public void service(AuRequest request, boolean everError) {
		String cmd = request.getCommand();
		if (Events.ON_UPLOAD.equals(cmd)) {
			Events.postEvent(UploadEvent.getUploadEvent(cmd, this, request));
		} else
			super.service(request, everError);
	}

	private static final String HORIZONTAL = "horizontal", NORMAL = "normal", BUTTON = "button";

	private static class AuxInfo implements java.io.Serializable, Cloneable {
		private String orient = HORIZONTAL;
		private String dir = NORMAL;
		private String type = BUTTON;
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
