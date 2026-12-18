/* Combobutton.java

{{IS_NOTE
	Purpose:

	Description:

	History:
		Wed May 18 09:00:00     2011, Created by Benbai
}}IS_NOTE

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.au.out.AuInvoke;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.MouseEvent;
import org.zkoss.zk.ui.event.OpenEvent;

/**
 * A combo button. A combo button consists of a button and
 * an optional popup window {@link Popup}, the only child it accepts.
 * It is similar to {@link Bandbox} except the input box is changed
 * to button.
 *
 * <p>Default {@link #getZclass}: z-combobutton. If {@link #getMold()} is not
 * default (such as toolbar), "z-combobutton-toolbar" is assumed.(since 6.5.0)
 *
 * <p>Events: onClick<br/>
 * Developers can listen to the onClick event. It is sent when the user clicks
 * the label part of the button while the popup is closed, or presses Enter or
 * Space. Clicking the arrow part, or any part of the button while the popup is
 * open, toggles the popup instead.
 *
 * <p>Events: onOpen<br/>
 * Developers can listen to the onOpen event and initializes it
 * when {@link org.zkoss.zk.ui.event.OpenEvent#isOpen} is true, and/or
 * clean up if false.
 *
 * <p>Note: to have better performance, onOpen is sent only if
 * a non-deferrable event listener is registered
 * (see {@link org.zkoss.zk.ui.event.Deferrable}).
 * @since 6.0.0
 * @author benbai
 */
public class Combobutton extends Button {
	private boolean _autodrop, _open;

	static {
		addClientEvent(Combobutton.class, Events.ON_CLICK, CE_IMPORTANT | CE_DUPLICATE_IGNORE);
		addClientEvent(Combobutton.class, Events.ON_OPEN, CE_IMPORTANT | CE_DUPLICATE_IGNORE);
	}

	/** Creates a combo button with no label.
	 */
	public Combobutton() {
	}

	/** Creates a combo button with the specified label.
	 * @param value the label of the button
	 */
	public Combobutton(String value) throws WrongValueException {
		this();
		setLabel(value);
	}

	/** Returns the dropdown window belonging to this combo button.
	 * @return the popup, or null if there is no child
	 */
	public Popup getDropdown() {
		return (Popup) getFirstChild();
	}

	/** Returns whether to automatically drop the popup if user hovers on this
	 * Combobutton.
	 * <p>Default: false.
	 * @return whether the popup drops automatically
	 * @see #setAutodrop
	 */
	public boolean isAutodrop() {
		return _autodrop;
	}

	/** Sets whether to automatically drop the popup if user hovers on this
	 * Combobutton. Only hovering the arrow part of the button drops it.
	 * If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param autodrop whether to drop the popup automatically
	 * @see #isAutodrop
	 */
	public void setAutodrop(boolean autodrop) {
		if (_autodrop != autodrop) {
			_autodrop = autodrop;
			smartUpdate("autodrop", autodrop);
		}
	}

	/** Drops down or closes the child,
	 * only works while visible.
	 * <p>The request is sent to the client as an AU response rather than
	 * a property update, and the client sends the onOpen event back.
	 * @param open true to drop down the child, false to close it
	 * @see #open
	 * @see #close
	 */
	public void setOpen(boolean open) {
		if (isVisible()) {
			if (open)
				open();
			else
				close();
		}
	}

	/** Returns whether this combobutton is open.
	 *
	 * <p>Default: false.
	 * <p>It is the server's view: it changes when {@link #open}, {@link #close}
	 * or {@link #setOpen} is called, or when the onOpen event of the client arrives.
	 * @return whether the child is dropped down
	 * @since 6.0.0
	 */
	public boolean isOpen() {
		return _open;
	}

	/** Drops down the child.
	 * The same as setOpen(true).
	 */
	public void open() {
		_open = true;
		response("open", new AuInvoke(this, "setOpen", true)); //don't use smartUpdate
	}

	/** Closes the child if it was dropped down.
	 * The same as setOpen(false).
	 */
	public void close() {
		_open = false;
		response("open", new AuInvoke(this, "setOpen", false)); //don't use smartUpdate
	}

	public String getZclass() {
		// F60-ZK-719
		return _zclass == null ? "default".equals(getMold()) ? "z-combobutton" : "z-combobutton-toolbar" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		render(renderer, "autodrop", _autodrop);
	}

	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CLICK)) {
			Events.postEvent(MouseEvent.getMouseEvent(request));
		} else if (cmd.equals(Events.ON_OPEN)) {
			OpenEvent evt = OpenEvent.getOpenEvent(request);
			_open = evt.isOpen();
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	public void beforeChildAdded(Component newChild, Component refChild) {
		if (!(newChild instanceof Popup))
			throw new UiException("Unsupported child for Combobutton: " + newChild);
		if (getFirstChild() != null)
			throw new UiException("At most one popup is allowed, " + this);
		super.beforeChildAdded(newChild, refChild);
	}

	protected boolean isChildable() {
		return true;
	}

	/**
	 * Combobutton does not support file upload
	 * @param upload ignored
	 * @throws UnsupportedOperationException always
	 */
	public void setUpload(String upload) {
		throw new UnsupportedOperationException("Combobutton do not support file upload.");
	}

}
