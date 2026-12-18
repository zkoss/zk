/* NodeInfo.java

	Purpose:
		
	Description:
		
	History:
		Wed Jul  6 19:18:11 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zk.ui.metainfo;

import java.util.List;

import org.zkoss.zk.xel.Evaluator;
import org.zkoss.zk.xel.EvaluatorRef;

/**
 * Represent a node in a ZUML metainfo tree.
 * @author tomyeh
 * @since 6.0.0
 */
public interface NodeInfo {
	/** Returns the parent, or null if it has no parent
	 * (a {@link PageDefinition}, the root node, never has one).
	 *
	 * @return the parent, or null if this node has no parent
	 */
	public NodeInfo getParent();

	/** Returns a readonly list of children.
	 *
	 * <p>Note: the returned list is readonly. To modify, please use
	 * {@link #appendChild} and {@link #removeChild} instead.
	 *
	 * @return the children in order. It is empty if this node does not allow
	 * children (never null once the node is constructed).
	 */
	public List<NodeInfo> getChildren();

	/** Appends a child to the end of the children.
	 * If child has another parent, it is removed from that parent first.
	 * The evaluator reference of child and its descendants becomes
	 * that of this node.
	 *
	 * @param child the child to append
	 * @throws org.zkoss.zk.ui.UiException if this node does not allow children
	 * (e.g., a {@link TextInfo})
	 */
	public void appendChild(NodeInfo child);

	/** Removes a child.
	 * The evaluator reference of child and its descendants becomes null.
	 *
	 * @param child the child to remove
	 * @return true if child was a child of this node and is removed;
	 * false otherwise
	 */
	public boolean removeChild(NodeInfo child);

	/** Returns the page definition, i.e., the root node, or null if not available.
	 * It is not available if this node has no evaluator reference, or the
	 * reference is not based on a page definition.
	 *
	 * @return the page definition, or null if not available
	 */
	public PageDefinition getPageDefinition();

	/** Returns the evaluator.
	 * <p>All nodes in the same ZUML tree has the same evaluator reference
	 * (inherited from the root node, {@link PageDefinition#getEvaluatorRef}).
	 *
	 * @return the evaluator, or null if this node has no evaluator reference
	 */
	public Evaluator getEvaluator();

	/** Returns the evaluator reference.
	 *
	 * @return the evaluator reference, or null if it has not been assigned
	 * (e.g., a node that has not been appended to a parent yet)
	 */
	public EvaluatorRef getEvaluatorRef();
}
