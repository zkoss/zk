/* ZkInfo.java

	Purpose:
		
	Description:
		
	History:
		Fri May 30 19:13:58     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.metainfo;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.util.ConditionImpl;
import org.zkoss.zk.xel.ExValue;
import org.zkoss.zk.xel.impl.Utils;

/**
 * Represents the zk element in a ZUML page.
 *
 * @author tomyeh
 * @since 3.5.0
 */
public class ZkInfo extends ForEachBranchInfo {
	private ExValue _switch;
	private ExValue[] _case;

	/** Constructs a ZK info.
	 *
	 * @param parent the parent node, or null if none
	 * @param cond the effectiveness condition, or null if always effective
	 */
	public ZkInfo(NodeInfo parent, ConditionImpl cond) {
		super(parent, cond);
	}

	/** Returns whether the switch condition is defined.
	 *
	 * @return true if the switch condition is set (see {@link #setSwitch})
	 */
	public boolean withSwitch() {
		return _switch != null;
	}

	/** Sets the switch condition.
	 * @param switchc the switch condition; EL allowed.
	 * If null, the switch condition is cleared.
	 * Note: if it is an empty string, the switch condition
	 * (returned by {@link #resolveSwitch}) is an empty string.
	 * @throws IllegalStateException if the case condition is set and switchc
	 * is not null
	 */
	public void setSwitch(String switchc) {
		if (_case != null && switchc != null)
			throw new IllegalStateException("case and switch/choose cannot coexist");
		_switch = switchc != null ? new ExValue(switchc, Object.class) : null;
	}

	/** Returns the switch condition's value; evaluate EL expression if any.
	 * <p>Note: unlike {@link #resolveCase}, it might return null
	 * even if {@link #withSwitch} is true.
	 *
	 * @param page the page used to evaluate the EL expression if comp is null
	 * @param comp the component used to evaluate the EL expression, or null
	 * to evaluate against page
	 * @return the value of the switch condition, or null if it is not set
	 * or evaluated to null
	 */
	public Object resolveSwitch(Page page, Component comp) {
		return _switch == null ? null : comp != null ? _switch.getValue(_evalr, comp) : _switch.getValue(_evalr, page);
	}

	/** Returns whether the case condition is defined.
	 *
	 * @return true if the case condition is set (see {@link #setCase})
	 */
	public boolean withCase() {
		return _case != null;
	}

	/** Sets the case condition.
	 *
	 * @param casec the case condition; EL allowed. It is a comma-separated
	 * list, and each item is evaluated by {@link #resolveCase}. If null, the
	 * case condition is cleared.
	 * @throws IllegalStateException if the switch condition is set and casec
	 * is not null
	 */
	public void setCase(String casec) {
		if (_switch != null && casec != null)
			throw new IllegalStateException("case and switch/choose cannot coexist");
		_case = Utils.parseList(casec, Object.class, false);
	}

	/** Returns the case condition's value, or null if no case is
	 * specified (i.e., {@link #withCase} is false).
	 * It evaluates EL expression if any.
	 *
	 * @param page the page used to evaluate the EL expressions if comp is null
	 * @param comp the component used to evaluate the EL expressions, or null
	 * to evaluate against page
	 * @return the evaluated values of the items of the case condition, in
	 * order, or null if the case condition is not set
	 */
	public Object[] resolveCase(Page page, Component comp) {
		if (_case == null)
			return null;

		Object[] ary = new Object[_case.length];
		for (int j = 0; j < _case.length; ++j)
			ary[j] = comp != null ? _case[j].getValue(_evalr, comp) : _case[j].getValue(_evalr, page);
		return ary;
	}

	public String toString() {
		return "[ZkInfo@" + System.identityHashCode(this) + ']';
	}
}
