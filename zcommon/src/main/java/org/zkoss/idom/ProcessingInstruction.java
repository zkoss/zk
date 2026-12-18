/* ProcessingInstruction.java


	Purpose: 
	Description: 
	History:
	2001/10/22 20:53:28, Create, Tom M. Yeh.

Copyright (C) 2001 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.idom;

import static org.zkoss.lang.Generics.cast;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.zkoss.idom.impl.AbstractItem;
import org.zkoss.lang.Objects;
import org.zkoss.lang.Strings;
import org.zkoss.lang.SystemException;
import org.zkoss.mesg.MCommon;
import org.zkoss.util.Maps;

/**
 * The iDOM processing instruction, i.e., <code>&lt;?target data?&gt;</code>.
 *
 * @author tomyeh
 */
public class ProcessingInstruction extends AbstractItem
implements org.w3c.dom.ProcessingInstruction {
	/** The target. */
	protected String _target;
	/** The raw data. */
	protected String _rawData;

	/** Constructor.
	 *
	 * @param target the target of the instruction
	 * @param data the raw data; null is considered as empty
	 * @exception DOMException if the target is not valid, e.g., it contains
	 * a colon or is <code>xml</code>
	 */
	public ProcessingInstruction(String target, String data) {
		setTarget(target);
		setData(data);
	}
	/** Constructor that sets the data with a map.
	 *
	 * @param target the target of the instruction
	 * @param data the data; each entry is a (name, value) pair.
	 * See {@link #setData(Map)}
	 * @exception DOMException if the target is not valid, e.g., it contains
	 * a colon or is <code>xml</code>
	 * @exception org.zkoss.lang.SystemException if a name in the map is not
	 * allowed
	 */
	public ProcessingInstruction(String target, Map<String, String> data) {
		setTarget(target);
		setData(data);
	}
	/** Constructor.
	 */
	protected ProcessingInstruction() {
	}

	/** Returns the target of this instruction.
	 *
	 * @return the target
	 */
	public final String getTarget() {
		return _target;
	}
	/** Sets the target of this instruction.
	 *
	 * @param target the target
	 * @exception DOMException if the target is not valid, e.g., it contains
	 * a colon or is <code>xml</code>
	 * @see #getTarget
	 */
	public final void setTarget(String target) {
		if (!Objects.equals(_target, target)) {
			Verifier.checkPITarget(target, getLocator());
			_target = target;
		}
	}

	/** Returns the raw data of this instruction.
	 *
	 * @return the raw data; never null once it is set (an instance created
	 * by the protected constructor has null until then)
	 * @see #parseData
	 */
	public final String getData() {
		return _rawData;
	}
	/** Sets the raw data of this instruction.
	 *
	 * @param data the raw data; null is considered as empty
	 * @see #getData
	 * @see #setData(Map)
	 */
	public final void setData(String data) {
		if (data == null)
			data = "";

		_rawData = data;
	}
	/** Returns the parsed data in the form of Map (never null).
	 * See {@link #parseToMap} for the syntax. The map is a new one.
	 *
	 * @return the (name, value) pairs of the data, in their order
	 * @exception org.zkoss.util.IllegalSyntaxException if the raw data
	 * cannot be parsed
	 */
	public final Map<String, String> parseData() {
		return parseToMap(new LinkedHashMap<String, String>(), getData());
	}
	/**
	 * Sets the raw data with a data map.
	 * Each entry in the data map is a (name, value) pair, written as
	 * <code>name="value"</code> and separated by a space; an entry whose
	 * value is null is written as the name only.
	 *
	 * @param data the data map; each key is a name
	 * @exception org.zkoss.lang.SystemException if a name contains
	 * an invalid character: '=', ' ', '\'', '"'
	 * @see #getData
	 * @see #parseData
	 */
	public final void setData(Map<String, String> data) {
		final String notAllowed = "= '\"";
		for (final Iterator it = data.keySet().iterator(); it.hasNext();) {
			final String key = (String)it.next();
			final int j = Strings.anyOf(key, notAllowed, 0);
			if (j < key.length()) {
				final char cc = key.charAt(j);
				throw new SystemException(MCommon.ILLEGAL_CHAR,
						cc + " (0x" + Integer.toHexString(cc) + ')');
			}
		}

		setData(Maps.toString(data, '"', ' '));
	}

	/**
	 * Parses the raw data into a map.
	 * Each entry in the data map is a (name, value) pair, separated by
	 * white spaces. A value can be quoted with either <code>'</code> or
	 * <code>"</code>; a name without <code>=</code> has a null value.
	 * The values are always strings (they are not converted to numbers),
	 * and the entities <code>&amp;quot;</code>, <code>&amp;amp;</code>,
	 * <code>&amp;lt;</code> and <code>&amp;gt;</code> in them are decoded.
	 *
	 * <p>Most of characters are considered as ordinary (like 'a'),
	 * exception '"', '='
	 *
	 * <p>For example, the string will cause ("a12", "12"),
	 * ("b+3", null), ("345", null), ("c6", "abc=125&amp;3?5"):<br>
	 * a12 =12 b+3 345 c6=\t'abc=125&amp;amp;3?5'
	 *
	 * @param map the map to hold the entries; if null, a new map is created
	 * unless the raw data is empty
	 * @param rawData the raw data to parse
	 * @return the map (never null); an empty map if the raw data is null or
	 * blank and map is null
	 * @exception org.zkoss.util.IllegalSyntaxException if syntax erros
	 */
	public static final Map<String, String> parseToMap(Map<String, String> map, String rawData) {
		if (rawData == null || rawData.trim().length() == 0) {
			if (map != null)
				return map;
			return Collections.emptyMap();
		}

		map = cast(Maps.parse(map, rawData, ' ', (char)1)); //both ' and "

		//&quot; and other are not processed by SAXHandler,
		//so we have to handle them here
		for (Map.Entry<String, String> me: map.entrySet()) {
			final String val = me.getValue();
			if (val == null)
				continue;

			StringBuffer sb = null;
			for (int i = 0, j = 0, len = val.length();;) {
				int k = val.indexOf('&', j);
				if (k < 0) {
					if (sb != null)
						me.setValue(sb.append(val.substring(i)).toString());
					break;
				}

				int l = val.indexOf(';', k);
				if (l >= 0) {
					final char cc;
					final String code = val.substring(k + 1, l);
					if ("quot".equals(code)) {
						cc = '"';
					} else if ("amp".equals(code)) {
						cc = '&';
					} else if ("lt".equals(code)) {
						cc = '<';
					} else if ("gt".equals(code)) {
						cc = '>';
					} else {
						//TODO: handle &#nnn; and more
						j = l + 1;
						continue;
					}

					if (sb == null) sb = new StringBuffer(len);
					sb.append(val.substring(i, k)).append(cc);
					i = j = l + 1;
				} else {
					j = k + 1;
				}
			}
		}

		return map;
	}

	public final String getName() {
		return getTarget();
	}
	public final void setName(String name) {
		setTarget(name);
	}
	public final String getText() {
		return getData();
	}
	public final void setText(String text) {
		setData(text);
	}

	public final short getNodeType() {
		return PROCESSING_INSTRUCTION_NODE;
	}

	public String toString() {
		StringBuffer sb = new StringBuffer(64)
			.append("[PI: ").append(_target);
		if (_rawData.length() > 0)
			sb.append(' ').append(_rawData);
		return sb.append(']').toString();
	}
}
