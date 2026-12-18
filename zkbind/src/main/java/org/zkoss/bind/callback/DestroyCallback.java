/* DestroyCallback.java

        Purpose:
                
        Description:
                
        History:
                Wed Jul 04 17:21:52 CST 2018, Created by klyve

Copyright (C) 2018 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.callback;

import org.zkoss.bind.Binder;
import org.zkoss.bind.impl.BinderUtil;
import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.util.Callback;

/**
 * The callback that destroys the binders of a component tree, so the
 * {@link org.zkoss.bind.annotation.Destroy &#64;Destroy} methods of their view models are
 * called. ZK Bind registers it under the name {@code "destroy"} (see
 * {@link org.zkoss.bind.init.WebAppInit}), and ZK invokes it when a component is detached or
 * its page is destroyed.
 *
 * @see Binder
 * @see BinderUtil
 * @see Callback
 * @author H.Y.Chen (klyvechen)
 */

public class DestroyCallback implements Callback<Component> {
	/**
	 * Destroys the binder of the given component, if it has a {@code viewModel} annotation,
	 * and those of its descendants.
	 * @param comp the component that is detached or whose page is destroyed
	 */
	public void call(Component comp) {
		destroyBinder(comp);
	}

	private static void destroyBinder(Component comp) {
		if (!((AbstractComponent) comp).getAnnotations("viewModel").isEmpty()) {
			Binder binder = BinderUtil.getBinder(comp);
			if (binder != null) {
				binder.destroy(comp, binder.getViewModel());
			}
		} 
		for (Component child: comp.getChildren()) {
			destroyBinder(child);
		}	
	}
}
