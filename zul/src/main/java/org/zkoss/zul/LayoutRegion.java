/* LayoutRegion.java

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

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.OpenEvent;
import org.zkoss.zk.ui.event.SlideEvent;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * The base class of the regions of a {@link Borderlayout}: {@link North},
 * {@link South}, {@link East}, {@link West} and {@link Center}. Its parent must be a
 * {@link Borderlayout}, and it holds at most one child component plus one
 * {@link Caption}.
 *
 * <p>A region except the center can be resized with a splitter ({@link #setSplittable}),
 * collapsed by the user ({@link #setCollapsible}) and, while collapsed, slid out to
 * preview it ({@link #setSlidable}).
 *
 * <p>Events: onOpen ({@link OpenEvent}) when the user collapses or opens the region,
 * onSize when the user resizes it with the splitter, and onSlide ({@link SlideEvent})
 * when the user slides it out or back.
 *
 * <p>A {@link Caption} child (since 6.5.0) is rendered as the header only in ZK EE.
 * In ZK CE, the caption replaces the content child.
 *
 * @author jumperchen
 * @since 5.0.0
 */
public abstract class LayoutRegion extends XulElement {

	private static final Logger log = LoggerFactory.getLogger(LayoutRegion.class);

	private String _border = "normal";
	private int[] _margins = new int[] { 0, 0, 0, 0 };
	private boolean _flex;
	private boolean _autoscroll;

	private String _title = null;
	private int _maxsize = 2000;
	private int _minsize = 0;
	private int[] _cmargins;
	private boolean _splittable;
	private boolean _collapsible;
	private boolean _closable = true;
	private boolean _slidable = true;
	private boolean _open = true;
	private boolean _slide = false;
	private transient Caption _caption;

	static {
		addClientEvent(LayoutRegion.class, Events.ON_OPEN, CE_IMPORTANT);
		addClientEvent(LayoutRegion.class, Events.ON_SLIDE, CE_IMPORTANT);
		addClientEvent(LayoutRegion.class, Events.ON_SIZE, CE_IMPORTANT | CE_DUPLICATE_IGNORE);
	}

	/**
	 * Constructs a region whose collapsed margins are {@link #getDefaultCmargins}.
	 */
	public LayoutRegion() {
		_cmargins = getDefaultCmargins();
	}

	/** Returns the caption of this region, or null if it has none.
	 * @return the caption, or null if there is none
	 * @since 6.5.0
	 */
	public Caption getCaption() {
		return _caption;
	}

	/**
	 * Returns the border: "normal" or "none". It controls which CSS class is used
	 * to draw the border of the region.
	 *
	 * <p>
	 * Default: "normal".
	 * @return the border, such as "normal" or "none"
	 * @see #setBorder
	 */
	public String getBorder() {
		return _border;
	}

	/**
	 * Sets the border.
	 *
	 * @param border
	 *            "normal" or "none". If null or "0", "none" is assumed. Other values
	 *            are not validated.
	 * @see #getBorder
	 */
	public void setBorder(String border) {
		if (border == null || "0".equals(border))
			border = "none";
		if (!_border.equals(border)) {
			_border = border;
			smartUpdate("border", _border);
		}
	}

	/**
	 * Returns the margins in pixels around the open region, as four numbers separated
	 * by commas, in the order "top,left,right,bottom".
	 *
	 * <p>
	 * Default: "0,0,0,0".
	 * @return the margins as "top,left,right,bottom", in pixels
	 * @see #setMargins
	 */
	public String getMargins() {
		return Utils.intsToString(_margins);
	}

	/**
	 * Sets the margins in pixels around the open region.
	 * @param margins four numbers separated by commas, in the order
	 * "top,left,right,bottom", such as "0,1,2,3". An empty number between commas
	 * is 0. Pass all four numbers: null, an empty string or fewer numbers may break
	 * the rendering or the layout of the region.
	 * @throws org.zkoss.zk.ui.WrongValueException if an item is not a number
	 * @see #getMargins
	 */
	public void setMargins(String margins) {
		final int[] imargins = Utils.stringToInts(margins, 0);
		if (!Objects.equals(imargins, _margins)) {
			_margins = imargins;
			smartUpdate("margins", getMargins());
		}
	}

	/**
	 * Returns whether the region shows scrollbars when its content overflows.
	 * If false, the overflowing content is hidden.
	 * <p>
	 * Default: false.
	 * @return true if scrollbars are shown when the content overflows
	 * @see #setAutoscroll
	 */
	public boolean isAutoscroll() {
		return _autoscroll;
	}

	/**
	 * Sets whether the region shows scrollbars when its content overflows.
	 * @param autoscroll true to show scrollbars when the content overflows
	 * @see #isAutoscroll
	 */
	public void setAutoscroll(boolean autoscroll) {
		if (_autoscroll != autoscroll) {
			_autoscroll = autoscroll;
			smartUpdate("autoscroll", _autoscroll);
		}
	}

	/**
	 * Returns this regions position (north/south/east/west/center).
	 *
	 * @return "north", "south", "east", "west" or "center"
	 * @see Borderlayout#NORTH
	 * @see Borderlayout#SOUTH
	 * @see Borderlayout#EAST
	 * @see Borderlayout#WEST
	 * @see Borderlayout#CENTER
	 */
	public abstract String getPosition();

	/**
	 * Sets the size of this region. If this region
	 * is {@link North} or {@link South}, this method calls
	 * {@link #setHeight(String)}. If this region is {@link West} or
	 * {@link East}, this method calls {@link #setWidth(String)}.
	 * {@link Center} throws {@link UnsupportedOperationException}.
	 * @param size the size, such as "100px" or "20%"
	 */
	public abstract void setSize(String size);

	/**
	 * Returns the size of this region. If this region is
	 * {@link North} or {@link South}, this method returns
	 * {@link #getHeight()}. If this region is {@link West} or {@link East},
	 * this method returns {@link #getWidth()}.
	 * {@link Center} throws {@link UnsupportedOperationException}.
	 * @return the height or width of the region, as described above
	 */
	public abstract String getSize();

	/**
	 * Returns the title shown in the header of the region, and in the bar of the
	 * collapsed region.
	 * <p>Default: null (no header, unless it has a {@link Caption} in ZK EE).
	 * @return the title, or null for none
	 * @see #setTitle
	 */
	public String getTitle() {
		return _title;
	}

	/**
	 * Sets the title.
	 * @param title the title, or null for none
	 * @see #getTitle
	 */
	public void setTitle(String title) {
		if (!Objects.equals(_title, title)) {
			_title = title;
			smartUpdate("title", _title);
		}
	}

	/**
	 * Returns whether the region shows a splitter that lets the user resize it.
	 * <p>
	 * Default: false.
	 * @return true if the region shows a splitter
	 * @see #setSplittable
	 */
	public boolean isSplittable() {
		return _splittable;
	}

	/**
	 * Sets whether the region shows a splitter that lets the user resize it.
	 * @param splittable true to show a splitter that lets the user resize it
	 * @see #isSplittable
	 */
	public void setSplittable(boolean splittable) {
		if (_splittable != splittable) {
			_splittable = splittable;
			smartUpdate("splittable", _splittable);
		}
	}

	/**
	 * Sets the maximum size, in pixels, the user can resize the region to with the
	 * splitter.
	 * @param maxsize the maximum size in pixels
	 * @see #getMaxsize
	 */
	public void setMaxsize(int maxsize) {
		if (_maxsize != maxsize) {
			_maxsize = maxsize;
			smartUpdate("maxsize", _maxsize);
		}
	}

	/**
	 * Returns the maximum size, in pixels, the user can resize the region to with the
	 * splitter.
	 * <p>
	 * Default: 2000.
	 * @return the maximum size in pixels
	 * @see #setMaxsize
	 */
	public int getMaxsize() {
		return _maxsize;
	}

	/**
	 * Sets the minimum size, in pixels, the user can resize the region to with the
	 * splitter.
	 * @param minsize the minimum size in pixels
	 * @see #getMinsize
	 */
	public void setMinsize(int minsize) {
		if (_minsize != minsize) {
			_minsize = minsize;
			smartUpdate("minsize", minsize);
		}
	}

	/**
	 * Returns the minimum size, in pixels, the user can resize the region to with the
	 * splitter.
	 * <p>
	 * Default: 0.
	 * @return the minimum size in pixels
	 * @see #setMinsize
	 */
	public int getMinsize() {
		return _minsize;
	}

	/**
	 * Returns the margins in pixels around the collapsed region, as four numbers
	 * separated by commas, in the order "top,left,right,bottom".
	 *
	 * <p>Default: {@link #getDefaultCmargins}: "3,3,3,3" for center, "0,3,3,0" for
	 * east and west, and "3,0,0,3" for north and south.
	 * @return the collapsed margins as "top,left,right,bottom", in pixels
	 * @see #setCmargins
	 */
	public String getCmargins() {
		return Utils.intsToString(_cmargins);
	}

	/**
	 * Sets the margins in pixels around the collapsed region.
	 * @param cmargins four numbers separated by commas, in the order
	 * "top,left,right,bottom", such as "0,1,2,3". An empty number between commas
	 * is 0. Pass all four numbers: null, an empty string or fewer numbers may break
	 * the rendering or the layout of the region.
	 * @throws org.zkoss.zk.ui.WrongValueException if an item is not a number
	 * @see #getCmargins
	 */
	public void setCmargins(String cmargins) {
		final int[] imargins = Utils.stringToInts(cmargins, 0);
		if (!Objects.equals(imargins, _cmargins)) {
			_cmargins = imargins;
			smartUpdate("cmargins", getCmargins());
		}
	}

	/** Returns the default collapsed margins, in the order top, left, right, bottom.
	 * The array returned is used as the initial collapsed margins, so return a new
	 * array.
	 * @return a new array of four numbers: top, left, right and bottom
	 * @since 5.0.5
	 */
	protected abstract int[] getDefaultCmargins();

	/**
	 * Returns whether the user can collapse and open the region, with the button in
	 * its header (shown only if it has a title, or a {@link Caption} in ZK EE) or on
	 * its splitter.
	 * <p>
	 * Default: false.
	 * @return true if the user can collapse and open the region
	 * @see #setCollapsible
	 */
	public boolean isCollapsible() {
		return _collapsible;
	}

	/**
	 * Sets whether the user can collapse and open the region.
	 * To collapse the region initially, use {@link #setOpen} with false.
	 * @param collapsible true to let the user collapse and open the region
	 * @see #isCollapsible
	 */
	public void setCollapsible(boolean collapsible) {
		if (collapsible != _collapsible) {
			_collapsible = collapsible;
			smartUpdate("collapsible", _collapsible);
		}
	}

	/**
	 * Returns whether it is open (i.e., not collapsed). Meaningful only if
	 * {@link #isCollapsible} is true.
	 * It is updated when the user collapses or opens the region.
	 * <p>
	 * Default: true.
	 * @return true if the region is open, false if it is collapsed
	 * @see #setOpen
	 */
	public boolean isOpen() {
		return _open;
	}

	/**
	 * Opens or collapses the region. It does not send onOpen. Meaningful only if
	 * {@link #isCollapsible} is true.
	 * @param open true to open the region, false to collapse it
	 * @see #isOpen
	 */
	public void setOpen(boolean open) {
		if (_open != open) {
			_open = open;
			smartUpdate("open", open);
		}
	}

	/**
	 * Returns whether the collapsed region is slid out (previewed).
	 * It is updated when the user slides it out or back.
	 * <p>
	 * Default: false.
	 * @return true if the collapsed region is slid out
	 * @see #setSlide
	 * @since 8.0.2
	 */
	public boolean isSlide() {
		return _slide;
	}

	/**
	 * Slides the collapsed region out or back. It does not send onSlide.
	 * Meaningful only if {@link #isCollapsible} is true and {@link #isOpen} is false.
	 * @param slide true to slide it out, false to slide it back
	 * @see #isSlide
	 * @since 8.0.2
	 */
	public void setSlide(boolean slide) {
		if (_slide != slide) {
			_slide = slide;
			smartUpdate("slide", slide);
		}
	}

	/**
	 * Returns whether users can slide (preview) the region when clicked on a collapsed region.
	 * In other words, if false, clicking on a collapsed region will open it instead of sliding.
	 * <p>Default: true.
	 *
	 * @return whether users can slide (preview) the region
	 * @see #setSlidable
	 * @since 8.5.2
	 */
	public boolean isSlidable() {
		return _slidable;
	}

	/**
	 * Sets whether users can slide (preview) the region when clicked on a collapsed region.
	 * Meaningful only if {@link #isCollapsible()} is true and {@link #isOpen()} is false.
	 *
	 * @param slidable whether users can slide (preview) the region
	 * @see #isSlidable
	 * @since 8.5.2
	 */
	public void setSlidable(boolean slidable) {
		if (_slidable != slidable) {
			_slidable = slidable;
			smartUpdate("slidable", slidable);
		}
	}

	/**
	 * Returns whether users can open or close the region.
	 * In other words, if false, users are no longer allowed to
	 * change the open status (by clicking the button on the bar).
	 * <p>Default: true.
	 *
	 * @return whether users can open or close the region
	 * @see #setClosable
	 * @since 8.5.2
	 */
	public boolean isClosable() {
		return _closable;
	}

	/**
	 * Sets whether users can open or close the region.
	 * Meaningful only if {@link #isCollapsible()} is true.
	 *
	 * @param closable whether users can open or close the region
	 * @see #isClosable
	 * @since 8.5.2
	 */
	public void setClosable(boolean closable) {
		if (_closable != closable) {
			_closable = closable;
			smartUpdate("closable", closable);
		}
	}

	boolean isNativeScrollbar() {
		return Utils.testAttribute(this, "org.zkoss.zul.nativebar", true, true);
	}

	/**
	 * Returns the style class. Default: "z-" followed by {@link #getPosition}, such as
	 * "z-north".
	 */
	public String getZclass() {
		return _zclass == null ? "z-" + getPosition() : _zclass;
	}

	/**
	 * Checks the new child.
	 * @throws UiException if child is a caption and the region already has another
	 * caption, or if child is not a caption and the region already has a child other
	 * than its caption
	 */
	public void beforeChildAdded(Component child, Component refChild) {
		if (child instanceof Caption) {
			if (_caption != null && _caption != child)
				throw new UiException("Only one caption is allowed: " + this);
		} else {
			int size = getChildren().size();
			if ((size > 0 && _caption == null) || size > 1)
				throw new UiException("Only one child and one caption is allowed: " + this);
		}
		super.beforeChildAdded(child, refChild);
	}

	/**
	 * Checks the new parent.
	 * @throws UiException if parent is not null and not a {@link Borderlayout}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Borderlayout))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public boolean insertBefore(Component child, Component refChild) {
		if (child instanceof Caption) {
			refChild = getFirstChild();
			if (super.insertBefore(child, refChild)) {
				_caption = (Caption) child;
				invalidate();
				return true;
			}
			return false;
		}
		return super.insertBefore(child, refChild);
	}

	public void onChildRemoved(Component child) {
		if (child instanceof Caption) {
			_caption = null;
			invalidate();
		}
		super.onChildRemoved(child);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (!"normal".equals(_border))
			render(renderer, "border", _border);
		render(renderer, "flex", _flex);
		render(renderer, "autoscroll", _autoscroll);
		if (_margins[0] != 0 || _margins[1] != 0 || _margins[2] != 0 || _margins[3] != 0)
			render(renderer, "margins", getMargins());

		render(renderer, "title", _title);

		if (_maxsize != 2000)
			renderer.render("maxsize", _maxsize);
		if (_minsize != 0)
			renderer.render("minsize", _minsize);

		render(renderer, "splittable", _splittable);
		render(renderer, "collapsible", _collapsible);

		int[] cms = getDefaultCmargins();
		for (int j = cms.length; --j >= 0;)
			if (cms[j] != _cmargins[j]) {
				render(renderer, "cmargins", getCmargins());
				break;
			}

		//always generate since different region might have different default
		if (!_open)
			renderer.render("open", _open);

		if (!isNativeScrollbar())
			renderer.render("_nativebar", false);

		if (!_slidable)
			renderer.render("slidable", false);
		if (!_closable)
			renderer.render("closable", false);
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link XulElement#service},
	 * it also handles onOpen and onSlide: it updates {@link #isOpen} or {@link #isSlide}
	 * and posts the event.
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_OPEN)) {
			OpenEvent evt = OpenEvent.getOpenEvent(request);
			_open = evt.isOpen();
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_SLIDE)) {
			SlideEvent evt = SlideEvent.getSlideEvent(request);
			_slide = evt.isSlide();
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	public Object clone() {
		final LayoutRegion clone = (LayoutRegion) super.clone();
		if (clone._caption != null)
			clone.afterUnmarshal();
		return clone;
	}

	private void afterUnmarshal() {
		for (Iterator it = getChildren().iterator(); it.hasNext();) {
			final Object child = it.next();
			if (child instanceof Caption) {
				_caption = (Caption) child;
				break;
			}
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		afterUnmarshal();
	}
}
