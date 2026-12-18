/* PotentialDeadLockException.java

	Purpose:
		
	Description:
		
	History:
		Fri Dec  5 10:53:52     2003, Created by tomyeh

Copyright (C) 2003 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.lang;

/**
 * Denote a potential dead lock might occur.
 * It is thrown if a thread waits too long for a load-on-demand lock
 * ({@link org.zkoss.util.WaitLock}), e.g., when a resource or richlet
 * is being loaded by another thread, or if the thread that created the lock
 * waits for the lock itself, i.e., it waits for itself to complete.
 *
 * @author tomyeh
 */
public class PotentialDeadLockException extends OperationException {
	/** Constructs the exception with a message and a cause.
	 * @param msg the detail message
	 * @param cause the chained throwable object
	 */
	public PotentialDeadLockException(String msg, Throwable cause) {
		super(msg, cause);
	}
	/** Constructs the exception with a message.
	 * @param s the detail message
	 */
	public PotentialDeadLockException(String s) {
		super(s);
	}
	/** Constructs the exception with a cause.
	 * @param cause the chained throwable object
	 */
	public PotentialDeadLockException(Throwable cause) {
		super(cause);
	}
	/** Constructs the exception without a message or cause. */
	public PotentialDeadLockException() {
	}

	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 * @param fmtArgs the format arguments
	 * @param cause the chained throwable object
	 */
	public PotentialDeadLockException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}
	/** Constructs the exception by use of an error code and one format argument.
	 * @param code the error code
	 * @param fmtArg the format argument
	 * @param cause the chained throwable object
	 */
	public PotentialDeadLockException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 * @param fmtArgs the format arguments
	 */
	public PotentialDeadLockException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}
	/** Constructs the exception by use of an error code and one format argument.
	 * @param code the error code
	 * @param fmtArg the format argument
	 */
	public PotentialDeadLockException(int code, Object fmtArg) {
		super(code, fmtArg);
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 * @param cause the chained throwable object
	 */
	public PotentialDeadLockException(int code, Throwable cause) {
		super(code, cause);
	}
	/** Constructs the exception by use of an error code.
	 * @param code the error code
	 */
	public PotentialDeadLockException(int code) {
		super(code);
	}
}
