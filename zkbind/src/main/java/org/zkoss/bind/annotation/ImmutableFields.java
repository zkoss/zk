/* ImmutableFields.java

	Purpose:
		
	Description:
		
	History:
		11:13 AM 1/5/16, Created by jumperchen

Copyright (C) 2016 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class, or a getter returning a bean, so that form binding wraps the bean in a proxy but
 * uses the values of its properties as they are: the values that the bean's getters return are not
 * wrapped in proxies of their own. Unlike {@link Immutable}, which leaves a bean reached through a
 * property of a form bean unwrapped, it keeps the bean itself wrapped, so the form can still edit its
 * properties. Use it for a bean with a property type that cannot be proxied.
 * <p>Example:
 * <pre><code>
 * public class VM {
 *     &#64;ImmutableFields
 *     public Foo getFoo() { return foo; } // a form wraps this Foo in a proxy...
 * }
 *
 * public class Foo {
 *     public Time getVal() { return val; } // ...but returns this java.sql.Time as it is
 * }
 * </code></pre>
 * @author jumperchen
 * @since 8.0.1
 */
@Target(value = { ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface ImmutableFields {
}
