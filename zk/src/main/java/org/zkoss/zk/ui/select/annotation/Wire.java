/* Wire.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:19:39 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.select.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.zkoss.zk.ui.select.SelectorComposer;

/**
 * Annotation for specifying components to wire.
 * {@link SelectorComposer}.
 * @since 6.0.0
 * @author simonpai
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD, ElementType.METHOD })
public @interface Wire {

	/**
	 * The selector string that specifies the Components to wire. If empty, 
	 * {@link SelectorComposer} will attempt to wire from fellows by name.
	 */
	String value() default "";

	/**
	 * If true, the component will be rewired when the composer is deserialized 
	 * in cluster environment.
	 */
	boolean rewireOnActivate() default false;

}
