/** BeanProxyHandler.java.

	Purpose:
		
	Description:
		
	History:
		12:16:01 PM Dec 25, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.proxy;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

import javassist.util.proxy.MethodFilter;
import javassist.util.proxy.MethodHandler;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.annotation.ImmutableFields;
import org.zkoss.bind.annotation.Transient;
import org.zkoss.bind.impl.AllocUtil;
import org.zkoss.bind.sys.SavePropertyBinding;
import org.zkoss.bind.xel.zel.BindELContext;
import org.zkoss.lang.Classes;
import org.zkoss.zk.ui.UiException;

/**
 * A bean proxy handler. It keeps the changes made through a proxy bean in a cache,
 * and writes them to the origin bean when submitted.
 *
 * @param <T> the type of the origin bean
 * @author jumperchen
 * @since 8.0.0
 */
public class BeanProxyHandler<T> implements MethodHandler, Serializable {
	/**
	 * Selects the methods of a bean that the handler takes over: the public getters and
	 * setters, except a method annotated with {@link Transient} and a setter whose
	 * getter is annotated with {@link Transient}; plus {@code hashCode}, {@code equals}
	 * and the methods of {@link FormProxyObject}.
	 */
	protected static MethodFilter BEAN_METHOD_FILTER = new MethodFilter() {
		public boolean isHandled(Method m) {
			if (m.isAnnotationPresent(Transient.class))
				return false;
			final String name = m.getName();
			if ("hashCode".equals(name) || "equals".equals(name))
				return true;
			if (ProxyHelper.isAttribute(m)) {
				if (name.startsWith("set"))
					return isSetMethodHandled(m);
				if (name.startsWith("get") || name.startsWith("is"))
					return true;
			}
			try {
				FormProxyObject.class.getMethod(name, m.getParameterTypes());
				return true;
			} catch (NoSuchMethodException e) {
				return false;
			}
		}

	};
	/**
	 * The origin bean.
	 */
	protected T _origin;

	/**
	 * The cached values of the attributes, by attribute name; null until one is cached.
	 */
	protected Map<String, Object> _cache;
	/**
	 * The names of the attributes changed by a setter since the last submit or reset;
	 * null until one is changed.
	 */
	protected Set<String> _dirtyFieldNames;

	//ZK-3185: Enable form validation with reference and collection binding
	/**
	 * The node of this proxy in the tree of proxies of a form.
	 */
	protected ProxyNode _node;

	/**
	 * Creates a handler of the given bean.
	 * @param origin the origin bean
	 */
	public BeanProxyHandler(T origin) {
		_origin = origin;
	}

	/**
	 * Returns whether a setter is handled: false if the getter of the same attribute is
	 * annotated with {@link Transient}.
	 * @param m the setter
	 * @return whether the setter is handled
	 */
	protected static boolean isSetMethodHandled(Method m) {
		try {
			final String getter = ProxyHelper.toGetter(ProxyHelper.toAttrName(m));
			final Method getMethod = Classes.getMethodByObject(m.getDeclaringClass(), getter, null);
			if (getMethod.isAnnotationPresent(Transient.class))
				return false;
		} catch (NoSuchMethodException e) {
			// ignore if no getter available
		}
		return true;
	}

	private void addCache(String key, Object value) {
		_cache = AllocUtil.inst.putMap(_cache, key, value);
	}

	private void addDirtyField(String field) {
		_dirtyFieldNames = AllocUtil.inst.addSet(_dirtyFieldNames, field);
	}

	//ZK-3185: Enable form validation with reference and collection binding
	private void setPath(String property, ProxyNode parent) {
		if (property == null && _node != null) // means update
			_node.setParent(parent);
		else
			_node = new ProxyNodeImpl(property, parent);
	}

	/**
	 * Handles a call of a proxied method.
	 * <ul>
	 * <li>A {@code get} method returns the value cached in the proxy, or else the value
	 * of the origin bean, wrapped by a proxy if needed, which is then cached. An
	 * {@code is} method returns the cached value or the value of the origin bean,
	 * without a proxy. They return null (false for {@code is}) if the origin bean
	 * is null.</li>
	 * <li>A setter only stores the value in the cache and marks the attribute dirty; the
	 * origin bean is not changed until {@code submitToOrigin} is called.</li>
	 * <li>{@code hashCode} is derived from the hash code of the origin bean, and
	 * {@code equals} compares with the origin bean (by identity if there is no
	 * origin).</li>
	 * <li>The other methods of {@link FormProxyObject} are handled the same way,
	 * except {@code setFormOwner} and {@code collectCachedSavePropertyBinding}, which
	 * throw IllegalAccessError here ({@link FormProxyHandler} overrides them).</li>
	 * </ul>
	 * @param self the proxy object
	 * @param method the called method
	 * @param proceed the overridden method of the superclass, not used
	 * @param args the arguments of the call
	 * @return the result of the call, or null for a setter
	 * @throws Exception as declared by the handler interface; a failure is thrown as
	 * {@link UiException}
	 * @throws UiException if the call fails
	 */
	public Object invoke(Object self, Method method, Method proceed, Object[] args) throws Exception {
		try {
			final String mname = method.getName();
			if (mname.equals("hashCode")) {
				int a = (_origin != null) ? (Integer) method.invoke(_origin, args) : 0;
				return 37 * 31 + a;
			}
			if (mname.equals("equals")) {
				if (_origin != null) {
					if (_origin instanceof FormProxyObject) {
						return method.invoke(((FormProxyObject) _origin).getOriginObject(), args);
					} else if (args.length == 1 && args[0] instanceof FormProxyObject) {
						return method.invoke(_origin, new Object[] { ((FormProxyObject) args[0]).getOriginObject() });
					} else {
						return method.invoke(_origin, args);
					}
				}
				// ZK-6078: Use identity comparison to avoid proxy==null being true, ensuring tracker binding correctness
				return self == args[0];
			}
			if (method.getDeclaringClass().isAssignableFrom(FormProxyObject.class)) {
				if ("submitToOrigin".equals(mname)) {
					if (_origin != null && _cache != null) {
						for (Map.Entry<String, Object> me : _cache.entrySet()) {
							Object value = me.getValue();
							if (value instanceof FormProxyObject) {
								((FormProxyObject) value).submitToOrigin((BindContext) args[0]);
								value = ((FormProxyObject) value).getOriginObject();
							}

							if (_dirtyFieldNames != null && _dirtyFieldNames.contains(me.getKey())) {
								final String setter = ProxyHelper.toSetter(me.getKey());
								try {
									final Method m = Classes.getMethodByObject(_origin.getClass(), setter,
											new Object[] { value });
									m.invoke(_origin, Classes.coerce(m.getParameterTypes()[0], value));
									BindELContext.addNotifys(m, _origin, me.getKey(), value, (BindContext) args[0]);
								} catch (NoSuchMethodException e) {
									throw UiException.Aide.wrap(e);
								}
							}
						}
						if (_dirtyFieldNames != null)
							_dirtyFieldNames.clear();
					}
				} else if ("getOriginObject".equals(mname)) {
					return _origin;
				} else if ("resetFromOrigin".equals(mname)) {
					if (_dirtyFieldNames != null)
						_dirtyFieldNames.clear();
					if (_cache != null)
						_cache.clear();
				} else if ("isFormDirty".equals(mname)) {
					boolean dirty = false;

					if (_cache != null) {
						// If the dirty field is a form proxy object it may not be dirty.
						// But once it contains a non-form proxy object, it must be dirty.
						for (Map.Entry<String, Object> me : _cache.entrySet()) {
							final Object value = me.getValue();
							if (_dirtyFieldNames != null && _dirtyFieldNames.contains(me.getKey())) {
								dirty = true;
								break;
							}

							if (value instanceof FormProxyObject) {
								if (((FormProxyObject) value).isFormDirty()) {
									dirty = true;
									break;
								}
							}
						}
					}
					return dirty;
				} else if ("setPath".equals(mname)) {
					//ZK-3185: Enable form validation with reference and collection binding
					setPath((String) args[0], (ProxyNode) args[1]);
				} else if ("cacheSavePropertyBinding".equals(mname)) {
					//ZK-3185: Enable form validation with reference and collection binding
					ProxyHelper.cacheSavePropertyBinding(_node, _node.getProperty() + "." + (String) args[0], (SavePropertyBinding) args[1]);
					return null;
				} else {
					throw new IllegalAccessError("Not implemented yet for FormProxyObject interface: [" + mname + "]");
				}
			} else {
				if (mname.startsWith("get")) {
					if (_origin == null)
						return null;

					final String attr = ProxyHelper.toAttrName(method);
					if (_cache != null) {
						if (_cache.containsKey(attr)) {
							Object cacheData = _cache.get(attr);
							if (_origin.getClass().getAnnotation(ImmutableFields.class) == null
									&& !(self instanceof ImmutableFields)) {
								// ZK-2736 Form proxy with Immutable values
								Object proxyIfAny = ProxyHelper.createProxyIfAny(
										cacheData, method.getAnnotations());

								addCache(attr, proxyIfAny);

								return proxyIfAny;
							}
							return cacheData;
						}
					}

					Object value = method.invoke(_origin, args);
					if (value != null) {
						if (_origin.getClass().getAnnotation(ImmutableFields.class) == null
								&& !(self instanceof ImmutableFields)) {
							// ZK-2736 Form proxy with Immutable values
							value = ProxyHelper.createProxyIfAny(value, method.getAnnotations());
						}

						addCache(attr, value);
						if (value instanceof FormProxyObject) //ZK-3185: Enable form validation with reference and collection binding
							((FormProxyObject) value).setPath(attr, _node);
					}
					return value;
				} else if (mname.startsWith("is")) {
					if (_origin == null)
						return false;

					final String attr = ProxyHelper.toAttrName(method, 2);
					if (_cache != null) {
						if (_cache.containsKey(attr)) {
							return _cache.get(attr);
						}
					}
					return method.invoke(_origin, args);
				} else {
					final String attrName = ProxyHelper.toAttrName(method);

					addCache(attrName, args[0]);
					addDirtyField(attrName);
					ProxyHelper.callOnDataChange(_node, new Object[]{self, attrName});
					ProxyHelper.callOnDirtyChange(_node);
				}
			}
		} catch (Exception e) {
			throw UiException.Aide.wrap(e);
		}
		return null;
	}
}
