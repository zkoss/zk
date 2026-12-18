/* URLReader.java

	Purpose:
		
	Description:
		
	History:
		Tue Aug 19 16:05:22     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.io;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.URL;

/**
 * Convenience class for reading characters from the resource of a URL.
 *
 * @author tomyeh
 * @since 3.0.8
 */
public class URLReader extends InputStreamReader {
   /**
    * Creates a new URLReader, given the resource URL to read from.
    *
    * @param url the URL of the resource to read
    * @param charset the charset to decode the resource, such as UTF-8.
    * It cannot be null.
    * @exception java.io.FileNotFoundException  if the resource does not exist,
	* is a directory rather than a regular file,
	* or for some other reason cannot be opened for reading.
    * @throws IOException if the resource cannot be opened, or the charset is
    * not supported
    */
    public URLReader(URL url, String charset) throws IOException {
		super(openStream(url), charset);
    }
    private static InputStream openStream(URL url) throws IOException {
    	return url.openStream();
    }
}
