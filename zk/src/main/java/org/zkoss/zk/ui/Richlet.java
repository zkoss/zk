/* Richlet.java

	Purpose:
		
	Description:
		
	History:
		Thu Oct  5 11:56:22     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import org.zkoss.zk.ui.metainfo.LanguageDefinition;

/**
 * A richlet is a Java program that creates all the components of a page in
 * response to a request, without a ZUML page. All richlets implement this
 * interface; extend {@link GenericRichlet} to implement only {@link #service}.
 *
 * <p>To activate a richlet, declare it with the {@code <richlet>} and
 * {@code <richlet-mapping>} elements in {@code zk.xml}, or register it with
 * {@link org.zkoss.zk.ui.util.Configuration#addRichlet} and map it with
 * {@link org.zkoss.zk.ui.util.Configuration#addRichletMapping}. The URL pattern is
 * relative to the path that the ZK loader servlet is mapped to in
 * {@code web.xml}. For example:
 * <pre>{@code
 * public class MyRichlet extends GenericRichlet {
 *     public void service(Page page) {
 *         Window w = new Window("Richlet Test", "normal", false);
 *         Label l = new Label();
 *         Button b = new Button("Change");
 *         b.addEventListener(Events.ON_CLICK, evt -> l.setValue("clicked"));
 *         w.appendChild(l);
 *         w.appendChild(b);
 *         w.setPage(page);
 *     }
 * }
 *
 * <richlet>
 *     <richlet-name>Test</richlet-name>
 *     <richlet-class>com.foo.MyRichlet</richlet-class>
 * </richlet>
 * <richlet-mapping>
 *     <richlet-name>Test</richlet-name>
 *     <url-pattern>/test/*</url-pattern>
 * </richlet-mapping>
 * }</pre>
 *
 * @author tomyeh
 * @see RichletConfig
 */
public interface Richlet {
	/** Called by the richlet container when the richlet is placed into service,
	 * before {@link #service} is called for the first time.
	 * @param config the configuration of this richlet, such as its
	 * initialization parameters
	 */
	public void init(RichletConfig config);

	/** Called by the richlet container when the richlet is taken out of
	 * service, such as when the Web application stops.
	 */
	public void destroy();

	/** Called by the richlet container to create the components of a new page
	 * each time a URL mapped to this richlet is requested.
	 * Attach the root components to the page with {@link Component#setPage}.
	 * @param page the page being created
	 * @throws Exception any exception thrown while creating the components
	 */
	public void service(Page page) throws Exception;

	/** Returns the default language definition that this richlet belongs to
	 * (never null).
	 *
	 * <p>The default language definition is used to initialize
	 * a page when the page is created to be served by this richlet.
	 * Note: you can use components from different languages as long as
	 * they belong to the same device type ({@link LanguageDefinition#getDeviceType}).
	 *
	 * <p>The default language definition controls the URIs used to
	 * render a desktop and a page, and the initial zscript code used
	 * to initialize the interpreter of a page.
	 *
	 * <p>For example, you can return
	 * {@code LanguageDefinition.lookup("xul/html")}.
	 * @return the default language definition, never null
	 */
	public LanguageDefinition getLanguageDefinition();
}
