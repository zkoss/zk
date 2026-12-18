/* VariableResolverInfo.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun  1 18:12:56     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.metainfo;

import java.util.Map;

import org.zkoss.lang.Classes;
import org.zkoss.xel.VariableResolver;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.xel.Evaluator;
import org.zkoss.zk.xel.ExValue;

/**
 * A definition of the variable resolver ({@link VariableResolver}).
 *
 * <p>Note: we resolve the class by using Classes.forNameByThread.
 * In other words, it doesn't support the class defined in zscript.
 * Why not? Since there is no way to run zscript before
 * the variable-resolver directive (and better performance).
 * </p>
 * <p>Note: it is not serializable.</p>
 *
 * <p>If arguments are specified, a variable resolver class is instantiated
 * by its constructor that accepts a {@link Map} of the evaluated arguments,
 * or else the one that accepts an <code>Object[]</code> (the arguments named
 * <code>arg0</code>, <code>arg1</code>, ... come first, then the rest, in
 * order). If there is no such constructor, or no argument is specified,
 * the no-argument constructor is used.
 *
 * @author tomyeh
 */
public class VariableResolverInfo extends ArgumentInfo { //directive

	/** A class, an ExValue or an VariableResolver. */
	private Object _resolver;

	/** Constructs with a class.
	 * @param cls the variable resolver class
	 * @param args the map of arguments. Ignored if null.<br/>
	 * Notice that, once assigned, the map belongs to this object, and the caller
	 * shall not access it again
	 * @throws UiException if cls does not implement {@link VariableResolver}
	 * @since 3.6.2
	 */
	public VariableResolverInfo(Class<? extends VariableResolver> cls, Map<String, String> args) {
		super(args);
		checkClass(cls);
		_resolver = cls;
	}

	/** Constructs with a class.
	 *
	 * @param cls the variable resolver class
	 * @throws UiException if cls does not implement {@link VariableResolver}
	 */
	public VariableResolverInfo(Class<? extends VariableResolver> cls) {
		this(cls, null);
	}

	private static void checkClass(Class<?> cls) {
		if (!VariableResolver.class.isAssignableFrom(cls))
			throw new UiException(VariableResolver.class + " must be implemented: " + cls);
	}

	/** Constructs with a class name.
	 *
	 * @param clsnm the class name; it could be an EL expression.
	 * A name without a dot is resolved when {@link #newVariableResolver} is
	 * called (so it may depend on the imported classes of the page), and so is
	 * an EL expression. Otherwise, it is resolved now.
	 * @param args the map of arguments. Ignored if null.<br/>
	 * Notice that, once assigned, the map belongs to this object, and the caller
	 * shall not access it again
	 * @throws ClassNotFoundException if the class is resolved now and not found
	 * @throws IllegalArgumentException if clsnm is null or empty
	 * @throws UiException if the class is resolved now and does not implement
	 * {@link VariableResolver}
	 * @since 3.6.2
	 */
	public VariableResolverInfo(String clsnm, Map<String, String> args) throws ClassNotFoundException {
		super(args);

		if (clsnm == null || clsnm.length() == 0)
			throw new IllegalArgumentException("empty");

		if (clsnm.indexOf("${") < 0) {
			if (clsnm.indexOf('.') >= 0) { //resolve it now
				try {
					final Class<?> cls = Classes.forNameByThread(clsnm);
					checkClass(cls);
					_resolver = cls;
				} catch (ClassNotFoundException ex) {
					throw new ClassNotFoundException("Class not found: " + clsnm, ex);
				}
			} else { //it might depend on <?import?>
				_resolver = clsnm;
			}
		} else {
			_resolver = new ExValue(clsnm, String.class);
		}
	}

	/** Constructs with a class name.
	 *
	 * @param clsnm the class name; it could be an EL expression.
	 * @throws ClassNotFoundException if the class is resolved now and not found
	 * @throws IllegalArgumentException if clsnm is null or empty
	 * @throws UiException if the class is resolved now and does not implement
	 * {@link VariableResolver}
	 * @see #VariableResolverInfo(String, Map)
	 */
	public VariableResolverInfo(String clsnm) throws ClassNotFoundException {
		this(clsnm, null);
	}

	/** Constructs with an initiator that will be reuse each time
	 * {@link #newVariableResolver} is called.
	 *
	 * @param resolver the variable resolver (never null)
	 * @throws IllegalArgumentException if resolver is null
	 */
	public VariableResolverInfo(VariableResolver resolver) {
		super(null);

		if (resolver == null)
			throw new IllegalArgumentException("null");
		_resolver = resolver;
	}

	/** Creates and returns the variable resolver for the specified page.
	 *
	 * @param pgdef the page definition that provides the evaluator
	 * @param page the page
	 * @return the variable resolver, or null if the class name is an EL
	 * expression evaluated to null or an empty string. If this info was
	 * constructed with a variable resolver, the same one is returned each time.
	 * @throws Exception if failed to resolve the class (e.g.,
	 * {@link ClassNotFoundException}, or {@link UiException} if it does not
	 * implement {@link VariableResolver}), or to instantiate it
	 * @see #newVariableResolver(Evaluator, Page)
	 */
	public VariableResolver newVariableResolver(PageDefinition pgdef, Page page) throws Exception {
		return newVariableResolver(pgdef.getEvaluator(), page);
	}

	/** Creates and returns the variable resolver for the specified page.
	 *
	 * @param eval the evaluator used to evaluate the class name and the arguments
	 * @param page the page. The class name is resolved by
	 * {@link Page#resolveClass} if not null; otherwise by the thread's
	 * class loader.
	 * @return the variable resolver, or null if the class name is an EL
	 * expression evaluated to null or an empty string. If this info was
	 * constructed with a variable resolver, the same one is returned each time.
	 * @throws Exception if failed to resolve the class (e.g.,
	 * {@link ClassNotFoundException}, or {@link UiException} if it does not
	 * implement {@link VariableResolver}), or to instantiate it
	 * @since 3.6.2
	 */
	public VariableResolver newVariableResolver(Evaluator eval, Page page) throws Exception {
		if (_resolver instanceof VariableResolver)
			return (VariableResolver) _resolver;

		String clsnm = null;
		if (_resolver instanceof ExValue) {
			clsnm = (String) ((ExValue) _resolver).getValue(eval, page);
			if (clsnm == null || clsnm.length() == 0) {
				return null;
			}
		} else if (_resolver instanceof String) {
			clsnm = (String) _resolver;
		}

		final Class<?> cls;
		if (clsnm != null) {
			try {
				cls = page != null ? page.resolveClass(clsnm) : Classes.forNameByThread(clsnm);
				checkClass(cls);
			} catch (ClassNotFoundException ex) {
				throw new ClassNotFoundException("Class not found: " + clsnm + " (" + _resolver + ")", ex);
			}
			if (clsnm.equals(_resolver))
				_resolver = cls; //cache it for better performance
		} else {
			cls = (Class<?>) _resolver;
		}

		return (VariableResolver) newInstance(cls, eval, page);
	}

	public String toString() {
		return "[variable-resolver " + _resolver + "]";
	}
}
