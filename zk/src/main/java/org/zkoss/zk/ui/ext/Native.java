/* Native.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug 16 11:35:01     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.ext;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.zkoss.idom.Namespace;
import org.zkoss.zk.ui.Component;

/**
 * Implemented with {@link Component} to represent
 * a native component.
 * The native component is used to implement the feature of the
 * Native namespace (http://www.zkoss.org/2005/zk/native).
 * 
 * @author tomyeh
 * @since 3.0.0
 */
public interface Native extends NonFellow {
	/** Returns the declared namespaces ({@link Namespace}),
	 * or an empty list if no declared namespace.
	 * The caller shall not modify the list; use {@link #addDeclaredNamespace}.
	 * @return the list of declared namespaces (never null)
	 */
	public List<Namespace> getDeclaredNamespaces();

	/** Adds a declared namespace.
	 * The added declared namespace will be generated to the output.
	 *
	 * @param ns the namespace (never null).
	 * @throws IllegalArgumentException if ns is null
	 * (the standard implementation, {@code HtmlNativeComponent})
	 */
	public void addDeclaredNamespace(Namespace ns);

	/** Returns the prolog content. It is the content generated
	 * before the child components, if any.
	 * <p>Default: empty ("").
	 * @return the prolog content
	 */
	public String getPrologContent();

	/** Sets the prolog content. It is the content generated
	 * before the child components, if any.
	 * @param prolog the prolog content. The standard implementation
	 * ({@code HtmlNativeComponent}) treats null as empty.
	 * @see #getPrologContent
	 */
	public void setPrologContent(String prolog);

	/** Returns the epilog content. It is the content generated
	 * after the child components, if any.
	 * <p>Default: empty ("").
	 * @return the epilog content
	 */
	public String getEpilogContent();

	/** Sets the epilog content. It is the content generated
	 * after the child components, if any.
	 * @param epilog the epilog content. The standard implementation
	 * ({@code HtmlNativeComponent}) treats null as empty.
	 * @see #getEpilogContent
	 */
	public void setEpilogContent(String epilog);

	/** Returns the helper to generate the output of the native components.
	 * @return the helper (never null)
	 */
	public Helper getHelper();

	/** The helper to generate the output for the native component.
	 * The implementation usually depends on the client (i.e.,
	 * {@link org.zkoss.zk.ui.Desktop#getDevice}).
	 * <p>Application developers shall not count on this interface. It is
	 * used only for implementing a native component.
	 */
	public interface Helper {
		/** Creates a native component with the specified content.
		 * @param text the content, which the standard implementation
		 * ({@code HtmlNativeComponent.HtmlHelper}) uses as the prolog content
		 * @return the new native component
		 */
		public Component newNative(String text);

		/** Generates the first half of the device-dependent content
		 * for the specified tag and properties, and appends it to
		 * the specified string buffer.
		 *
		 * <p>For example, getFirstHalf(sb, "tr", null, null) appends
		 * "&lt;tr&gt;" to sb, and getFirstHalf(sb, "br", null, null) appends
		 * "&lt;br/&gt;" (in HTML).
		 *
		 * @param sb the string buffer to append the result (never null)
		 * @param tag the tag name (never null)
		 * @param props a map of name and value pairs or null
		 * if no properties at all.
		 * Note: the value doesn't contain any EL expression.
		 * @param namespaces a list of {@link org.zkoss.idom.Namespace}
		 * to be generated, or null if not.
		 * Note: EL expressions is not allowed
		 */
		public void getFirstHalf(StringBuffer sb, String tag, Map<String, Object> props,
				Collection<Namespace> namespaces);

		/** Generates the second half of the device-dependent content
		 * for the specified tag, and appends it to the specified string buffer.
		 *
		 * <p>For example, getSecondHalf(sb, "tr") appends "&lt;/tr&gt;" to sb,
		 * and getSecondHalf(sb, "br") appends "" (in HTML).
		 *
		 * @param sb the string buffer to append the result (never null)
		 * @param tag the tag name (never null)
		 */
		public void getSecondHalf(StringBuffer sb, String tag);

		/** Appends the text.
		 *
		 * @param sb the string buffer to append the result (never null)
		 * @param text the text content to append
		 */
		public void appendText(StringBuffer sb, String text);
	}
}
