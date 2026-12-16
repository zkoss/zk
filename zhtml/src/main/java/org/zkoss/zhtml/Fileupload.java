/* Fileupload.java

	Purpose:
		
	Description:
		
	History:
		Thu Nov 24 15:11:04     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

/**
 * A file upload dialog that lets the user upload files. It is the same as
 * {@link org.zkoss.zul.Fileupload}; this class lets zscript code in a page of the {@code xhtml}
 * language, which imports {@code org.zkoss.zhtml.*}, use it without importing
 * {@code org.zkoss.zul}. It is not an XHTML element.
 *
 * <p>To open the upload dialog, call {@link #get()} or {@link #get(String, String)}; to embed it
 * in the page instead, create it as a component and listen to the {@code onUpload} event, as with
 * {@link org.zkoss.zul.Fileupload}.
 *
 * @author tomyeh
 */
public class Fileupload extends org.zkoss.zul.Fileupload {
}
