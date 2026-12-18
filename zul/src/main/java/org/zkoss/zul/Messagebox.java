/* Messagebox.java

	Purpose:

	Description:

	History:
		Mon Jul 18 19:07:13     2005, Created by tomyeh

Copyright (C) 2004 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.mesg.Messages;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SerializableEventListener;
import org.zkoss.zul.impl.MessageboxDlg;
import org.zkoss.zul.mesg.MZul;

/**
 * Represents the message box.
 *
 * <p>You don't create {@link Messagebox} directly. Rather, use {@link #show}.
 * It works only while an {@link org.zkoss.zk.ui.Execution} is active, e.g., in
 * an event listener.
 *
 * <p>If the event thread is disabled (the system default), {@link #show} does
 * not wait for the user and returns the OK button. To know which button the
 * user clicks, pass an {@link EventListener}.
 *
 * <p>A non-XUL extension.
 *
 * @author tomyeh
 */
public class Messagebox {
	private static final Logger log = LoggerFactory.getLogger(Messagebox.class);
	private static String _templ = "~./zul/html/messagebox.zul";

	/** A symbol consisting of a question mark in a circle.
	 * <p>Since 3.5.0, they are actually style class names to display the icon.
	 */
	public static final String QUESTION = "z-messagebox-icon z-messagebox-question";
	/** A symbol consisting of an exclamation point in a triangle with
	 * a yellow background
	 * <p>Since 3.5.0, they are actually style class names to display the icon.
	 */
	public static final String EXCLAMATION = "z-messagebox-icon z-messagebox-exclamation";
	/** A symbol of a lower case letter i in a circle.
	 * <p>Since 3.5.0, they are actually style class names to display the icon.
	 */
	public static final String INFORMATION = "z-messagebox-icon z-messagebox-information";
	/** A symbol consisting of a white X in a circle with a red background.
	 * <p>Since 3.5.0, they are actually style class names to display the icon.
	 */
	public static final String ERROR = "z-messagebox-icon z-messagebox-error";
	/** Contains no symbols. */
	public static final String NONE = null;

	/** A OK button. */
	public static final int OK = 0x0001;
	/** A Cancel button. */
	public static final int CANCEL = 0x0002;
	/** A Yes button. */
	public static final int YES = 0x0010;
	/** A No button. */
	public static final int NO = 0x0020;
	/** A Abort button. */
	public static final int ABORT = 0x0100;
	/** A Retry button. */
	public static final int RETRY = 0x0200;
	/** A IGNORE button. */
	public static final int IGNORE = 0x0400;

	/** The event to indicate the Yes button being clicked.
	 * @since 5.0.8
	 */
	public static final String ON_YES = "onYes";
	/** The event to indicate the No button being clicked.
	 * @since 5.0.8
	 */
	public static final String ON_NO = "onNo";
	/** The event to indicate the RETRY button being clicked.
	 * @since 5.0.8
	 */
	public static final String ON_RETRY = "onRetry";
	/** The event to indicate the Abort button being clicked.
	 * @since 5.0.8
	 */
	public static final String ON_ABORT = "onAbort";
	/** The event to indicate the Ignore button being clicked.
	 * @since 5.0.8
	 */
	public static final String ON_IGNORE = "onIgnore";
	/** The event to indicate the OK button being clicked.
	 * @since 5.0.8
	 */
	public static final String ON_OK = Events.ON_OK;
	/** The event to indicate the Cancel button being clicked.
	 * @since 5.0.8
	 */
	public static final String ON_CANCEL = Events.ON_CANCEL;

	private static final Messagebox.Button[] DEFAULT_BUTTONS = new Messagebox.Button[] { Messagebox.Button.OK };

	/** Shows a message box and returns what button is pressed.
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param title the title. If null, {@link WebApp#getAppName} is used.
	 * @param buttons the buttons to show, displayed in the order of the array.
	 * If null, only {@link Button#OK} is shown.
	 * @param btnLabels the label of each button in the buttons argument, by the same
	 * index. If null, or shorter than buttons, the default label is used for the
	 * buttons without one.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus the button to focus. If null, no button is focused explicitly.
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled (system default), this method
	 * returns {@link Button#OK} right after the dialog is shown. To know which
	 * button is pressed, you have to pass an event listener. Then, when the user
	 * clicks a button, the event listener is invoked with an instance of
	 * {@link ClickEvent}. You can identify which button is clicked
	 * by examining {@link ClickEvent#getButton} or {@link ClickEvent#getName}.
	 * If the close button is clicked, the onClose event is sent and
	 * {@link ClickEvent#getButton} returns null. The dialog is closed after the
	 * listener returns, unless the listener stops the propagation of the event.
	 * @param params the parameters passed to the template. Ignored if null.
	 * Notice it will override the default parameters if there is any conflict.
	 * You could pass anything as long as the template ({@link #setTemplate})
	 * recognized. For the default template, typical parameters are<br/>
	 * <code>width</code>: the width of the dialog.<br/>
	 * <code>icon</code>: the style class name(s) of the icon element.<br/>
	 * <code>sclass</code>: the CSS class name of the top level Window.
	 * @return the button being pressed.
	 * If the event processing thread is disabled (system default), it always
	 * returns {@link Button#OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns null.
	 * @throws IllegalArgumentException if any element of buttons is null.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 6.0.0
	 */
	public static Button show(String message, String title, Button[] buttons, String[] btnLabels, String icon,
			Button focus, EventListener<ClickEvent> listener, Map<String, String> params) {
		final Map<String, Object> arg = new HashMap<String, Object>();
		final Desktop desktop = Executions.getCurrent().getDesktop();
		arg.put("message", message);
		arg.put("title", title != null ? title : desktop.getWebApp().getAppName());
		arg.put("icon", icon);

		if (buttons == null)
			buttons = DEFAULT_BUTTONS;

		int btnmask = 0;
		for (int j = 0; j < buttons.length; ++j) {
			if (buttons[j] == null)
				throw new IllegalArgumentException("The " + j + "-th button is null");

			//Backward compatible to ZK 5: put buttons and id to arg
			btnmask += buttons[j].id;
			arg.put(buttons[j].stringId, buttons[j].id);
		}
		arg.put("buttons", btnmask);

		if (params != null)
			arg.putAll(params);

		final MessageboxDlg dlg = (MessageboxDlg) Executions.createComponents(_templ, desktop.getFirstPage(), null, arg)[0];
		dlg.setEventListener(listener);
		dlg.setButtons(buttons, btnLabels);
		if (focus != null)
			dlg.setFocus(focus);

		if (dlg.getDesktop().getWebApp().getConfiguration().isEventThreadEnabled()) {
			try {
				dlg.doModal();
			} catch (Throwable ex) {
				try {
					dlg.detach();
				} catch (Throwable ex2) {
					log.warn("Failed to detach when recovering from an error", ex2);
				}
				throw UiException.Aide.wrap(ex);
			}
			return dlg.getResult();
		} else {
			dlg.doHighlighted();
			return Button.OK;
		}
	}

	/** Shows a message box and returns what button is pressed.
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param title the title. If null, {@link WebApp#getAppName} is used.
	 * @param buttons the buttons to show, displayed in the order of the array.
	 * If null, only {@link Button#OK} is shown.
	 * @param btnLabels the label of each button in the buttons argument, by the same
	 * index. If null, or shorter than buttons, the default label is used for the
	 * buttons without one.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus the button to focus. If null, no button is focused explicitly.
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled (system default), this method
	 * returns {@link Button#OK} right after the dialog is shown. To know which
	 * button is pressed, you have to pass an event listener. Then, when the user
	 * clicks a button, the event listener is invoked with an instance of
	 * {@link ClickEvent}. You can identify which button is clicked
	 * by examining {@link ClickEvent#getButton} or {@link ClickEvent#getName}.
	 * If the close button is clicked, the onClose event is sent and
	 * {@link ClickEvent#getButton} returns null. The dialog is closed after the
	 * listener returns, unless the listener stops the propagation of the event.
	 * @return the button being pressed.
	 * If the event processing thread is disabled (system default), it always
	 * returns {@link Button#OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns null.
	 * @throws IllegalArgumentException if any element of buttons is null.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 6.0.0
	 */
	public static Button show(String message, String title, Button[] buttons, String[] btnLabels, String icon,
			Button focus, EventListener<ClickEvent> listener) {
		return show(message, title, buttons, btnLabels, icon, focus, listener, null);
	}

	/** Shows a message box and returns what button is pressed.
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param title the title. If null, {@link WebApp#getAppName} is used.
	 * @param buttons the buttons to show, displayed in the order of the array.
	 * If null, only {@link Button#OK} is shown.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus the button to focus. If null, no button is focused explicitly.
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled (system default), this method
	 * returns {@link Button#OK} right after the dialog is shown. To know which
	 * button is pressed, you have to pass an event listener. Then, when the user
	 * clicks a button, the event listener is invoked with an instance of
	 * {@link ClickEvent}. You can identify which button is clicked
	 * by examining {@link ClickEvent#getButton} or {@link ClickEvent#getName}.
	 * If the close button is clicked, the onClose event is sent and
	 * {@link ClickEvent#getButton} returns null. The dialog is closed after the
	 * listener returns, unless the listener stops the propagation of the event.
	 * @return the button being pressed.
	 * If the event processing thread is disabled (system default), it always
	 * returns {@link Button#OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns null.
	 * @throws IllegalArgumentException if any element of buttons is null.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 6.0.0
	 */
	public static Button show(String message, String title, Button[] buttons, String icon, Button focus,
			EventListener<ClickEvent> listener) {
		return show(message, title, buttons, null, icon, focus, listener, null);
	}

	/** Shows a message box and returns what button is pressed.
	 * A shortcut to show(message, title, buttons, null, icon, null, listener, null).
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param title the title. If null, {@link WebApp#getAppName} is used.
	 * @param buttons the buttons to show, displayed in the order of the array.
	 * If null, only {@link Button#OK} is shown.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled (system default), this method
	 * returns {@link Button#OK} right after the dialog is shown. To know which
	 * button is pressed, you have to pass an event listener. Then, when the user
	 * clicks a button, the event listener is invoked with an instance of
	 * {@link ClickEvent}. You can identify which button is clicked
	 * by examining {@link ClickEvent#getButton} or {@link ClickEvent#getName}.
	 * If the close button is clicked, the onClose event is sent and
	 * {@link ClickEvent#getButton} returns null. The dialog is closed after the
	 * listener returns, unless the listener stops the propagation of the event.
	 * @return the button being pressed.
	 * If the event processing thread is disabled (system default), it always
	 * returns {@link Button#OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns null.
	 * @throws IllegalArgumentException if any element of buttons is null.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 6.0.0
	 */
	public static Button show(String message, String title, Button[] buttons, String icon,
			EventListener<ClickEvent> listener) {
		return show(message, title, buttons, null, icon, null, listener, null);
	}

	/** Shows a message box and returns what button is pressed.
	 * A shortcut to show(message, null, buttons, null, INFORMATION, null,
	 * listener, null).
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param buttons the buttons to show, displayed in the order of the array.
	 * If null, only {@link Button#OK} is shown.
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled (system default), this method
	 * returns {@link Button#OK} right after the dialog is shown. To know which
	 * button is pressed, you have to pass an event listener. Then, when the user
	 * clicks a button, the event listener is invoked with an instance of
	 * {@link ClickEvent}. You can identify which button is clicked
	 * by examining {@link ClickEvent#getButton} or {@link ClickEvent#getName}.
	 * If the close button is clicked, the onClose event is sent and
	 * {@link ClickEvent#getButton} returns null. The dialog is closed after the
	 * listener returns, unless the listener stops the propagation of the event.
	 * @return the button being pressed.
	 * If the event processing thread is disabled (system default), it always
	 * returns {@link Button#OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns null.
	 * @throws IllegalArgumentException if any element of buttons is null.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 6.0.0
	 */
	public static Button show(String message, Button[] buttons, EventListener<ClickEvent> listener) {
		return show(message, null, buttons, null, INFORMATION, null, listener, null);
	}

	/** Shows a message box and returns what button is pressed.
	 * A shortcut to show(message, title, buttons, icon, 0, null).
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param title the title. If null, {@link WebApp#getAppName} is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 */
	public static int show(String message, String title, int buttons, String icon) {
		return show(message, title, buttons, icon, 0, null);
	}

	/** Shows a message box and returns what button is pressed.
	 * A shortcut to show(message, title, buttons, icon, 0, listener).
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param title the title. If null, {@link WebApp#getAppName} is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled, this method returns
	 * {@link #OK} right after the dialog is shown. To know which button is
	 * pressed, you have to pass an event listener. Then, when the user clicks a
	 * button, the event listener is invoked. You can identify which button is
	 * clicked by examining the event name ({@link org.zkoss.zk.ui.event.Event#getName})
	 * as shown in the following table. Alternatively, you can examine the value
	 * of {@link org.zkoss.zk.ui.event.Event#getData}, which must be an
	 * integer representing the button, such as {@link #OK}, {@link #YES}
	 * and so on, or -1 for the close button.
	 * <table border="1">
	 * <caption>Buttons and their event names</caption>
	 * <tr><td>Button</td><td>Event Name</td></tr>
	 * <tr><td>OK</td><td>onOK ({@link #ON_OK})</td></tr>
	 * <tr><td>Cancel</td><td>onCancel ({@link #ON_CANCEL})</td></tr>
	 * <tr><td>Yes</td><td>onYes ({@link #ON_YES})</td></tr>
	 * <tr><td>No</td><td>onNo ({@link #ON_NO})</td></tr>
	 * <tr><td>Retry</td><td>onRetry ({@link #ON_RETRY})</td></tr>
	 * <tr><td>Abort</td><td>onAbort ({@link #ON_ABORT})</td></tr>
	 * <tr><td>Ignore</td><td>onIgnore ({@link #ON_IGNORE})</td></tr>
	 * <tr><td>The close button on the right-top corner (x)</td><td>onClose</td></tr>
	 * </table>
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.4
	 */
	public static int show(String message, String title, int buttons, String icon, EventListener<Event> listener) {
		return show(message, title, buttons, icon, 0, listener);
	}

	/** Shows a message box and returns what button is pressed.
	 * A shortcut to show(message, title, buttons, icon, focus, null).
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param title the title. If null, {@link WebApp#getAppName} is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus one of button to have to focus. If 0, no button is focused
	 * explicitly. One of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}.
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.0
	 */
	public static int show(String message, String title, int buttons, String icon, int focus) {
		return show(message, title, buttons, icon, focus, null);
	}

	/** Shows a message box and returns what button is pressed.
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @param title the title. If null, {@link WebApp#getAppName} is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus one of button to have to focus. If 0, no button is focused
	 * explicitly. One of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}.
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled, this method returns
	 * {@link #OK} right after the dialog is shown. To know which button is
	 * pressed, you have to pass an event listener. Then, when the user clicks a
	 * button, the event listener is invoked. You can identify which button is
	 * clicked by examining the event name ({@link org.zkoss.zk.ui.event.Event#getName})
	 * as shown in the following table. Alternatively, you can examine the value
	 * of {@link org.zkoss.zk.ui.event.Event#getData}, which must be an
	 * integer representing the button, such as {@link #OK}, {@link #YES}
	 * and so on, or -1 for the close button.
	 * <table border="1">
	 * <caption>Buttons and their event names</caption>
	 * <tr><td>Button</td><td>Event Name</td></tr>
	 * <tr><td>OK</td><td>onOK ({@link #ON_OK})</td></tr>
	 * <tr><td>Cancel</td><td>onCancel ({@link #ON_CANCEL})</td></tr>
	 * <tr><td>Yes</td><td>onYes ({@link #ON_YES})</td></tr>
	 * <tr><td>No</td><td>onNo ({@link #ON_NO})</td></tr>
	 * <tr><td>Retry</td><td>onRetry ({@link #ON_RETRY})</td></tr>
	 * <tr><td>Abort</td><td>onAbort ({@link #ON_ABORT})</td></tr>
	 * <tr><td>Ignore</td><td>onIgnore ({@link #ON_IGNORE})</td></tr>
	 * <tr><td>The close button on the right-top corner (x)</td><td>onClose</td></tr>
	 * </table>
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.4
	 */
	public static int show(String message, String title, int buttons, String icon, int focus,
			EventListener<Event> listener) {
		Button res = show(message, title, toButtonTypes(buttons), null, icon, focus != 0 ? toButtonType(focus) : null,
				toButtonListener(listener), null);
		return res != null ? res.id : 0; // B60-ZK-946: NPE
	}

	/** Shows a message box and returns what button is pressed.
	 * A shortcut to show(message, null, OK, INFORMATION).
	 *
	 * @param message the message to show. It is shown as plain text: markup is
	 * escaped and new lines are kept.
	 * @return the button being pressed, which is {@link #OK}.
	 * If the event processing thread is enabled and the dialog is closed with
	 * the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 */
	public static int show(String message) {
		return show(message, null, OK, INFORMATION, 0, null);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int, Object[])}.
	 * @param args the arguments to format the message.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 */
	public static int show(int messageCode, Object[] args, int titleCode, int buttons, String icon) {
		return show(messageCode, args, titleCode, buttons, icon, 0, null);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int, Object[])}.
	 * @param args the arguments to format the message.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus one of button to have to focus. If 0, no button is focused
	 * explicitly. One of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}.
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.0
	 */
	public static int show(int messageCode, Object[] args, int titleCode, int buttons, String icon, int focus) {
		return show(messageCode, args, titleCode, buttons, icon, focus, null);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int, Object[])}.
	 * @param args the arguments to format the message.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus one of button to have to focus. If 0, no button is focused
	 * explicitly. One of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}.
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled, this method returns
	 * {@link #OK} right after the dialog is shown. To know which button is
	 * pressed, you have to pass an event listener. Then, when the user clicks a
	 * button, the event listener is invoked. You can identify which button is
	 * clicked by examining the event name ({@link org.zkoss.zk.ui.event.Event#getName})
	 * as shown in the following table. Alternatively, you can examine the value
	 * of {@link org.zkoss.zk.ui.event.Event#getData}, which must be an
	 * integer representing the button, such as {@link #OK}, {@link #YES}
	 * and so on, or -1 for the close button.
	 * <table border="1">
	 * <caption>Buttons and their event names</caption>
	 * <tr><td>Button</td><td>Event Name</td></tr>
	 * <tr><td>OK</td><td>onOK ({@link #ON_OK})</td></tr>
	 * <tr><td>Cancel</td><td>onCancel ({@link #ON_CANCEL})</td></tr>
	 * <tr><td>Yes</td><td>onYes ({@link #ON_YES})</td></tr>
	 * <tr><td>No</td><td>onNo ({@link #ON_NO})</td></tr>
	 * <tr><td>Retry</td><td>onRetry ({@link #ON_RETRY})</td></tr>
	 * <tr><td>Abort</td><td>onAbort ({@link #ON_ABORT})</td></tr>
	 * <tr><td>Ignore</td><td>onIgnore ({@link #ON_IGNORE})</td></tr>
	 * <tr><td>The close button on the right-top corner (x)</td><td>onClose</td></tr>
	 * </table>
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.4
	 */
	public static int show(int messageCode, Object[] args, int titleCode, int buttons, String icon, int focus,
			EventListener<Event> listener) {
		return show(Messages.get(messageCode, args), titleCode > 0 ? Messages.get(titleCode) : null, buttons, icon,
				focus, listener);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int, Object)}.
	 * @param arg the argument to format the message.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 */
	public static int show(int messageCode, Object arg, int titleCode, int buttons, String icon) {
		return show(messageCode, arg, titleCode, buttons, icon, 0, null);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int, Object)}.
	 * @param arg the argument to format the message.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus one of button to have to focus. If 0, no button is focused
	 * explicitly. One of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}.
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.0
	 */
	public static int show(int messageCode, Object arg, int titleCode, int buttons, String icon, int focus) {
		return show(messageCode, arg, titleCode, buttons, icon, focus, null);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int, Object)}.
	 * @param arg the argument to format the message.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus one of button to have to focus. If 0, no button is focused
	 * explicitly. One of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}.
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled, this method returns
	 * {@link #OK} right after the dialog is shown. To know which button is
	 * pressed, you have to pass an event listener. Then, when the user clicks a
	 * button, the event listener is invoked. You can identify which button is
	 * clicked by examining the event name ({@link org.zkoss.zk.ui.event.Event#getName})
	 * as shown in the following table. Alternatively, you can examine the value
	 * of {@link org.zkoss.zk.ui.event.Event#getData}, which must be an
	 * integer representing the button, such as {@link #OK}, {@link #YES}
	 * and so on, or -1 for the close button.
	 * <table border="1">
	 * <caption>Buttons and their event names</caption>
	 * <tr><td>Button</td><td>Event Name</td></tr>
	 * <tr><td>OK</td><td>onOK ({@link #ON_OK})</td></tr>
	 * <tr><td>Cancel</td><td>onCancel ({@link #ON_CANCEL})</td></tr>
	 * <tr><td>Yes</td><td>onYes ({@link #ON_YES})</td></tr>
	 * <tr><td>No</td><td>onNo ({@link #ON_NO})</td></tr>
	 * <tr><td>Retry</td><td>onRetry ({@link #ON_RETRY})</td></tr>
	 * <tr><td>Abort</td><td>onAbort ({@link #ON_ABORT})</td></tr>
	 * <tr><td>Ignore</td><td>onIgnore ({@link #ON_IGNORE})</td></tr>
	 * <tr><td>The close button on the right-top corner (x)</td><td>onClose</td></tr>
	 * </table>
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.4
	 */
	public static int show(int messageCode, Object arg, int titleCode, int buttons, String icon, int focus,
			EventListener<Event> listener) {
		return show(Messages.get(messageCode, arg), titleCode > 0 ? Messages.get(titleCode) : null, buttons, icon,
				focus, listener);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int)}.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 */
	public static int show(int messageCode, int titleCode, int buttons, String icon) {
		return show(messageCode, titleCode, buttons, icon, 0);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int)}.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus one of button to have to focus. If 0, no button is focused
	 * explicitly. One of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}.
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.0
	 */
	public static int show(int messageCode, int titleCode, int buttons, String icon, int focus) {
		return show(messageCode, titleCode, buttons, icon, focus, null);
	}

	/** Shows a message box by specifying a message code, and returns what
	 * button is pressed.
	 *
	 * @param messageCode the message code, which is looked up with
	 * {@link Messages#get(int)}.
	 * @param titleCode the message code for the title. If non-positive,
	 * the default title ({@link WebApp#getAppName}) is used.
	 * @param buttons a combination of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}. If zero, no button is created.
	 * @param icon the style class name(s) of the icon: one of {@link #QUESTION},
	 * {@link #EXCLAMATION}, {@link #INFORMATION}, {@link #ERROR}, {@link #NONE},
	 * or your own style class name(s).
	 * @param focus one of button to have to focus. If 0, no button is focused
	 * explicitly. One of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}.
	 * @param listener the event listener which is invoked when a button
	 * is clicked. Ignored if null.
	 * It is useful if the event processing thread is disabled
	 * ({@link org.zkoss.zk.ui.util.Configuration#enableEventThread}).
	 * If the event processing thread is disabled, this method returns
	 * {@link #OK} right after the dialog is shown. To know which button is
	 * pressed, you have to pass an event listener. Then, when the user clicks a
	 * button, the event listener is invoked. You can identify which button is
	 * clicked by examining the event name ({@link org.zkoss.zk.ui.event.Event#getName})
	 * as shown in the following table. Alternatively, you can examine the value
	 * of {@link org.zkoss.zk.ui.event.Event#getData}, which must be an
	 * integer representing the button, such as {@link #OK}, {@link #YES}
	 * and so on, or -1 for the close button.
	 * <table border="1">
	 * <caption>Buttons and their event names</caption>
	 * <tr><td>Button</td><td>Event Name</td></tr>
	 * <tr><td>OK</td><td>onOK ({@link #ON_OK})</td></tr>
	 * <tr><td>Cancel</td><td>onCancel ({@link #ON_CANCEL})</td></tr>
	 * <tr><td>Yes</td><td>onYes ({@link #ON_YES})</td></tr>
	 * <tr><td>No</td><td>onNo ({@link #ON_NO})</td></tr>
	 * <tr><td>Retry</td><td>onRetry ({@link #ON_RETRY})</td></tr>
	 * <tr><td>Abort</td><td>onAbort ({@link #ON_ABORT})</td></tr>
	 * <tr><td>Ignore</td><td>onIgnore ({@link #ON_IGNORE})</td></tr>
	 * <tr><td>The close button on the right-top corner (x)</td><td>onClose</td></tr>
	 * </table>
	 * @return the button being pressed (one of {@link #OK}, {@link #CANCEL},
	 * {@link #YES}, {@link #NO}, {@link #ABORT}, {@link #RETRY},
	 * and {@link #IGNORE}).
	 * If the event processing thread is disabled, it always
	 * returns {@link #OK}. If it is enabled and the dialog is closed
	 * with the close button, it returns 0.
	 * @throws UiException if the dialog cannot be shown (the failure is wrapped
	 * when the event thread is enabled).
	 * @since 3.0.4
	 */
	public static int show(int messageCode, int titleCode, int buttons, String icon, int focus,
			EventListener<Event> listener) {
		return show(Messages.get(messageCode), titleCode > 0 ? Messages.get(titleCode) : null, buttons, icon, focus,
				listener);
	}

	private static Button toButtonType(int btn) {
		switch (btn) {
		case CANCEL:
			return Button.CANCEL;
		case YES:
			return Button.YES;
		case NO:
			return Button.NO;
		case ABORT:
			return Button.ABORT;
		case RETRY:
			return Button.RETRY;
		case IGNORE:
			return Button.IGNORE;
		default:
			return Button.OK;
		}
	}

	private static Button[] toButtonTypes(int buttons) {
		final List<Button> btntypes = new ArrayList<Button>();
		if ((buttons & OK) != 0)
			btntypes.add(toButtonType(OK));
		if ((buttons & CANCEL) != 0)
			btntypes.add(toButtonType(CANCEL));
		if ((buttons & YES) != 0)
			btntypes.add(toButtonType(YES));
		if ((buttons & NO) != 0)
			btntypes.add(toButtonType(NO));
		if ((buttons & RETRY) != 0)
			btntypes.add(toButtonType(RETRY));
		if ((buttons & ABORT) != 0)
			btntypes.add(toButtonType(ABORT));
		if ((buttons & IGNORE) != 0)
			btntypes.add(toButtonType(IGNORE));
		return btntypes.toArray(new Button[btntypes.size()]);
	}

	private static EventListener<ClickEvent> toButtonListener(EventListener<Event> listener) {
		return listener != null ? new ButtonListener(listener) : null;
	}

	/** Sets the template used to create the message dialog.
	 *
	 * <p>The template must follow the default template:
	 * ~./zul/html/messagebox.zul
	 *
	 * <p>In other words, just adjust the label and layout and don't
	 * change the component's ID.
	 * <p>Default: <code>~./zul/html/messagebox.zul</code>.
	 * @param uri the URI of the template.
	 * @throws IllegalArgumentException if uri is null or empty.
	 * @see #getTemplate
	 */
	public static void setTemplate(String uri) {
		if (uri == null || uri.length() == 0)
			throw new IllegalArgumentException("empty");
		_templ = uri;
	}

	/** Returns the template used to create the message dialog.
	 * @return the URI of the template.
	 * @see #setTemplate
	 */
	public static String getTemplate() {
		return _templ;
	}

	/** The button types.
	 * @since 6.0.0
	 */
	public static enum Button {
		/** A OK button. */
		OK(Messagebox.OK, ON_OK, MZul.OK, "OK"),
		/** A Cancel button. */
		CANCEL(Messagebox.CANCEL, ON_CANCEL, MZul.CANCEL, "CANCEL"),
		/** A Yes button. */
		YES(Messagebox.YES, ON_YES, MZul.YES, "YES"),
		/** A No button. */
		NO(Messagebox.NO, ON_NO, MZul.NO, "NO"),
		/** A Abort button. */
		ABORT(Messagebox.ABORT, ON_ABORT, MZul.ABORT, "ABORT"),
		/** A Retry button. */
		RETRY(Messagebox.RETRY, ON_RETRY, MZul.RETRY, "RETRY"),
		/** A IGNORE button. */
		IGNORE(Messagebox.IGNORE, ON_IGNORE, MZul.IGNORE, "IGNORE");

		/** The unique ID to represent this button type. */
		public final int id;
		/** The event name associated with this button type. */
		public final String event;
		/** The message ID used for loading the label.
		 * @see Messages
		 */
		public final int label;
		/** Used for backward compatibility to ZK 5. */
		private final String stringId;

		private Button(int id, String event, int label, String stringId) {
			this.id = id;
			this.event = event;
			this.label = label;
			this.stringId = stringId;
		}
	}

	/** The event that will be received by the listener when the user clicks a button.
	 * @since 6.0.0
	 */
	public static class ClickEvent extends Event {
		/** Constructs the event.
		 * @param name the event name, such as {@link Messagebox#ON_YES}.
		 * @param target the component that receives the event.
		 * @param button the button being clicked, or null for the close button.
		 */
		public ClickEvent(String name, Component target, Button button) {
			super(name, target, button);
		}

		/** Returns the button being clicked. If the close button on the
		 * title is clicked, this method returns null (and {@link #getName} returns
		 * onClose).
		 * @return the button being clicked, or null for the close button.
		 */
		public Button getButton() {
			return (Button) getData();
		}
	}

	private static class ButtonListener implements SerializableEventListener<ClickEvent> {
		private final EventListener<Event> _listener;

		private ButtonListener(EventListener<Event> listener) {
			_listener = listener;
		}

		public void onEvent(ClickEvent event) throws Exception {
			final Button btn = event.getButton();
			_listener.onEvent(new Event(event.getName(), event.getTarget(), btn != null ? btn.id : -1));
		}

		public String toString() {
			return _listener.toString();
		}
	}
}
