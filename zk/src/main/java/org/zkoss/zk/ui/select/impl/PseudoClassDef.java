/* PseudoClassDef.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:19:39 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.select.impl;

/**
 * The model of pseudo class definition
 * @since 6.0.0
 * @author simonpai
 */
public interface PseudoClassDef {

	/**
	 * Return true if the component qualifies this pseudo class.
	 * @param ctx 
	 * @param parameters
	 */
	public boolean accept(ComponentMatchCtx ctx, String... parameters);

}
