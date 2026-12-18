/* TemplateResolver.java

	Purpose:
		
	Description:
		
	History:
		2012/1/4 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.sys;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.util.Template;

/**
 * Resolver for Template
 * @author dennis
 * @since 6.0.0
 */
public interface TemplateResolver {
	/** The template parameter that names the variable of each item. */
	public static final String EACH_ATTR = "var";
	/** The default name of the variable of each item, if {@link #EACH_ATTR} is absent. */
	public static final String EACH_VAR = "each";
	/** The template parameter that names the iteration status variable. */
	public static final String STATUS_ATTR = "status";
	/** The default name of the iteration status variable. */
	public static final String EACH_STATUS_VAR = "forEachStatus";

	//ZK-1787When the viewModel tell binder to reload a list, the other component that bind a bean in the list will reload again
	/** Internal use only: the attribute key of the resolved template object. */
	public static final String TEMPLATE_OBJECT = "$TemplateVar$";

	/**
	 * Resolve the template for the component
	 * @param eachComp the template to be resolved of the component
	 * @param eachData the data for resolver
	 * @param index the index of each
	 * @param size the size of data set
	 * @param subType the sub-type of template should be resolved
	 * @return the template if exist; null if no template is found.
	 * @throws org.zkoss.zk.ui.UiException if the template expression yields
	 * neither a {@link Template} nor a string (in the default implementation)
	 * @since 7.0.0
	 */
	Template resolveTemplate(Component eachComp, Object eachData, int index, int size, String subType);

	/**
	 * Add template tracking to component, so that the template expression is
	 * tracked as a dependency.
	 * @param eachComp the template to be resolved of the component
	 * @param eachData the data for resolver
	 * @param index the index of each
	 * @param size the size of data set
	 */
	void addTemplateTracking(Component eachComp, Object eachData, int index, int size);
}
