/* Messagebox.java

	Purpose:
		
	Description:
		
	History:
		Thu Nov 24 15:09:25     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

/**
 * A message box. It is the same as {@link org.zkoss.zul.Messagebox}; this class lets zscript code
 * in a page of the {@code xhtml} language, which imports {@code org.zkoss.zhtml.*}, use it without
 * importing {@code org.zkoss.zul}. It is not an XHTML element.
 *
 * <p>Do not create a {@link Messagebox} directly; call {@link #show} instead.
 *
 * @author tomyeh
 */
public class Messagebox extends org.zkoss.zul.Messagebox {
}
