/* MessageboxDlg.java

	Purpose:
		
	Description:
		
	History:
		Wed Aug 17 16:42:20     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import java.util.Locale;

import org.zkoss.mesg.Messages;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.Messagebox.ClickEvent;
import org.zkoss.zul.Window;

/**
 * The window that {@link Messagebox#show} creates from its template to show a
 * message box: modal if the event processing thread is enabled, otherwise
 * highlighted. It creates the buttons, ends with the button the user
 * clicks ({@link #getResult}) and notifies the listener given to
 * {@link Messagebox#show} with a {@link ClickEvent}. It is used only by
 * component developers.
 *
 * @author tomyeh
 */
public class MessageboxDlg extends Window {
	/** What buttons are allowed. */
	private Messagebox.Button[] _buttons;
	/** Which button is pressed. */
	private Messagebox.Button _result;
	private EventListener<ClickEvent> _listener;

	/** Handles the Enter key: ends this dialog with OK, YES or RETRY, the first of them
	 * that this dialog has.
	 * @throws Exception if the listener throws one
	 */
	public void onOK() throws Exception {
		if (contains(Messagebox.Button.OK))
			endModal(Messagebox.Button.OK);
		else if (contains(Messagebox.Button.YES))
			endModal(Messagebox.Button.YES);
		else if (contains(Messagebox.Button.RETRY))
			endModal(Messagebox.Button.RETRY);
	}

	/** Handles the Esc key: ends this dialog with OK if it is the only button, or
	 * else with CANCEL, NO or ABORT, the first of them that this dialog has.
	 * @throws Exception if the listener throws one
	 */
	public void onCancel() throws Exception {
		if (_buttons.length == 1 && _buttons[0] == Messagebox.Button.OK)
			endModal(Messagebox.Button.OK);
		else if (contains(Messagebox.Button.CANCEL))
			endModal(Messagebox.Button.CANCEL);
		else if (contains(Messagebox.Button.NO))
			endModal(Messagebox.Button.NO);
		else if (contains(Messagebox.Button.ABORT))
			endModal(Messagebox.Button.ABORT);
	}

	private boolean contains(Messagebox.Button button) {
		for (int j = 0; j < _buttons.length; ++j)
			if (_buttons[j] == button)
				return true;
		return false;
	}

	/** Sets the buttons of this dialog, and creates them in the fellow {@code buttons}
	 * unless it already has children.
	 * Each button created here carries the template's {@code button.sclass} plus
	 * {@code z-messagebox-button-<kind>}, the lower-cased {@link Messagebox.Button} name,
	 * e.g. {@code z-messagebox-button-cancel} (since 11.0.0).
	 * @param buttons the buttons, in display order
	 * @param btnLabels the label of each button, or null to use the default labels;
	 * a missing or null label also uses the default
	 */
	public void setButtons(Messagebox.Button[] buttons, String[] btnLabels) {
		_buttons = buttons;

		final Component parent = getFellowIfAny("buttons");
		if (parent != null && parent.getFirstChild() == null) {
			//Backward compatible to ZK 5
			//We check if any child since user's old template might create them
			final String sclass = (String) parent.getAttribute("button.sclass");
			for (int j = 0; j < _buttons.length; ++j) {
				final Button mbtn = new Button();
				mbtn.setButton(_buttons[j], btnLabels != null && j < btnLabels.length ? btnLabels[j] : null);
				mbtn.setSclass(sclass);
				mbtn.addSclass("z-messagebox-button-" + _buttons[j].name().toLowerCase(Locale.ROOT));
				mbtn.setAutodisable("self");
				parent.appendChild(mbtn);
			}
		}
	}

	/** Sets the listener notified when a button is clicked or this dialog is closed.
	 * @param listener the event listener, or null for none
	 * @since 3.0.4
	 */
	public void setEventListener(EventListener<ClickEvent> listener) {
		_listener = listener;
	}

	/** Moves the focus to the given button.
	 * @param button the button to gain the focus; null does nothing
	 * @since 3.0.0
	 */
	public void setFocus(Messagebox.Button button) {
		if (button != null) {
			final Button btn = (Button) getFellowIfAny("btn" + button.id);
			if (btn != null)
				btn.focus();
		}
	}

	/** Ends this dialog with the given button. Internal use only.
	 * <p>It sets {@link #getResult} and notifies the listener with a {@link ClickEvent};
	 * unless the listener stops the event's propagation, the dialog is detached.
	 * @param button the button that ends the dialog
	 * @throws Exception if the listener throws one
	 */
	public void endModal(Messagebox.Button button) throws Exception {
		_result = button;
		if (_listener != null) {
			final ClickEvent evt = new ClickEvent(button.event, this, button);
			_listener.onEvent(evt);
			if (!evt.isPropagatable())
				return;
		}
		detach();
	}

	/** Returns the button that ended this dialog.
	 * @return the button, or null if no button has ended it
	 */
	public Messagebox.Button getResult() {
		return _result;
	}

	/** Notifies the listener with a {@link ClickEvent} that has no button, and closes
	 * this dialog unless the listener stops the event's propagation.
	 * @throws UiException if the listener throws an exception
	 */
	public void onClose() {
		if (_listener != null) {
			final ClickEvent evt = new ClickEvent(Events.ON_CLOSE, this, null);
			try {
				_listener.onEvent(evt);
				if (!evt.isPropagatable())
					return;
			} catch (Exception ex) {
				throw UiException.Aide.wrap(ex);
			}
		}
		super.onClose();
	}

	/**
	 * A button of the message box; a click on it ends the dialog with its
	 * {@link Messagebox.Button}.
	 * @since 3.0.4
	 */
	public static class Button extends org.zkoss.zul.Button {
		private Messagebox.Button _button;

		/** Sets the kind of this button and its label. It also sets the ID to
		 * {@code btn} followed by the button's ID.
		 * @param button the kind of button
		 * @param label the label, or null to use the default label of the button
		 */
		public void setButton(Messagebox.Button button, String label) {
			_button = button;
			setLabel(label != null ? label : Messages.get(_button.label));
			setId("btn" + _button.id);
			if (label != null && label.length() > 7) //dirty trick (since there is a default width)
				setWidth("auto");
		}

		/** Sets the kind of this button, with its default label.
		 * @param button the kind of button
		 */
		public void setButton(Messagebox.Button button) {
			setButton(button, null);
		}

		/**
		 * Ends the message box with the kind of this button.
		 * @throws Exception if the listener throws one
		 */
		public void onClick() throws Exception {
			((MessageboxDlg) getSpaceOwner()).endModal(_button);
		}

		protected String getDefaultMold(Class klass) {
			return super.getDefaultMold(org.zkoss.zul.Button.class);
		}
	}
}
