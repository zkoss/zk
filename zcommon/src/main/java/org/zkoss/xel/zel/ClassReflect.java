/* ClassReflect.java

	History:
		Fri, Sep 27, 2013 11:03:08 PM, Created by tomyeh

Copyright (C) 2013 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.xel.zel;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.zkoss.lang.Classes;

/**
 * The implementation for using ZEL.
 *
 * Notice that it is instantiated in zel.jar.
 *
 * @author tomyeh
 */
public class ClassReflect implements org.zkoss.zel.impl.util.ClassReflect {
	/**
	 * Gets one of the close methods -- a close method is a method
	 * with the same name and the compatible argument type.
	 *
	 * @param cls the class to look up the method in
	 * @param name the name of the method
	 * @param argTypes the types of the arguments
	 * @return the method found
	 * @throws NoSuchMethodException if no such method is found
	 * @see Classes#getCloseMethod
	 */
	public Method
	getCloseMethod(Class<?> cls, String name, Class<?>[] argTypes)
	throws NoSuchMethodException {
		return Classes.getCloseMethod(cls, name, argTypes);
	}

	/**
	 * Instantiates a new instance of the specified class with the
	 * specified argument.
	 *
	 * @param cls the class to instantiate
	 * @param args the arguments to pass to the constructor
	 * @return the new instance
	 * @throws NoSuchMethodException if no matching constructor is found
	 * @throws InstantiationException if the class is abstract
	 * @throws InvocationTargetException if the constructor throws an exception
	 * @throws IllegalAccessException if the constructor is not accessible
	 * @see Classes#newInstance(Class, Object[])
	 */
	public Object newInstance(Class<?> cls, Object[] args)
	throws NoSuchMethodException, InstantiationException,
	InvocationTargetException, IllegalAccessException {
		return Classes.newInstance(cls, args);
	}

	/**
	 * Returns the context ClassLoader for the reference class.
	 * @param reference the reference class where it is invoked from.
	 * @return the context class loader
	 * @since 8.0.2
	 */
	public ClassLoader getContextClassLoader(Class<?> reference) {
		return Classes.getContextClassLoader(reference);
	}
}
