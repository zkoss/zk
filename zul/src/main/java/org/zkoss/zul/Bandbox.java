/* Bandbox.java

{{IS_NOTE
	Purpose:

	Description:

	History:
		Mon Mar 20 12:14:46     2006, Created by tomyeh
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Objects;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.out.AuInvoke;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.OpenEvent;

/**
 * A text box with a button that drops down a popup. Its only child is a
 * {@link Bandpopup}, which can hold any components. It is like {@link Combobox},
 * except that the application decides what the popup shows and how a value is
 * picked: for example, a listbox in the popup whose onSelect handler sets the
 * value of the bandbox and closes it.
 *
 * <pre>{@code
 * <div apply="MyComposer">
 *     <bandbox id="bd">
 *         <bandpopup>
 *             <listbox id="list" width="200px">
 *                 <listitem label="John"/>
 *                 <listitem label="Joe"/>
 *             </listbox>
 *         </bandpopup>
 *     </bandbox>
 * </div>
 * }</pre>
 *
 * <pre><code>
 * public class MyComposer extends SelectorComposer&lt;Component&gt; {
 *     &#64;Wire Bandbox bd;
 *     &#64;Wire Listbox list;
 *     &#64;Listen("onSelect = #list")
 *     public void pick() {
 *         bd.setValue(list.getSelectedItem().getLabel());
 *         bd.close();
 *     }
 * }
 * </code></pre>
 *
 * <p>Events: onOpen, in addition to those of {@link Textbox}. An
 * {@link org.zkoss.zk.ui.event.OpenEvent} is sent when the user opens or closes
 * the popup; {@link org.zkoss.zk.ui.event.OpenEvent#isOpen} tells which, so a
 * listener can create the content of the popup when it opens and clean it up
 * when it closes. The browser always reports the change so that {@link #isOpen}
 * stays in sync; it is sent at once if a non-deferrable listener is registered
 * (see {@link org.zkoss.zk.ui.event.Deferrable}), otherwise it waits for the
 * next request.
 *
 * <p>Default {@link #getZclass}: "z-bandbox" (since 3.5.0).
 *
 * @author tomyeh
 */
public class Bandbox extends Textbox {
	/** The default {@link #getIconSclass}: "z-icon-search". */
	public static final String ICON_SCLASS = "z-icon-search";
	private boolean _autodrop, _btnVisible = true, _open;
	private String _popupWidth;
	private String _iconSclass = ICON_SCLASS;

	static {
		addClientEvent(Bandbox.class, Events.ON_OPEN, CE_IMPORTANT | CE_DUPLICATE_IGNORE);
	}

	/**
	 * Constructs a bandbox with no value.
	 */
	public Bandbox() {
	}

	/**
	 * Constructs a bandbox with a value.
	 * @param value the value, see {@link #setValue}
	 * @throws WrongValueException if the value does not pass the constraint
	 */
	public Bandbox(String value) throws WrongValueException {
		this();
		setValue(value);
	}

	/**
	 * Returns the {@link Bandpopup} of this bandbox, or null if it has none.
	 * @return the popup, or null if this bandbox has no child
	 */
	public Bandpopup getDropdown() {
		return (Bandpopup) getFirstChild();
	}

	/**
	 * Returns whether to open the popup automatically when the user types in the
	 * text box.
	 *
	 * <p>Default: false.
	 * @return whether the popup opens automatically while typing
	 */
	public boolean isAutodrop() {
		return _autodrop;
	}

	/**
	 * Sets whether to open the popup automatically when the user types in the
	 * text box.
	 * @param autodrop whether to open the popup automatically
	 * @see #isAutodrop
	 */
	public void setAutodrop(boolean autodrop) {
		if (_autodrop != autodrop) {
			_autodrop = autodrop;
			smartUpdate("autodrop", autodrop);
		}
	}

	/**
	 * Returns whether the button that opens the popup, at the end of the text box,
	 * is visible. Without the button, the popup can still be opened with the
	 * keyboard (Alt+Down), by {@link #isAutodrop} or by {@link #open}.
	 *
	 * <p>Default: true.
	 * @return whether the button is visible
	 */
	public boolean isButtonVisible() {
		return _btnVisible;
	}

	/**
	 * Sets whether the button that opens the popup is visible.
	 * @param visible whether to show the button
	 * @see #isButtonVisible
	 */
	public void setButtonVisible(boolean visible) {
		if (_btnVisible != visible) {
			_btnVisible = visible;
			smartUpdate("buttonVisible", visible);
		}
	}

	/**
	 * Returns whether the popup is open, as last set on the server or reported
	 * by the browser through onOpen.
	 *
	 * <p>Default: false.
	 * @return whether the popup is open
	 * @since 6.0.0
	 */
	public boolean isOpen() {
		return _open;
	}

	/**
	 * Opens or closes the popup. It is ignored if this bandbox is not visible
	 * ({@link #isVisible}). The browser opens the popup only if the bandbox is
	 * really visible there, and sends no onOpen event for it.
	 * @param open whether to open the popup
	 * @since 3.0.1
	 * @see #isOpen
	 * @see #open
	 * @see #close
	 */
	public void setOpen(boolean open) {
		if (isVisible()) {
			if (_open != open) {
				_open = open;
				smartUpdate("open", open);
			}
		}
	}

	/**
	 * Opens the popup. Unlike {@link #setOpen}, it does not check
	 * {@link #isVisible} and asks the browser to open the popup even if
	 * {@link #isOpen} is already true.
	 * @since 3.0.1
	 */
	public void open() {
		_open = true;
		response("open", new AuInvoke(this, "setOpen", true), -1000); //don't use smartUpdate
	}

	/**
	 * Closes the popup. Unlike {@link #setOpen}, it does not check
	 * {@link #isVisible} and asks the browser to close the popup even if
	 * {@link #isOpen} is already false.
	 * @since 3.0.1
	 */
	public void close() {
		_open = false;
		response("open", new AuInvoke(this, "setOpen", false), -1000); //don't use smartUpdate
	}

	/**
	 * Not supported: a bandbox has a single line.
	 * @param multiline must be false
	 * @throws UnsupportedOperationException if multiline is true
	 */
	public void setMultiline(boolean multiline) {
		if (multiline)
			throw new UnsupportedOperationException("Bandbox doesn't support multiline");
	}

	/**
	 * Not supported: a bandbox has a single row.
	 * @param rows must be 1
	 * @throws UnsupportedOperationException if rows is not 1
	 */
	public void setRows(int rows) {
		if (rows != 1)
			throw new UnsupportedOperationException("Bandbox doesn't support multiple rows, " + rows);
	}

	/**
	 * Sets the CSS class of the icon in the button that opens the popup.
	 * @param iconSclass the CSS class of the icon
	 * @since 8.6.2
	 * @see #getIconSclass
	 */
	public void setIconSclass(String iconSclass) {
		if (!Objects.equals(_iconSclass, iconSclass)) {
			_iconSclass = iconSclass;
			smartUpdate("iconSclass", iconSclass);
		}
	}

	/**
	 * Returns the CSS class of the icon in the button that opens the popup.
	 *
	 * <p>Default: {@link #ICON_SCLASS}, "z-icon-search".
	 * @return the CSS class of the icon
	 * @since 8.6.2
	 */
	public String getIconSclass() {
		return _iconSclass;
	}

	public String getZclass() {
		return _zclass == null ? "z-bandbox" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "autodrop", _autodrop);
		if (!_btnVisible)
			renderer.render("buttonVisible", false);
		if (_popupWidth != null)
			renderer.render("popupWidth", _popupWidth);
		if (!ICON_SCLASS.equals(_iconSclass))
			renderer.render("iconSclass", _iconSclass);
		if (_open)
			renderer.render("open", true);
	}

	/**
	 * Processes an AU request. In addition to what
	 * {@link Textbox#service(AuRequest, boolean)} handles, it handles onOpen: it
	 * updates {@link #isOpen} and posts the {@link OpenEvent}.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_OPEN)) {
			OpenEvent evt = OpenEvent.getOpenEvent(request);
			_open = evt.isOpen();
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	/**
	 * Checks that the new child is a {@link Bandpopup} and that this bandbox has
	 * no child yet.
	 * @throws UiException if newChild is not a {@link Bandpopup}, or if this
	 * bandbox already has a child
	 */
	public void beforeChildAdded(Component newChild, Component refChild) {
		if (!(newChild instanceof Bandpopup))
			throw new UiException("Unsupported child for Bandbox: " + newChild);
		if (getFirstChild() != null)
			throw new UiException("At most one bandpopup is allowed, " + this);
		super.beforeChildAdded(newChild, refChild);
	}

	/**
	 * Returns true: a bandbox can have a {@link Bandpopup} child.
	 */
	protected boolean isChildable() {
		return true;
	}

	/**
	 * Returns the width of the popup.
	 *
	 * <p>Default: null.
	 * @return the width of the popup, or null if the width comes from the
	 * {@link Bandpopup}: its own width, or, if it has none, its content, widened
	 * to at least the width of the bandbox.
	 * @since 8.0.3
	 */
	public String getPopupWidth() {
		return _popupWidth;
	}

	/**
	 * Sets the width of the popup. A percentage is relative to the width of the
	 * bandbox: "130%" on a 300px bandbox makes a 390px popup. Any other value,
	 * such as "400px", is used as the CSS width of the popup.
	 * @param popupWidth the width of the popup, or null to take the width from the
	 * {@link Bandpopup}: its own width, or, if it has none, its content, widened
	 * to at least the width of the bandbox
	 * @since 8.0.3
	 * @see #getPopupWidth
	 */
	public void setPopupWidth(String popupWidth) {
		if (!Objects.equals(popupWidth, _popupWidth)) {
			_popupWidth = popupWidth;
			smartUpdate("popupWidth", popupWidth);
		}
	}
}
