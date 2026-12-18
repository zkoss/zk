/* Window.java

	Purpose:
		
	Description:
		
	History:
		Tue May 31 19:29:13     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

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
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.IdSpace;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.SuspendNotAllowedException;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.MaximizeEvent;
import org.zkoss.zk.ui.event.MinimizeEvent;
import org.zkoss.zk.ui.event.OpenEvent;
import org.zkoss.zul.ext.Framable;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * A container with an optional header (a title or a {@link Caption}) that can be
 * embedded in the page or shown as an overlapped, popup, modal or highlighted
 * window ({@link #setMode(String)}).
 *
 * <pre>{@code
 * <window title="Edit" border="normal" closable="true" mode="modal" width="300px">
 *     <textbox/>
 * </window>
 * }</pre>
 *
 * <p>Unlike other elements, each {@link Window} is an independent ID space
 * (by implementing {@link org.zkoss.zk.ui.IdSpace}).
 * It means a window and all its descendants form an ID space and
 * the ID of each of them is unique in this space.
 * You could retrieve any of them in this space by calling {@link #getFellow}.
 *
 * <p>If a window X is a descendant of another window Y, X's descendants
 * are not visible in Y's space. To retrieve a descendant, say Z, of X,
 * you have to invoke {@code Y.getFellow("X").getFellow("Z")}.
 *
 * <p>Events: onMove, onOpen, onSize, onZIndex, onMaximize, onMinimize and onClose.
 *
 * <p>onClose is sent when the close button is clicked
 * (if {@link #isClosable} is true). By default, {@link #onClose} detaches the window.
 * To keep it, call {@link org.zkoss.zk.ui.event.Event#stopPropagation} in an onClose
 * event listener, so {@link #onClose} is not called.
 *
 * <p>onOpen is sent when a popup window (i.e., {@link #getMode} is popup) is
 * hidden by the user, such as by clicking outside of it. This event is only a
 * notification: the popup is hidden before the event is sent to the server,
 * and the application cannot prevent it.
 *
 * <p>Default {@link #getZclass}: "z-window" (since 3.5.0).
 * @author tomyeh
 */
public class Window extends XulElement implements Framable, IdSpace {
	private static final Logger log = LoggerFactory.getLogger(Window.class);
	private static final long serialVersionUID = 20100721L;

	private transient Caption _caption;

	private String _border = "none";
	private String _title = "";
	/** One of MODAL, MODAL_EVENT_THREAD_DISABLED, EMBEDDED, OVERLAPPED, HIGHLIGHTED, POPUP. */
	private int _mode = EMBEDDED;
	/** Used for doModal. */
	private Mutex _mutex = new Mutex();
	private String _cntStyle;
	private String _cntSclass;
	private String _pos;
	private boolean _closable;
	private boolean _sizable;
	private boolean _shadow = true;

	private boolean _maximizable, _minimizable, _maximized, _minimized;
	private int _minheight = 100, _minwidth = 200;

	/** Embeds the window in the page like other components (the default). */
	public static final int EMBEDDED = 0;
	/** Shows the window as a modal dialog ({@link #doModal}): it floats above the page,
	 * which is masked so the user cannot interact with the rest of it.
	 *
	 * <p>If the event processing thread is enabled (it is disabled by default),
	 * {@link #doModal} suspends the calling event thread until one of the following
	 * occurs:
	 * <ol>
	 * <li>{@link #setMode} is called with a mode other than MODAL.</li>
	 * <li>Either {@link #doOverlapped}, {@link #doPopup},
	 * {@link #doEmbedded}, or {@link #doHighlighted} is called.</li>
	 * <li>{@link #setVisible} is called with false.</li>
	 * <li>The window is detached from the page.</li>
	 * </ol>
	 *
	 * <p>In the last two cases, the mode becomes {@link #OVERLAPPED}.
	 *
	 * @see #HIGHLIGHTED
	 */
	public static final int MODAL = 1;
	private static final int MODAL_EVENT_THREAD_DISABLED = -100;
	/** Shows the window floating above the other components.
	 */
	public static final int OVERLAPPED = 2;
	/** Shows the window as a popup.
	 * It is similar to {@link #OVERLAPPED}, except it is hidden automatically
	 * when the user clicks outside of the window.
	 */
	public static final int POPUP = 3;
	/** Shows the window as highlighted.
	 * Its visual effect is the same as {@link #MODAL}.
	 * However, from the server side's viewpoint, it is similar to
	 * {@link #OVERLAPPED}. The execution won't be suspended when
	 * {@link #doHighlighted} is called.
	 *
	 * @see #MODAL
	 * @see #OVERLAPPED
	 */
	public static final int HIGHLIGHTED = 4;

	static {
		addClientEvent(Window.class, Events.ON_CLOSE, 0);
		addClientEvent(Window.class, Events.ON_MOVE, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Window.class, Events.ON_SIZE, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Window.class, Events.ON_OPEN, CE_IMPORTANT);
		addClientEvent(Window.class, Events.ON_Z_INDEX, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Window.class, Events.ON_MAXIMIZE, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Window.class, Events.ON_MINIMIZE, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
	}

	/**
	 * Constructs an embedded window.
	 */
	public Window() {
		setAttribute("z$is", Boolean.TRUE); //optional but optimized to mean no need to generate z$is since client handles it
	}

	/**
	 * Constructs an embedded window with a title, a border and a close button setting.
	 * @param title the window title (see {@link #setTitle})
	 * @param border the border (see {@link #setBorder(String)})
	 * @param closable whether it is closable (see {@link #setClosable})
	 */
	public Window(String title, String border, boolean closable) {
		this();
		setTitle(title);
		setBorder(border);
		setClosable(closable);
	}

	/**
	 * Returns whether the window is maximized.
	 * It is updated when the user maximizes or restores it.
	 * <p>Default: false.
	 * @see #setMaximized
	 * @since 3.5.0
	 */
	public boolean isMaximized() {
		return _maximized;
	}

	/**
	 * Sets whether the window is maximized. A maximized window fills its offset
	 * parent (if it is not {@link #inEmbedded()}) or its parent element; when it is
	 * restored, it gets its original size back. The browser applies it when the window
	 * is sized, not when it is first rendered.
	 *
	 * <p>Maximizing also makes the window visible and not minimized.
	 * @param maximized true to maximize the window, false to restore it
	 * @exception UiException if the value changes and {@link #isMaximizable} is false
	 * @see #isMaximized
	 * @since 3.5.0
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
	 * the window.
	 * <p>Default: false.
	 * @see #setMaximizable
	 * @since 3.5.0
	 */
	public boolean isMaximizable() {
		return _maximizable;
	}

	/**
	 * Sets whether to display the maximize button and allow the user to maximize
	 * the window. While the window is maximized, the button restores it to its
	 * previous size.
	 *
	 * <p>Note: the maximize button won't be displayed if no title or caption at all.
	 * @param maximizable true to display the maximize button
	 * @see #isMaximizable
	 * @since 3.5.0
	 */
	public void setMaximizable(boolean maximizable) {
		if (_maximizable != maximizable) {
			_maximizable = maximizable;
			smartUpdate("maximizable", _maximizable);
		}
	}

	/**
	 * Returns whether the window is minimized.
	 * It is updated when the user minimizes it.
	 * <p>Default: false.
	 * @return true if the window is minimized
	 * @see #setMinimized
	 * @since 3.5.0
	 */
	public boolean isMinimized() {
		return _minimized;
	}

	/**
	 * Sets whether the window is minimized. Minimizing hides the window (it becomes
	 * invisible, see {@link #setVisible}) and clears {@link #isMaximized}; restoring
	 * makes it visible again.
	 * @param minimized true to minimize the window, false to restore it
	 * @exception UiException if the value changes and {@link #isMinimizable} is false
	 * @see #isMinimized
	 * @since 3.5.0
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
	 * the window.
	 * <p>Default: false.
	 * @see #setMinimizable
	 * @since 3.5.0
	 */
	public boolean isMinimizable() {
		return _minimizable;
	}

	/**
	 * Sets whether to display the minimize button and allow the user to minimize
	 * the window. Clicking it hides the window and sends onMinimize
	 * ({@link MinimizeEvent}); the application decides how the user gets it back, such as
	 * by calling {@link #setMinimized} with false.
	 *
	 * <p>Note: the minimize button won't be displayed if no title or caption at all.
	 * @param minimizable true to display the minimize button
	 * @see #isMinimizable
	 * @see MinimizeEvent
	 * @since 3.5.0
	 */
	public void setMinimizable(boolean minimizable) {
		if (_minimizable != minimizable) {
			_minimizable = minimizable;
			smartUpdate("minimizable", _minimizable);
		}
	}

	/**
	 * Sets the minimum height, in pixels, the user can resize this window to.
	 * It applies only when {@link #isSizable()} is true.
	 * @param minheight the minimum height; a negative value is replaced by 100
	 * @see #getMinheight
	 * @since 3.5.0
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
	 * Returns the minimum height, in pixels, the user can resize this window to.
	 * <p>Default: 100.
	 * @return the minimum height in pixels
	 * @see #setMinheight
	 * @since 3.5.0
	 */
	public int getMinheight() {
		return _minheight;
	}

	/**
	 * Sets the minimum width, in pixels, the user can resize this window to.
	 * It applies only when {@link #isSizable()} is true.
	 * @param minwidth the minimum width; a negative value is replaced by 200
	 * @see #getMinwidth
	 * @since 3.5.0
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
	 * Returns the minimum width, in pixels, the user can resize this window to.
	 * <p>Default: 200.
	 * @return the minimum width in pixels
	 * @see #setMinwidth
	 * @since 3.5.0
	 */
	public int getMinwidth() {
		return _minwidth;
	}

	/** Returns the caption of this window, or null if it has none.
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
	 *
	 * @param border "none" or "normal". If null, "0" or "false", "none" is assumed.
	 * If "true", "normal" is assumed (since 5.0.8). Other values are not validated.
	 * @see #getBorder
	 */
	public void setBorder(String border) {
		if (border == null || "0".equals(border) || "false".equals(border))
			border = "none";
		else if ("true".equals(border))
			border = "normal";
		if (!Objects.equals(_border, border)) {
			_border = border;
			smartUpdate("border", border);
		}
	}

	/** Enables or disables the border.
	 * @param border whether to have a border. If true is specified,
	 * it is the same as {@code setBorder("normal")}; otherwise {@code setBorder("none")}.
	 * @since 5.0.8
	 */
	public void setBorder(boolean border) {
		setBorder(border ? "normal" : "none");
	}

	/** Returns the title shown in the header.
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
			smartUpdate("title", title);
		}
	}

	/** Returns the current mode.
	 * One of "modal", "embedded", "overlapped", "popup", and "highlighted".
	 * <p>Default: "embedded".
	 * @return "modal", "embedded", "overlapped", "popup" or "highlighted"
	 * @see #getModeType
	 * @see #setMode(String)
	 */
	public String getMode() {
		return modeToString(_mode);
	}

	private static String modeToString(int mode) {
		switch (mode) {
		case MODAL:
		case MODAL_EVENT_THREAD_DISABLED:
			return "modal";
		case POPUP:
			return "popup";
		case OVERLAPPED:
			return "overlapped";
		case HIGHLIGHTED:
			return "highlighted";
		default:
			return "embedded";
		}
	}

	/** Sets the mode, the same as {@link #setMode(String)} with the name of the mode.
	 * @param mode the mode
	 * @since 6.0.0
	 */
	public void setMode(Mode mode) {
		setMode(mode.id);
	}
	
	/** Sets the mode to overlapped, popup, modal, embedded or highlighted, by calling
	 * {@link #doOverlapped}, {@link #doPopup}, {@link #doModal}, {@link #doEmbedded} or
	 * {@link #doHighlighted}. Each of them also makes the window visible.
	 *
	 * <p>For "modal": if the event processing thread is enabled, an onModal event
	 * ({@link Events#ON_MODAL}) is posted instead, so the window becomes modal later
	 * in {@link #onModal} and the current thread is never suspended (since 3.0.4);
	 * otherwise (the default), {@link #doModal} is called directly.
	 *
	 * @param name the mode which could be one of
	 * "embedded", "overlapped", "popup", "modal", "highlighted".
	 * @throws WrongValueException if name is another value or null
	 * @throws UiException if the method it calls throws it, such as when the window
	 * is draggable and the mode is not "embedded"
	 * @see #getMode
	 */
	public void setMode(String name) {
		if ("popup".equals(name))
			doPopup();
		else if ("overlapped".equals(name))
			doOverlapped();
		else if ("embedded".equals(name))
			doEmbedded();
		else if ("modal".equals(name)) {
			if (isEventThreadEnabled(false))
				Events.postEvent(Events.ON_MODAL, this, null);
			else
				doModal();
		} else if ("highlighted".equals(name))
			doHighlighted();
		else
			throw new WrongValueException("Unknown mode: " + name);
	}
	
	/** Sets the mode to overlapped, popup, modal, embedded or highlighted.
	 *
	 * @param mode one of {@link #OVERLAPPED}, {@link #POPUP}, {@link #MODAL},
	 * {@link #EMBEDDED} and {@link #HIGHLIGHTED}
	 * @throws WrongValueException if mode is another value
	 * @see #setMode(String)
	 */
	public void setMode(int mode) {
		switch (mode) {
		case POPUP:
			doPopup();
			break;
		case OVERLAPPED:
			doOverlapped();
			break;
		case EMBEDDED:
			doEmbedded();
			break;
		case MODAL:
			if (isEventThreadEnabled(false))
				Events.postEvent(Events.ON_MODAL, this, null);
			else
				doModal();
			break;
		case HIGHLIGHTED:
			doHighlighted();
			break;
		default:
			throw new WrongValueException("Unknown mode: " + mode);
		}
	}

	/** Returns the current mode.
	 * @return the current mode
	 * @see #getMode
	 * @see #setMode(Mode)
	 * @since 6.0.0
	 */
	public Mode getModeType() {
		return toModeType(_mode);
	}

	private static Mode toModeType(int mode) {
		switch (mode) {
		case MODAL:
		case MODAL_EVENT_THREAD_DISABLED:
			return Mode.MODAL;
		case POPUP:
			return Mode.POPUP;
		case OVERLAPPED:
			return Mode.OVERLAPPED;
		case HIGHLIGHTED:
			return Mode.HIGHLIGHTED;
		default:
			return Mode.EMBEDDED;
		}
	}

	/** Returns whether this is a modal dialog.
	 * @return true if the window is a modal dialog
	 * @see #doModal
	 */
	public boolean inModal() {
		return _mode == MODAL || _mode == MODAL_EVENT_THREAD_DISABLED;
	}

	/** Returns whether this is embedded with other components (Default).
	 * @return true if the window is embedded
	 * @see #doEmbedded
	 */
	public boolean inEmbedded() {
		return _mode == EMBEDDED;
	}

	/** Returns whether this is an overlapped window.
	 * @return true if the window is overlapped
	 * @see #doOverlapped
	 */
	public boolean inOverlapped() {
		return _mode == OVERLAPPED;
	}

	/** Returns whether this is a popup window.
	 * @return true if the window is a popup
	 * @see #doPopup
	 */
	public boolean inPopup() {
		return _mode == POPUP;
	}

	/** Returns whether this is a highlighted window.
	 * @return true if the window is highlighted
	 * @see #doHighlighted
	 */
	public boolean inHighlighted() {
		return _mode == HIGHLIGHTED;
	}

	/** Makes this window a modal dialog and visible.
	 * The window is centered (ignoring {@link #getLeft} and {@link #getTop}) unless
	 * {@link #getPosition} says otherwise.
	 *
	 * <p>If the event processing thread is disabled (the default), this method returns
	 * immediately. If it is enabled, this method must be called in an event listener,
	 * and it suspends the calling thread until the window leaves the modal mode
	 * (see {@link #MODAL}); {@link #setMode(String)} with "modal" does not suspend.
	 * @throws SuspendNotAllowedException if the window is not attached to a desktop, or,
	 * with the event processing thread enabled, if it is not called in an event listener
	 * or the thread cannot be suspended
	 * @throws UiException if the window is draggable, or, with the event processing
	 * thread enabled, if one of its ancestors is invisible
	 * @since 3.0.4
	 */
	public void doModal() {
		if (!isEventThreadEnabled(true)) {
			checkOverlappable(MODAL_EVENT_THREAD_DISABLED);
			setNonModalMode(MODAL_EVENT_THREAD_DISABLED);
			return;
		}

		checkOverlappable(MODAL);

		if (_mode != MODAL) {
			if (!Events.inEventListener())
				throw new SuspendNotAllowedException("doModal must be called in an event listener");

			int oldmode = _mode;
			boolean oldvisi = isVisible();

			setVisible(true); //if MODAL, it must be visible; vice versa

			try {
				enterModal();
			} catch (SuspendNotAllowedException ex) {
				handleFailedModal(oldmode, oldvisi);
				throw ex;
			}
		}
	}

	private void handleFailedModal(int oldmode, boolean oldvisi) {
		try {
			if (Executions.getCurrent().getAttribute("javax.servlet.error.exception") != null) {
				//handle it specially if it is used for displaying err
				setMode(HIGHLIGHTED);
			} else {
				setMode(oldmode);
				setVisible(oldvisi);
			}
		} catch (Throwable ex) {
			log.error("Causing another error", ex);
		}
	}

	/** Makes this window overlapped with other components, and visible.
	 * @throws UiException if the window is draggable
	 */
	public void doOverlapped() {
		checkOverlappable(OVERLAPPED);
		setNonModalMode(OVERLAPPED);
	}

	/** Makes this window a popup, which is overlapped with other components
	 * and hidden automatically when the user clicks outside of the window. It also
	 * makes the window visible.
	 * @throws UiException if the window is draggable
	 */
	public void doPopup() {
		checkOverlappable(POPUP);
		setNonModalMode(POPUP);
	}

	/** Makes this window highlighted, and visible. The visual effect is
	 * similar to the modal window, but, like overlapped,
	 * it doesn't suspend (block) the execution at the server.
	 * In other words, it is more like an overlapped window from the
	 * server side's viewpoint.
	 * @throws UiException if the window is draggable
	 */
	public void doHighlighted() {
		checkOverlappable(HIGHLIGHTED);
		setNonModalMode(HIGHLIGHTED);
	}

	/** Makes this window embedded with other components (the default mode), and visible.
	 */
	public void doEmbedded() {
		setNonModalMode(EMBEDDED);
	}

	private void setNonModalMode(int mode) {
		if (_mode != mode) {
			if (_mode == MODAL)
				leaveModal(mode);
			else {
				_mode = mode;
				smartUpdate("mode", modeToString(_mode));
			}
		}
		setVisible(true);
	}

	/** Set mode to MODAL and suspend this thread. */
	private void enterModal() {
		_mode = MODAL;
		smartUpdate("mode", modeToString(_mode));

		//no need to synchronized (_mutex) because no racing is possible
		try {
			Executions.wait(_mutex);
		} catch (InterruptedException ex) {
			throw UiException.Aide.wrap(ex);
		}
	}

	/** Resumes the suspended thread and set mode to OVERLAPPED. */
	private void leaveModal(int mode) {
		_mode = mode;
		smartUpdate("mode", modeToString(_mode));

		Executions.notifyAll(_mutex);
	}

	private boolean isEventThreadEnabled(boolean attachedRequired) {
		Desktop desktop = getDesktop();
		if (desktop == null) {
			if (attachedRequired)
				throw new SuspendNotAllowedException("Not attached, " + this);

			final Execution exec = Executions.getCurrent();
			if (exec == null || (desktop = exec.getDesktop()) == null)
				return true; //assume enabled (safer)
		}
		return desktop.getWebApp().getConfiguration().isEventThreadEnabled();
	}

	/** Makes sure it is not draggable. */
	private void checkOverlappable(int mode) {
		if (!"false".equals(getDraggable()))
			throw new UiException("Draggable window cannot be modal, overlapped, popup, or highlighted: " + this);

		if (mode == MODAL)
			for (Component comp = this; (comp = comp.getParent()) != null;)
				if (!comp.isVisible())
					throw new UiException(
							"One of its ancestors, " + comp + ", is not visible, so unable to be modal or highlighted");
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
	 * and by default {@link #onClose} detaches the window. To keep it, override
	 * {@link #onClose}, or call {@link org.zkoss.zk.ui.event.Event#stopPropagation}
	 * in an onClose event listener.
	 *
	 * <p>Note: the close button won't be displayed if no title or caption at all.
	 * @param closable true to show a close button on the title bar
	 * @see #isClosable
	 */
	public void setClosable(boolean closable) {
		if (_closable != closable) {
			_closable = closable;
			smartUpdate("closable", closable); //re-init is required
		}
	}

	/** Returns whether the user can resize the window by dragging its edges.
	 * <p>Default: false.
	 * @return true if the user can resize the window
	 * @see #setSizable
	 */
	public boolean isSizable() {
		return _sizable;
	}

	/** Sets whether the user can resize the window by dragging its edges.
	 * @param sizable true to let the user resize the window
	 * @see #isSizable
	 */
	public void setSizable(boolean sizable) {
		if (_sizable != sizable) {
			_sizable = sizable;
			smartUpdate("sizable", sizable);
		}
	}

	/** Returns whether to show the shadow of an overlapped, popup, modal or
	 * highlighted window. It is meaningless if it is an embedded window.
	 * <p>Default: true.
	 * @return true if the shadow is shown
	 * @see #setShadow
	 * @since 3.6.0
	 */
	public boolean isShadow() {
		return _shadow;
	}

	/** Sets whether to show the shadow of an overlapped, popup, modal or
	 * highlighted window.
	 * @param shadow true to show the shadow
	 * @see #isShadow
	 * @since 3.6.0
	 */
	public void setShadow(boolean shadow) {
		if (_shadow != shadow) {
			_shadow = shadow;
			smartUpdate("shadow", shadow);
		}
	}

	/** Returns how to position the window at the client screen.
	 * It is meaningless if the embedded mode is used.
	 *
	 * <p>Default: null which depends on {@link #getMode}:
	 * If overlapped or popup, {@link #setLeft} and {@link #setTop} are
	 * assumed. If modal or highlighted, it is centered.
	 * @return the position, or null if it depends on the mode
	 */
	public String getPosition() {
		return _pos;
	}

	/** Sets how to position the window at the client screen.
	 * It is meaningless if the embedded mode is used.
	 *
	 * <p>It is always sent to the client, even if the value is unchanged, since the
	 * user might have moved the window.
	 * @param pos how to position. It can be null (the default), or
	 * a combination of the following values (by separating with comma).
	 * <dl>
	 * <dt>center</dt>
	 * <dd>Position the window at the center. {@link #setTop} and {@link #setLeft}
	 * are both ignored.</dd>
	 * <dt>nocenter</dt>
	 * <dd>Not to position the window at the center. A modal window, by default,
	 * will be position at the center. By specifying this value could
	 * prevent it and the real position depends on {@link #setTop} and {@link #setLeft} (since 5.0.4)</dd>
	 * <dt>left</dt>
	 * <dd>Position the window at the left edge. {@link #setLeft} is ignored.</dd>
	 * <dt>right</dt>
	 * <dd>Position the window at the right edge. {@link #setLeft} is ignored.</dd>
	 * <dt>top</dt>
	 * <dd>Position the window at the top edge. {@link #setTop} is ignored.</dd>
	 * <dt>bottom</dt>
	 * <dd>Position the window at the bottom edge. {@link #setTop} is ignored.</dd>
	 * <dt>parent</dt>
	 * <dd>Position the window relative to its parent.
	 * That is, the left and top ({@link #getTop} and {@link #getLeft})
	 * is an offset to its parent's left-top corner. (since 3.0.2)</dd>
	 * </dl>
	 * <p>For example, "left,center" means to position it at the center of
	 * the left edge.
	 * @see #getPosition
	 */
	public void setPosition(String pos) {
		//Note: we always update since the window might be dragged by an user
		_pos = pos;
		smartUpdate("position", pos);
	}

	/** Processes the onClose event sent when the close button is clicked.
	 * <p>Default: detaches itself.
	 */
	public void onClose() {
		detach();
	}

	/** Processes the onModal event, posted by {@link #setMode(String)}, by calling
	 * {@link #doModal}.
	 */
	public void onModal() {
		doModal();
	}

	/** Returns the CSS style of the content block of the window.
	 * <p>Default: null.
	 * @return the CSS style, or null if none
	 * @see #setContentStyle
	 */
	public String getContentStyle() {
		return _cntStyle;
	}

	/** Sets the CSS style of the content block of the window.
	 * @param style the CSS style, or null for none
	 * @see #getContentStyle
	 */
	public void setContentStyle(String style) {
		if (!Objects.equals(_cntStyle, style)) {
			_cntStyle = style;
			smartUpdate("contentStyle", _cntStyle);
		}
	}

	/** Returns the style class of the content block.
	 * <p>Default: null.
	 * @return the style class, or null if none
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
			smartUpdate("contentSclass", scls);
		}
	}

	/** Makes this window as topmost.
	 * It has no effect if this window is embedded.
	 * @since 5.0.0
	 */
	public void setTopmost() {
		smartUpdate("topmost", true);
	}

	//ZK-3678: Provide a switch to enable/disable iscroll
	boolean isNativeScrollbar() {
		return Utils.testAttribute(this, "org.zkoss.zul.nativebar", true, true);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "title", _title);
		render(renderer, "maximized", _maximized);
		render(renderer, "maximizable", _maximizable);
		render(renderer, "minimized", _minimized);
		render(renderer, "minimizable", _minimizable);
		render(renderer, "closable", _closable);
		render(renderer, "sizable", _sizable);
		render(renderer, "position", _pos);
		render(renderer, "contentStyle", _cntStyle);
		render(renderer, "contentSclass", _cntSclass);
		if (_minheight != 100)
			renderer.render("minheight", _minheight);
		if (_minwidth != 200)
			renderer.render("minwidth", _minwidth);
		if (!"none".equals(_border))
			renderer.render("border", _border);
		if (!isShadow())
			renderer.render("shadow", false);
		if (_mode != EMBEDDED)
			renderer.render("mode", modeToString(_mode));
		//render mode as the last property

		//ZK-3678: Provide a switch to enable/disable iscroll
		if (!isNativeScrollbar())
			renderer.render("_nativebar", false);
	}

	public String getZclass() {
		return _zclass == null ? "z-window" : _zclass;
	}

	/**
	 * Checks the new child.
	 * @throws UiException if child is a {@link Caption} and the window already has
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
			return false;
		}
		return super.insertBefore(child, refChild);
	}

	public void onChildRemoved(Component child) {
		if (child instanceof Caption)
			_caption = null;
		super.onChildRemoved(child);
	}

	public void onPageDetached(Page page) {
		super.onPageDetached(page);
		if (_mode == MODAL && getPage() == null)
			leaveModal(OVERLAPPED);
	}

	/** Changes the visibility of the window. A change also resets
	 * {@link #isMaximized} and {@link #isMinimized} to false.
	 *
	 * <p>If the event processing thread is enabled and a modal window becomes invisible,
	 * the modal state ends: the mode ({@link #getMode}) becomes {@link #OVERLAPPED}
	 * and the suspended thread is resumed. In other words, a modal window
	 * ({@link #MODAL}) cannot be invisible.
	 * <p>If the event processing thread is disabled (the default), the window keeps
	 * its mode when it becomes invisible.
	 */
	public boolean setVisible(boolean visible) {
		if (visible == isVisible())
			return visible;
		_maximized = _minimized = false;
		return setVisible0(visible);
	}

	private boolean setVisible0(boolean visible) {
		if (!visible && _mode == MODAL) {
			//Hide first to avoid unpleasant effect
			super.setVisible(false);
			leaveModal(OVERLAPPED);
			return true;
		}
		return super.setVisible(visible);
	}

	/**
	 * {@inheritDoc}
	 * <p>Only an embedded window can be draggable.
	 * @throws UiException if the window is not embedded and draggable is neither
	 * null, empty nor "false"
	 */
	public void setDraggable(String draggable) {
		if (_mode != EMBEDDED) {
			if (draggable != null && (draggable.length() > 0 && !"false".equals(draggable)))
				throw new UiException("Only embedded window could be draggable: " + this);
		}
		super.setDraggable(draggable);
	}

	public Object clone() {
		final Window clone = (Window) super.clone();
		clone._mutex = new Mutex();
		if (clone._caption != null)
			clone.afterUnmarshal();
		return clone;
	}

	private void afterUnmarshal() {
		for (Iterator<Component> it = getChildren().iterator(); it.hasNext();) {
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

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link XulElement#service},
	 * it also handles onOpen (it sets the visibility), onMaximize and onMinimize:
	 * it updates the state of this window and posts the event. Minimizing a modal
	 * window with the event processing thread enabled ends its modal state.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_OPEN)) {
			OpenEvent evt = OpenEvent.getOpenEvent(request);
			setVisible(evt.isOpen());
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
			if (_minimized) {
				setVisibleDirectly(false);
				if (_mode == MODAL)
					leaveModal(OVERLAPPED);
			}
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	/**
	 * Returns false: a window cannot be collapsed.
	 * @since 3.6.2
	 */
	public boolean isCollapsible() {
		return false;
	}

	/** The modes of a window, used with {@link Window#setMode(Mode)} and returned by
	 * {@link Window#getModeType}.
	 * @since 6.0.0
	 */
	public static enum Mode {
		/** Embeds the window in the page like other components (the default). */
		EMBEDDED(Window.EMBEDDED),
		/** Shows the window as a modal dialog; see {@link Window#MODAL} and
		 * {@link Window#doModal}.
		 */
		MODAL(Window.MODAL),
		/** Shows the window floating above the other components.
		 */
		OVERLAPPED(Window.OVERLAPPED),
		/** Shows the window as a popup.
		 * It is similar to {@link #OVERLAPPED}, except it is hidden automatically
		 * when the user clicks outside of the window.
		 */
		POPUP(Window.POPUP),
		/** Shows the window as highlighted.
		 * Its visual effect is the same as {@link #MODAL}.
		 * However, from the server side's viewpoint, it is similar to
		 * {@link #OVERLAPPED}. The execution won't be suspended when
		 * {@link Window#doHighlighted} is called.
		 *
		 * @see #MODAL
		 * @see #OVERLAPPED
		 */
		HIGHLIGHTED(Window.HIGHLIGHTED);

		private final int id;

		private Mode(int v) {
			this.id = v;
		}
	}
}
