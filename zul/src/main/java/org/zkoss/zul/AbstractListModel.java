/* AbstractListModel.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug 18 15:19:43     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.io.Serializables;
import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.event.ListDataListener;
import org.zkoss.zul.event.PagingEvent;
import org.zkoss.zul.event.PagingListener;
import org.zkoss.zul.ext.Selectable;
import org.zkoss.zul.ext.SelectionControl;

/**
 * A skeletal implementation of {@link ListModel}, {@link Selectable} and
 * {@link PageableModel}.
 *
 * <p>A subclass implements {@link #getElementAt} and {@link #getSize}, and
 * calls {@link #fireEvent} after it changes its data, so the components that
 * use the model update themselves.
 *
 * <p>The selection is kept in a set created by {@link #newEmptySelection}
 * and compared with {@link Object#equals}; it starts empty and in single
 * selection mode. Every element is selectable unless another
 * {@link SelectionControl} is set with {@link #setSelectionControl}.
 * The paging state starts with a page size and an active page of -1, which
 * means the model does not page the data until a component or the
 * application sets them.
 *
 * <p>When the model is serialized, only the listeners that are serializable
 * are kept.
 *
 * @author tomyeh
 */
public abstract class AbstractListModel<E>
		implements ListModel<E>, Selectable<E>, java.io.Serializable, PageableModel {

	private static final Logger log = LoggerFactory.getLogger(AbstractListModel.class);

	private transient List<ListDataListener> _listeners = new ArrayList<ListDataListener>();
	private transient List<PagingListener> _pagingListeners = new ArrayList<PagingListener>();

	/** The current selection. */
	protected transient Set<E> _selection;
	private SelectionControl<E> _ctrl;
	private boolean _multiple;

	/** Creates a model with an empty selection, in single selection mode,
	 * with {@link DefaultSelectionControl} as its selection control.
	 */
	protected AbstractListModel() {
		_selection = newEmptySelection();
		_ctrl = new DefaultSelectionControl<E>(this);
	}

	/** Returns the live list of the listeners added by
	 * {@link #addListDataListener}. Changing the list changes the listeners.
	 */
	public List<ListDataListener> getListDataListeners() {
		return _listeners;
	}

	/**
	 * Fires a {@link ListDataEvent} to all listeners added by
	 * {@link #addListDataListener}.
	 *
	 * <p>The listeners of a component update the component, so call this
	 * method only where the desktop of those components can be accessed,
	 * such as in an event listener.
	 *
	 * @param type the event type, one of the constants of {@link ListDataEvent},
	 * such as {@link ListDataEvent#CONTENTS_CHANGED}
	 * @param index0 the lower index of the changed range, or -1 for the first
	 * element
	 * @param index1 the upper index of the changed range (inclusive), or -1
	 * for the last element
	 */
	protected void fireEvent(int type, int index0, int index1) {
		final ListDataEvent evt = new ListDataEvent(this, type, index0, index1);
		for (ListDataListener l : _listeners)
			l.onChange(evt);
	}

	/** {@inheritDoc}
	 * @throws NullPointerException if {@code l} is null
	 */
	public void addListDataListener(ListDataListener l) {
		if (l == null)
			throw new NullPointerException();
		_listeners.add(l);
	}

	/** {@inheritDoc} */
	public void removeListDataListener(ListDataListener l) {
		_listeners.remove(l);
	}

	/** {@inheritDoc}
	 * <p>The returned set is an unmodifiable view: it reflects later changes
	 * of the selection.
	 */
	public Set<E> getSelection() {
		return Collections.unmodifiableSet(_selection);
	}

	/** {@inheritDoc}
	 * <p>Nothing happens if the given elements are the same as the current
	 * selection. Otherwise a {@link ListDataEvent#SELECTION_CHANGED} event is
	 * fired, through {@link #fireSelectionEvent} with null if the new
	 * selection is empty. The elements are not checked against the data of
	 * this model.
	 * @throws IllegalArgumentException if this model is in single selection
	 * mode and {@code selection} has more than one element
	 */
	public void setSelection(Collection<? extends E> selection) {
		if (isSelectionChanged(selection)) {
			if (!_multiple && selection.size() > 1)
				throw new IllegalArgumentException("Only one selection is allowed, not " + selection);
			_selection.clear();
			_selection.addAll(selection);
			if (selection.isEmpty()) {
				fireSelectionEvent(null);
			} else
				fireEvent(ListDataEvent.SELECTION_CHANGED, -1, -1);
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

	/** {@inheritDoc} */
	public boolean isSelected(Object obj) {
		return !isSelectionEmpty() && (_selection.size() == 1 ? Objects.equals(_selection.iterator().next(), obj)
				: _selection.contains(obj));
	}

	/** {@inheritDoc} */
	public boolean isSelectionEmpty() {
		return _selection.isEmpty();
	}

	/** {@inheritDoc}
	 * <p>In single selection mode, the object replaces the current selection.
	 * The object is not checked against the data of this model, so this
	 * method returns false only if it was already selected. On a change, it
	 * calls {@link #fireSelectionEvent}.
	 */
	public boolean addToSelection(E obj) {
		if (_selection.add(obj)) {
			if (!_multiple) {
				_selection.clear();
				_selection.add(obj);
			}
			fireSelectionEvent(obj);
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	public boolean removeFromSelection(Object obj) {
		if (_selection.remove(obj)) {
			fireEvent(ListDataEvent.SELECTION_CHANGED, -1, -1);
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	public void clearSelection() {
		if (!_selection.isEmpty()) {
			_selection.clear();
			fireEvent(ListDataEvent.SELECTION_CHANGED, -1, -1);
		}
	}

	/**
	 * Fires the {@link ListDataEvent#SELECTION_CHANGED} event after an
	 * object is selected. It is called by {@link #addToSelection}, and by
	 * {@link #setSelection} with null when the new selection is empty.
	 *
	 * <p>The default implementation fires the event with index0 -1. A subclass
	 * that knows the index of the object passes it as index0 of
	 * {@link #fireEvent(int, int, int)}, so a {@link Listbox} selects the item
	 * at that index and scrolls it into view.
	 * @param e the selected object, or null
	 */
	protected void fireSelectionEvent(E e) {
		fireEvent(ListDataEvent.SELECTION_CHANGED, -1, -1);
	}

	/** Removes the given objects from the selection, and fires a
	 * {@link ListDataEvent#SELECTION_CHANGED} event if the selection changed.
	 * A subclass calls it after removing data.
	 * @param c the objects to deselect
	 */
	protected void removeAllSelection(Collection<?> c) {
		// B60-ZK-1126
		// Notify selection has been changed
		if (_selection.removeAll(c)) {
			fireEvent(ListDataEvent.SELECTION_CHANGED, -1, -1);
		}
	}

	/** Removes the selected objects that are not in the given collection,
	 * and fires a {@link ListDataEvent#SELECTION_CHANGED} event if the
	 * selection changed. A subclass calls it after removing data.
	 * @param c the objects that may stay selected
	 */
	protected void retainAllSelection(Collection<?> c) {
		// B60-ZK-1126
		// Notify selection has been changed
		if (_selection.retainAll(c)) {
			fireEvent(ListDataEvent.SELECTION_CHANGED, -1, -1);
		}
	}

	/** {@inheritDoc} */
	public boolean isMultiple() {
		return _multiple;
	}

	/** {@inheritDoc}
	 * <p>On a change, it fires a {@link ListDataEvent#MULTIPLE_CHANGED} event.
	 * When it switches to single selection mode with more than one object
	 * selected, it keeps only the first one (in selection order) and fires a
	 * {@link ListDataEvent#SELECTION_CHANGED} event.
	 */
	public void setMultiple(boolean multiple) {
		if (_multiple != multiple) {
			_multiple = multiple;
			fireEvent(ListDataEvent.MULTIPLE_CHANGED, -1, -1);

			if (!multiple && _selection.size() > 1) {
				E v = _selection.iterator().next();
				_selection.clear();
				_selection.add(v);
				fireEvent(ListDataEvent.SELECTION_CHANGED, -1, -1);
			}
		}
	}

	/** {@inheritDoc}
	 * @see #getSelectionControl
	 */
	public void setSelectionControl(SelectionControl ctrl) {
		_ctrl = ctrl;
	}

	/** {@inheritDoc}
	 * <p>Default: a {@link DefaultSelectionControl}.
	 */
	public SelectionControl getSelectionControl() {
		return _ctrl;
	}

	/**
	 * The default {@link SelectionControl} of {@link AbstractListModel}:
	 * every element is selectable.
	 *
	 * <p>{@link #setSelectAll} and {@link #isSelectAll} read every element of
	 * the model, which is slow for a huge model; set your own selection
	 * control with {@link AbstractListModel#setSelectionControl} in that case.
	 * @since 8.0.0
	 */
	public static class DefaultSelectionControl<E> implements SelectionControl<E> {
		private AbstractListModel<E> model;

		/** Creates the selection control of the given model.
		 * @param model the model whose selection is controlled
		 */
		public DefaultSelectionControl(AbstractListModel<E> model) {
			this.model = model;
		}

		/** Returns true: every element is selectable. */
		public boolean isSelectable(E e) {
			return true;
		}

		/** Selects every selectable element of the model, or clears the
		 * selection if {@code selectAll} is false. While selecting, it fires
		 * {@link ListDataEvent#DISABLE_CLIENT_UPDATE} and then
		 * {@link ListDataEvent#ENABLE_CLIENT_UPDATE}, so the component does not
		 * scroll to the selected items.
		 * @throws IllegalArgumentException if {@code selectAll} is true, the
		 * model is in single selection mode and more than one element is
		 * selectable
		 */
		public void setSelectAll(boolean selectAll) {
			if (selectAll) {
				List<E> all = new LinkedList<>();
				for (int i = 0, j = model.getSize(); i < j; i++) {
					E o = model.getElementAt(i);
					if (isSelectable(o))
						all.add(o);
				}

				// avoid scroll into view at client side.
				model.fireEvent(ListDataEvent.DISABLE_CLIENT_UPDATE, -1, -1);
				try {
					((Selectable<E>) model).setSelection(all);
				} finally {
					model.fireEvent(ListDataEvent.ENABLE_CLIENT_UPDATE, -1, -1);
				}
			} else {
				((Selectable) model).clearSelection();
			}
		}

		/** Returns whether every selectable element of the model is selected.
		 * It returns true for an empty model.
		 */
		public boolean isSelectAll() {
			for (int i = 0, j = model.getSize(); i < j; i++) {
				E o = model.getElementAt(i);
				if (isSelectable(o) && !((Selectable) model).isSelected(o))
					return false;
			}
			return true;
		}
	}

	/** Creates the empty set that holds the selection ({@link #_selection}).
	 * It is called by the constructor and by {@link #clone}.
	 * <p>Default: a {@link LinkedHashSet}, so the selection keeps the order in
	 * which the objects were selected. Override it to use another set.
	 * @return a new, empty and modifiable set
	 */
	protected Set<E> newEmptySelection() {
		return new LinkedHashSet<E>();
	}

	/** Writes {@link #_selection} when this model is serialized.
	 * <p>Default: writes the set as an object. Override it, together with
	 * {@link #readSelection}, if E is not serializable.
	 * @param s the stream to write to
	 * @throws java.io.IOException if writing fails
	 */
	protected void writeSelection(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.writeObject(_selection);
	}

	/** Reads {@link #_selection} back when this model is deserialized.
	 * <p>Default: reads the set written by {@link #writeSelection}.
	 * Override it, together with {@link #writeSelection}, if E is not
	 * serializable.
	 * @param s the stream to read from
	 * @throws java.io.IOException if reading fails
	 * @throws ClassNotFoundException if a class of the selection cannot be found
	 */
	@SuppressWarnings("unchecked")
	protected void readSelection(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		_selection = (Set<E>) s.readObject();
	}

	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		writeSelection(s);
		Serializables.smartWrite(s, _listeners);
		Serializables.smartWrite(s, _pagingListeners);
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		readSelection(s);
		_listeners = new ArrayList<ListDataListener>();
		Serializables.smartRead(s, _listeners);
		_pagingListeners = new ArrayList<PagingListener>();
		Serializables.smartRead(s, _pagingListeners);
	}

	/** Returns a copy of this model that has no listeners and a copy of the
	 * selection; the other fields are copied shallowly.
	 * <p>It works only if the subclass implements {@link Cloneable};
	 * otherwise it throws {@link InternalError}.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		final AbstractListModel clone;
		try {
			clone = (AbstractListModel) super.clone();
		} catch (CloneNotSupportedException e) {
			throw new InternalError();
		}
		clone._listeners = new ArrayList<ListDataListener>();
		clone._pagingListeners = new ArrayList<PagingListener>();
		clone._selection = clone.newEmptySelection();
		clone._selection.addAll(_selection);
		return clone;
	}

	private int _pageSize = -1;
	private int _activePage = -1;

	// Pageable // ZK-1696
	/** {@inheritDoc}
	 * <p>Default: -1, meaning the model is not paged.
	 */
	public int getPageSize() {
		return _pageSize;
	}

	/** Returns {@link #getSize}. */
	public int getTotalSize() {
		return getSize();
	}

	/** {@inheritDoc}
	 * <p>When the page size grows, the active page is moved back to the last
	 * page if it is now beyond it. On a change, the paging listeners are
	 * notified with a {@link PagingEvent} named
	 * {@link PageableModel#INTERNAL_EVENT}. An exception thrown by a listener
	 * is logged, not thrown.
	 * @param size the number of elements per page; 0 or more
	 * @throws WrongValueException if {@code size} is negative
	 */
	public void setPageSize(int size) throws WrongValueException {
		if (size < 0) {
			throw new WrongValueException("page size should >= 0");
		}
		
		if (_pageSize == size) return;
		
		int oldPageSize = _pageSize;
		_pageSize = size;
		
		//ZK-3173: increased page size might causes active page to exceed page count
		//need to correct the active page value before sending out paging event
		if (size > oldPageSize) {
			int maxPageIndex = getPageCount() - 1;
			if (_activePage > maxPageIndex) {
				_activePage = maxPageIndex;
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

	/** {@inheritDoc}
	 * <p>It is 1 if the model is empty or the page size is not positive.
	 */
	public int getPageCount() {
		int size = getSize();
		if (size > 0 && _pageSize > 0) { //_pageSize default value is -1
			int pageCount = size / _pageSize;
			if (size % _pageSize == 0) {
				return pageCount;
			} else {
				return pageCount + 1;
			}
		} else {
			return 1;
		}
	}

	/** {@inheritDoc}
	 * <p>Default: -1, meaning no page has been activated yet.
	 */
	public int getActivePage() {
		return _activePage;
	}

	/** {@inheritDoc}
	 * <p>A value beyond the last page is changed to the last page. On a change,
	 * the paging listeners are notified with a {@link PagingEvent} named
	 * {@link PageableModel#INTERNAL_EVENT}. An exception thrown by a listener
	 * is logged, not thrown.
	 * @param pg the index of the page, starting from 0
	 * @throws WrongValueException if {@code pg} is negative
	 */
	public void setActivePage(int pg) throws WrongValueException {
		if (pg < 0) {
			throw new WrongValueException("active page index should >= 0");
		}
		if (pg >= getPageCount()) {
			pg = getPageCount() - 1;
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

	/** {@inheritDoc}
	 * @throws NullPointerException if {@code l} is null
	 */
	public void addPagingEventListener(PagingListener l) {
		if (l == null)
			throw new NullPointerException();
		_pagingListeners.add(l);
	}

	public void removePagingEventListener(PagingListener l) {
		_pagingListeners.remove(l);
	}
}
