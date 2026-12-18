/** TreeBuilderFactory.java.

	Purpose:
		
	Description:
		
	History:
		4:49:47 PM Sep 25, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.metainfo;

import org.zkoss.lang.Classes;
import org.zkoss.zk.ui.UiException;

/**
 * A tree builder factory to load a parser dynamically
 * @author jumperchen
 * @since 8.0.0
 */
public class TreeBuilderFactory {
	/**
	 * Creates a tree builder depended on its file extension.
	 * <p>The tree builder class is the one specified by the language definition
	 * of the extension ({@link LanguageDefinition#getTreeBuilderClass}); it is
	 * instantiated with its no-argument constructor.
	 * If the language definition specifies none (or specifies the obsolete
	 * <code>org.zkoss.zk.ui.metainfo.XulTreeBuilder</code>),
	 * {@link XmlTreeBuilder} is used.
	 *
	 * @param extension the file extension, e.g., "zul". If null, "zul" is
	 * assumed.
	 * @return the new tree builder
	 * @throws DefinitionNotFoundException if no language definition is
	 * associated with the extension
	 * @throws UiException if failed to instantiate the tree builder class
	 */
	public static TreeBuilder makeBuilder(String extension) {
		LanguageDefinition ldf = LanguageDefinition.getByExtension(extension);
		String treeBuilderClass = ldf.getTreeBuilderClass();
		if (treeBuilderClass == null || "org.zkoss.zk.ui.metainfo.XulTreeBuilder".equals(treeBuilderClass))
			return new XmlTreeBuilder();
		try {
			return (TreeBuilder) Classes.newInstance(Classes.forNameByThread(treeBuilderClass), null);
		} catch (Exception ex) {
			throw UiException.Aide.wrap(ex);
		}
	}
}
