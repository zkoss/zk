/* Macro.java

	Purpose:
		
	Description:
		
	History:
		Wed Feb 21 23:05:29     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.ext;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.IdSpace;

/**
 * Implemented with {@link org.zkoss.zk.ui.Component} to represent
 * a macro component.
 *
 * @author tomyeh
 */
public interface Macro extends AfterCompose, IdSpace, DynamicPropertied {
	/** Sets the macro URI.
	 * It affects only this component.
	 *
	 * <p>Note: this method calls {@link #recreate} automatically
	 * if uri is changed and this component has a parent.
	 *
	 * @param uri the URI of this macro. If null, the default is used, i.e.,
	 * the one defined in the macro definition.
	 * @throws IllegalArgumentException if uri is an empty string
	 * (the standard implementation, {@code HtmlMacroComponent})
	 * @see #getMacroURI
	 */
	public void setMacroURI(String uri);

	/** Returns the macro URI.
	 * <p>If {@link #setMacroURI} wasn't called, it returns the URI
	 * defined in the macro definition.
	 * @return the macro URI
	 * @since 3.6.0
	 */
	public String getMacroURI();

	/** Detaches all child components and then recreate them.
	 *
	 * <p>It is used if you have assigned new values to dynamic properties
	 * and want to re-create child components to reflect the new values.
	 * Note: it is convenient but the performance is better if you can manipulate
	 * only the child components that need to be changed.
	 */
	public void recreate();

	/** Returns whether this is an inline macro.
	 * The standard implementation returns whether its component definition
	 * ({@link org.zkoss.zk.ui.metainfo.ComponentDefinition#isInlineMacro})
	 * is an inline macro.
	 *
	 * @return true if this is an inline macro
	 * @since 2.4.0
	 */
	public boolean isInline();

	/** Sets the parent to the given one and insert the children of
	 * the inline macro right before the given sibling (beforeSibling).
	 *
	 * <p>This method is used only internally.
	 *
	 * <p>Notice that when {@link org.zkoss.zk.ui.AbstractComponent#insertBefore}
	 * is called to insert an inline macro ({@link #isInline}),
	 * the invocation will be forwarded to this method.
	 * It is called only {@link #isInline} is true.
	 *
	 * @param parent the parent
	 * @param beforeSibling a child of the parent that the macro component
	 * will be inserted before
	 * @return true if at least one child has been inserted
	 * @exception InternalError if {@link #isInline} is false
	 * (thrown by the standard implementation, {@code HtmlMacroComponent})
	 * @since 5.0.4
	 */
	public boolean setInlineParent(Component parent, Component beforeSibling);
}
