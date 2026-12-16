/* SpringUtil.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Thu Jun  1 13:53:53     2006, Created by henrichen
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zkplus.spring;

import org.springframework.beans.factory.BeanNotOfRequiredTypeException;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.WebApps;

/**
 * Utilities to access the Spring web application context and its beans from
 * the current ZK web application.
 * <p>Applicable to Spring Framework version 2.x or later</p>
 * @author henrichen
 */
public class SpringUtil {
	/**
	 * Returns the Spring web application context of the current ZK web
	 * application.
	 * @return the root web application context.
	 * @throws UiException if it is not called in a ZK web application.
	 * @throws IllegalStateException if no root web application context is
	 * registered, as {@link WebApplicationContextUtils#getRequiredWebApplicationContext}
	 * does.
	 */
	public static ApplicationContext getApplicationContext() {
		WebApp webApp = WebApps.getCurrent();
		if (webApp == null) {
			throw new UiException("SpringUtil can be called only under ZK environment!");
		}

		return WebApplicationContextUtils
				.getRequiredWebApplicationContext(webApp.getServletContext());
	}

	/**
	 * Returns the Spring bean of the specified name.
	 * @param name the bean name.
	 * @return the bean, or null if there is no bean of that name.
	 */
	public static Object getBean(String name) {
		Object o = null;
		try {
			if (getApplicationContext().containsBean(name)) {
				o = getApplicationContext().getBean(name);
			}
		} catch (NoSuchBeanDefinitionException ex) {
			// ignore
		}
		return o;
	}

	/**
	 * Returns the Spring bean of the specified name and type.
	 * @param name the bean name.
	 * @param cls the type the bean must match.
	 * @return the bean, or null if there is no bean of that name or it does
	 * not match the type.
	 */
	public static Object getBean(String name, Class cls) {
		Object o = null;
		try {
			if (getApplicationContext().containsBean(name)) {
				o = getApplicationContext().getBean(name, cls);
			}
		} catch (NoSuchBeanDefinitionException ex) {
			// ignore
		} catch (BeanNotOfRequiredTypeException e) {
			// ignore
		}
		return o;
	}
}
