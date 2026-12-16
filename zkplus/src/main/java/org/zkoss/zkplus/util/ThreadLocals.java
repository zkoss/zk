/* ThreadLocals.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Thu Sep 21 10:07:46     2006, Created by henrichen
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zkplus.util;

import java.lang.reflect.Field;

import org.zkoss.lang.Classes;
import org.zkoss.lang.SystemException;
import org.zkoss.lang.reflect.Fields;

/**
 * Utilities to access the {@link ThreadLocal} held in a static field of a
 * class by reflection, even if the field is private.
 * {@link ThreadLocalListener} uses it to copy such values between threads.
 *
 * @author henrichen
 * @since 3.0.6
 */
public class ThreadLocals {
	/** Returns the {@link ThreadLocal} held in the given static field of the
	 * class of the given name.
	 * The class is loaded by the current thread's context class loader.
	 * @param clsname the fully qualified class name.
	 * @param fldname the name of the static field holding the ThreadLocal.
	 * @return the ThreadLocal held in the field.
	 * @throws SystemException if the class or the field is not found.
	 */
	public static ThreadLocal getThreadLocal(String clsname, String fldname) {
		try {
			Class cls = Classes.forNameByThread(clsname);
			return getThreadLocal(cls, fldname);
		} catch (ClassNotFoundException ex) {
			throw SystemException.Aide.wrap(ex);
		}
	}

	/** Returns the {@link ThreadLocal} held in the given static field of the
	 * given class.
	 * @param cls the class declaring the field.
	 * @param fldname the name of the static field holding the ThreadLocal.
	 * @return the ThreadLocal held in the field.
	 * @throws SystemException if the field is not found.
	 */
	public static ThreadLocal getThreadLocal(Class cls, String fldname) {
		Field fld = null;
		boolean acs = false;
		try {
			fld = cls.getDeclaredField(fldname);
			acs = fld.isAccessible();
			fld.setAccessible(true);
			return (ThreadLocal) fld.get(cls); //class static field, a ThreadLocal
		} catch (java.lang.NoSuchFieldException ex) {
			throw SystemException.Aide.wrap(ex);
		} catch (java.lang.IllegalAccessException ex) {
			throw SystemException.Aide.wrap(ex);
		} finally {
			if (fld != null)
				Fields.setAccessible(fld, acs);
		}
	}
}
