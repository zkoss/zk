/* TreeNode.java

	Purpose:
		
	Description:
		
	History:
		Fri Dec 31 19:25:46 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zul;

import java.util.List;

/**
 * A node of a {@link DefaultTreeModel}: it holds application data
 * ({@link #getData}) and, unless it is a leaf, a list of child nodes that can
 * be changed. {@link DefaultTreeNode} is the usual implementation.
 *
 * <p>An implementation tells its model about a change, so the {@link Tree}
 * that uses the model updates itself; see {@link DefaultTreeNode} for when
 * events are fired.
 *
 * @author tomyeh
 * @since 5.0.6
 */
public interface TreeNode<E> {
	/** Returns the tree model this node belongs to, or null if it does not
	 * belong to one. A node that has a parent belongs to the model of its
	 * parent.
	 * @return the tree model, or null if this node does not belong to one
	 */
	public DefaultTreeModel<E> getModel();

	/** Sets the tree model this node belongs to. Only a root can be given a
	 * model; the other nodes belong to the model of their root.
	 * <p>{@link DefaultTreeModel} calls it on its root, so you do not need to.
	 * @param model the model
	 * @exception IllegalStateException if the model is not null and this node
	 * has a parent
	 */
	public void setModel(DefaultTreeModel<E> model);

	/**
	 * Returns the application data of this node.
	 * @return the application data
	 */
	public E getData();

	/**
	 * Sets the application data of this node.
	 * @param data the data
	 */
	public void setData(E data);

	/**
	 * Returns the children of this node.
	 * @return the children, or null if this node is a leaf
	 */
	public List<TreeNode<E>> getChildren();

	/**
	 * Returns the child at the given index.
	 * @param childIndex the index of the child
	 * @return the child at the index
	 */
	public TreeNode<E> getChildAt(int childIndex);

	/**
	 * Returns the number of children of this node; 0 for a leaf.
	 * @return the number of children; 0 for a leaf
	 */
	public int getChildCount();

	/**
	 * Returns the parent of this node, or null if it has none.
	 * @return the parent node, or null if it has none
	 */
	public TreeNode<E> getParent();

	/**
	 * Returns the index of {@code node} among the children of this node, or
	 * -1 if it is not a child of this node.
	 * @param node the node to look for
	 * @return the index of the child, or -1 if it is not a child of this node
	 */
	public int getIndex(TreeNode<E> node);

	/**
	 * Returns whether this node is a leaf, that is, a node that cannot have
	 * children. A non-leaf node may have no children, like an empty folder
	 * in a file system.
	 * @return true if this node is a leaf
	 */
	public boolean isLeaf();

	/** Adds a child to this node at the given index. If the child has another
	 * parent, it is removed from that parent first.
	 * @param child the node to add
	 * @param index the index to insert at
	 * @exception UnsupportedOperationException if the tree structure is not mutable,
	 * or this node does not allow children
	 * @exception IndexOutOfBoundsException	if <code>index</code> is out of bounds
	 * @exception IllegalArgumentException if <code>child</code> is this node or
	 * one of its ancestors
	 * @exception NullPointerException if <code>child</code> is null
	 */
	public void insert(TreeNode<E> child, int index);

	/** Adds a child to this node at the end. If the child has another parent,
	 * it is removed from that parent first.
	 * @param child the node to add
	 * @exception UnsupportedOperationException if the tree structure is not mutable,
	 * or this node does not allow children
	 * @exception IllegalArgumentException if <code>child</code> is this node or
	 * one of its ancestors
	 * @exception NullPointerException if <code>child</code> is null
	 */
	public void add(TreeNode<E> child);

	/** Removes the child at the given index from this node.
	 * @param index the index of the child to remove
	 * @exception UnsupportedOperationException if the tree structure is not mutable,
	 * or this node does not allow children
	 * @exception IndexOutOfBoundsException	if <code>index</code> is out of bounds
	 */
	public void remove(int index);

	/** Removes the given child from this node.
	 * @param child the child to remove
	 * @exception UnsupportedOperationException if the tree structure is not mutable
	 * or this node does not allow children
	 * @exception IllegalArgumentException if <code>child</code> is not a child of this node
	 */
	public void remove(TreeNode<E> child);

	/** Clones the tree node.
	 * <ul>
	 * <li>It is a deep clone: all descendants are cloned too.</li>
	 * <li>An implementation that supports it implements {@link Cloneable} too.</li>
	 * </ul>
	 * @return the cloned node
	 */
	public Object clone();
}
