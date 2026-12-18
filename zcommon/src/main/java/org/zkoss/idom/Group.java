/* Group.java


	Purpose: 
	Description: 
	History:
	2001/10/23 23:50:54, Create, Tom M. Yeh.

Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.idom;

import java.util.List;
import java.util.Set;

/**
 * Represents an item might have children. Group is also a item.
 * Developers usually extend new classes from 
 * {@link org.zkoss.idom.impl.AbstractGroup}, rather than
 * implement this interface directly.
 *
 * <p>Design consideration: we don't support removeChildren and setChild
 * or alike, because they can be done easily with List's methods and
 * getAttributeIndex.
 *
 * @author tomyeh
 * @see Item
 * @see Attributable
 * @see Namespaceable
 * @see Binable
 */
public interface Group extends Item {
	/**
	 * Gets all children.
	 *
	 * <p>The returned list is "live". Any modification to it affects
	 * the node. On the other hand, {@link #getElements()} returns
	 * a copy.
	 *
	 * <p>Unlike JDOM, it won't coalesce adjacent children automatically
	 * since it might violate the caller's expectation about List.
	 * Rather, we provide coalesce to let caller do the merging
	 * explicitly.
	 * Note: when building a iDOM tree from a source
	 * (SAXBuilder.build), coalesce() will be invoked automatically.
	 *
	 * <p>The list validates what is added to it. For example, an item that
	 * already has a parent, the group itself or one of its ancestors cannot
	 * be added, and only some types of items are accepted (an element, for
	 * example, doesn't accept {@link DocType}; a document accepts at most one
	 * root element and one document type). Otherwise, {@link DOMException}
	 * is thrown.
	 *
	 * @return the live list of children; never null
	 */
	public List<Item> getChildren();

	/** Detaches all children and returns them in a list.
	 *
	 * <p>Note: you cannot add children to anther Group by doing
	 * <code>group.addAll(e.getChildren())</code>, because you have to detach
	 * them first. Then, you could use this method:<br>
	 * <code>group.addAll(e.detachChildren());</code>
	 *
	 * @return a new list of the detached children, in their original order;
	 * empty if there is no child
	 */
	public List<Item> detachChildren();

	/**
	 * Coalesces children if they are siblings with the same type
	 * instances of Textual, Textual.isCoalesceable returns true.
	 *
	 * <p>SAXBuilder.build will do the merging automatically.
	 *
	 * @param recursive true to coalesce all descendants;
	 * false to coalesce only the direct children
	 * @return the number of children that were merged into their siblings
	 * and removed
	 */
	public int coalesce(boolean recursive);

	/**
	 * Gets the index of the Element-type first child that match the specified
	 * criteria.
	 *
	 * <p>Note: only Element-type children are returned, since others
	 * have no name.
	 *
	 * @param indexFrom the index to start searching from; 0 for beginning
	 * @param namespace the namespace URI if FIND_BY_PREFIX is not specified;
	 * the namespace prefix if FIND_BY_PREFIX specified; null to ignore
	 * @param name the local name if FIND_BY_TAGNAME is not specified;
	 * the tag name if FIND_BY_TAGNAME specified; null to ignore
	 * @param mode the search mode; zero or any combination of
	 * Item.FIND_xxx, except FIND_RECURSIVE
	 * @return the index in {@link #getChildren} if found; -1 if not found
	 */
	public int
	getElementIndex(int indexFrom, String namespace, String name, int mode);
	/**
	 * Gets the index of the first Element-type child with the specified name.
	 *
	 * <p>Note: only Element-type children are returned, since others
	 * have no name.
	 *
	 * <pre><code>getChildren().add(getElementIndex(0, "pre:name"),
	 *    new Element("pre:another"));</code></pre>
	 *
	 * @param indexFrom the index to start searching from; 0 for beginning
	 * @param tname the tag name (i.e., Namespaceable.getName)
	 * @return the index in {@link #getChildren} if found; -1 if not found
	 */
	public int getElementIndex(int indexFrom, String tname);

	/**
	 * Gets the value of the first Element-type child that matches
	 * the giving criteria, with a trimming option.
	 *
	 * @param namespace the namespace URI if FIND_BY_PREFIX is not specified;
	 * the namespace prefix if FIND_BY_PREFIX specified; null to ignore
	 * @param name the local name if FIND_BY_TAGNAME is not specified;
	 * the tag name if FIND_BY_TAGNAME specified; null to ignore
	 * @param mode the search mode; zero or any combination of FIND_xxx
	 * @param trim whether to trim the text before returning
	 * @return the text of the first Element-type child that matches
	 * (see {@link Element#getText(boolean)}); null if not found
	 */
	public String
	getElementValue(String namespace, String name, int mode, boolean trim);
	/**
	 * Gets the text of the first Element-type child with the tag name,
	 * with a trimming option.
	 *
	 * @param tname the tag name (i.e., Namespaceable.getName)
	 * @param trim whether to trim the text before returning
	 * @return the text of the first Element-type child with
	 * the tag name; null if not found
	 */
	public String getElementValue(String tname, boolean trim);

	/**
	 * Gets the first Element-type child that matches the giving criteria.
	 *
	 * <p>Note: only Element-type children are returned, unless
	 * FIND_RECURSIVE is specified (then the descendants are searched
	 * after the children). Depending on the mode, the searching is usually
	 * linear -- take O(n) to complete.
	 *
	 * @param namespace the namespace URI if FIND_BY_PREFIX is not specified;
	 * the namespace prefix if FIND_BY_PREFIX specified; null to ignore
	 * @param name the local name if FIND_BY_TAGNAME is not specified;
	 * the tag name if FIND_BY_TAGNAME specified; null to ignore
	 * @param mode the search mode; zero or any combination of FIND_xxx.
	 * @return the found element; null if not found
	 */
	public Element getElement(String namespace, String name, int mode);
	/**
	 * Gets the first Element-type child with the tag name.
	 * It is the same as
	 * <code>getElement(null, tname, Item.FIND_BY_TAGNAME)</code>.
	 *
	 * <p>Note: only Element-type children are returned. Also, any group but
	 * a document is optimized for this method, so its access time is nearly
	 * constant.
	 *
	 * @param tname the tag name (i.e., Namespaceable.getName)
	 * @return the found element; null if not found
	 */
	public Element getElement(String tname);

	/**
	 * Gets a list of Element-type children that match the giving
	 * criteria.
	 *
	 * <p>Unlike {@link Element#getElementsByTagName}, this method only
	 * returns child elements, excluding grand children and other descendants,
	 * unless FIND_RECURSIVE is specified (then the matched children come
	 * first, followed by the matched descendants of each child).
	 *
	 * <p>Treat the returned list as read-only. Usually, it is a snapshot,
	 * so a later modification to {@link #getChildren} doesn't affect it.
	 * However, a lookup by tag name only (<code>namespace</code> is null and
	 * <code>mode</code> is FIND_BY_TAGNAME) on any group but a document
	 * returns the read-only list of {@link #getElements(String)}.
	 *
	 * <p>Note: only Element-type children are returned. Depending on
	 * the mode, the searching is usually linear -- take O(n) to complete.
	 *
	 * @param namespace the namespace URI if FIND_BY_PREFIX is not specified;
	 * the namespace prefix if FIND_BY_PREFIX specified; null to ignore
	 * @param name the local name if FIND_BY_TAGNAME is not specified;
	 * the tag name if FIND_BY_TAGNAME specified; null to ignore
	 * @param mode the search mode; zero or any combination of FIND_xxx.
	 * @return a list containing all matched children;
	 * an empty list if not found
	 */
	public List<Element> getElements(String namespace, String name, int mode);
	/**
	 * Gets a list of children with the tag name.
	 *
	 * <p>Unlike {@link Element#getElementsByTagName}, this method only
	 * returns child elements, excluding grand children and other descendants.
	 *
	 * <p>Treat the returned list as read-only. For any group but a document,
	 * it is a read-only view that reflects later modifications to
	 * {@link #getChildren} until the last child element with that name is
	 * removed; after that, call this method again. The empty list returned
	 * for a name that has no child element is never updated. For a document,
	 * it is a snapshot.
	 *
	 * <p>Note: only Element-type children are returned. Also, any group but
	 * a document is optimized for this method, so its access time is nearly
	 * constant.
	 *
	 * @param tname the tag name (i.e., Namespaceable.getName)
	 * @return a list containing all child elements with the tag name;
	 * an empty list if not found
	 */
	public List<Element> getElements(String tname);

	/** Returns a set of tag names of element children, without duplicates.
	 * Then, you could use {@link #getElements(String)} to get elements.
	 *
	 * <p>Treat the returned set as read-only. For any group but a document,
	 * it is a view that reflects later modifications to {@link #getChildren};
	 * for a document, it is a snapshot.
	 *
	 * @return the tag names without duplicates. For any group but a document,
	 * they are in the order the names were added (a name added again after
	 * its last child element was removed goes to the end), not necessarily
	 * the document order; for a document, in the order of the children
	 * @see #getElements()
	 */
	public Set<String> getElementNames();
	/** Returns a new list of all element children.
	 * The elements themselves are not cloned.
	 *
	 * <p>Unlike {@link #getChildren} and {@link #getElementNames},
	 * the returned list is NOT a live view: a later modification to
	 * {@link #getChildren} doesn't affect it.
	 *
	 * @return a new list of the child elements; empty if none
	 * @see #getElementNames()
	 */
	public List<Element> getElements();
}
