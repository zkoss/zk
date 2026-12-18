/* SerializableAware.java

	Purpose:
		
	Description:
		
	History:
		Wed Feb  7 14:33:36     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.scripting;

/**
 * An extra interface implemented by an interpreter ({@link Interpreter})
 * if it supports serialization.
 *
 * @author tomyeh
 * @see Interpreter
 */
public interface SerializableAware {
	/** Writes the name and value of the variables of this namespace
	 * to the specified stream.
	 *
	 * <p>If the variable's value is not serializable, it won't be written.
	 *
	 * <p>To read back, use {@link #read}.
	 *
	 * @param s the stream to write to
	 * @param filter the filter to decide which variables to write.
	 * If null, all variables are candidates.
	 * @throws java.io.IOException if it fails to write to the stream
	 */
	public void write(java.io.ObjectOutputStream s, Filter filter) throws java.io.IOException;

	/** Reads the name and value of the variable from the specified input
	 * stream.
	 *
	 * @param s the stream to read from
	 * @throws java.io.IOException if it fails to read from the stream
	 * @throws ClassNotFoundException if the class of an object read is not found
	 * @see #write
	 */
	public void read(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException;

	/** The filter used with {@link SerializableAware#write}.
	 */
	public interface Filter {
		/** Whether to accept the specified variable name and its value.
		 *
		 * @param name the variable name
		 * @param value the variable value
		 * @return true to write the variable, false to skip it
		 */
		public boolean accept(String name, Object value);
	}
}
