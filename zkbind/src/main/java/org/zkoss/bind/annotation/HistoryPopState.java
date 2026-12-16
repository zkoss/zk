/* HistoryPopState.java

		Purpose:
				
		Description:
				
		History:
				Thu Jul 27 12:59:56 CST 2017, Created by Rudy Huang

Copyright (C) 2017 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.zkoss.zk.ui.event.HistoryPopStateEvent;

/**
 * Marks the view model method that the binder calls when the user moves back or forward between the
 * browser history states pushed by
 * {@link org.zkoss.zk.ui.Desktop#pushHistoryState(Object, String, String)}.
 * {@code @ContextParam(ContextType.TRIGGER_EVENT)} gives the {@link HistoryPopStateEvent}, which
 * carries the state and the URL; {@link NotifyChange} on the method is honoured.
 * <p>Only the class of the view model itself is searched, not its superclasses. It can have at most
 * one {@code @HistoryPopState} method; the binder throws a {@link org.zkoss.zk.ui.UiException} if it
 * finds more.
 * <p>Example: a command pushes a state for each page, and the handler restores the page.
 * <pre><code>
 * &#64;Command
 * &#64;NotifyChange("tabIndex")
 * public void goPage(&#64;BindingParam("title") String title, &#64;BindingParam("url") String url,
 *         &#64;BindingParam("page") int page) {
 *     tabIndex = page - 1;
 *     Executions.getCurrent().getDesktop()
 *             .pushHistoryState(Collections.singletonMap("page", page), title, url);
 * }
 *
 * &#64;HistoryPopState
 * &#64;NotifyChange("tabIndex")
 * public void handleHistoryPopState(
 *         &#64;ContextParam(ContextType.TRIGGER_EVENT) HistoryPopStateEvent event) {
 *     Map state = (Map) event.getState();
 *     if (state != null)
 *         tabIndex = (Integer) state.get("page") - 1;
 * }
 * </code></pre>
 *
 * @author rudyhuang
 * @since 8.5.0
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface HistoryPopState {
}
