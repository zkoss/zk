/* Hlayout.java

{{IS_NOTE
	Purpose:

	Description:

	History:
		Aug 6, 2010 11:34:20 AM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;

/**
 * A layout that places its children horizontally, side by side, with
 * {@link #getSpacing} between adjacent children and aligned vertically by
 * {@link #getValign}. Each child is wrapped in its own inline block.
 *
 * <p>Default {@link #getZclass}: "z-hlayout".
 * @author jumperchen
 * @since 5.0.4
 */
public class Hlayout extends Layout {

	private String _valign = "top"; // middle, bottom

	/** Returns how the children are aligned vertically: "top", "middle" or "bottom".
	 * <p>Default: "top".
	 * @return the vertical alignment, "top" by default
	 * @since 6.0.0
	 */
	public String getValign() {
		return _valign;
	}

	/** Sets how the children are aligned vertically.
	 * @param valign "top", "middle" or "bottom"; null means "top".
	 * Any other value is kept and sent to the client, where it aligns the children like
	 * "top".
	 * @see #getValign
	 */
	public void setValign(String valign) {
		if (valign == null)
			valign = "top";
		if (!Objects.equals(_valign, valign)) {
			_valign = valign;
			smartUpdate("valign", valign);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (!"top".equals(_valign))
			renderer.render("valign", _valign);
	}

	public String getZclass() {
		return _zclass == null ? "z-hlayout" : _zclass;
	}
}
