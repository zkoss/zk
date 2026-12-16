/* SelectEvent.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun 16 18:05:51     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import static org.zkoss.lang.Generics.cast;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;

/**
 * Represents an event caused by the user changing the selection of a component,
 * such as a listbox, a tree or a combobox, at the client.
 *
 * @param <T> the type of the selected items (components)
 * @param <E> the type of the selected objects (the data of the model)
 * 
 * @author tomyeh
 */
@SuppressWarnings("serial")
public class SelectEvent<T extends Component, E> extends Event {
	private final Set<T> _selectedItems;
	private final Set<T> _prevSelectedItems;
	private final Set<T> _unselectedItems;
	private final Set<E> _prevSelectedObjects;
	private final Set<E> _selectedObjects;
	private final Set<E> _unselectedObjects;
	private final T _ref;
	private final int _keys;

	/** Indicates whether the Alt key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int ALT_KEY = MouseEvent.ALT_KEY;
	/** Indicates whether the Ctrl key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int CTRL_KEY = MouseEvent.CTRL_KEY;
	/** Indicates whether the Shift key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int SHIFT_KEY = MouseEvent.SHIFT_KEY;

	/** Converts an AU request to a select event without a {@link SelectedObjectHandler}:
	 * only the selected items, the reference item and the keys are read from the request;
	 * the selected objects and the previous and unselected items and objects are empty.
	 * @param <T> the type of the selected items (components)
	 * @param <E> the type of the selected objects
	 * @param request the AU request sent from the client
	 * @return the select event converted from the request
	 * @since 5.0.0
	 */
	public static final <T extends Component, E> SelectEvent<T, E> getSelectEvent(AuRequest request) {
		return getSelectEvent(request, null);
	}

	/** Converts an AU request to a select event.
	 * @param <T> the type of the selected items (components)
	 * @param <E> the type of the selected objects
	 * @param request the AU request sent from the client
	 * @param handler the handler that retrieves the selected objects and the previous
	 * selection from the target component, or null if not available
	 * @return the select event converted from the request
	 * @since 6.0.0
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static final <T extends Component, E> SelectEvent<T, E> getSelectEvent(AuRequest request,
			SelectedObjectHandler<T> handler) {
		final Map<String, Object> data = request.getData();
		final Desktop desktop = request.getDesktop();
		final List<String> sitems = cast((List) data.get("items"));
		final Set<T> items = AuRequests.convertToItems(desktop, sitems);
		final Set<T> prevSelectedItems = (Set<T>) (handler == null ? null : handler.getPreviousSelectedItems());
		final Set<T> unselectedItems = (Set<T>) (handler == null ? null : handler.getUnselectedItems());
		final Set<E> prevSelectedObjects = (Set<E>) (handler == null ? null : handler.getPreviousSelectedObjects());
		final Set<E> unselectedObjects = (Set<E>) (handler == null ? null : handler.getUnselectedObjects());
		final Set<E> objs = (Set<E>) (handler == null ? null : handler.getObjects(items));
		return new SelectEvent<T, E>(request.getCommand(), request.getComponent(), items, prevSelectedItems,
				unselectedItems, objs, prevSelectedObjects, unselectedObjects,
				(T) desktop.getComponentByUuidIfAny((String) data.get("reference")), null, AuRequests.parseKeys(data));
	}

	/**
	 * A handler, supplied by the target component to
	 * {@link SelectEvent#getSelectEvent(AuRequest, SelectedObjectHandler)}, that retrieves
	 * the selected objects of the selected items (components), and the previously selected
	 * and unselected items and objects, when an AU request is converted to a {@link SelectEvent}.
	 * @see SelectEvent#getSelectEvent(AuRequest, SelectedObjectHandler)
	 */
	public interface SelectedObjectHandler<T extends Component> {
		/**
		 * Returns the selected objects of the given selected items, if possible.
		 * @param items the selected items
		 * @return the selected objects of the given items
		 */
		public Set<Object> getObjects(Set<T> items);

		/**
		 * Returns the previously selected items of the target component.
		 * @return the previously selected items
		 * @since 7.0.0
		 */
		public Set<T> getPreviousSelectedItems();

		/**
		 * Returns the unselected items of the target component.
		 * @return the unselected items
		 * @since 7.0.1
		 */
		public Set<T> getUnselectedItems();

		/**
		 * Returns the previously selected objects of the target component.
		 * @return the previously selected objects
		 * @since 7.0.1
		 */
		public Set<Object> getPreviousSelectedObjects();

		/**
		 * Returns the unselected objects of the target component.
		 * @return the unselected objects
		 * @since 7.0.1
		 */
		public Set<Object> getUnselectedObjects();
	}

	/** Constructs a selection event.
	 * @param name the event name, usually {@link Events#ON_SELECT}
	 * @param target the component whose selection changed
	 * @param selectedItems a set of items that shall be selected; null is treated as an empty set.
	 */
	public SelectEvent(String name, Component target, Set<T> selectedItems) {
		this(name, target, selectedItems, null, 0);
	}

	/** Constructs a selection event with a reference item.
	 * @param name the event name, usually {@link Events#ON_SELECT}
	 * @param target the component whose selection changed
	 * @param selectedItems a set of items that shall be selected; null is treated as an empty set.
	 * @param ref the item that causes the event, or null; see {@link #getReference}
	 */
	public SelectEvent(String name, Component target, Set<T> selectedItems, T ref) {
		this(name, target, selectedItems, ref, 0);
	}

	/** Constructs a selection event with a reference item and the pressed keys.
	 * @param name the event name, usually {@link Events#ON_SELECT}
	 * @param target the component whose selection changed
	 * @param selectedItems a set of items that shall be selected; null is treated as an empty set.
	 * @param ref the item that causes the event, or null; see {@link #getReference}
	 * @param keys a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 * and {@link #ALT_KEY}.
	 * @since 3.6.0
	 */
	public SelectEvent(String name, Component target, Set<T> selectedItems, T ref, int keys) {
		this(name, target, selectedItems, null, null, null, null, null, ref, null, keys);
	}

	/** Constructs a selection event containing the data objects that the model
	 * provides. Every set that is null is treated as an empty set; the sets
	 * are kept as given, not copied.
	 *
	 * @param name the event name, usually {@link Events#ON_SELECT}
	 * @param target the component whose selection changed
	 * @param selectedItems a set of items that shall be selected.
	 * @param previousSelectedItems the items that were selected before this event
	 * @param unselectedItems the items that are unselected by this event
	 * @param selectedObjects a set of data objects that shall be selected.
	 * @param prevSelectedObjects the data objects that were selected before this event
	 * @param unselectedObjects the data objects that are unselected by this event
	 * @param ref the item that causes the event, or null; see {@link #getReference}
	 * @param data arbitrary data, returned by {@link #getData}, or null
	 * @param keys a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 * and {@link #ALT_KEY}.
	 * @since 6.0.0
	 */
	public SelectEvent(String name, Component target, Set<T> selectedItems, Set<T> previousSelectedItems,
			Set<T> unselectedItems, Set<E> selectedObjects, Set<E> prevSelectedObjects, Set<E> unselectedObjects, T ref,
			Object data, int keys) {
		super(name, target, data);

		if (selectedItems != null)
			_selectedItems = selectedItems;
		else
			_selectedItems = Collections.emptySet();

		if (previousSelectedItems != null)
			_prevSelectedItems = previousSelectedItems;
		else
			_prevSelectedItems = Collections.emptySet();

		if (unselectedItems != null)
			_unselectedItems = unselectedItems;
		else
			_unselectedItems = Collections.emptySet();

		if (selectedObjects != null)
			_selectedObjects = selectedObjects;
		else
			_selectedObjects = Collections.emptySet();

		if (prevSelectedObjects != null)
			_prevSelectedObjects = prevSelectedObjects;
		else
			_prevSelectedObjects = Collections.emptySet();

		if (unselectedObjects != null)
			_unselectedObjects = unselectedObjects;
		else
			_unselectedObjects = Collections.emptySet();

		_ref = ref;
		_keys = keys;
	}

	/** Returns the selected items (never null).
	 * @return the selected items, the set held by this event (not a copy);
	 *         an empty set if none
	 */
	public final Set<T> getSelectedItems() {
		return _selectedItems;
	}

	/** Returns the previously selected items (never null).
	 * @return the previously selected items, the set held by this event (not a copy);
	 *         an empty set if none
	 * @since 7.0.0
	 */
	public final Set<T> getPreviousSelectedItems() {
		return _prevSelectedItems;
	}

	/** Returns the previously selected objects (never null). The information is available
	 * only when the target component has a model.
	 * @return the previously selected objects, the set held by this event (not a copy);
	 *         an empty set if none
	 * @since 7.0.1
	 */
	public final Set<E> getPreviousSelectedObjects() {
		return _prevSelectedObjects;
	}

	/** Returns the unselected items (never null).
	 * @return the unselected items, the set held by this event (not a copy);
	 *         an empty set if none
	 * @since 7.0.1
	 */
	public final Set<T> getUnselectedItems() {
		return _unselectedItems;
	}

	/** Returns the unselected objects (never null). The information is available
	 * only when the target component has a model.
	 * @return the unselected objects, the set held by this event (not a copy);
	 *         an empty set if none
	 * @since 7.0.1
	 */
	public final Set<E> getUnselectedObjects() {
		return _unselectedObjects;
	}

	/** Returns the selected objects (never null). The information is available
	 * only when the target component has a model. 
	 * @return the selected objects, the set held by this event (not a copy);
	 *         an empty set if none
	 * @since 6.0.0
	 */
	public final Set<E> getSelectedObjects() {
		return _selectedObjects;
	}

	/** Returns the reference item, i.e., the component that causes the onSelect
	 * event (select or deselect) to be fired.
	 *
	 * <p>It is null if the onSelect event is not caused by a listbox, a tree or a combobox.
	 * Note: in single selection, {@link #getReference} is the same as the first item of {@link #getSelectedItems}.
	 * @return the reference item, or null if not available
	 * @since 3.0.2
	 */
	public T getReference() {
		return _ref;
	}

	/** Returns what keys were pressed when the selection was changed, or 0 if
	 * none of them was pressed.
	 * It is a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 * and {@link #ALT_KEY}; it may also contain the other bits of {@link MouseEvent#getKeys},
	 * such as {@link MouseEvent#META_KEY}.
	 * @return the pressed keys, a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 *         and {@link #ALT_KEY} (it may also contain other bits of
	 *         {@link MouseEvent#getKeys}),
	 *         or 0 if none of them was pressed
	 * @since 3.6.0
	 */
	public final int getKeys() {
		return _keys;
	}
}
