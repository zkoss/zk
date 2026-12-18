/* MatchMedia.java

	Purpose:

	Description:

	History:
		Feb 18, 2016 12:50:02 PM, Created by wenninghsu

Copyright (C) 2016 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public view model method that the binder calls when a CSS media query of {@link #value()}
 * starts to match in the browser: when the view is rendered, if the query matches already, and each
 * time the query changes from not matching to matching. The query uses the syntax of the browser's
 * {@code window.matchMedia()}, such as {@code "all and (max-width: 500px)"}.
 * <p>{@code @ContextParam(ContextType.TRIGGER_EVENT)} gives the
 * {@link org.zkoss.zk.ui.event.ClientInfoEvent}, which describes the browser window; the method can
 * change the view for a responsive design, and {@link NotifyChange} on it is honoured.
 * <p>A media query can be handled by only one method of a view model; the binder throws a
 * {@link org.zkoss.zk.ui.UiException} if it finds a duplicate. When several queries match at once, the
 * order of the calls is not specified.
 * <p>Example:
 * <pre><code>
 * &#64;MatchMedia("all and (min-width: 501px)")
 * &#64;NotifyChange("*")
 * public void min501() {
 *     templateName = "a";
 * }
 *
 * &#64;MatchMedia("screen and (max-width: 500px)")
 * &#64;NotifyChange("*")
 * public void max500(&#64;ContextParam(ContextType.TRIGGER_EVENT) ClientInfoEvent evt) {
 *     templateName = "b";
 *     text = "browser width = " + evt.getDesktopWidth() + "px";
 * }
 * </code></pre>
 *
 * @author wenninghsu
 * @since 8.0.2
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MatchMedia {
    /**
     * The media queries that trigger the method.
     * @return the media queries
     */
    String[] value();
}
