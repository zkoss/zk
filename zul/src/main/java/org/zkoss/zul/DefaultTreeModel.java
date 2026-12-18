/* DefaultTreeModel.java

	Purpose:
		
	Description:
		
	History:
		Wed Jan  5 17:37:01 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.DefaultTreeNode.TreeNodeChildrenList;
import org.zkoss.zul.event.TreeDataEvent;
import org.zkoss.zul.ext.Sortable;

/**
 * A tree model whose nodes are {@link TreeNode}s, usually
 * {@link DefaultTreeNode}s, all kept in memory. Changing a node (adding,
 * removing or setting its data) notifies this model and so the {@link Tree}
 * that uses it. To load the nodes of a huge tree on demand, extend
 * {@link AbstractTreeModel} instead.
 *
 * <pre>{@code
 * DefaultTreeNode<String> fruit = new DefaultTreeNode<>("Fruit", new ArrayList<>());
 * DefaultTreeModel<String> model = new DefaultTreeModel<>(
 *     new DefaultTreeNode<>(null, List.of(fruit)));
 * tree.setModel(model);
 * // the tree shows Apple once Fruit is opened (immediately if Fruit is already open)
 * fruit.add(new DefaultTreeNode<>("Apple"));
 * }</pre>
 *
 * <p>It implements {@link Sortable}: sorting reorders the children of every
 * node, recursively.
 *
 * @author tomyeh
 * @author jumperchen
 * @since 5.0.6
 */
public class DefaultTreeModel<E> extends AbstractTreeModel<TreeNode<E>>
		implements Sortable<TreeNode<E>>, java.io.Serializable {

	private static final long serialVersionUID = 20110131094811L;

	private Comparator<TreeNode<E>> _sorting;
	private boolean _sortDir;
	/** Whether to treat the zero size of children node as a leaf node. */
	private boolean _emptyleaf;

	/** Creates a model with the given node as the root, treating only the
	 * nodes for which {@link TreeNode#isLeaf} is true as leaves.
	 * It is the same as {@code DefaultTreeModel(root, false)}.
	 * @param root the root; it is removed from its parent, if any
	 * @throws NullPointerException if {@code root} is null
	 */
	public DefaultTreeModel(TreeNode<E> root) {
		this(root, false);
	}

	/** Creates a model with the given node as the root.
	 * The root is removed from its parent, if any, and given this model with
	 * {@link TreeNode#setModel}.
	 * @param root the root
	 * @param emptyChildAsLeaf whether a node without children is also treated
	 * as a leaf by {@link #isLeaf}, so the tree shows no open/close icon for it
	 * @throws NullPointerException if {@code root} is null
	 * @since 6.0.3
	 */
	public DefaultTreeModel(TreeNode<E> root, boolean emptyChildAsLeaf) {
		super(root);
		TreeNode<E> parent = root.getParent();
		if (parent != null)
			parent.remove(root);
		root.setModel(this);
		_emptyleaf = emptyChildAsLeaf;
	}

	/** {@inheritDoc}
	 * <p>It returns {@link TreeNode#isLeaf}, or also true for a node without
	 * children if this model was created with {@code emptyChildAsLeaf} true.
	 */
	public boolean isLeaf(TreeNode<E> node) {
		boolean isLeaf = node.isLeaf();
		if (!isLeaf && _emptyleaf)
			return node.getChildCount() == 0;
		return isLeaf;
	}

	public TreeNode<E> getChild(TreeNode<E> parent, int index) {
		return parent.getChildAt(index);
	}

	public int getChildCount(TreeNode<E> parent) {
		return parent.getChildCount();
	}

	public int getIndexOfChild(TreeNode<E> parent, TreeNode<E> child) {
		return parent.getIndex(child);
	}

	/**
	 * Returns the path of the given node, found by following its parents up
	 * to the root; it does not search the tree.
	 * @param child the node to look for
	 * @return the path of the node; empty for the root. For a node that does
	 * not belong to this model, the path from the top of its own tree.
	 * @since 6.0.0
	 */
	public int[] getPath(TreeNode<E> child) {
		final TreeNode<E> root = getRoot();
		List<Integer> p = new ArrayList<Integer>();
		while (root != child) {
			TreeNode<E> parent = child.getParent();
			if (parent != null) {
				for (int i = 0, j = parent.getChildCount(); i < j; i++) {
					if (parent.getChildAt(i) == child) {
						p.add(0, i);
						break;
					}
				}
				child = parent;
			} else
				break; // ZK-838
		}
		final Integer[] objs = p.toArray(new Integer[p.size()]);
		final int[] path = new int[objs.length];
		for (int i = 0; i < objs.length; i++)
			path[i] = objs[i].intValue();
		return path;
	}

	/** {@inheritDoc}
	 * <p>It returns false if {@code child} is not a {@link TreeNode}.
	 */
	public boolean isSelected(Object child) {
		return child instanceof TreeNode && super.isSelected(child);
	}

	/** {@inheritDoc}
	 * <p>It returns false if {@code child} is not a {@link TreeNode}.
	 */
	public boolean removeFromSelection(Object child) {
		return child instanceof TreeNode && super.removeFromSelection(child);
	}

	/** {@inheritDoc}
	 * <p>It returns false if {@code child} is not a {@link TreeNode}.
	 */
	public boolean isObjectOpened(Object child) {
		return child instanceof TreeNode && super.isObjectOpened(child);
	}

	/** {@inheritDoc}
	 * <p>It returns false if {@code child} is not a {@link TreeNode}.
	 */
	public boolean removeOpenObject(Object child) {
		return child instanceof TreeNode && super.removeOpenObject(child);
	}

	/** Sorts the children of every node, recursively, and fires a
	 * {@link TreeDataEvent#STRUCTURE_CHANGED} event.
	 *
	 * <p>It calls {@link #beforeSort} and {@link #afterSort} so the selected
	 * and open nodes stay selected and open at their new paths. To keep the
	 * old paths instead, override {@link #beforeSort} to return null; to clear
	 * the selection, override it to clear {@link #_selection} and return null.
	 *
	 * @param cmpr the comparator that decides the order; it receives the nodes
	 * @param ascending kept for {@link #getSortDirection}; the order comes
	 * from {@code cmpr}
	 */
	public void sort(Comparator<TreeNode<E>> cmpr, final boolean ascending) {
		_sorting = cmpr;
		_sortDir = ascending;
		TreeNode<E> root = getRoot();
		if (root != null) {
			final Object ctx = beforeSort();
			sort0(root, cmpr);
			afterSort(ctx); //before firing event
			fireEvent(TreeDataEvent.STRUCTURE_CHANGED, null, 0, 0);
		}
	}

	/** Sorts again with the comparator and direction of the last
	 * {@link #sort(Comparator, boolean)}.
	 * @throws UiException if no comparator is set, that is,
	 * {@link #sort(Comparator, boolean)} was never called or was last called
	 * with null
	 */
	public void sort() {
		if (_sorting == null)
			throw new UiException("The sorting comparator is not assigned, please use sort(Comparator cmpr, final boolean ascending)");
		sort(_sorting, _sortDir);
	}

	@SuppressWarnings("rawtypes")
	private void sort0(TreeNode<E> node, Comparator<TreeNode<E>> cmpr) {
		if (node.getChildren() == null)
			return;
		if (node instanceof DefaultTreeNode)
			((TreeNodeChildrenList) node.getChildren()).treeSort(cmpr);
		else
			Collections.sort(node.getChildren(), cmpr);
		for (TreeNode<E> child : node.getChildren())
			sort0(child, cmpr);
	}

	/** Returns "ascending" or "descending" if {@code cmpr} equals the
	 * comparator of the last {@link #sort(Comparator, boolean)}, according to
	 * its {@code ascending} argument; otherwise "natural".
	 */
	public String getSortDirection(Comparator<TreeNode<E>> cmpr) {
		if (Objects.equals(_sorting, cmpr))
			return _sortDir ? "ascending" : "descending";
		return "natural";
	}

	/** Returns a copy of this model, as {@link AbstractTreeModel#clone} does,
	 * with a deep copy of the tree as its root. The copied root is given this
	 * model, not the copy, with {@link TreeNode#setModel}, so changes to the
	 * copied nodes notify this model.
	 * <p>This class does not implement {@link Cloneable}, so it throws
	 * {@link InternalError} unless a subclass implements it.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		final DefaultTreeModel clone = (DefaultTreeModel) super.clone();
		final TreeNode cloneRoot = (TreeNode) getRoot().clone();
		cloneRoot.setModel(this);
		clone.setRootDirectly(cloneRoot);
		return clone;
	}
}
