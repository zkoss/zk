/** SetProxy.java.

	Purpose:
		
	Description:
		
	History:
		2:13:30 PM Dec 29, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.proxy;

import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * This class provides a proxy implementation of the <code>Set</code> interface
 * for the form binding.
 *
 * @param <E> the type of the elements
 * @author jumperchen
 * @since 8.0.0
 */
public class SetProxy<E> extends AbstractCollectionProxy<E> implements Set<E> {
	private static final long serialVersionUID = 20141229141520L;

	/**
	 * Creates a proxy of the given collection. Changes are made to a cache, not to
	 * the origin, until {@code submitToOrigin}.
	 * @param origin the origin collection
	 * @param callerAnnots the annotations of the caller (getter) method, or null.
	 * {@code ImmutableElements} keeps the elements from being wrapped by proxies.
	 */
	public SetProxy(Collection<E> origin, Annotation[] callerAnnots) {
		super(origin, callerAnnots);
		resetFromOrigin();
	}

	/**
	 * Creates the empty set that caches the elements.
	 * @return a new set that keeps the insertion order
	 */
	@SuppressWarnings("unchecked")
	protected Collection<E> initCache() {
		return new LinkedHashSet<E>(((Collection<E>) getOriginObject()).size());
	}
}
