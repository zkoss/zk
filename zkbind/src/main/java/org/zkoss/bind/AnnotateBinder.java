/* AnnotateBinder.java

	Purpose:
		
	Description:
		
	History:
		Aug 4, 2011 10:56:14 AM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind;

import java.util.Map;

import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.impl.AnnotateBinderHelper;
import org.zkoss.bind.impl.BinderImpl;
import org.zkoss.bind.impl.BinderUtil;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.EventQueues;

/**
 * The binder that builds its bindings from the data binding annotations of a ZUL page, such
 * as {@code @bind}, {@code @load}, {@code @save} and {@code @command}.
 * {@link BindComposer} creates one for each component it is applied to; the
 * {@code binder="@init(...)"} annotation or the library property
 * {@code org.zkoss.bind.AnnotateBinder.class} selects a subclass instead.
 *
 * <p>To use it without {@link BindComposer}, call {@link #init(Component, Object, Map)},
 * then {@link #initAnnotatedBindings()}, then {@link #loadComponent(Component, boolean)}.
 * @author henrichen
 * @author dennischen
 * @since 6.0.0
 */
public class AnnotateBinder extends BinderImpl {
	private static final long serialVersionUID = 1463169907348730644L;
	private boolean _initBindings;

	/**
	 * Creates a binder that uses the default event queue name and scope.
	 */
	public AnnotateBinder() {
		this(null, null);
	}

	/**
	 * Creates a binder that uses the given event queue for global commands and change
	 * notifications. Binders that share a queue name and scope receive each other's global
	 * commands and notifications.
	 * @param qname the event queue name, or {@code null} or empty for the default name
	 * @param qscope the event queue scope, such as {@link EventQueues#DESKTOP}, or
	 * {@code null} or blank for the default scope, {@link EventQueues#DESKTOP}
	 */
	public AnnotateBinder(String qname, String qscope) {
		super(qname, qscope);
	}

	/**
	 * {@inheritDoc}
	 * <p>Since 6.0.2, this method only initializes the binder and does not parse the
	 * annotations; call {@link #initAnnotatedBindings()} afterwards to build the bindings.
	 * @see #initAnnotatedBindings()
	 */
	public void init(Component comp, Object vm, Map<String, Object> initArgs) {
		super.init(comp, vm, initArgs);
	}

	/**
	 * Parses the data binding annotations of the root component and its descendants, and
	 * adds the bindings they declare through the {@code add...Binding} methods of
	 * {@link Binder}. The bindings then take effect when {@link #loadComponent(Component, boolean)}
	 * is called or a {@link Command &#64;Command} is executed.
	 * @throws UiException if this binder is not initialized yet, or if this method was
	 * already called
	 * @since 6.0.2
	 */
	public void initAnnotatedBindings() {
		checkInit();
		if (_initBindings)
			throw new UiException("this method can be called only once.");
		_initBindings = true;

		new AnnotateBinderHelper(this).initComponentBindings(this.getView());
		BinderUtil.markHandling(this.getView(), this);
	}

	/**
	 * Returns the view model to use, which a subclass may wrap in a proxy;
	 * {@code AnnotateBinder} itself returns it unchanged. Internal use only.
	 * @param viewModel the view model
	 * @return the view model or its proxy
	 */
	public Object createViewModelProxyIfEnabled(Object viewModel) {
		return viewModel;
	}
}
