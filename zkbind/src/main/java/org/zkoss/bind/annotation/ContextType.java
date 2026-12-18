/* ContextType.java

	Purpose:
		
	Description:
		
	History:
		2011/12/15 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Binder;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.IdSpace;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.WebApp;

/**
 * The context objects that {@link ContextParam} can pass to a view model method. An object that does
 * not exist when the method is called is passed as {@code null}, such as the trigger event of an
 * {@link Init} method.
 * @author dennis
 * @see ContextParam
 * @since 6.0.0
 */
public enum ContextType {
	/**
	 * The current bind context, a {@link BindContext}.
	 */
	BIND_CONTEXT,
	/**
	 * The binder that calls the method, a {@link Binder}.
	 */
	BINDER,
	/**
	 * The current execution, an {@link Execution}.
	 */
	EXECUTION,
	/**
	 * The component of the current bind context, a {@link Component} or a subclass.
	 */
	COMPONENT,
	/**
	 * The ID space owner of the current component, an {@link IdSpace}.
	 */
	SPACE_OWNER,
	/**
	 * The view component of the binder, which declares the view model, a {@link Component}.
	 */
	VIEW,
	/**
	 * The page of the current component, a {@link Page}.
	 */
	PAGE,
	/**
	 * The desktop of the current component, a {@link Desktop}.
	 */
	DESKTOP,
	/**
	 * The current session, a {@link Session}.
	 */
	SESSION,
	/**
	 * The web application, a {@link WebApp}.
	 */
	APPLICATION,
	/**
	 * The event that fired the command, an {@link org.zkoss.zk.ui.event.Event}.
	 * @since 6.0.1
	 */
	TRIGGER_EVENT,
	/**
	 * The name of the command being executed, a {@link String}; useful in a {@link DefaultCommand}
	 * or {@link DefaultGlobalCommand} method.
	 * @since 6.0.1
	 */
	COMMAND_NAME
}
