/* DefinitionNotFoundException.java

	Purpose:
		
	Description:
		
	History:
		Sun Jun  5 12:05:40     2005, Created by tomyeh

Copyright (C) 2004 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.metainfo;

import org.zkoss.zk.ui.UiException;

/**
 * Thrown when a definition cannot be found, such as a language definition,
 * a component definition or a widget definition
 * (see {@link LanguageDefinition#getComponentDefinition}).
 *
 * @author tomyeh
 */
public class DefinitionNotFoundException extends UiException {
	/** Constructs an exception with a message and a cause.
	 *
	 * @param msg the detail message
	 * @param cause the cause, or null if unknown
	 */
	public DefinitionNotFoundException(String msg, Throwable cause) {
		super(msg, cause);
	}

	/** Constructs an exception with a message.
	 *
	 * @param s the detail message
	 */
	public DefinitionNotFoundException(String s) {
		super(s);
	}

	/** Constructs an exception with a cause.
	 *
	 * @param cause the cause, or null if unknown
	 */
	public DefinitionNotFoundException(Throwable cause) {
		super(cause);
	}

	/** Constructs an exception without a message or a cause.
	 */
	public DefinitionNotFoundException() {
	}

	/** Constructs an exception with an error code, format arguments and a cause.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param fmtArgs the format arguments of the message
	 * @param cause the cause, or null if unknown
	 */
	public DefinitionNotFoundException(int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
	}

	/** Constructs an exception with an error code, a format argument and a cause.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param fmtArg the format argument of the message
	 * @param cause the cause, or null if unknown
	 */
	public DefinitionNotFoundException(int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
	}

	/** Constructs an exception with an error code and format arguments.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param fmtArgs the format arguments of the message
	 */
	public DefinitionNotFoundException(int code, Object[] fmtArgs) {
		super(code, fmtArgs);
	}

	/** Constructs an exception with an error code and a format argument.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param fmtArg the format argument of the message
	 */
	public DefinitionNotFoundException(int code, Object fmtArg) {
		super(code, fmtArg);
	}

	/** Constructs an exception with an error code and a cause.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 * @param cause the cause, or null if unknown
	 */
	public DefinitionNotFoundException(int code, Throwable cause) {
		super(code, cause);
	}

	/** Constructs an exception with an error code.
	 * The message is looked up by the error code.
	 *
	 * @param code the error code
	 */
	public DefinitionNotFoundException(int code) {
		super(code);
	}
}
