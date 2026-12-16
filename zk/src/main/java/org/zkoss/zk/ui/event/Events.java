/* Events.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 22 15:49:51     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import org.zkoss.zk.au.out.AuEcho;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.impl.EventProcessor;
import org.zkoss.zk.ui.sys.ComponentCtrl;
import org.zkoss.zk.ui.sys.ComponentsCtrl;
import org.zkoss.zk.ui.sys.DesktopCtrl;
import org.zkoss.zk.ui.sys.EventProcessingThread;
import org.zkoss.zk.ui.sys.ExecutionCtrl;
import org.zkoss.zk.ui.util.Clients;

/**
 * Utilities to send, post and echo events, and the names of the standard events
 * (the {@code ON_*} constants).
 *
 * <p>There are three ways to deliver an event to a component:
 * <ul>
 * <li>{@link #postEvent(Event)} queues the event in the current execution; it is processed
 * later in the same execution, after the code that posts it returns.</li>
 * <li>{@link #sendEvent(Component, Event)} processes the event immediately and returns
 * after its listeners have run.</li>
 * <li>{@link #echoEvent(String, Component, Object)} sends the event to the client, which
 * sends it back in a new request. The client can thus update the page (for example, show
 * a busy message) before the event, such as a long operation, is processed.</li>
 * </ul>
 *
 * <p>For example, a composer posts a custom event to a listener, and shows a busy message
 * before a long operation that runs in an echoed event:
 * <pre>{@code
 * div.addEventListener("onInitModel", event -> listbox.setModel(model));
 * Events.postEvent("onInitModel", div, null); // Events.sendEvent would run the listener now
 *
 * theTree.addEventListener("onNewModel", event -> {
 *     Thread.sleep(2000); // the long operation
 *     Clients.clearBusy();
 *     theTree.setModel((DefaultTreeModel<?>) event.getData());
 * });
 * Clients.showBusy("Loading new model...");
 * Events.echoEvent("onNewModel", theTree, new DefaultTreeModel<>(root));
 * }</pre>
 *
 * @author tomyeh
 */
public class Events {
	private Events() {
	}

	/** The onClick event (used with {@link MouseEvent}).
	 */
	public static final String ON_CLICK = "onClick";
	/** The onRightClick event (used with {@link MouseEvent}).
	 */
	public static final String ON_RIGHT_CLICK = "onRightClick";
	/** The onDoubleClick event (used with {@link MouseEvent}).
	 */
	public static final String ON_DOUBLE_CLICK = "onDoubleClick";
	/** The onMouseOver event (used with {@link MouseEvent}).
	 * <p>Notice that on a slow connection the user may already have moved
	 * the mouse out of the widget when the server receives onMouseOver.
	 * @since 5.0.3
	 */
	public static final String ON_MOUSE_OVER = "onMouseOver";
	/** The onMouseOut event (used with {@link MouseEvent}).
	 * @since 5.0.3
	 */
	public static final String ON_MOUSE_OUT = "onMouseOut";
	/** The onTargetClick event (used with {@link MouseEvent}).
	 * @since 9.0.0
	 */
	public static final String ON_TARGET_CLICK = "onTargetClick";

	/** The onOK event (used with {@link KeyEvent}).
	 */
	public static final String ON_OK = "onOK";
	/** The onCancel event (used with {@link KeyEvent}).
	 */
	public static final String ON_CANCEL = "onCancel";
	/** The onCtrlKey event (used with {@link KeyEvent}).
	 */
	public static final String ON_CTRL_KEY = "onCtrlKey";
	/** The onChange event (used with {@link InputEvent}).
	 */
	public static final String ON_CHANGE = "onChange";
	/** The onChanging event (used with {@link InputEvent}).
	 */
	public static final String ON_CHANGING = "onChanging";
	/** The onError event (used with {@link ErrorEvent}).
	 */
	public static final String ON_ERROR = "onError";
	/** The onScroll event (used with {@link ScrollEvent}).
	 */
	public static final String ON_SCROLL = "onScroll";
	/** The onScrolling event (used with {@link ScrollEvent}).
	 */
	public static final String ON_SCROLLING = "onScrolling";
	/** The onSwipe event (used with {@link SwipeEvent}).
	 * @since 6.5.0
	 */
	public static final String ON_SWIPE = "onSwipe";
	/** The onSelect event (used with {@link SelectEvent}).
	 */
	public static final String ON_SELECT = "onSelect";
	/** The onSelection event (used with {@link SelectionEvent}).
	 */
	public static final String ON_SELECTION = "onSelection";
	/** The onCheck event (used with {@link CheckEvent}).
	 */
	public static final String ON_CHECK = "onCheck";
	/** The onMove event (used with {@link MoveEvent}).
	 */
	public static final String ON_MOVE = "onMove";
	/** The onSize event (used with {@link SizeEvent}).
	 */
	public static final String ON_SIZE = "onSize";
	/** The onAfterSize event (used with {@link AfterSizeEvent}).
	 * @since 6.5.2
	 */
	public static final String ON_AFTER_SIZE = "onAfterSize";
	/** The onZIndex event (used with {@link ZIndexEvent}).
	 */
	public static final String ON_Z_INDEX = "onZIndex";
	/** The onOpen event (used with {@link OpenEvent}).
	 */
	public static final String ON_OPEN = "onOpen";
	/** The onClose event (used with {@link Event}), sent when the user
	 * clicks the close button of a component.
	 */
	public static final String ON_CLOSE = "onClose";
	/** The onRender request, sent by the client to ask a component to render
	 * what it has not rendered yet.
	 * A grid, listbox or tree handles the request itself and posts no event
	 * to event listeners; other components may send onRender as an ordinary event.
	 */
	public static final String ON_RENDER = "onRender";
	/** The onTimer event (used with {@link Event}), sent when a timer
	 * expires.
	 */
	public static final String ON_TIMER = "onTimer";
	/** The onFocus event (used with {@link Event}), sent when a component
	 * gets the focus.
	 */
	public static final String ON_FOCUS = "onFocus";
	/** The onBlur event (used with {@link Event}), sent when a component
	 * loses the focus.
	 */
	public static final String ON_BLUR = "onBlur";
	/** The onDrop event (used with {@link DropEvent}), sent when a component
	 * is dragged and dropped onto another.
	 */
	public static final String ON_DROP = "onDrop";
	/** The onNotify event (used with {@link Event}).
	 * No component uses it; it is reserved for applications to send their
	 * own events.
	 */
	public static final String ON_NOTIFY = "onNotify";
	/** The onSort event (used with {@link SortEvent}), sent to request
	 * sorting.
	 */
	public static final String ON_SORT = "onSort";
	/** The onGroup event (used with {@link SortEvent}), sent to request
	 * grouping.
	 * @since 5.0.0
	 */
	public static final String ON_GROUP = "onGroup";
	/** The onUngroup event (used with {@link SortEvent}), sent to request
	 * ungrouping.
	 * @since 6.5.0
	 */
	public static final String ON_UNGROUP = "onUngroup";
	/** The onUpload event (used with {@link UploadEvent}).
	 */
	public static final String ON_UPLOAD = "onUpload";
	/** The onBookmarkChange event (used with {@link BookmarkEvent}), sent
	 * when the user presses BACK or FORWARD, or enters a URL, and the bookmark
	 * changes while the browser stays on the same desktop.
	 * <p>All root components of all pages of the desktop
	 * receive this event.
	 * @since 3.0.8
	 */
	public static final String ON_BOOKMARK_CHANGE = "onBookmarkChange";
	/** The onURIChange event (used with {@link URIEvent}), sent when the URI
	 * associated with a component changes.
	 * Currently only the iframe component sends this event.
	 * @since 3.5.0
	 */
	public static final String ON_URI_CHANGE = "onURIChange";
	/** The onClientInfo event (used with {@link ClientInfoEvent}).
	 */
	public static final String ON_CLIENT_INFO = "onClientInfo";
	/** The onVisibilityChange event (used with {@link VisibilityChangeEvent}),
	 * sent when the browser page becomes hidden or visible
	 * (the HTML Page Visibility API).
	 * @since 6.5.1
	 */
	public static final String ON_VISIBILITY_CHANGE = "onVisibilityChange";
	/** The onCreate event (used with {@link CreateEvent}), sent to a component
	 * when it and its children have been created from a ZUML page.
	 */
	public static final String ON_CREATE = "onCreate";
	/** The onModal event (used with {@link Event}), posted to tell a component
	 * to become modal. Currently, only the ZUL window component supports it.
	 * <p>Notice that it is not fired if the event thread is disabled (default).
	 */
	public static final String ON_MODAL = "onModal";
	/** The onPiggyback event (used with {@link Event}), sent to
	 * a root component each time the client sends a request to the server.
	 * It is meaningful only if a root component listens to it ({@link #isListened}),
	 * such as with an onPiggyback attribute in ZUML or an event listener.
	 * Its listeners are processed after all other events of the request.
	 *
	 * <p>It lets developers piggyback the least urgent UI updates on
	 * a response that is sent anyway.
	 *
	 * @since 2.4.0
	 */
	public static final String ON_PIGGYBACK = "onPiggyback";

	/** The onUser event, a generic event that an application might send
	 * from the client. ZK itself does not use this event.
	 */
	public static final String ON_USER = "onUser";

	/** The onMinimize event (used with {@link MinimizeEvent}).
	 * @since 3.5.0
	 */
	public static final String ON_MINIMIZE = "onMinimize";

	/** The onMaximize event (used with {@link MaximizeEvent}).
	 * @since 3.5.0
	 */
	public static final String ON_MAXIMIZE = "onMaximize";

	/** The onFulfill event (used with {@link FulfillEvent}), sent when
	 * a fulfill condition has been applied.
	 * Developers usually listen to it to process the newly created
	 * children; for example, by invoking
	 * {@link org.zkoss.zk.ui.util.ConventionWires#wireFellows} on them.
	 * @since 3.0.8
	 */
	public static final String ON_FULFILL = "onFulfill";

	/** The onStub event (used with {@link StubEvent}), sent from the peer
	 * widget of a stub component at the client.
	 * @since 6.0.0
	 */
	public static final String ON_STUB = "onStub";

	/** The onDesktopRecycle event (used with {@link Event}), sent when
	 * a desktop has been recycled.
	 * All root components receive this event.
	 * <p>Refer to {@link org.zkoss.zk.ui.util.DesktopRecycle} for desktop
	 * recycling.
	 * @since 5.0.2
	 */
	public static final String ON_DESKTOP_RECYCLE = "onDesktopRecycle";

	/**
	 * The onDeferredEvaluation event (used with {@link Event}), sent to tell
	 * a component that the {@link org.zkoss.zk.ui.util.Composer#doAfterCompose(Component)}
	 * phase is done, so it can evaluate its deferred expressions, if any.
	 * @since 8.0.0
	 */
	public static final String ON_DEFERRED_EVALUATION = "onDeferredEvaluation";


	/**
	 * The onSlide event (used with {@link SlideEvent}).
	 * @since 8.0.2
	 */
	public static final String ON_SLIDE = "onSlide";

	/**
	 * The onHistoryPopState event (used with {@link HistoryPopStateEvent}).
	 * @since 8.5.0
	 */
	public static final String ON_HISTORY_POP_STATE = "onHistoryPopState";

	/**
	 * The onSearching event (used with {@link InputEvent}).
	 * @since 9.0.0
	 */
	public static final String ON_SEARCHING = "onSearching";
	/**
	 * The onSearch event (used with {@link InputEvent}).
	 * @since 10.0.0
	 */
	public static final String ON_SEARCH = "onSearch";


	/**
	 * The onStateChange event used with {@link StateChangeEvent}.
	 *
	 * @since 9.6.0
	 */
	public static final String ON_STATE_CHANGE = "onStateChange";

	/**
	 * The onScriptError event used with {@link ScriptErrorEvent}.
	 *
	 * @since 9.6.0
	 */
	public static final String ON_SCRIPT_ERROR = "onScriptError";

	/**
	 * The onInnerWidth event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_INNER_WIDTH = "onInnerWidth";

	/**
	 * The onScrollPos event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_SCROLL_POS = "onScrollPos";

	/**
	 * The onTopPad event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_TOP_PAD = "onTopPad";

	/**
	 * The onDataLoading event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_DATA_LOADING = "onDataLoading";

	/**
	 * The onWeekClick event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_WEEK_CLICK = "onWeekClick";

	/**
	 * The onTimeZoneChange event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_TIME_ZONE_CHANGE = "onTimeZoneChange";

	/**
	 * The onAnchorPos event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_ANCHOR_POS = "onAnchorPos";

	/**
	 * The onAcrossPage event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_ACROSS_PAGE = "onAcrossPage";

	/**
	 * The onCheckSelectAll event used with {@link Event}.
	 *
	 * @since 10.0.0
	 */
	public static final String ON_CHECK_SELECT_ALL = "onCheckSelectAll";

	/** Returns whether an event name is valid.
	 *
	 * <p>A valid event name starts with "on" followed by an upper-case
	 * character, such as {@code onClick}.
	 * @param name the event name; null is not valid
	 * @return true if the name is a valid event name
	 */
	public static final boolean isValid(String name) {
		return name != null && name.length() > 2 && name.charAt(0) == 'o' && name.charAt(1) == 'n'
				&& Character.isUpperCase(name.charAt(2));
	}

	/** Returns whether the current thread is processing an event, that is,
	 * running an event listener.
	 * @return true if the current thread is running an event listener
	 */
	public static final boolean inEventListener() {
		return EventProcessor.inEventListener();
	}

	/** Returns whether an event handler or listener is available for
	 * the specified component and event.
	 *
	 * <p>An event handler is either a public method named onXxx or
	 * a ZUL attribute named onXxx, where onXxx is the event name.
	 * An event listener is an {@link EventListener} added
	 * by {@link Component#addEventListener} or {@link Page#addEventListener}.
	 *
	 * <p>Unlike {@link Component#isListenerAvailable}, which checks
	 * only the event listeners of the component, this method
	 * checks both event handlers and listeners, i.e.,
	 * the onXxx attributes defined in ZUML, the onXxx method defined
	 * in the component class, and the registered event listeners
	 * (including those of the page, if asap is false).
	 *
	 * @param comp the component to check
	 * @param evtnm the event name, such as onClick
	 * @param asap whether to check only non-deferrable listeners,
	 * i.e., listeners that do not implement {@link org.zkoss.zk.ui.event.Deferrable},
	 * or whose {@link org.zkoss.zk.ui.event.Deferrable#isDeferrable} returns false.
	 * @return true if an event handler or listener is available for the event
	 * @see org.zkoss.zk.ui.event.Deferrable
	 * @see Component#isListenerAvailable
	 */
	public static boolean isListened(Component comp, String evtnm, boolean asap) {
		if (((ComponentCtrl) comp).getEventHandler(evtnm) != null)
			return true;

		if (ComponentsCtrl.getEventMethod(comp.getClass(), evtnm) != null || comp.isListenerAvailable(evtnm, asap))
			return true;

		if (!asap) {
			final Page page = comp.getPage();
			return page != null && page.isListenerAvailable(evtnm);
		}
		return false;
	}

	/** Sends the event to the specified component and processes it
	 * immediately: the method returns after the event listeners have run.
	 *
	 * <p>It can be called only in an execution, such as in an event listener
	 * (if the event thread is enabled, only in an event listener).
	 * The component may belong to another page, as long as it is
	 * in the current desktop.
	 *
	 * @param comp the component to receive the event (never null)
	 * @param event the event to send
	 * @exception UiException if the event thread is enabled and this method
	 * is not called in an event listener
	 * @see #postEvent(Event)
	 * @see #echoEvent(String, Component, Object)
	 */
	public static void sendEvent(Component comp, Event event) {
		final Execution exec = Executions.getCurrent();
		final Desktop desktop = exec.getDesktop();
		//note: we don't use comp.getDesktop because 1) it may be null
		//2) it may be different from the current desktop

		event = ((DesktopCtrl) desktop).beforeSendEvent(event);
		if (event == null)
			return;

		final Thread thd = Thread.currentThread();
		if (!(thd instanceof EventProcessingThread)) {
			if (!desktop.getWebApp().getConfiguration().isEventThreadEnabled()) {
				final ExecutionCtrl execCtrl = (ExecutionCtrl) exec;
				final Page page = execCtrl.getCurrentPage();
				final EventProcessor proc = new EventProcessor(desktop, comp, event);
				proc.setup();
				try {
					proc.process();
				} catch (Exception ex) {
					throw UiException.Aide.wrap(ex);
				} finally {
					execCtrl.setCurrentPage(page);
				}
				return;
			}

			throw new UiException("Callable only in the event listener");
		}

		try {
			((EventProcessingThread) thd).sendEvent(comp, event);
		} catch (Exception ex) {
			throw UiException.Aide.wrap(ex);
		}
	}

	/** Sends the event to its target ({@link Event#getTarget}), and processes it immediately.
	 * It is the same as {@code sendEvent(event.getTarget(), event)}.
	 *
	 * <p>Note: {@link Event#getTarget} cannot be null.
	 * @param event the event to send; its target cannot be null
	 * @see #sendEvent(Component, Event)
	 */
	public static void sendEvent(Event event) {
		sendEvent(event.getTarget(), event);
	}

	/** Creates an {@link Event} and sends it to the target, processing it immediately.
	 * @param name the event name, such as onSomething
	 * @param target the target of the event (never null)
	 * @param data the event data ({@link Event#getData}), or null
	 * @see #sendEvent(Component, Event)
	 * @since 5.0.4
	 */
	public static void sendEvent(String name, Component target, Object data) {
		sendEvent(new Event(name, target, data));
	}

	/** Posts an event to the current execution.
	 * The event is queued and processed later in the same execution, after the code
	 * that posts it returns.
	 *
	 * <p>The priority of the event is 0. Refer to
	 * {@link #postEvent(int, Event)}.
	 *
	 * <p>On the other hand, an event sent by {@link #sendEvent} is processed
	 * immediately without being queued.
	 *
	 * <p>Note: if the target of the event is not attached to a page,
	 * the onXxx handler declared in ZUML is skipped, while the event
	 * listeners and the onXxx method of the target are still invoked.
	 * @param event the event to post; if {@link Event#getTarget} is null,
	 * it is sent to all root components
	 * @see #sendEvent
	 * @see #echoEvent(String, Component, Object)
	 * @see #postEvent(int, Event)
	 */
	public static final void postEvent(Event event) {
		Executions.getCurrent().postEvent(event);
	}

	/** Creates an {@link Event} and posts it to the current execution.
	 * <p>The priority of the event is 0. Refer to
	 * {@link #postEvent(int, String, Component, Object)}.
	 * @param name the event name, such as onSomething (never null or empty)
	 * @param target the target of the event (never null)
	 * @param data the event data ({@link Event#getData}), or null
	 * @exception IllegalArgumentException if name is null or empty, or target is null
	 * @see #postEvent(Event)
	 * @see #postEvent(int, String, Component, Object)
	 */
	public static final void postEvent(String name, Component target, Object data) {
		postEvent(0, name, target, data);
	}

	/** Posts an event to the current execution with the specified priority.
	 *
	 * <p>The posted events are processed from the higher priority to the
	 * lower one. Events posted with the same priority are processed
	 * in the order they are posted (first-in-first-out).
	 *
	 * @param priority the priority of the event. The higher the priority is, the earlier it
	 * is handled.<br>
	 * The priority used by {@link #postEvent(Event)} is 0.
	 * Applications shall not use a priority higher than 10,000 or
	 * lower than -10,000, since those are reserved for component development.
	 * @param event the event to post
	 * @since 3.0.7
	 */
	public static final void postEvent(int priority, Event event) {
		Executions.getCurrent().postEvent(priority, event);
	}

	/** Posts the given event to the current execution, to be received by the specified
	 * target, which may differ from {@link Event#getTarget}.
	 * @param priority the priority of the event. The default priority is 0,
	 * and a higher value means a higher priority. Refer to {@link #postEvent(int, Event)}.
	 * @param realTarget the target component that will receive the event.
	 * If null, it means broadcast, i.e., all root components will receive
	 * this event.
	 * <br>Notice that {@code postEvent(n, event)} is the same as
	 * {@code postEvent(n, event.getTarget(), event)},
	 * but different from {@code postEvent(n, null, event)}.
	 * @param event the event to post
	 * @since 5.0.7
	 */
	public static final void postEvent(int priority, Component realTarget, Event event) {
		Executions.getCurrent().postEvent(priority, realTarget, event);
	}

	/** Posts the given event to the current execution, to be received by the specified
	 * target, which may differ from {@link Event#getTarget}. The priority is 0.
	 * @param realTarget the target component that will receive the event.
	 * If null, it means broadcast, i.e., all root components will receive
	 * this event.
	 * <br>Notice that {@code postEvent(event)} is the same as
	 * {@code postEvent(event.getTarget(), event)},
	 * but different from {@code postEvent(null, event)}.
	 * @param event the event to post
	 * @see #postEvent(int, Component, Event)
	 * @since 5.0.7
	 */
	public static final void postEvent(Component realTarget, Event event) {
		Executions.getCurrent().postEvent(0, realTarget, event);
	}

	/** Creates an {@link Event} and posts it to the current execution
	 * with the specified priority.
	 *
	 * <p>The posted events are processed from the higher priority to the
	 * lower one. Events posted with the same priority are processed
	 * in the order they are posted (first-in-first-out).
	 *
	 * <p>The priority used by {@link #postEvent(Event)} is 0.
	 * Applications shall not use a priority higher than 10,000 or
	 * lower than -10,000, since those are reserved for component
	 * development.
	 *
	 * @param priority the priority of the event
	 * @param name the event name, such as onSomething (never null or empty)
	 * @param target the target of the event (never null)
	 * @param data the event data ({@link Event#getData}), or null
	 * @exception IllegalArgumentException if name is null or empty, or target is null
	 * @since 3.0.7
	 */
	public static final void postEvent(int priority, String name, Component target, Object data) {
		if (name == null || name.length() == 0 || target == null)
			throw new IllegalArgumentException("Name is empty or target is null.");
		postEvent(priority, new Event(name, target, data));
	}

	/** Echoes an event.
	 * It is the same as {@code echoEvent(name, target, (Object) data)}.
	 *
	 * @since 3.0.2
	 * @see #sendEvent
	 * @see #echoEvent(String, Component, Object)
	 * @param name the event name, such as onSomething
	 * @param target the component to receive the event (never null).
	 * @param data the extra information, or null if not available.
	 * It will become {@link Event#getData}.
	 */
	public static final void echoEvent(String name, Component target, String data) {
		echoEvent(name, target, (Object) data);
	}

	/** Echoes an event.
	 * It is the same as {@code echoEvent(event.getName(), event.getTarget(), event.getData())},
	 * so {@link Event#getTarget} cannot be null.
	 *
	 * @param event the event to echo; its target cannot be null
	 * @since 5.0.4
	 * @see #sendEvent
	 * @see #echoEvent(String, Component, Object)
	 */
	public static final void echoEvent(Event event) {
		echoEvent(event.getName(), event.getTarget(), event.getData());
	}

	/** Echoes an event.
	 * The event is not processed in the current execution. Instead, it is sent
	 * to the client with the response, and the client sends it back to the server
	 * in a new request, where it is processed.
	 *
	 * <p>It is typically used to show the user a message before a long
	 * operation: the current execution shows, say, a busy message or
	 * a highlighted window that blocks the user, and the long operation
	 * runs in the listener of the echoed event.
	 *
	 * <p>Since 10.0.0, ZK EE enables {@code org.zkoss.zkmax.au.InaccessibleWidgetBlockService}
	 * by default, which blocks echoed events for disabled and invisible components.
	 * To turn it off, set the library property {@code org.zkoss.zkmax.au.IWBS.disable}
	 * to {@code true}.
	 *
	 * @since 5.0.4
	 * @see #sendEvent
	 * @see #postEvent(Event)
	 * @param name the event name, such as onSomething (never null or empty)
	 * @param target the component to receive the event (never null).
	 * @param data the extra information, or null if not available.
	 * It will become {@link Event#getData}.
	 * @exception IllegalArgumentException if name is null or empty, or target is null
	 */
	public static final void echoEvent(String name, Component target, Object data) {
		if (name == null || name.length() == 0 || target == null)
			throw new IllegalArgumentException("Name is empty or target is null.");

		Clients.response(new AuEcho(target, name, data));
	}

	/** Registers the onXxx event handlers defined in a controller object
	 * to the specified component.
	 * The controller is a POJO with onXxx methods (the event handlers).
	 * This method listens to these onXxx events on the specified
	 * component, so you don't have to add an {@link EventListener}
	 * to the component for each of them.
	 *
	 * <p>Every public method of the controller whose name is a valid event
	 * name ({@link #isValid}) is considered an event handler, and the
	 * corresponding event is listened to.
	 * For example, if the controller has a method named onOK,
	 * the onOK event is listened to, and the onOK method is called
	 * when the event is received.
	 * The method may take no argument or one event argument.
	 *
	 * <p>Since 3.0.8, if the event to pass to an onXxx method is a
	 * {@link ForwardEvent} and the method declares a more specific event
	 * class than {@link Event} or {@link ForwardEvent} as its parameter,
	 * the forward event is unwrapped
	 * (see {@link org.zkoss.zk.ui.event.ForwardEvent#getOrigin()})
	 * and the original event is passed to the method.
	 *
	 * @param comp the component to register the event handlers to
	 * @param controller a POJO with onXxx methods (event handlers)
	 * @since 3.0.6
	 * @see GenericEventListener
	 */
	public static final void addEventListeners(Component comp, final Object controller) {
		final GenericEventListener evtl = new GenericEventListener() {
			protected Object getController() {
				return controller;
			}
		};
		evtl.bindComponent(comp);
	}

	/** Returns the real origin event of a forwarded event.
	 * By real we mean the last non-forward event in the chain of
	 * {@link ForwardEvent#getOrigin}.
	 * Notice that a forward event might be forwarded again, so
	 * {@link ForwardEvent#getOrigin} might not be the real origin.
	 * @param event the forward event
	 * @return the last non-forward event in the chain of origins
	 *	(null if the chain ends with a null origin)
	 * @since 3.5.1
	 */
	public static final Event getRealOrigin(ForwardEvent event) {
		for (;;) {
			Event evt = event.getOrigin();
			if (!(evt instanceof ForwardEvent))
				return evt;
			event = (ForwardEvent) evt;
		}
	}
}
