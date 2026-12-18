/* Groupbox.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 29 16:55:24     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.OpenEvent;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * Groups its children in a box with an optional header, given by {@link #setTitle}
 * or a {@link Caption} child. If {@link #isClosable}, the user can open and close
 * the content by clicking the header.
 *
 * <pre>{@code
 * <groupbox title="Shipping" closable="false">
 *     <textbox placeholder="Address"/>
 * </groupbox>
 * }</pre>
 *
 * <p>Molds: "default" and "3d".
 *
 * <p>Events: onOpen ({@link OpenEvent}).
 *
 * <p>Default {@link #getZclass}: "z-groupbox". In the "3d" mold, the class
 * "z-groupbox-3d" is added as well (since 3.5.0).
 *
 * @author tomyeh
 */
public class Groupbox extends XulElement {
	private transient Caption _caption;
	private String _cntStyle;
	private String _cntSclass;
	private String _title = "";
	private boolean _open = true, _closable = true;

	static {
		addClientEvent(Groupbox.class, Events.ON_OPEN, CE_IMPORTANT);
	}

	/** Returns the caption of this groupbox, or null if it has none.
	 * @return the caption, or null if there is none
	 */
	public Caption getCaption() {
		return _caption;
	}

	/** Returns whether this groupbox is open, that is, its content is shown.
	 * It is updated when the user opens or closes it.
	 *
	 * <p>Default: true.
	 * @return true if the groupbox is open
	 * @see #setOpen
	 */
	public boolean isOpen() {
		return _open;
	}

	/** Opens or closes this groupbox. It does not send onOpen.
	 * If {@link #isClosable} is false, the change is not shown in a groupbox that
	 * is already rendered.
	 * @param open true to open the groupbox, false to close it
	 * @see #isOpen
	 */
	public void setOpen(boolean open) {
		if (_open != open) {
			_open = open;
			smartUpdate("open", _open);
		}
	}

	/** Returns whether the user can open or close the groupbox by clicking its
	 * header. If false, the user can no longer change the open status.
	 *
	 * <p>Default: true.
	 * @return true if the user can open or close the groupbox
	 * @see #setClosable
	 */
	public boolean isClosable() {
		return _closable;
	}

	/** Sets whether the user can open or close the groupbox.
	 * @param closable true to let the user open or close the groupbox
	 * @see #isClosable
	 */
	public void setClosable(boolean closable) {
		if (_closable != closable) {
			_closable = closable;
			smartUpdate("closable", closable);
		}
	}

	//ZK-3678: Provide a switch to enable/disable iscroll
	boolean isNativeScrollbar() {
		return Utils.testAttribute(this, "org.zkoss.zul.nativebar", true, true);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "contentStyle", _cntStyle);
		render(renderer, "contentSclass", _cntSclass);
		render(renderer, "title", _title);
		if (!_open)
			renderer.render("open", false);
		if (!_closable)
			renderer.render("closable", false);
		//ZK-3678: Provide a switch to enable/disable iscroll
		if (!isNativeScrollbar())
			renderer.render("_nativebar", false);
	}

	public String getZclass() {
		return _zclass == null ? "z-groupbox" : _zclass;
	}

	/** Returns the CSS style of the content block of the groupbox.
	 * <p>Default: null.
	 * @return the CSS style, or null if none is set
	 * @see #setContentStyle
	 */
	public String getContentStyle() {
		return _cntStyle;
	}

	/** Sets the CSS style of the content block of the groupbox.
	 * @param style the CSS style, or null for none
	 * @see #getContentStyle
	 */
	public void setContentStyle(String style) {
		if (!Objects.equals(_cntStyle, style)) {
			_cntStyle = style;
			smartUpdate("contentStyle", _cntStyle);
		}
	}

	/** Returns the style class of the content block of the groupbox.
	 * <p>Default: null.
	 * @return the style class, or null if none is set
	 * @see #setContentSclass
	 */
	public String getContentSclass() {
		return _cntSclass;
	}

	/** Sets the style class of the content block.
	 *
	 * @param scls the style class, or null for none
	 * @see #getContentSclass
	 * @since 3.0.0
	 */
	public void setContentSclass(String scls) {
		if (!Objects.equals(_cntSclass, scls)) {
			_cntSclass = scls;
			smartUpdate("contentSclass", _cntSclass);
		}
	}

	/** Returns the title shown in the header.
	 * Besides this attribute, you could use {@link Caption} to define
	 * a more sophisticated header; with a caption, the caption shows
	 * "title - label".
	 * <p>Default: "" (no title).
	 * @return the title; never null
	 * @see #setTitle
	 * @since 6.0.0
	 */
	public String getTitle() {
		return _title;
	}

	/** Sets the title.
	 * @param title the title; null is stored as ""
	 * @see #getTitle
	 * @since 6.0.0
	 */
	public void setTitle(String title) {
		if (title == null)
			title = "";
		if (!Objects.equals(_title, title)) {
			_title = title;
			smartUpdate("title", title);
		}
	}

	/**
	 * Checks the new child.
	 * @throws UiException if child is a {@link Caption} and the groupbox already has
	 * another caption, or if refChild is the caption
	 */
	public void beforeChildAdded(Component child, Component refChild) {
		if (child instanceof Caption) {
			if (_caption != null && _caption != child)
				throw new UiException("Only one caption is allowed: " + this);
		} else if (refChild instanceof Caption) {
			throw new UiException("caption must be the first child");
		}
		super.beforeChildAdded(child, refChild);
	}

	public boolean insertBefore(Component child, Component refChild) {
		if (child instanceof Caption) {
			refChild = getFirstChild();
			if (super.insertBefore(child, refChild)) {
				_caption = (Caption) child;
				return true;
			}
		} else {
			return super.insertBefore(child, refChild);
		}
		return false;
	}

	public void onChildRemoved(Component child) {
		if (child instanceof Caption)
			_caption = null;
		super.onChildRemoved(child);
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link XulElement#service},
	 * it also handles onOpen: it updates {@link #isOpen} and posts the {@link OpenEvent}.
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

	public Object clone() {
		final Groupbox clone = (Groupbox) super.clone();

		if (_caption != null)
			clone.afterUnmarshal();
		return clone;
	}

	private void afterUnmarshal() {
		for (Component child : getChildren())
			if (child instanceof Caption) {
				_caption = (Caption) child;
				break;
			}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		afterUnmarshal();
	}
}
