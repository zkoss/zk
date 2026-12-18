/* TreeSelectableModel.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Dec 27, 2011 3:53:20 PM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
 */
package org.zkoss.zul.ext;

import org.zkoss.zul.Tree;
import org.zkoss.zul.TreeModel;

/**
 * Indicates a tree model that supports selection. It is typically used with
 * {@link TreeModel} and {@link Tree}.
 * 
 * @author jumperchen
 * @since 6.0.0
 */
public interface TreeSelectableModel {

	/**
	 * Sets the selection mode to be multiple.
	 * @param multiple true for the multiple selection mode
	 */
	public void setMultiple(boolean multiple);

	/**
	 * Returns whether the current selection mode is multiple.
	 * 
	 * @return whether the selection mode is multiple
	 * @see #setMultiple
	 */
	public boolean isMultiple();

	/**
	 * Adds path to the current selection. If path is not currently in the
	 * selection the TreeDataListeners are notified. This has no effect if
	 * <code>path</code> is null.
	 * 
	 * @param path the new path to add to the current selection
	 * @return whether it is added successfully
	 */
	public boolean addSelectionPath(int[] path);

	/**
	 * Adds paths to the current selection. If any of the paths in paths are not
	 * currently in the selection the TreeDataListeners are notified. This has
	 * no effect if <code>paths</code> is null.
	 * 
	 * @param paths the new paths to add to the current selection
	 * @return whether it is added successfully
	 */
	public boolean addSelectionPaths(int[][] paths);

	/**
	 * Removes path from the selection. If path is in the selection The
	 * TreeDataListeners are notified. This has no effect if <code>path</code>
	 * is null.
	 * 
	 * @param path the path to remove from the selection
	 * @return true if it was unselected successfully
	 */
	public boolean removeSelectionPath(int[] path);

	/**
	 * Removes paths from the selection. If any of the paths in
	 * <code>paths</code> are in the selection, the TreeDataListeners are
	 * notified. This method has no effect if <code>paths</code> is null.
	 * 
	 * @param paths the paths to remove from the selection
	 * @return true if one of the paths was unselected successfully
	 */
	public boolean removeSelectionPaths(int[][] paths);

	/**
	 * Returns true if the path, <code>path</code>, is in the current selection.
	 * @param path the path to test
	 * @return whether the path is in the current selection
	 */
	public boolean isPathSelected(int[] path);

	/**
	 * Returns true if the selection is currently empty.
	 * @return whether nothing is selected
	 */
	public boolean isSelectionEmpty();

	/**
	 * Empties the current selection. If this represents a change in the current
	 * selection, the selection listeners are notified.
	 */
	public void clearSelection();

	/**
	 * Returns the first path in the selection. How first is defined is up to
	 * implementors.
	 * @return the first selected path
	 */
	public int[] getSelectionPath();

	/**
	 * Returns the paths in the selection. This will return null (or an empty
	 * array) if nothing is currently selected.
	 * @return the selected paths
	 */
	public int[][] getSelectionPaths();

	/**
	 * Returns the number of paths that are selected.
	 * @return the number of selected paths
	 */
	public int getSelectionCount();

}
