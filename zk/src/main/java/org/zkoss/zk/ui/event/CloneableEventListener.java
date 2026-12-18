/* CloneableEventListener.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Jan 10, 2012 2:53:11 PM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2012 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import org.zkoss.zk.ui.util.ComponentCloneListener;

/** A cloneable event listener that is notified when an event occurs,
 * once it is registered with {@link org.zkoss.zk.ui.Component#addEventListener}.
 *
 * <p>It is the same as {@link EventListener}, except it also extends
 * {@link ComponentCloneListener}: when the component it is registered to is cloned,
 * {@link ComponentCloneListener#willClone} decides whether the clone shares this
 * listener, gets its own copy, or (if null is returned) has no such listener.
 * It is useful for instantiating a cloneable instance of
 * an anonymous class. For example,
 * <pre><code>
 *comp.addEventListener("onSomething",
 *  new CloneableEventListener() {
 *    public void onEvent(Event event) {
 *      //...
 *    }
 *    public Object willClone(Component comp) {
 *      return this; //share this listener with the cloned component
 *    }
 *  });</code></pre>
 *
 * @author jumperchen
 * @since 6.0.0
 */
public interface CloneableEventListener<T extends Event> extends EventListener<T>, ComponentCloneListener {
}
