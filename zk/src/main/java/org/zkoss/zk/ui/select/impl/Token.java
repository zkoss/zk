/* Token.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:19:39 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.select.impl;

/**
 * The model of Selector token.
 * @since 6.0.0
 * @author simonpai
 */
public class Token {

	private int _begin;
	private int _end;
	private Type _type;

	public Token(Type group, int begin, int end) {
		_type = group;
		_begin = begin;
		_end = end;
	}

	public Type getType() {
		return _type;
	}

	public int getBeginIndex() {
		return _begin;
	}

	public int getEndIndex() {
		return _end;
	}

	public static enum Type {
		IDENTIFIER, UNIVERSAL,

		WHITESPACE, MINOR_WHITESPACE,

		SELECTOR_SEPARATOR, PARAM_SEPARATOR,

		CBN_CHILD, CBN_ADJACENT_SIBLING, CBN_GENERAL_SIBLING,

		NTN_ID, NTN_CLASS, NTN_PSDOCLS, NTN_PSDOELEM,

		OP_EQUAL, OP_BEGIN_WITH, OP_END_WITH, OP_CONTAIN,

		SINGLE_QUOTE, DOUBLE_QUOTE, OPEN_BRACKET, CLOSE_BRACKET, OPEN_PAREN, CLOSE_PAREN,

		UNKNOWN_CHAR;
	}

	public String source(String mother) {
		return mother.substring(_begin, _end);
	}

	public String toString() {
		return _type + " [" + _begin + ", " + _end + "]";
	}
}
