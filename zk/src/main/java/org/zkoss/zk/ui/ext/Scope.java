/* Scope.java

	Purpose:
		
	Description:
		
	History:
		Thu Feb 19 09:45:14     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zk.ui.ext;

import java.util.Map;

/**
 * Represents a scope of attributes.
 *
 * <p> In ZK, directly acquiring a lock on a scope for synchronization is uncommon.
 *  This method {@link Scopes#getLockForScopeIfAny(Scope)} provides a reliable way
 *  to obtain a consistent lock object associated with a specific scope, ensuring
 *  that synchronization is consistently managed across different parts of the application.
 *
 * @author tomyeh
 * @since 3.6.0
 * @see org.zkoss.zk.ui.impl.SimpleScope
 */
public interface Scope {
	/** Returns all custom attributes associated with this object (scope).
	 * @return the map of the attributes. It is live: modifying it modifies
	 * the scope (and notifies the scope listeners).
	 */
	public Map<String, Object> getAttributes();

	/** Returns the custom attribute associated with this object (scope).
	 * @param name the attribute name
	 * @return the value of the attribute, or null if no such attribute
	 * (or its value is null; use {@link #hasAttribute(String)} to tell)
	 */
	public Object getAttribute(String name);

	/** Returns the custom attribute associated with this object.
	 *
	 * @param name the attribute name
	 * @param recurse whether to search its ancestor scope.
	 * If true and the current scope doen't define the attribute,
	 * it searches up its ancestor to see
	 * any of them has defined the specified attribute.
	 * A scope that has no parent concept (such as
	 * {@link org.zkoss.zk.ui.impl.SimpleScope}) ignores it.
	 * @return the value of the attribute, or null if no such attribute
	 * (or its value is null)
	 * @since 5.0.0
	 */
	public Object getAttribute(String name, boolean recurse);

	/** Returns if a custom attribute is associated with this object (scope).
	 * <p>Notice that <code>null</code> is a valid value, so you can
	 * tell if an attribute is associated by examining the return value
	 * of {@link #getAttribute}.
	 * @param name the attribute name
	 * @return true if the attribute is defined, even if its value is null
	 * @since 5.0.0
	 */
	public boolean hasAttribute(String name);

	/** Returns if a custom attribute is associated with this object.
	 * <p>Notice that <code>null</code> is a valid value, so you can
	 * tell if an attribute is associated by examining the return value
	 * of {@link #getAttribute}.
	 *
	 * @param name the attribute name
	 * @param recurse whether to search its ancestor scope.
	 * If true and the current scope doen't define the attribute,
	 * it searches up its ancestor to see
	 * any of them has defined the specified attribute.
	 * @return true if the attribute is defined, even if its value is null
	 * @since 5.0.0
	 */
	public boolean hasAttribute(String name, boolean recurse);

	/** Sets (a.k.a., associates) the value for a custom attribute with this object (scope).
	 * <p>A null value is stored as a defined attribute, except that a
	 * component removes the attribute instead if the library property
	 * <code>org.zkoss.zk.ui.component.autoRemoveNullAttribute.enabled</code>
	 * is true.
	 * @param name the attribute name
	 * @param value the attribute value
	 * @return the previous value associated with the attribute, if any
	 * @since 5.0.0
	 */
	public Object setAttribute(String name, Object value);

	/** Sets the custom attribute associated with this scope, or the parent
	 * scope.
	 * @param name the attribute name
	 * @param value the attribute value
	 * @param recurse whether to look up the parent scope for the
	 * existence of the attribute.<br/>
	 * If recurse is true and the attribute is defined in
	 * one of its ancestor (including page), the attribute is replaced.
	 * Otherwise, it is the same as {@link #setAttribute(String,Object)}.
	 * @return the previous value associated with the attribute, if any
	 * @since 5.0.0
	 */
	public Object setAttribute(String name, Object value, boolean recurse);

	/** Removes the attribute from the current scope if any.
	 * @param name the attribute name
	 * @return the previous value associated with the attribute, if any
	 * @since 5.0.0
	 */
	public Object removeAttribute(String name);

	/** Removes the custom attribute associated with this scope.
	 * @param name the attribute name
	 * @param recurse whether to look up the parent scope for the
	 * existence of the attribute.<br/>
	 * If recurse is true and the attribute is defined in
	 * one of its ancestor (including page), the attribute is removed.
	 * Otherwise, it is the same as {@link #removeAttribute(String)}.
	 * @return the previous value associated with the attribute, if any
	 * @since 5.0.0
	 */
	public Object removeAttribute(String name, boolean recurse);

	/** Adds a listener to listen whether this scope is changed.
	 * The listener is called when a custom attribute is added, removed, or
	 * the parent is changed.
	 *
	 * @param listener the listener to add (never null)
	 * @return whether the listener is added successfully.
	 * Note: if the listener was added before, it won't be added again
	 * and this method returns false.
	 * @throws IllegalArgumentException if listener is null
	 * (the standard implementation, {@link org.zkoss.zk.ui.impl.SimpleScope})
	 * @since 5.0.0
	 */
	public boolean addScopeListener(ScopeListener listener);

	/** Removes a change listener from this scope.
	 *
	 * @param listener the listener to remove
	 * @return false if listener is not added before.
	 * @since 5.0.0
	 */
	public boolean removeScopeListener(ScopeListener listener);
}
