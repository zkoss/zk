/* SimpleClassResolver.java

	Purpose:
		
	Description:
		
	History:
		Wed Jul 27 13:35:10 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.lang;

/**
 * A simple resolver that depends on {@link Classes#forNameByThread}.
 * @author tomyeh
 * @since 6.0.0
 * @see ImportedClassResolver
 */
public class SimpleClassResolver implements ClassResolver, java.io.Serializable {
	/** Resolves the class by {@link Classes#forNameByThread}.
	 * @param clsnm the class name
	 * @return the class
	 * @exception ClassNotFoundException if the class is not found
	 */
	public Class resolveClass(String clsnm) throws ClassNotFoundException {
		return Classes.forNameByThread(clsnm);
	}
}
