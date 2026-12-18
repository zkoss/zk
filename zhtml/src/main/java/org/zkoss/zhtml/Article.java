/* Article.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 14 10:17:42 2017, Created by jameschu

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;

/**
 * The {@code <article>} element: a self-contained composition, such as a blog post or a news story.
 *
 * @author jameschu
 */
public class Article extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <article>} element.
	 */
	public Article() {
		super("article");
	}
}
