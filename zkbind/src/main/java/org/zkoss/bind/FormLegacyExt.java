/* FormLegacyExt.java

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
public interface FormLegacyExt {
	/**
	 * Returns the status of this form.
	 * @return the form status
	 */
	public FormStatus getStatus();
	
	/**
	 * Adds a field to load from this form.
	 * @param fieldName the field name
	 */
	public void addLoadFieldName(String fieldName);
	
	/**
	 * Adds a field to save into this form.
	 * @param fieldName the field name
	 */
	public void addSaveFieldName(String fieldName);
	
	/**
	 * Returns the names of the fields that this form loads from the real bean.
	 * @return the field names
	 */
	public Set<String> getLoadFieldNames();
	
	/**
	 * Returns the names of the fields that this form saves into the real bean.
	 * @return the field names
	 */
	public Set<String> getSaveFieldNames();
	
	/**
	 * Marks the form as not modified: the current values of the fields become their initial
	 * values.
	 */
	public void resetDirty();
	
}
