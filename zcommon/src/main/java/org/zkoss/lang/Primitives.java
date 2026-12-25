/*	Primitives.java


	Purpose:
	Description:
	History:
		2002/3/25, Henri Chen: Created.
		2003/4/17, Tom M. Yeh: Moves primitive relevant utilities from Classes


Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.lang;

import java.util.Map;
import java.util.HashMap;

/**
 * Utilities regarding primitive type and its wrapper class.
 *
 * @author henrichen
 */
public class Primitives {

	/**
	 * Convert Boolean object to primitive  boolean.
	 * @param obj the Boolean object; it cannot be null
	 * @return the primitive value
	 */
	public static final boolean toPrimitive(Boolean obj) {
		return obj.booleanValue();
	}

	/**
	 * Convert primitive boolean to Boolean.
	 * @param obj the primitive value
	 * @return the wrapper object
	 */
	public static final Boolean toWrapper(boolean obj) {
		return Boolean.valueOf(obj);
	}
	/**
	 * Convert Byte object to primitive  byte.
	 * @param obj the Byte object; it cannot be null
	 * @return the primitive value
	 */
	public static final byte toPrimitive(Byte obj) {
		return obj.byteValue();
	}

	/**
	 * Convert primitive byte to Byte.
	 * @param obj the primitive value
	 * @return the wrapper object
	 */
	public static final Byte toWrapper(byte obj) {
		return Byte.valueOf(obj);
	}

	/**
	 * Convert Character object to primitive  char.
	 * @param obj the Character object; it cannot be null
	 * @return the primitive value
	 */
	public static final char toPrimitive(Character obj) {
		return obj.charValue();
	}

	/**
	 * Convert primitive char to Character.
	 * @param obj the primitive value
	 * @return the wrapper object
	 */
	public static final Character toWrapper(char obj) {
		return Character.valueOf(obj);
	}

	/**
	 * Convert Double object to primitive  double.
	 * @param obj the Double object; it cannot be null
	 * @return the primitive value
	 */
	public static final double toPrimitive(Double obj) {
		return obj.doubleValue();
	}

	/**
	 * Convert primitive double to Double.
	 * @param obj the primitive value
	 * @return the wrapper object
	 */
	public static final Double toWrapper(double obj) {
		return Double.valueOf(obj);
	}

	/**
	 * Convert Float object to primitive  float.
	 * @param obj the Float object; it cannot be null
	 * @return the primitive value
	 */
	public static final float toPrimitive(Float obj) {
		return obj.floatValue();
	}

	/**
	 * Convert primitive float to Float.
	 * @param obj the primitive value
	 * @return the wrapper object
	 */
	public static final Float toWrapper(float obj) {
		return Float.valueOf(obj);
	}

	/**
	 * Convert Integer object to primitive  int.
	 * @param obj the Integer object; it cannot be null
	 * @return the primitive value
	 */
	public static final int toPrimitive(Integer obj) {
		return obj.intValue();
	}

	/**
	 * Convert primitive int to Integer.
	 * @param obj the primitive value
	 * @return the wrapper object
	 */
	public static final Integer toWrapper(int obj) {
		return Integer.valueOf(obj);
	}

	/**
	 * Convert Long object to primitive  long.
	 * @param obj the Long object; it cannot be null
	 * @return the primitive value
	 */
	public static final long toPrimitive(Long obj) {
		return obj.longValue();
	}

	/**
	 * Convert primitive long to Long.
	 * @param obj the primitive value
	 * @return the wrapper object
	 */
	public static final Long toWrapper(long obj) {
		return Long.valueOf(obj);
	}

	/**
	 * Convert Short object to primitive  short.
	 * @param obj the Short object; it cannot be null
	 * @return the primitive value
	 */
	public static final short toPrimitive(Short obj) {
		return obj.shortValue();
	}

	/**
	 * Convert primitive short to Short.
	 * @param obj the primitive value
	 * @return the wrapper object
	 */
	public static final Short toWrapper(short obj) {
		return Short.valueOf(obj);
	}
	
	private static class PrimInfo {
		private final Class cls;
		private final Object defVal;
		private final char code;
		private PrimInfo(Class cls, Object defVal, char code) {
			this.cls = cls;
			this.defVal = defVal;
			this.code = code;
		}
	}
	private static final
		Map<String, PrimInfo> _prims2i = new HashMap<String, PrimInfo>(16);
	private static final
		Map<Class, Class> _primc2c = new HashMap<Class, Class>(16);
	static {
		_prims2i.put("int",
			new PrimInfo(int.class, Integer.valueOf(0), 'I'));
		_prims2i.put("boolean",
			new PrimInfo(boolean.class, Boolean.FALSE, 'Z'));
		_prims2i.put("short",
			new PrimInfo(short.class, Short.valueOf((short)0), 'S'));
		_prims2i.put("byte",
			new PrimInfo(byte.class, Byte.valueOf((byte)0), 'B'));
		_prims2i.put("char",
			new PrimInfo(char.class, Character.valueOf((char)0), 'C'));
		_prims2i.put("long",
			new PrimInfo(long.class, Long.valueOf(0), 'L'));
		_prims2i.put("double",
			new PrimInfo(double.class, Double.valueOf(0), 'D'));
		_prims2i.put("float",
			new PrimInfo(float.class, Float.valueOf(0), 'F'));
		_prims2i.put("void",
			new PrimInfo(void.class, null, 'V'));

		//we can use the same map because key is in diff class
		_primc2c.put(Integer.class, int.class);
		_primc2c.put(Boolean.class, boolean.class);
		_primc2c.put(Short.class, short.class);
		_primc2c.put(Byte.class, byte.class);
		_primc2c.put(Character.class, char.class);
		_primc2c.put(Long.class, long.class);
		_primc2c.put(Double.class, double.class);
		_primc2c.put(Float.class, float.class);
		_primc2c.put(Void.class, void.class);
	};
	/** Returns the notation of a primitive class,
	 * or ((char)0) if it is not a primitive class.
	 * Example, I for int, Z for boolean...
	 * @param className the class name, e.g., int
	 * @return the notation, or (char)0 if className is not a primitive class
	 */
	public static final char getNotation(String className) {
		final PrimInfo pi = _prims2i.get(className);
		return pi != null ? pi.code: (char)0;
	}
	/** Returns the default value of a primitive class,
	 * or null if it is not a primitive class.
	 * Example, getDefaultValue(int.class) returns Integer(0).
	 * It returns null for void.class, too.
	 * @param cls the class
	 * @return the default value, i.e., zero or false, or null
	 */
	public static final Object getDefaultValue(Class cls) {
		final PrimInfo pi = _prims2i.get(cls.getName());
		return pi != null ? pi.defVal: null;
	}
	/** Converts a primitive from name to the class,
	 * or null if it is not a primitive class.
	 * <p>Example, toClass("int") returns int.class.
	 * @param clsName the class name, e.g., int
	 * @return the primitive class, or null
	 */
	public static final Class toClass(String clsName) {
		final PrimInfo pi = _prims2i.get(clsName);
		return pi != null ? pi.cls: null;
	}
	/** Returns the primitive class of the giving wrapper class,
	 * or null if it is not a wrapper class.
	 * <p>Example, toPrimitive(Integer.class) returns int.class.
	 * @param wrapper the wrapper class
	 * @return the primitive class, or null
	 */
	public static final Class toPrimitive(Class wrapper) {
		return _primc2c.get(wrapper);
	}
	/** Returns the wrapper class of a primitive class,
	 * or null if it is not a primitive class.
	 * <p>Example, toWrapper(int.class) return Integer.class.
	 * @param primitive the primitive class
	 * @return the wrapper class, or null
	 */
	public static final Class toWrapper(Class primitive) {
		if (!primitive.isPrimitive())
			return null;
		if (primitive.equals(void.class))
			return Void.class;
		Object defaultValue = getDefaultValue(primitive);
		if (defaultValue != null) {
			return defaultValue.getClass();
		} else {
			return null;
		}
	}
	/** Tests whether a class name is a primitive class, e.g., int and void.
	 * @param clsName the class name
	 * @return true if it is the name of a primitive class
	 */
	public static final boolean isPrimitive(String clsName) {
		return _prims2i.containsKey(clsName);
	}
}
