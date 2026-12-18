/* AbstractGroupsModel.java

	Purpose:
		
	Description:
		
	History:
		Tue Sep  2 08:45:01     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.zkoss.io.Serializables;
import org.zkoss.zul.event.GroupsDataEvent;
import org.zkoss.zul.event.GroupsDataListener;
import org.zkoss.zul.ext.GroupsSelectableModel;
import org.zkoss.zul.ext.Selectable;
import org.zkoss.zul.ext.SelectionControl;

/**
 * A skeletal implementation of {@link GroupsModel} and
 * {@link GroupsSelectableModel}.
 *
 * <p>A subclass implements the methods that read the groups, and calls
 * {@link #fireEvent} after it changes its data, so the components that use
 * the model update themselves.
 *
 * <p>The selection (since 6.0.0) is kept in a set created by
 * {@link #newEmptySelection} and compared with {@link Object#equals}; it
 * starts empty and in single selection mode. Every element is selectable
 * unless another {@link SelectionControl} is set with
 * {@link #setSelectionControl}; {@link #isGroupSelectable} tells whether
 * group heads and feet count when all elements are selected.
 * When the model is serialized, only the listeners that are serializable
 * are kept.
 *
 * <p>Generics:
 * <dl>
 * <dt>D</dt><dd>The class of each data</dd>
 * <dt>H</dt><dd>The class of each group header</dd>
 * <dt>F</dt><dd>The class of each group footer</dd>
 * <dt>E</dt><dd>The class of each selection. It is the common base class
 * of D, H, F. In other words, D, H and F must extend from E.</dd>
 * </dl>
 * @author tomyeh
 * @since 3.5.0
 * @see Selectable
 */
public abstract class AbstractGroupsModel<D, H, F, E>
		implements GroupsModel<D, H, F>, GroupsSelectableModel<E>, java.io.Serializable {
	private transient List<GroupsDataListener> _listeners = new LinkedList<GroupsDataListener>();

	/** The current selection. */
	protected transient Set<E> _selection;
	private boolean _multiple;
	private SelectionControl<E> _ctrl;
	private boolean _groupSelectable;

	/** Creates a model with an empty selection, in single selection mode,
	 * with {@link DefaultSelectionControl} as its selection control.
	 */
	protected AbstractGroupsModel() {
		_selection = newEmptySelection();
		_ctrl = new DefaultSelectionControl<>(this);
	}

	/** Fires a {@link GroupsDataEvent} to all listeners added by
	 * {@link #addGroupsDataListener}.
	 *
	 * <p>The listeners of a component update the component, so call this
	 * method only where the desktop of those components can be accessed,
	 * such as in an event listener.
	 *
	 * @param type the event type, one of the constants of
	 * {@link GroupsDataEvent}, such as {@link GroupsDataEvent#CONTENTS_CHANGED}
	 * @param groupIndex the index of the changed group, or -1 for a change
	 * that is not about one group. It is required by the types below
	 * {@link GroupsDataEvent#STRUCTURE_CHANGED}.
	 * @param index0 the lower index of the changed range, or -1 for the first
	 * @param index1 the upper index of the changed range (inclusive), or -1
	 * for the last
	 * @throws IllegalArgumentException if {@code type} requires a group index
	 * and {@code groupIndex} is negative
	 */
	protected void fireEvent(int type, int groupIndex, int index0, int index1) {
		final GroupsDataEvent evt = new GroupsDataEvent(this, type, groupIndex, index0, index1);
		for (GroupsDataListener l : _listeners)
			l.onChange(evt);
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

	/** {@inheritDoc}
	 * @throws NullPointerException if {@code l} is null
	 */
	public void addGroupsDataListener(GroupsDataListener l) {
		if (l == null)
			throw new NullPointerException();
		_listeners.add(l);
	}

	public void removeGroupsDataListener(GroupsDataListener l) {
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
	 * <p>Nothing happens if the given collection equals the current selection
	 * ({@link Set#equals}, so a collection that is not a {@link Set} always
	 * counts as a change). Otherwise it calls {@link #fireSelectionEvent}
	 * with the first given element, or with null if the collection is empty.
	 * The elements are not checked against the data of this model.
	 * In single selection mode the size of the given collection is not
	 * checked; it throws {@link IllegalArgumentException} only if the current
	 * selection already holds more than one element.
	 */
	public void setSelection(Collection<? extends E> selection) {
		if (!_selection.equals(selection)) {
			if (!_multiple && _selection.size() > 1)
				throw new IllegalArgumentException("Only one selection is allowed, not " + selection);
			_selection.clear();
			_selection.addAll(selection);
			if (selection.isEmpty()) {
				fireSelectionEvent(null);
			} else
				fireSelectionEvent(selection.iterator().next());
		}
	}

	/** {@inheritDoc} */
	public boolean isSelected(Object obj) {
		return _selection.contains(obj);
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
			fireEvent(GroupsDataEvent.SELECTION_CHANGED, -1, -1, -1);
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	public void clearSelection() {
		if (!_selection.isEmpty()) {
			_selection.clear();
			fireEvent(GroupsDataEvent.SELECTION_CHANGED, -1, -1, -1);
		}
	}

	/**
	 * Fires the {@link GroupsDataEvent#SELECTION_CHANGED} event after the
	 * selection is changed by {@link #addToSelection} or {@link #setSelection}.
	 *
	 * <p>The default implementation fires the event with index0 -1. A subclass
	 * can override it and pass, as index0 of
	 * {@link #fireEvent(int, int, int, int)}, the index of the item in the
	 * listbox, counting group heads and feet; the listbox then selects that item.
	 * @param e the selected object, or null if the selection was emptied
	 */
	protected void fireSelectionEvent(E e) {
		fireEvent(GroupsDataEvent.SELECTION_CHANGED, -1, -1, -1);
	}

	/** Removes the given objects from the selection, without firing any
	 * event. A subclass calls it after removing data.
	 * @param c the objects to deselect
	 */
	protected void removeAllSelection(Collection<?> c) {
		_selection.removeAll(c);
	}

	/** Removes the selected objects that are not in the given collection,
	 * without firing any event. A subclass calls it after removing data.
	 * @param c the objects that may stay selected
	 */
	protected void retainAllSelection(Collection<?> c) {
		_selection.retainAll(c);
	}

	/** {@inheritDoc} */
	public boolean isMultiple() {
		return _multiple;
	}

	/** {@inheritDoc}
	 * <p>On a change, it fires a {@link GroupsDataEvent#MULTIPLE_CHANGED}
	 * event. When it switches to single selection mode with more than one
	 * object selected, it keeps only the first one (in selection order) and
	 * fires a {@link GroupsDataEvent#SELECTION_CHANGED} event.
	 */
	public void setMultiple(boolean multiple) {
		if (_multiple != multiple) {
			_multiple = multiple;
			fireEvent(GroupsDataEvent.MULTIPLE_CHANGED, -1, -1, -1);

			if (!multiple && _selection.size() > 1) {
				E v = _selection.iterator().next();
				_selection.clear();
				_selection.add(v);
				fireEvent(GroupsDataEvent.SELECTION_CHANGED, -1, -1, -1);
			}
		}
	}

	/** {@inheritDoc}
	 * <p>Default: false. {@link Listbox#setModel(GroupsModel)} sets it from
	 * the {@code org.zkoss.zul.listbox.groupSelect} component attribute (also
	 * looked up in the ancestors of the listbox) or library property, which
	 * is false if neither is set.
	 */
	public boolean isGroupSelectable() {
		return _groupSelectable;
	}

	/** {@inheritDoc}
	 * <p>It fires no event.
	 * @see #isGroupSelectable
	 */
	public void setGroupSelectable(boolean groupSelectable) {
		_groupSelectable = groupSelectable;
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

	/**
	 * The default {@link SelectionControl} of {@link AbstractGroupsModel}:
	 * every element is selectable. "All" means every child of every group,
	 * plus the group heads and feet if {@link AbstractGroupsModel#isGroupSelectable}
	 * is true.
	 *
	 * <p>{@link #setSelectAll} and {@link #isSelectAll} read every element of
	 * the model, which is slow for a huge model; set your own selection
	 * control with {@link AbstractGroupsModel#setSelectionControl} in that case.
	 * @since 8.0.0
	 */
	public static class DefaultSelectionControl<E> implements SelectionControl<E> {
		private AbstractGroupsModel<?, ?, ?, E> model;

		/** Creates the selection control of the given model.
		 * @param model the model whose selection is controlled
		 */
		public DefaultSelectionControl(AbstractGroupsModel<?, ?, ?, E> model) {
			this.model = model;
		}

		/** Returns true: every element is selectable. */
		public boolean isSelectable(E e) {
			return true;
		}

		/** Selects all elements, or clears the selection if {@code selectAll}
		 * is false. While selecting, it fires
		 * {@link GroupsDataEvent#DISABLE_CLIENT_UPDATE} and then
		 * {@link GroupsDataEvent#ENABLE_CLIENT_UPDATE}, so the component does
		 * not scroll to the selected items.
		 */
		public void setSelectAll(boolean selectAll) {
			if (selectAll) {
				boolean isGroupSelectable = model.isGroupSelectable();
				List<E> all = new LinkedList<>();
				for (int i = 0, j = model.getGroupCount(); i < j; i++) {
					if (isGroupSelectable) {
						Object group = model.getGroup(i);
						if (isSelectable((E) group)) {
							all.add((E) group);
						}
						for (int childIndex = 0, childSize = model
								.getChildCount(i); childIndex < childSize; childIndex++) {
							Object child = model.getChild(i, childIndex);
							if (isSelectable((E) child)) {
								all.add((E) child);
							}
						}
						if (model.hasGroupfoot(i)) {
							group = model.getGroupfoot(i);
							if (isSelectable((E) group)) {
								all.add((E) group);
							}
						}
					} else {
						for (int childIndex = 0, childSize = model
								.getChildCount(i); childIndex < childSize; childIndex++) {
							Object child = model.getChild(i, childIndex);
							if (isSelectable((E) child)) {
								all.add((E) child);
							}
						}
					}
				}

				// avoid scroll into view at client side.
				model.fireEvent(GroupsDataEvent.DISABLE_CLIENT_UPDATE, -1, -1, -1);
				try {
					((Selectable<E>) model).setSelection(all);
				} finally {
					model.fireEvent(GroupsDataEvent.ENABLE_CLIENT_UPDATE, -1, -1, -1);
				}
			} else {
				((Selectable) model).clearSelection();
			}
		}

		/** Returns whether all elements are selected.
		 * It returns true for a model without groups.
		 */
		public boolean isSelectAll() {
			Selectable smodel = (Selectable) model;
			boolean isGroupSelectable = model.isGroupSelectable();
			for (int i = 0, j = model.getGroupCount(); i < j; i++) {
				if (isGroupSelectable) {
					Object group = model.getGroup(i);
					if (isSelectable((E) group) && !smodel.isSelected(group)) {
						return false;
					}
					for (int childIndex = 0, childSize = model.getChildCount(i); childIndex < childSize; childIndex++) {
						Object child = model.getChild(i, childIndex);
						if (isSelectable((E) child) && !smodel.isSelected(child)) {
							return false;
						}
					}
					if (model.hasGroupfoot(i)) {
						group = model.getGroupfoot(i);
						if (isSelectable((E) group) && !smodel.isSelected(group)) {
							return false;
						}
					}
				} else {
					for (int childIndex = 0, childSize = model.getChildCount(i); childIndex < childSize; childIndex++) {
						Object child = model.getChild(i, childIndex);
						if (isSelectable((E) child) && !smodel.isSelected(child)) {
							return false;
						}
					}
				}
			}
			return true;
		}
	}

	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		writeSelection(s);
		Serializables.smartWrite(s, _listeners);
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		readSelection(s);
		_listeners = new LinkedList<GroupsDataListener>();
		Serializables.smartRead(s, _listeners);
	}

	/** Returns a copy of this model that has no listeners and a copy of the
	 * selection; the other fields are copied shallowly.
	 * <p>It works only if the subclass implements {@link Cloneable};
	 * otherwise it throws {@link InternalError}.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		final AbstractGroupsModel clone;
		try {
			clone = (AbstractGroupsModel) super.clone();
		} catch (CloneNotSupportedException e) {
			throw new InternalError();
		}
		clone._listeners = new LinkedList<GroupsDataListener>();
		clone._selection = clone.newEmptySelection();
		clone._selection.addAll(_selection);
		return clone;
	}
}
