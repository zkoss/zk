/* TreeModel.java

	Purpose:
		
	Description:
		
	History:
		Web Aug 10  2007, Created by Jeff Liu

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Collections;
import java.util.List;

import org.zkoss.zul.event.TreeDataEvent;
import org.zkoss.zul.event.TreeDataListener;

/**
 * The data model of a {@link Tree}. The tree reads the nodes through this
 * interface, starting from the children of {@link #getRoot}, and listens to
 * the model's {@link TreeDataEvent}s to update itself when the data changes.
 * The root itself is not shown as an item.
 *
 * <p>A node is identified either by the node object or by its path: the
 * indexes of the nodes from a top-level node (a child of the root) down to
 * the node, so {@code {1, 0}} is the first child of the second top-level
 * node.
 *
 * <p>Use {@link DefaultTreeModel} with {@link DefaultTreeNode} for a tree
 * kept in memory, or extend {@link AbstractTreeModel}, which also keeps the
 * selection and open state the tree needs.
 *
 * <pre>{@code
 * DefaultTreeNode<String> root = new DefaultTreeNode<>(null, List.of(
 *     new DefaultTreeNode<>("Fruit", List.of(new DefaultTreeNode<>("Apple"))),
 *     new DefaultTreeNode<>("Carrot")));
 * tree.setModel(new DefaultTreeModel<>(root));
 * }</pre>
 *
 * @author Jeff Liu
 * @author tomyeh
 * @since 3.0.0
 */
public interface TreeModel<E> {
	/**
	 * Returns whether the node is a leaf, that is, a node that cannot have
	 * children. A non-leaf node may have no children, like an empty folder
	 * in a file system. The tree shows no open/close icon for a leaf.
	 * @param node a node of this model
	 * @return true if the node is a leaf
	 */
	public boolean isLeaf(E node);

	/**
	 * Returns the child of the given parent at the given index.
	 * @param parent a node of this model
	 * @param index the index of the child among the children of {@code parent}
	 * @return the child of {@code parent} at {@code index}
	 */
	public E getChild(E parent, int index);
	
	/**
	 * Returns the node at the given path.
	 * @param path the indexes of the nodes from a top-level node down to the
	 * node; an empty path means the root
	 * @return the node at the path; for a path that does not exist, null or
	 * whatever {@link #getChild(Object, int)} does for an out-of-range index
	 * @since 6.0.0
	 */
	public E getChild(int[] path);

	/**
	 * Returns the number of children of the given parent.
	 * @param parent a node of this model
	 * @return the number of children of {@code parent}
	 */
	public int getChildCount(E parent);

	/**
	 * Returns the index of the given child in the given parent.
	 * @param parent a node of this model
	 * @param child the node to look for
	 * @return the index of the child in the parent, or -1 if {@code child} is
	 * not a child of {@code parent}
	 * @since 5.0.6
	 */
	public int getIndexOfChild(E parent, E child);

	/**
	 * Returns the root of the tree. The root is not shown as an item: its
	 * children are the top-level items.
	 * @return the root of the tree
	 */
	public E getRoot();

	/**
	 * Returns the path of the given node: the indexes of the nodes from a
	 * top-level node down to it.
	 * @param child the node to look for
	 * @return the path of the node; empty for the root
	 * @since 6.0.0
	 */
	public int[] getPath(E child);

	/**
	 * Adds a listener that is notified each time the data of this model
	 * changes. A tree adds its own listener when the model is assigned to it.
	 * @param l the listener to add
	 */
	public void addTreeDataListener(TreeDataListener l);

	/**
	 * Removes a listener added by {@link #addTreeDataListener}.
	 * @param l the listener to remove
	 */
	public void removeTreeDataListener(TreeDataListener l);

	/**
	 * Returns the listeners added to this model.
	 *
	 * <p>The default implementation returns an empty list;
	 * {@link AbstractTreeModel} returns its registered listeners.
	 * @return the listeners added to this model; an empty list by default
	 * @since 10.0.0
	 */
	public default List<TreeDataListener> getTreeDataListeners() {
		return Collections.emptyList();
	}
}
