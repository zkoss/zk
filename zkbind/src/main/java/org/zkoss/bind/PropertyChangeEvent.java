/* PropertyChangeEvent.java

	Purpose:
		
	Description:
		
	History:
		2012/1/31 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;

/**
 * The event, named {@code onPropertyChange}, that notifies the binders listening to an event
 * queue that a property of a bean has changed, so they reload the bindings that depend on
 * it. {@link BindUtils#postNotifyChange(String, String, Object, String)} publishes it.
 * @author dennis
 * @since 6.0.1
 */
public class PropertyChangeEvent extends Event {
	private static final long serialVersionUID = 201109091736L;
	private final Object _base;
	private final String _prop;

	/**
	 * Creates the event.
	 * @param comp the target component, or {@code null}
	 * @param base the bean whose property has changed
	 * @param prop the name of the changed property
	 */
	public PropertyChangeEvent(Component comp, Object base, String prop) {
		super("onPropertyChange", comp);
		this._base = base;
		this._prop = prop;
	}

	/**
	 * Returns the bean whose property has changed.
	 * @return the bean
	 */
	public Object getBase() {
		return _base;
	}

	/**
	 * Returns the name of the changed property.
	 * @return the property name
	 */
	public String getProperty() {
		return _prop;
	}
}
