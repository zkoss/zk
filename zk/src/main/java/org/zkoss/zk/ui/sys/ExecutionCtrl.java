/* ExecutionCtrl.java

	Purpose:
		
	Description:
		
	History:
		Mon Jun  6 14:36:47     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.sys;

import java.util.Collection;

import org.zkoss.xel.XelContext;
import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.metainfo.PageDefinition;
import org.zkoss.zk.ui.util.Callback;

/**
 * Additional interface to {@link org.zkoss.zk.ui.Execution}
 * for implementation.
 *
 * <p>Application developers shall never access any of this methods.
 *
 * @author tomyeh
 */
public interface ExecutionCtrl {
	/** Returns the current page.
	 * Though an execution might process many pages, it processes update
	 * requests one-by-one and each update request is associated
	 * with a page.
	 *
	 * <p>Design decision: we put it here because user need not to know
	 * about the concept of the current page.
	 *
	 * <p>Since 3.6.0, this method returns the first page if
	 * {@link #setCurrentPage} was not called (such as Server Push).
	 *
	 * @return the current page
	 * @see Desktop#getPage
	 */
	public Page getCurrentPage();

	/** Sets the current page.
	 * Though an execution might process many pages, it processes update requests
	 * one-by-one and each update request is associated with a page.
	 * @param page the current page
	 */
	public void setCurrentPage(Page page);

	/** Returns the current page definition, which is pushed when
	 * evaluating a page (from a page definition).
	 * @return the current page definition, or null if none is being evaluated
	 */
	public PageDefinition getCurrentPageDefinition();

	/** Sets the current page definition.
	 * @param pgdef the page definition. If null, it means it is the same
	 * as getCurrentPage().getPageDefinition().
	 */
	public void setCurrentPageDefinition(PageDefinition pgdef);

	/** Returns the next event queued by
	 * {@link org.zkoss.zk.ui.Execution#postEvent}, or null if no event queued.
	 * <p>Implementation Notes:
	 * {@link org.zkoss.zk.ui.Execution#postEvent(int,Component,Event)}
	 * proxies the event with {@link org.zkoss.zk.ui.impl.ProxyEvent}
	 * if the real target is different from {@link Event#getTarget}.
	 * Of course, it is transparent to the event listeners since the real
	 * event will be passed to the listener (rather than the proxy event).
	 * @return the next event, or null if none is queued
	 */
	public Event getNextEvent();

	/** Returns whether this execution is activated.
	 * @return true if it is activated
	 */
	public boolean isActivated();

	/** Called when this execution is about to become the current execution
	 * {@link org.zkoss.zk.ui.Executions#getCurrent}.
	 *
	 * <p>Note: an execution might spread over several threads, so
	 * this method might be called several times to activate the states
	 * in each thread. Also, an execution might be activated before another
	 * is deactivate. For example, when a component includes another page,
	 * the second exec is activated to render the included page.
	 *
	 * <p>It is used as callback notification.
	 *
	 * <p>Note: don't throw any exception in this method.
	 */
	public void onActivate();

	/** Called when this execution is about to become a non-current execution.
	 *
	 * <p>It is used as callback notification.
	 *
	 * <p>Note: don't throw any exception in this method.
	 *
	 * @see #onActivate
	 */
	public void onDeactivate();

	/** Called before {@link #onDeactivate}, when this execution is about to
	 * become a non-current execution.
	 * The callbacks added by {@link #addOnDeactivate} are called here.
	 *
	 * <p>It is used as callback notification.
	 *
	 * <p>Note: don't throw any exception in this method.
	 *
	 * @see #onDeactivate
	 * @since 7.0.5
	 */
	public void onBeforeDeactivate();

	/**
	 * Adds a callback method to be executed only once after the execution
	 * activated. The callback is kept in the desktop of the current execution
	 * and called, with null as the argument, at the next {@link #onActivate}
	 * of an execution of that desktop.
	 * Nothing is registered if the current execution has no desktop.
	 * @param callback the callback to execute
	 * @exception IllegalStateException if there is no current execution
	 * @since 7.0.5
	 */
	public void addOnActivate(Callback callback);

	/**
	 * Adds a callback method to be executed only once after the execution
	 * being deactivated (i.e. do the callback in
	 * {@link ExecutionCtrl#onBeforeDeactivate()}).
	 * The callback is kept in the desktop of the current execution
	 * and called, with null as the argument, once.
	 * Nothing is registered if the current execution has no desktop.
	 * @param callback the callback to execute
	 * @exception IllegalStateException if there is no current execution
	 * @since 7.0.5
	 */
	public void addOnDeactivate(Callback callback);

	/** Returns whether this execution is in recovering.
	 * In other words, it is in the invocation of {@link FailoverManager#recover}.
	 * If in recovering, no response is sent to the client.
	 * It assumes the server is recovering the desktop and all it contains
	 * to match the client's status.
	 * @return true if it is in recovering
	 */
	public boolean isRecovering();

	/** Returns the {@link Visualizer} for this execution.
	 * It is the same as {@link DesktopCtrl#getVisualizer}.
	 * @return the visualizer, or null if this execution has no desktop
	 */
	public Visualizer getVisualizer();

	/** Sets the content type.
	 * @param contentType the content type
	 * @since 5.0.0
	 */
	public void setContentType(String contentType);

	/** Sets the desktop associated with this execution.
	 * You rarely need to use this method, since the desktop is associated
	 * when this execution is created.
	 *
	 * <p>Currently, it is used to communicate between WebManager.newDesktop
	 * and DesktopImpl's constructor.
	 *
	 * @param desktop the desktop
	 * @exception IllegalArgumentException if desktop is null
	 * @exception IllegalStateException if there is already a desktop
	 * is associated with it.
	 * @since 3.0.0
	 */
	public void setDesktop(Desktop desktop);

	/** Sets the sequence ID of the current request.
	 * @param reqId the request ID, or null if not available
	 * @since 3.0.5
	 */
	public void setRequestId(String reqId);

	/** Returns the sequence ID of the current request, or null if not
	 * available. Not all clients support the request ID.
	 * @return the request ID, or null
	 * @since 3.0.5
	 */
	public String getRequestId();

	/** Returns the collection of the AU responses ({@link AuResponse})
	 * that shall be generated to the output, or null if not available.
	 * @return the responses, or null
	 * @since 5.0.0
	 */
	public Collection<AuResponse> getResponses();

	/** Sets the collection of the AU responses ({@link AuResponse})
	 * that shall be generated to the output.
	 * @param responses the responses, or null if not available
	 * @since 5.0.0
	 */
	public void setResponses(Collection<AuResponse> responses);

	/** Returns the information of the event being served, or null
	 * if the execution is not under serving an event.
	 * <p>Unlike most of other methods, this method could be accessed
	 * by another thread.
	 * @return the information of the event being served, or null
	 * @since 5.0.6
	 */
	public ExecutionInfo getExecutionInfo();

	/** Sets the information of the event being served, or null if not under
	 * serving an event.
	 * @param evtinf the information of the event being served, or null
	 * @since 5.0.6
	 */
	public void setExecutionInfo(ExecutionInfo evtinf);

	/** Returns the object, if any, defined in any variable resolver
	 * added by {@link org.zkoss.zk.ui.Execution#addVariableResolver}.
	 * <p>Notice that it looks only for the variables defined
	 * in {@link org.zkoss.zk.ui.Execution#addVariableResolver}. To get a variable an EL expression
	 * can reference, please use {@link org.zkoss.zk.ui.Execution#getVariableResolver} instead.
	 * @param name the name of the variable
	 * @return the object, or null if not defined
	 * @since 6.0.0
	 */
	public Object getExtraXelVariable(String name);

	/** Returns the object, if any, defined in any variable resolver
	 * added by {@link org.zkoss.zk.ui.Execution#addVariableResolver}.
	 * <p>Notice that it looks only for the variables defined
	 * in {@link org.zkoss.zk.ui.Execution#addVariableResolver}. To get a variable an EL expression
	 * can reference, please use {@link org.zkoss.zk.ui.Execution#getVariableResolver} instead.
	 * <p>Unlike {@link #getExtraXelVariable(String)}, this method
	 * can utilize {@link org.zkoss.xel.VariableResolverX} if you'd like
	 * to retrieve a property of another object.
	 * @param ctx the XEL context
	 * @param base the base object. If null, it looks for a top-level variable.
	 * If not null, it looks for a member of the base object (such as getter).
	 * @param name the property to retrieve.
	 * @return the object, or null if not defined
	 * @see #getExtraXelVariable(String)
	 * @since 6.0.0
	 */
	public Object getExtraXelVariable(XelContext ctx, Object base, Object name);
}
