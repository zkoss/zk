/* ParseException.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:19:39 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.select.impl;

import org.zkoss.zk.ui.UiException;

/**
 * Exception thrown for illegal selector string.
 * @since 6.0.0
 * @author simonpai
 */
public class ParseException extends UiException {

	private static final long serialVersionUID = -3279019270343851540L;

	public ParseException(int step, Object state, Character input) {
		super("Illegal selector syntax: unexpected character '" + input + "' at index " + (step - 1));
	}

	public ParseException(String message) {
		super(message);
	}

}
