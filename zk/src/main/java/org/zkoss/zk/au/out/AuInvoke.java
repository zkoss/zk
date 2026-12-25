/* AuInvoke.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul  6 22:52:34     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au.out;

import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.ui.Component;

/**
 * A response to ask the client to invoke a function.
 * Unlike {@link AuScript}, it invokes the given function (rather than
 * evaluates a JavaScript snippet).
 * <p>There are basically two approaches.
 * First, {@link #AuInvoke(Component, String, Object...)} is used to invoke
 * the method of the peer widget of the given component.
 * Second, {@link #AuInvoke(String, Object...)} is used to invoke
 * a global function (at the client).
 *
 * <p>data[0]: the component, or null for a global function<br/>
 * data[1]: the client function name (i.e., JavaScript function)<br/>
 * data[2...]: the arguments of the function
 *
 * <p>Note: the component is not passed as an argument. The function is
 * called as a member of the component's peer widget, with the additional
 * arguments only.
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public class AuInvoke extends AuResponse {
	/** Construct AuInvoke to call the peer widget's member function with
	 * no argument.
	 *
	 * @param comp the component that the widget is associated with.
	 * It cannot be null.
	 * @param function the function name
	 */
	public AuInvoke(Component comp, String function) {
		super("invoke", comp, new Object[] { comp, function });
	}

	/** Construct AuInvoke to call the peer widget's member function with
	 * one argument.
	 *
	 * <p>Notice that if you want to pass an array-type argument, you have to cast
	 * it to Object as follows:<br/>
	 * <code>new AuInvoke(comp, "setOverride", (Object)new Object[] {"a", "b"})</code>.<br/>
	 * Otherwise, the third argument will be handled by
	 * {@link #AuInvoke(Component, String, Object[])}, and then considered
	 * as an array of arguments (rather than an argument with an array-type value.
	 *
	 * @param comp the component that the widget is associated with.
	 * It cannot be null.
	 * @param function the function name
	 * @param arg the additional argument. It could be null, String, Date,
	 * {@link org.zkoss.zk.au.DeferredValue},
	 * and any kind of objects that
	 * the client accepts (marshaled by JSON).
	 * @since 5.0.0
	 */
	public AuInvoke(Component comp, String function, Object arg) {
		super("invoke", comp, new Object[] { comp, function, arg });
	}

	/** Construct AuInvoke to call the peer widget's member function with
	 * one boolean argument.
	 *
	 * @param comp the component that the widget is associated with.
	 * It cannot be null.
	 * @param function the function name
	 * @param arg the additional argument.
	 * Different devices might support more types.
	 * @since 5.0.0
	 */
	public AuInvoke(Component comp, String function, boolean arg) {
		super("invoke", comp, new Object[] { comp, function, Boolean.valueOf(arg) });
	}

	/** Construct AuInvoke to call the peer widget's member function with
	 * one int argument.
	 *
	 * @param comp the component that the widget is associated with.
	 * It cannot be null.
	 * @param function the function name
	 * @param arg the additional argument.
	 * @since 5.0.0
	 */
	public AuInvoke(Component comp, String function, int arg) {
		super("invoke", comp, new Object[] { comp, function, Integer.valueOf(arg) });
	}

	/** Construct AuInvoke to call the peer widget's member function with
	 * one double argument.
	 *
	 * @param comp the component that the widget is associated with.
	 * It cannot be null.
	 * @param function the function name
	 * @param arg the additional argument.
	 * @since 5.0.0
	 */
	public AuInvoke(Component comp, String function, double arg) {
		super("invoke", comp, new Object[] { comp, function, Double.valueOf(arg) });
	}

	/** Construct AuInvoke to call the peer widget's member function with
	 * two arguments.
	 *
	 * @param comp the component that the widget is associated with.
	 * It cannot be null.
	 * @param function the function name
	 * @param arg1 the additional argument. It could be null, String, Date,
	 * {@link org.zkoss.zk.au.DeferredValue},
	 * and any kind of objects that
	 * the client accepts (marshaled by JSON).
	 * @param arg2 the 2nd additional argument.
	 * @since 5.0.0
	 */
	public AuInvoke(Component comp, String function, Object arg1, Object arg2) {
		super("invoke", comp, new Object[] { comp, function, arg1, arg2 });
	}

	/** Construct AuInvoke to call the peer widget's member function with
	 * three arguments.
	 *
	 * @param comp the component that the widget is associated with.
	 * It cannot be null.
	 * @param function the function name
	 * @param arg1 the additional argument. It could be null, String, Date,
	 * {@link org.zkoss.zk.au.DeferredValue},
	 * and any kind of objects that
	 * the client accepts (marshaled by JSON).
	 * @param arg2 the 2nd additional argument.
	 * @param arg3 the 3rd additional argument.
	 * @since 5.0.0
	 */
	public AuInvoke(Component comp, String function, Object arg1, Object arg2, Object arg3) {
		super("invoke", comp, new Object[] { comp, function, arg1, arg2, arg3 });
	}

	/** Construct AuInvoke to call the peer widget's member function with
	 * an array of the given arguments.
	 *
	 * @param comp the component that the widget is associated with.
	 * It cannot be null.
	 * @param function the function name
	 * @param args the additional arguments. It could be null, String, Date,
	 * {@link org.zkoss.zk.au.DeferredValue}, {@link Component},
	 * {@link org.zkoss.json.JavaScriptValue},
	 * and any kind of objects that
	 * the client accepts (notice that they are marshaled by JSON).
	 * @since 3.6.1
	 */
	public AuInvoke(Component comp, String function, Object... args) {
		super("invoke", comp, toData(comp, function, args));
	}

	/** Construct AuInvoke to call a client function with variable number of
	 * arguments.
	 * The function is called as a member of the peer widget of the component,
	 * with the given arguments (the component is not passed).<br/>
	 * <code>widget.function(args[0], args[1], args[2]...)</code>
	 *
	 * @param comp the component that this script depends on.
	 * It cannot be null.
	 * @param function the function name
	 * @param args the arguments, which are passed as strings. It could be null
	 * (no argument).
	 * @since 3.6.0
	 */
	public AuInvoke(Component comp, String function, String... args) {
		super("invoke", comp, toData(comp, function, args));
	}

	/** Construct AuInvoke to call a global function at the client with
	 * the given arguments.
	 * @param function the function name
	 * @param args the additional arguments. It could be null, String, Date,
	 * {@link org.zkoss.zk.au.DeferredValue}, {@link Component},
	 * {@link org.zkoss.json.JavaScriptValue},
	 * and any kind of objects that
	 * the client accepts (notice that they are marshaled by JSON).
	 * @since 6.0.0
	 */
	public AuInvoke(String function, Object... args) {
		super("invoke", (Component) null, toData(null, function, args));
	}

	private static final Object[] toData(Component comp, String function, Object[] args) {
		final Object[] data = new Object[2 + (args != null ? args.length : 0)];
		data[0] = comp;
		data[1] = function;
		if (args != null)
			System.arraycopy(args, 0, data, 2, args.length);
		return data;
	}
}
