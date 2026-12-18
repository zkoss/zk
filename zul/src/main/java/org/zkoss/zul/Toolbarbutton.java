/* Toolbarbutton.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun 23 11:33:45     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.IOException;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.event.CheckEvent;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.sys.ContentRenderer;

/**
 * A toolbar button.
 *
 * <p>Non-xul extension: Toolbarbutton supports {@link #getHref}. If {@link #getHref}
 * is not null, the browser jumps to it after the click is handled at the client,
 * unless a client-side handler stops the event. The onClick event is still sent to
 * the server if a listener is registered.
 *
 * <p>In the "toggle" mode ({@link #setMode}), clicking the button toggles
 * {@link #isChecked} and sends the onCheck event
 * ({@link org.zkoss.zk.ui.event.CheckEvent}).
 *
 * <p>Default {@link #getZclass}: z-toolbarbutton.(since 5.0.0)
 *
 * @author tomyeh
 */
public class Toolbarbutton extends Button {

	static {
		addClientEvent(Toolbarbutton.class, Events.ON_CHECK, CE_IMPORTANT);
	}

	private String _mode = "default";

	private boolean _checked;

	/** Creates a toolbar button with no label and no image.
	 */
	public Toolbarbutton() {
	}

	/** Creates a toolbar button with the specified label.
	 * @param label the label of the button
	 */
	public Toolbarbutton(String label) {
		super(label);
	}

	/** Creates a toolbar button with the specified label and image.
	 * @param label the label of the button
	 * @param image the URI of the image shown next to the label
	 */
	public Toolbarbutton(String label, String image) {
		super(label, image);
	}

	protected void renderProperties(ContentRenderer renderer) throws IOException {
		super.renderProperties(renderer);
		render(renderer, "mode", getMode());
		render(renderer, "checked", isChecked());
	}

	public void service(AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHECK)) {
			CheckEvent evt = CheckEvent.getCheckEvent(request);
			_checked = evt.isChecked();

			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	/** Returns whether it is checked.
	 * <p>Default: false.
	 * <p>The client uses it only in the "toggle" mode.
	 * @return whether the button is checked
	 * @see #setChecked
	 * @since 6.0.0
	 */
	public boolean isChecked() {
		return _checked;
	}

	/** Sets whether it is checked.
	 * <p>If the value is changed, it is sent to the client with {@link #smartUpdate}.
	 * @param checked whether the button is checked
	 * @see #isChecked
	 * @since 6.0.0
	 */
	public void setChecked(boolean checked) {
		if (_checked != checked) {
			_checked = checked;
			smartUpdate("checked", isChecked());
		}
	}

	/** Returns the mode of this toolbar button.
	 * <p>Default: "default".
	 * @return the mode, "default" or "toggle"
	 * @see #setMode
	 * @since 6.0.0
	 */
	public String getMode() {
		return _mode;
	}

	/**
	 * Set the mode of toolbarbutton.(default,toggle)
	 * <p>In the "toggle" mode, the client toggles the checked state each time the
	 * button is clicked. The value is not validated; any other value behaves like
	 * "default". If the value is changed, it is sent to the client with
	 * {@link #smartUpdate}.
	 * @param mode the mode, "default" or "toggle"
	 * @see #getMode
	 * @since 6.0.0
	 */
	public void setMode(String mode) {
		if (!Objects.equals(_mode, mode)) {
			_mode = mode;
			smartUpdate("mode", _mode);
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-toolbarbutton" : _zclass;
	}
}
