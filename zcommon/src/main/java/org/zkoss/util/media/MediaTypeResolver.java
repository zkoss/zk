/* MediaTypeResolver.java

	Purpose:
		
	Description:
		
	History:
		Fri Nov 13 09:29:08 CST 2015, Created by wenning

Copyright (C) 2015 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.util.media;

/**
 * The MediaTypeResolver interface.
 *
 * <p>For using customized class for content-type
 * <p>ZK default will be used, if not implemented.
 * Specify the library property of <code>org.zkoss.util.media.MediaTypeResolverImpl.class</code>
 * in zk.xml to provide a customized class for content-type. (since 7.0.1)
 * <p>{@link ContentTypes#getContentType} asks the resolver first, and falls back
 * to the default mapping if the resolver returns null.
 * <p>For example, if the library property {@code org.zkoss.web.util.resource.dir}
 * in zk.xml is "/WEB-INF/cwr", and src in your zul is "~./yourfile.jpg",
 * "yourfile.jpg" is loaded from "/WEB-INF/cwr" and its content-type is
 * resolved by the customized class (with the extension as the format).
 * @author wenning
 * @since 8.0.1
 */
public interface MediaTypeResolver {

	/** Returns the content-type of the specified format for the specified filename extension,
	 * or null if not found.
	 *
	 * @param format the format, i.e., the filename extension in lower case, such as "jpg"
	 * @return the content type, such as "image/jpeg", or null if not found
	 */
	public String resolve(String format);

}
