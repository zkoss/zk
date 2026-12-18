/* BindingAnnotationInfoChecker.java

	Purpose:
		
	Description:
		
	History:
		2013/1/7 Created by Dennis Chen

Copyright (C) 2013 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.sys.debugger;

import org.zkoss.bind.Binder;
import org.zkoss.zk.ui.Component;

/**
 * the checker to check runtime binding annotation and show warn by {@link BindingExecutionInfoCollector}
 * 
 * @author dennis
 * @since 6.5.2
 */
public interface BindingAnnotationInfoChecker {

	/**
	 * check binding annotation
	 * @param binder the binder of the component
	 * @param comp the component whose binding annotations are checked
	 */
	void checkBinding(Binder binder, Component comp);

	/**
	 * check view model annotation
	 * @param comp the component whose view model annotation is checked
	 */
	void checkViewModel(Component comp);

	/**
	 * check binder annotation
	 * @param comp the component whose binder annotation is checked
	 */
	void checkBinder(Component comp);

	/**
	 * check validation message annotation
	 * @param comp the component whose validation message annotation is checked
	 */
	void checkValidationMessages(Component comp);
}
