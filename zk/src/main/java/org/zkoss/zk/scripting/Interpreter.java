/* Interpreter.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun  1 14:51:22     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.scripting;

import org.zkoss.xel.Function;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.ext.Scope;

/**
 * Represents an interpreter that can interpret the scripting codes.
 *
 * <p>It is easier to implement by extending
 * from {@link org.zkoss.zk.scripting.util.GenericInterpreter}.
 *
 * @author tomyeh
 */
public interface Interpreter {
	/** Initializes the interpreter.
	 * It is called once when the new instance of interpreter is constructed.
	 *
	 * @param owner the page that owns this interpreter
	 * @param zslang the language this interpreter is associated with
	 */
	public void init(Page owner, String zslang);

	/** Called when the interpreter is about to be destroyed.
	 * After called, this interpreter cannot be used again.
	 */
	public void destroy();

	/** Returns the owner of this interpreter.
	 *
	 * @return the owner page, or null if not initialized or destroyed
	 */
	public Page getOwner();

	/** Returns the scripting language this interpreter is associated with.
	 *
	 * @return the name of the scripting language given to {@link #init}
	 */
	public String getLanguage();

	/** Returns the native interpreter, or null if not available.
	 * The native interpreter depends on the implementation of an interpreter.
	 *
	 * @return the native interpreter, or null if not available
	 * @since 3.0.2
	 */
	public Object getNativeInterpreter();

	/** Evaluates the script against the specified scope.
	 *
	 * <p>Implementation Note:
	 * <ol>
	 * <li>The implementation has to concatenate
	 * the string returned by
	 * {@link org.zkoss.zk.ui.metainfo.LanguageDefinition#getEachTimeScript}
	 * if not null.</li>
	 * <li>The implementation must use {@link org.zkoss.zk.ui.ext.Scopes#getCurrent}
	 * to retrieve the current scope if the scope argument is null.</li>
	 * </ol>
	 *
	 * @param script the script to evaluate
	 * @param scope the scope as the context to interpret the script.
	 * If null, the current scope is assumed.
	 * The current scope is {@link org.zkoss.zk.ui.ext.Scopes#getCurrent}, which
	 * is the event target's scope, if the thread is processing an event.
	 * The event target is {@link org.zkoss.zk.ui.event.Event#getTarget}.
	 * Otherwise, the current scope is the owner page ({@link #getOwner}).
	 * @since 5.0.0
	 */
	public void interpret(String script, Scope scope);

	/** Returns the class defined in this interpreter, or null if not found.
	 *
	 * @param clsnm the class name
	 * @return the class, or null if not found
	 */
	public Class<?> getClass(String clsnm);

	/** Returns the method of the specified name defined in this interpreter,
	 * or null if not defined.
	 *
	 * @param name the method name
	 * @param argTypes the list of argument (a.k.a., parameter) types.
	 * If null, Class[0] is assumed.
	 * @return the method, or null if not defined
	 * @since 3.0.0
	 */
	public Function getFunction(String name, Class[] argTypes);

	/** Tests whether the variable is defined in this interpreter.
	 * Note: it doesn't search the attributes ({@link Scope}).
	 *
	 * @param name the variable name
	 * @return whether the variable is defined in this interpreter
	 * @since 2.4.0
	 */
	public boolean containsVariable(String name);

	/** Returns the value of a variable defined in this interpreter.
	 * Note: it doesn't search the scope ({@link Scope}).
	 *
	 * @param name the variable name
	 * @return the value, or null if not defined
	 */
	public Object getVariable(String name);

	/** Sets the value of a variable to this interpreter, as if
	 * they are defined in the interpreter.
	 *
	 * <p>Note: it is not part of any namespace and it has higher priority
	 * if its name conflicts with any variable defined in the namespaces.
	 *
	 * @param name the variable name
	 * @param value the value
	 */
	public void setVariable(String name, Object value);

	/** Removes the value of a variable defined in this interpreter.
	 *
	 * @param name the variable name
	 */
	public void unsetVariable(String name);
}
