/* InitiatorInfo.java

	Purpose:
		
	Description:
		
	History:
		Fri Mar 31 14:24:37     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.metainfo;

import java.util.Map;

import org.zkoss.lang.Classes;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.util.Initiator;
import org.zkoss.zk.xel.Evaluator;
import org.zkoss.zk.xel.ExValue;

/**
 * The init directive in the ZUML page.
 *
 * <p>Note: we resolve the class by using Classes.forNameByThread.
 * In other words, it doesn't support the class defined in zscript.
 * Why not? Since there is no way to run zscript before the init directive
 * (and better performance).
 * </p>
 * <p>Note: it is not serializable.</p>
 *
 * @author tomyeh
 */
public class InitiatorInfo extends ArgumentInfo { //directive

	/** A class, an ExValue or an Initiator. */
	private Object _init;

	/** Constructs with a class, and {@link #newInitiator} will
	 * instantiate a new instance.
	 * @param cls the class of the initiator
	 * @param args the map of arguments (String name, String value).
	 * The values may contain EL expressions and are passed to
	 * {@link Initiator#doInit} after evaluated. Ignored if null.<br/>
	 * Notice that, once assigned, the map belongs to this object, and the caller
	 * shall not access it again
	 * @exception UiException if cls does not implement {@link Initiator}
	 * @since 3.6.2
	 */
	public InitiatorInfo(Class<? extends Initiator> cls, Map<String, String> args) {
		super(args);
		checkClass(cls);
		_init = cls;
	}

	/** Constructs with a class name and {@link #newInitiator} will
	 * instantiate a new instance.
	 *
	 * @param clsnm the class name; it could be an EL expression.
	 * A name containing a dot is resolved now, while a name without a dot
	 * (it might depend on &lt;?import?&gt;) or an EL expression is resolved
	 * when {@link #newInitiator} is called.
	 * @param args the map of arguments (String name, String value).
	 * The values may contain EL expressions and are passed to
	 * {@link Initiator#doInit} after evaluated. Ignored if null.<br/>
	 * Notice that, once assigned, the map belongs to this object, and the caller
	 * shall not access it again
	 * @exception ClassNotFoundException if the class is resolved now but not found
	 * @exception IllegalArgumentException if clsnm is null or empty
	 * @exception UiException if the class is resolved now but does not
	 * implement {@link Initiator}
	 * @since 3.6.2
	 */
	public InitiatorInfo(String clsnm, Map<String, String> args) throws ClassNotFoundException {
		super(args);

		if (clsnm == null || clsnm.length() == 0)
			throw new IllegalArgumentException();

		if (clsnm.indexOf("${") < 0) {
			if (clsnm.indexOf('.') >= 0) { //resolve it now
				try {
					final Class cls = Classes.forNameByThread(clsnm);
					checkClass(cls);
					_init = cls;
				} catch (ClassNotFoundException ex) {
					throw new ClassNotFoundException("Class not found: " + clsnm, ex);
				}
			} else { //it might depend on <?import?>
				_init = clsnm;
			}
		} else {
			_init = new ExValue(clsnm, String.class);
		}
	}

	/** Constructs with an initiator that will be reused each time
	 * {@link #newInitiator} is called.
	 * @param init the initiator
	 * @param args the map of arguments (String name, String value).
	 * The values may contain EL expressions and are passed to
	 * {@link Initiator#doInit} after evaluated. Ignored if null.<br/>
	 * Notice that, once assigned, the map belongs to this object, and the caller
	 * shall not access it again
	 * @exception IllegalArgumentException if init is null
	 * @since 3.6.2
	 */
	public InitiatorInfo(Initiator init, Map<String, String> args) {
		super(args);
		if (init == null)
			throw new IllegalArgumentException("null");
		_init = init;
	}

	private static void checkClass(Class<?> cls) {
		if (!Initiator.class.isAssignableFrom(cls))
			throw new UiException(Initiator.class + " must be implemented: " + cls);
	}

	/** Creates and returns the initiator, or null if no initiator is resolved.
	 * Notice that {@link Initiator#doInit} was called before returned.
	 * @param pgdef the page definition whose evaluator is used
	 * @param page the page used to evaluate the class name and the arguments,
	 * and to resolve the class
	 * @return the initiator, or null if the class name is an EL expression
	 * evaluated to null or an empty string
	 * @exception Exception if the class cannot be resolved or instantiated,
	 * or {@link Initiator#doInit} throws it
	 * @see #newInitiator(Evaluator, Page)
	 */
	public Initiator newInitiator(PageDefinition pgdef, Page page) throws Exception {
		return newInitiator(pgdef.getEvaluator(), page);
	}

	/** Creates and returns the initiator, or null if no initiator is resolved.
	 * Notice that {@link Initiator#doInit} was called before returned.
	 * If it was constructed with an initiator, that instance is returned.
	 * Otherwise a new instance is created each time by the no-argument
	 * constructor.
	 * @param eval the evaluator used to evaluate the class name and the arguments
	 * @param page the page used to evaluate them and to resolve the class.
	 * If null, the class is resolved by the class loader of the current thread.
	 * @return the initiator, or null if the class name is an EL expression
	 * evaluated to null or an empty string
	 * @exception ClassNotFoundException if the class is not found
	 * @exception UiException if the class does not implement {@link Initiator}
	 * @exception Exception if the class cannot be instantiated, or
	 * {@link Initiator#doInit} throws it
	 * @since 3.6.2
	 */
	public Initiator newInitiator(Evaluator eval, Page page) throws Exception {
		if (_init instanceof Initiator)
			return doInit((Initiator) _init, eval, page);

		String clsnm = null;
		if (_init instanceof ExValue) {
			clsnm = (String) ((ExValue) _init).getValue(eval, page);
			if (clsnm == null || clsnm.length() == 0) {
				return null;
			}
		} else if (_init instanceof String) {
			clsnm = (String) _init;
		}

		final Class<?> cls;
		if (clsnm != null) {
			try {
				cls = page != null ? page.resolveClass(clsnm) : Classes.forNameByThread(clsnm);
				checkClass(cls);
			} catch (ClassNotFoundException ex) {
				throw new ClassNotFoundException("Class not found: " + clsnm + " (" + _init + ")", ex);
			}
			if (clsnm.equals(_init))
				_init = cls; //cache it for better performance
		} else {
			cls = (Class<?>) _init;
		}
		return doInit((Initiator) cls.newInstance(), eval, page);
	}

	private Initiator doInit(Initiator init, Evaluator eval, Page page) throws Exception {
		final Map<String, Object> args = resolveArguments(eval, page);
		init.doInit(page, args);
		return init;
	}
}
