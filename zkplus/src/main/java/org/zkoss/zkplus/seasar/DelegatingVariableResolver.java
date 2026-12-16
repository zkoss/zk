/* DelegatingVariableResolver.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Aug 2 12:12:33 2007, Created by Dennis Chen
}}IS_NOTE

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zkplus.seasar;

import org.seasar.framework.container.ComponentNotFoundRuntimeException;
import org.seasar.framework.container.S2Container;
import org.seasar.framework.container.factory.SingletonS2ContainerFactory;

import org.zkoss.lang.Objects;
import org.zkoss.xel.VariableResolver;

/**
 * A variable resolver that resolves a variable name to the Seasar2 component
 * with that name, or null if there is none.
 *
 * <p>The components are looked up in the {@link S2Container} returned by
 * {@code SingletonS2ContainerFactory.getContainer()}.
 *
 * <p>Declare it in a ZUL page:
 * <pre>{@code
 * <?variable-resolver class="org.zkoss.zkplus.seasar.DelegatingVariableResolver"?>
 * }</pre>
 * <p>Applicable to Seasar Framework version 2.4 or later</p>
 * @author Dennis.Chen
 * @since 3.0.0
 */
public class DelegatingVariableResolver implements VariableResolver {
	/** The container to look up components in; obtained from
	 * {@code SingletonS2ContainerFactory.getContainer()} on the first
	 * {@link #resolveVariable} call if null.
	 */
	protected S2Container _container;

	/**
	 * Returns the Seasar2 component of the specified name.
	 * @param name the component name.
	 * @return the component, or null if the container has no component of
	 * that name.
	 * @throws org.seasar.framework.exception.EmptyRuntimeException if
	 * {@link #_container} is null and no S2Container has been initialized.
	 */
	public Object resolveVariable(String name) {
		if (_container == null) {
			_container = SingletonS2ContainerFactory.getContainer();
		}
		if (_container != null) {
			try {
				return _container.getComponent(name);
			} catch (ComponentNotFoundRuntimeException ex) {
				//do nothing.
			}
		}
		return null;
	}

	public int hashCode() {
		return Objects.hashCode(getClass());
	}

	public boolean equals(Object obj) {
		return this == obj || (obj instanceof DelegatingVariableResolver && getClass() == obj.getClass());
	}
}
