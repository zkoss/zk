/* Borderlayout.java

	Purpose:
		
	Description:
		
	History:
		Feb 10, 2009 4:17:16 PM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Iterator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Library;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.XulElement;

/**
 * A layout container that divides its area into five regions: {@link North},
 * {@link South}, {@link East}, {@link West} and {@link Center}. Each region is
 * optional, at most one of each kind is allowed, and each region holds at most one
 * child component (plus a {@link Caption}). The north and south regions span the
 * full width; the west and east regions take the height between them, and the
 * center region takes the space left.
 *
 * <p>The regions are absolutely positioned inside the layout, so the layout does not
 * grow with their content: give it a height, such as {@code height="100%"} or
 * {@code vflex="1"}.
 *
 * <pre>{@code
 * <borderlayout height="400px">
 *     <north size="60px" border="none">
 *         <label value="Header"/>
 *     </north>
 *     <west title="Menu" size="25%" splittable="true" collapsible="true">
 *         <div>Navigation</div>
 *     </west>
 *     <center autoscroll="true">
 *         <div>Content</div>
 *     </center>
 *     <south size="40px">
 *         <label value="Footer"/>
 *     </south>
 * </borderlayout>
 * }</pre>
 *
 * <p>Default {@link #getZclass}: "z-borderlayout" (since 3.5.0).
 *
 * <p>Configuration: to disable the animation effects of all border layouts, set
 * the library property {@code org.zkoss.zul.borderlayout.animation.disabled} to
 * true (since 5.0.8); see {@link #setAnimationDisabled}.
 * @author jumperchen
 * @since 5.0.0
 */
public class Borderlayout extends XulElement {
	private static final Logger log = LoggerFactory.getLogger(Borderlayout.class);

	/**
	 * The north layout constraint (top of container).
	 */
	public static final String NORTH = "north";

	/**
	 * The south layout constraint (bottom of container).
	 */
	public static final String SOUTH = "south";

	/**
	 * The east layout constraint (right side of container).
	 */
	public static final String EAST = "east";

	/**
	 * The west layout constraint (left side of container).
	 */
	public static final String WEST = "west";

	/**
	 * The center layout constraint (middle of container).
	 */
	public static final String CENTER = "center";

	private transient North _north;

	private transient South _south;

	private transient West _west;

	private transient East _east;

	private transient Center _center;

	private boolean _animationDisabled = isDefaultAnimationDisabled();

	/**
	 * Constructs a border layout without any region.
	 */
	public Borderlayout() {
	}

	private static boolean isDefaultAnimationDisabled() {
		if (_defAnimation == null) {
			String oldProperty = "org.zkoss.zul.borderlayout.animation.disabed";
			String newProperty = "org.zkoss.zul.borderlayout.animation.disabled";
			_defAnimation = Boolean.valueOf(Library.getProperty(oldProperty, "false"));
			if (_defAnimation) {
				log.warn("The library-property setting: {} was changed to {}, please use the new one instead.", oldProperty, newProperty);
			} else {
				_defAnimation = Boolean.valueOf(Library.getProperty(newProperty, "false"));
			}
		}
		return _defAnimation.booleanValue();
	}

	private static Boolean _defAnimation;

	/**
	 * Returns whether the animation effects when a region is collapsed or opened
	 * are disabled.
	 * <p>Default: the library property
	 * {@code org.zkoss.zul.borderlayout.animation.disabled}, or false if it is not set.
	 * @return true if the animation effects are disabled
	 * @see #setAnimationDisabled
	 * @since 5.0.8
	 */
	public boolean isAnimationDisabled() {
		return _animationDisabled;
	}

	/**
	 * Sets whether to disable the animation effects.
	 * @param animationDisabled true to disable the animation effects
	 * @see #isAnimationDisabled
	 * @since 5.0.8
	 */
	public void setAnimationDisabled(boolean animationDisabled) {
		if (_animationDisabled != animationDisabled) {
			_animationDisabled = animationDisabled;
			smartUpdate("animationDisabled", animationDisabled);
		}
	}

	/**
	 * Returns the north region, or null if there is none.
	 * @return the north region, or null if there is none
	 */
	public North getNorth() {
		return _north;
	}

	/**
	 * Returns the south region, or null if there is none.
	 * @return the south region, or null if there is none
	 */
	public South getSouth() {
		return _south;
	}

	/**
	 * Returns the west region, or null if there is none.
	 * @return the west region, or null if there is none
	 */
	public West getWest() {
		return _west;
	}

	/**
	 * Returns the east region, or null if there is none.
	 * @return the east region, or null if there is none
	 */
	public East getEast() {
		return _east;
	}

	/**
	 * Returns the center region, or null if there is none.
	 * @return the center region, or null if there is none
	 */
	public Center getCenter() {
		return _center;
	}

	/**
	 * Asks the browser to recalculate the size and position of the regions,
	 * such as after the content of a region changed its size.
	 */
	public void resize() {
		smartUpdate("resize", true);
	}

	/**
	 * Checks the new child.
	 * @throws UiException if child is not a {@link LayoutRegion}, or the layout already
	 * has another region of the same kind
	 */
	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof LayoutRegion))
			throw new UiException("Unsupported child for Borderlayout: " + child);
		if (child instanceof North) {
			if (_north != null && child != _north)
				throw new UiException("Only one north child is allowed: " + this);
		} else if (child instanceof South) {
			if (_south != null && child != _south)
				throw new UiException("Only one south child is allowed: " + this);
		} else if (child instanceof West) {
			if (_west != null && child != _west)
				throw new UiException("Only one west child is allowed: " + this);
		} else if (child instanceof East) {
			if (_east != null && child != _east)
				throw new UiException("Only one east child is allowed: " + this);
		} else if (child instanceof Center) {
			if (_center != null && child != _center)
				throw new UiException("Only one center child is allowed: " + this);
		}
		super.beforeChildAdded(child, refChild);
	}

	public boolean insertBefore(Component child, Component refChild) {
		if (child instanceof North) {
			if (!super.insertBefore(child, refChild))
				return false;
			_north = (North) child;
		} else if (child instanceof South) {
			if (!super.insertBefore(child, refChild))
				return false;
			_south = (South) child;
		} else if (child instanceof West) {
			if (!super.insertBefore(child, refChild))
				return false;
			_west = (West) child;
		} else if (child instanceof East) {
			if (!super.insertBefore(child, refChild))
				return false;
			_east = (East) child;
		} else if (child instanceof Center) {
			if (!super.insertBefore(child, refChild))
				return false;
			_center = (Center) child;
		} else {
			if (!super.insertBefore(child, refChild))
				return false;
		}
		return true;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "animationDisabled", _animationDisabled);
	}

	public void onChildRemoved(Component child) {
		super.onChildRemoved(child);
		if (_north == child)
			_north = null;
		else if (_south == child)
			_south = null;
		else if (_west == child)
			_west = null;
		else if (_east == child)
			_east = null;
		else if (_center == child)
			_center = null;
	}

	public String getZclass() {
		return _zclass == null ? "z-borderlayout" : _zclass;
	}

	public Object clone() {
		final Borderlayout clone = (Borderlayout) super.clone();
		clone.afterUnmarshal();
		return clone;
	}

	private void afterUnmarshal() {
		for (Iterator it = getChildren().iterator(); it.hasNext();) {
			final Object child = it.next();
			if (child instanceof North) {
				_north = (North) child;
			} else if (child instanceof South) {
				_south = (South) child;
			} else if (child instanceof Center) {
				_center = (Center) child;
			} else if (child instanceof West) {
				_west = (West) child;
			} else if (child instanceof East) {
				_east = (East) child;
			}
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		afterUnmarshal();
	}
}
