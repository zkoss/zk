/* ConditionType.java

	Purpose:
		
	Description:
		
	History:
		2011/11/24 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.sys;

/**
 * The condition type of a load or save binding, i.e. when the binding is executed.
 * @author dennis
 * @since 6.0.0
 */
public enum ConditionType {

	/** The binding is executed promptly, without waiting for a command. */
	PROMPT,
	/** The binding is executed before the specified command. */
	BEFORE_COMMAND,
	/** The binding is executed after the specified command. */
	AFTER_COMMAND
}
