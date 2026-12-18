/* CategoryModel.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug 14 10:25:14     2006, Created by henrichen

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Collection;
import java.util.List;

/**
 * A category chart data model: n series of (category, value) data objects.
 * Each value is identified by its (series, category) pair.
 *
 * @author henrichen
 * @see Chart
 * @see SimpleCategoryModel
 */
public interface CategoryModel extends ChartModel {
	/**
	 * Returns the series of the specified index.
	 * @param index the index of the series (0 based)
	 * @return the series
	 */
	public Comparable<?> getSeries(int index);
	
	/**
	 * Returns all series as a collection.
	 * @return the series
	 */
	public Collection<Comparable<?>> getSeries();

	/**
	 * Returns the category of the specified index.
	 * @param index the index of the category (0 based)
	 * @return the category
	 */
	public Comparable<?> getCategory(int index);

	/**
	 * Returns the categories of all series as a collection.
	 * @return the categories
	 */
	public Collection<Comparable<?>> getCategories();

	/**
	 * Get (series, category) pairs of this chart data model. The returned 
	 * value is a collection of List where list.get(0) is the 
	 * series, list.get(1) is the category, in the order the {@link #setValue} is 
	 * called.
	 * @return the (series, category) pairs
	 */
	public Collection<List<Comparable<?>>> getKeys();

	/**
	 * Get value of the specified series and category.
	 * @param series the series
	 * @param category the category.
	 * @return the value, or null if there is none for the pair
	 */
	public Number getValue(Comparable<?> series, Comparable<?> category);

	/**
	 * add or update the value of a specified series and category.
	 * @param series the series
	 * @param category the category.
	 * @param value the value
	 * @see #getValue
	 */
	public void setValue(Comparable<?> series, Comparable<?> category, Number value);

	/**
	 * remove the value of the specified series and category.
	 * @param series the series
	 * @param category the category.
	 */
	public void removeValue(Comparable<?> series, Comparable<?> category);

	/**
	 * clear the model.
	 */
	public void clear();
}