/** XulTreeBuilder.java.

	Purpose:
		
	Description:
		
	History:
		4:55:38 PM Sep 25, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.metainfo;

import java.io.File;
import java.io.Reader;
import java.net.URL;

import org.zkoss.idom.Document;
import org.zkoss.idom.input.SAXBuilder;

/**
 * A tree builder for parsing XML format.
 * The parser is namespace-aware and does not validate; it ignores comments
 * and coalesces CDATA sections with the adjacent text.
 * @author jumperchen
 * @since 8.0.0
 */
public class XmlTreeBuilder implements TreeBuilder {

	/** Parses the XML file.
	 *
	 * @param file the file to parse
	 * @return the document
	 * @throws Exception if failed to read or parse the file
	 */
	public Document parse(File file) throws Exception {
		return new SAXBuilder(true, false, true).build(file);
	}

	/** Parses the XML content from a URL.
	 *
	 * @param url the URL to read from
	 * @return the document
	 * @throws Exception if failed to read or parse the content
	 */
	public Document parse(URL url) throws Exception {
		return new SAXBuilder(true, false, true).build(url);
	}

	/** Parses the XML content from a reader.
	 *
	 * @param reader the reader to read from
	 * @return the document
	 * @throws Exception if failed to read or parse the content
	 */
	public Document parse(Reader reader) throws Exception {
		return new SAXBuilder(true, false, true).build(reader);
	}

}
