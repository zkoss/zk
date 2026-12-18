/* Comment.java


	Purpose: 
	Description: 
	History:
	2001/10/22 20:55:39, Create, Tom M. Yeh.

Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.idom;

import org.zkoss.idom.impl.AbstractTextual;

/**
 * The iDOM Comment.
 *
 * @author tomyeh
 */
public class Comment extends AbstractTextual implements org.w3c.dom.Comment {
	/** Constructor.
	 *
	 * @param text the text; null is considered as empty
	 * @exception DOMException if the text contains <code>--</code> or a
	 * character that is not allowed in XML
	 */
	public Comment(String text) {
		super(text);
	}
	/** Constructor that creates a comment with empty text.
	 */
	public Comment() {
	}

	/**
	 * Returns false to denote it is not part of parent's text.
	 */
	public final boolean isPartOfParentText() {
		return false;
	}
	protected void checkText(String text) {
		Verifier.checkCommentData(text, getLocator());
	}

	public final String getName() {
		return "#comment";
	}

	public final short getNodeType() {
		return COMMENT_NODE;
	}
}
