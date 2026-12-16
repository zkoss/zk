/* MouseEvent.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun 14 17:35:55     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;

/**
 * Represents an event caused by mouse activity, such as onClick and onDoubleClick.
 *
 * <p>There are two possible ways to identify where a mouse event occurs.
 * One is by coordinates ({@link #getX} and {@link #getY}).
 * The other is by a logical name, called the area ({@link #getArea}).
 *
 * @author tomyeh
 */
public class MouseEvent extends Event {
	private final int _x, _y, _pgx, _pgy;
	private final String _area;
	private final int _keys;
	private Component _areacomp;

	/** Indicates whether the Alt key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int ALT_KEY = 0x001;
	/** Indicates whether the Ctrl key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int CTRL_KEY = 0x002;
	/** Indicates whether the Shift key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int SHIFT_KEY = 0x004;
	/** Indicates whether the Meta key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 * @since 8.0.2
	 */
	public static final int META_KEY = 0x008;
	/** Indicates whether the left button is clicked.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int LEFT_CLICK = 0x100;
	/** Indicates whether the right button is clicked.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int RIGHT_CLICK = 0x200;
	/** Indicates whether the middle button is clicked.
	 * It might be returned as part of {@link #getKeys}.
	 * @since 5.0.0
	 */
	public static final int MIDDLE_CLICK = 0x400;

	/** Converts an AU request to a mouse event.
	 * The event carries an area if the request has one; otherwise, coordinates.
	 * @param request the AU request sent from the client
	 * @return the event converted from the request
	 * @since 5.0.0
	 */
	public static MouseEvent getMouseEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		final String name = request.getCommand();
		final int keys = AuRequests.parseKeys(data);
		final String area = (String) data.get("area");
		return area != null ? new MouseEvent(name, request.getComponent(), area, keys)
				: //area
				new MouseEvent(name, request.getComponent(), //coord
						AuRequests.getInt(data, "x", 0, true), AuRequests.getInt(data, "y", 0, true),
						AuRequests.getInt(data, "pageX", 0, true), AuRequests.getInt(data, "pageY", 0, true), keys);
	}

	/** Constructs a mouse relevant event without coordinates or area.
	 * @param name the event name, such as {@link Events#ON_CLICK}
	 * @param target the component that receives the event
	 */
	public MouseEvent(String name, Component target) {
		super(name, target);
		_area = null;
		_x = _y = _pgx = _pgy = _keys = 0;
	}

	/** Constructs a mouse relevant event with coordinates, and no key pressed.
	 * @param name the event name, such as {@link Events#ON_CLICK}
	 * @param target the component that receives the event
	 * @param x the horizontal coordinate relative to the component
	 * @param y the vertical coordinate relative to the component
	 * @param pageX the horizontal coordinate relative to the whole document
	 * @param pageY the vertical coordinate relative to the whole document
	 * @since 5.0.0
	 */
	public MouseEvent(String name, Component target, int x, int y, int pageX, int pageY) {
		this(name, target, x, y, pageX, pageY, 0);
	}

	/** Constructs a mouse relevant event with coordinates.
	 *
	 * @param name the event name, such as {@link Events#ON_CLICK}
	 * @param target the component that receives the event
	 * @param x the horizontal coordinate relative to the component
	 * @param y the vertical coordinate relative to the component
	 * @param pageX the horizontal coordinate relative to the whole document
	 * @param pageY the vertical coordinate relative to the whole document
	 * @param keys the pressed keys and mouse button; see {@link #getKeys}
	 * @since 5.0.0
	 */
	public MouseEvent(String name, Component target, int x, int y, int pageX, int pageY, int keys) {
		super(name, target);
		_x = x;
		_y = y;
		_pgx = pageX;
		_pgy = pageY;
		_area = null;
		_keys = keys;
	}

	/** Constructs a mouse relevant event with a logical name called the area.
	 * @param name the event name, such as {@link Events#ON_CLICK}
	 * @param target the component that receives the event
	 * @param area the logical name of the area; see {@link #getArea}
	 * @param keys the pressed keys and mouse button; see {@link #getKeys}
	 * @since 5.0.0
	 */
	public MouseEvent(String name, Component target, String area, int keys) {
		super(name, target);
		_area = area;
		_x = _y = _pgx = _pgy = 0;
		_keys = keys;
	}

	/** Returns the logical name of the area where the click occurs, or
	 * null if not available.
	 *
	 * <p>It is used only with some special components
	 * that partition themselves into several logical areas.
	 * <p>For example, <code>imagemap</code> and <code>chart</code>
	 * partition an image into multiple sections represented with
	 * the area component ({@link org.zkoss.zul.Area}).
	 * <p>If each partition is represented with {@link org.zkoss.zul.Area}, the
	 * return value is {@link org.zkoss.zul.Area#getId}, if it is assigned, or
	 * {@link org.zkoss.zul.Area#getUuid} if not assigned.
	 * To simplify the access, you can retrieve it back with
	 * {@link #getAreaComponent}.
	 * @return the logical name of the area, or null if not available
	 * @see #getAreaComponent
	 */
	public String getArea() {
		return _area;
	}

	/** Returns the component representing the area where the click occurs,
	 * or null if not associated with any component.
	 * <p>This method assumes {@link #getArea} is either a component's ID
	 * or a component's UUID. It is true when {@link org.zkoss.zul.Area} is used
	 * to partition a component, such as {@link org.zkoss.zul.Imagemap} and {@link org.zkoss.zul.Chart}.
	 * @return the component of the area, or null if not associated with any
	 * @since 5.0.4
	 */
	public Component getAreaComponent() {
		if (_areacomp == null && _area != null) {
			final Component target = getTarget();
			Desktop desktop = null;
			if (target != null) {
				_areacomp = target.getFellowIfAny(_area);
				if (_areacomp != null)
					return _areacomp;

				desktop = target.getDesktop();
			}
			if (desktop == null) {
				final Execution exec = Executions.getCurrent();
				if (exec != null)
					desktop = exec.getDesktop();
			}
			if (desktop != null)
				return _areacomp = desktop.getComponentByUuidIfAny(_area);
		}
		return _areacomp;
	}

	/** Returns the horizontal coordinate of the mouse pointer relative to
	 * the component.
	 * @return the horizontal coordinate, relative to the component,
	 * or 0 if the event has no coordinates (such as an area event)
	 */
	public final int getX() {
		return _x;
	}

	/** Returns the vertical coordinate of the mouse pointer relative to
	 * the component.
	 * @return the vertical coordinate, relative to the component,
	 * or 0 if the event has no coordinates (such as an area event)
	 */
	public final int getY() {
		return _y;
	}

	/** Returns the horizontal coordinate of the mouse pointer relative
	 * to the whole document.
	 * @return the horizontal coordinate, relative to the whole document,
	 * or 0 if the event has no coordinates (such as an area event)
	 * @since 5.0.0
	 */
	public final int getPageX() {
		return _pgx;
	}

	/** Returns the vertical coordinate of the mouse pointer relative
	 * to the whole document.
	 * @return the vertical coordinate, relative to the whole document,
	 * or 0 if the event has no coordinates (such as an area event)
	 * @since 5.0.0
	 */
	public final int getPageY() {
		return _pgy;
	}

	/** Returns what keys and mouse button were pressed when the mouse was clicked, or 0 if
	 * none of them was pressed.
	 * It is a combination of {@link #ALT_KEY}, {@link #CTRL_KEY}, {@link #SHIFT_KEY},
	 * {@link #META_KEY}, {@link #LEFT_CLICK}, {@link #MIDDLE_CLICK} and {@link #RIGHT_CLICK}.
	 * @return the combination of pressed keys and mouse button, or 0 if none
	 */
	public final int getKeys() {
		return _keys;
	}
}
