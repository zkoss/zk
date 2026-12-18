/* Picture.java

	Purpose:
		
	Description:
		
	History:
		11:57 AM 2023/8/23, Created by jumperchen

Copyright (C) 2023 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <picture>} element: alternative versions of an image, given as zero or more
 * {@link Source} elements followed by one {@link Img}.
 *
 * @author jumperchen
 * @since 10.0.0
 */
public class Picture extends AbstractTag {
	/** Constructs a {@code <picture>} element. */
	public Picture() {
		super("picture");
	}
}
