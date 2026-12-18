/* UiEngine.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun  9 12:58:20     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.sys;

import java.io.IOException;
import java.io.Writer;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.zkoss.json.JSONArray;
import org.zkoss.xel.VariableResolver;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.au.AuWriter;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.Richlet;
import org.zkoss.zk.ui.SuspendNotAllowedException;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.ext.Native;
import org.zkoss.zk.ui.metainfo.NodeInfo;
import org.zkoss.zk.ui.metainfo.PageDefinition;

/**
 * UI engine is responsible to process requests from the client,
 * sends the response back to the client with the assistance of
 * {@link ExecutionCtrl}.
 *
 * <p>{@link ExecutionCtrl} encapsulates protocol-dependent codes,
 * such that UiEngine works independent of any protocol (such as HTTP).
 *
 * <p>Note: each application (a ServletContext in HTTP) has its own
 * UI Engine (Singleton per app).
 *
 * @author tomyeh
 */
public interface UiEngine {
	/** Starts the engine.
	 *
	 * @param wapp the Web application the engine belongs to
	 */
	public void start(WebApp wapp);

	/** Stops the engine.
	 * Called only if the server is about to stop.
	 *
	 * @param wapp the Web application the engine belongs to
	 */
	public void stop(WebApp wapp);

	/** Called when a desktop is being removed.
	 * <p>Application developers don't need to remove pages and desktops.
	 * They are removed and cleaned up automatically.
	 *
	 * @param desktop the desktop being removed
	 */
	public void desktopDestroyed(Desktop desktop);

	/** Called before a component redraws itself if the component might
	 * include another page.
	 *
	 * <p>If a new page is created, the specified component will become
	 * the owner of the new page.
	 *
	 * <p>It must reset the owner in the finally clause.
	 * <pre><code>old = ue.setOwner(this);
	 *try{
	 *  ...
	 *} finally {
	 *  ue.setOwner(old);
	 *}</code></pre>
	 * <p>Since 5.0.6, the owner must implement {@link org.zkoss.zk.ui.ext.Includer}.
	 * @param comp the component that will own the pages created while it
	 * redraws, or null to clear the owner. If not null, it must implement
	 * {@link org.zkoss.zk.ui.ext.Includer}.
	 * @return the previous owner
	 * @throws IllegalArgumentException if comp is not null and does not
	 * implement Includer
	 * @throws IllegalStateException if called when there is no current execution
	 * @since 5.0.0
	 */
	public Component setOwner(Component comp);

	/** Returns if this component needs to be redrawn.
	 * <p>Note:
	 * <ol>
	 * <li>It always returns true if the current execution is not an
	 * asynchronous update.</li>
	 * <li>If its parent is invalidated, this component will be redrawn
	 * too, but this method returns false since {@link #addInvalidate(Component)}
	 * was not called against this component.</li>
	 * </ol>
	 * @param comp the component to test
	 * @return whether the component needs to be redrawn
	 * @since 3.0.5
	 */
	public boolean isInvalidated(Component comp);

	/** Invalidates the page to cause all of its components to redraw.
	 *
	 * @param page the page to invalidate
	 * @throws IllegalArgumentException if page is null
	 */
	public void addInvalidate(Page page);

	/** Invalidates a component to cause redrawing.
	 * Called when {@link Component#invalidate} is called.
	 *
	 * @param comp the component to invalidate
	 * @throws IllegalArgumentException if comp is null
	 */
	public void addInvalidate(Component comp);

	/** Smart-updates a property of the peer widget.
	 *
	 * @param append whether to append the updates of properties with the same
	 * name. If false, only the last value of the same property will be sent
	 * to the client.
	 * @param comp the component whose peer widget is updated
	 * @param attr the name of the property to update
	 * @param value the new value of the property
	 * @since 5.0.2
	 */
	public void addSmartUpdate(Component comp, String attr, Object value, boolean append);

	/**
	 * Adds a smart update that will be executed at the given priority.
	 * The higher priority, the earlier the update is executed.
	 * If {@link #addSmartUpdate(Component, String, Object, boolean)}
	 * is invoked, the priority is assumed to 0.
	 *
	 * <p>If the priority is the same, the update is executed in the order
	 * of first-in-first out. You rarely need to control the sequence, unless
	 * the update is used to instantiate client-side widgets that other
	 * updates might depend on. In this case, it is suggested to
	 * specify the priority as 10000 (and not to use priority higher than
	 * 10000 for other situation).
	 * @param comp the component whose peer widget is updated
	 * @param attr the name of the property to update
	 * @param value the new value of the property
	 * @param priority the priority; the higher, the earlier it is executed
	 * @since 6.0.0
	 */
	public void addSmartUpdate(Component comp, String attr, Object value, int priority);

	/**
	 * Clears all existing smart updates that belong to the given component.
	 * @param comp the component whose smart updates are cleared
	 * @since 10.0.0
	 */
	public void clearSmartUpdate(Component comp);

	/** Adds a response directly by using {@link AuResponse#getOverrideKey}
	 * as the override key.
	 * In other words, it is the same as <code>addResponse(resposne.getOverrideKey(), response)</code>
	 *
	 * <p>If the response is component-dependent, {@link AuResponse#getDepends}
	 * must return a component. And, if the component is removed, the response
	 * is removed, too.
	 * @param response the response to send to the client
	 * @since 5.0.2
	 * @see #addResponse(String, AuResponse)
	 */
	public void addResponse(AuResponse response);

	/** Adds a response which will be sent to client at the end
	 * of the execution.
	 * Called by {@link org.zkoss.zk.ui.AbstractComponent#response}.
	 *
	 * <p>Note: {@link Execution#addAuResponse} is a shortcut to this method,
	 * and it is used by application developers.
	 *
	 * <p>If {@link AuResponse#getDepends} is not null, the response
	 * depends on the returned component. In other words, the response
	 * is removed if the component is removed.
	 * If it is null, the response is component-independent.
	 *
	 * @param key could be anything. If null, the response is appended.
	 * If not null, the second invocation of this method
	 * in the same execution with the same key and the same depends ({@link AuResponse#getDepends})
	 * will override the previous one.
	 * @param response the response to send to the client
	 * @see #addResponse(AuResponse)
	 */
	public void addResponse(String key, AuResponse response);

	/** Adds a response with the given priority.
	 * The higher priority, the earlier the update is executed.
	 * The priority of {@link #addResponse(String, AuResponse)}
	 *  and {@link #addResponse(AuResponse)} is assumed to be 0.
	 * <p>If the priority is the same, the update is executed in the order
	 * of first-in-first out.
	 * @param key could be anything. If null, the response is appended.
	 * @param response the response to send to the client
	 * @param priority the priority; the higher, the earlier it is executed
	 * @since 6.0.1
	 */
	public void addResponse(String key, AuResponse response, int priority);

	/** Called to update (redraw) a component, when a component is moved.
	 * If a component's page or parent is changed, this method need to be
	 * called only once for the top one.
	 *
	 * @param comp the component that was moved
	 * @param oldparent the parent before moved
	 * @param oldpg the page before moved
	 * @param newpg the page after moved
	 * @throws IllegalArgumentException if comp is null
	 */
	public void addMoved(Component comp, Component oldparent, Page oldpg, Page newpg);

	/** Called before changing the component's UUID.
	 * @param comp the component whose UUID is about to change
	 * @throws IllegalArgumentException if comp is null
	 * @since 5.0.3
	 */
	public void addUuidChanged(Component comp);

	/** Creates components specified in the given page definition.
	 * Called when a new page is creates.
	 *
	 * @param exec the current execution
	 * @param pagedef the page definition to create components from
	 * @param page the new page
	 * @param out the output to write the rendered page to
	 * @throws IOException if failed to write to the output
	 */
	public void execNewPage(Execution exec, PageDefinition pagedef, Page page, Writer out) throws IOException;

	/** Invoke {@link Richlet#service}, when a new page is creates upon
	 * visiting a richlet.
	 *
	 * @param exec the current execution
	 * @param richlet the richlet to invoke
	 * @param page the new page
	 * @param out the output to write the rendered page to
	 * @throws IOException if failed to write to the output
	 */
	public void execNewPage(Execution exec, Richlet richlet, Page page, Writer out) throws IOException;

	/** Reuse the desktop and generate the output.
	 * @param exec the current execution
	 * @param page the page to render
	 * @param out the output to write the rendered page to
	 * @throws IOException if failed to write to the output
	 * @since 5.0.0
	 */
	public void recycleDesktop(Execution exec, Page page, Writer out) throws IOException;

	/** Executes an asynchronous update to a component (or page).
	 * It is the same as execUpdate(exec, requests, null, out).
	 *
	 * <p>Note: the output must be XML and UTF-8.
	 *
	 * @param requests a list of {@link AuRequest}.
	 * @param exec the current execution
	 * @param out the writer to write the response to
	 * @throws IOException if failed to write to the output
	 */
	public void execUpdate(Execution exec, List<AuRequest> requests, AuWriter out) throws IOException;

	/** Activates an execution that will allow developers to update
	 * the state of components.
	 * <p>It is designed to implement {@link org.zkoss.zkplus.embed.Bridge}.
	 *
	 * @param exec the current execution
	 * @return a context that shall be passed to {@link #finishUpdate}.
	 * @throws IOException if failed to start the update
	 * @since 5.0.5
	 * @see #finishUpdate
	 * @see #closeUpdate
	 */
	public Object startUpdate(Execution exec) throws IOException;

	/** Finishes the update and returns the result in an array of JSON object.
	 * Notice it does not deactivate the execution. Rather, the caller
	 * has to invoke {@link #closeUpdate}.
	 * <p>It is designed to implement {@link org.zkoss.zkplus.embed.Bridge}.
	 *
	 * @param ctx the context returned by the previous call to {@link #startUpdate}
	 * @return the result in an array of JSON objects
	 * @throws IOException if failed to finish the update
	 * @since 5.0.5
	 * @see #startUpdate
	 * @see #closeUpdate
	 */
	public JSONArray finishUpdate(Object ctx) throws IOException;

	/** Finishes the update and returns the result in an array of JSON object.
	 * Notice it does not deactivate the execution. Rather, the caller
	 * has to invoke {@link #closeUpdate}.
	 * <p>It is designed to implement {@link org.zkoss.zkplus.embed.Bridge}.
	 *
	 * @param ctx the context returned by the previous call to {@link #startUpdate}
	 * @param errs the collection of errors if any.
	 * @return the result in an array of JSON objects
	 * @throws IOException if failed to finish the update
	 * @since 10.0.0
	 * @see #finishUpdate(Object)
	 */
	public JSONArray finishUpdate(Object ctx, List<Throwable> errs) throws IOException;

	/** Deactivates the execution and cleans up.
	 * <p>It is designed to implement {@link org.zkoss.zkplus.embed.Bridge}.
	 * @param ctx the context returned by the previous call to {@link #startUpdate}
	 * @throws IOException if failed to close the update
	 * @since 5.0.5
	 * @see #startUpdate
	 * @see #finishUpdate
	 */
	public void closeUpdate(Object ctx) throws IOException;

	/** Executes the recovering.
	 *
	 * @param exec the current execution
	 * @param failover the failover manager that recovers the desktop
	 */
	public void execRecover(Execution exec, FailoverManager failover);

	/** Creates components from the specified page and definition.
	 * It can be called when {@link #execNewPage} or {@link #execUpdate}
	 * was called.
	 * It assumes the execution is already locked to this desktop.
	 *
	 * <p>Note: if both page and parent are null, the created components
	 * don't belong to any page/parent.
	 *
	 * @param exec the execution (never null).
	 * @param pagedef the page definition (never null).
	 * @param page the page. Ignored if parent is specified and
	 * parent's page is not null (parent's page will be used).
	 * If both page and parent are null, the created components won't belong
	 * to any page.
	 * @param parent the parent component, or null if no parent component.
	 * If parent is specified, page is ignored.
	 * @param insertBefore the sibling component that new components will be
	 * inserted before. Ignored if null (i.e., append as last children).
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @param arg a map of parameters that is accessible by the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return the components being created.
	 * @since 6.0.0
	 */
	public Component[] createComponents(Execution exec, PageDefinition pagedef, Page page, Component parent,
			Component insertBefore, VariableResolver resolver, Map<?, ?> arg);

	/** Sends a temporary redirect response to the client using the specified
	 * redirect location URL.
	 *
	 * <p>After calling this method, the caller shall end the processing
	 * immediately (by returning). All pending requests and events will
	 * be dropped.
	 *
	 * @param uri the URI to redirect to, or null to reload the same page
	 * @param target the new target, or null to denote the same browser window
	 */
	public void sendRedirect(String uri, String target);

	/** Aborts the current execution.
	 * if not null, it means the current execution is aborting
	 *
	 * <p>Note: if setAbortingReason is ever set with non-null, you
	 * CANNOT set it back to null.
	 *
	 * <p>After call this method, you shall not keep processing the page
	 * because the rendering is dropped and the client is out-of-sync
	 * with the server.
	 *
	 * @param aborting the aborting reason.
	 */
	public void setAbortingReason(AbortingReason aborting);

	/** Suspends the current processing of an event and wait until the
	 * other thread invokes {@link #notify(Object)}, {@link #notifyAll(Object)},
	 * {@link #notify(Desktop, Object)} or {@link #notifyAll(Desktop, Object)}
	 * for the specified object.
	 *
	 * <p>It can only be called when the current thread is processing an event.
	 * And, when called, the current processing is suspended and ZK continues
	 * to process the next event and finally render the result.
	 *
	 * <p>It is typical use to implement a modal dialog where it won't return
	 * until the modal dialog ends.
	 *
	 * @param obj any non-null object to identify what to wait, such that
	 * {@link #notify(Object)} and {@link #notify(Desktop, Object)} knows
	 * which object to notify.
	 * @exception UiException if it is called not during event processing.
	 * @exception SuspendNotAllowedException if there are too many suspended
	 * exceptions.
	 * Deployers can control the maximal allowed number of suspended exceptions
	 * by specifying <code>max-suspended-thread</code> in <code>zk.xml</code>,
	 * or invoking {@link org.zkoss.zk.ui.util.Configuration#setMaxSuspendedThreads}.
	 * @throws InterruptedException if the thread is interrupted
	 */
	public void wait(Object obj) throws InterruptedException, SuspendNotAllowedException;

	/** Wakes up a single event processing thread that is waiting on the
	 * specified object.
	 *
	 * <p>Unlike {@link #notify(Desktop, Object)}, this method can be invoked only
	 * if the same desktop is locked for processing requests.
	 *
	 * @param obj any non-null object to identify what to notify. It must be
	 * same object passed to {@link #wait}.
	 * @see #notify(Desktop, Object)
	 * @see #notifyAll(Object)
	 * @exception UiException if it is called not during event processing.
	 */
	public void notify(Object obj);

	/** Wakes up a single event processing thread for the specified desktop
	 * that is waiting on the specified object.
	 *
	 * <p>Unlike {@link #notify(Object)}, this method can be called any time.
	 * It is designed to let working threads resume an event processing
	 * thread.
	 *
	 * <p>Notice: if this method is NOT called in an event processing thread,
	 * the resumed thread won't execute until the next request is received.
	 * To enforce it happen, you might use the timer component (found in ZUL).
	 *
	 * @param desktop the desktop which the suspended thread is processing.
	 * It must be the same desktop of the suspended thread.
	 * @param obj any non-null object to identify what to notify. It must be
	 * same object passed to {@link #wait}.
	 * @see #notify(Object)
	 * @see #notifyAll(Desktop, Object)
	 */
	public void notify(Desktop desktop, Object obj);

	/** Wakes up all event processing thread that are waiting on the
	 * specified object.
	 *
	 * <p>Unlike {@link #notify(Desktop, Object)}, this method can be invoked only
	 * if the same desktop is locked for processing requests.
	 *
	 * @param obj any non-null object to identify what to notify. It must be
	 * same object passed to {@link #wait}.
	 * @see #notify(Desktop, Object)
	 * @see #notifyAll(Object)
	 * @exception UiException if it is called not during event processing.
	 */
	public void notifyAll(Object obj);

	/** Wakes up all event processing threads for the specified desktop
	 * that are waiting on the specified object.
	 *
	 * <p>Unlike {@link #notifyAll(Object)}, this method can be called any time.
	 * It is designed to let working threads resume an event processing
	 * thread.
	 *
	 * <p>If this method is NOT called in an event processing thread,
	 * the resumed thread won't execute until the next request is received.
	 * To enforce it happen, you might use the timer component (found in ZUL).
	 *
	 * @param desktop the desktop which the suspended thread is processing.
	 * It must be the same desktop of the suspended thread.
	 * @param obj any non-null object to identify what to notify. It must be
	 * same object passed to {@link #wait}.
	 * @see #notify(Object)
	 * @see #notifyAll(Desktop, Object)
	 */
	public void notifyAll(Desktop desktop, Object obj);

	/** Activates an execution such that you can access a component.
	 * You must call {@link #deactivate} in the finally clause.
	 *
	 * <p>Note: you RARELY need to invoke this method because {@link #execNewPage}
	 * and {@link #execUpdate} will activate and deactivate automatically.
	 *
	 * <p>Note: this method can be called only when processing a client request
	 * (e.g., HTTP) other than creating a new page and processing async-update.
	 *
	 * <p>Also, even if you use this method to grant the right to access
	 * components of the specified page, don't post events, create, remove,
	 * invalidate and do any smart updates. In other words, READ ONLY.
	 *
	 * @param exec the execution to activate
	 */
	public void activate(Execution exec);

	/** Activates an execution such that you can access a component.
	 * Unlike {@link #activate(Execution)}, you could specify an amount of
	 * time (timeout), and it returns false if it takes longer than the given
	 * amount of time before granted.
	 * @param timeout the number of milliseconds to wait before giving up.
	 * It is ignored if negative, i.e., it waits until granted if negative.
	 * @param exec the execution to activate
	 * @return whether the activation succeeds
	 * @since 5.0.6
	 */
	public boolean activate(Execution exec, int timeout);

	/** Deactivates an execution, such that other threads could activate
	 * and access components.
	 *
	 * @param exec the execution to deactivate
	 */
	public void deactivate(Execution exec);

	/** Activates and prepare for asynchronous update
	 * @param exec the execution to activate
	 * @since 3.5.0
	 */
	public void beginUpdate(Execution exec);

	/** Executes posted events, deactivate and ends the asynchronous update.
	 *
	 * @param exec the execution to end
	 * @throws IOException if failed to process the posted events or write the output
	 * @since 5.0.0
	 */
	public void endUpdate(Execution exec) throws IOException;

	/** Retrieve the native content for a property of the specified component.
	 * The native content is a value of a property that is represented
	 * by a XML fragment (actually {@link org.zkoss.zk.ui.metainfo.NativeInfo}).
	 *
	 * <p>Example:
	 * <pre><code>&lt;html&gt;
	 * &lt;attribute name="content"&gt;
	 *  &lt;br/&gt;
	 * &lt;/attribute&gt;
	 *&lt;/html&gt;</code></pre>
	 *
	 * @param comp the component that the native content will be assigned to.
	 * It is the object that the self variable is assigned when evaluating
	 * EL expressions.
	 * @param children a list of {@link org.zkoss.zk.ui.metainfo.NativeInfo},
	 * {@link org.zkoss.zk.ui.metainfo.TextInfo} and others.
	 * This method evaluates them one-by-one and returns the result
	 * which is the value that will be assigned.
	 * @param helper the helper used to generate the content.
	 * @return the evaluated native content
	 * @see org.zkoss.zk.ui.metainfo.Property
	 * @since 3.5.0
	 */
	public String getNativeContent(Component comp, List<NodeInfo> children, Native.Helper helper);

	/** Returns if any suspended event processing thread in the
	 * whole system.
	 *
	 * @return whether there is any suspended event processing thread
	 */
	public boolean hasSuspendedThread();

	/** Returns a collection of suspended event processing threads
	 * belonging to the specified desktop,
	 * or empty if no suspended thread at all.
	 *
	 * <p>An event processing thread is an instance of
	 * {@link EventProcessingThread}
	 *
	 * @param desktop the desktop that the suspended event processing
	 * threads belong to (never null).
	 * @return a collection of the suspended threads, or an empty collection if none
	 */
	public Collection<EventProcessingThread> getSuspendedThreads(Desktop desktop);

	/** Ceases the specified event thread.
	 *
	 * @param desktop which desktop the event thread belongs to
	 * @param cause an arbitrary text to describe the cause.
	 * It will be the message of the thrown InterruptedException.
	 * @param evtthd the suspended event processing thread to cease
	 * @return true if the event processing thread is ceased successfully;
	 * false if no such thread or it is not suspended.
	 */
	public boolean ceaseSuspendedThread(Desktop desktop, EventProcessingThread evtthd, String cause);

	/** Sets whether to disable the update of the client widget.
	 * By default, if a component is attached to a page, modifications that
	 * change the visual representation will be sent to the client to
	 * ensure the consistency.
	 *
	 * @param comp the component
	 * @param disable whether to disable the update of the client widget
	 * @return whether it has been disabled before this invocation, i.e.,
	 * the previous disable status
	 * @since 3.6.2
	 */
	public boolean disableClientUpdate(Component comp, boolean disable);
}
