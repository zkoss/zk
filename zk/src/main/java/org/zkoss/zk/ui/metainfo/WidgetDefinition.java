/* WidgetDefinition.java

	Purpose:
		
	Description:
		
	History:
		Thu Oct 16 10:48:43     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.metainfo;

import java.util.Collection;

/**
 * A widget definition.
 * A widget is an UI object at the client.
 *
 * @author tomyeh
 * @since 5.0.0
 * @see LanguageDefinition#getWidgetDefinition
 */
public interface WidgetDefinition {
	/** Returns the widget class (a JavaScript class).
	 *
	 * @return the widget class name, such as <code>zul.wgt.Button</code>
	 */
	public String getWidgetClass();

	/** Returns a collection of the mold names that have the mold URI.
	 *
	 * @return the mold names added so far, or an empty collection
	 */
	public Collection<String> getMoldNames();

	/** Returns whether the mold URI exists for the given mold.
	 *
	 * @param name the mold name
	 * @return true if {@link #addMold} was called for the mold
	 */
	public boolean hasMold(String name);

	/** Adds the mold URI for the specified mold.
	 *
	 * @param name the mold name.
	 * @param moldURI an URI of the mold. A null URI is stored too:
	 * {@link #hasMold} then returns true and {@link #getMoldURI} null.
	 * @throws IllegalArgumentException if name is null or empty
	 * @since 5.0.4
	 */
	public void addMold(String name, String moldURI);

	/** Returns the URI (String) of the template to generate the mold,
	 * or null if not available.
	 * For Ajax clients, the template is a JavaScript method.
	 *
	 * @param name the mold name
	 * @return an URI in String
	 * @see org.zkoss.zk.ui.AbstractComponent#redraw
	 */
	public String getMoldURI(String name);

	/** Returns whether to preserve the blank text.
	 * If false, the blank text (a non-empty string consisting of whitespaces)
	 * are ignored.
	 * If true, they are converted to a label child.
	 *
	 * <p>The value is taken from the component definition
	 * ({@link ComponentDefinition#isBlankPreserved}). At the client, it matters
	 * only to widgets declared in iZUML (the client-side ZUML): if true, the
	 * widget class is registered so the blank text between its children is
	 * kept.
	 *
	 * @return true if the blank text is converted to a label child
	 */
	public boolean isBlankPreserved();
}
