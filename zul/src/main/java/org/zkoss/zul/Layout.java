/* Layout.java

	Purpose:
		
	Description:
		
	History:
		Fri Aug  5 17:10:51 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zul.impl.XulElement;

/**
 * The base class of {@link Hlayout} and {@link Vlayout}, which lay out their
 * children in one row or one column with a spacing between adjacent children.
 * @author tomyeh
 * @since 5.0.8
 */
public class Layout extends XulElement {
	private String _spacing = "0.3em";

	/** Returns the spacing between adjacent children, or null to leave it to CSS.
	 * The browser applies it as the right padding (in {@link Hlayout}) or the bottom
	 * padding (in {@link Vlayout}) of the block wrapping each child except the last.
	 * <p>Default: "0.3em". A spacing of "0.3em" is not rendered when the component is
	 * first rendered, so the browser then uses the client widget's own default, 5px.
	 * @return the spacing, or null if it is left to CSS
	 * @see #setSpacing
	 */
	public String getSpacing() {
		return _spacing;
	}

	/** Sets the spacing between adjacent children.
	 * @param spacing the spacing (such as "0", "5px", "3pt" or "1em").
	 * Empty ("") is stored as null. If null or "auto", no inline padding is set,
	 * so the spacing can be customized from CSS.
	 * @see #getSpacing
	 */
	public void setSpacing(String spacing) {
		if (spacing != null && spacing.length() == 0)
			spacing = null;
		if (!Objects.equals(_spacing, spacing)) {
			_spacing = spacing;
			smartUpdate("spacing", _spacing);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (!"0.3em".equals(_spacing))
			renderer.render("spacing", _spacing);
	}
}
