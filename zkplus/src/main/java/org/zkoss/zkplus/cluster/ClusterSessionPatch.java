/* ClusterSessionPatch.java

	Purpose:
		
	Description:
		
	History:
		Jun 27, 2011 4:00:01 PM, Created by jimmy

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zkplus.cluster;

import java.util.List;

import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.impl.Attributes;
import org.zkoss.zk.ui.util.ExecutionCleanup;

/**
 * An execution cleanup listener that makes the server replicate the ZK session
 * after every execution, for a WebLogic cluster or a cloud environment such as
 * Google App Engine.
 *
 * <p>Such a server writes or synchronizes a session attribute only when it is
 * set again. At the end of each execution this listener sets the session
 * attribute holding the ZK session to its current value, so the changes made
 * during the execution are stored.
 *
 * <p>To use it, declare it in {@code WEB-INF/zk.xml}:
 * <pre>{@code
 * <listener>
 *     <listener-class>org.zkoss.zkplus.cluster.ClusterSessionPatch</listener-class>
 * </listener>
 * }</pre>
 * @author jimmy
 * @since 5.0.8
 *
 */
public class ClusterSessionPatch implements ExecutionCleanup {

	public void cleanup(Execution exec, Execution parent, List errs) throws Exception {
		Session sess = exec.getSession();
		//enforce GAE to write session
		//enforce Weblogic to sync session
		if (sess != null)
			sess.setAttribute(Attributes.ZK_SESSION, sess.getAttribute(Attributes.ZK_SESSION));
	}

}
