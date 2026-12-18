/* ViewModelAnnotationResolvers.java

	Purpose:

	Description:

	History:
		Tue Mar 22 17:00:46 CST 2021, Created by jameschu

Copyright (C) 2021 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.init;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.bind.ViewModelAnnotationResolver;
import org.zkoss.zk.ui.util.AggregationListener;

/**
 * Collects the {@link ViewModelAnnotationResolver} classes registered as listeners in
 * {@code zk.xml} (or a {@code metainfo/zk/config.xml}), and resolves view model annotations
 * by asking them in registration order. ZK Bind registers this class itself, and a default
 * resolver that reads the annotations of the class and method directly.
 *
 * @author jameschu
 * @see ViewModelAnnotationResolver
 * @since 9.6.0
 */
public class ViewModelAnnotationResolvers implements AggregationListener {
	private static final Logger log = LoggerFactory.getLogger(ViewModelAnnotationResolvers.class);
	private static Map<String, ViewModelAnnotationResolver> _resolvers = new LinkedHashMap<>();

	/**
	 * Creates and registers one instance of the given class if it implements
	 * {@link ViewModelAnnotationResolver}; a class already registered is skipped.
	 * @param klass the listener class
	 * @return {@code true} if the class is a {@link ViewModelAnnotationResolver}
	 */
	public boolean isHandled(Class<?> klass) {
		if (ViewModelAnnotationResolver.class.isAssignableFrom(klass)) {
			try {
				synchronized (_resolvers) {
					if (!_resolvers.containsKey(klass.getName()))
						_resolvers.put(klass.getName(), (ViewModelAnnotationResolver) klass.newInstance());
				}
			} catch (Exception e) {
				log.error("Error when initial view model annotation resolver:" + klass, e);
			}
			return true;
		}
		return false;
	}

	private static List<ViewModelAnnotationResolver> getResolvers() {
		Collection<ViewModelAnnotationResolver> values;
		synchronized (_resolvers) {
			values = _resolvers.values();
		}
		return new LinkedList<ViewModelAnnotationResolver>(values);
	}

	/**
	 * Returns the annotation of the given type on a view model method, as found by the first
	 * registered resolver that finds one.
	 *
	 * @param <T> the annotation type
	 * @param method the method of the view model
	 * @param annotationClass the annotation type
	 * @return the annotation, or {@code null} if no resolver finds one
	 * @since 9.6.0
	 */
	public static <T extends Annotation> T getAnnotation(Method method, Class<T> annotationClass) {
		T anno = null;
		List<ViewModelAnnotationResolver> resolvers = getResolvers();
		for (ViewModelAnnotationResolver resolver : resolvers) {
			anno = resolver.getAnnotation(method, annotationClass);
			if (anno != null)
				break;
		}
		return anno;
	}

	/**
	 * Returns the annotation of the given type on a view model class, as found by the first
	 * registered resolver that finds one.
	 *
	 * @param <T> the annotation type
	 * @param clazz the class of the view model
	 * @param annotationClass the annotation type
	 * @return the annotation, or {@code null} if no resolver finds one
	 * @since 9.6.0
	 */
	public static <T extends Annotation> T getAnnotation(Class clazz, Class<T> annotationClass) {
		T anno = null;
		List<ViewModelAnnotationResolver> resolvers = getResolvers();
		for (ViewModelAnnotationResolver resolver : resolvers) {
			anno = resolver.getAnnotation(clazz, annotationClass);
			if (anno != null)
				break;
		}
		return anno;
	}

	/**
	 * Returns the original method of a proxied view model method: the result of the first
	 * registered resolver that returns a method other than the given one, or else the result
	 * of the last resolver.
	 *
	 * @param base the view model
	 * @param method the method of the view model
	 * @return the original method; the given method or {@code null} if no resolver returns
	 * another one
	 * @since 9.6.0
	 */
	public static Method getOriginalMethod(Object base, Method method) {
		Method m = null;
		List<ViewModelAnnotationResolver> resolvers = getResolvers();
		for (ViewModelAnnotationResolver resolver : resolvers) {
			m = resolver.getOriginalMethod(base, method);
			if (m != null && !method.equals(m))
				break;
		}
		return m;
	}
}