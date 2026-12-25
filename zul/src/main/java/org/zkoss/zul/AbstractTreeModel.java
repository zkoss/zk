/* AbstractTreeModel.java

	Purpose:
		
	Description:
		
	History:
		Aug 10 2007, Created by Jeff Liu

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
 */
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.io.Serializables;
import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.event.PagingEvent;
import org.zkoss.zul.event.PagingListener;
import org.zkoss.zul.event.TreeDataEvent;
import org.zkoss.zul.event.TreeDataListener;
import org.zkoss.zul.ext.Openable;
import org.zkoss.zul.ext.Selectable;
import org.zkoss.zul.ext.SelectionControl;
import org.zkoss.zul.ext.TreeOpenableModel;
import org.zkoss.zul.ext.TreeSelectableModel;

/**
 * A skeletal implementation of {@link TreeModel} that also keeps the
 * selection, the open state and the paging state of the tree.
 *
 * <p>A subclass implements {@link #isLeaf}, {@link #getChild(Object, int)}
 * and {@link #getChildCount}, and calls {@link #fireEvent} after it changes
 * its data, so the {@link Tree} that uses the model updates itself. For a
 * tree whose nodes are all in memory, {@link DefaultTreeModel} is ready to
 * use; extend this class to load the nodes of a huge tree on demand.
 *
 * <p>The selection and the open state are kept as paths of indexes from the
 * root ({@link TreeSelectableModel} and {@link TreeOpenableModel}), so they
 * do not depend on the node objects. When an event that carries the
 * affected path adds or removes a node, the stored paths are shifted by one
 * position for the first affected path of the event; an event that adds or
 * removes several nodes at once leaves the stored paths after the first one
 * misaligned. {@link Selectable} and {@link Openable} give the same
 * state by node objects; the methods that take a node look it up with
 * {@link #getPath}, which searches the whole tree unless a subclass
 * overrides it. The selection starts empty, in single selection mode, and
 * no node is open.
 *
 * <p>The paging state ({@link PageableModel}) starts with a page size and an
 * active page of -1, which means the model does not page the nodes until
 * the tree or the application sets them.
 *
 * <p>When the model is serialized, only the listeners that are serializable
 * are kept. The model's own path-shifting listener is not one of them, so a
 * deserialized model no longer shifts the stored paths or resets the cached
 * page count.
 *
 * @author jumperchen
 * @author tomyeh
 * @since 3.0.0
 */
public abstract class AbstractTreeModel<E> implements TreeModel<E>, TreeSelectableModel, TreeOpenableModel,
		Selectable<E>, Openable<E>, java.io.Serializable, PageableModel {

	private static final Logger log = LoggerFactory.getLogger(AbstractTreeModel.class);

	private E _root;
	private transient List<TreeDataListener> _listeners = new LinkedList<TreeDataListener>();
	private transient List<PagingListener> _pagingListeners = new ArrayList<PagingListener>();
	/** The paths of the selected nodes, in selection order. */
	protected Set<Path> _selection = new LinkedHashSet<Path>();
	/** The paths of the open nodes, in the order they were opened. */
	protected Set<Path> _opens = new LinkedHashSet<Path>();
	private boolean _multiple;

	private SelectionControl<E> _ctrl;

	/** {@inheritDoc}
	 * @see #getSelectionControl
	 */
	public void setSelectionControl(SelectionControl ctrl) {
		_ctrl = ctrl;
	}

	/** {@inheritDoc}
	 * <p>Default: an instance of the class named by the library property
	 * {@code org.zkoss.zul.AbstractTreeModel.DefaultSelectionControl.class},
	 * created with this model as the only constructor argument, or a
	 * {@link DefaultSelectionControl} if the property is not set. If the class
	 * cannot be instantiated, a {@link DefaultSelectionControl} is used
	 * without any error.
	 * <pre>{@code
	 * <library-property>
	 *     <name>org.zkoss.zul.AbstractTreeModel.DefaultSelectionControl.class</name>
	 *     <value>com.foo.MySelectionControl</value>
	 * </library-property>
	 * }</pre>
	 */
	public SelectionControl getSelectionControl() {
		return _ctrl;
	}

	/**
	 * Creates a model with the given root. The root is not shown as an item:
	 * its children are the top-level items of the tree.
	 *
	 * <p>It adds a {@link TreeDataListener} of its own that shifts the stored
	 * selection and open paths when nodes are added or removed, and resets
	 * the cached page count on every event. It also creates the selection
	 * control; see {@link #getSelectionControl}.
	 *
	 * @param root the root of the tree
	 */
	public AbstractTreeModel(E root) {
		_root = root;
		//ZK-2611: only for TreeDataEvent.INTERVAL_REMOVED and INTERVAL_ADDED:
		addTreeDataListener(new TreeDataListener() {
			public void onChange(TreeDataEvent event) {
				updatePath(event);
				invalidatePageCount();
			}
		});
		_ctrl = createDefaultSelectionControl();
	}

	/** Returns the live list of listeners, including the one this model adds
	 * for itself in the constructor. Changing the list changes the listeners.
	 */
	public List<TreeDataListener> getTreeDataListeners() {
		return _listeners;
	}

	private SelectionControl<E> createDefaultSelectionControl() {
		String clznm = Library.getProperty("org.zkoss.zul.AbstractTreeModel.DefaultSelectionControl.class");
		if (clznm != null) {
			try {
				return (SelectionControl<E>) Classes.newInstanceByThread(clznm, new Class[] { AbstractTreeModel.class },
						new Object[] { this });
			} catch (Exception e) {
				UiException.Aide.wrap(e, "Can't initialize SelectionControl");
			}
		}
		return new DefaultSelectionControl<>(this);
	}

	private void updatePath(TreeDataEvent event) {
		final int type = event.getType();
		final int[] affectedPath = event.getAffectedPath();
		if (affectedPath == null || affectedPath.length < 1)
			return;
		switch (type) {
		case TreeDataEvent.INTERVAL_REMOVED:
			internalDataChange(_opens, affectedPath, true);
			internalDataChange(_selection, affectedPath, true);
			break;
		case TreeDataEvent.INTERVAL_ADDED:
			internalDataChange(_opens, affectedPath, false);
			internalDataChange(_selection, affectedPath, false);
			break;
		}
	}

	private void internalDataChange(Set<Path> openOrSelect, int[] affectedPath, boolean isRemoved) {
		List<Path> list = new LinkedList<Path>(openOrSelect);
		int update = isRemoved ? -1 : 1;
		for (Iterator<Path> it = list.iterator(); it.hasNext();) {
			Path p = it.next();
			// p.verifyPrefix should be execute anyway
			if (p.verifyPrefix(affectedPath, update) && isRemoved) {
				it.remove();
			}
		}
		openOrSelect.clear();
		openOrSelect.addAll(list);
	}

	/**
	 * Returns the root of the tree model, given to the constructor.
	 */
	public E getRoot() {
		return _root;
	}

	void setRootDirectly(E root) {
		_root = root;
	}

	/**
	 * Fires a {@link TreeDataEvent} to all listeners.
	 *
	 * <p>The listeners of a tree update the tree, so call this method only
	 * where the desktop of the tree can be accessed, such as in an event
	 * listener.
	 *
	 * @param evtType the event type, one of the constants of
	 * {@link TreeDataEvent}, such as {@link TreeDataEvent#CONTENTS_CHANGED}
	 * @param path the path of the parent node for
	 * {@link TreeDataEvent#CONTENTS_CHANGED}, {@link TreeDataEvent#INTERVAL_ADDED}
	 * and {@link TreeDataEvent#INTERVAL_REMOVED}; of the node itself for
	 * {@link TreeDataEvent#SELECTION_CHANGED} and {@link TreeDataEvent#OPEN_CHANGED};
	 * null for {@link TreeDataEvent#STRUCTURE_CHANGED} and
	 * {@link TreeDataEvent#MULTIPLE_CHANGED}
	 * @param indexFrom the index of the first changed child
	 * @param indexTo the index of the last changed child
	 * @since 6.0.0
	 */
	public void fireEvent(int evtType, int[] path, int indexFrom, int indexTo) {
		final TreeDataEvent evt = new TreeDataEvent(this, evtType, path, indexFrom, indexTo);
		for (TreeDataListener l : _listeners)
			l.onChange(evt);
	}

	/**
	 * Fires a {@link TreeDataEvent} like {@link #fireEvent(int, int[], int, int)},
	 * with the path of the added or removed node. Use it for
	 * {@link TreeDataEvent#INTERVAL_ADDED} and
	 * {@link TreeDataEvent#INTERVAL_REMOVED}, so this model can shift the
	 * stored selection and open paths.
	 *
	 * @param evtType the event type
	 * @param path the path of the parent node
	 * @param indexFrom the index of the first changed child
	 * @param indexTo the index of the last changed child
	 * @param affectedPath the path of the added or removed node
	 * @since 7.0.5
	 */
	public void fireEvent(int evtType, int[] path, int indexFrom, int indexTo, int[] affectedPath) {
		final TreeDataEvent evt = new TreeDataEvent(this, evtType, path, indexFrom, indexTo, affectedPath);
		for (TreeDataListener l : _listeners)
			l.onChange(evt);
	}

	/**
	 * Fires a {@link TreeDataEvent} like {@link #fireEvent(int, int[], int, int)},
	 * with the paths of several removed nodes.
	 *
	 * @param evtType the event type
	 * @param path the path of the parent node
	 * @param indexFrom the index of the first changed child
	 * @param indexTo the index of the last changed child
	 * @param affectedPaths the paths of the removed nodes
	 * @since 10.0.0
	 */
	public void fireEvent(int evtType, int[] path, int indexFrom, int indexTo, int[][] affectedPaths) {
		final TreeDataEvent evt = new TreeDataEvent(this, evtType, path, indexFrom, indexTo, affectedPaths);
		for (TreeDataListener l : _listeners)
			l.onChange(evt);
	}

	/**
	 * Fires a {@link TreeDataEvent#SELECTION_CHANGED} event to all listeners
	 * after the selection of the node at the given path changed.
	 *
	 * @param path the path of the node whose selection changed
	 * @since 6.0.0
	 */
	protected void fireSelectionChanged(int[] path) {
		final TreeDataEvent evt = new TreeDataEvent(this, TreeDataEvent.SELECTION_CHANGED, path, 0, 1);
		for (TreeDataListener l : _listeners)
			l.onChange(evt);
	}

	/**
	 * Fires a {@link TreeDataEvent#OPEN_CHANGED} event to all listeners after
	 * the open state of the node at the given path changed.
	 *
	 * @param path the path of the node whose open state changed
	 * @since 6.0.0
	 */
	protected void fireOpenChanged(int[] path) {
		final TreeDataEvent evt = new TreeDataEvent(this, TreeDataEvent.OPEN_CHANGED, path, 0, 1);
		for (TreeDataListener l : _listeners)
			l.onChange(evt);
	}

	/**
	 * Returns the index of the child in the parent, or -1 if it is not a
	 * child of the parent.
	 * <p>
	 * The default implementation compares {@code child} with each child of
	 * {@code parent}, read with {@link #getChild(Object, int)}, by
	 * {@link Object#equals}. Override it if you have a faster way.
	 * 
	 * @param parent
	 *            a node in the tree, obtained from this data source
	 * @param child
	 *            the node we are interested in
	 * @return the index of the child in the parent, or -1 if child is not a
	 *         child of parent
	 * @since 5.0.6
	 */
	public int getIndexOfChild(E parent, E child) {
		final int cnt = getChildCountOptimized(parent);
		for (int j = 0; j < cnt; ++j)
			if (Objects.equals(child, getChild(parent, j)))
				return j;
		return -1;
	}

	/** {@inheritDoc}
	 * <p>It walks from the root with {@link #getChild(Object, int)}. An empty
	 * path returns the root. It returns null if an index of the path is
	 * negative or greater than the number of children of its parent; an index
	 * equal to that number is passed to {@link #getChild(Object, int)}.
	 */
	public E getChild(int[] path) {
		E node = getRoot();
		for (int childCount = 0, i = 0; i < path.length && node != null; i++) {
			if (path[i] < 0 || path[i] > (childCount = getChildCountOptimized(node)))
				return null;
			node = getChild(node, path[i]);
		}
		return node;
	}

	private int getChildCountOptimized(E parent) {
		return isLeaf(parent) ? 0 : getChildCount(parent);
	}

	/**
	 * Returns the path from the root to the specified child.
	 * This implementation searches the whole tree depth-first, comparing the
	 * nodes by {@link Object#equals}; override it if you have a faster way.
	 * @param child the node to look for
	 * @return the path, or an empty array if {@code child} is the root or is
	 * not found
	 * @since 6.0.0
	 */
	public int[] getPath(E child) {
		final List<Integer> path = new ArrayList<Integer>();
		dfSearch(path, getRoot(), child);

		final int[] ipath = new int[path.size()];
		for (int j = 0; j < ipath.length; j++)
			ipath[j] = path.get(j);
		return ipath;
	}

	private boolean dfSearch(List<Integer> path, E node, E target) {
		if (node.equals(target))
			return true;

		for (int i = 0, size = getChildCountOptimized(node); i < size; i++)
			if (dfSearch(path, getChild(node, i), target)) {
				path.add(0, Integer.valueOf(i));
				return true;
			}
		return false;
	}

	public void addTreeDataListener(TreeDataListener l) {
		_listeners.add(l);
	}

	public void removeTreeDataListener(TreeDataListener l) {
		_listeners.remove(l);
	}

	/** {@inheritDoc}
	 * <p>On a change, it fires a {@link TreeDataEvent#MULTIPLE_CHANGED} event.
	 * When it switches to single selection mode with more than one node
	 * selected, it keeps only the first one (in selection order) and fires a
	 * {@link TreeDataEvent#SELECTION_CHANGED} event for each node it deselects.
	 */
	public void setMultiple(boolean multiple) {
		if (_multiple != multiple) {
			_multiple = multiple;
			fireEvent(TreeDataEvent.MULTIPLE_CHANGED, null, -1, -1);

			if (!multiple && _selection.size() > 1) {
				final List<Path> sels = new LinkedList<Path>();
				sels.addAll(_selection);
				final Path sel = sels.remove(0);
				_selection.clear();
				_selection.add(sel);

				for (final Path path : sels)
					fireSelectionChanged(path.path);
			}
		}
	}

	public boolean isMultiple() {
		return _multiple;
	}

	// TreeSelectableModel

	public boolean addSelectionPath(int[] path) {
		if (path != null && path.length > 0) {
			final int[][] paths = new int[1][path.length];
			paths[0] = path;
			return addSelectionPaths(paths);
		}
		return false;
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link TreeDataEvent#SELECTION_CHANGED} event for each
	 * added path. In single selection mode, only the first non-null path is
	 * used, and it replaces the current selection.
	 */
	public boolean addSelectionPaths(int[][] paths) {
		boolean added = false;
		final int len = paths != null ? paths.length : 0;
		final boolean multiple = isMultiple();
		for (int j = 0; j < len; ++j)
			if (paths[j] != null) {
				final Path path = new Path(paths[j]);
				if (multiple) {
					if (_selection.add(path)) {
						added = true;
						fireSelectionChanged(path.path);
					}
				} else {
					if (!_selection.contains(path)) {
						added = true;
						clearSelection();
						_selection.add(path);
						fireSelectionChanged(path.path);
					}
					break;
				}
			}
		return added;
	}

	public boolean removeSelectionPath(int[] path) {
		if (path != null && path.length > 0) {
			final int[][] paths = new int[1][path.length];
			paths[0] = path;
			return removeSelectionPaths(paths);
		}
		return false;
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link TreeDataEvent#SELECTION_CHANGED} event for each
	 * removed path. In single selection mode, only the first path is used.
	 */
	public boolean removeSelectionPaths(int[][] paths) {
		boolean found = false;
		final int len = paths != null ? paths.length : 0;
		for (int j = 0; j < len && !_selection.isEmpty(); ++j) {
			final Path path = new Path(paths[j]);
			if (_selection.remove(path)) {
				found = true;
				fireSelectionChanged(path.path);
			}
			if (!isMultiple())
				break;
		}
		return found;
	}

	public boolean isPathSelected(int[] path) {
		return path != null && _selection.contains(new Path(path));
	}

	public int[] getSelectionPath() {
		return _selection.isEmpty() ? null : _selection.iterator().next().path;
	}

	public int[][] getSelectionPaths() {
		if (_selection.isEmpty())
			return null;

		final int[][] paths = new int[_selection.size()][];
		int j = 0;
		for (final Path path : _selection)
			paths[j++] = path.path;
		return paths;
	}

	public int getSelectionCount() {
		return _selection.size();
	}

	public boolean isSelectionEmpty() {
		return _selection.isEmpty();
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link TreeDataEvent#SELECTION_CHANGED} event for each
	 * deselected path.
	 */
	public void clearSelection() {
		if (!_selection.isEmpty()) {
			final int[][] paths = getSelectionPaths();
			if (paths != null) {
				_selection.clear();
				for (int j = 0; j < paths.length; ++j)
					fireSelectionChanged(paths[j]);
			}
		}
	}

	public boolean addOpenPath(int[] path) {
		if (path != null && path.length > 0) {
			final int[][] paths = new int[1][path.length];
			paths[0] = path;
			return addOpenPaths(paths);
		}
		return false;
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link TreeDataEvent#OPEN_CHANGED} event for each added
	 * path.
	 */
	public boolean addOpenPaths(int[][] paths) {
		boolean added = false;
		final int len = paths != null ? paths.length : 0;
		for (int j = 0; j < len; ++j) {
			if (paths[j] != null) {
				final Path path = new Path(paths[j]);
				if (_opens.add(path)) {
					added = true;
					fireOpenChanged(path.path);
				}
			}
		}
		return added;
	}

	public boolean removeOpenPath(int[] path) {
		if (path != null && path.length > 0) {
			final int[][] paths = new int[1][path.length];
			paths[0] = path;
			return removeOpenPaths(paths);
		}
		return false;
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link TreeDataEvent#OPEN_CHANGED} event for each removed
	 * path.
	 */
	public boolean removeOpenPaths(int[][] paths) {
		boolean found = false;
		final int len = paths != null ? paths.length : 0;
		for (int j = 0; j < len && !_opens.isEmpty(); ++j) {
			final Path path = new Path(paths[j]);
			if (_opens.remove(path)) {
				found = true;
				fireOpenChanged(path.path);
			}
		}
		return found;
	}

	public boolean isPathOpened(int[] path) {
		return path != null && _opens.contains(new Path(path));
	}

	public int[] getOpenPath() {
		return _opens.isEmpty() ? null : _opens.iterator().next().path;
	}

	public int[][] getOpenPaths() {
		if (_opens.isEmpty())
			return null;

		final int[][] paths = new int[_opens.size()][];
		int j = 0;
		for (final Path path : _opens)
			paths[j++] = path.path;
		return paths;
	}

	public int getOpenCount() {
		return _opens.size();
	}

	public boolean isOpenEmpty() {
		return _opens.isEmpty();
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link TreeDataEvent#OPEN_CHANGED} event for each closed
	 * path.
	 */
	public void clearOpen() {
		if (!_opens.isEmpty()) {
			final int[][] paths = getOpenPaths();
			if (paths != null) {
				_opens.clear();
				for (int j = 0; j < paths.length; ++j)
					fireOpenChanged(paths[j]);
			}
		}
	}

	/** Saves the selection and open states before the model is sorted, so
	 * {@link #afterSort} can restore them to the same nodes rather than to
	 * the same paths. {@link DefaultTreeModel#sort} calls both.
	 * <p>Default: returns the selected and open nodes, read with
	 * {@link #getChild(int[])}.
	 * @return the saved states, passed to {@link #afterSort}; a subclass may
	 * return null to keep the paths unchanged
	 * @since 6.0.0
	 */
	protected Object beforeSort() {
		final States<E> states = new States<E>();
		for (final Path path : _selection)
			states.selection.add(getChild(path.path));
		for (final Path path : _opens)
			states.opens.add(getChild(path.path));
		return states;
	}

	/** Restores the selection and open states saved by {@link #beforeSort},
	 * by looking up the new path of each saved node with {@link #getPath}.
	 * It fires no event; it does nothing if {@code ctx} was not returned by
	 * the default {@link #beforeSort}.
	 * @param ctx the value returned by {@link #beforeSort}
	 * @since 6.0.0
	 */
	protected void afterSort(Object ctx) {
		if (ctx instanceof States) {
			@SuppressWarnings("unchecked")
			final States<E> states = (States) ctx;
			_selection.clear();
			for (final E node : states.selection)
				_selection.add(new Path(getPath(node)));
			_opens.clear();
			for (final E node : states.opens)
				_opens.add(new Path(getPath(node)));
		}
	}

	/** {@inheritDoc}
	 * <p>It returns a new set of the selected nodes, read with
	 * {@link #getChild(int[])}; later changes are not reflected.
	 */
	public Set<E> getSelection() {
		final Set<E> selected = new LinkedHashSet<E>();
		int[][] paths = getSelectionPaths();
		if (paths != null)
			for (int i = 0; i < paths.length; i++)
				selected.add(getChild(paths[i]));
		return selected;
	}

	/** {@inheritDoc}
	 * <p>It clears the selection and adds each node with
	 * {@link #addToSelection}, firing the events of both, even if the nodes
	 * are already the selected ones. In single selection mode, the last node
	 * that is found stays selected.
	 */
	public void setSelection(Collection<? extends E> selection) {
		if (isSelectionChanged(selection)) {
			clearSelection();
			for (final E node : selection)
				addToSelection(node);
		}
	}

	private boolean isSelectionChanged(Collection<? extends E> selection) {
		if (_selection.size() != selection.size())
			return true;

		for (final E e : selection)
			if (!_selection.contains(e))
				return true;
		return false;
	}

	/** {@inheritDoc}
	 * <p>The node is looked up with {@link #getPath}; the root is never
	 * selected.
	 */
	@SuppressWarnings("unchecked")
	public boolean isSelected(Object child) {
		final int[] path = getPath((E) child);
		if (path != null && path.length > 0)
			return isPathSelected(path);
		return false;
	}

	/** {@inheritDoc}
	 * <p>The node is looked up with {@link #getPath} and selected with
	 * {@link #addSelectionPath}. It returns false for the root or a node that
	 * is not found.
	 */
	public boolean addToSelection(E child) {
		final int[] path = getPath(child);
		if (path != null && path.length > 0)
			return addSelectionPath(path);
		return false;
	}

	/** {@inheritDoc}
	 * <p>The node is looked up with {@link #getPath} and deselected with
	 * {@link #removeSelectionPath}.
	 */
	@SuppressWarnings("unchecked")
	public boolean removeFromSelection(Object child) {
		final int[] path = getPath((E) child);
		if (path != null && path.length > 0)
			return removeSelectionPath(path);
		return false;
	}

	/** {@inheritDoc}
	 * <p>It returns a new set of the open nodes, read with
	 * {@link #getChild(int[])}; later changes are not reflected.
	 */
	public Set<E> getOpenObjects() {
		final Set<E> opened = new LinkedHashSet<E>();
		int[][] paths = getOpenPaths();
		if (paths != null)
			for (int i = 0; i < paths.length; i++)
				opened.add(getChild(paths[i]));
		return opened;
	}

	/** {@inheritDoc}
	 * <p>It closes every node with {@link #clearOpen} and opens each given
	 * node with {@link #addOpenObject}, firing the events of both.
	 */
	public void setOpenObjects(Collection<? extends E> opened) {
		clearOpen();
		for (final E node : opened)
			addOpenObject(node);
	}

	/** {@inheritDoc}
	 * <p>The node is looked up with {@link #getPath}; the root is never
	 * reported open.
	 */
	@SuppressWarnings("unchecked")
	public boolean isObjectOpened(Object child) {
		final int[] path = getPath((E) child);
		if (path != null && path.length > 0)
			return isPathOpened(path);
		return false;
	}

	/** {@inheritDoc}
	 * <p>The node is looked up with {@link #getPath} and opened with
	 * {@link #addOpenPath}. It returns false for the root or a node that is
	 * not found.
	 */
	public boolean addOpenObject(E child) {
		final int[] path = getPath(child);
		if (path != null && path.length > 0)
			return addOpenPath(path);
		return false;
	}

	/** {@inheritDoc}
	 * <p>The node is looked up with {@link #getPath} and closed with
	 * {@link #removeOpenPath}.
	 */
	@SuppressWarnings("unchecked")
	public boolean removeOpenObject(Object child) {
		final int[] path = getPath((E) child);
		if (path != null && path.length > 0)
			return removeOpenPath(path);
		return false;
	}

	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		Serializables.smartWrite(s, _listeners);
		Serializables.smartWrite(s, _pagingListeners);
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		_listeners = new LinkedList<TreeDataListener>();
		_pagingListeners = new ArrayList<PagingListener>();
		Serializables.smartRead(s, _listeners);
		Serializables.smartRead(s, _pagingListeners);
	}

	/** Returns a copy of this model with new sets holding the same
	 * {@link Path} objects as the selection and open paths of this model; this
	 * model still shifts those shared paths in place when nodes are added or
	 * removed. The copy has no listeners at all, including the one that shifts
	 * the stored paths. Other fields are copied shallowly.
	 * <p>It works only if the subclass implements {@link Cloneable};
	 * otherwise it throws {@link InternalError}.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		final AbstractTreeModel clone;
		try {
			clone = (AbstractTreeModel) super.clone();
		} catch (CloneNotSupportedException e) {
			throw new InternalError();
		}

		clone._listeners = new LinkedList<TreeDataListener>();
		clone._pagingListeners = new ArrayList<PagingListener>();
		clone._opens = new LinkedHashSet<Path>(_opens);
		clone._selection = new LinkedHashSet<Path>(_selection);
		return clone;
	}

	/** A path of a node: the index of each node from the top-level node down
	 * to the node itself, as stored in {@link #_selection} and
	 * {@link #_opens}. Two paths are equal if their indexes are equal; they
	 * are ordered index by index, a shorter prefix first.
	 * <p>The array is not copied, and the model changes its items when nodes
	 * are added or removed before the node.
	 * @since 6.0.0
	 */
	@SuppressWarnings("ComparableType") // the raw Comparable is protected API; compareTo rejects anything but a Path
	protected static class Path implements java.io.Serializable, Comparable {
		/** The indexes of the path. */
		public final int[] path;

		/** Creates a path that uses the given array directly.
		 * @param path the indexes of the path
		 */
		protected Path(int[] path) {
			this.path = path;
		}

		/** Creates a path with a copy of the indexes of the given path.
		 * @param p the path to copy
		 */
		protected Path(Path p) {
			int length = p.path.length;
			this.path = new int[length];
			for (int i = 0; i < length; i++) {
				this.path[i] = p.path[i];
			}
		}

		public int hashCode() {
			return Objects.hashCode(path);
		}

		public boolean equals(Object o) {
			return o instanceof Path && Objects.equals(path, ((Path) o).path);
		}

		/** Compares the indexes one by one; if one path is a prefix of the
		 * other, the shorter one comes first.
		 * @throws WrongValueException if {@code o} is not a {@code Path}
		 */
		public int compareTo(Object o) {
			if (!(o instanceof Path))
				throw new WrongValueException(o + " is not Path object");
			int length = path.length;
			Path toCompared = (Path) o;
			int[] toPath = toCompared.path;
			int toLength = toCompared.path.length;

			int smaller = (length < toLength ? length : toLength);
			for (int i = 0; i < smaller; i++) {
				if (path[i] != toPath[i])
					return path[i] - toPath[i];
			}
			return length - toLength;
		}

		private boolean verifyPrefix(int[] path) {
			return verifyPrefix(path, 0);
		}

		/**
		 * Test if this object's path match the given path when removal or addition,
		 * and there are three situations:
		 * 1. if this.path is fully matched, then it should be removed or updated
		 * 2. if this.path match the given path except the last digit, they are
		 * sibling, and we have to update the value by "update"
		 * value of update:
		 * 0 -> not update
		 * 1 -> add one if behind prefix path (when model added)
		 * -1 -> remove one if behind prefix path (when model removed
		 * 3. if it failed matching before last digit, they are not sibling,
		 * and just ignore this.path
		 * 
		 * Note: Because it will update this.path, be careful to use this function.
		 * @param path the path to be matched
		 * @param update 
		 * @return boolean
		 * @since 7.0.5
		 */
		private boolean verifyPrefix(int[] path, int update) {
			if (path.length > this.path.length)
				return false;
			int i = 0;
			for (; i < path.length; i++) {
				if (path[i] != this.path[i])
					break;
			}

			if (i == path.length) { //fully match prefix, should be removed
				if (update == 1)
					this.path[i - 1] += update;
				return true;
			} else if (i == path.length - 1) { //different on last digit, sibling
				if (this.path[i] > path[i])
					this.path[i] += update;
				return false;
			} else {
				return false;
			}
		}

		public String toString() {
			String result = "[";
			for (int i = 0; i < path.length; i++) {
				result += path[i] + ", ";
			}
			result = result.substring(0, result.length() - 2) + "]";
			return result;
		}
	}

	private static class States<E> {
		private final Set<E> selection = new LinkedHashSet<E>();
		private final Set<E> opens = new LinkedHashSet<E>();
	}

	private int _pageSize = -1;
	private int _activePage = -1;
	private int _pageCount = -1; // pending calculation

	/** {@inheritDoc}
	 * <p>Default: -1, meaning the model is not paged.
	 */
	public int getPageSize() {
		return _pageSize;
	}

	/** {@inheritDoc}
	 * <p>When the page size grows, the active page is moved back to the last
	 * page if it is now beyond it. On a change, the paging listeners are
	 * notified with a {@link PagingEvent} named
	 * {@link PageableModel#INTERNAL_EVENT}. An exception thrown by a listener
	 * is logged, not thrown.
	 * @param size the number of nodes per page; use a positive number (0 is
	 * accepted, but {@link #getPageCount} then throws
	 * {@link ArithmeticException} for a non-empty tree)
	 * @throws WrongValueException if {@code size} is negative
	 */
	public void setPageSize(int size) throws WrongValueException {
		if (size < 0) {
			throw new WrongValueException("expecting positive non zero value, got: " + size);
		}
		
		if (_pageSize == size) return;
		
		int oldPageSize = _pageSize;
		_pageSize = size;
		invalidatePageCount(); //need to invalidate cached value first since we're calling getPageCount() below
		
		//ZK-3173: increased page size might causes active page to exceed page count
		//need to correct the active page value before sending out paging event
		if (size > oldPageSize) {
			if (_activePage > 0) {
				int maxPageIndex = getPageCount() - 1;
				if (_activePage > maxPageIndex) {
					_activePage = maxPageIndex;
				}
			}
		}
		
		for (PagingListener p : _pagingListeners) {
			try {
				p.onEvent(new PagingEvent(PageableModel.INTERNAL_EVENT, null, this, _activePage));
			} catch (Exception e) {
				log.warn("Failed to publish internal paging event", e);
			}
		}
	}

	/**
	 * {@inheritDoc}
	 * <p>It counts the nodes the tree can show: the children of the root,
	 * plus the children of every open node, recursively. It walks the tree
	 * each time it is called and looks up the path of each node with
	 * {@link #getPath}, which is slow for a large tree; override it if you
	 * have a faster way.
	 *
	 * @return the number of nodes, or 0 if the root has no children
	 * @since 10.0.0
	 */
	public int getTotalSize() {
		return getChildNodeCount(_root);
	}

	/**
	 * {@inheritDoc}
	 * <p>It is computed from {@link #getTotalSize}, which walks the tree, and
	 * cached until the page size changes or this model fires any
	 * {@link TreeDataEvent}. Override it if you have a faster way.
	 *
	 * @return the number of pages, or 1 if the tree is empty or the page size
	 * is negative
	 * @since 8.0.0
	 */
	public int getPageCount() {
		if (_pageCount < 1) { // dirty/invalid value, re-calculation required
			if (_root != null) {
				int count = getTotalSize();
				// no child or _pageSize is still default value -1, return one page anyway
				if (count <= 0 || _pageSize < 0) {
					_pageCount = 1;
				} else {
					int pageCount = count / _pageSize;
					if (count % _pageSize == 0) {
						_pageCount = pageCount;
					} else {
						_pageCount = pageCount + 1;
					}
				}
			} else {
				_pageCount = 1; // will always have at least one page
			}
		}
		return _pageCount;
	}

	// count the number of child nodes, will traverse into any opened child 
	// nodes, depth-first style
	private int getChildNodeCount(E node) {
		int c = getChildCount(node);
		int count = c;
		for (int i = 0; i < c; i++) {
			E child = getChild(node, i);
			if (isPathOpened(getPath(child))) {
				count += getChildNodeCount(child);
			}
		}
		return count;
	}

	//ZK-1696: set to a invalid value to trigger re-calculation when getPageCount() is called
	private void invalidatePageCount() {
		_pageCount = -1;
	}

	/** {@inheritDoc}
	 * <p>Default: -1, meaning no page has been activated yet.
	 */
	public int getActivePage() {
		return _activePage;
	}

	/** {@inheritDoc}
	 * <p>A positive value beyond the last page is changed to the last page.
	 * On a change, the paging listeners are notified with a
	 * {@link PagingEvent} named {@link PageableModel#INTERNAL_EVENT}. An
	 * exception thrown by a listener is logged, not thrown.
	 * @param pg the index of the page, starting from 0
	 * @throws WrongValueException if {@code pg} is negative
	 */
	public void setActivePage(int pg) throws WrongValueException {
		if (pg < 0) {
			throw new WrongValueException("expecting positive non zero value, got: " + pg);
		}
		if (pg > 0) {
			int pc = _pageCount == -1 ? getPageCount() : _pageCount;
			if (pg >= pc) {
				pg = pc - 1;
			}
		}
		if (_activePage == pg) return;
		
		_activePage = pg;
		for (PagingListener p : _pagingListeners) {
			try {
				p.onEvent(new PagingEvent(PageableModel.INTERNAL_EVENT, null, this, pg));
			} catch (Exception e) {
				log.warn("Failed to publish internal paging event", e);
			}
		}
	}

	private List<E> getAllNodes() {
		E root = getRoot();
		List all = new LinkedList();
		if (root != null) {
			getChildNodes(all, root);
		}
		return all;
	}

	private void getChildNodes(List<E> all, E parent) {
		for (int i = 0, j = getChildCount(parent); i < j; i++) {
			E child = getChild(parent, i);
			if (child != null) {
				all.add(child);
				getChildNodes(all, child);
			}
		}
	}

	/**
	 * The default {@link SelectionControl} of {@link AbstractTreeModel}:
	 * every node is selectable. "All" means every node of the tree except the
	 * root, open or not.
	 *
	 * <p>{@link #setSelectAll} and {@link #isSelectAll} read every node of the
	 * tree and look up the path of each one, which is slow for a large tree;
	 * set your own selection control with
	 * {@link AbstractTreeModel#setSelectionControl} in that case.
	 * @since 8.0.0
	 */
	public static class DefaultSelectionControl<E> implements SelectionControl<E> {
		private AbstractTreeModel<E> model;

		/** Creates the selection control of the given model.
		 * @param model the model whose selection is controlled
		 */
		public DefaultSelectionControl(AbstractTreeModel<E> model) {
			this.model = model;
		}

		/** Returns true: every node is selectable. */
		public boolean isSelectable(E e) {
			return true;
		}

		/** Selects every selectable node (only the last one stays selected in
		 * single selection mode), or clears the selection if {@code selectAll}
		 * is false. While selecting, it fires
		 * {@link TreeDataEvent#DISABLE_CLIENT_UPDATE} before and
		 * {@link TreeDataEvent#ENABLE_CLIENT_UPDATE} after setting the selection.
		 */
		public void setSelectAll(boolean selectAll) {
			if (selectAll) {
				List<E> all = new LinkedList<>();
				List<E> allNodes = model.getAllNodes();
				for (E o : allNodes) {
					if (isSelectable(o))
						all.add(o);
				}
				// avoid scroll into view at client side.
				model.fireEvent(TreeDataEvent.DISABLE_CLIENT_UPDATE, null, -1, -1);
				try {
					((Selectable<E>) model).setSelection(all);
				} finally {
					model.fireEvent(TreeDataEvent.ENABLE_CLIENT_UPDATE, null, -1, -1);
				}
			} else {
				((Selectable) model).clearSelection();
			}
		}

		/** Returns whether every node of the tree, except the root, is
		 * selected. It returns true for a tree without nodes.
		 */
		public boolean isSelectAll() {
			List<E> allNodes = model.getAllNodes();
			for (E o : allNodes) {
				if (isSelectable(o) && !((Selectable) model).isSelected(o))
					return false;
			}
			return true;
		}
	}

	/** {@inheritDoc}
	 * @throws NullPointerException if {@code listener} is null
	 */
	public void addPagingEventListener(PagingListener listener) {
		if (listener == null)
			throw new NullPointerException();
		_pagingListeners.add(listener);
	}

	public void removePagingEventListener(PagingListener listener) {
		_pagingListeners.remove(listener);
	}
}
