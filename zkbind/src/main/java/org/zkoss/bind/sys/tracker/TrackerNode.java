/* TrackerNode.java

	Purpose:
		
	Description:
		
	History:
		Jun 29, 2011 6:37:03 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.sys.tracker;

import java.util.Map;
import java.util.Set;

import org.zkoss.bind.sys.Binding;
import org.zkoss.bind.sys.LoadBinding;
import org.zkoss.bind.sys.ReferenceBinding;

/**
 * Tracker Node in a binding dependency graph.
 * @author henrichen
 * @since 6.0.0
 */
public interface TrackerNode {
	/**
	 * Returns all dependent nodes of this node, including the nodes reached
	 * through the dependent and associated nodes.
	 * @return all dependent nodes of this node.
	 */
	public Set<TrackerNode> getDependents();
	
	/**
	 * Returns all associated TrackerNodes of the associated field script of this tracker node.
	 * @param script field script to get the dependent 
	 * @return a new set of the linked TrackerNodes; empty if none
	 * @since 8.0.0
	 */
	public Set<TrackerNode> getDependents(Object script);

	/**
	 * Returns all direct dependent nodes of this node.
	 * @return all direct dependent nodes of this node.
	 */
	public Set<TrackerNode> getDirectDependents();

	/**
	 * Returns all associate nodes of this node.
	 * @return all associate nodes of this node.
	 */
	public Set<TrackerNode> getAssociates();

	/**
	 * Returns the associated TrackerNode of the associated field script of this tracker node.
	 * @param script field script to get the dependent 
	 * @return the linked TrackerNode; null if none
	 */
	public TrackerNode getDependent(Object script);

	/**
	 * Add a dependent node of the field script.
	 * @param script the field script to link this track node to its dependent nodes.
	 * @param dependent the TrackerNode to be added
	 */
	public void addDependent(Object script, TrackerNode dependent);

	/**
	 * Remove a dependent node of this node per the specified field script.
	 * @param script field script that link to the to be removed dependent tracker node.
	 * @return the removed TrackerNode
	 */
	public TrackerNode removeDependent(Object script);

	/** add associated Binding with this node
	 * @param binding the binding to add; a {@link ReferenceBinding} is kept
	 * apart from the {@link LoadBinding}s
	 */
	public void addBinding(Binding binding);

	/** Returns all associated Bindings.
	 * 
	 * @return associated Bindings.
	 */
	public Set<Binding> getBindings();

	/** Returns associated LoadBindings except ReferenceBindings.
	 * @return associated LoadBindings except ReferenceBindings.
	 * @since 6.0.1 
	 */
	public Set<LoadBinding> getLoadBindings();

	/** Returns associated ReferenceBindings.
	 * @return associated ReferenceBindings.
	 * @since 6.0.1
	 */
	public Set<ReferenceBinding> getReferenceBindings();

	/**
	 * Returns associated bean of this TrackerNode.
	 * @return associated bean of this TrackerNode.
	 */
	public Object getBean();

	/**
	 * Sets associated bean of this TrackerNode.
	 * @param bean the associated bean.
	 */
	public void setBean(Object bean);

	/**
	 * Returns associated field script of this TrackerNode.
	 * @return associated field script of this TrackerNode.
	 */
	public Object getFieldScript();

	/** add associated TrackerNode with this node
	 * @param srcnode the node to associate
	 * @since 6.5.5
	 */
	public void addAssociate(TrackerNode srcnode);

	/**
	 * tie property with tracker node of this node.
	 * @param propName the property name; if null, nothing is tied
	 * @param trackerNode the tracker node to tie to the property
	 * @since 6.5.5
	 */
	public void tieProperty(Object propName, TrackerNode trackerNode);

	/**
	 * get property, tracker node mapping map
	 * @return the mapping from property name to tracker node
	 * @since 6.5.5
	 */
	public Map<Object, ?> getPropNameMapping();

	/**
	 * Internal used only
	 * @param trackerNode the tracker node to look up
	 * @return boolean is the tracker node with specific propName in bracket mapped or not
	 * @since 9.6.0
	 */
	default boolean isPropNameNodeMapped(TrackerNode trackerNode) {
		return false;
	}
}
