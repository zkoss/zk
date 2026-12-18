/* Execution.java

	Purpose:
		
	Description:
		
	History:
		Fri Jun  3 17:55:01     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.security.Principal;
import java.util.Date;
import java.util.Map;

import javax.servlet.ServletContext;
import javax.servlet.ServletRequest;

import org.zkoss.idom.Document;
import org.zkoss.util.resource.Locator;
import org.zkoss.web.servlet.Servlets;
import org.zkoss.xel.ExpressionFactory;
import org.zkoss.xel.VariableResolver;
import org.zkoss.zk.au.AuResponse;
import org.zkoss.zk.au.http.AuRedirect;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.ext.Scope;
import org.zkoss.zk.ui.metainfo.LanguageDefinition;
import org.zkoss.zk.ui.metainfo.PageDefinition;
import org.zkoss.zk.xel.Evaluator;

/**
 * An execution of a client request (e.g., ServletRequest).
 * When a request is sent from a client, the server constructs
 * an {@link Execution}
 * object to hold the execution-relevant information, and then serves the request
 * through this execution. It gives access to the request (such as
 * {@link #getParameter}), the desktop being served ({@link #getDesktop}),
 * and the creation of components from ZUML ({@link #createComponents(String, Component, Map)}).
 *
 * <p>Use {@link Executions#getCurrent} to get the current execution; it is
 * null in a working thread.
 *
 * <p>A client request, e.g., HttpServletRequest, might consist of
 * multiple ZK requests ({@link org.zkoss.zk.au.AuRequest}).
 * However, these ZK requests
 * must target the pages ({@link Page}) of the same desktop.
 *
 * <p>Because a request might come from HTTP or another protocol, Execution
 * also serves as an isolation layer.
 *
 * @author tomyeh
 * @see Page
 */
public interface Execution extends Scope {
	/** Returns the desktop associated with this execution.
	 * Each execution is against exactly one desktop.
	 *
	 * @return the desktop this execution is against
	 */
	public Desktop getDesktop();

	/** Returns the session this execution belongs to.
	 * @return the session this execution belongs to
	 * @since 5.0.0
	 */
	public Session getSession();

	/** Returns whether this execution is an asynchronous update for the
	 * specified page (through ZK Update Engine).
	 *
	 * @param page the page to check, or null to check whether this execution is
	 * caused by an AU request
	 * @return whether the specified page is being asynchronously updated
	 * by this execution.
	 * If the specified page is null, this method returns
	 * whether this execution is caused by an asynchronous update
	 * (i.e., caused by an AU request).
	 */
	public boolean isAsyncUpdate(Page page);

	/** Returns an array of String objects containing all of the values
	 * the given request parameter has, or null if the parameter does not exist.
	 *
	 * @param name the parameter name
	 * @return all the values of the parameter, or null if it does not exist
	 */
	public String[] getParameterValues(String name);

	/** Returns the value of a request parameter as a String,
	 * or null if the parameter does not exist.
	 * If the parameter has multiple values, the first one is returned.
	 *
	 * @param name the parameter name
	 * @return the value of the parameter (the first one if it has multiple
	 * values), or null if it does not exist
	 */
	public String getParameter(String name);

	/** Returns a map of the parameters of this request.
	 * Request parameters are extra information sent with the request.
	 *
	 * @return a map from the parameter names to their values
	 */
	public Map<String, String[]> getParameterMap();

	/** Returns the evaluator (never null).
	 * It is usually used to parse an expression into an {@link org.zkoss.xel.Expression},
	 * or with {@link org.zkoss.zk.xel.ExValue},
	 * to improve performance.
	 *
	 * @param page the page that this evaluator is associated with.
	 * If null, the current page and then the first page is assumed.
	 * @param expfcls the implementation of {@link ExpressionFactory},
	 * or null to use the default ({@link org.zkoss.zk.ui.util.Configuration#getExpressionFactoryClass}).
	 * @return the evaluator of the page, never null
	 * @since 3.0.0
	 */
	public Evaluator getEvaluator(Page page, Class<? extends ExpressionFactory> expfcls);

	/** Returns the evaluator of this execution.
	 * It is a shortcut of {@code getEvaluator(comp != null ? comp.getPage() : null, expfcls)}.
	 *
	 * @param comp the component to retrieve the page for the evaluator
	 * @param expfcls the implementation of {@link ExpressionFactory},
	 * or null to use the default ({@link org.zkoss.zk.ui.util.Configuration#getExpressionFactoryClass}).
	 * @return the evaluator of the component's page, never null
	 * @since 3.0.0
	 */
	public Evaluator getEvaluator(Component comp, Class<? extends ExpressionFactory> expfcls);

	/** Evaluates the specified expression with {@link #getVariableResolver}
	 * and {@link Page#getFunctionMapper} of the page of the specified
	 * component.
	 *
	 * <p>The function mapper is retrieved from the function mapper of the
	 * component's page ({@link Page#getFunctionMapper}).
	 * If the component is null or does not belong to any page, the current
	 * page, if any, is used to retrieve the mapper.
	 *
	 * <p>For better performance, you can use the instance returned by
	 * {@link #getEvaluator} to parse and cache the parsed expression.
	 * {@link org.zkoss.zk.xel.ExValue} is a utility class to simplify
	 * the task.
	 *
	 * @param comp used as the self variable and to retrieve the function
	 * mapper. Ignored if null.
	 * @param expr the expression to evaluate, such as {@code "${self.id}"}
	 * @param expectedType the type that the result is coerced to
	 * @return the result of the evaluation, coerced to expectedType
	 * @see #getVariableResolver
	 * @see #getEvaluator
	 */
	public Object evaluate(Component comp, String expr, Class<?> expectedType);

	/** Evaluates the specified expression with {@link #getVariableResolver}
	 * and {@link Page#getFunctionMapper} of the specified
	 * page.
	 *
	 * <p>The function mapper is retrieved from the page's function
	 * mapper ({@link Page#getFunctionMapper}).
	 * If the page is null, the current page, if any, is used to retrieve
	 * the mapper.
	 *
	 * <p>For better performance, you can use the instance returned by
	 * {@link #getEvaluator} to parse and cache the parsed expression.
	 * {@link org.zkoss.zk.xel.ExValue} is a utility class to simplify
	 * the task.
	 *
	 * @param page used as the self variable and to retrieve the function
	 * mapper. Ignored if null.
	 * @param expr the expression to evaluate
	 * @param expectedType the type that the result is coerced to
	 * @return the result of the evaluation, coerced to expectedType
	 * @see #getVariableResolver
	 * @see #getEvaluator
	 */
	public Object evaluate(Page page, String expr, Class<?> expectedType);

	/** Returns the variable resolver for this execution, or null if not
	 * available.
	 *
	 * <p>Note: the resolver is similar to PageContext's if this execution
	 * is caused by an HTTP request.
	 * @return the variable resolver of this execution, or null if not available
	 * @see #evaluate(Component,String,Class)
	 */
	public VariableResolver getVariableResolver();

	/** Adds a variable resolver that will be used to resolve a variable
	 * (by {@link #getVariableResolver}).
	 *
	 * <p>The newly added variable resolver is called first, so it has a higher
	 * priority than the previously added variable resolvers.
	 * In addition, the priority of a variable resolver added with this method
	 * is higher than the variable resolvers added to a page
	 * ({@link Page#addVariableResolver}).
	 * However, its priority is lower than the attributes defined in the execution and
	 * components.
	 *
	 * <p>Notice that {@link #getVariableResolver} returns the variable resolver
	 * used to evaluate EL expressions. It
	 * resolves all built-in names and all custom variable resolvers.
	 * It is not one of the variable resolvers added by this method.
	 *
	 * @param resolver the variable resolver to add
	 * @return whether the resolver is added successfully.
	 * Note: if the resolver was added before, it won't be added again
	 * and this method returns false.
	 * @since 6.0.0
	 */
	public boolean addVariableResolver(VariableResolver resolver);

	/** Removes a variable resolver that was added by {@link #addVariableResolver}.
	 *
	 * @param resolver the variable resolver to remove
	 * @return false if the resolver was not added before.
	 * @since 6.0.0
	 */
	public boolean removeVariableResolver(VariableResolver resolver);

	/** Returns whether the specified variable resolver has been registered.
	 * @param resolver the variable resolver to look for
	 * @return whether the resolver has been registered
	 * @see #addVariableResolver
	 * @since 6.0.0
	 */
	public boolean hasVariableResolver(VariableResolver resolver);

	/** Returns whether any instance of the given class has been registered
	 * as a variable resolver.
	 * @param cls the class of the variable resolver to look for
	 * @return whether any instance of the class has been registered
	 * @since 6.0.1
	 */
	public boolean hasVariableResolver(Class<? extends VariableResolver> cls);

	/** Queues an event to this execution.
	 * In other words, the event is placed in the event queue, and it is
	 * processed after the current event (if any) is processed.
	 *
	 * <p>The priority of the event is assumed to be 0. Refer to
	 * {@link #postEvent(int, Event)} for more information.
	 * @param evt the event to queue
	 * @see #postEvent(int, Event)
	 * @see #postEvent(int, Component, Event)
	 */
	public void postEvent(Event evt);

	/** Queues an event with the specified priority to this execution.
	 * In other words, the event is placed in the event queue
	 * with the specified priority.
	 *
	 * <p>The event will be sent to the component specified in {@link Event#getTarget}.
	 * If {@link Event#getTarget} is null, it means broadcast, i.e.,
	 * all root components will receive this event.
	 * If you prefer a different target, you could use {@link #postEvent(int, Component, Event)}
	 * instead.
	 *
	 * <p>The posted events are processed from the higher priority to the
	 * lower one. If two events are posted with the same priority,
	 * the one posted earlier is processed earlier
	 * (first-in-first-out).
	 *
	 * <p>The priority of an event posted by {@link #postEvent(Event)} is
	 * 0.
	 * Applications shall not use a priority higher than 10,000 or
	 * lower than -10,000, since they are reserved for component
	 * development.
	 *
	 * @param priority the priority of the event. The default priority is 0
	 * and the higher value means higher priority.
	 * @param evt the event to queue
	 * @see #postEvent(int, Component, Event)
	 * @since 3.0.7
	 */
	public void postEvent(int priority, Event evt);

	/** Queues the given event for the specified target to this execution.
	 * The target could be different from {@link Event#getTarget}.
	 * @param priority the priority of the event. The default priority is 0
	 * and the higher value means higher priority.
	 * @param realTarget the target component that will receive the event.
	 * If null, it means broadcast, i.e., all root components will receive
	 * this event.
	 * <br>Notice that {@code postEvent(n, event)} is the same as
	 * {@code postEvent(n, event.getTarget(), event)},
	 * but different from {@code postEvent(n, null, event)}.
	 * @param evt the event to queue
	 * @since 5.0.7
	 */
	public void postEvent(int priority, Component realTarget, Event evt);

	/** A mode of {@link #include(Writer, String, Map, int)} and
	 * {@link #forward(Writer, String, Map, int)}: the value in params
	 * overwrites the one in the URI if both contain the same parameter.
	 */
	public static final int OVERWRITE_URI = Servlets.OVERWRITE_URI;
	/** A mode of {@link #include(Writer, String, Map, int)} and
	 * {@link #forward(Writer, String, Map, int)}: the value in params
	 * is ignored if both the URI and params contain the same parameter.
	 */
	public static final int IGNORE_PARAM = Servlets.IGNORE_PARAM;
	/** A mode of {@link #include(Writer, String, Map, int)} and
	 * {@link #forward(Writer, String, Map, int)}: if both the URI and params
	 * contain the same parameter, both values appear in the final query string.
	 */
	public static final int APPEND_PARAM = Servlets.APPEND_PARAM;
	/** A mode of {@link #include(Writer, String, Map, int)} and
	 * {@link #forward(Writer, String, Map, int)}: the params are passed
	 * through the request attribute called arg, instead of the query string.
	 */
	public static final int PASS_THRU_ATTR = Servlets.PASS_THRU_ATTR;

	/** Includes a page.
	 *
	 * @param writer the output to write. If null, the response's default
	 * writer is used.
	 * @param page the URI of the page to include; must not be null
	 * @param params the parameters to pass to the page; ignored if null
	 * @param mode one of {@link #OVERWRITE_URI}, {@link #IGNORE_PARAM},
	 * {@link #APPEND_PARAM} and {@link #PASS_THRU_ATTR}.
	 * {@link #PASS_THRU_ATTR} passes params through a request attribute whenever
	 * params is not empty. The other three define how to handle the case where
	 * both the URI and params contain the same parameter, so they matter only if
	 * the URI contains a query string and params is not empty.
	 * @throws IOException if an I/O error occurs while including the page
	 */
	public void include(Writer writer, String page, Map<String, ?> params, int mode) throws IOException;

	/** Includes a page. A shortcut of {@code include(null, page, null, 0)}.
	 *
	 * @param page the URI of the page to include; must not be null
	 * @throws IOException if an I/O error occurs while including the page
	 */
	public void include(String page) throws IOException;

	/** Forwards to another page.
	 *
	 * <p>Note: this method can be called only when loading a page.
	 * Use {@link #sendRedirect(String)} instead if you want to change
	 * to another desktop when processing a request from the client.
	 *
	 * <p>The execution becomes voided ({@link #isVoided}) after this method
	 * is called.
	 *
	 * @param writer the output to write. If null, the response's default
	 * writer is used.
	 * @param page the URI of the page to forward to; must not be null
	 * @param params the parameters to pass to the page; ignored if null
	 * @param mode one of {@link #OVERWRITE_URI}, {@link #IGNORE_PARAM},
	 * {@link #APPEND_PARAM} and {@link #PASS_THRU_ATTR}.
	 * {@link #PASS_THRU_ATTR} passes params through a request attribute whenever
	 * params is not empty. The other three define how to handle the case where
	 * both the URI and params contain the same parameter, so they matter only if
	 * the URI contains a query string and params is not empty.
	 * @exception IllegalStateException if it is called when processing an
	 * asynchronous update (an AU request)
	 * @throws IOException if an I/O error occurs while forwarding
	 */
	public void forward(Writer writer, String page, Map<String, ?> params, int mode) throws IOException;

	/** Forwards to another page. A shortcut of {@code forward(null, page, null, 0)}.
	 *
	 * @param page the URI of the page to forward to; must not be null
	 * @throws IOException if an I/O error occurs while forwarding
	 */
	public void forward(String page) throws IOException;

	/** Locates a page based on the current Locale. It never returns null.
	 *
	 * <p>If a URI contains "*", it will be replaced with a proper Locale.
	 * For example, if the current Locale is zh_TW and the resource is
	 * named "ab*.cd", then it searches "ab_zh_TW.cd", "ab_zh.cd" and
	 * then "ab.cd", until any of them is found.
	 *
	 * <blockquote>Note: "*" must be right before ".", or the last character.
	 * For example, "ab*.cd" and "ab*" are both correct, while
	 * "ab*cd" and "ab*\/cd" are ignored.</blockquote>
	 *
	 * <p>If a URI contains two "*", the first "*" will be replaced with
	 * a browser code and the second with a proper locale.
	 * The browser code depends on the browser
	 * the user uses to visit the website:
	 * "saf" for Safari, "opr" for Opera, and "moz" for all others.
	 * Thus, in the above example, if the resource is named "ab**.cd"
	 * and Firefox is used, then it searches "abmoz_zh_TW.cd", "abmoz_zh.cd"
	 * and then "abmoz.cd", until any of them is found.
	 *
	 * <p>Note: it assumes the path is in the form name_lang_cn_var.ext, where
	 * ".ext" is optional. For example, my_zh_tw.html.jsp.
	 *
	 * <p>If a URI starts with "~./", the resource is assumed to be from
	 * the class path.
	 *
	 * @param path the page path excluding servlet name. It is OK to have
	 * the query string. It might contain "*" for current browser code and Locale.
	 * @return the path that matches the wildcard; {@code path}, otherwise
	 * @since 3.6.3
	 */
	public String locate(String path);

	/** Returns whether the execution is voided.
	 * By voided we mean ZK Loader shall stop evaluating a ZUML document,
	 * since the request will be taken over by another servlet
	 * or redirected to another page.
	 * The execution shall not do anything more. In other words,
	 * the execution is voided and won't generate any output.
	 *
	 * <p>The common cause of being voided is the invocation of
	 * {@link #forward}.
	 *
	 * @return whether the execution is voided
	 * @since 2.4.0
	 * @see #setVoided
	 */
	public boolean isVoided();

	/** Sets whether the execution is voided.
	 *
	 * <p>If you invoke {@link #forward}, this method is called automatically
	 * with true. Thus, you rarely need to invoke this method, unless
	 * you forward to another servlet by use of {@code javax.servlet.RequestDispatcher}
	 * directly.
	 *
	 * <p>The other case to invoke this method is if you'd like to redirect
	 * to another page (by specifying the refresh header).
	 *
	 * <p>If the ZK page has already been created, this method throws
	 * an IllegalStateException, i.e., you cannot invoke this method in
	 * {@link org.zkoss.zk.ui.util.Composer#doAfterCompose(Component)} (since 6.5.5).
	 *
	 * @param voided whether the execution is voided
	 * @since 2.4.1
	 * @see #isVoided
	 */
	public void setVoided(boolean voided);

	/** Returns whether this execution is included by another page.
	 *
	 * @return whether this execution is included by another page
	 */
	public boolean isIncluded();

	/** Returns whether the execution is forwarded from another page.
	 * @return whether this execution is forwarded from another page
	 * @since 2.4.0
	 */
	public boolean isForwarded();

	/** Converts the specified URI to an absolute URI, if the URI is relative,
	 * unless skipInclude is true and the current execution is included
	 * ({@link #isIncluded}).
	 * A relative URI is prefixed with the current directory
	 * ({@link Desktop#getCurrentDirectory}).
	 *
	 * <p>Note: an asynchronous update is processed by the update servlet.
	 * It is different from the servlet for rendering the ZUML page.
	 * In other words, a relative URI won't be interpreted correctly,
	 * so you have to invoke this method to convert it if necessary.
	 *
	 * <p>In addition, RequestDispatcher.include doesn't handle relative URIs
	 * well.
	 *
	 * @param uri the URI to convert
	 * @param skipInclude whether not to convert to an absolute URI if
	 * the current page is included by another page.
	 * If you are not sure, specify false.
	 * @return the absolute URI, or uri itself if it is not converted
	 */
	public String toAbsoluteURI(String uri, boolean skipInclude);

	/** Encodes a URL.
	 *
	 * <p>It resolves "*" contained in the URI, if any, to the proper Locale
	 * and the browser code.
	 * Refer to {@link Servlets#locate(ServletContext, ServletRequest, String, Locator)}
	 * for details.
	 *
	 * <p>In addition, if the URI starts with "/", the context path is prefixed,
	 * and then it is encoded by the servlet response
	 * ({@code HttpServletResponse.encodeURL}), which might append the session ID.
	 * An empty or null URI is returned as is.
	 *
	 * @param uri the URI to encode
	 * @return the encoded URL
	 */
	public String encodeURL(String uri);

	/** Returns a {@link Principal} object containing the name of the
	 * current authenticated user.
	 * If the user has not been authenticated, the method returns null.
	 *
	 * @return the principal of the authenticated user, or null if the user has not
	 * been authenticated
	 */
	public Principal getUserPrincipal();

	/** Returns a boolean indicating whether the authenticated user is
	 * included in the specified logical "role". Roles and role membership
	 * can be defined using deployment descriptors.
	 * If the user has not been authenticated, the method returns false.
	 *
	 * @param role a String specifying the name of the role
	 * @return whether the authenticated user is in the role; false if the user
	 * has not been authenticated
	 */
	public boolean isUserInRole(String role);

	/** Returns the login of the user making this request, if the user has
	 * been authenticated, or null if the user has not been authenticated.
	 * Whether the user name is sent with each subsequent request depends on
	 * the browser and type of authentication.
	 *
	 * @return the login of the user, or null if the user has not been authenticated
	 */
	public String getRemoteUser();

	/** Returns the fully qualified name of the client or the last proxy
	 * that sent the request.
	 * If the engine cannot or chooses not to resolve the host name
	 * (to improve performance), this method returns the dotted-string form of
	 * the IP address.
	 *
	 * @return the host name, or the IP address, of the client or last proxy
	 */
	public String getRemoteHost();

	/** Returns the Internet Protocol (IP) address of the client or last
	 * proxy that sent the request.
	 *
	 * @return the IP address of the client or last proxy
	 */
	public String getRemoteAddr();

	/** Returns the host name of the server to which the request was sent.
	 * It is the value of the part before ":" in the Host header value, if any,
	 * or the resolved server name, or the server IP address.
	 *
	 * @return the host name of the server to which the request was sent
	 * @see #getLocalName
	 */
	public String getServerName();

	/** Returns the port number to which the request was sent.
	 * It is the value of the part after ":" in the Host header value, if any,
	 * or the server port where the client connection was accepted on.
	 *
	 * @return the port number to which the request was sent
	 * @see #getLocalPort
	 */
	public int getServerPort();

	/** Returns the host name of the Internet Protocol (IP) interface
	 * on which the request was received.
	 *
	 * <p>Note: it is the host name defined in the server. To retrieve the name
	 * in URL, use {@link #getServerName}.
	 *
	 * @return the host name of the interface on which the request was received
	 * @see #getServerName
	 */
	public String getLocalName();

	/** Returns the Internet Protocol (IP) address of the interface on which
	 * the request was received.
	 *
	 * @return the IP address of the interface on which the request was received
	 */
	public String getLocalAddr();

	/** Returns the Internet Protocol (IP) port number of the interface on which
	 * the request was received.
	 *
	 * @return the port number of the interface on which the request was received
	 * @see #getServerPort
	 */
	public int getLocalPort();

	/** Returns the name of the scheme used to make this request,
	 * for example, http, https, or ftp.
	 * Different schemes have different rules for constructing URLs,
	 * as noted in RFC 1738.
	 * @return the name of the scheme, such as http or https
	 * @since 3.5.0
	 */
	public String getScheme();

	/** Returns the portion of the request URI that indicates the context of
	 * the current execution. The path starts with a "/" character but does not end with
	 * a "/" character. For servlets in the default (root) context,
	 * this method returns "".
	 *
	 * <p>If the client is not using HTTP, this method returns "".
	 *
	 * @return the context path, or an empty string for the root context
	 * @see Page#getRequestPath
	 */
	public String getContextPath();

	/** Returns the page definition from the page file specified by a URI.
	 *
	 * <p>Implementation Notes: this method must invoke
	 * {@link org.zkoss.zk.ui.sys.UiFactory#getPageDefinition(org.zkoss.zk.ui.sys.RequestInfo, String)}.
	 *
	 * @param uri the URI of the page file. A relative URI is resolved
	 * against the current directory ({@link Desktop#getCurrentDirectory}).
	 * @return the page definition of the page file
	 * @exception UiException if the page is not found
	 *
	 * @see #getPageDefinitionDirectly(String, String)
	 * @see #getPageDefinitionDirectly(Document, String)
	 * @see #getPageDefinitionDirectly(Reader, String)
	 */
	public PageDefinition getPageDefinition(String uri);

	/** Converts the specified page content to a page definition.
	 *
	 * <p>Implementation Notes: this method must invoke
	 * {@link org.zkoss.zk.ui.sys.UiFactory#getPageDefinitionDirectly(org.zkoss.zk.ui.sys.RequestInfo, String, String)}.
	 *
	 * @param content the raw content of the page. It must be in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @return the page definition converted from the content
	 * @see #getPageDefinitionDirectly(Document, String)
	 * @see #getPageDefinitionDirectly(Reader, String)
	 * @see #getPageDefinition
	 */
	public PageDefinition getPageDefinitionDirectly(String content, String extension);

	/** Converts the specified page content, in DOM, to a page definition.
	 *
	 * @param content the raw content of the page in DOM.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @return the page definition converted from the DOM content
	 * @see #getPageDefinitionDirectly(String, String)
	 * @see #getPageDefinitionDirectly(Reader, String)
	 * @see #getPageDefinition
	 */
	public PageDefinition getPageDefinitionDirectly(Document content, String extension);

	/** Reads the raw content from a reader and converts it into
	 * a page definition.
	 *
	 * @param reader used to input the raw content of the page. It must be in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @return the page definition converted from the content of the reader
	 * @throws IOException if an I/O error occurs while reading from the reader
	 * @see #getPageDefinitionDirectly(String, String)
	 * @see #getPageDefinitionDirectly(Document, String)
	 * @see #getPageDefinition
	 */
	public PageDefinition getPageDefinitionDirectly(Reader reader, String extension) throws IOException;

	/** Creates components from the specified page definition.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * @param pagedef the page definition to use. It cannot be null.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return the first component being created.
	 * @see #createComponents(String, Component, Map)
	 */
	public Component createComponents(PageDefinition pagedef, Component parent, Map<?, ?> arg);

	/** Creates components from a page file specified by a URI.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>It loads the page definition from the specified URI (by
	 * use of {@link #getPageDefinition}), and then
	 * invokes {@link #createComponents(PageDefinition,Component,Map)}
	 * to create components.
	 *
	 * <p>For example, a composer can open a dialog defined in another page:
	 * {@code ((Window) exec.createComponents("/dialog.zul", null, null)).doModal()}.
	 *
	 * @param uri the URI of the page file. A relative URI is resolved
	 * against the current directory ({@link Desktop#getCurrentDirectory}).
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return the first component being created.
	 * @see #createComponents(PageDefinition, Component, Map)
	 * @see #createComponentsDirectly(String, String, Component, Map)
	 * @see #createComponentsDirectly(Document, String, Component, Map)
	 * @see #createComponentsDirectly(Reader, String, Component, Map)
	 */
	public Component createComponents(String uri, Component parent, Map<?, ?> arg);

	/** Creates components from the specified page definition
	 * with a custom variable resolver, and inserts them before a particular component.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * @param pagedef the page definition to use. It cannot be null.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param insertBefore the sibling component that new components will be
	 * inserted before. Ignored if null (i.e., appended as the last children).
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @return the first component being created.
	 * @see #createComponents(String, Component, Component, VariableResolver)
	 * @since 6.0.0
	 */
	public Component createComponents(PageDefinition pagedef, Component parent, Component insertBefore,
			VariableResolver resolver);

	/** Creates components from a page file specified by a URI
	 * with a custom variable resolver, and inserts them before a particular component.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>It loads the page definition from the specified URI (by
	 * use of {@link #getPageDefinition}), and then creates components
	 * from it.
	 *
	 * @param uri the URI of the page file. A relative URI is resolved
	 * against the current directory ({@link Desktop#getCurrentDirectory}).
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param insertBefore the sibling component that new components will be
	 * inserted before. Ignored if null (i.e., appended as the last children).
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @return the first component being created.
	 * @see #createComponents(PageDefinition, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(String, String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Document, String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Reader, String, Component, Component, VariableResolver)
	 * @since 6.0.0
	 */
	public Component createComponents(String uri, Component parent, Component insertBefore, VariableResolver resolver);

	/** Creates components from a page file specified by a URI
	 * with a custom variable resolver, and inserts them before a particular component.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>It loads the page definition from the specified URI (by
	 * use of {@link #getPageDefinition}), and then creates components
	 * from it.
	 *
	 * @param uri the URI of the page file. A relative URI is resolved
	 * against the current directory ({@link Desktop#getCurrentDirectory}).
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param insertBefore the sibling component that new components will be
	 * inserted before. Ignored if null (i.e., appended as the last children).
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return all top-level components being created, or null if none is created.
	 * @see #createComponents(PageDefinition, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(String, String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Document, String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Reader, String, Component, Component, VariableResolver)
	 * @since 8.0.0
	 */
	public Component[] createComponents(String uri, Component parent, Component insertBefore, VariableResolver resolver,
			Map<?, ?> arg);

	/** Creates components that don't belong to any page
	 * from the specified page definition.
	 *
	 * @param pagedef the page definition to use. It cannot be null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @see #createComponents(String, Map)
	 * @since 2.4.0
	 */
	public Component[] createComponents(PageDefinition pagedef, Map<?, ?> arg);

	/** Creates components that don't belong to any page
	 * from a page file specified by a URI.
	 *
	 * <p>It loads the page definition from the specified URI (by
	 * use of {@link #getPageDefinition}), and then
	 * invokes {@link #createComponents(PageDefinition,Map)}
	 * to create components.
	 *
	 * @param uri the URI of the page file
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @see #createComponents(PageDefinition, Map)
	 * @see #createComponentsDirectly(String, String, Map)
	 * @see #createComponentsDirectly(Document, String, Map)
	 * @see #createComponentsDirectly(Reader, String, Map)
	 * @since 2.4.0
	 */
	public Component[] createComponents(String uri, Map<?, ?> arg);

	/** Creates components that belong to the given page
	 * from a page file specified by a URI.
	 *
	 * <p>It loads the page definition from the specified URI (by
	 * use of {@link #getPageDefinition}), and then
	 * creates components from it.
	 *
	 * @param uri the URI of the page file
	 * @param page the page to attach the created components to, or null
	 * not to attach them to any page.
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @see #createComponents(PageDefinition, Map)
	 * @see #createComponentsDirectly(String, String, Map)
	 * @see #createComponentsDirectly(Document, String, Map)
	 * @see #createComponentsDirectly(Reader, String, Map)
	 * @since 8.0.1
	 */
	public Component[] createComponents(String uri, Page page, VariableResolver resolver, Map<?, ?> arg);

	/** Creates components from the raw content specified by a string.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>The raw content is parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(String, String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Component,Map)}
	 * to create components.
	 *
	 * @param content the raw content of the page. It must be in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return the first component being created, or null if none is created
	 * @see #createComponents(PageDefinition, Component, Map)
	 * @see #createComponents(String, Component, Map)
	 * @see #createComponentsDirectly(Document, String, Component, Map)
	 * @see #createComponentsDirectly(Reader, String, Component, Map)
	 */
	public Component createComponentsDirectly(String content, String extension, Component parent, Map<?, ?> arg);

	/** Creates components from the raw content specified by a DOM tree.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>The raw content is parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(Document, String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Component,Map)}
	 * to create components.
	 *
	 * @param content the raw content in DOM.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return the first component being created, or null if none is created
	 * @see #createComponents(PageDefinition, Component, Map)
	 * @see #createComponents(String, Component, Map)
	 * @see #createComponentsDirectly(Document, String, Component, Map)
	 * @see #createComponentsDirectly(Reader, String, Component, Map)
	 */
	public Component createComponentsDirectly(Document content, String extension, Component parent, Map<?, ?> arg);

	/** Creates components from the raw content read from the specified reader.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>The raw content is loaded and parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(Reader,String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Component,Map)}
	 * to create components.
	 *
	 * @param reader the reader to retrieve the raw content in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return the first component being created, or null if none is created
	 * @throws IOException if an I/O error occurs while reading from the reader
	 * @see #createComponents(PageDefinition, Component, Map)
	 * @see #createComponents(String, Component, Map)
	 * @see #createComponentsDirectly(Document, String, Component, Map)
	 * @see #createComponentsDirectly(String, String, Component, Map)
	 */
	public Component createComponentsDirectly(Reader reader, String extension, Component parent, Map<?, ?> arg)
			throws IOException;

	/** Creates components from the raw content specified by a string
	 * with a custom variable resolver, and inserts them before a particular component.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>The raw content is parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(String, String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Component,Map)}
	 * to create components.
	 *
	 * @param content the raw content of the page. It must be in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param insertBefore the sibling component that new components will be
	 * inserted before. Ignored if null (i.e., appended as the last children).
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @return the first component being created, or null if none is created
	 * @see #createComponents(PageDefinition, Component, Component, VariableResolver)
	 * @see #createComponents(String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Document, String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Reader, String, Component, Component, VariableResolver)
	 * @since 6.0.0
	 */
	public Component createComponentsDirectly(String content, String extension, Component parent,
			Component insertBefore, VariableResolver resolver);

	/** Creates components from the raw content specified by a DOM tree
	 * with a custom variable resolver, and inserts them before a particular component.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>The raw content is parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(Document, String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Component,Map)}
	 * to create components.
	 *
	 * @param content the raw content in DOM.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param insertBefore the sibling component that new components will be
	 * inserted before. Ignored if null (i.e., appended as the last children).
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @return the first component being created, or null if none is created
	 * @see #createComponents(PageDefinition, Component, Component, VariableResolver)
	 * @see #createComponents(String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Document, String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Reader, String, Component, Component, VariableResolver)
	 * @since 6.0.0
	 */
	public Component createComponentsDirectly(Document content, String extension, Component parent,
			Component insertBefore, VariableResolver resolver);

	/** Creates components from the raw content read from the specified reader
	 * with a custom variable resolver, and inserts them before a particular component.
	 * The created components become children of the specified parent,
	 * or become root components of the current page if the parent is
	 * null.
	 *
	 * <p>The raw content is loaded and parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(Reader,String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Component,Map)}
	 * to create components.
	 *
	 * @param reader the reader to retrieve the raw content in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param insertBefore the sibling component that new components will be
	 * inserted before. Ignored if null (i.e., appended as the last children).
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @return the first component being created, or null if none is created
	 * @throws IOException if an I/O error occurs while reading from the reader
	 * @see #createComponents(PageDefinition, Component, Component, VariableResolver)
	 * @see #createComponents(String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(Document, String, Component, Component, VariableResolver)
	 * @see #createComponentsDirectly(String, String, Component, Component, VariableResolver)
	 * @since 6.0.0
	 */
	public Component createComponentsDirectly(Reader reader, String extension, Component parent, Component insertBefore,
			VariableResolver resolver) throws IOException;

	/** Creates components that don't belong to any page
	 * from the raw content specified by a string.
	 *
	 * <p>The raw content is parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(String, String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Map)}
	 * to create components.
	 *
	 * @param content the raw content of the page. It must be in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return all top-level components being created
	 * @see #createComponents(PageDefinition, Map)
	 * @see #createComponents(String, Map)
	 * @see #createComponentsDirectly(Document, String, Map)
	 * @see #createComponentsDirectly(Reader, String, Map)
	 * @since 2.4.0
	 */
	public Component[] createComponentsDirectly(String content, String extension, Map<?, ?> arg);

	/** Creates components that don't belong to any page
	 * from the raw content specified by a DOM tree.
	 *
	 * <p>The raw content is parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(Document, String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Map)}
	 * to create components.
	 *
	 * @param content the raw content in DOM.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return all top-level components being created
	 * @see #createComponents(PageDefinition, Map)
	 * @see #createComponents(String, Map)
	 * @see #createComponentsDirectly(Document, String, Map)
	 * @see #createComponentsDirectly(Reader, String, Map)
	 * @since 2.4.0
	 */
	public Component[] createComponentsDirectly(Document content, String extension, Map<?, ?> arg);

	/** Creates components that don't belong to any page
	 * from the raw content read from the specified reader.
	 *
	 * <p>The raw content is loaded and parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(Reader,String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Map)}
	 * to create components.
	 *
	 * @param reader the reader to retrieve the raw content in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link #getArg}.
	 * Ignored if null.
	 * @return all top-level components being created
	 * @throws IOException if an I/O error occurs while reading from the reader
	 * @see #createComponents(PageDefinition, Map)
	 * @see #createComponents(String, Map)
	 * @see #createComponentsDirectly(Document, String, Map)
	 * @see #createComponentsDirectly(String, String, Map)
	 * @since 2.4.0
	 */
	public Component[] createComponentsDirectly(Reader reader, String extension, Map<?, ?> arg) throws IOException;

	/** Sends a temporary redirect response to the client using the specified
	 * redirect location URL.
	 *
	 * <p>It is the same as {@code sendRedirect(uri, null)}.
	 *
	 * <p>After calling this method, the caller shall end the processing
	 * immediately (by returning). All pending requests and events will
	 * be dropped.
	 *
	 * @param uri the URI to redirect to, or null to reload the same page
	 */
	public void sendRedirect(String uri);

	/** Sends a temporary redirect response to the client using the specified
	 * redirect location URL and redirect to the specified browser window.
	 *
	 * <p>After calling this method, the caller shall end the processing
	 * immediately (by returning). All pending requests and events will
	 * be dropped.
	 *
	 * <p>Note: if you specify a target other than null and "_self", it
	 * fails if the browser prevents the server from opening a pop-up window.
	 *
	 * @param uri the URI to redirect to, or null to reload the same page
	 * @param target the name of the browser window in which the specified URI
	 * is loaded, or null to use the current browser window.
	 */
	public void sendRedirect(String uri, String target);

	/**
	 * Sends a redirect to the given URL. If respRedirect is true, the redirect
	 * is done with HTTP status 302 through {@link AuRedirect}; if false, it is
	 * the same as {@link #sendRedirect(String)}.
	 *
	 * @param uri the URI to redirect to, or null to reload the same page
	 * @param respRedirect whether to redirect with the HTTP response
	 * @since 7.0.0
	 */
	public void sendRedirect(String uri, boolean respRedirect);

	/** Returns the parameters (a.k.a. arg) pushed by the most recent call of
	 * {@link #pushArg}, or an empty map if not available.
	 *
	 * <p>The use of parameters is application dependent.
	 * ZK only provides the way to store ({@link #pushArg}) and to
	 * restore ({@link #popArg}) them, and makes the parameters accessible in
	 * EL as the arg variable.
	 *
	 * <p>Currently, {@link #createComponents(String,Component,Map)}
	 * and similar methods use this mechanism to let caller customize a page
	 * definition.
	 *
	 * <p>Notice that {@link #createComponents(String,Component,Map)}
	 * pops arg after creating components, and before processing any event.
	 * In other words, it is not available to event listeners, including onCreate.
	 * However, {@link org.zkoss.zk.ui.event.CreateEvent#getArg} preserves
	 * the map for its event listeners.
	 *
	 * @return the parameters most recently pushed by pushArg, or an empty map if none
	 * has been pushed
	 */
	public Map<?, ?> getArg();

	/** Pushes the parameters (a.k.a. arg) that EL can refer to as the arg variable.
	 * Remember to call {@link #popArg} in a finally clause.
	 * @param arg the parameters to push
	 * @see #getArg
	 */
	public void pushArg(Map<?, ?> arg);

	/** Pops the parameters (a.k.a. arg) that were pushed by {@link #pushArg}.
	 * <p>It never throws an exception.
	 * @see #getArg
	 */
	public void popArg();

	/** Adds an asynchronous response ({@link AuResponse}) which will be
	 * sent to the client at the end of the execution.
	 * It is the same as {@code addAuResponse(response.getOverrideKey(), response)}.
	 *
	 * <p>If {@link AuResponse#getDepends} is not null, the response
	 * depends on the returned component. In other words, the response
	 * is removed if the component is removed.
	 * If it is null, the response is component-independent.
	 *
	 * @param resposne the response to send to the client
	 * @since 5.0.2
	 */
	public void addAuResponse(AuResponse resposne);

	/** Adds an asynchronous response ({@link AuResponse}) with the given
	 * key instead of {@link AuResponse#getOverrideKey}.
	 *
	 * <p>If {@link AuResponse#getDepends} is not null, the response
	 * depends on the returned component. In other words, the response
	 * is removed if the component is removed.
	 * If it is null, the response is component-independent.
	 *
	 * @param key could be anything.
	 * If not null, the second invocation of this method
	 * in the same execution with the same key and the same depends
	 * ({@link AuResponse#getDepends}) will override the previous one.
	 * In other words, the previous one will be dropped.
	 * If null is specified, the response is simply appended to the end
	 * without overriding any previous one.
	 * @param resposne the response to send to the client
	 */
	public void addAuResponse(String key, AuResponse resposne);

	/** Returns the version of the given browser name, or null if the client
	 * is not the given browser.
	 *
	 * <p>Notice that, after this method is called, an attribute named zk
	 * will be stored in the request, such that you can retrieve
	 * the browser information by use of EL, such as
	 * {@code ${zk.ff > 5}}.
	 *
	 * @param name the browser's name, such as "ff", "gecko", "webkit",
	 * "chrome", "safari", "edge", "opera", "android", "ios", "iphone", "ipad",
	 * "ipod" and "mobile". "ff" is the same as "gecko"; "safari" is only for
	 * Safari, not Chrome.
	 * @return the version of the browser, or null if the client is not the given
	 * browser
	 * @since 6.0.0
	 */
	public Double getBrowser(String name);

	/** Returns the name of the browser, or null if not identifiable.
	 * @return the name of the browser, or null if not identifiable
	 * @since 6.0.0
	 */
	public String getBrowser();

	/** Returns the user-agent header, which indicates what the client is,
	 * or an empty string if not available.
	 *
	 * <p>Note: it doesn't return null, so it is easy to test what
	 * the client is with {@link String#indexOf}.
	 *
	 * @return the user-agent header, or an empty string if not available
	 * @since 3.0.2
	 */
	public String getUserAgent();

	/** Returns the native request, or null if not available.
	 *
	 * <p>The returned object depends on the Web container.
	 * If it is a Java servlet container, an instance of
	 * {@code javax.servlet.ServletRequest} is returned.
	 *
	 * @return the native request, or null if not available
	 */
	public Object getNativeRequest();

	/** Returns the native response, or null if not available.
	 *
	 * <p>The returned object depends on the Web container.
	 * If it is a Java servlet container, an instance of
	 * {@code javax.servlet.ServletResponse} is returned.
	 *
	 * @return the native response, or null if not available
	 */
	public Object getNativeResponse();

	/** Returns the value of the specified request attribute, or null if not found.
	 */
	public Object getAttribute(String name);

	/** Sets the value of the specified request attribute.
	 *
	 * @param value the value. If null, the attribute is removed.
	 * @return the previous value if any (since ZK5)
	 */
	public Object setAttribute(String name, Object value);

	/** Removes the specified request attribute.
	 * @return the previous value if any (since ZK5)
	 */
	public Object removeAttribute(String name);

	/** Returns a map of the request attributes associated with this execution.
	 */
	public Map<String, Object> getAttributes();

	/** Returns the value of the specified header as a {@link String},
	 * or null if not found.
	 * @param name the header name
	 * @return the value of the header, or null if not found
	 * @since 3.5.0
	 */
	public String getHeader(String name);

	/** Returns all the values of the specified header.
	 *
	 * <p>If the request did not include any headers of the specified name,
	 * this method returns an empty iterable.
	 * If the container does not allow access to header information,
	 * it returns null.
	 *
	 * @param name the header name
	 * @return all the values of the header, an empty iterable if there is none, or
	 * null if the container does not allow access to header information
	 * @since 6.0.0
	 */
	public Iterable<String> getHeaders(String name);

	/** Returns all header names this request contains.
	 * If the request has no headers, this method returns an empty iterable.
	 * If the container does not allow access to header information,
	 * it returns null.
	 * @return all the header names, an empty iterable if there is none, or null if
	 * the container does not allow access to header information
	 * @since 6.0.0
	 */
	public Iterable<String> getHeaderNames();

	/** Sets a response header with the given name and value.
	 * If the header has already been set, the new value overwrites the previous one.
	 *
	 * @param name the header name
	 * @param value the header value. If it contains an octet string,
	 * it should be encoded according to RFC 2047.
	 * @since 3.5.0
	 * @see #containsResponseHeader
	 */
	public void setResponseHeader(String name, String value);

	/** Sets a response header with the given name and date-value.
	 * @param name the header name
	 * @param value the date value of the header
	 * @since 5.0.2
	 */
	public void setResponseHeader(String name, Date value);

	/** Adds a response header with the given name and value.
	 * This method allows response headers to have multiple values.
	 * @param name the header name
	 * @param value the additional header value. If it contains an octet string,
	 * it should be encoded according to RFC 2047.
	 * @since 3.5.0
	 */
	public void addResponseHeader(String name, String value);

	/** Adds a response header with the given name and date-value.
	 * @param name the header name
	 * @param value the additional date value of the header
	 * @since 5.0.2
	 */
	public void addResponseHeader(String name, Date value);

	/** Returns whether the named response header has already been set.
	 * @param name the header name
	 * @return whether the response header has been set
	 * @since 3.5.0
	 */
	public boolean containsResponseHeader(String name);

	/** Writes the specified message to a servlet log file, usually an event log.
	 * The name and type of the servlet log file is specific to the servlet container.
	 * @param msg the message to write
	 * @since 6.0.0
	 */
	public void log(String msg);

	/** Writes an explanatory message and a stack trace for a given Throwable
	 * exception to the servlet log file. The name and type of the servlet
	 * log file is specific to the servlet container, usually an event log.
	 * @param msg the explanatory message
	 * @param ex the exception whose stack trace is written
	 * @since 6.0.0
	 */
	public void log(String msg, Throwable ex);

	/**
	 * Returns the URI of the context root, encoded for the response.
	 * @return the encoded URI of the context root
	 * @since 9.6.0
	 */
	public default String getContextURI() {
		return encodeURL("/");
	}
}
