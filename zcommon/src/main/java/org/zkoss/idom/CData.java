/* CData.java


	Purpose: 
	Description: 
	History:
	2001/10/22 20:52:22, Create, Tom M. Yeh.

Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.idom;

import org.w3c.dom.CDATASection;

import org.zkoss.idom.impl.AbstractTextual;

/**
 * The iDOM CDATA.
 *
 * @author tomyeh
 * @see Text
 */
public class CData extends AbstractTextual implements CDATASection {
	/** Constructor.
	 *
	 * @param text the text; null is considered as empty
	 * @exception DOMException if the text contains <code>]]&gt;</code> or a
	 * character that is not allowed in XML
	 */
	public CData(String text) {
		super(text);
	}
	/** Constructor that creates a CDATA section with empty text.
	 */
	public CData() {
	}

	protected void checkText(String text) {
		Verifier.checkCData(text, getLocator());
	}

	public final String getName() {
		return "#cdata-section";
	}

	public final short getNodeType() {
		return CDATA_SECTION_NODE;
	}
}
