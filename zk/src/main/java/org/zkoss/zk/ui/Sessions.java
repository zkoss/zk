/* Sessions.java

	Purpose:
		
	Description:
		
	History:
		Mon May 30 21:33:01     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import org.zkoss.zk.ui.sys.SessionResolver;

/**
 * Utilities to access the {@link Session} of the current thread,
 * such as {@code Sessions.getCurrent().getAttribute("user")}.
 *
 * <p>The current session is available only in a thread serving a request,
 * such as an event listener; it is null in a working thread.
 *
 * @author tomyeh
 */
public class Sessions {
	/** Stores the session, or a resolver of it, for the current thread. */
	protected static final ThreadLocal<Object> _sess = new ThreadLocal<Object>();
	/** The number of alive sessions, maintained by
	 * {@link org.zkoss.zk.ui.sys.SessionsCtrl}. */
	protected static int _cnt;

	/** Constructs the utility class; it is meant to be called by a subclass. */
	protected Sessions() {
	}

	/** Returns the total number of alive sessions.
	 * @return the number of alive sessions
	 * @since 5.0.0
	 */
	public static final int getCount() {
		return _cnt;
	}

	/** Returns the session for the current thread, or null if not available.
	 * It is the same as {@code getCurrent(true)}.
	 * <p>Note: it returns null if it is called in a working thread.
	 * @return the session of the current thread, or null if not available
	 */
	public static final Session getCurrent() {
		return getCurrent(true);
	}

	/** Returns the session for the current thread, or null if not available.
	 *
	 * @param create whether to create a new session if not available.
	 * Notice that this method might return null if it is called in
	 * a working thread, even if create is true.
	 * @return the session of the current thread, or null if not available
	 * @since 5.0.0
	 */
	public static final Session getCurrent(boolean create) {
		final Object o = _sess.get();
		if (o instanceof SessionResolver) {
			Session sess = ((SessionResolver) o).getSession(create);
			if (sess != null)
				_sess.set(sess);
			return sess;
		}
		return (Session) o;
	}
}
