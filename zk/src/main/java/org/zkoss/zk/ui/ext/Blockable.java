/* Blockable.java

{{IS_NOTE
 Purpose:
  
 Description:
  
 History:
  Jul 14, 2011 12:28:40 PM , Created by simonpai
}}IS_NOTE

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.ui.ext;

import org.zkoss.zk.au.AuRequest;

/**
 * Implemented by the object returned by
 * {@link org.zkoss.zk.ui.sys.ComponentCtrl#getExtraCtrl} to specify when
 * to block an {@link org.zkoss.zk.au.AuRequest} from the client, for
 * security control.
 * It is consulted by an AU service that blocks requests to inaccessible
 * components (such as the one in ZK EE); ZK CE itself never calls it.
 * @author simonpai
 * @since 5.0.8
 */
public interface Blockable {

	/**
	 * Returns whether the request shall be blocked, i.e., not be processed
	 * further.
	 * @param request the request from the client, whose
	 * {@link org.zkoss.zk.au.AuRequest#getComponent} is the component that
	 * owns this object
	 * @return true if the request shall be blocked
	 */
	public boolean shallBlock(AuRequest request);

}
