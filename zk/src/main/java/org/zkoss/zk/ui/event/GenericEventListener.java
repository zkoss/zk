/* GenericEventListener.java

	Purpose:
		
	Description:
		
	History:
		Nov 21, 2007 6:10:38 PM , Created by robbiecheng

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.lang.reflect.Method;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.sys.ComponentsCtrl;

/**
 * An abstract event listener that dispatches each event to the onXxx method of
 * the same name, so you can write intuitive onXxx event handler methods
 * instead of testing the event name in {@link #onEvent}.
 * It also provides {@link #bindComponent}, which registers this listener to
 * a component for every onXxx method.
 *
 * <p>For example, once the listener below is bound to {@code main} (such as a
 * window), it calls its onOK or onCancel method whenever onOK or onCancel is
 * posted (or sent) to {@code main}:
 * <pre>{@code
 * public class MyEventListener extends GenericEventListener<Event> {
 *     public void onOK(Event evt) {
 *         //handle onOK
 *     }
 *     public void onCancel() {
 *         //handle onCancel
 *     }
 * }
 *
 * new MyEventListener().bindComponent(main);
 * }</pre>
 * An onXxx method takes either no argument or the event as its only argument.
 * {@link org.zkoss.zk.ui.util.GenericComposer} is based on this class.
 * @author robbiecheng
 * @since 3.0.1
 *
 */
public abstract class GenericEventListener<T extends Event> implements SerializableEventListener<T> {

	/** Processes the event by invoking the method of the controller
	 * ({@link #getController}) named after the event, such as onOK; if there is
	 * no such method, the event is ignored.
	 *
	 * <p>You rarely need to override this method.
	 * Rather, provide the corresponding onXxx method to handle the event.
	 *
	 * <p>Since 3.0.8, if the event passed to this listener is a {@link ForwardEvent}
	 * and the onXxx method declares a more specific event class than
	 * {@link Event} or {@link ForwardEvent} as its parameter, this
	 * method unwraps the forward event
	 * (see {@link org.zkoss.zk.ui.event.ForwardEvent#getOrigin()})
	 * and passes the original event to the onXxx method.
	 *
	 * @see org.zkoss.zk.ui.event.EventListener#onEvent(org.zkoss.zk.ui.event.Event)
	 */
	public void onEvent(Event evt) throws Exception {
		final Object controller = getController();
		final Method mtd = ComponentsCtrl.getEventMethod(controller.getClass(), evt.getName());
		if (mtd != null) {
			if (mtd.getParameterTypes().length == 0)
				mtd.invoke(controller);
			else if (evt instanceof ForwardEvent) {
				final Class paramcls = mtd.getParameterTypes()[0];
				if (ForwardEvent.class.isAssignableFrom(paramcls) || Event.class.equals(paramcls)) {
					mtd.invoke(controller, evt);
				} else {
					do {
						evt = ((ForwardEvent) evt).getOrigin();
					} while (evt instanceof ForwardEvent);
					mtd.invoke(controller, evt);
				}
			} else
				mtd.invoke(controller, evt);
		}
	}

	/**
	 * Registers this event listener to the specified target component.
	 *
	 * <p>Every public method of the controller ({@link #getController}) whose name
	 * is a valid event name ({@link Events#isValid}) is considered an event handler,
	 * and the corresponding event is listened to.
	 * For example, if the controller has a method named onOK,
	 * the onOK event is listened to, and the onOK method is called
	 * when the event is received.
	 *
	 * @param comp the target component to register this event listener.
	 */
	public void bindComponent(Component comp) {
		final Method[] metds = getController().getClass().getMethods();
		for (int i = 0; i < metds.length; i++) {
			final String evtnm = metds[i].getName();
			if (Events.isValid(evtnm))
				comp.addEventListener(evtnm, this);
		}
	}

	/**
	 * Removes this event listener from the specified target component;
	 * the counterpart of {@link #bindComponent(Component)}.
	 *
	 * @param comp the target component to remove this event listener.
	 * @since 3.6.3
	 */
	public void unbindComponent(Component comp) {
		final Method[] metds = getController().getClass().getMethods();
		for (int i = 0; i < metds.length; i++) {
			final String evtnm = metds[i].getName();
			if (Events.isValid(evtnm))
				comp.removeEventListener(evtnm, this);
		}
	}

	/**
	 * Returns the controller that implements the
	 * onXxx methods.
	 * <p>Default: this listener itself. Override it to dispatch the events
	 * to another object; you don't need to call this method directly.
	 * @return the object that implements the onXxx methods
	 * @since 3.0.8
	 */
	protected Object getController() {
		return this;
	}
}
