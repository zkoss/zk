/* ViewModelAnnotationResolver.java

	Purpose:

	Description:

	History:
		Mon Mar 15 12:50:22 CST 2021, Created by jameschu

Copyright (C) 2021 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

/**
 * Resolves the annotations of a view model, such as
 * {@link org.zkoss.bind.annotation.Command &#64;Command} on its methods, for the binder.
 * Implement it when a view model class is proxied or enhanced, for example by a dependency
 * injection framework, so the annotations are not found on the runtime class.
 *
 * <p>Register an implementation in {@code zk.xml} as a listener; the binder asks the
 * registered resolvers in turn, see {@link org.zkoss.bind.init.ViewModelAnnotationResolvers}:
 * <pre>{@code
 * <listener>
 *     <listener-class>foo.MyViewModelAnnotationResolver</listener-class>
 * </listener>
 * }</pre>
 *
 * @author jameschu
 * @since 9.6.0
 */
public interface ViewModelAnnotationResolver {
	/**
	 * Returns the annotation of the given type on a view model method.
	 *
	 * @param <T> the annotation type
	 * @param method the method of the view model
	 * @param annotationClass the annotation type
	 * @return the annotation, or {@code null} if this resolver finds none
	 * @since 9.6.0
	 */
	public <T extends Annotation> T getAnnotation(Method method, Class<T> annotationClass);

	/**
	 * Returns the annotation of the given type on a view model class.
	 *
	 * @param <T> the annotation type
	 * @param clazz the class of the view model
	 * @param annotationClass the annotation type
	 * @return the annotation, or {@code null} if this resolver finds none
	 * @since 9.6.0
	 */
	public <T extends Annotation> T getAnnotation(Class clazz, Class<T> annotationClass);

	/**
	 * Returns the original method of a proxied view model method.
	 *
	 * @param base the view model
	 * @param method the method of the view model
	 * @return the original method, or the given method if it is not proxied
	 * @since 9.6.0
	 */
	public Method getOriginalMethod(Object base, Method method);
}