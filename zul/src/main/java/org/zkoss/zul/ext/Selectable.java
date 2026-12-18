package org.zkoss.zul.ext;

import java.util.Collection;
import java.util.Set;

import org.zkoss.zul.ListModel;
import org.zkoss.zul.Listbox;

/* Selectable.java
{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Nov 24, 2009 12:15:21 PM, Created by henrichen
}}IS_NOTE

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
 */

/**
 * Indicates a selectable collection or component. Generally used with {@link ListModel}
 * and {@link Listbox}.
 * @author henrichen
 * @author tomyeh
 * @see ListModel
 * @see Listbox
 */
public interface Selectable<E> {
	/**
	 * Returns the current selection.
	 * It is readonly. Don't modify it directly
	 * @return the current selection.
	 */
	public Set<E> getSelection();

	/**
	 * Replaces the current selection with the given set.
	 * <p>If this represents a change to the
	 * current selection then notify each ListDataListener, including UI.
	 * @param selection the objects to be selected
	 * @see #getSelection
	 * @since 6.0.0
	 */
	public void setSelection(Collection<? extends E> selection);

	/** Returns whether an object is selected.
	 * @param obj the object to test
	 * @return whether the object is selected
	 * @since 6.0.0
	 */
	public boolean isSelected(Object obj);

	/**
	 * Returns true if the selection is currently empty.
	 * @return whether nothing is selected
	 * @since 6.0.0
	 */
	public boolean isSelectionEmpty();

	/**
	 * Adds the specified object into selection.
	 * <p>If this represents a change to the
	 * current selection then notify each ListDataListener, including UI.
	 * @param obj the object to be as selection.
	 * @return true if it is added successfully; false if <code>obj</code>
	 * is not part of the data, or was already selected.
	 * @since 6.0.0
	 */
	public boolean addToSelection(E obj);

	/**
	 * Removes the specified object from selection.
	 * <p>If this represents a change to the
	 * current selection then notify each ListDataListener, including UI.
	 * @param obj the object to be removed from selection.
	 * @return whether it is removed successfully
	 * @since 6.0.0
	 */
	public boolean removeFromSelection(Object obj);

	/**
	 * Changes the selection to the empty set.
	 * <p>If this represents a change to the
	 * current selection then notify each ListDataListener, including UI.
	 */
	public void clearSelection();

	/**
	 * Sets the selection mode to be multiple.
	 * @param multiple true for the multiple selection mode
	 * @see #isMultiple
	 * @since 6.0.0
	 */
	public void setMultiple(boolean multiple);

	/**
	 * Returns whether the current selection mode is multiple.
	 * @return whether the selection mode is multiple
	 * @see #setMultiple
	 * @since 6.0.0
	 */
	public boolean isMultiple();

	/**
	 * Sets the selection control for the selection model
	 * @param ctrl the selection control
	 * @see #getSelectionControl
	 * @since 8.0.0
	 */
	public void setSelectionControl(SelectionControl ctrl);

	/**
	 * Returns the selection control for the selection model, if any.
	 * @return the selection control, or null if none
	 * @since 8.0.0
	 */
	public SelectionControl getSelectionControl();
}
