/* InterpreterNotFoundException.java

	Purpose:
		
	Description:
		
	History:
		Fri Feb  2 11:20:04     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.scripting;

import org.zkoss.zk.ui.UiException;

/**
 * Denotes that the interpreter of the requested scripting language is not found.
 *
 * @author tomyeh
 */
public class InterpreterNotFoundException extends UiException {
	private final String _lang;

	/** Constructs the exception with a detail message and a cause.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param msg the detail message
	 * @param cause the chained throwable
	 */
	public InterpreterNotFoundException(String lang, String msg, Throwable cause) {
		super(msg, cause);
		_lang = lang;
	}

	/** Constructs the exception with a detail message.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param s the detail message
	 */
	public InterpreterNotFoundException(String lang, String s) {
		super(s);
		_lang = lang;
	}

	/** Constructs the exception with a cause.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param cause the chained throwable
	 */
	public InterpreterNotFoundException(String lang, Throwable cause) {
		super(cause);
		_lang = lang;
	}

	/** Constructs the exception without a message.
	 *
	 * @param lang the name of the scripting language that is not found
	 */
	public InterpreterNotFoundException(String lang) {
		_lang = lang;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param fmtArgs the format arguments of the message
	 * @param cause the chained throwable
	 */
	public InterpreterNotFoundException(String lang, int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
		_lang = lang;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param fmtArg the format argument of the message
	 * @param cause the chained throwable
	 */
	public InterpreterNotFoundException(String lang, int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
		_lang = lang;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param fmtArgs the format arguments of the message
	 */
	public InterpreterNotFoundException(String lang, int code, Object[] fmtArgs) {
		super(code, fmtArgs);
		_lang = lang;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param fmtArg the format argument of the message
	 */
	public InterpreterNotFoundException(String lang, int code, Object fmtArg) {
		super(code, fmtArg);
		_lang = lang;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param cause the chained throwable
	 */
	public InterpreterNotFoundException(String lang, int code, Throwable cause) {
		super(code, cause);
		_lang = lang;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param lang the name of the scripting language that is not found
	 * @param code the error code, defined in one of the message properties files
	 */
	public InterpreterNotFoundException(String lang, int code) {
		super(code);
		_lang = lang;
	}

	/** Returns the language that is not found.
	 *
	 * @return the name of the scripting language that is not found
	 */
	public String getLanguage() {
		return _lang;
	}
}
