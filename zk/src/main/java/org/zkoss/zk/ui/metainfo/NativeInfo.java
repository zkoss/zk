/* NativeInfo.java

	Purpose:
		
	Description:
		
	History:
		Tue Aug 21 10:20:34     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.metainfo;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import org.zkoss.idom.Namespace;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.ext.Native;
import org.zkoss.zk.xel.EvaluatorRef;

/**
 * Represents the component information about the native components.
 *
 * <p>Note:it is not thread-safe.
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class NativeInfo extends ComponentInfo {
	private List<NodeInfo> _prokids, _epikids;
	private NativeInfo _splitkid;
	private List<Namespace> _dns;

	/** Constructs a native info with a parent.
	 *
	 * @param parent the parent info (never null).
	 * @param compdef the component definition (never null).
	 * @param tag the name of the tag
	 * @throws IllegalArgumentException if compdef is not a native component
	 * definition ({@link ComponentDefinition#isNative}).
	 */
	public NativeInfo(NodeInfo parent, ComponentDefinition compdef, String tag) {
		super(parent, compdef, tag);
		if (!compdef.isNative())
			throw new IllegalArgumentException("compdef must be native");
	}

	/** Constructs a native info without a parent.
	 * @param evlar the evaluator (never null).
	 * @param compdef the component definition (never null).
	 * @param tag the name of the tag
	 * (unlike {@link #NativeInfo(NodeInfo, ComponentDefinition, String)},
	 * this constructor does not check whether compdef is native).
	 * @since 3.5.0
	 */
	public NativeInfo(EvaluatorRef evlar, ComponentDefinition compdef, String tag) {
		super(evlar, compdef, tag);
	}

	/** Returns the declared namespaces (never null).
	 * The list is empty if none was added. Do not modify it; use
	 * {@link #addDeclaredNamespace} instead.
	 *
	 * @return the declared namespaces in the order they were added
	 */
	public List<Namespace> getDeclaredNamespaces() {
		if (_dns != null)
			return _dns;
		return Collections.emptyList();
	}

	/** Adds a declared namespace.
	 * When {@link #newInstance} creates a component, each namespace is
	 * added to it by {@link Native#addDeclaredNamespace}.
	 *
	 * @param ns the namespace to add. It is not checked here.
	 */
	public void addDeclaredNamespace(Namespace ns) {
		if (_dns == null)
			_dns = new LinkedList<Namespace>();
		_dns.add(ns);
	}

	/** Returns the prolog children (never null).
	 * A prolog child is a child (a native or text node) that is not part of
	 * {@link #getChildren}. The parser moves the leading children that are
	 * native or text nodes without descendants here, so ZK can render
	 * them as part of the native component's prolog content, rather than
	 * creating a component for each of them.
	 * The list is empty if there is none. Do not modify it; use
	 * {@link #addPrologChild} instead.
	 *
	 * <p>The prolog children must be rendered before {@link #getChildren}.
	 *
	 * @return the prolog children in the order they were added
	 */
	public List<NodeInfo> getPrologChildren() {
		if (_prokids != null)
			return _prokids;
		return Collections.emptyList();
	}

	/** Returns the epilog children (never null).
	 * An epilog child is a child (a native or text node) that is not part of
	 * {@link #getChildren}; it is the counterpart of
	 * {@link #getPrologChildren} for the trailing children.
	 * The list is empty if there is none. Do not modify it; use
	 * {@link #addEpilogChild} instead.
	 *
	 * <p>The epilog children must be rendered after {@link #getChildren}.
	 *
	 * @return the epilog children in the order they were added
	 */
	public List<NodeInfo> getEpilogChildren() {
		if (_epikids != null)
			return _epikids;
		return Collections.emptyList();
	}

	/** Adds a prolog child.
	 *
	 * <p>Note: if child belong to other {@link ComponentInfo},
	 * you have to remove them first before calling this method.
	 * Otherwise, the result is unpredictable.
	 *
	 * <p>If the tag of this info is <code>script</code> (case-insensitive) and
	 * child is a {@link TextInfo}, the characters &lt; and &gt; of its raw
	 * value are replaced with <code>&#92;u003c</code> and <code>&#92;u003e</code>,
	 * and a new {@link TextInfo} with the same evaluator reference is added
	 * instead of child.
	 *
	 * @param child the prolog child.
	 * @see #getPrologChildren
	 */
	public void addPrologChild(NodeInfo child) {
		if (_prokids == null)
			_prokids = new LinkedList<NodeInfo>();

		// fix ZK-2622
		if ("script".equalsIgnoreCase(getTag())) {
			if (child instanceof TextInfo) {
				String value = ((TextInfo) child).getRawValue();
				StringBuffer sb = null;
				for (int j = 0, len = value.length(); j < len; ++j) {
					final char cc = value.charAt(j);
					final String rep;
					switch (cc) {
					case '<':
						rep = "\\u003c";
						break;
					case '>':
						rep = "\\u003e";
						break;
					default:
						if (sb != null)
							sb.append(cc);
						continue;
					}

					if (sb == null) {
						sb = new StringBuffer(len + 8);
						if (j > 0)
							sb.append(value.substring(0, j));
					}
					sb.append(rep);
				}
				//ZK-5695: The original approach rebuilds a new TextInfo using sb as the text, but it loses other attribute values originally carried by the child.
				child = new TextInfo(child.getEvaluatorRef(), sb != null ? sb.toString() : value);
			}
		}
		_prokids.add(child);
	}

	/** Adds an epilog child.
	 *
	 * <p>Unlike {@link #addPrologChild}, it does nothing else but add the child.
	 * If child belongs to {@link #getChildren}, it is not removed from there.
	 *
	 * @param child the epilog child.
	 * @see #getEpilogChildren
	 */
	public void addEpilogChild(NodeInfo child) {
		if (_epikids == null)
			_epikids = new LinkedList<NodeInfo>();
		_epikids.add(child);
	}

	/** Returns the split child, or null if not available.
	 * Each native info has at most one split child.
	 * If a native info has a single child and the child is also
	 * a native info, we can merge them by making the child as
	 * the split child. The parser does it unless the child has a forEach or
	 * a condition (if/unless).
	 * ZK renders the first half of the split child after the prolog
	 * children, and the second half before the epilog children.
	 *
	 * @return the split child, or null if not available
	 * @since 3.0.0
	 */
	public NativeInfo getSplitChild() {
		return _splitkid;
	}

	/** Sets the split kid.
	 *
	 * @param child the split child, or null to clear it.
	 * @see #getSplitChild
	 * @since 3.0.0
	 */
	public void setSplitChild(NativeInfo child) {
		_splitkid = child;
	}

	public Component newInstance(Page page, Component parent) {
		final Component comp = super.newInstance(page, parent);

		if (_dns != null) {
			final Native nc = (Native) comp;
			for (Namespace ns : _dns)
				nc.addDeclaredNamespace(ns);
		}

		return comp;
	}
}
