/** ShadowElementCtrl.java.

	Purpose:
		
	Description:
		
	History:
		11:50:50 AM Oct 27, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui;

/**
 * An additional interface implemented by a {@link ShadowElement} for the
 * framework and the shadow host to control it. Applications rarely need to
 * call it.
 * @author jumperchen
 * @since 8.0.0
 */
public interface ShadowElementCtrl {
	/**
	 * Sets the owner component that hosts this shadow element.
	 * @param host the host of the shadow element
	 * @param insertBefore a component or a shadow element to indicate where the
	 * shadow's insertion point is added.
	 */
	public void setShadowHost(Component host, Component insertBefore);

	/** Called before the host removes a child.
	 * @param child the child to be removed (never null)
	 * @param indexOfChild the index of the removed child
	 */
	public void beforeHostChildRemoved(Component child, int indexOfChild);

	/** Called before the parent of the host changes.
	 * @param parent the new parent. If null, it means detachment.
	 */
	public void beforeHostParentChanged(Component parent);

	/** Called before the host adds a child.
	 * @param child the child to be added (never null).
	 * @param insertBefore the child that the new child will be inserted
	 * before. If null, the new child will be the last child.
	 * @param indexOfInsertBefore the index of insertBefore, if any; otherwise -1.
	 */
	public void beforeHostChildAdded(Component child, Component insertBefore, int indexOfInsertBefore);

	/** Called when a child is added to the host.
	 * @param child the child has been added (never null).
	 * @param indexOfChild the index of the added child.
	 */
	public void afterHostChildAdded(Component child, int indexOfChild);

	/** Called when a child is removed from the host.
	 * @param child the child that has been removed (never null).
	 */
	public void afterHostChildRemoved(Component child);

	/**
	 * Returns whether the shadow element contains a dynamic value. If true,
	 * the shadow element is not destroyed after it is evaluated.
	 * <p>Default: false, unless a dynamic value is detected from its data-binding
	 * annotations (such as {@code @load} or {@code @bind}).
	 * @return true if the shadow element contains a dynamic value
	 * @see #setDynamicValue
	 */
	public boolean isDynamicValue();

	/**
	 * Sets whether the shadow element contains a dynamic value. If true,
	 * the shadow element is not destroyed after it is evaluated; if false,
	 * whether it is dynamic is detected from its data-binding annotations
	 * (such as {@code @load} or {@code @bind}) automatically.
	 * @param dynamicValue whether the shadow element contains a dynamic value
	 * @see #isDynamicValue
	 * @since 8.0.1
	 */
	public void setDynamicValue(boolean dynamicValue);

	/**
	 * Returns the shadow host of the root shadow element this shadow element
	 * belongs to (itself if it has no parent), if any.
	 * @return the host component, or null if none
	 */
	public Component getShadowHostIfAny();

	/** Returns the value of the variable of the given name, defined by
	 * this shadow element for the given child, or null if not found.
	 * For example, {@code <forEach>} defines {@code each} for each of its
	 * distributed components.
	 *
	 * <p>Notice that it doesn't check any variable defined in
	 * {@link org.zkoss.xel.VariableResolver}
	 * (of {@link Page#addVariableResolver}).
	 *
	 * @param child the child component of the shadow host
	 * @param name the name of the variable
	 * @param recurse whether to look up the parent shadow elements as well
	 * if not found. If true, it looks up all parents until found.
	 * @return the value of the variable, or null if not found
	 */
	public Object resolveVariable(Component child, String name, boolean recurse);

	/**
	 * Returns the next insertion point: a component, a shadow element, or null.
	 * @return a component, a shadow element, or null
	 */
	public Component getNextInsertion();

	/**
	 * Returns the previous insertion point: a component, a shadow element, or null.
	 * @return a component, a shadow element, or null
	 */
	public Component getPreviousInsertion();

	/**
	 * Returns the first component of its insertion range.
	 * @return the first component, or null if the range is empty
	 */
	public Component getFirstInsertion();

	/**
	 * Returns the last component of its insertion range.
	 * @return the last component, or null if the range is empty
	 */
	public Component getLastInsertion();

	/**
	 * Called when a child of the host is added into this shadow element.
	 * @param child the child that was added to the host
	 */
	public void onHostChildAdded(Component child);

	/**
	 * Called when a child of the host is removed from this shadow element.
	 * @param child the child that was removed from the host
	 */
	public void onHostChildRemoved(Component child);
}
