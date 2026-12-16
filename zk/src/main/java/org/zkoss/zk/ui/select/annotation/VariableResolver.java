/* VariableResolver.java

{{IS_NOTE
 Purpose:
  
 Description:
  
 History:
  Dec 13, 2011 6:34:56 PM , Created by simonpai
}}IS_NOTE

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.ui.select.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Lists the variable resolvers from which {@link WireVariable &#64;WireVariable} members
 * of the annotated class are wired, for example, to wire Spring beans with
 * {@code org.zkoss.zkplus.spring.DelegatingVariableResolver}.
 *
 * <p>It applies to a {@link org.zkoss.zk.ui.select.SelectorComposer}, a
 * {@link org.zkoss.zk.ui.HtmlMacroComponent} and the view model of
 * {@code org.zkoss.bind.BindComposer}. The annotations on the class and on its
 * superclasses all apply: the resolvers are looked up from the class upward, in the order
 * listed, after the variable resolvers of the page and before the implicit objects.
 * See {@link WireVariable} for an example.
 * @author simonpai
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface VariableResolver {

	/**
	 * The variable resolver classes. Each one must have a public no-argument constructor;
	 * a new instance is created for each composer, macro component or view model.
	 * @return the variable resolver classes
	 */
	Class<? extends org.zkoss.xel.VariableResolver>[] value();

}
