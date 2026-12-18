/** AbstractCollectionProxy.java.

	Purpose:
		
	Description:
		
	History:
		3:01:37 PM Dec 25, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.proxy;

import java.io.Serializable;
import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

import javassist.util.proxy.MethodHandler;
import javassist.util.proxy.Proxy;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.annotation.ImmutableElements;
import org.zkoss.bind.sys.FormBinding;
import org.zkoss.bind.sys.SavePropertyBinding;
import org.zkoss.lang.Objects;
import org.zkoss.util.Pair;

/**
 * This class provides a skeletal implementation of a proxy of a {@code Collection}
 * for the form binding. It works on a cache of the elements, and writes the
 * cache back to the origin collection only when submitted.
 *
 * @param <E> the type of the elements
 * @author jumperchen
 * @since 8.0.0
 */
public abstract class AbstractCollectionProxy<E>
		implements Collection<E>, Proxy, FormProxyObject, Serializable {
	private Collection<E> _cache;
	private static final long serialVersionUID = 20141225142801L;
	private Object _origin;
	/**
	 * Whether this proxy has been changed since it was created or last reset.
	 */
	protected boolean _dirty;
	/**
	 * Whether the elements are kept as they are, i.e. never wrapped by proxies.
	 * It is true if {@link ImmutableElements} is among the caller annotations.
	 */
	protected boolean isImmutableElements;
	//ZK-3185: Enable form validation with reference and collection binding
	private ProxyNode _node;

	/**
	 * Creates a proxy of the given collection. Changes are made to a cache, not to
	 * the origin, until {@link #submitToOrigin}.
	 * @param origin the origin collection
	 * @param callerAnnots the annotations of the caller (getter) method, or null.
	 * {@link ImmutableElements} keeps the elements from being wrapped by proxies.
	 */
	public AbstractCollectionProxy(Collection<E> origin, Annotation[] callerAnnots) {
		_origin = origin;
		_cache = initCache();
		if (callerAnnots != null) {
			for (Annotation annot : callerAnnots) {
				if (annot.annotationType().isAssignableFrom(ImmutableElements.class)) {
					isImmutableElements = true;
					break;
				}
			}
		}
	}

	/**
	 * Creates the empty collection that caches the elements of the proxy.
	 * @return the new cache collection
	 */
	protected abstract Collection<E> initCache();

	/**
	 * Returns the cache collection that holds the elements of the proxy.
	 * @param <T> the type of the cache collection
	 * @return the cache collection
	 */
	@SuppressWarnings("unchecked")
	protected <T extends Collection<E>> T getCache() {
		return (T) _cache;
	}

	/**
	 * Returns the origin collection.
	 * @return the origin collection
	 */
	public Object getOriginObject() {
		return _origin;
	}

	/**
	 * Replaces the origin collection. The cache is not changed.
	 * @param origin the new origin collection
	 * @return the previous origin collection
	 */
	protected Object replaceOrigin(Object origin) {
		Object old = _origin;
		_origin = origin;
		return old;
	}

	//F80: formProxyObject support notifyChange with Form.isDirty
	/**
	 * Notifies the form that the dirty state of this proxy changed.
	 */
	public void onDirtyChange() {
		ProxyHelper.callOnDirtyChange(_node);
	}

	/**
	 * Notifies the form that the data of this proxy changed.
	 * @param o the object that changed
	 */
	public void onDataChange(Object o) {
		ProxyHelper.callOnDataChange(_node, new Object[]{o, "."});
	}

	/**
	 * Sets the dirty flag of this proxy. The form is notified of a change of the
	 * flag, and of a data change if {@code d} is true.
	 * @param d the new dirty flag
	 */
	protected void setDirty(boolean d) {
		if (_dirty != d) {
			_dirty = d;
			onDirtyChange();
		}
		if (d)
			onDataChange(this);
	}

	/**
	 * Not supported.
	 * @param mi not used
	 * @throws UnsupportedOperationException always
	 */
	public void setHandler(MethodHandler mi) {
		throw new UnsupportedOperationException("Not support!");
	}

	public int size() {
		return _cache.size();
	}

	public boolean isEmpty() {
		return _cache.isEmpty();
	}

	public boolean contains(Object o) {
		Iterator<E> e = iterator();
		if (o == null) {
			while (e.hasNext())
				if (testEquals(e.next(), null))
					return true;
		} else {
			while (e.hasNext())
				if (testEquals(o, e.next()))
					return true;
		}
		return false;
	}

	public void clear() {
		setDirty(true);
		_cache.clear();
	}

	public Iterator<E> iterator() {
		return _cache.iterator();
	}

	public Object[] toArray() {
		return _cache.toArray();
	}

	public <T> T[] toArray(T[] a) {
		return _cache.toArray(a);
	}

	public boolean add(E e) {
		if (_cache.add(createProxyObject(e))) {
			setDirty(true);
			return true;
		}
		return false;
	}

	public boolean remove(Object o) {
		if (_cache.remove(createProxyObject(o))) {
			setDirty(true);
			return true;
		}
		return false;
	}

	public boolean addAll(Collection<? extends E> c) {
		boolean modified = false;
		Iterator<? extends E> e = c.iterator();
		while (e.hasNext()) {
			if (add(e.next()))
				modified = true;
		}
		if (modified)
			setDirty(true);
		return modified;
	}

	public boolean containsAll(Collection<?> c) {
		Iterator<?> e = c.iterator();
		while (e.hasNext())
			if (!contains(e.next()))
				return false;
		return true;
	}

	public boolean removeAll(Collection<?> c) {
		boolean modified = false;
		Iterator<?> e = iterator();
		c = createProxyObject(c); // use a proxy object to compare
		while (e.hasNext()) {
			if (c.contains(e.next())) {
				e.remove();
				modified = true;
			}
		}
		if (modified)
			setDirty(true);
		return modified;
	}

	public boolean isFormDirty() {
		if (_dirty)
			return true;
		Iterator<?> e = iterator();
		while (e.hasNext()) {
			Object o = e.next();
			if (o instanceof FormProxyObject) {
				if (((FormProxyObject) o).isFormDirty())
					return true;
			}
		}
		return false;
	}

	public boolean retainAll(Collection<?> c) {
		boolean modified = false;
		Iterator<E> e = iterator();
		c = createProxyObject(c); // use a proxy object to compare
		while (e.hasNext()) {
			if (!c.contains(e.next())) {
				e.remove();
				modified = true;
			}
		}
		if (modified)
			setDirty(true);
		return modified;
	}

	@SuppressWarnings("unchecked")
	public void resetFromOrigin() {
		getCache().clear();
		setDirty(false);
		for (E e : (Collection<E>) getOriginObject()) {
			getCache().add(createProxyObject(e));
		}
	}

	@SuppressWarnings("unchecked")
	public void submitToOrigin(BindContext ctx) {
		Collection<E> origin = ((Collection<E>) getOriginObject());
		origin.clear();
		for (E e : getCache()) {
			if (e instanceof FormProxyObject) {
				FormProxyObject proxy = (FormProxyObject) e;
				proxy.submitToOrigin(ctx);
				origin.add((E) proxy.getOriginObject());
			} else {
				origin.add(e);
			}
		}
		setDirty(false);
	}

	/**
	 * Tests whether two elements are equal. The origin object of a form proxy object
	 * is compared instead of the proxy itself.
	 * @param e the first element
	 * @param o the second element
	 * @return true if they are the same instance or equal
	 */
	protected static boolean testEquals(Object e, Object o) {
		if (e == o) {
			return true;
		}
		if (e instanceof FormProxyObject) {
			Object eo = ((FormProxyObject) e).getOriginObject();
			Object oo = o;
			if (o instanceof FormProxyObject) {
				oo = ((FormProxyObject) o).getOriginObject();
			}
			if (Objects.equals(eo, oo))
				return true;
		} else if (o instanceof FormProxyObject) {
			if (Objects.equals(e, ((FormProxyObject) o).getOriginObject()))
				return true;
		} else {
			if (Objects.equals(e, o))
				return true;
		}
		return false;
	}

	/**
	 * Not supported.
	 * @param owner not used
	 * @param binding not used
	 * @throws IllegalAccessError always
	 */
	public void setFormOwner(Object owner, FormBinding binding) {
		throw new IllegalAccessError("Not supported");
	}

	/**
	 * Returns the proxy of the element, or the element itself if the elements are
	 * immutable ({@link ImmutableElements}) or it needs no proxy.
	 * @param t the element
	 * @param <T> the type of the element
	 * @return the proxy, or {@code t} itself
	 */
	protected <T extends Object> T createProxyObject(T t) {
		T p = isImmutableElements ? t : ProxyHelper.createProxyIfAny(t);
		if (p instanceof FormProxyObject)
			((FormProxyObject) p).setPath("[$INDEX$]", _node);
		return p;
	}

	public void cacheSavePropertyBinding(String property, SavePropertyBinding s) {
		ProxyHelper.cacheSavePropertyBinding(_node, _node.getProperty() + property, s);
	}

	/**
	 * Not supported.
	 * @return never returns normally
	 * @throws UnsupportedOperationException always
	 */
	public Set<Pair<String, SavePropertyBinding>> collectCachedSavePropertyBinding() {
		throw new UnsupportedOperationException("Not support!");
	}

	public void setPath(String property, ProxyNode parent) {
		if (property == null && _node != null) { // means update
			_node.setParent(parent);
		} else {
			_node = new ProxyNodeImpl(property, parent);
			for (E e : _cache) {
				if (e instanceof FormProxyObject)
					((FormProxyObject) e).setPath("[$INDEX$]", _node);
			}
		}
	}
}
