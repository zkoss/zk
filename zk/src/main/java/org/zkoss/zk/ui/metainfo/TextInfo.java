/* TextInfo.java

	Purpose:
		
	Description:
		
	History:
		Sat Sep  1 01:14:10     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.metainfo;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.xel.EvaluatorRef;
import org.zkoss.zk.xel.ExValue;

/**
 * Represents a text.
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class TextInfo extends LeafInfo {
	private final ExValue _text;

	/** Constructs a text info without a parent.
	 * The parent is assigned when it is appended to a {@link NodeInfo}.
	 *
	 * @param text the text. It might contain EL expressions. It can be null.
	 * @since 6.0.0
	 */
	public TextInfo(String text) {
		_text = text != null ? new ExValue(text, String.class) : null;
	}

	/** Constructs a text info and appends it to the parent.
	 *
	 * @param parent the parent node, or null if none
	 * @param text the text. It might contain EL expressions. It can be null.
	 */
	public TextInfo(NodeInfo parent, String text) {
		super(parent);
		_text = text != null ? new ExValue(text, String.class) : null;
	}

	/** ZK-5695:
	 * Mainly used in NativeInfo.addPrologChild() when escaping special characters
	 * inside a script tag is required, ensuring a new TextInfo instance preserving
	 * evaluator context.
	 *
	 * @param evalr the evaluator reference of the new text info
	 * @param text the text. It might contain EL expressions. It can be null.
	 * @since 10.2.0
	 */
	public TextInfo(EvaluatorRef evalr, String text) {
		_evalr = evalr;
		_text = text != null ? new ExValue(text, String.class) : null;
	}

	/** Returns the raw value (text), i.e., the one passed to the constructor
	 * without evaluation.
	 *
	 * <p>Note: it throws NullPointerException if the text passed to the
	 * constructor is null; this is not guaranteed.
	 *
	 * @return the raw text, which might contain EL expressions
	 */
	public String getRawValue() {
		return _text.getRawValue();
	}

	/** Returns the value after evaluation (might be null).
	 *
	 * @param page the page used to evaluate the EL expressions
	 * @return the evaluated text, or null if the text passed to the constructor
	 * is null
	 */
	public String getValue(Page page) {
		return _text != null ? (String) _text.getValue(_evalr, page) : null;
	}

	/** Returns the value after evaluation (might be null).
	 *
	 * @param comp the component used to evaluate the EL expressions
	 * @return the evaluated text, or null if the text passed to the constructor
	 * is null
	 */
	public String getValue(Component comp) {
		return _text != null ? (String) _text.getValue(_evalr, comp) : null;
	}

	public String toString() {
		return "[TextInfo: " + _text + ']';
	}
}
