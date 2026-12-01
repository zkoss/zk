/* PseudoElement.java

		Purpose:
				
		Description:
				
		History:
				Tue Dec 22 14:06:24 CST 2015, Created by christopher-szu

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.select.impl;

/**
 * The model representing a pseudo element in Selector
 * @since 8.0.1
 * @author christopher
 */
public class PseudoElement {

	private String _name;

	public PseudoElement(String name) {
		_name = name;
	}

	public String getName() {
		return _name;
	}

	public void setName(String name) {
		_name = name;
	}

	public String toString() {
		return "::" + _name;
	}
}
