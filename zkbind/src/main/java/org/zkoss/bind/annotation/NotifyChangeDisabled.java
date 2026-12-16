/* NotifyChangeDisabled.java

	Purpose:
		
	Description:
		
	History:
		2011/12/15 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Turns off the change notification that the binder posts by default for the property of a setter
 * when a binding saves the property through that setter, so its bindings are not reloaded. A method
 * cannot carry both this annotation and {@link NotifyChange} or {@link SmartNotifyChange}; the binder
 * throws a {@link org.zkoss.zk.ui.UiException} if it does.
 * <p>Example:
 * <pre><code>
 * &#64;NotifyChangeDisabled
 * public void setVal1(String val1) {
 *     this.val1 = val1;
 * }
 * </code></pre>
 * @author henrichen
 *
 * @see NotifyChange
 * @since 6.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NotifyChangeDisabled {

}
