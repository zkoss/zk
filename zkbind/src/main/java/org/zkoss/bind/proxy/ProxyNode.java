/** ProxyNode.java.

	Purpose:
		
	Description:
		
	History:
 		Tue May 10 18:44:32 CST 2016, Created by jameschu

Copyright (C) 2016 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.proxy;

import java.io.Serializable;
import java.util.Set;

import org.zkoss.bind.sys.SavePropertyBinding;
import org.zkoss.util.Pair;
import org.zkoss.zk.ui.util.Callback;

/**
 * A proxy object node (For the relationship of proxies)
 *
 * @author jameschu
 * @since 8.0.2
 */
public interface ProxyNode extends Serializable {
	/**
	 * Returns the property of this node, the path segment under its parent.
	 * @return the property
	 */
	public String getProperty();

	/**
	 * Sets the property of this node.
	 * @param property the property
	 */
	public void setProperty(String property);

	/**
	 * Returns the parent node.
	 * @return the parent, or null for a root node
	 */
	public ProxyNode getParent();

	/**
	 * Sets the parent node.
	 * @param parent the parent node, or null
	 */
	public void setParent(ProxyNode parent);

	/**
	 * Returns the cached save property bindings, as pairs of property path and binding.
	 * @return the cached bindings, which is the live set of this node
	 */
	public Set<Pair<String, SavePropertyBinding>> getCachedSavePropertyBinding();

	/**
	 * Returns the callback called when the dirty state of the form changes.
	 * @return the callback, or null if none
	 */
	public Callback getOnDirtyChangeCallback();

	/**
	 * Sets the callback called when the dirty state of the form changes. Only a root
	 * node accepts it.
	 * @param onDirtyChangeCallback the callback
	 * @throws UnsupportedOperationException if this node has a parent (implementation
	 * behavior)
	 */
	public void setOnDirtyChangeCallback(Callback onDirtyChangeCallback);

	/**
	 * Returns the callback called when the data of the form changes.
	 * @return the callback, or null if none
	 */
	public Callback getOnDataChangeCallback();

	/**
	 * Sets the callback called when the data of the form changes. Only a root node
	 * accepts it.
	 * @param onDataChangeCallback the callback
	 * @throws UnsupportedOperationException if this node has a parent (implementation
	 * behavior)
	 */
	public void setOnDataChangeCallback(Callback onDataChangeCallback);
}