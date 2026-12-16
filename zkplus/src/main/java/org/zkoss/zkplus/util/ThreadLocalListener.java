/* ThreadLocalListener.java

	Purpose:

	Description:

	History:
		Sun Jun  10 23:48:51     2007, Created by henrichen

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zkplus.util;

import static org.zkoss.lang.Generics.cast;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.lang.SystemException;
import org.zkoss.util.CollectionsX;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventThreadCleanup;
import org.zkoss.zk.ui.event.EventThreadInit;
import org.zkoss.zk.ui.event.EventThreadResume;

/**
 * An event thread listener that copies the values of the configured
 * {@link ThreadLocal} variables between the servlet thread and the event
 * processing thread, so that code handling an event sees the same
 * thread-bound values as the servlet thread.
 *
 * <p>It has an effect only when the event processing thread is enabled
 * ({@code <disable-event-thread>false</disable-event-thread>} in
 * {@code <system-config>}, deprecated since 10.0.0); otherwise every
 * callback does nothing.
 *
 * <p>Declare it in {@code WEB-INF/zk.xml}:
 * <pre>{@code
 * <listener>
 *     <listener-class>org.zkoss.zkplus.util.ThreadLocalListener</listener-class>
 * </listener>
 * }</pre>
 * <p>Then specify the static ThreadLocal fields to copy in a preference
 * called {@code ThreadLocal}, also in {@code WEB-INF/zk.xml}: one entry per
 * class, separated by semicolons, each a fully qualified class name, an equal
 * sign and the field names separated by commas.
 * <pre>{@code
 * <preference>
 *     <name>ThreadLocal</name>
 *     <value>
 *         class1=field1,field2,...;
 *         class2=field1,field2,...
 *     </value>
 * </preference>
 * }</pre>
 * <p>For example, to copy Spring's thread-bound transaction resources:
 * <pre>{@code
 * <preference>
 *     <name>ThreadLocal</name>
 *     <value>
 *         org.springframework.transaction.support.TransactionSynchronizationManager=resources,synchronizations,currentTransactionName,currentTransactionReadOnly,actualTransactionActive;
 *         org.springframework.transaction.interceptor.TransactionAspectSupport=transactionInfoHolder
 *     </value>
 * </preference>
 * }</pre>
 * <p>For a Spring bean with {@code scope="session"}, add the following entry
 * to the same value, since Spring handles the bean's scope with these
 * ThreadLocal variables:
 * <pre>{@code
 * org.springframework.web.context.request.RequestContextHolder=requestAttributesHolder,inheritableRequestAttributesHolder
 * }</pre>
 * <p>Instead of the preference, you can specify the same value in the
 * library property called {@code zkplus.util.ThreadLocalListener.fieldsMap}.
 * The preference has the higher priority.
 *
 * @author henrichen
 * @since 2.4.1
 */
public class ThreadLocalListener implements EventThreadInit, EventThreadCleanup, EventThreadResume {
	private static final Logger log = LoggerFactory.getLogger(ThreadLocalListener.class);
	private Map<String, String[]> _fieldsMap; //(class name, String[] of fields)
	private Map<String, Object[]> _threadLocalsMap; //(class name, ThreadLocal_Contents[] for fields)
	private final boolean _enabled; //whether event thread enabled

	/** Constructs the listener; ZK calls it in an execution.
	 * The first instance of a web application parses the ThreadLocal fields
	 * from the preference or the library property and caches them as a
	 * web application attribute; later instances reuse that cache.
	 */
	public ThreadLocalListener() {
		final WebApp app = Executions.getCurrent().getDesktop().getWebApp();
		_fieldsMap = cast((Map) app.getAttribute("zkplus.util.ThreadLocalListener.fieldsMap"));
		_enabled = app.getConfiguration().isEventThreadEnabled();
		if (_fieldsMap == null) {
			_fieldsMap = new HashMap<String, String[]>(8);
			final String PREF = "zkplus.util.ThreadLocalListener.fieldsMap";
			app.setAttribute(PREF, _fieldsMap);
			String val = app.getConfiguration().getPreference("ThreadLocal", null);
			if (val == null)
				val = Library.getProperty(PREF);
			if (val != null) {
				final Collection klassSets = CollectionsX.parse(null, val, ';');
				for (Iterator its = klassSets.iterator(); its.hasNext();) {
					final String klassSetStr = (String) its.next();
					final Collection klassSet = CollectionsX.parse(null, klassSetStr, '=');
					final Iterator itz = klassSet.iterator();
					final String klass = (String) itz.next();
					final String fieldsStr = (String) itz.next();
					final Collection<String> fields = CollectionsX.parse(null, fieldsStr, ',');
					_fieldsMap.put(klass, fields.toArray(new String[fields.size()]));
				}
			}
		}
		_threadLocalsMap = new HashMap<String, Object[]>(_fieldsMap.size());
	}

	public void prepare(Component comp, Event evt) {
		if (_enabled) {
			getThreadLocals(); //get from servlet thread's ThreadLocal
		}
	}

	public boolean init(Component comp, Event evt) {
		if (_enabled) {
			setThreadLocals(); //copy to event thread's ThreadLocal
		}
		return true;
	}

	public void cleanup(Component comp, Event evt, List errs) {
		if (_enabled) {
			getThreadLocals(); //get from event thread's ThreadLocal
			//we don't handle the exception since the ZK engine will throw it again!
		}
	}

	public void complete(Component comp, Event evt) {
		if (_enabled) {
			setThreadLocals(); //copy to servlet thread's ThreadLocal
		}
	}

	public void beforeResume(Component comp, Event evt) {
		if (_enabled) {
			getThreadLocals(); //get from servlet thread's ThreadLocal
		}
	}

	public void afterResume(Component comp, Event evt) {
		if (_enabled) {
			setThreadLocals(); //copy to event thread's ThreadLocal
		}
	}

	public void abortResume(Component comp, Event evt) {
		//do nothing
	}

	private void getThreadLocals() {
		for (Entry<String, String[]> me : _fieldsMap.entrySet()) {
			final String clsName = me.getKey();
			try {
				final Class cls = Classes.forNameByThread(clsName);
				final String[] fields = me.getValue();
				final Object[] threadLocals = new Object[fields.length];
				_threadLocalsMap.put(clsName, threadLocals);
				for (int j = 0; j < threadLocals.length; ++j) {
					try {
						threadLocals[j] = getThreadLocal(cls, fields[j]).get();
					} catch (SystemException ex) {
						log.warn("Failed to get ThreadLocal: " + clsName + "." + fields[j], ex);
					}
				}
			} catch (ClassNotFoundException ex) {
				log.warn("Class not found: " + clsName, ex);
			}
		}
	}

	private void setThreadLocals() {
		for (Entry<String, Object[]> me : _threadLocalsMap.entrySet()) {
			final String clsName = me.getKey();
			try {
				final Class cls = Classes.forNameByThread(clsName);
				final Object[] threadLocals = me.getValue();
				final String[] fields = _fieldsMap.get(clsName);

				for (int j = 0; j < threadLocals.length; ++j) {
					getThreadLocal(cls, fields[j]).set(threadLocals[j]);
				}
			} catch (ClassNotFoundException ex) {
				log.warn("Class not found: " + clsName, ex);
			}
		}
		_threadLocalsMap.clear();
	}

	private ThreadLocal<Object> getThreadLocal(Class cls, String fldname) {
		return cast(ThreadLocals.getThreadLocal(cls, fldname));
	}
}
