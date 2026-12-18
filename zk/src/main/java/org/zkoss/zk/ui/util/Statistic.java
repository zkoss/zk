/* Statistic.java

	Purpose:
		
	Description:
		
	History:
		Tue Mar 14 23:32:51     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.util;

import java.util.List;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Session;

/**
 * An implementation of {@link Monitor} to accumulate statistic data
 * in memory.
 *
 * <p>It has no effect until you specify it as a listener in WEB-INF/zk.xml.
 * The counters are not persisted; they start from zero when this object is created.
 *
 * @author tomyeh
 */
public class Statistic implements Monitor {
	private final long _startTime;
	private int _nsess, _actsess, _ndt, _actdt, _nupd, _actupd;

	/** Constructs a statistic whose start time is now. */
	public Statistic() {
		_startTime = System.currentTimeMillis();
	}

	/** Returns when the server (actually, this monitor) started.
	 * @return the time in milliseconds since midnight January 1, 1970 (UTC)
	 */
	public long getStartTime() {
		return _startTime;
	}

	/** Returns the total number of sessions that have been created
	 * since the server started.
	 * @return the total number of sessions created
	 */
	public int getTotalSessionCount() {
		return _nsess;
	}

	/** Returns the number of active sessions.
	 * @return the number of sessions created and not yet destroyed
	 */
	public int getActiveSessionCount() {
		return _actsess;
	}

	/** Returns the average number of sessions being created in an hour.
	 * If less than an hour has elapsed since the start, it is counted as one hour.
	 * @return the number of sessions created divided by the elapsed hours
	 */
	public double getAverageSessionCount() {
		return _nsess / Math.max(getEscapedHours(), 1.0); // ZK-5606: when it's less than an hour, treat it as 1 hour
	}

	/** Returns the total number of desktops that have been created
	 * since the server started.
	 * @return the total number of desktops created
	 */
	public int getTotalDesktopCount() {
		return _ndt;
	}

	/** Returns the number of active desktops.
	 * @return the number of desktops created and not yet destroyed
	 */
	public int getActiveDesktopCount() {
		return _actdt;
	}

	/** Returns the average number of desktops being created in an hour.
	 * @return the number of desktops created divided by the elapsed hours
	 */
	public double getAverageDesktopCount() {
		return _ndt / getEscapedHours();
	}

	/** Returns the total number of asynchronous updates that have been received
	 * since the server started.
	 * @return the total number of updates received
	 */
	public int getTotalUpdateCount() {
		return _nupd;
	}

	/** Returns the number of active asynchronous updates.
	 * @return the number of updates being processed
	 */
	public int getActiveUpdateCount() {
		return _actupd;
	}

	/** Returns the average number of asynchronous updates being created
	 * in an hour.
	 * @return the number of updates received divided by the elapsed hours
	 */
	public double getAverageUpdateCount() {
		return _nupd / getEscapedHours();
	}

	private double getEscapedHours() {
		long v = System.currentTimeMillis() - _startTime;
		return ((double) v) / 3600000;
	}

	public synchronized void sessionCreated(Session sess) {
		++_nsess;
		++_actsess;
	}

	public synchronized void sessionDestroyed(Session sess) {
		--_actsess;
	}

	public synchronized void desktopCreated(Desktop desktop) {
		++_ndt;
		++_actdt;
	}

	public synchronized void desktopDestroyed(Desktop desktop) {
		--_actdt;
	}

	public synchronized void beforeUpdate(Desktop desktop, List<AuRequest> requests) {
		++_nupd;
		++_actupd;
	}

	public synchronized void afterUpdate(Desktop desktop) {
		--_actupd;
	}
}
