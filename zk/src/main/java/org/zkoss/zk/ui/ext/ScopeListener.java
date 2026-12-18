/* ScopeListener.java

	Purpose:
		
	Description:
		
	History:
		Fri Sep 11 09:32:53     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zk.ui.ext;

import org.zkoss.zk.ui.IdSpace;

/**
 * <p>A listener used to listen whether a scope ({@link Scope}) is changed.
 *
 * <p>To add a listener to the scope, invoke
 * {@link Scope#addScopeListener}.
 * 
 * @author tomyeh
 * @since 5.0.0
 */
public interface ScopeListener {
	/** Called when an attribute is added to {@link Scope}.
	 * In the standard implementation, replacing a null value is also reported
	 * as added, not replaced.
	 *
	 * @param scope the scope where a new attribute is added
	 * @param name the attribute name
	 * @param value the new value.
	 */
	public void attributeAdded(Scope scope, String name, Object value);

	/** Called when an attribute is replaced in {@link Scope}.
	 *
	 * @param scope the scope where a new attribute is replaced
	 * @param name the attribute name
	 * @param value the new value.
	 */
	public void attributeReplaced(Scope scope, String name, Object value);

	/** Called when an attribute is removed from {@link Scope}.
	 * In the standard implementation, removing an attribute whose value is
	 * null is not reported.
	 * @param scope the scope where an attribute is removed
	 * @param name the attribute name
	 */
	public void attributeRemoved(Scope scope, String name);

	/** Called when the parent has been changed.
	 *
	 * @param scope the scope whose parent is changed
	 * @param newparent the new parent.
	 */
	public void parentChanged(Scope scope, Scope newparent);

	/** Called when the ID space of this scope has been changed.
	 * This method is called only if one of its parent implements
	 * {@link IdSpace}, such as components and pages.
	 * @param scope the scope whose ID space is changed
	 * @param newIdSpace the new ID space, or null if it no longer belongs
	 * to one.
	 * @since 5.0.1
	 */
	public void idSpaceChanged(Scope scope, IdSpace newIdSpace);
}
