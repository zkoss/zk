/* TaglibMapper.java

	Purpose:
		
	Description:
		
	History:
		Tue Sep  6 12:43:56     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.xel.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.HashMap;
import java.net.URL;

import org.zkoss.lang.Objects;
import org.zkoss.util.resource.Locator;
import org.zkoss.idom.Element;
import org.zkoss.xel.FunctionMapper;
import org.zkoss.xel.FunctionMapperExt;
import org.zkoss.xel.Function;
import org.zkoss.xel.XelException;
import org.zkoss.xel.taglib.Taglibs;
import org.zkoss.xel.taglib.Taglib;
import org.zkoss.xel.taglib.TaglibDefinition;

/**
 * A function mapper that is capable to load function and class definitions
 * from taglib.
 *
 * @author tomyeh
 * @since 3.0.0
 * @see Taglib
 * @see Taglibs
 */
public class TaglibMapper
implements FunctionMapper, FunctionMapperExt, Cloneable, java.io.Serializable {
	/** Map(String prefix+":"+name, Function func). */
	protected Map<String, Function> _mtds;
	/** Map(String name, Class cls). */
	protected Map<String, Class> _clses;

	/** Constructs an empty mapper.
	 */
	public TaglibMapper() {
	}

	/** Adds the class that can be retrieved by {@link #resolveClass}.
	 *
	 * @param name the logic name of the class
	 * @param cls the class to import
	 * @throws IllegalArgumentException if name is null or empty, or cls is null
	 */
	public void addClass(String name, Class cls) {
		if (name == null || name.length() == 0 || cls == null)
			throw new IllegalArgumentException();
		if (_clses == null)
			_clses = new HashMap<String, Class>(4);
		_clses.put(name, cls);
	}
	/** Adds the function that can be retrieved by {@link #resolveFunction}.
	 *
	 * @param prefix the prefix of the name
	 * @param name the logic name of the function
	 * @param func the function
	 * @throws IllegalArgumentException if name is null or empty, or func is null
	 */
	public void addFunction(String prefix, String name, Function func) {
		if (name == null || name.length() == 0 || func == null)
			throw new IllegalArgumentException();
		if (_mtds == null)
			_mtds = new HashMap<String, Function>(4);
		_mtds.put(prefix + ":" + name, func);
	}

	/** Loads function and class definitions from taglib.
	 * The definitions of the same URL are cached, so a second load reads
	 * from the cache (see {@link Taglibs#load(URL)}).
	 *
	 * @param prefix the prefix of the functions
	 * @param url the URL of the taglib (TLD) file
	 * @throws org.zkoss.lang.SystemException if failed to load the taglib
	 */
	public void load(String prefix, URL url) throws XelException {
		try {
			load0(prefix, Taglibs.load(url)); //load from cache
		} catch (Exception ex) {
			throw XelException.Aide.wrap(ex);
		}
	}
	/** Loads function and class definitions from taglib.
	 *
	 * @param taglib the taglib to load, i.e., its prefix and URI
	 * @param locator the locator used to locate the taglib
	 * @throws XelException if the taglib is not found
	 * @throws org.zkoss.lang.SystemException if the taglib is found but failed to load
	 * @see #load(String, String, Locator)
	 */
	public void load(Taglib taglib, Locator locator) {
		load(taglib.getPrefix(), taglib.getURI(), locator);
	}
	/** Loads function and class definitions from taglib.
	 * If the URI contains "://", it is not looked up with the locator.
	 * Otherwise, the locator is tried first. The taglibs defined by
	 * /metainfo/tld/config.xml (see {@link Taglibs#getDefaultURL}) are a
	 * fallback, tried only if the URI is not found as a resource.
	 *
	 * @param prefix the prefix of the functions
	 * @param uri the URI of the taglib
	 * @param locator the locator used to locate the taglib
	 * @throws IllegalArgumentException if prefix or uri is null
	 * @throws XelException if the taglib is not found
	 * @throws org.zkoss.lang.SystemException if the taglib is found but failed to load
	 */
	public void load(String prefix, String uri, Locator locator)
	throws XelException {
		if (prefix == null || uri == null)
			throw new IllegalArgumentException("null");
		if (_mtds != null && _mtds.containsKey(prefix))
			throw new XelException("The prefix, "+prefix+", is already used");

		URL url = uri.indexOf("://") > 0 ? null: locator.getResource(uri);
		if (url == null) {
			url = Taglibs.getDefaultURL(uri);
			if (url == null)
				throw new XelException("Resource not found: "+uri);
		}

		load(prefix, url);
	}
	/** Loads function and class definitions from DOM.
	 * Unlike {@link #load(String, URL)}, the result is not cached.
	 *
	 * @param prefix the prefix of the functions
	 * @param root the root element of the taglib
	 * @throws IllegalArgumentException if prefix or root is null
	 * @throws XelException if failed to load the definitions
	 */
	public void load(String prefix, Element root)
	throws XelException {
		if (prefix == null || root == null)
			throw new IllegalArgumentException("null");
		if (_mtds != null && _mtds.containsKey(prefix))
			throw new XelException("The prefix, "+prefix+", is already used");

		try {
			load0(prefix, Taglibs.load(root));
		} catch (Exception ex) {
			throw XelException.Aide.wrap(ex);
		}
	}
	private void load0(String prefix, TaglibDefinition loaded) {
		if (!loaded.functions.isEmpty()) {
			if (_mtds == null)
				_mtds = new HashMap<String, Function>(8);
			for (Map.Entry<String, Function> me: loaded.functions.entrySet())
				addFunction(prefix, me.getKey(), me.getValue());
		}

		if (!loaded.classes.isEmpty()) {
			if (_clses == null)
				_clses = new HashMap<String, Class>(4);
			_clses.putAll(loaded.classes);
		}
	}

	public Function resolveFunction(String prefix, String name) {
		return _mtds != null ? _mtds.get(prefix+":"+name): null;
	}
	public Collection<String> getClassNames() {
		if (_clses != null)
			return _clses.keySet();
		return Collections.emptyList();
	}
	public Class resolveClass(String name) {
		return _clses != null ? (Class)_clses.get(name): null;
	}

	public Object clone() {
		final TaglibMapper clone;
		try {
			clone = (TaglibMapper)super.clone();
		} catch (CloneNotSupportedException e) {
			throw new InternalError();
		}

		if (_mtds != null)
			clone._mtds = new HashMap<String, Function>(clone._mtds);
		if (_clses != null)
			clone._clses = new HashMap<String, Class>(clone._clses);
		return clone;
	}

	public int hashCode() {
		return Objects.hashCode(_mtds) ^ Objects.hashCode(_clses);
	}
	public boolean equals(Object o) {
		if (this == o) return true;
		return o instanceof TaglibMapper
			&& Objects.equals(_mtds, ((TaglibMapper)o)._mtds)
			&& Objects.equals(_clses, ((TaglibMapper)o)._clses);
	}
}
