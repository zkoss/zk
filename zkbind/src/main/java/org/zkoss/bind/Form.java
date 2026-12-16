/* Form.java

	Purpose:
		
	Description:
		
	History:
		Jun 24, 2011 6:36:05 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

/**
 * The object that a form binding, such as
 * {@code form="@id('fx') @load(vm.person) @save(vm.person, before='save')"}, creates to buffer
 * the edits of a bean: the components bind to the form ({@code @bind(fx.firstName)}), and the
 * edits reach the bean only when the form is saved. The binder also stores the
 * {@link FormStatus} of a form as a component attribute named after the form id followed by
 * {@code Status}, such as {@code fxStatus}.
 * @author henrichen
 * @since 6.0.0
 */
public interface Form {

	/**
	 * Returns the status of this form.
	 * @return the form status
	 * @since 8.0.0
	 */
	public FormStatus getFormStatus();
}
