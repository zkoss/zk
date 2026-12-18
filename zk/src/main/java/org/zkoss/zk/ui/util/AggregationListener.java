/** AggregationListener.java.

	Purpose:
		
	Description:
		
	History:
		4:11:31 PM Feb 3, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.util;

/**
 * A listener to gather some non-predefined listeners.
 *
 * <p>It is registered as a listener class in zk.xml (or
 * {@link Configuration#addListener}). When a later listener class implements
 * none of the predefined listener interfaces,
 * {@link Configuration#addListener} asks each registered aggregation listener
 * whether it handles the class. The class is accepted if one of them returns
 * true; otherwise {@code UiException} is thrown.
 * The aggregation listener is instantiated once when it is registered and
 * shared in the whole application, so it has to be thread-safe.
 *
 * @author jumperchen
 * @since 8.0.0
 */
public interface AggregationListener {

	/**
	 * Returns whether the given listener class is handled by this listener.
	 *
	 * @param klass the listener class being registered
	 * @return true if this listener handles the class, so that it is accepted
	 */
	public boolean isHandled(Class<?> klass);
}
