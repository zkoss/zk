/* DefaultTreeNode.java

	Purpose:
		
	Description:
		
	History:
		Wed Jan  5 17:36:42 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zul;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.zkoss.util.CollectionsX.ArrayCollection;
import org.zkoss.zul.event.TreeDataEvent;

/**
 * A general-purpose {@link TreeNode} that holds application data and,
 * unless it is a leaf, a list of children. Use it with {@link DefaultTreeModel}.
 *
 * <p>A node created with children (even none) is a branch and can get more
 * children; a node created without is a leaf and cannot have any. A node
 * added to another node is removed from its previous parent first.
 *
 * <p>When the node belongs to a model, changing it notifies the model, and
 * so the {@link Tree} that uses the model:
 * <ul>
 * <li>adding a child fires {@link TreeDataEvent#INTERVAL_ADDED};</li>
 * <li>removing a child fires {@link TreeDataEvent#INTERVAL_REMOVED}, after
 * removing the selection and open state of the child's path from the
 * model;</li>
 * <li>{@link #setData} fires {@link TreeDataEvent#CONTENTS_CHANGED}, except
 * for the root.</li>
 * </ul>
 *
 * <p>Nodes are compared by their data ({@link #compareTo}).
 *
 * @author tomyeh
 * @since 5.0.6
 */
public class DefaultTreeNode<E>
		implements TreeNode<E>, Comparable<DefaultTreeNode<E>>, Cloneable, java.io.Serializable {
	private DefaultTreeModel<E> _model;
	private DefaultTreeNode<E> _parent;
	private List<TreeNode<E>> _children;
	private E _data;
	private boolean _maxnull;

	/** Creates a branch (non-leaf) node, with null data compared as the
	 * smallest value.
	 * @param data the application data
	 * @param children the children, which should be {@link DefaultTreeNode}s
	 * too; each is removed from its previous parent. If null or empty, the
	 * node has no children yet but can get some; to create a leaf, use
	 * {@link #DefaultTreeNode(Object)}.
	 */
	public DefaultTreeNode(E data, Collection<? extends TreeNode<E>> children) {
		this(data, children, false);
	}

	/** Creates a branch (non-leaf) node.
	 * @param data the application data
	 * @param children the children, which should be {@link DefaultTreeNode}s
	 * too; each is removed from its previous parent. If null or empty, the
	 * node has no children yet but can get some; to create a leaf, use
	 * {@link #DefaultTreeNode(Object, boolean)}.
	 * @param nullAsMax whether {@link #compareTo} treats null data of this
	 * node as the largest value; if false, as the smallest
	 */
	public DefaultTreeNode(E data, Collection<? extends TreeNode<E>> children, boolean nullAsMax) {
		_data = data;
		_children = new TreeNodeChildrenList();
		if (children != null)
			for (TreeNode<E> node : children)
				add(node);
		_maxnull = nullAsMax;
	}

	/** Creates a branch (non-leaf) node, with null data compared as the
	 * smallest value.
	 * @param data the application data
	 * @param children the children, which should be {@link DefaultTreeNode}s
	 * too; each is removed from its previous parent. If null or empty, the
	 * node has no children yet but can get some; to create a leaf, use
	 * {@link #DefaultTreeNode(Object)}.
	 */
	public DefaultTreeNode(E data, TreeNode<E>[] children) {
		this(data, new ArrayCollection<TreeNode<E>>(children));
	}

	/** Creates a leaf node, which cannot have children, with null data
	 * compared as the smallest value.
	 * @param data the application data
	 */
	public DefaultTreeNode(E data) {
		this(data, false);
	}

	/** Creates a leaf node, which cannot have children.
	 * @param data the application data
	 * @param nullAsMax whether {@link #compareTo} treats null data of this
	 * node as the largest value; if false, as the smallest
	 */
	public DefaultTreeNode(E data, boolean nullAsMax) {
		_data = data;
		_children = null;
		_maxnull = nullAsMax;
	}

	/** Removes this node from its parent; does nothing if it has no parent.
	 */
	public void removeFromParent() {
		if (_parent != null)
			_parent.remove(this);
	}

	/** {@inheritDoc}
	 * <p>It returns the model of the root of this node.
	 */
	public DefaultTreeModel<E> getModel() {
		return _parent != null ? _parent.getModel() : _model;
	}

	/** {@inheritDoc}
	 * <p>A null model is accepted for any node.
	 */
	public void setModel(DefaultTreeModel<E> model) {
		if (model != null && _parent != null)
			throw new IllegalStateException("Only root allowed, " + this);
		_model = model;
	}

	public E getData() {
		return _data;
	}

	/** {@inheritDoc}
	 * <p>If this node belongs to a model and has a parent, it fires a
	 * {@link TreeDataEvent#CONTENTS_CHANGED} event, so the tree renders the
	 * item of this node again. Changing the data of the root fires nothing.
	 */
	public void setData(E data) {
		_data = data;
		DefaultTreeModel<E> model = getModel();
		TreeNode<E> parent = getParent();
		if (model != null && parent != null) {
			int index = parent.getIndex(this);
			model.fireEvent(TreeDataEvent.CONTENTS_CHANGED, model.getPath(parent), index, index);
		}
	}

	/** {@inheritDoc}
	 * <p>The list is live: adding or removing a single child through it works
	 * like {@link #insert} and {@link #remove(int)}, including the events.
	 * Removing a range of two or more children ({@code clear},
	 * {@code subList().clear()}) fires a single
	 * {@link TreeDataEvent#INTERVAL_REMOVED} whose end index is exclusive, and
	 * clears the selection and open state of the first removed child only; a
	 * range of one child is removed as by {@link #remove(int)}. It does not
	 * support {@code set}.
	 */
	public List<TreeNode<E>> getChildren() {
		return isLeaf() ? null : _children;
	}

	/** {@inheritDoc}
	 * <p>It returns null if the index is out of range or this node is a leaf.
	 */
	public TreeNode<E> getChildAt(int childIndex) {
		return childIndex >= 0 && childIndex < getChildCount() ? _children.get(childIndex) : null;
	}

	public int getChildCount() {
		return isLeaf() ? 0 : _children.size();
	}

	public TreeNode<E> getParent() {
		return _parent;
	}

	/** Sets the parent of this node. It is called when this node is added to
	 * or removed from a node; it fires no event and does not change the
	 * children of either node. A subclass rarely needs to override it.
	 * @param parent the new parent, or null
	 */
	protected void setParent(DefaultTreeNode<E> parent) {
		_parent = parent;
	}

	public int getIndex(TreeNode<E> node) {
		return isLeaf() ? -1 : _children.indexOf(node);
	}

	public boolean isLeaf() {
		return _children == null;
	}

	/** {@inheritDoc}
	 * <p>If this node belongs to a model, it fires a
	 * {@link TreeDataEvent#INTERVAL_ADDED} event.
	 */
	public void insert(TreeNode<E> child, int index) {
		if (isLeaf())
			throw new UnsupportedOperationException("Child is not allowed in leaf node");
		_children.add(index, child);
	}

	public void add(TreeNode<E> child) {
		insert(child, getChildCount());
	}

	private static boolean isAncestor(TreeNode p, TreeNode c) {
		do {
			if (p == c)
				return true;
		} while ((c = c.getParent()) != null);
		return false;
	}

	/** {@inheritDoc}
	 * <p>If this node belongs to a model, it removes the selection and open
	 * state of the child's path from the model and fires a
	 * {@link TreeDataEvent#INTERVAL_REMOVED} event.
	 */
	public void remove(int index) {
		if (isLeaf())
			throw new UnsupportedOperationException("Child is not allowed in leaf node");
		_children.remove(index);
	}

	public void remove(TreeNode<E> child) {
		if (isLeaf())
			throw new UnsupportedOperationException("Child is not allowed in leaf node");
		if (!_children.remove(child))
			throw new IllegalArgumentException("not a child of this node");
	}

	/** Compares the data of this node with the data of the given node.
	 * <p>If the data of this node is null, it is the smallest value, or the
	 * largest if this node was created with {@code nullAsMax} true; it
	 * equals a null node or a node with null data. Otherwise a null node is
	 * smaller (or larger, with {@code nullAsMax}), and the data of this node,
	 * which must be {@link Comparable}, is compared with the other data.
	 * @throws ClassCastException if the data of this node is not {@link Comparable}
	 * @throws NullPointerException if the data of this node is not null but the
	 * data of the other node is null and the data's {@code compareTo} rejects null
	 */
	@SuppressWarnings("unchecked")
	public int compareTo(DefaultTreeNode<E> node) {
		if (_data == null)
			return node == null ? 0 : node.getData() == null ? 0 : _maxnull ? 1 : -1;
		if (node == null)
			return _maxnull ? -1 : 1;
		return ((Comparable) _data).compareTo(node.getData());
	}

	/** Returns a deep copy of this node: every descendant is cloned too, and
	 * no event is fired. The copy has no parent; the data is not cloned, and
	 * the model set with {@link #setModel} is kept.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		final DefaultTreeNode clone;
		try {
			clone = (DefaultTreeNode) super.clone();
		} catch (CloneNotSupportedException e) {
			throw new InternalError();
		}
		clone._parent = null;

		if (_children != null) {
			final TreeNodeChildrenList newkids = clone.new TreeNodeChildrenList();
			clone._children = newkids;
			for (final TreeNode node : _children) {
				final DefaultTreeNode child = (DefaultTreeNode) node.clone();
				child._parent = clone;
				newkids._list.add(child); //added directly without firing events...
			}
		}
		return clone;
	}

	/** The live list of children returned by {@link DefaultTreeNode#getChildren}.
	 * Adding a child sets its parent and fires {@link TreeDataEvent#INTERVAL_ADDED};
	 * removing one clears its parent, removes its selection and open state and
	 * fires {@link TreeDataEvent#INTERVAL_REMOVED}, when the node belongs to a
	 * model. Removing a range of two or more children ({@code clear},
	 * {@code subList().clear()}) fires a single
	 * {@link TreeDataEvent#INTERVAL_REMOVED} whose end index is exclusive, and
	 * clears the selection and open state of the first removed child only; a
	 * range of one child is removed as by {@code remove(int)}.
	 * {@code set} is not supported.
	 */
	protected class TreeNodeChildrenList extends AbstractList<TreeNode<E>> implements java.io.Serializable {
		/** The children, changed directly without events. */
		protected final ArrayList<TreeNode<E>> _list = new ArrayList<TreeNode<E>>();

		// required implementation by spec: get, size, add, remove, set
		// set is not supported
		public TreeNode<E> get(int index) {
			return _list.get(index);
		}

		public int size() {
			return _list.size();
		}

		public void add(int index, TreeNode<E> child) {
			if (isAncestor(child, DefaultTreeNode.this))
				throw new IllegalArgumentException("New child is an ancestor");

			TreeNode<E> oldp = child.getParent();
			if (oldp != null)
				oldp.remove(child);

			_list.add(index, child);

			if (child instanceof DefaultTreeNode)
				((DefaultTreeNode<E>) child).setParent(DefaultTreeNode.this);

			DefaultTreeModel<E> model = getModel();
			int[] path = model != null ? model.getPath(child) : null;

			if (model != null)
				//fire event to carry path information
				model.fireEvent(TreeDataEvent.INTERVAL_ADDED, model.getPath(DefaultTreeNode.this), index, index, path);

		}

		protected void removeRange(int fromIndex, int toIndex) {
			if (fromIndex == toIndex - 1) {
				super.removeRange(fromIndex, toIndex);
			} else {
				DefaultTreeModel<E> model = getModel();
				List<int[]> paths = new ArrayList<>(toIndex - fromIndex + 1);
				for (int i = 0, n = toIndex - fromIndex; i < n; i++) {

					TreeNode<E> child = _list.get(fromIndex);

					if (model != null) {
						paths.add(model.getPath(child));
					}
					_list.remove(fromIndex);
					if (child instanceof DefaultTreeNode)
						((DefaultTreeNode<E>) child).setParent(null);
				}

				if (model != null) {
					int[][] pathsArray = paths.toArray(new int[0][]);
					model.removeSelectionPaths(pathsArray);
					model.removeOpenPaths(pathsArray);
					model.fireEvent(TreeDataEvent.INTERVAL_REMOVED, model.getPath(DefaultTreeNode.this), fromIndex,
							toIndex, pathsArray);
				}
			}
		}

		public TreeNode<E> remove(int index) {

			DefaultTreeModel<E> model = getModel();
			TreeNode<E> child = _list.get(index);

			int[] path = null;

			// remove Selection and Openable status first
			if (model != null) {
				path = model.getPath(child);
				model.removeSelectionPath(path);
				model.removeOpenPath(path);
			}
			_list.remove(index);
			if (child instanceof DefaultTreeNode)
				((DefaultTreeNode<E>) child).setParent(null);

			if (model != null)
				//fire event to carry path information
				model.fireEvent(TreeDataEvent.INTERVAL_REMOVED, model.getPath(DefaultTreeNode.this), index, index,
						path);

			return child;
		}

		public boolean remove(Object child) {
			int index = _list.indexOf(child);
			if (index < 0)
				return false;
			remove(index);
			return true;
		}

		/** Used only internally by DefaultTreeModel.sort0(). it won't fire event INTERVAL_ADDED or INTERVAL_REMOVED */
		// B50-ZK-566: Set sortDirection to treecol will show an error
		@SuppressWarnings("unchecked")
		void treeSort(Comparator cmpr) {
			Collections.sort(_list, cmpr);
		}
	}

	/** Returns the string of the data, or "(null)" if the data is null. */
	public String toString() {
		return _data == null ? "(null)" : _data.toString();
	}

}
