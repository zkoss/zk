/* Caption.java

	Purpose:
		
	Description:
		
	History:
		Tue Oct 11 14:31:07     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.LabelImageElement;

/**
 * The header of a {@link Groupbox}, {@link Window}, {@link Panel}, {@link Tab}
 * or {@link LayoutRegion}. It shows a label ({@link #setLabel}) and an image,
 * and may contain other components for a richer header. It is always placed as
 * the first child of its parent.
 *
 * <p>If the parent also has a title, the caption shows "title - label".
 * In a {@link Window} or a {@link Panel}, the caption also shows the parent's
 * minimize, maximize and close buttons (and the collapse button of a panel)
 * when they are enabled. In a {@link Tab}, a caption is rendered only in ZK EE.
 * In a {@link LayoutRegion}, ZK EE renders it as the header, while ZK CE
 * renders it in place of the region's content.
 *
 * <pre>{@code
 * <groupbox>
 *     <caption label="Options" iconSclass="z-icon-cog">
 *         <button label="Reset"/>
 *     </caption>
 *     <checkbox label="Enabled"/>
 * </groupbox>
 * }</pre>
 *
 * <p>Default {@link #getZclass}: "z-caption" (since 3.5.0).
 *
 * @author tomyeh
 */
public class Caption extends LabelImageElement {
	/**
	 * Constructs a caption with no label and no image.
	 */
	public Caption() {
	}

	/**
	 * Constructs a caption with a label.
	 * @param label the label, or null for no label
	 */
	public Caption(String label) {
		super(label);
	}

	/**
	 * Constructs a caption with a label and an image.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null for no image
	 */
	public Caption(String label, String src) {
		super(label, src);
	}

	public String getZclass() {
		return _zclass == null ? "z-caption" : _zclass;
	}

	/**
	 * Checks the new parent.
	 * @throws UiException if parent is not null and not a {@link Window},
	 * {@link Groupbox}, {@link Panel}, {@link Tab} or {@link LayoutRegion}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Window) && !(parent instanceof Groupbox) && !(parent instanceof Panel)
				&& !(parent instanceof Tab) && !(parent instanceof LayoutRegion))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}
}
