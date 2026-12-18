/** TreeBuilder.java.

	Purpose:
		
	Description:
		
	History:
		4:44:33 PM Sep 25, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.metainfo;

import java.io.File;
import java.io.Reader;
import java.net.URL;

import org.zkoss.idom.Document;

/**
 * A tree builder for parsing a page to {@link Document}.
 * The implementation class of a language is specified by
 * {@link LanguageDefinition#getTreeBuilderClass}, and
 * {@link TreeBuilderFactory#makeBuilder} creates it.
 * @author jumperchen
 * @since 8.0.0
 */
public interface TreeBuilder {
	/**
	 * Parse the content of a file to a {@link Document}
	 *
	 * @param file the file to parse
	 * @return the document
	 * @throws Exception if failed to read or parse the file
	 */
	public Document parse(File file) throws Exception;

	/**
	 * Parse the content from a URL to a {@link Document}
	 *
	 * @param url the URL to read from
	 * @return the document
	 * @throws Exception if failed to read or parse the content
	 */
	public Document parse(URL url) throws Exception;

	/**
	 * Parse the content from a Reader to a {@link Document}
	 *
	 * @param reader the reader to read from
	 * @return the document
	 * @throws Exception if failed to read or parse the content
	 */
	public Document parse(Reader reader) throws Exception;
}
