/* ComponentAnnotation.java

	History:
		Tue Feb 21 19:17:49 TST 2012, Created by tomyeh

Copyright (C) 2012 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares, in the Java class of a component, the annotations that a ZUML page could
 * declare on the component's attributes (see
 * {@link org.zkoss.zk.ui.sys.ComponentCtrl#getAnnotations}). A custom component typically
 * uses it to tell the data binder how to load and save one of its properties.
 *
 * <p>On a public getter or setter, the annotations apply to the property of the method:
 * <pre><code>
 * &#64;ComponentAnnotation("&#64;ZKBIND(ACCESS=both, SAVE_EVENT=onEdited)")
 * public String getValue() {
 *     return super.getValue();
 * }
 * </code></pre>
 *
 * <p>On the class, an annotation prefixed with a property name and a colon applies to that
 * property, for example, a property whose getter and setter are inherited; without the
 * prefix, it applies to the component itself:
 * <pre><code>
 * &#64;ComponentAnnotation("value:&#64;ZKBIND(ACCESS=both, SAVE_EVENT=onOK, LOAD_REPLACEMENT=rawValue, LOAD_TYPE=java.lang.String)")
 * public class MyTextbox extends Textbox {
 * }
 * </code></pre>
 *
 * <p>Each string uses the syntax of annotations in ZUML and may hold several annotations.
 * Splitting them into several strings is equivalent, so either of these declarations can be
 * used, with the same result:
 * <pre><code>
 * &#64;ComponentAnnotation("&#64;ZKBIND(ACCESS=both, SAVE_EVENT=onEdited) &#64;myAnnot(level=high)")
 * // or
 * &#64;ComponentAnnotation({"&#64;ZKBIND(ACCESS=both, SAVE_EVENT=onEdited)", "&#64;myAnnot(level=high)"})
 * </code></pre>
 *
 * <p>Only a public method named {@code getXxx} or {@code isXxx} without parameters, or
 * {@code setXxx} with one parameter, can be annotated; annotating any other method throws
 * {@link org.zkoss.zk.ui.UiException} when the component's annotations are loaded. Use
 * the class-level form for such a property. A component class inherits the annotations
 * declared on its superclasses.
 *
 * @see <a href="https://docs.zkoss.org/zk_dev_ref/annotations/annotate_in_zuml">Annotate in ZUML</a>
 * @author tomyeh
 * @since 6.0.1
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE, ElementType.METHOD })
public @interface ComponentAnnotation {
	/**
	 * The annotations, in the syntax of annotations in ZUML. On the class, each string may
	 * start with a property name and a colon to apply to that property.
	 * @return the annotation strings, each parsed as annotations in ZUML
	 */
	String[] value();
}
