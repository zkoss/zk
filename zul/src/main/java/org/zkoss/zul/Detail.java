/* Detail.java

	Purpose:
		
	Description:
		
	History:
		Jul 25, 2008 5:15:48 PM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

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
import org.zkoss.zul.impl.XulElement;

/**
 * An expandable detail section of a grid {@link Row}: the row shows a toggle icon,
 * and its children are shown in an extra row below the row while it is open.
 * Its parent must be a {@link Row}.
 *
 * <pre>{@code
 * <row>
 *     <detail>
 *         <label value="More information about this row"/>
 *     </detail>
 *     <label value="Summary"/>
 * </row>
 * }</pre>
 *
 * <p>Available in ZK PE and ZK EE.
 *
 * <p>Events: onOpen ({@link OpenEvent}) is sent when the user opens or closes it.
 *
 * <p>Default {@link #getZclass}: "z-detail".
 *
 * @author jumperchen
 * @since 3.5.0
 */
public class Detail extends XulElement {
	private boolean _open;
	private String _cntStyle;
	private String _cntscls;

	static {
		addClientEvent(Detail.class, Events.ON_OPEN, CE_IMPORTANT);
	}

	/**
	 * Returns the CSS style of the block that holds the children.
	 * <p>Default: null.
	 * @return the CSS style, or null if none is set
	 * @see #setContentStyle
	 */
	public String getContentStyle() {
		return _cntStyle;
	}

	/**
	 * Sets the CSS style of the block that holds the children.
	 * @param style the CSS style, or null for none
	 * @see #getContentStyle
	 */
	public void setContentStyle(String style) {
		if (!Objects.equals(_cntStyle, style)) {
			_cntStyle = style;
			smartUpdate("contentStyle", getContentStyle());
		}
	}

	/**
	 * Returns the style class of the block that holds the children.
	 * <p>Default: null.
	 * @return the style class, or null if none is set
	 * @see #setContentSclass
	 */
	public String getContentSclass() {
		return _cntscls;
	}

	/**
	 * Sets the style class of the block that holds the children.
	 * @param scls the style class, or null for none
	 * @see #getContentSclass
	 */
	public void setContentSclass(String scls) {
		if (!Objects.equals(_cntscls, scls)) {
			_cntscls = scls;
			smartUpdate("contentSclass", _cntscls);
		}
	}

	/**
	 * Opens or closes the detail. It does not send onOpen.
	 * @param open whether to show the children
	 * @see #isOpen
	 */
	public void setOpen(boolean open) {
		if (_open != open) {
			_open = open;
			smartUpdate("open", _open);
		}
	}

	/**
	 * Returns whether the detail is open, that is, its children are shown.
	 * It is updated when the user opens or closes the detail.
	 * <p>Default: false.
	 * @return true if the detail is open
	 * @see #setOpen
	 */
	public boolean isOpen() {
		return _open;
	}

	public String getZclass() {
		return _zclass == null ? "z-detail" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "open", this.isOpen());
		render(renderer, "contentSclass", this.getContentSclass());
		render(renderer, "contentStyle", this.getContentStyle());
	}

	/**
	 * Checks the new parent.
	 * @throws UiException if parent is not null and not a {@link Row}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Row))
			throw new UiException("Unsupported parent for detail: " + parent);
		super.beforeParentChanged(parent);
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link XulElement#service},
	 * it also handles onOpen: it updates {@link #isOpen} and posts the
	 * {@link OpenEvent}.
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
}
