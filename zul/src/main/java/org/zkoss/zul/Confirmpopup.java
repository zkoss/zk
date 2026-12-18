/* Confirmpopup.java

	Purpose:

	Description:

	History:
		Thu Apr 23 2026, Created by yuehfeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.impl.Utils;

/**
 * An inline confirmation popup — lighter than {@link Messagebox}, anchored to
 * a trigger component. Fires {@link Events#ON_OK} when the user confirms,
 * {@link Events#ON_CANCEL} when they cancel or dismiss.
 *
 * <p>Events:
 * <ul>
 * <li>onOK: sent to the server when the user clicks the OK button (or presses
 * Enter while it is the focused or default button). The popup then closes.</li>
 * <li>onCancel: sent to the server when the popup is closed in any other way: the
 * Cancel button, the Escape key, a click outside of the popup, or a call of
 * {@link #close}.</li>
 * </ul>
 * The popup shows the {@link #getTitle title}, an icon, the
 * {@link #getMessage message} (both as plain text, never as HTML) and the OK and
 * Cancel buttons, whose labels come from the locale; it cannot have children.
 * It is opened like any {@link Popup}, and is always positioned next to the
 * reference component according to {@link #getPlacement}, whatever position
 * {@link #open(org.zkoss.zk.ui.Component, String)} is given.
 *
 * <p>Default {@link #getZclass}: "z-confirmpopup".
 *
 * @author yuehfeng
 * @since 11.0.0
 */
public class Confirmpopup extends Popup {
	private static final long serialVersionUID = 9019884629051101091L;
	static {
		addClientEvent(Confirmpopup.class, Events.ON_OK, 0);
		addClientEvent(Confirmpopup.class, Events.ON_CANCEL, 0);
	}

	private static final String DEFAULT_ICON_SCLASS = "z-icon-exclamation-triangle";
	private static final String DEFAULT_SEVERITY = "warning";
	private static final String DEFAULT_PLACEMENT = "top";
	private static final String DEFAULT_FOCUS = "ok";

	private String _title;
	private String _message;
	private String _iconSclass = DEFAULT_ICON_SCLASS;
	private String _severity = DEFAULT_SEVERITY;
	private String _placement = DEFAULT_PLACEMENT;
	private String _defaultFocus = DEFAULT_FOCUS;

	/** Creates a popup with no message.
	 */
	public Confirmpopup() {
	}

	/** Creates a popup with the specified message.
	 * @param message the message; see {@link #setMessage}
	 */
	public Confirmpopup(String message) {
		setMessage(message);
	}

	/** Returns the optional title row shown above the message body.
	 * <p>Default: {@code null} (no title row).
	 * @return the title, or null if there is none
	 * @see #setTitle
	 * @since 11.0.0
	 */
	public String getTitle() {
		return _title;
	}

	/** Sets the optional title row shown above the message body.
	 * @param title the title text; {@code null} or an empty string clears it
	 *        (the popup renders with no title row). Pushes the change to the
	 *        client via {@code smartUpdate}.
	 * @see #getTitle
	 * @since 11.0.0
	 */
	public void setTitle(String title) {
		if (title != null && title.isEmpty())
			title = null;
		if (!Objects.equals(_title, title)) {
			_title = title;
			smartUpdate("title", _title);
		}
	}

	/** Returns the confirmation message shown in the popup body.
	 * <p>Default: {@code null} (no message).
	 * @return the message, or null if there is none
	 * @see #setMessage
	 * @since 11.0.0
	 */
	public String getMessage() {
		return _message;
	}

	/** Sets the confirmation message shown in the popup body.
	 * @param message the message text; {@code null} or an empty string clears
	 *        it. Pushes the change to the client via {@code smartUpdate}.
	 * @see #getMessage
	 * @since 11.0.0
	 */
	public void setMessage(String message) {
		if (message != null && message.isEmpty())
			message = null;
		if (!Objects.equals(_message, message)) {
			_message = message;
			smartUpdate("message", _message);
		}
	}

	/** Returns the icon CSS class shown beside the message.
	 * <p>Default: {@value #DEFAULT_ICON_SCLASS}. An empty string means the
	 * icon is explicitly suppressed (no icon node is rendered).
	 * @return the icon CSS class, never null
	 * @see #setIconSclass
	 * @since 11.0.0
	 */
	public String getIconSclass() {
		return _iconSclass;
	}

	/** Sets the icon CSS class.
	 * If the value is changed, it is pushed to the client via {@code smartUpdate}.
	 * <ul>
	 *   <li>{@code null} restores the default ({@value #DEFAULT_ICON_SCLASS}).</li>
	 *   <li>An empty string explicitly suppresses the icon — the popup renders
	 *       with no icon node.</li>
	 *   <li>Any other value is used as the icon's CSS class.</li>
	 * </ul>
	 * @param iconSclass the icon CSS class, as described above
	 * @see #getIconSclass
	 */
	public void setIconSclass(String iconSclass) {
		String next = (iconSclass == null) ? DEFAULT_ICON_SCLASS : iconSclass;
		if (!Objects.equals(_iconSclass, next)) {
			_iconSclass = next;
			smartUpdate("iconSclass", _iconSclass);
		}
	}

	/** Returns the severity, which drives the icon/color styling of the popup.
	 * <p>Default: {@value #DEFAULT_SEVERITY}. One of "info", "success",
	 * "warning", "error" or "neutral".
	 * @return the severity, never null
	 * @see #setSeverity
	 * @since 11.0.0
	 */
	public String getSeverity() {
		return _severity;
	}

	/** Sets the severity, which drives the icon/color styling of the popup.
	 * @param severity one of "info", "success", "warning", "error" or
	 *        "neutral"; {@code null} restores the default
	 *        ({@value #DEFAULT_SEVERITY}). Pushes the change to the client via
	 *        {@code smartUpdate}.
	 * @throws WrongValueException if {@code severity} is non-null and is not one
	 *         of the accepted tokens.
	 * @see #getSeverity
	 * @since 11.0.0
	 */
	public void setSeverity(String severity) throws WrongValueException {
		severity = Utils.checkEnum(severity, DEFAULT_SEVERITY,
				"severity must be info/success/warning/error/neutral: ",
				"info", "success", "warning", "error", "neutral");
		if (!Objects.equals(_severity, severity)) {
			_severity = severity;
			smartUpdate("severity", _severity);
		}
	}

	/** Returns the placement of this popup relative to the trigger element.
	 * @return the placement, one of "top" (default) / "bottom" / "left" / "right".
	 *         The arrow points from this popup toward the trigger.
	 * @see #setPlacement
	 * @since 11.0.0
	 */
	public String getPlacement() {
		return _placement;
	}

	/** Sets the placement of this popup relative to the trigger element.
	 * @param placement one of "top" (default), "bottom", "left" or "right";
	 *        {@code null} restores the default ({@value #DEFAULT_PLACEMENT}).
	 *        Pushes the change to the client via {@code smartUpdate}.
	 * @throws WrongValueException if {@code placement} is non-null and is not
	 *         one of the accepted tokens.
	 * @see #getPlacement
	 * @since 11.0.0
	 */
	public void setPlacement(String placement) throws WrongValueException {
		placement = Utils.checkEnum(placement, DEFAULT_PLACEMENT,
				"placement must be top/bottom/left/right: ",
				"top", "bottom", "left", "right");
		if (!Objects.equals(_placement, placement)) {
			_placement = placement;
			smartUpdate("placement", _placement);
		}
	}

	/** Returns which button gets keyboard focus when the popup opens.
	 * @return which button gets keyboard focus when the popup opens — either
	 *         "ok" (default) or "cancel". For destructive operations
	 *         (severity="error"), prefer "cancel" so an accidental Enter
	 *         keypress does not commit the action.
	 * @see #setDefaultFocus
	 * @since 11.0.0
	 */
	public String getDefaultFocus() {
		return _defaultFocus;
	}

	/** Sets which button gets keyboard focus when the popup opens.
	 * @param defaultFocus either "ok" (default) or "cancel"; {@code null}
	 *        restores the default ({@value #DEFAULT_FOCUS}). For destructive
	 *        operations (severity="error"), prefer "cancel" so an accidental
	 *        Enter keypress does not commit the action. Pushes the change to
	 *        the client via {@code smartUpdate}.
	 * @throws WrongValueException if {@code defaultFocus} is non-null and is
	 *         neither "ok" nor "cancel".
	 * @see #getDefaultFocus
	 * @since 11.0.0
	 */
	public void setDefaultFocus(String defaultFocus) throws WrongValueException {
		defaultFocus = Utils.checkEnum(defaultFocus, DEFAULT_FOCUS, "defaultFocus must be ok or cancel: ", "ok", "cancel");
		if (!Objects.equals(_defaultFocus, defaultFocus)) {
			_defaultFocus = defaultFocus;
			smartUpdate("defaultFocus", _defaultFocus);
		}
	}

	@Override
	public String getZclass() {
		return _zclass == null ? "z-confirmpopup" : _zclass;
	}

	@Override
	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		render(renderer, "title", _title);
		render(renderer, "message", _message);
		// render() drops "", so send the "no icon" sentinel through renderer.render() directly
		if (!DEFAULT_ICON_SCLASS.equals(_iconSclass)) {
			if (_iconSclass.isEmpty())
				renderer.render("iconSclass", "");
			else
				render(renderer, "iconSclass", _iconSclass);
		}
		if (!DEFAULT_SEVERITY.equals(_severity))
			render(renderer, "severity", _severity);
		if (!DEFAULT_PLACEMENT.equals(_placement))
			render(renderer, "placement", _placement);
		if (!DEFAULT_FOCUS.equals(_defaultFocus))
			render(renderer, "defaultFocus", _defaultFocus);
	}

	/** Default: not childable. The mold renders only the title row, the
	 * message body and the two footer buttons, so a child would never appear.
	 */
	@Override
	public boolean isChildable() {
		return false;
	}
}
