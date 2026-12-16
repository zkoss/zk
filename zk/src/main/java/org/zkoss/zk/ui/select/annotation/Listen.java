/* Listen.java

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
 * Registers the annotated method of a {@link SelectorComposer} as an event listener of the
 * components that a selector matches.
 *
 * <p>The method must be public and not static, and take either no parameter or one
 * parameter that receives the event. A method is registered at most once for the same
 * component and event. The listeners are registered when the composer's
 * {@link SelectorComposer#doAfterCompose} is called, and again, for the components created
 * since then, after the applied component processes {@code onCreate}. A
 * {@link org.zkoss.zk.ui.HtmlMacroComponent} wires its own {@code @Listen} methods the same
 * way, and {@link org.zkoss.zk.ui.select.Selectors#wireEventListeners} applies them to any
 * object.
 *
 * <p>For example, a page has two buttons and a label:
 * <pre>{@code
 * <div apply="com.foo.MyComposer">
 *     <button id="btn1" label="Button 1"/>
 *     <button id="btn2" label="Button 2"/>
 *     <label id="result"/>
 * </div>
 * }</pre>
 * <p>One method of the composer listens to both buttons:
 * <pre><code>
 * public class MyComposer extends SelectorComposer&lt;Component&gt; {
 *     &#64;Wire
 *     private Label result;
 *
 *     &#64;Listen("onClick = #btn1; onClick = #btn2")
 *     public void showClicked(Event event) {
 *         result.setValue(event.getTarget().getId() + " clicked");
 *     }
 * }
 * </code></pre>
 *
 * @see <a href="https://docs.zkoss.org/zk_dev_ref/mvc/wire_event_listeners">Wire Event Listeners</a>
 * @since 6.0.0
 * @author simonpai
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Listen {

	/**
	 * The pairs of an event name and a selector, separated by semicolons, in the form
	 * {@code eventName = selector}. For example:
	 * <pre><code>
	 * &#64;Listen("onClick = button#submitBtn; onOK = textbox#passwordBox")
	 * &#64;Listen("onChange(100) = #lb1") // with priority 100
	 * &#64;Listen("#test1") // the onClick event
	 * </code></pre>
	 * <p>The event name must start with {@code on} followed by an uppercase letter. It may
	 * end with an integer priority in parentheses, passed to
	 * {@link org.zkoss.zk.ui.Component#addEventListener(int, String, org.zkoss.zk.ui.event.EventListener)};
	 * the priority is 0 if omitted. A pair without an event name and {@code =} listens to
	 * {@code onClick}. An {@code =} inside square brackets or quotes, and a {@code ;}
	 * inside quotes, belong to the selector.
	 * @return the event-name and selector pairs
	 */
	String value();

}
