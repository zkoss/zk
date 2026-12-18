/* Text.java


Purpose: 
Description: 
History:
C2001/10/22 20:48:21, reate, Tom M. Yeh

Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.idom;

import org.zkoss.idom.impl.AbstractTextual;

/**
 * The iDOM Text.
 *
 * @author tomyeh
 * @see CData
 */
public class Text extends AbstractTextual implements org.w3c.dom.Text {
	/** Constructor.
	 *
	 * @param text the text; null is considered as empty
	 * @exception DOMException if the text contains a character that is not
	 * allowed in XML
	 */
	public Text(String text) {
		super(text);
	}
	/** Constructor that creates a text item with empty text.
	 */
	public Text() {
	}

	/**
	 * Always returns true to denote it allows to be coalesced
	 * with its siblings with the same type (class).
	 */
	public final boolean isCoalesceable() {
		return true;
	}

	public final String getName() {
		return "#text";
	}

	public final short getNodeType() {
		return TEXT_NODE;
	}
}
