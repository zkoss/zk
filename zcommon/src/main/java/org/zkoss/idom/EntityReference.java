/* EntityReference.java


	Purpose: 
	Description: 
	History:
	2001/10/22 20:51:27, Create, Tom M. Yeh.

Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.idom;

import org.zkoss.idom.impl.AbstractGroup;
import org.zkoss.lang.Objects;

/**
 * The iDOM entity reference, e.g., <code>&amp;name;</code>.
 *
 * @author tomyeh
 */
public class EntityReference extends AbstractGroup
implements org.w3c.dom.EntityReference {
	/** The name. */
	protected String _name;

	/** Constructor.
	 *
	 * @param name the name of the entity, without the leading ampersand and
	 * the trailing semicolon
	 * @exception DOMException if the name is empty or not a valid XML name;
	 * null is not checked
	 */
	public EntityReference(String name) {
		setName(name);
	}	
	/** Constructor.
	 */
	protected EntityReference() {
	}

	public final String getName() {
		return _name;
	}
	public final void setName(String name) {
		if (!Objects.equals(_name, name)) {
			Verifier.checkXMLName(name, getLocator());
			_name = name;
		}
	}

	public final short getNodeType() {
		return ENTITY_REFERENCE_NODE;
	}

	public String toString() {
		return "[EntityReference: &" + _name + ";]";
	}
}
