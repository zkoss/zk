/* RequestOutOfSequenceException.java

	Purpose:
		
	Description:
		
	History:
		Sat Jul 24 13:59:15 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zk.au;

import org.zkoss.zk.ui.UiException;

/**
 * Indicates a request is out-of-sequence, and the request shall be ignored.
 * The update servlet answers it with the <code>ZK-Error</code> header of
 * {@link AuResponse#SC_OUT_OF_SEQUENCE}.
 *
 * @author tomyeh
 * @since 5.0.4
 */
public class RequestOutOfSequenceException extends UiException {
	private final String _reqId;
	private final String _oldReqId;

	/** Constructs the exception.
	 * @param reqId the sequence ID of the new request
	 * @param oldReqId the sequence ID of the request being processed
	 */
	public RequestOutOfSequenceException(String reqId, String oldReqId) {
		super("Request " + reqId + " out-of-sequence when processing " + oldReqId);
		_reqId = reqId;
		_oldReqId = oldReqId;
	}

	/** Returns the sequence ID of the new request.
	 * @return the sequence ID of the new request
	 */
	public String getRequestId() {
		return _reqId;
	}

	/** Returns the sequence ID of the request being processed.
	 * @return the sequence ID of the request being processed
	 */
	public String getProcessingId() {
		return _oldReqId;
	}
}
