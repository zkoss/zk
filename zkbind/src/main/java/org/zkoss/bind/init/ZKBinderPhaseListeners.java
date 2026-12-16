/** ZKBinderPhaseListeners.java.

	Purpose:

	Description:

	History:
		4:33:43 PM Feb 3, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.init;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.bind.PhaseListener;
import org.zkoss.zk.ui.util.AggregationListener;

/**
 * Collects the {@link PhaseListener} classes registered as listeners in {@code zk.xml} (or a
 * {@code metainfo/zk/config.xml}) as system phase listeners. One instance of each class is
 * created and shared by all binders of the application, and every binder notifies them, in
 * registration order, before the phase listeners added to it.
 * @author jumperchen
 * @since 8.0.0
 * @see PhaseListener
 */
public class ZKBinderPhaseListeners implements AggregationListener {
	private static final Logger _log = LoggerFactory.getLogger(ZKBinderPhaseListeners.class);
	private static Map<String, PhaseListener> _listeners = new LinkedHashMap<String, PhaseListener>();

	/**
	 * Creates and registers one instance of the given class if it implements
	 * {@link PhaseListener}; a class already registered is skipped.
	 * @param klass the listener class
	 * @return {@code true} if the class is a {@link PhaseListener}
	 */
	public boolean isHandled(Class<?> klass) {
		if (PhaseListener.class.isAssignableFrom(klass)) {
			try {
				synchronized (_listeners) {
					if (!_listeners.containsKey(klass.getName())) {
						_listeners.put(klass.getName(), (PhaseListener) klass.newInstance());
					}
				}
			} catch (Exception e) {
				_log.error("Error when initial phase listener:" + klass, e);
			}
			return true;
		}
		return false;
	}

	/**
	 * Returns the system phase listeners, in registration order.
	 * @return a copy of the list of system phase listeners
	 */
	public static List<PhaseListener> getSystemPhaseListeners() {
		Collection<PhaseListener> values;
		synchronized (_listeners) {
			values = _listeners.values();
		}
		return new LinkedList<PhaseListener>(values);
	}
}
