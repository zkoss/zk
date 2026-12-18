/* Panel.java

	Purpose:

	Description:

	History:
		Jun 10, 2008 11:39:33 AM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.out.AuSetAttribute;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.IdSpace;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.MaximizeEvent;
import org.zkoss.zk.ui.event.MinimizeEvent;
import org.zkoss.zk.ui.event.OpenEvent;
import org.zkoss.zul.ext.Framable;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * A container with a header (a title or a {@link Caption}), a body
 * ({@link Panelchildren}) and up to three toolbars: a top toolbar above the body,
 * a bottom toolbar below it and a foot toolbar at the bottom of the panel. The header
 * can show buttons to collapse ({@link #setCollapsible}), minimize, maximize and
 * close the panel.
 *
 * <pre>{@code
 * <panel title="Orders" border="normal" collapsible="true" width="400px">
 *     <toolbar><button label="New"/></toolbar>
 *     <panelchildren>
 *         <label value="Content"/>
 *     </panelchildren>
 *     <toolbar><button label="Save"/></toolbar>
 * </panel>
 * }</pre>
 * A {@link Toolbar} added before the {@link Panelchildren} becomes the top toolbar;
 * the first one added after it becomes the bottom toolbar and the next one the foot
 * toolbar ({@link #addToolbar} names them explicitly).
 *
 * <p>Unlike {@link Window}, a panel is not an ID space ({@link IdSpace}), and a
 * floating panel ({@link #setFloatable}) stays inside the DOM element of its parent
 * instead of being moved to the document body.
 *
 * <p>Events: onMove, onOpen, onSize, onZIndex, onMaximize, onMinimize and onClose.
 *
 * <p>Default {@link #getZclass}: "z-panel".
 *
 * @author jumperchen
 * @since 3.5.0
 */
public class Panel extends XulElement implements Framable {
	private Toolbar _tbar, _bbar, _fbar;
	private Panelchildren _panelchildren;
	private Caption _caption;

	private String _border = "none";
	private String _title = "";
	private int _minheight = 100, _minwidth = 200;
	private boolean _closable, _collapsible, _floatable, _movable, _maximizable, _minimizable, _maximized, _minimized,
			_sizable, _open = true;

	static {
		addClientEvent(Panel.class, Events.ON_CLOSE, 0);
		addClientEvent(Panel.class, Events.ON_MOVE, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Panel.class, Events.ON_SIZE, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Panel.class, Events.ON_OPEN, CE_IMPORTANT);
		addClientEvent(Panel.class, Events.ON_Z_INDEX, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Panel.class, Events.ON_MAXIMIZE, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Panel.class, Events.ON_MINIMIZE, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
	}

	/**
	 * Returns whether this panel is open, that is, its body is shown.
	 * It is updated when the user opens or collapses it.
	 * <p>Default: true.
	 * @return true if the panel is open
	 * @see #setOpen
	 */
	public boolean isOpen() {
		return _open;
	}

	/**
	 * Opens or collapses this panel. It does not send onOpen.
	 * @param open true to open the panel, false to collapse it
	 * @see #isOpen
	 */
	public void setOpen(boolean open) {
		if (_open != open) {
			_open = open;
			smartUpdate("open", _open);
		}
	}

	/**
	 * Sets whether the user can move the panel by dragging its header.
	 * It applies only when {@link #isFloatable()} is true.
	 * @param movable true to let the user move the panel
	 * @see #isMovable
	 */
	public void setMovable(boolean movable) {
		if (_movable != movable) {
			_movable = movable;
			smartUpdate("movable", _movable);
		}
	}

	/**
	 * Returns whether the user can move the panel by dragging its header.
	 * <p>Default: false.
	 * @return true if the user can move the panel
	 * @see #setMovable
	 */
	public boolean isMovable() {
		return _movable;
	}

	/**
	 * Returns whether the panel floats, that is, it is absolutely positioned
	 * above the other components.
	 * <p>Default: false.
	 * @return true if the panel floats
	 * @see #setFloatable
	 */
	public boolean isFloatable() {
		return _floatable;
	}

	/**
	 * Sets whether the panel is visible. A change also resets {@link #isMaximized}
	 * and {@link #isMinimized} to false.
	 */
	public boolean setVisible(boolean visible) {
		if (visible == isVisible())
			return visible;
		_maximized = _minimized = false;
		return setVisible0(visible);
	}

	private boolean setVisible0(boolean visible) {
		return super.setVisible(visible);
	}

	/**
	 * Sets whether the panel floats, that is, it is absolutely positioned.
	 *
	 * <p>If {@link #setLeft(String)} or {@link #setTop(String)} is not set, both are
	 * replaced by the panel's offset from the document body, so set both to place it.
	 * Give a floating panel a fixed width;
	 * otherwise it may expand to the right edge of the viewport.
	 * @param floatable true to make the panel float
	 * @see #isFloatable
	 */
	public void setFloatable(boolean floatable) {
		if (_floatable != floatable) {
			_floatable = floatable;
			smartUpdate("floatable", _floatable);
		}
	}

	/**
	 * Returns whether the panel is maximized.
	 * It is updated when the user maximizes or restores it.
	 * <p>Default: false.
	 * @see #setMaximized
	 */
	public boolean isMaximized() {
		return _maximized;
	}

	/**
	 * Sets whether the panel is maximized. A maximized panel fills its offset
	 * parent (if {@link #isFloatable()}) or its parent element; when it is restored,
	 * it gets its original size back. The browser applies it when the panel is sized,
	 * not when it is first rendered.
	 *
	 * <p>Maximizing also makes the panel visible and not minimized.
	 * @param maximized true to maximize the panel, false to restore it
	 * @exception UiException if the value changes and {@link #isMaximizable} is false
	 * @see #isMaximized
	 */
	public void setMaximized(boolean maximized) {
		if (_maximized != maximized) {
			if (!_maximizable)
				throw new UiException("Not maximizable, " + this);

			_maximized = maximized;
			if (_maximized) {
				_minimized = false;
				setVisible0(true); //avoid dead loop
			}
			smartUpdate("maximized", _maximized);
		}
	}

	/**
	 * Returns whether to display the maximize button and allow the user to maximize
	 * the panel.
	 * <p>Default: false.
	 * @see #setMaximizable
	 */
	public boolean isMaximizable() {
		return _maximizable;
	}

	/**
	 * Sets whether to display the maximize button and allow the user to maximize
	 * the panel. While the panel is maximized, the button restores it to its
	 * previous size.
	 *
	 * <p>Note: the maximize button won't be displayed if no title or caption at all.
	 * @param maximizable true to display the maximize button
	 * @see #isMaximizable
	 */
	public void setMaximizable(boolean maximizable) {
		if (_maximizable != maximizable) {
			_maximizable = maximizable;
			smartUpdate("maximizable", _maximizable);
		}
	}

	/**
	 * Returns whether the panel is minimized.
	 * It is updated when the user minimizes it.
	 * <p>Default: false.
	 * @return true if the panel is minimized
	 * @see #setMinimized
	 */
	public boolean isMinimized() {
		return _minimized;
	}

	/**
	 * Sets whether the panel is minimized. Minimizing hides the panel (it becomes
	 * invisible) and clears {@link #isMaximized}; restoring makes it visible again.
	 * @param minimized true to minimize the panel, false to restore it
	 * @exception UiException if the value changes and {@link #isMinimizable} is false
	 * @see #isMinimized
	 */
	public void setMinimized(boolean minimized) {
		if (_minimized != minimized) {
			if (!_minimizable)
				throw new UiException("not minimizable, " + this);

			_minimized = minimized;
			if (_minimized) {
				_maximized = false;
				setVisible0(false); //avoid dead loop
			} else
				setVisible0(true);
			smartUpdate("minimized", _minimized);
		}
	}

	/**
	 * Returns whether to display the minimize button and allow the user to minimize
	 * the panel.
	 * <p>Default: false.
	 * @see #setMinimizable
	 */
	public boolean isMinimizable() {
		return _minimizable;
	}

	/**
	 * Sets whether to display the minimize button and allow the user to minimize
	 * the panel. Clicking it hides the panel and sends onMinimize
	 * ({@link MinimizeEvent}); the application decides how the user gets it back, such
	 * as by calling {@link #setMinimized} with false.
	 *
	 * <p>Note: the minimize button won't be displayed if no title or caption at all.
	 * @param minimizable true to display the minimize button
	 * @see #isMinimizable
	 * @see MinimizeEvent
	 */
	public void setMinimizable(boolean minimizable) {
		if (_minimizable != minimizable) {
			_minimizable = minimizable;
			smartUpdate("minimizable", _minimizable);
		}
	}

	/**
	 * Returns whether to show a button on the title bar that lets the user collapse
	 * and open the panel.
	 * <p>Default: false.
	 * @see #setCollapsible
	 */
	public boolean isCollapsible() {
		return _collapsible;
	}

	/**
	 * Sets whether to show a button on the title bar that lets the user collapse
	 * and open the panel. Clicking it sends onOpen ({@link OpenEvent}).
	 * <p>Note: the button won't be displayed if no title or caption at all.
	 * @param collapsible true to display the collapse button
	 * @see #isCollapsible
	 */
	public void setCollapsible(boolean collapsible) {
		if (_collapsible != collapsible) {
			_collapsible = collapsible;
			smartUpdate("collapsible", _collapsible);
		}
	}

	/** Returns whether to show a close button on the title bar.
	 * <p>Default: false.
	 * @see #setClosable
	 */
	public boolean isClosable() {
		return _closable;
	}

	/** Sets whether to show a close button on the title bar.
	 * If closable, the onClose event is sent when the user clicks the button,
	 * and by default {@link #onClose} detaches the panel. To keep it, override
	 * {@link #onClose}, or call {@link org.zkoss.zk.ui.event.Event#stopPropagation}
	 * in an onClose event listener.
	 *
	 * <p>Note: the close button won't be displayed if no title or caption at all.
	 * @param closable true to display the close button
	 * @see #isClosable
	 */
	public void setClosable(boolean closable) {
		if (_closable != closable) {
			_closable = closable;
			smartUpdate("closable", _closable);
		}
	}

	/**
	 * Sets the minimum height, in pixels, the user can resize this panel to.
	 * It applies only when {@link #isSizable()} is true.
	 * @param minheight the minimum height; a negative value is replaced by 100
	 * @see #getMinheight
	 * @since 5.0.0
	 */
	public void setMinheight(int minheight) {
		if (minheight < 0)
			minheight = 100;
		if (_minheight != minheight) {
			_minheight = minheight;
			smartUpdate("minheight", _minheight);
		}
	}

	/**
	 * Returns the minimum height, in pixels, the user can resize this panel to.
	 * <p>Default: 100.
	 * @return the minimum height, in pixels
	 * @see #setMinheight
	 * @since 5.0.0
	 */
	public int getMinheight() {
		return _minheight;
	}

	/**
	 * Sets the minimum width, in pixels, the user can resize this panel to.
	 * It applies only when {@link #isSizable()} is true.
	 * @param minwidth the minimum width; a negative value is replaced by 200
	 * @see #getMinwidth
	 * @since 5.0.0
	 */
	public void setMinwidth(int minwidth) {
		if (minwidth < 0)
			minwidth = 200;
		if (_minwidth != minwidth) {
			_minwidth = minwidth;
			smartUpdate("minwidth", _minwidth);
		}
	}

	/**
	 * Returns the minimum width, in pixels, the user can resize this panel to.
	 * <p>Default: 200.
	 * @return the minimum width, in pixels
	 * @see #setMinwidth
	 * @since 5.0.0
	 */
	public int getMinwidth() {
		return _minwidth;
	}

	/** Returns whether the user can resize the panel by dragging its edges.
	 * <p>Default: false.
	 * @return true if the user can resize the panel
	 * @see #setSizable
	 * @since 5.0.0
	 */
	public boolean isSizable() {
		return _sizable;
	}

	/** Sets whether the user can resize the panel by dragging its edges.
	 * @param sizable true to let the user resize the panel
	 * @see #isSizable
	 * @since 5.0.0
	 */
	public void setSizable(boolean sizable) {
		if (_sizable != sizable) {
			_sizable = sizable;
			smartUpdate("sizable", sizable);
		}
	}

	/** Returns the caption of this panel, or null if it has none.
	 * @return the caption, or null if there is none
	 */
	public Caption getCaption() {
		return _caption;
	}

	/** Returns the border, such as "none" or "normal": the value given to
	 * {@link #setBorder(String)}, with null, "0" and "false" stored as "none"
	 * and "true" as "normal".
	 *
	 * <p>Default: "none".
	 * @return the border, such as "none" or "normal"
	 * @see #setBorder(String)
	 */
	public String getBorder() {
		return _border;
	}

	/** Sets the border.
	 * @param border "none" or "normal". If null, "0" or "false", "none" is assumed.
	 * If "true", "normal" is assumed (since 5.0.8). Other values are not validated.
	 * @see #getBorder
	 */
	public void setBorder(String border) {
		if (border == null || "0".equals(border) || "false".equals(border))
			border = "none";
		else if ("true".equals(border))
			border = "normal";
		setBorder0(border);
	}

	/** Enables or disables the border.
	 * @param border whether to have a border. If true is specified,
	 * it is the same as {@code setBorder("normal")}; otherwise
	 * {@code setBorder("none")}.
	 * @since 5.0.8
	 */
	public void setBorder(boolean border) {
		setBorder(border ? "normal" : "none");
	}

	private void setBorder0(String border) {
		if (!Objects.equals(_border, border)) {
			_border = border;
			smartUpdate("border", _border);
		}
	}

	/**
	 * Returns the title shown in the header.
	 * Besides this attribute, you could use {@link Caption} to define
	 * a more sophisticated header; with a caption, the caption shows
	 * "title - label".
	 * <p>Default: "" (no title).
	 * @see #setTitle
	 */
	public String getTitle() {
		return _title;
	}

	/** Sets the title.
	 * @param title the title; null is stored as ""
	 * @see #getTitle
	 */
	public void setTitle(String title) {
		if (title == null)
			title = "";
		if (!Objects.equals(_title, title)) {
			_title = title;
			smartUpdate("title", _title);
		}
	}

	/**
	 * Adds a toolbar to the panel in the given place: "tbar" for the top toolbar,
	 * "bbar" for the bottom toolbar and "fbar" for the foot toolbar.
	 *
	 * @param name "tbar", "bbar" or "fbar"
	 * @param toolbar the toolbar to add
	 * @return whether the toolbar was added
	 * @throws UiException if name is another value, or the panel already has a toolbar
	 * in that place
	 */
	public boolean addToolbar(String name, Toolbar toolbar) {
		Component refChild = null;
		if ("tbar".equals(name)) {
			if (_tbar != null)
				throw new UiException("Only one top toolbar child is allowed: " + this);
			refChild = this.getFirstChild();
		} else if ("bbar".equals(name)) {
			if (_bbar != null)
				throw new UiException("Only one bottom toolbar child is allowed: " + this);
			refChild = _fbar;
		} else if ("fbar".equals(name)) {
			if (_fbar != null)
				throw new UiException("Only one foot toolbar child is allowed: " + this);
		} else {
			throw new UiException("Unknown toolbar: " + name);
		}

		if (super.insertBefore(toolbar, refChild)) {
			if ("tbar".equals(name)) {
				_tbar = toolbar;
				response(new AuSetAttribute(this, "tbar", toolbar.getUuid()));
			} else if ("bbar".equals(name)) {
				_bbar = toolbar;
				response(new AuSetAttribute(this, "bbar", toolbar.getUuid()));
			} else if ("fbar".equals(name)) {
				_fbar = toolbar;
				response(new AuSetAttribute(this, "fbar", toolbar.getUuid()));
			}
			return true;
		}
		return false;
	}

	/** Processes the onClose event sent when the close button is clicked.
	 * <p>Default: detaches itself.
	 */
	public void onClose() {
		detach();
	}

	/**
	 * Returns the top toolbar of this panel, or null if it has none.
	 * @return the top toolbar, or null if there is none
	 */
	public Toolbar getTopToolbar() {
		return _tbar;
	}

	/**
	 * Returns the bottom toolbar of this panel, or null if it has none.
	 * @return the bottom toolbar, or null if there is none
	 */
	public Toolbar getBottomToolbar() {
		return _bbar;
	}

	/**
	 * Returns the foot toolbar of this panel, or null if it has none.
	 * @return the foot toolbar, or null if there is none
	 */
	public Toolbar getFootToolbar() {
		return _fbar;
	}

	/**
	 * Returns the panelchildren of this panel, or null if it has none.
	 * @return the panelchildren, or null if there is none
	 */
	public Panelchildren getPanelchildren() {
		return _panelchildren;
	}

	public String getZclass() {
		return _zclass == null ? "z-panel" : _zclass;
	}

	//ZK-3678: Provide a switch to enable/disable iscroll
	boolean isNativeScrollbar() {
		return Utils.testAttribute(this, "org.zkoss.zul.nativebar", true, true);
	}

	/**
	 * Checks the new child.
	 * @throws UiException if the child is not a {@link Caption}, {@link Panelchildren}
	 * or {@link Toolbar}, or the panel already has one in its place, or refChild is the
	 * caption
	 */
	public void beforeChildAdded(Component newChild, Component refChild) {
		if (newChild instanceof Caption) {
			if (_caption != null && _caption != newChild)
				throw new UiException("Only one caption is allowed: " + this);
		} else if (refChild instanceof Caption) {
			throw new UiException("caption must be the first child");
		} else if (newChild instanceof Panelchildren) {
			if (_panelchildren != null && _panelchildren != newChild)
				throw new UiException("Only one panelchildren child is allowed: " + this);
		} else if (newChild instanceof Toolbar) {
			if (refChild instanceof Panelchildren || (refChild == null && (getChildren().isEmpty()))) {
				if (_tbar != null && _tbar != newChild)
					throw new UiException("Only one top toolbar child is allowed: " + this);
			} else if (refChild == null || refChild == _fbar) {
				if (_bbar != null && _bbar != newChild) {
					if (refChild != null && refChild == _fbar)
						throw new UiException("Only one bottom toolbar child is allowed: " + this);
					if (_fbar != null && _fbar != newChild)
						throw new UiException("Only one foot toolbar child is allowed: " + this);
				}
			} else {
				throw new UiException("Only three toolbars child is allowed: " + this);
			}
		} else {
			throw new UiException("Unsupported child for Panel: " + newChild);
		}
		super.beforeChildAdded(newChild, refChild);
	}

	public boolean insertBefore(Component newChild, Component refChild) {
		if (newChild instanceof Caption) {
			refChild = getFirstChild();
			if (super.insertBefore(newChild, refChild)) {
				_caption = (Caption) newChild;
				return true;
			}
		} else if (newChild instanceof Panelchildren) {
			if (super.insertBefore(newChild, refChild)) {
				_panelchildren = (Panelchildren) newChild;
				return true;
			}
		} else if (newChild instanceof Toolbar) {
			if (super.insertBefore(newChild, refChild)) {
				if (refChild instanceof Panelchildren
						|| (refChild == null && (getChildren().size() == (_caption != null ? 2 : 1)))) {
					_tbar = (Toolbar) newChild;
				} else if (refChild == null || refChild == _fbar) {
					if (_bbar != null && _bbar != newChild) {
						_fbar = (Toolbar) newChild;
					} else {
						_bbar = (Toolbar) newChild;
					}
				}
				return true;
			}
		} else {
			return super.insertBefore(newChild, refChild);
			//impossible but to make it more extensible
		}
		return false;
	}

	public void onChildRemoved(Component child) {
		super.onChildRemoved(child);
		if (_caption == child)
			_caption = null;
		else if (_tbar == child)
			_tbar = null;
		else if (_bbar == child)
			_bbar = null;
		else if (_panelchildren == child)
			_panelchildren = null;
		else if (_fbar == child)
			_fbar = null;
	}

	public Object clone() {
		final Panel clone = (Panel) super.clone();
		clone.afterUnmarshal();
		return clone;
	}

	private void afterUnmarshal() {
		if (_caption != null)
			_caption = (Caption) getChildren().get(_caption.getParent().getChildren().indexOf(_caption));
		if (_tbar != null)
			_tbar = (Toolbar) getChildren().get(_tbar.getParent().getChildren().indexOf(_tbar));
		if (_panelchildren != null)
			_panelchildren = (Panelchildren) getChildren()
					.get(_panelchildren.getParent().getChildren().indexOf(_panelchildren));
		if (_bbar != null)
			_bbar = (Toolbar) getChildren().get(_bbar.getParent().getChildren().indexOf(_bbar));
		if (_fbar != null)
			_fbar = (Toolbar) getChildren().get(_fbar.getParent().getChildren().indexOf(_fbar));
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		//afterUnmarshal(); // B50-ZK-261: no afterUnmarshal() as now the fields are non-transient
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (_title.length() > 0)
			render(renderer, "title", _title);

		render(renderer, "closable", _closable);
		render(renderer, "floatable", _floatable);
		render(renderer, "collapsible", _collapsible);
		render(renderer, "movable", _movable);
		render(renderer, "maximizable", _maximizable);
		render(renderer, "minimizable", _minimizable);
		render(renderer, "maximized", _maximized);
		render(renderer, "minimized", _minimized);
		render(renderer, "sizable", _sizable);

		if (_minheight != 100)
			renderer.render("minheight", _minheight);
		if (_minwidth != 200)
			renderer.render("minwidth", _minwidth);

		if (!_open)
			renderer.render("open", false);

		if (!"none".equals(_border))
			renderer.render("border", _border);

		//ZK-3678: Provide a switch to enable/disable iscroll
		if (!isNativeScrollbar())
			renderer.render("_nativebar", false);
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link XulElement#service},
	 * it also handles onOpen, onMaximize and onMinimize: it updates the state of
	 * this panel and posts the event.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_OPEN)) {
			OpenEvent evt = OpenEvent.getOpenEvent(request);
			_open = evt.isOpen();
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_MAXIMIZE)) {
			MaximizeEvent evt = MaximizeEvent.getMaximizeEvent(request);
			setLeftDirectly(evt.getLeft());
			setTopDirectly(evt.getTop());
			setWidthDirectly(evt.getWidth());
			setHeightDirectly(evt.getHeight());
			_maximized = evt.isMaximized();
			if (_maximized)
				setVisibleDirectly(true);
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_MINIMIZE)) {
			MinimizeEvent evt = MinimizeEvent.getMinimizeEvent(request);
			setLeftDirectly(evt.getLeft());
			setTopDirectly(evt.getTop());
			setWidthDirectly(evt.getWidth());
			setHeightDirectly(evt.getHeight());
			_minimized = evt.isMinimized();
			if (_minimized)
				setVisibleDirectly(false);
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}
}
