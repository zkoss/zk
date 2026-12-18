/* DelegatingVariableResolver.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Thu Jun  1 13:53:53     2006, Created by henrichen
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
 */
package org.zkoss.zkplus.spring;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.lang.Objects;
import org.zkoss.xel.VariableResolver;
import org.zkoss.xel.XelException;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;

/**
 * A variable resolver that resolves variable names to Spring beans, so ZUL EL
 * expressions, data binding and composers can use them.
 *
 * <p>It delegates to a list of variable resolvers, in order, and returns the
 * first non-null result. By default the list has one resolver, which resolves
 * {@code springContext} to the Spring web application context and any other
 * name to the Spring bean of that name ({@link SpringUtil#getBean(String)}),
 * or null if there is none.
 *
 * <p>To replace the default resolver, specify the class names of the
 * resolvers, separated by commas without spaces, in the preference
 * {@code org.zkoss.spring.VariableResolver} or the library property
 * {@code org.zkoss.spring.VariableResolver.class} in {@code WEB-INF/zk.xml};
 * the preference has the higher priority. Each class must implement
 * {@link VariableResolver} and have a public no-argument constructor; a class
 * that fails to instantiate is skipped with a warning. ZK Spring registers
 * its own resolver in this library property when it is on the class path.
 *
 * <p>Declare it in a ZUL page:
 * <pre>{@code
 * <?variable-resolver class="org.zkoss.zkplus.spring.DelegatingVariableResolver"?>
 * }</pre>
 * <p>or on a composer or view model class, whose fields annotated with
 * {@code @WireVariable} are then wired with the Spring beans of the same name:
 * <pre><code>
 * &#64;VariableResolver(org.zkoss.zkplus.spring.DelegatingVariableResolver.class)
 * public class MyViewModel {
 * }
 * </code></pre>
 * <p>Applicable to Spring Framework version 2.x or later</p>
 * @author henrichen
 * @author ashish
 */
public class DelegatingVariableResolver implements VariableResolver, java.io.Serializable {
	private static final Logger log = LoggerFactory.getLogger(DelegatingVariableResolver.class);

	/**
	 * The variable resolvers to delegate to, in order.
	 */
	protected transient List<VariableResolver> _variableResolvers = new ArrayList<VariableResolver>();

	/** Constructs the resolver and instantiates the resolvers to delegate to,
	 * as described in the class description; the preference is read only if
	 * it is called in an execution.
	 */
	public DelegatingVariableResolver() {
		final Execution exec = Executions.getCurrent();
		String classes = null;
		if (exec != null) {
			classes = exec.getDesktop().getWebApp().getConfiguration()
					.getPreference("org.zkoss.spring.VariableResolver", null);
		}

		if (classes == null)
			classes = Library.getProperty("org.zkoss.spring.VariableResolver.class");

		if (classes != null) {
			String[] vrClss = classes.split(",");
			for (int i = 0; i < vrClss.length; i++) {
				try {
					VariableResolver o = (VariableResolver) Classes.newInstanceByThread(vrClss[i]);
					if (!_variableResolvers.contains(o)) {
						_variableResolvers.add(o);
					}
				} catch (Throwable e) {
					log.warn("Ignored: failed to instantiate " + vrClss[i], e);
				}
			}
		} else {
			_variableResolvers.add(new DefaultDelegatingVariableResolver());
		}
	}

	/**
	 * Resolves the variable of the given name by asking each resolver in turn.
	 * @param name the variable name.
	 * @return the first non-null value returned by a resolver, or null if none
	 * resolves the name.
	 */
	public Object resolveVariable(String name) {
		Object o = null;
		for (VariableResolver resolver : _variableResolvers) {
			o = resolver.resolveVariable(name);
			if (o != null) {
				return o;
			}
		}
		return o;
	}

	public int hashCode() {
		return Objects.hashCode(_variableResolvers);
	}

	public boolean equals(Object obj) {
		return this == obj || (obj instanceof DelegatingVariableResolver
				&& Objects.equals(_variableResolvers, ((DelegatingVariableResolver) obj)._variableResolvers));
	}

	private synchronized void writeObject(java.io.ObjectOutputStream s) throws IOException {
		s.defaultWriteObject();
		s.writeInt(_variableResolvers.size());
		for (Iterator it = _variableResolvers.iterator(); it.hasNext();) {
			Object o = it.next();
			if (o instanceof DefaultDelegatingVariableResolver) {
				s.writeObject("");
			} else
				s.writeObject(o);
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws IOException, ClassNotFoundException {
		s.defaultReadObject();
		_variableResolvers = new ArrayList<VariableResolver>();
		int size = s.readInt();
		for (int i = 0; i < size; i++) {
			Object o = s.readObject();
			if (o instanceof String) {
				_variableResolvers.add(new DefaultDelegatingVariableResolver());
			} else
				_variableResolvers.add((VariableResolver) o);
		}
	}

	/**
	 * Provides a default variable resolver implementation that resolves 
	 * spring beans by name. It also declares an implicit variable springContext
	 * that resolves to Spring webapp context
	 * @author ashish
	 *
	 */
	private static class DefaultDelegatingVariableResolver implements VariableResolver {

		private ApplicationContext _ctx;

		private ApplicationContext getApplicationContext() {
			if (_ctx != null)
				return _ctx;

			_ctx = SpringUtil.getApplicationContext();
			return _ctx;
		}

		public Object resolveVariable(String name) throws XelException {

			if ("springContext".equals(name)) {
				return getApplicationContext();
			}

			return SpringUtil.getBean(name);
		}

		public int hashCode() {
			return Objects.hashCode(getClass());
		}

		public boolean equals(Object obj) {
			return this == obj || (obj instanceof DefaultDelegatingVariableResolver && getClass() == obj.getClass());
		}
	}
}
