/** NamespaceParser.java.

	Purpose:
		
	Description:
		
	History:
		2:18:08 PM Jul 18, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.zk.ui.metainfo;

import org.zkoss.idom.Attribute;

/**
 * A namespace parser to handle the different namespace for the attributes
 * @author jumperchen
 * @since 7.0.3
 */
public interface NamespaceParser {

	/**
	 * Checks whether the namespace URI is used for this Namespace Parser.
	 *
	 * @param nsURI the namespace URI of an attribute, or an empty string if
	 * the attribute has no namespace
	 * @return true if this parser handles the attributes of the namespace
	 */
	public boolean isMatched(String nsURI);

	/**
	 * Parses the content with the current namespace parser.
	 * It is called only if {@link #isMatched} returns true for the namespace
	 * of the attribute.
	 *
	 * @param attr the attribute to parse
	 * @param compInfo the component info that the attribute belongs to
	 * @param pgdef the page definition being parsed
	 * @return true if the attribute is handled, so the next namespace parsers
	 * and the default handling of the attribute are skipped
	 * @exception Exception if it fails to parse the attribute
	 */
	public boolean parse(Attribute attr, ComponentInfo compInfo, PageDefinition pgdef) throws Exception;

	/**
	 * Returns the namespace parser's priority, higher is the first.
	 *
	 * @return the priority
	 */
	public int getPriority();
}
