/* IdSpace.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 29 10:41:31     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.util.Collection;

import org.zkoss.zk.ui.ext.Scope;

/**
 * Implemented by a component ({@link Component}) or a page
 * ({@link Page}) to denote that it and all its descendants form an
 * independent ID space.
 *
 * <p>In an ID space, the ID of each component ({@link Component#getId}) must be
 * unique.
 * You can retrieve any component in the same ID space by calling
 * {@link #getFellow} on any component of the same ID space.
 *
 * <p>Components in the same ID space are called fellows.
 * If a component has an ancestor that implements {@link IdSpace},
 * the component belongs to the ID space owned by the nearest such ancestor.
 * If no such ancestor exists, the component belongs to the ID space
 * owned by the page.
 * The ancestor or the page is called the owner
 * ({@link Component#getSpaceOwner}).
 *
 * <p>We call the ID space owned by component X (or page X) space X.
 * If component Y is a child of X and also implements {@link IdSpace},
 * then space X includes component Y, but
 * EXCLUDES the descendants of Y. In other words, Y belongs to both space X
 * and space Y.
 * Thus, to get a child Z in space Y, call
 * {@code X.getFellow("Y").getFellow("Z")}.
 *
 * <p>Example: assume component A is a child of B, B a child of C, and
 * C a child of D, which is a root component of a page.
 * If only C implements {@link IdSpace}, A, B and C all
 * belong to space C, while D belongs to the ID space of the page.
 *
 * <p>If both C and D implement {@link IdSpace}, C and D belong
 * to space D, while A, B and C belong to space C.
 *
 * <p>Note: to make a component (deriving from {@link AbstractComponent})
 * an ID space owner, all it needs to do is implement this interface,
 * as {@code Window} does.
 *
 * @author tomyeh
 */
public interface IdSpace extends Scope {
	/** Returns a component of the specified ID in this ID space.
	 * Components in the same ID space are called fellows.
	 *
	 * <p>Unlike {@link #getFellowIfAny(String)}, it throws {@link ComponentNotFoundException}
	 * if not found.
	 *
	 * @param id the ID of the component to look for
	 * @return the fellow with the specified ID
	 * @exception ComponentNotFoundException if no fellow has the specified ID
	 */
	public Component getFellow(String id) throws ComponentNotFoundException;

	/** Returns a component of the specified ID in this ID space.
	 *
	 * <p>Unlike {@link #getFellowIfAny(String, boolean)}, it throws {@link ComponentNotFoundException}
	 * if not found.
	 *
	 * @param id the ID of the component to look for
	 * @param recurse whether to look up the parent ID spaces as well
	 * if not found in this one
	 * @return the fellow with the specified ID
	 * @exception ComponentNotFoundException if no fellow has the specified ID
	 * @since 5.0.0
	 */
	public Component getFellow(String id, boolean recurse) throws ComponentNotFoundException;

	/** Returns a component of the specified ID in this ID space, or null
	 * if not found.
	 * <p>Unlike {@link #getFellow(String)}, it returns null if not found.
	 * @param id the ID of the component to look for
	 * @return the fellow with the specified ID, or null if not found
	 */
	public Component getFellowIfAny(String id);

	/** Returns a component of the specified ID in this ID space, or null
	 * if not found.
	 *
	 * <p>Unlike {@link #getFellow(String, boolean)}, it returns null
	 * if not found.
	 *
	 * @param id the ID of the component to look for
	 * @param recurse whether to look up the parent ID spaces as well
	 * if not found in this one
	 * @return the fellow with the specified ID, or null if not found
	 * @since 5.0.0
	 */
	public Component getFellowIfAny(String id, boolean recurse);

	/** Returns all fellows in this ID space.
	 * The returned collection is read-only.
	 * @return the fellows of this ID space
	 * @since 3.0.6
	 */
	public Collection<Component> getFellows();

	/** Returns whether there is a fellow with the specified component ID.
	 * @param id the component ID to look for
	 * @return whether there is such a fellow
	 * @since 3.5.2
	 */
	public boolean hasFellow(String id);

	/** Returns whether there is a fellow with the specified component ID.
	 *
	 * @param id the component ID to look for
	 * @param recurse whether to look up the parent ID spaces as well
	 * if not found in this one
	 * @return whether there is such a fellow
	 * @since 5.0.0
	 */
	public boolean hasFellow(String id, boolean recurse);
}
