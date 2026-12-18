/** DataHandlerInfo.java.

	Purpose:
		
	Description:
		
	History:
		2:17:29 PM Apr 24, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.util;

import java.util.List;
import java.util.Map;

import org.zkoss.util.Pair;

/**
 * A data handler info for {@link Configuration} to use.
 * @author jumperchen
 * @since 8.0.0
 */
public class DataHandlerInfo {
	private final String name;
	private final List<Pair<String, String>> scripts;
	private final List<Map<String, String>> links;
	private final boolean override;

	/**
	 * Construct the data handler info
	 * @param name the data attribute name
	 * @param scripts a list of Javascript files or the scripts of the data attribute handler (one or many)
	 * @param override true if the data handler is to override to another one. (Optional)
	 * @param links a list of the link elements of the data attribute handler,
	 * each as a map of attribute name to value (as read from zk.xml, the
	 * list is null if no link element is specified, or empty if the link
	 * elements have no attributes)
	 */
	public DataHandlerInfo(String name, List<Pair<String, String>> scripts, boolean override,
			List<Map<String, String>> links) {
		this.name = name;
		this.scripts = scripts;
		this.override = override;
		this.links = links;
	}

	/**
	 * Returns the attribute name.
	 *
	 * @return the data attribute name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Returns a list of Javascript files or the scripts of the data attribute handler.
	 *
	 * @return the list passed to the constructor (each pair is the src
	 * and the inline script text, as read from zk.xml)
	 */
	public List<Pair<String, String>> getScripts() {
		return scripts;
	}

	/**
	 * Returns whether the handler is to override another one.
	 *
	 * @return true if the handler overrides another one
	 */
	public boolean isOverride() {
		return override;
	}

	/**
	 * Returns a list of link
	 *
	 * @return the list passed to the constructor, or null if no link element is
	 * specified (it may be empty if the link elements have no attributes)
	 */
	public List<Map<String, String>> getLinks() {
		return links;
	}
}
