/* FormStatus.java

	Purpose:
		
	Description:
		
	History:
		2011/12/1 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

/**
 * The runtime status of a {@link Form}, such as whether it is modified. A page can bind to
 * it through the component attribute named after the form id followed by {@code Status},
 * as in {@code @load(fxStatus.dirty)}.
 * @author dennis
 * @since 6.0.0
 */
public interface FormStatus {

	/**
	 * Returns whether the form has been modified since it was loaded.
	 * @return {@code true} if the form has been modified
	 */
	public boolean isDirty();

	/**
	 * Discards the modifications and reloads the form from its origin object.
	 * @throws UnsupportedOperationException if the form is a legacy {@link FormLegacy} one
	 * @since 8.0.0
	 */
	public void reset();

	/**
	 * Saves the modified data into the origin object.
	 * @param ctx the bind context of the save
	 * @throws UnsupportedOperationException if the form is a legacy {@link FormLegacy} one
	 * @since 8.0.0
	 */
	public void submit(BindContext ctx);

	/**
	 * Returns the form object that this status belongs to. Despite its name, this is not the
	 * origin object that {@link #reset()} and {@link #submit(BindContext)} use.
	 * @return the form object
	 * @throws UnsupportedOperationException if the form is a legacy {@link FormLegacy} one
	 * @since 8.0.0
	 */
	public Object getOrigin();
}
