/* DeviceNotFoundException.java

	Purpose:
		
	Description:
		
	History:
		Tue May 15 14:34:50     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.device;

import org.zkoss.zk.ui.UiException;

/**
 * Denotes that the device of the requested device type is not found, or that
 * no device is compatible with the requested client
 * ({@link Devices#getDeviceByClient}).
 *
 * @author tomyeh
 * @since 2.4.0
 */
public class DeviceNotFoundException extends UiException {
	private final String _type;

	/** Constructs the exception with a detail message and a cause.
	 *
	 * @param type the device type that is not found
	 * @param msg the detail message
	 * @param cause the chained throwable
	 */
	public DeviceNotFoundException(String type, String msg, Throwable cause) {
		super(msg, cause);
		_type = type;
	}

	/** Constructs the exception with a detail message.
	 *
	 * @param type the device type that is not found
	 * @param s the detail message
	 */
	public DeviceNotFoundException(String type, String s) {
		super(s);
		_type = type;
	}

	/** Constructs the exception with a cause.
	 *
	 * @param type the device type that is not found
	 * @param cause the chained throwable
	 */
	public DeviceNotFoundException(String type, Throwable cause) {
		super(cause);
		_type = type;
	}

	/** Constructs the exception without a message.
	 *
	 * @param type the device type that is not found
	 */
	public DeviceNotFoundException(String type) {
		_type = type;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param type the device type that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param fmtArgs the format arguments of the message
	 * @param cause the chained throwable
	 */
	public DeviceNotFoundException(String type, int code, Object[] fmtArgs, Throwable cause) {
		super(code, fmtArgs, cause);
		_type = type;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param type the device type that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param fmtArg the format argument of the message
	 * @param cause the chained throwable
	 */
	public DeviceNotFoundException(String type, int code, Object fmtArg, Throwable cause) {
		super(code, fmtArg, cause);
		_type = type;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param type the device type that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param fmtArgs the format arguments of the message
	 */
	public DeviceNotFoundException(String type, int code, Object[] fmtArgs) {
		super(code, fmtArgs);
		_type = type;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param type the device type that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param fmtArg the format argument of the message
	 */
	public DeviceNotFoundException(String type, int code, Object fmtArg) {
		super(code, fmtArg);
		_type = type;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param type the device type that is not found
	 * @param code the error code, defined in one of the message properties files
	 * @param cause the chained throwable
	 */
	public DeviceNotFoundException(String type, int code, Throwable cause) {
		super(code, cause);
		_type = type;
	}

	/** Constructs the exception with the message of an error code.
	 *
	 * @param type the device type that is not found
	 * @param code the error code, defined in one of the message properties files
	 */
	public DeviceNotFoundException(String type, int code) {
		super(code);
		_type = type;
	}

	/** Returns the device type that is not found.
	 * If {@link Devices#getDeviceByClient} throws this exception, it is the
	 * user agent that no device is compatible with.
	 *
	 * @return the device type that is not found
	 */
	public String getDeviceType() {
		return _type;
	}
}
