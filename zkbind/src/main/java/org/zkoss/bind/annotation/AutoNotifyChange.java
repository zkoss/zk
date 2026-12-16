/** AutoNotifyChange.java.

 	Purpose:

 	Description:

 	History:
 		Wed Dec 26 11:00:32 CST 2017, Created by jameschu

 	Copyright (C) 2017 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Makes the binder notify the change of a property whenever a setter of the annotated view model is
 * called, so that a command does not need {@link NotifyChange} for the properties it sets through
 * setters.
 * <p>The binder wraps the view model in a proxy. A setter called through the proxy, by a binding or
 * by a {@link Command} or {@link GlobalCommand} method of the view model, notifies the change of its
 * property after it returns. A {@link Transient} method runs on the original object, so the setters it
 * calls notify nothing. A {@link Command} or {@link GlobalCommand} method runs on the proxy, whose
 * fields are its own: read and change state through getters and setters, or mark the method
 * {@link Transient}. The view model class needs a no-argument constructor and must not be final
 * or sealed.
 * <p>This annotation takes effect only in ZK EE, where the library property
 * {@code org.zkoss.bind.viewModel.autoNotifyChange.enabled} enables the same behaviour for every view
 * model.
 * <p>Example:
 * <pre><code>
 * &#64;AutoNotifyChange
 * public class LabelVM {
 *     private String label = "";
 *
 *     public String getLabel() { return label; }
 *     public void setLabel(String label) { this.label = label; }
 *
 *     &#64;Command
 *     public void expandLabel() {
 *         setLabel(getLabel() + "+"); // notifies "label"
 *     }
 * }
 * </code></pre>
 * @author jameschu
 * @since 8.5.1
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoNotifyChange {
}
