/* SerializableEventListener.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 23 12:52:17 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zk.ui.event;

/**
 * A serializable event listener that is notified when an event occurs,
 * once it is registered with {@link org.zkoss.zk.ui.Component#addEventListener}.
 *
 * <p>It is the same as {@link EventListener}, except it also extends
 * {@link java.io.Serializable}. It is useful for instantiating a serializable instance of
 * an anonymous class, so that it works in a clustering environment. For example,
 * <pre><code>
 *comp.addEventListener("onSomething",
 *  new SerializableEventListener() {
 *    public void onEvent(Event event) {
 *      //...
 *    }
 *  });</code></pre>
 *
 * @author tomyeh
 * @since 5.0.6
 */
public interface SerializableEventListener<T extends Event> extends EventListener<T>, java.io.Serializable {
}
