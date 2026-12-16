/* Executions.java

	Purpose:
		
	Description:
		
	History:
		Fri Jun  3 17:55:08     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.io.IOException;
import java.io.Reader;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;

import javax.servlet.ServletRequest;

import org.zkoss.idom.Document;
import org.zkoss.xel.ExpressionFactory;
import org.zkoss.xel.VariableResolver;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.metainfo.LanguageDefinition;
import org.zkoss.zk.ui.metainfo.PageDefinition;
import org.zkoss.zk.ui.sys.DesktopCtrl;
import org.zkoss.zk.ui.sys.UiEngine;
import org.zkoss.zk.ui.sys.WebAppCtrl;
import org.zkoss.zk.xel.Evaluator;

/**
 * Utilities to access the current {@link Execution}, i.e., the execution
 * serving the request that the current thread is processing, and shortcuts
 * of its most common methods.
 *
 * <p>The current execution is available in any thread serving a request,
 * such as in an event listener, a composer or a view model; it is null in a
 * working thread. A working thread must activate a desktop first
 * ({@link #activate}) or schedule a task ({@link #schedule}) to update
 * its components.
 *
 * <p>For example, a composer can create a modal window from another ZUL
 * page:
 * <pre><code>
 * public class MyComposer extends SelectorComposer&lt;Window&gt; {
 *     &#64;Listen("onClick = #open")
 *     public void open() {
 *         Window win = (Window) Executions.createComponents("/dialog.zul", null, null);
 *         win.setClosable(true);
 *         win.doModal();
 *     }
 * }
 * </code></pre>
 * Java code can read a request parameter with
 * {@code Executions.getCurrent().getParameter("name")}, and a ZUL page with
 * {@code ${param.name}}.
 *
 * @author tomyeh
 */
public class Executions {
	/** Stores the current {@link Execution}. */
	protected static final ThreadLocal<Execution> _exec = new ThreadLocal<Execution>();

	/** Returns the current execution, or null if the current thread is not
	 * serving a request (such as a working thread).
	 * @return the current execution, or null if none
	 */
	public static final Execution getCurrent() {
		return _exec.get();
	}

	/** Returns the evaluator of the current execution.
	 * It is usually used to parse an expression into an {@link org.zkoss.xel.Expression},
	 * or with {@link org.zkoss.zk.xel.ExValue},
	 * to improve performance.
	 *
	 * @param page the page that this evaluator is associated with.
	 * If null, the current page and then the first page is assumed.
	 * @param expfcls the implementation of {@link ExpressionFactory},
	 * or null to use the default ({@link org.zkoss.zk.ui.util.Configuration#getExpressionFactoryClass}).
	 * @return the evaluator of the current execution
	 * @since 3.0.0
	 */
	public static final Evaluator getEvaluator(Page page, Class<? extends ExpressionFactory> expfcls) {
		return getCurrent().getEvaluator(page, expfcls);
	}

	/** Returns the evaluator of the current execution.
	 * It is a shortcut of {@code getEvaluator(comp != null ? comp.getPage() : null, expfcls)}.
	 *
	 * @param comp the component to retrieve the page for the evaluator
	 * @param expfcls the implementation of {@link ExpressionFactory},
	 * or null to use the default ({@link org.zkoss.zk.ui.util.Configuration#getExpressionFactoryClass}).
	 * @return the evaluator of the current execution
	 * @since 3.0.0
	 */
	public static final Evaluator getEvaluator(Component comp, Class<? extends ExpressionFactory> expfcls) {
		return getCurrent().getEvaluator(comp, expfcls);
	}

	/** Evaluates the specified expression with the current execution
	 * ({@link #getCurrent}), such as {@code evaluate(comp, "${self.id}", String.class)}.
	 *
	 * <p>The function mapper is retrieved from the function mapper of the
	 * component's page ({@link Page#getFunctionMapper}).
	 * If the component is null, the current page, if any, is used to retrieve
	 * the mapper.
	 *
	 * <p>For better performance, you can use the instance returned by
	 * {@link #getEvaluator} to parse and cache the parsed expression.
	 * {@link org.zkoss.zk.xel.ExValue} is a utility class to simplify
	 * the task.
	 *
	 * @param comp used as the self variable (ignored if null)
	 * @param expr the expression to evaluate
	 * @param expectedType the type that the result is coerced to
	 * @return the result of the evaluation, coerced to the expected type
	 * @see Execution#evaluate(Component, String, Class)
	 */
	public static final Object evaluate(Component comp, String expr, Class expectedType) {
		return getCurrent().evaluate(comp, expr, expectedType);
	}

	/** Evaluates the specified expression with the resolver of the current
	 * execution ({@link #getCurrent}).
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
	 * @return the result of the evaluation, coerced to the expected type
	 * @see Execution#evaluate(Page, String, Class)
	 */
	public static final Object evaluate(Page page, String expr, Class expectedType) {
		return getCurrent().evaluate(page, expr, expectedType);
	}

	/** Encodes the specified URL with the current execution: a URI starting
	 * with "/" is prefixed with the context path, and the servlet container
	 * may append the session ID (see {@link Execution#encodeURL}).
	 *
	 * <p>It resolves "*" contained in the URI, if any, to the proper Locale
	 * and the browser code.
	 * Refer to {@link org.zkoss.web.servlet.Servlets#locate(javax.servlet.ServletContext, ServletRequest, String, Locator)}
	 * for details.
	 *
	 * @param uri the URI to encode
	 * @return the encoded URL
	 * @exception NullPointerException if the current execution is not
	 * available.
	 * @see Execution#encodeURL
	 */
	public static final String encodeURL(String uri) {
		return getCurrent().encodeURL(uri);
	}

	/** Encodes the specified URL into an instance of {@link URL}.
	 * It is similar to {@link #encodeURL}, except it returns an absolute
	 * {@link URL} (prefixed with the scheme, server name and port of the
	 * current request if the encoded URL is not absolute).
	 *
	 * @param uri the URI to encode
	 * @return the encoded absolute URL
	 * @exception NullPointerException if the current execution is not
	 * available.
	 * @exception MalformedURLException if it fails to convert to
	 * a legal {@link URL}
	 * @since 3.5.0
	 */
	public static final URL encodeToURL(String uri) throws MalformedURLException {
		final Execution exec = getCurrent();
		uri = exec.encodeURL(uri);
		if (uri.indexOf("://") < 0) {
			final StringBuffer sb = new StringBuffer(256).append(exec.getScheme()).append("://")
					.append(exec.getServerName());
			int port = exec.getServerPort();
			if (port != 80)
				sb.append(':').append(port);
			if (uri.length() > 0 && uri.charAt(0) != '/')
				sb.append('/');
			uri = sb.append(uri).toString();
		}
		return new URL(uri);
	}

	/** Creates components from a page file specified by a URI.
	 * Shortcut to {@link Execution#createComponents(String, Component, Map)}.
	 *
	 * @param uri the URI of the page file, such as "/foo/dialog.zul".
	 * A relative URI is resolved against the current directory
	 * ({@link Desktop#getCurrentDirectory}).
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return the first component being created.
	 * @see #createComponents(PageDefinition, Component, Map)
	 */
	public static final Component createComponents(String uri, Component parent, Map<?, ?> arg) {
		return getCurrent().createComponents(uri, parent, arg);
	}

	/** Creates components based on the specified page definition.
	 * Shortcut to {@link Execution#createComponents(PageDefinition, Component, Map)}.
	 *
	 * @param pagedef the page definition to use. It cannot be null.
	 * @param parent the parent component, or null if you want it to be
	 * a root component. If parent is null, the page is assumed to be
	 * the current page, which is determined by the execution context.
	 * In other words, the new component will be the root component
	 * of the current page if parent is null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return the first component being created.
	 * @see #createComponents(String, Component, Map)
	 */
	public static final Component createComponents(PageDefinition pagedef, Component parent, Map<?, ?> arg) {
		return getCurrent().createComponents(pagedef, parent, arg);
	}

	/** Creates components that don't belong to any page
	 * from the specified page definition.
	 *
	 * <p>Unlike {@link #createComponents(PageDefinition,Component,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param pagedef the page definition to use. It cannot be null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @see #createComponents(WebApp, String, Map)
	 * @since 3.6.2
	 */
	public static Component[] createComponents(WebApp wapp, PageDefinition pagedef, Map<?, ?> arg) {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.createComponents(pagedef, arg);
		} finally {
			afterCC(cci);
		}
	}

	/** Creates components that don't belong to any page
	 * from a page file specified by a URI.
	 *
	 * <p>It loads the page definition from the specified URI (by
	 * use of {@link #getPageDefinition}), and then
	 * invokes {@link #createComponents(WebApp,PageDefinition,Map)}
	 * to create components.
	 *
	 * <p>Unlike {@link #createComponents(String,Component,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param uri the URI of the page file, such as "/foo/dialog.zul"
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @see #createComponents(WebApp, PageDefinition, Map)
	 * @see #createComponentsDirectly(WebApp, String, String, Map)
	 * @see #createComponentsDirectly(WebApp, Document, String, Map)
	 * @see #createComponentsDirectly(WebApp, Reader, String, Map)
	 * @since 3.6.2
	 */
	public static Component[] createComponents(WebApp wapp, String uri, Map<?, ?> arg) {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.createComponents(uri, arg);
		} finally {
			afterCC(cci);
		}
	}

	/** Creates components that belong to the given page
	 * from a page file specified by a URI.
	 *
	 * @param uri the URI of the page file, such as "/foo/dialog.zul"
	 * @param page the page to attach the created components to, or null
	 * not to attach them to any page.
	 * @param resolver the variable resolver used to resolve variables.
	 * Ignored if null.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @see #createComponents(WebApp, PageDefinition, Map)
	 * @see #createComponentsDirectly(WebApp, String, String, Map)
	 * @see #createComponentsDirectly(WebApp, Document, String, Map)
	 * @see #createComponentsDirectly(WebApp, Reader, String, Map)
	 * @since 8.0.1
	 */
	public static Component[] createComponents(String uri, Page page, VariableResolver resolver, Map<?, ?> arg) {
		return getCurrent().createComponents(uri, page, resolver, arg);
	}

	/** Creates components from the raw content specified by a string.
	 * Shortcut to {@link Execution#createComponentsDirectly(String, String, Component, Map)}.
	 *
	 * @param content the raw content of the page. It must be XML and
	 * compliant with the page format (such as ZUL).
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
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return the first component being created.
	 * @see #createComponents(PageDefinition, Component, Map)
	 * @see #createComponents(String, Component, Map)
	 * @see #createComponentsDirectly(Document, String, Component, Map)
	 * @see #createComponentsDirectly(Reader, String, Component, Map)
	 */
	public static final Component createComponentsDirectly(String content, String extension, Component parent,
			Map<?, ?> arg) {
		return getCurrent().createComponentsDirectly(content, extension, parent, arg);
	}

	/** Creates components from the raw content specified by a DOM tree.
	 * Shortcut to {@link Execution#createComponentsDirectly(Document, String, Component, Map)}.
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
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return the first component being created.
	 * @see #createComponents(PageDefinition, Component, Map)
	 * @see #createComponents(String, Component, Map)
	 * @see #createComponentsDirectly(String, String, Component, Map)
	 * @see #createComponentsDirectly(Reader, String, Component, Map)
	 */
	public static final Component createComponentsDirectly(Document content, String extension, Component parent,
			Map<?, ?> arg) {
		return getCurrent().createComponentsDirectly(content, extension, parent, arg);
	}

	/** Creates components from the raw content read from the specified reader.
	 * Shortcut to {@link Execution#createComponentsDirectly(Reader, String, Component, Map)}.
	 *
	 * <p>It loads and parses the raw content into a page definition by use of
	 * {@link Execution#getPageDefinitionDirectly(Reader, String)}, and then
	 * invokes {@link #createComponents(PageDefinition,Component,Map)}
	 * to create components.
	 *
	 * @param reader the reader to retrieve the raw content.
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
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return the first component being created.
	 * @throws IOException if it fails to read the raw content from the reader
	 * @see #createComponents(PageDefinition, Component, Map)
	 * @see #createComponents(String, Component, Map)
	 * @see #createComponentsDirectly(Document, String, Component, Map)
	 * @see #createComponentsDirectly(String, String, Component, Map)
	 */
	public static Component createComponentsDirectly(Reader reader, String extension, Component parent, Map<?, ?> arg)
			throws IOException {
		return getCurrent().createComponentsDirectly(reader, extension, parent, arg);
	}

	/** Creates components that don't belong to any page
	 * from the raw content specified by a string.
	 *
	 * <p>The raw content is parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(WebApp,String,String)}, and then
	 * invokes {@link #createComponents(WebApp,PageDefinition,Map)}
	 * to create components.
	 *
	 * <p>Unlike {@link #createComponentsDirectly(String,String,Component,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param content the raw content of the page. It must be in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @see #createComponents(WebApp, PageDefinition, Map)
	 * @see #createComponents(WebApp, String, Map)
	 * @see #createComponentsDirectly(WebApp, Document, String, Map)
	 * @see #createComponentsDirectly(WebApp, Reader, String, Map)
	 * @since 3.6.2
	 */
	public static Component[] createComponentsDirectly(WebApp wapp, String content, String extension, Map<?, ?> arg) {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.createComponentsDirectly(content, extension, arg);
		} finally {
			afterCC(cci);
		}
	}

	/** Creates components that don't belong to any page
	 * from the raw content specified by a DOM tree.
	 *
	 * <p>The raw content is parsed to a page definition by use of
	 * {@link #getPageDefinitionDirectly(WebApp,Document, String)}, and then
	 * invokes {@link #createComponents(WebApp,PageDefinition,Map)}
	 * to create components.
	 *
	 * <p>Unlike {@link #createComponentsDirectly(Document,String,Component,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param content the raw content in DOM.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @see #createComponents(WebApp, PageDefinition, Map)
	 * @see #createComponents(WebApp, String, Map)
	 * @see #createComponentsDirectly(WebApp, Document, String, Map)
	 * @see #createComponentsDirectly(WebApp, Reader, String, Map)
	 * @since 3.6.2
	 */
	public static Component[] createComponentsDirectly(WebApp wapp, Document content, String extension, Map<?, ?> arg) {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.createComponentsDirectly(content, extension, arg);
		} finally {
			afterCC(cci);
		}
	}

	/** Creates components that don't belong to any page
	 * from the raw content read from the specified reader.
	 *
	 * <p>It loads and parses the raw content into a page definition by use of
	 * {@link #getPageDefinitionDirectly(WebApp,Reader,String)}, and then
	 * invokes {@link #createComponents(WebApp,PageDefinition,Map)}
	 * to create components.
	 *
	 * <p>Unlike {@link #createComponentsDirectly(Reader,String,Component,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param reader the reader to retrieve the raw content in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @param arg a map of parameters that is accessible as the arg variable
	 * in EL, or by {@link Execution#getArg}.
	 * Ignored if null.
	 * @return all top-level components being created.
	 * @throws IOException if it fails to read the raw content from the reader
	 * @see #createComponents(WebApp, PageDefinition, Map)
	 * @see #createComponents(WebApp, String, Map)
	 * @see #createComponentsDirectly(WebApp, Document, String, Map)
	 * @see #createComponentsDirectly(WebApp, String, String, Map)
	 * @since 3.6.2
	 */
	public static Component[] createComponentsDirectly(WebApp wapp, Reader reader, String extension, Map<?, ?> arg)
			throws IOException {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.createComponentsDirectly(reader, extension, arg);
		} finally {
			afterCC(cci);
		}
	}

	/** Returns the page definition from the page file specified by a URI.
	 *
	 * <p>Like {@link #createComponents(WebApp,PageDefinition,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param uri the URI of the page file.
	 * @return the page definition loaded from the URI
	 *
	 * @see #getPageDefinitionDirectly(WebApp, String, String)
	 * @see #getPageDefinitionDirectly(WebApp, Document, String)
	 * @see #getPageDefinitionDirectly(WebApp, Reader, String)
	 * @since 3.6.2
	 */
	public static PageDefinition getPageDefinition(WebApp wapp, String uri) {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.getPageDefinition(uri);
		} finally {
			afterCC(cci);
		}
	}

	/** Converts the specified page content to a page definition.
	 *
	 * <p>Like {@link #createComponents(WebApp,PageDefinition,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param content the raw content of the page. It must be in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @return the page definition converted from the content
	 * @see #getPageDefinitionDirectly(WebApp, Document, String)
	 * @see #getPageDefinitionDirectly(WebApp, Reader, String)
	 * @see #getPageDefinition
	 * @since 3.6.2
	 */
	public PageDefinition getPageDefinitionDirectly(WebApp wapp, String content, String extension) {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.getPageDefinitionDirectly(content, extension);
		} finally {
			afterCC(cci);
		}
	}

	/** Converts the specified page content, in DOM, to a page definition.
	 *
	 * <p>Like {@link #createComponentsDirectly(WebApp,Document,String,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param content the raw content of the page in DOM.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @return the page definition converted from the content
	 * @see #getPageDefinitionDirectly(WebApp, String, String)
	 * @see #getPageDefinitionDirectly(WebApp, Reader, String)
	 * @see #getPageDefinition
	 * @since 3.6.2
	 */
	public PageDefinition getPageDefinitionDirectly(WebApp wapp, Document content, String extension) {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.getPageDefinitionDirectly(content, extension);
		} finally {
			afterCC(cci);
		}
	}

	/** Reads the raw content from a reader and converts it into
	 * a page definition.
	 *
	 * <p>Like {@link #createComponentsDirectly(WebApp,Reader,String,Map)},
	 * this method can be invoked without the current execution, such as
	 * in a working thread. In this case, the wapp argument must be specified.
	 *
	 * @param wapp the Web application. It is optional and used only if
	 * no current execution (e.g., in a working thread).
	 * The instance of {@link WebApp} can be retrieved by use of {@link org.zkoss.zk.ui.http.WebManager#getWebApp},
	 * while the instance of {@link org.zkoss.zk.ui.http.WebManager} can be retrieved
	 * by {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.
	 * @param reader used to input the raw content of the page. It must be in ZUML.
	 * @param extension the default extension if the content doesn't specify
	 * a language. In other words, if
	 * the content doesn't specify a language, {@link LanguageDefinition#getByExtension}
	 * is called.
	 * If extension is null and the content doesn't specify a language,
	 * the language called "xul/html" is assumed.
	 * @return the page definition converted from the content
	 * @throws IOException if it fails to read the raw content from the reader
	 * @see #getPageDefinitionDirectly(WebApp, String, String)
	 * @see #getPageDefinitionDirectly(WebApp, Document, String)
	 * @see #getPageDefinition
	 * @since 3.6.2
	 */
	public PageDefinition getPageDefinitionDirectly(WebApp wapp, Reader reader, String extension) throws IOException {
		final CCInfo cci = beforeCC(wapp);
		try {
			return cci.exec.getPageDefinitionDirectly(reader, extension);
		} finally {
			afterCC(cci);
		}
	}

	private static final CCInfo beforeCC(WebApp wapp) {
		Execution exec = Executions.getCurrent();
		if (exec != null)
			return new CCInfo(exec, false);

		((WebAppCtrl) wapp).getUiEngine().activate(exec = CCExecution.newInstance(wapp));
		return new CCInfo(exec, true);

	}

	private static final void afterCC(CCInfo cci) {
		if (cci.created) {
			try {
				((WebAppCtrl) cci.exec.getDesktop().getWebApp()).getUiEngine().deactivate(cci.exec);
			} catch (Throwable ignored) {
			}
		}
	}

	private static class CCInfo {
		private final Execution exec;
		private final boolean created;

		private CCInfo(Execution exec, boolean created) {
			this.exec = exec;
			this.created = created;
		}
	}

	/** Sends a temporary redirect response to the client using the specified
	 * redirect location URL, by use of the current execution
	 * ({@link #getCurrent}).
	 *
	 * <p>After calling this method, the caller shall end the processing
	 * immediately (by returning). All pending requests and events will
	 * be dropped.
	 *
	 * @param uri the URI to redirect to, or null to reload the same page
	 * @see Execution#sendRedirect
	 */
	public static void sendRedirect(String uri) {
		getCurrent().sendRedirect(uri);
	}

	/** Includes a page. A shortcut of {@code Executions.getCurrent().include(page)}.
	 *
	 * @param page the URI of the page to include
	 * @throws IOException if it fails to include the page
	 * @see Execution#include(java.io.Writer,String,Map,int)
	 * @see Execution#include(String)
	 */
	public static void include(String page) throws IOException {
		getCurrent().include(page);
	}

	/** Forwards to another page. A shortcut of
	 * {@code Executions.getCurrent().forward(page)}.
	 *
	 * @param page the URI of the page to forward to
	 * @throws IOException if it fails to forward to the page
	 * @see Execution#forward(java.io.Writer,String,Map,int)
	 * @see Execution#forward(String)
	 */
	public static void forward(String page) throws IOException {
		getCurrent().forward(page);
	}

	/** Suspends the current processing of an event and waits until
	 * another thread invokes {@link #notify(Object)}, {@link #notifyAll(Object)},
	 * {@link #notify(Desktop, Object)} or {@link #notifyAll(Desktop, Object)}
	 * for the specified object.
	 *
	 * <p>It can only be called when the current thread is processing an event.
	 * When called, the current processing is suspended, and ZK continues
	 * to process the next event and finally renders the result.
	 *
	 * <p>It is typically used to implement a modal dialog that doesn't return
	 * until the dialog ends.
	 *
	 * <p>Note: it requires the event processing thread, which is disabled
	 * by default ({@link org.zkoss.zk.ui.util.Configuration#isEventThreadEnabled},
	 * deprecated since 10.0.0). Otherwise, it throws {@link UiException}.
	 *
	 * @param mutex any non-null object to identify what to notify.
	 * It must be the same object passed to {@link #notify(Desktop, Object)}.
	 * If there is a race condition, enclose it with
	 * {@code synchronized} (though it is optional).
	 * @exception IllegalStateException if there is no current execution.
	 * @exception UiException if the current thread is not an event processing
	 * thread (such as when the event processing thread is disabled).
	 * @throws InterruptedException if the suspended event processing thread is ceased
	 * before it is notified
	 * @exception SuspendNotAllowedException if there are too many suspended
	 * threads.
	 * Deployers can control the maximum number of suspended threads
	 * by specifying {@code max-suspended-thread} in {@code zk.xml},
	 * or by calling {@link org.zkoss.zk.ui.util.Configuration#setMaxSuspendedThreads}.
	 */
	public static final void wait(Object mutex) throws InterruptedException, SuspendNotAllowedException {
		getUiEngine().wait(mutex);
	}

	/** Wakes up a single event processing thread that is waiting on the
	 * specified object.
	 *
	 * <p>Unlike {@link #notify(Desktop, Object)}, this method can be invoked only
	 * in an event listener that is processing the same desktop.
	 *
	 * <p>Use {@link #notify(Desktop, Object)} if you want to notify from another
	 * thread, such as a working thread.
	 *
	 * @param mutex any non-null object to identify what to notify.
	 * It must be the same object passed to {@link #wait}.
	 * If there is a race condition, enclose it with
	 * {@code synchronized} (though it is optional).
	 * @see #notify(Desktop, Object)
	 * @see #notifyAll(Object)
	 * @exception IllegalStateException if there is no current execution.
	 */
	public static final void notify(Object mutex) {
		getUiEngine().notify(mutex);
	}

	/** Wakes up a single event processing thread for the specified desktop
	 * that is waiting on the specified object.
	 *
	 * <p>Unlike {@link #notify(Object)}, this method can be called any time.
	 * It is designed to let working threads resume an event processing
	 * thread.
	 *
	 * <p>Notice: if this method is NOT called in an event processing thread,
	 * the resumed thread won't execute until the next request is received.
	 * To make it happen sooner, you can use the timer component (found in ZUL).
	 *
	 * <p>Notice: to avoid a race condition, you usually need to follow
	 * this pattern.
	 * <pre>{@code
	 * // in the event listener
	 * final WorkingThread worker = new WorkingThread(desktop);
	 * synchronized (mutex) {
	 *     worker.start();
	 *     Executions.wait(mutex);
	 * }
	 * // in the working thread
	 * public void run() {
	 *     // ...
	 *     synchronized (mutex) {
	 *         Executions.notify(desktop, mutex);
	 *     }
	 * }
	 * }</pre>
	 *
	 * @param desktop the desktop that the suspended thread is processing.
	 * It must be the same desktop as that of the suspended thread.
	 * @param mutex any non-null object to identify what to notify.
	 * It must be the same object passed to {@link #wait}.
	 * If there is a race condition, enclose it with
	 * {@code synchronized} (though it is optional).
	 * @see #notify(Object)
	 * @see #notifyAll(Desktop, Object)
	 */
	public static final void notify(Desktop desktop, Object mutex) {
		getUiEngine(desktop).notify(desktop, mutex);
	}

	/** Wakes up all event processing threads that are waiting on the
	 * specified object.
	 *
	 * <p>Unlike {@link #notifyAll(Desktop, Object)}, this method can be invoked only
	 * in an event listener that is processing the same desktop.
	 *
	 * <p>Use {@link #notifyAll(Desktop, Object)} if you want to notify from another
	 * thread, such as a working thread.
	 *
	 * @param mutex any non-null object to identify what to notify.
	 * It must be the same object passed to {@link #wait}.
	 * If there is a race condition, enclose it with
	 * {@code synchronized} (though it is optional).
	 * @see #notify(Desktop, Object)
	 * @see #notifyAll(Desktop, Object)
	 * @exception IllegalStateException if there is no current execution.
	 */
	public static final void notifyAll(Object mutex) {
		getUiEngine().notifyAll(mutex);
	}

	/** Wakes up all event processing threads for the specified desktop
	 * that are waiting on the specified object.
	 *
	 * <p>Unlike {@link #notifyAll(Object)}, this method can be called any time.
	 * It is designed to let working threads resume event processing
	 * threads.
	 *
	 * <p>Notice: if this method is NOT called in an event processing thread,
	 * the resumed threads won't execute until the next request is received.
	 * To make it happen sooner, you can use the timer component (found in ZUL).
	 *
	 * <p>Notice: to avoid a race condition, follow the same pattern as
	 * {@link #notify(Desktop, Object)}, calling
	 * {@code Executions.notifyAll(desktop, mutex)} in the working thread.
	 *
	 * @param desktop the desktop that the suspended threads are processing.
	 * @param mutex any non-null object to identify what to notify.
	 * It must be the same object passed to {@link #wait}.
	 * If there is a race condition, enclose it with
	 * {@code synchronized} (though it is optional).
	 * @see #notifyAll(Object)
	 * @see #notify(Desktop, Object)
	 */
	public static final void notifyAll(Desktop desktop, Object mutex) {
		getUiEngine(desktop).notifyAll(desktop, mutex);
	}

	/** Schedules a task to run under the server push of the given desktop asynchronously.
	 * The caller can be any thread, not
	 * limited to the event listener of the given desktop.
	 *
	 * <p>The task is executed when the server push of the given desktop
	 * is granted. The task is executed asynchronously. That is, this method
	 * returns without waiting for the task to be executed.
	 *
	 * <p>The task is executed in the thread serving the server-push request,
	 * so no additional thread will be created. It is safe to use in a clustering
	 * environment.
	 *
	 * <p>The task is represented by an event listener. When the server push
	 * is ready to serve the given task, {@link EventListener#onEvent} is called
	 * with the given event.
	 *
	 * <p>Like {@link #activate}, this method can be called anywhere, not limited
	 * to the event listener of the given desktop. It can be called even
	 * if there is no current execution.
	 *
	 * <p>As an alternative to {@link #schedule}, you can use {@link #activate}/{@link #deactivate}
	 * if you prefer something to be done synchronously.
	 *
	 * <p>Server push is disabled by default. To use it, you have to enable
	 * it first with {@link Desktop#enableServerPush} for the given desktop.
	 * Once enabled, you can use as many server-push threads as you like
	 * (for the desktop with the server-push feature enabled).
	 *
	 * <p>For example:
	 * <pre>{@code
	 * desktop.enableServerPush(true); // such as in doAfterCompose
	 * CompletableFuture.runAsync(() ->
	 *     Executions.schedule(desktop,
	 *         event -> hlayout.appendChild(new Label(taskId)),
	 *         new Event("myEvent")));
	 * }</pre>
	 *
	 * @param <T> the type of the event
	 * @param desktop the desktop whose components the task accesses
	 * @param task the task to execute
	 * @param event the event to be passed to the task (i.e., the event listener).
	 * It could be null or any instance as long as the task recognizes it.
	 * @exception IllegalStateException if the server push is not enabled.
	 * @exception DesktopUnavailableException if the desktop is removed
	 * (when activating).
	 * @since 5.0.6
	 */
	public static <T extends Event> void schedule(Desktop desktop, EventListener<T> task, T event) {
		((DesktopCtrl) desktop).scheduleServerPush(task, event);
	}

	/** Activates the current thread to allow it to access the given desktop synchronously.
	 * It causes the current thread to wait until the desktop is available
	 * to access, the desktop no longer exists,
	 * or some other thread interrupts this thread.
	 *
	 * <p>As an alternative to {@link #activate}/{@link #deactivate}, you can use
	 * {@link #schedule} to execute a task under server push. {@link #schedule} is
	 * asynchronous, while {@link #activate}/{@link #deactivate} is synchronous.
	 *
	 * <p>Like {@link #schedule}, this method can be called anywhere, not limited
	 * to the event listener of the given desktop. It can be called even
	 * if there is no current execution.
	 *
	 * <p>Server push is disabled by default. To use it, you have to enable
	 * it first with {@link Desktop#enableServerPush} for the given desktop.
	 * Once enabled, you can use as many server-push threads as you like
	 * (for the desktop with the server-push feature enabled).
	 *
	 * <p>Before a thread that is not running in an event listener of the given
	 * desktop can access the desktop, it has to activate it with this method.
	 * Once this method returns, the thread is activated and, like
	 * an event listener of the given desktop, can manipulate the desktop directly.
	 *
	 * <p>A typical use pattern:
	 *
	 * <pre>{@code
	 * class MyWorkingThread extends Thread {
	 *     public void run() {
	 *         while (anythingToPublish()) {
	 *             // prepare something to publish; you can create new components
	 *             // and manipulate them before activation, as long as they are
	 *             // not attached to the desktop
	 *             try {
	 *                 Executions.activate(desktop);
	 *                 try {
	 *                     // manipulate the components attached to the desktop
	 *                 } finally {
	 *                     Executions.deactivate(desktop);
	 *                 }
	 *             } catch (DesktopUnavailableException ex) {
	 *                 // clean up, since the desktop is gone
	 *                 return;
	 *             } catch (InterruptedException ex) {
	 *                 Thread.currentThread().interrupt();
	 *                 return;
	 *             }
	 *         }
	 *     }
	 * }
	 * }</pre>
	 *
	 * <p>Note: access to components is serialized. That is,
	 * at most one thread is activated. All others, including
	 * the event listeners, have to wait until it is deactivated
	 * (i.e., until {@link #deactivate} is called).
	 * Thus, it is better to minimize the time it remains activated.
	 * A typical practice is to create new components and manipulate them
	 * before activation, and then only attach them after activation.
	 *
	 * <pre>{@code
	 * Tree tree = new Tree();
	 * new Treechildren().setParent(tree); // initialize the tree
	 * Executions.activate(desktop);
	 * try {
	 *     tree.setPage(page); // assume page is a page of the desktop
	 * } finally {
	 *     Executions.deactivate(desktop);
	 * }
	 * }</pre>
	 *
	 * <p>Note: do not invoke this method in an event listener of the same
	 * desktop: the desktop is already activated when an event listener starts,
	 * and this method throws {@link IllegalStateException}.
	 *
	 * <p>Note: when you call this method, the ZK framework acquires a lock on
	 * the desktop. In the rare case that the framework is, at the same time, waiting
	 * for your application to release another lock, a deadlock
	 * results.
	 *
	 * @param desktop the desktop to activate
	 * @exception InterruptedException if it is interrupted by another thread
	 * @exception IllegalStateException if the server push is not enabled,
	 * or if it is called in an event listener of the given desktop.
	 * @exception DesktopUnavailableException if the desktop is removed
	 * (when activating).
	 * @since 3.0.0
	 */
	public static final void activate(Desktop desktop) throws InterruptedException, DesktopUnavailableException {
		activate(desktop, 0);
	}

	/** Activates the current thread to allow it to access the given desktop
	 * synchronously, waiting at most the given time.
	 * It causes the current thread to wait until the desktop is available
	 * to access, the desktop no longer exists,
	 * some other thread interrupts this thread,
	 * or the given amount of real time has elapsed.
	 * <p>Note: when you call this method, the ZK framework acquires a lock on
	 * the desktop. In the rare case that the framework is, at the same time, waiting
	 * for your application to release another lock, a deadlock
	 * results.
	 *
	 * @param desktop the desktop to activate
	 * @param timeout the maximum time to wait in milliseconds.
	 * Ignored (i.e., never time out) if non-positive.
	 * @return whether it is activated; false if it timed out.
	 * The only reason it returns false is a timeout.
	 * @exception InterruptedException if it is interrupted by another thread
	 * @exception DesktopUnavailableException if the desktop is removed
	 * (when activating).
	 * @exception IllegalStateException if the server push is not
	 * enabled for this desktop yet ({@link Desktop#enableServerPush}),
	 * or if it is called in an event listener of the given desktop.
	 * @since 3.0.0
	 * @see #activate(Desktop)
	 * @see #deactivate
	 */
	public static final boolean activate(Desktop desktop, long timeout)
			throws InterruptedException, DesktopUnavailableException {
		return ((DesktopCtrl) desktop).activateServerPush(timeout);
	}

	/** Deactivates the current thread that has invoked {@link #activate} successfully,
	 * so that other threads and event listeners can access the desktop.
	 * Call it in a {@code finally} block.
	 * @param desktop the desktop to deactivate
	 * @since 3.0.0
	 * @see #activate(Desktop)
	 * @see #activate(Desktop, long)
	 */
	public static final void deactivate(Desktop desktop) {
		((DesktopCtrl) desktop).deactivateServerPush();
	}

	private static final UiEngine getUiEngine(Desktop desktop) {
		if (desktop == null)
			throw new IllegalArgumentException("desktop cannot be null");
		return ((WebAppCtrl) desktop.getWebApp()).getUiEngine();
	}

	private static final UiEngine getUiEngine() {
		final Execution exec = getCurrent();
		if (exec == null)
			throw new IllegalStateException("This method can be called only under an event listener");
		return ((WebAppCtrl) exec.getDesktop().getWebApp()).getUiEngine();
	}
}
