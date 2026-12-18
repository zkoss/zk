/* SingleValueCategoryModel.java

	Purpose:
		
	Description:
		
	History:
			Thu Aug 14 10:20:14     2006, Created by henrichen
			    June                2013, renamed by rwenzel

Copyright (C) 2013 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Collection;

/**
 * A chart data model of one series of (category, single value) data objects,
 * such as the data of a pie chart.
 *
 * @author henrichen
 * @see Chart
 * @see SimpleSingleValueCategoryModel
 */
public interface SingleValueCategoryModel extends ChartModel {
	/**
	 * Get category of the specified index (0 based).
	 * @param index the index of the category.
	 * @return the category
	 */
	public Comparable<?> getCategory(int index);

	/**
	 * Get categories as a collection.
	 * @return the categories
	 */
	public Collection<Comparable<?>> getCategories();

	/**
	 * Get value of the specified category.
	 * @param category the pie category.
	 * @return the value, or null if there is none for the category
	 */
	public Number getValue(Comparable<?> category);

	/**
	 * add or update the value of a specified category.
	 * @param category the pie category.
	 * @param value the pie value.
	 * @see #getValue
	 */
	public void setValue(Comparable<?> category, Number value);

	/**
	 * remove the value of the specified category.
	 * @param category the pie category.
	 */
	public void removeValue(Comparable<?> category);

	/**
	 * clear the model.
	 */
	public void clear();
}