/* FormLegacy.java

		Purpose:
		
		Description:
		
		History:
				Wed Feb 19 15:45:29 CST 2020, Created by leon

Copyright (C) 2020 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

import java.util.Set;

/**
 * For compatibility only.
 * @deprecated As of release 9.5.0, please use {@link org.zkoss.bind.Form}
 * @author Leon
 * @since 9.5.0
 */
@Deprecated
public interface FormLegacy extends Form {
	/**
	 * Returns the names of all fields that this form loads and saves.
	 * @return the field names
	 */
	public Set<String> getFieldNames();
	
	/**
	 * Sets the value of the given field.
	 * @param field the field name
	 * @param value the value
	 */
	public void setField(String field, Object value);
	
	/**
	 * Returns the value of the given field.
	 * @param field the field name
	 * @return the value
	 */
	public Object getField(String field);
	
	
	/**
	 * Returns whether the form has been modified, that is, whether any field differs from
	 * the loaded bean.
	 * @return {@code true} if the form has been modified
	 */
	public boolean isDirty();
}