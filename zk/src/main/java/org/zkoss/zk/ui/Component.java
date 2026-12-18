/* Component.java

	Purpose:
		
	Description:
		
	History:
		Mon May 30 21:03:47     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.zkoss.zk.au.AuService;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.ext.Scope;
import org.zkoss.zk.ui.metainfo.ComponentDefinition;
import org.zkoss.zk.ui.util.Template;

/**
 * A UI component: the server-side half of a UI element, whose client-side half
 * is a widget.
 *
 * <p>
 * There are two kinds of life cycles: one is page creation and the other is
 * asynchronous update.
 *
 * <h2>The Page Creation</h2>
 * <p>
 * The page creation occurs when a page is rendered for the first time.
 * The components are created from the page definition and then rendered
 * to the client.
 *
 * <h2>The Asynchronous Update</h2>
 * <p>
 * The asynchronous update occurs when the user does something in the browser, such
 * as changing the content of an input or clicking a button. Such actions
 * are packed as requests, queued in the browser, and then sent to the server at
 * the proper time. The server processes the events, and the changes made to
 * components are sent back to the client at the end of the execution.
 *
 * <p>For example, an event listener of a composer can attach new components;
 * the client is updated after the event has been processed:
 * <pre><code>
 * &#64;Wire
 * private Row row;
 *
 * &#64;Listen("onClick = #add")
 * public void add() {
 *     row.appendChild(new Label("New cell"));
 * }
 * </code></pre>
 *
 * <h2>No Synchronization Required</h2>
 * <p>
 * To simplify the development of components and applications, invocations of
 * component methods and event listeners are all serialized. In other words,
 * application and component developers need not worry about synchronization and other
 * thread issues (unless you are developing a background thread to handle long
 * operations).
 *
 * <p>
 * It also implies a limitation that you cannot access components belonging to
 * other desktops when processing an event.
 *
 * <h2>Develop Component</h2>
 * <p>
 * It is not recommended to implement this interface when developing a custom
 * component. Instead, extend {@link AbstractComponent}
 * or one of its specialized base component classes. Refer to <a href=
 * "https://docs.zkoss.org/zk_component_dev_essentials/creating_a_simple_zk_component"
 * >Creating a simple ZK Component</a>.
 *
 * @author tomyeh
 */
public interface Component extends Scope, java.io.Serializable, Cloneable {
	/** Returns the widget class (a.k.a., the widget type), or null
	 * if not available.
	 * The widget class is a JavaScript class, including the package name.
	 * For example, "zul.wnd.Window".
	 * <p>Default: the widget class is decided by the component definition
	 * ({@link ComponentDefinition}) and the mold ({@link #getMold}).
	 * <p>To override in Java, you could invoke {@link #setWidgetClass}.
	 * To override in ZUML, you could use the client namespace as follows.
	 * <pre>{@code
	 * <window xmlns:w="http://www.zkoss.org/2005/zk/client"
	 *   w:use="foo.MyWindow">
	 * </window>
	 * }</pre>
	 * <p>Note: for Ajax devices, the widget class must be non-null.
	 * @return the widget class name, or null if not available
	 * @since 5.0.0
	 * @see #setWidgetClass
	 */
	public String getWidgetClass();

	/** Sets the widget class (a.k.a., the widget type).
	 * The widget class is a JavaScript class, including the package name.
	 * For example, "zul.wnd.Window".
	 * @param clsnm the widget's class name at the client side.
	 * If null (or empty), the default one is used (see {@link #getWidgetClass}).
	 * @since 5.0.2
	 * @see #getWidgetClass
	 */
	public void setWidgetClass(String clsnm);

	/** Returns the component definition of this component (never null).
	 * @return the component definition
	 */
	public ComponentDefinition getDefinition();

	/** Returns the owner of the ID space that this component belongs to
	 * (never null).
	 * If this component itself implements {@link IdSpace}, this method
	 * returns itself.
	 * If it has an ancestor that implements {@link IdSpace},
	 * the ancestor is returned.
	 * Otherwise, the page it belongs to is returned. If it belongs to no page,
	 * a virtual ID space owned by its topmost ancestor is returned.
	 *
	 * <p>Each ID space defines an independent set of IDs. No component
	 * in the same ID space could have the same ID.
	 * To get any component in the same ID space, you could use
	 * {@link #getFellow}.
	 * See {@link IdSpace} for more details.
	 *
	 * <p>The ID space related methods include {@link #getFellow},
	 * {@link #getAttribute} and {@link #getAttributeOrFellow}.
	 * @return the owner of the ID space
	 */
	public IdSpace getSpaceOwner();

	/** Returns the ID.
	 *
	 * <p>Default: "" (an empty string; it means no ID at all).
	 *
	 * <p>If a component belongs to an ID space (see {@link IdSpace}),
	 * the ID must also be unique in the ID space it belongs to, i.e.,
	 * the space of the nearest ancestor implementing {@link IdSpace}.
	 * If it is a root component (i.e., without any parent),
	 * its ID must be unique among root components of the same page.
	 *
	 * <p>A page itself is also an ID space, so you could retrieve
	 * components in a page by use of {@link Page#getFellow}, unless
	 * the component is a descendant of another component that implements
	 * {@link IdSpace}. In this case, you have to retrieve the parent
	 * first (by use of {@link Page#getFellow}) and then use {@link #getFellow}
	 * against the owner of the ID space.
	 *
	 * <p>In zscript and EL, a component with an explicit ID can be accessed
	 * directly by the ID.
	 *
	 * @return the ID, or an empty string if it has none
	 * @see #setId
	 * @see Path
	 */
	public String getId();

	/** Sets the ID. The scope of uniqueness depends on whether this component
	 * is a root component. Refer to {@link #getId} for more details.
	 *
	 * @param id the identifier.
	 * You could specify null or an empty string to remove the ID.
	 * @exception UiException if the ID is not unique in its ID space or is a
	 * reserved name ({@link org.zkoss.zk.ui.sys.Names#isReserved}), or, for a
	 * component whose UUID is its ID ({@link org.zkoss.zk.ui.ext.RawId}), if
	 * another component of the desktop already uses it as its UUID
	 * @see #getId
	 * @see org.zkoss.zk.ui.select.Selectors
	 */
	public void setId(String id);

	/** Returns the desktop of this component,
	 * or null if this component doesn't belong to any desktop.
	 *
	 * <p>A component belongs to the desktop of the page it is attached to
	 * (by use of {@link #setPage} or {@link #setParent}). A component that is
	 * not attached to any page, such as one just created (even in an event
	 * listener), doesn't belong to any desktop and this method returns null;
	 * so does a component after it is detached (such as by {@link #detach}).
	 *
	 * <p>A component can be detached only in an execution of its own desktop,
	 * and it cannot be moved directly from a page of one desktop to a page of
	 * another desktop.
	 *
	 * <p>In summary, there are only two ways to handle components.
	 * <ol>
	 * <li>Handle them all in event listeners and don't access any components
	 * from other desktops. This is the simplest and clearest.</li>
	 * <li>Create components in another thread (other than an event listener)
	 * and attach them to a page (and then desktop) when an event is received.</li>
	 * </ol>
	 * @return the desktop, or null if this component doesn't belong to any desktop
	 */
	public Desktop getDesktop();

	/** Returns the page that this component belongs to, or null if
	 * it doesn't belong to any page.
	 *
	 * <p>When a component is created (a.k.a., constructed), it doesn't
	 * belong to any page. And, if a component doesn't belong to
	 * any page, it won't be displayed at the client.
	 *
	 * <p>When changing the parent ({@link #setParent}), the child component's
	 * page becomes the same as the parent's. In other words, a component
	 * is added to a page automatically if it becomes a child of
	 * another component that belongs to a page.
	 *
	 * <p>For root components, you have to invoke {@link #setPage}
	 * explicitly.
	 *
	 * @return the page, or null if this component doesn't belong to any page
	 * @see #setParent
	 * @see #setPage
	 */
	public Page getPage();

	/** Sets what page this component belongs to.
	 * If this component already belongs to the same page, nothing
	 * is changed.
	 *
	 * <p>For child components, the page they belong to is maintained
	 * automatically. You need to invoke this method only for root
	 * components.
	 *
	 * <p>Note: a component might be attached to a page due to invocations
	 * other than this method. For example, a component is attached
	 * if its parent is attached.
	 * To know whether it is attached, override
	 * {@link org.zkoss.zk.ui.sys.ComponentCtrl#onPageAttached}
	 * rather than this method.
	 *
	 * <p>If you would like to monitor whether a component is attached to or detached
	 * from a page, you could register a desktop listener implementing
	 * {@link org.zkoss.zk.ui.util.UiLifeCycle}.
	 *
	 * @param page the page to attach to, or null to detach this component
	 * from its page.
	 * @see #getPage
	 * @see org.zkoss.zk.ui.sys.ComponentCtrl#onPageAttached
	 * @see org.zkoss.zk.ui.sys.ComponentCtrl#onPageDetached
	 */
	public void setPage(Page page);

	/** Sets what page this component belongs to, and inserts
	 * this component right before the reference component.
	 *
	 * <p>For child components, the page they belong to is maintained
	 * automatically. You need to invoke this method only for root
	 * components.
	 *
	 * <p>It is similar to {@link #setPage}, except this component
	 * will be placed before the reference component.
	 * If the reference component is null, this component is placed
	 * at the end of all root components.
	 *
	 * @param page the page to attach to, or null to detach this component
	 * from its page.
	 * @param refRoot another root component used as a reference
	 * which this component will be placed before.
	 * If null, this component will be placed at the end of all
	 * root components (no matter whether it already belongs to the same page).
	 * @since 3.0.0
	 * @see #setPage
	 */
	public void setPageBefore(Page page, Component refRoot);

	/** Returns the UUID (universally unique ID), which is unique in the whole
	 * desktop. The UUID is generated automatically and is immutable, unless
	 * {@link org.zkoss.zk.ui.ext.RawId} is also implemented.
	 *
	 * <p>It is mainly used for communication between client and server
	 * and you rarely need to access it.
	 *
	 * <p>If {@link org.zkoss.zk.ui.ext.RawId} is implemented as part of
	 * a component, UUID is the same as {@link #getId} if {@link #setId}
	 * is ever called. It is designed to migrate HTML pages to ZK, such
	 * that the element ID could remain the same.
	 * @return the UUID
	 */
	public String getUuid();

	/** Returns a component of the specified ID in the same ID space.
	 * Components in the same ID space assigned with ID are called fellows.
	 *
	 * <p>Unlike {@link #getFellowIfAny}, it throws an exception if not found.
	 *
	 * @param id the ID of the fellow
	 * @return the fellow
	 * @exception ComponentNotFoundException if the fellow is not found
	 */
	public Component getFellow(String id);

	/** Returns a component of the specified ID in the same ID space.
	 * It is the same as {@code getSpaceOwner().getFellow(id, recurse)}.
	 *
	 * <p>Unlike {@link #getFellowIfAny(String, boolean)}, it throws {@link ComponentNotFoundException}
	 * if not found.
	 *
	 * @param id the ID of the fellow
	 * @param recurse whether to look up the parent ID space for the
	 * existence of the fellow
	 * @return the fellow
	 * @exception ComponentNotFoundException if the fellow is not found
	 * @since 5.0.0
	 */
	public Component getFellow(String id, boolean recurse) throws ComponentNotFoundException;

	/** Returns a component of the specified ID in the same ID space, or null
	 * if not found.
	 * <p>Unlike {@link #getFellow}, it returns null if not found.
	 * @param id the ID of the fellow
	 * @return the fellow, or null if not found
	 */
	public Component getFellowIfAny(String id);

	/** Returns a component of the specified ID in the same ID space, or null
	 * if not found.
	 * It is the same as {@code getSpaceOwner().getFellowIfAny(id, recurse)}.
	 *
	 * <p>Unlike {@link #getFellow(String, boolean)}, it returns null
	 * if not found.
	 *
	 * @param id the ID of the fellow
	 * @param recurse whether to look up the parent ID space for the
	 * existence of the fellow
	 * @return the fellow, or null if not found
	 * @since 5.0.0
	 */
	public Component getFellowIfAny(String id, boolean recurse);

	/** Returns all fellows in the same ID space as this component.
	 * Notice that only components that are assigned an ID are considered
	 * fellows.
	 * The returned collection is read-only.
	 * @return a read-only collection of the fellows, or an empty one if none
	 * @since 3.0.6
	 */
	public Collection<Component> getFellows();

	/** Returns whether there is a fellow named with the specified component ID
	 * in the same ID space as this component.
	 * It is the same as {@code getSpaceOwner().hasFellow(id, recurse)}.
	 *
	 * @param id the ID of the fellow
	 * @param recurse whether to look up the parent ID space for the
	 * existence of the fellow
	 * @return true if the fellow exists
	 * @since 5.0.0
	 */
	public boolean hasFellow(String id, boolean recurse);

	/** Returns whether a fellow exists in the same ID space as this component.
	 * @param compId the ID of the fellow
	 * @return true if the fellow exists
	 * @since 5.0.0
	 */
	public boolean hasFellow(String compId);

	/** Returns the next sibling, or null if it is the last child.
	 * @return the next sibling, or null if it is the last child
	 * @since 3.0.0
	 */
	public Component getNextSibling();

	/** Returns the previous sibling, or null if it is the first child.
	 * @return the previous sibling, or null if it is the first child
	 * @since 3.0.0
	 */
	public Component getPreviousSibling();

	/** Returns the first child component, or null if no child at all.
	 * @return the first child, or null if there is no child
	 * @since 3.0.0
	 */
	public Component getFirstChild();

	/** Returns the last child component, or null if no child at all.
	 * @return the last child, or null if there is no child
	 * @since 3.0.0
	 */
	public Component getLastChild();

	/** Used with {@link #getAttribute(String, int)} and related methods to denote
	 * custom attributes private to a component.
	 * <p>It is also known as the component attributes.
	 * <p>It is the same as {@link Component#getAttributes}.
	 */
	public static final int COMPONENT_SCOPE = 0;
	/** Used with {@link #getAttribute(String, int)} and related methods to denote
	 * custom attributes shared by the same ID space.
	 * <p>It is also known as the ID space attributes.
	 */
	public static final int SPACE_SCOPE = 1;
	/** Used with {@link #getAttribute(String, int)} and related methods to denote
	 * custom attributes shared by the same page.
	 * <p>It is also known as the page attributes.
	 * <p>It is the same as {@link Page#getAttributes}.
	 */
	public static final int PAGE_SCOPE = 2;
	/** Used with {@link #getAttribute(String, int)} and related methods to denote
	 * custom attributes shared by the same desktop.
	 * <p>It is also known as the desktop attributes.
	 * <p>It is the same as {@link Desktop#getAttributes}.
	 */
	public static final int DESKTOP_SCOPE = 3;
	/** Used with {@link #getAttribute(String, int)} and related methods to denote
	 * custom attributes shared by the same session.
	 * <p>It is also known as the session attributes.
	 * <p>It is the same as {@link Session#getAttributes}.
	 */
	public static final int SESSION_SCOPE = 4;
	/** Used with {@link #getAttribute(String, int)} and related methods to denote
	 * custom attributes shared by the whole application.
	 * <p>It is also known as the application attributes.
	 * <p>It is the same as {@link WebApp#getAttributes}.
	 */
	public static final int APPLICATION_SCOPE = 5;
	/** Used with {@link #getAttribute(String, int)} and related methods to denote
	 * custom attributes shared by the same request.
	 * <p>It is also known as the request attributes, or execution attributes.
	 * <p>It is the same as {@link Execution#getAttributes}.
	 */
	public static final int REQUEST_SCOPE = 6;

	/** Returns all custom attributes of the specified scope.
	 * You could reference them by use of componentScope, spaceScope, pageScope,
	 * requestScope and desktopScope in zscript and EL.
	 *
	 * <p>If scope is {@link #COMPONENT_SCOPE}, it means custom attributes private
	 * to this component.
	 * <p>If scope is {@link #SPACE_SCOPE}, it means custom attributes shared
	 * by components from the same ID space as this one's.
	 * <p>If scope is {@link #PAGE_SCOPE}, it means custom attributes shared
	 * by components from the same page as this one's.
	 * <p>If scope is {@link #DESKTOP_SCOPE}, it means custom attributes shared
	 * by components from the same desktop as this one's.
	 *
	 * @param scope one of {@link #COMPONENT_SCOPE}, {@link #SPACE_SCOPE},
	 * {@link #PAGE_SCOPE}, {@link #DESKTOP_SCOPE}, {@link #SESSION_SCOPE},
	 * {@link #REQUEST_SCOPE} or {@link #APPLICATION_SCOPE}
	 * @return the attributes of the scope, or an empty map if the scope is not available
	 * (such as the page scope of a component that belongs to no page)
	 */
	public Map<String, Object> getAttributes(int scope);

	/** Returns all custom attributes associated with this component, i.e.,
	 * {@link #COMPONENT_SCOPE}.
	 */
	public Map<String, Object> getAttributes();

	/** Returns the value of the specified custom attribute in the specified scope,
	 * or null if not defined.
	 *
	 * <p>If scope is {@link #COMPONENT_SCOPE}, it means attributes private
	 * to this component.
	 * <p>If scope is {@link #SPACE_SCOPE}, it means custom attributes shared
	 * by components from the same ID space as this one's.
	 * <p>If scope is {@link #PAGE_SCOPE}, it means custom attributes shared
	 * by components from the same page as this one's.
	 * <p>If scope is {@link #DESKTOP_SCOPE}, it means custom attributes shared
	 * by components from the same desktop as this one's.
	 *
	 * @param name the attribute name
	 * @param scope one of {@link #COMPONENT_SCOPE}, {@link #SPACE_SCOPE},
	 * {@link #PAGE_SCOPE}, {@link #DESKTOP_SCOPE}, {@link #SESSION_SCOPE},
	 * {@link #REQUEST_SCOPE} or {@link #APPLICATION_SCOPE}
	 * @return the value of the attribute, or null if not defined
	 */
	public Object getAttribute(String name, int scope);

	/** Returns the custom attribute associated with this component, i.e.,
	 * {@link #COMPONENT_SCOPE}.
	 */
	public Object getAttribute(String name);

	/** Returns whether the custom attribute is associated in the specified scope.
	 * <p>If scope is {@link #COMPONENT_SCOPE}, it means attributes private
	 * to this component.
	 * <p>If scope is {@link #SPACE_SCOPE}, it means custom attributes shared
	 * by components from the same ID space as this one's.
	 * <p>If scope is {@link #PAGE_SCOPE}, it means custom attributes shared
	 * by components from the same page as this one's.
	 * <p>If scope is {@link #DESKTOP_SCOPE}, it means custom attributes shared
	 * by components from the same desktop as this one's.
	 *
	 * <p>Notice that {@code null} is a valid value, so you cannot
	 * tell whether an attribute is associated by examining the return value
	 * of {@link #getAttribute}.
	 * @param name the attribute name
	 * @param scope one of {@link #COMPONENT_SCOPE}, {@link #SPACE_SCOPE},
	 * {@link #PAGE_SCOPE}, {@link #DESKTOP_SCOPE}, {@link #SESSION_SCOPE},
	 * {@link #REQUEST_SCOPE} or {@link #APPLICATION_SCOPE}
	 * @return true if the attribute is associated in the scope
	 * @since 5.0.0
	 */
	public boolean hasAttribute(String name, int scope);

	/** Returns whether the custom attribute is associated with this component,
	 * i.e., {@link #COMPONENT_SCOPE}.
	 * <p>Notice that {@code null} is a valid value, so you cannot
	 * tell whether an attribute is associated by examining the return value
	 * of {@link #getAttribute}.
	 * @since 5.0.0
	 */
	public boolean hasAttribute(String name);

	/** Sets the value of the specified custom attribute in the specified scope.
	 *
	 * <p>Note: a null value is stored as is. The attribute is removed
	 * (by {@link #removeAttribute}) if the value is null only when the library property
	 * {@code org.zkoss.zk.ui.component.autoRemoveNullAttribute.enabled} is true.
	 *
	 * <p>If scope is {@link #COMPONENT_SCOPE}, it means custom attributes private
	 * to this component.
	 * <p>If scope is {@link #SPACE_SCOPE}, it means custom attributes shared
	 * by components from the same ID space as this one's.
	 * <p>If scope is {@link #PAGE_SCOPE}, it means custom attributes shared
	 * by components from the same page as this one's.
	 * <p>If scope is {@link #DESKTOP_SCOPE}, it means custom attributes shared
	 * by components from the same desktop as this one's.
	 *
	 * @param name the attribute name
	 * @param value the value
	 * @param scope one of {@link #COMPONENT_SCOPE}, {@link #SPACE_SCOPE},
	 * {@link #PAGE_SCOPE}, {@link #DESKTOP_SCOPE}, {@link #SESSION_SCOPE},
	 * {@link #REQUEST_SCOPE} or {@link #APPLICATION_SCOPE}
	 * @return the previous value, or null if not set
	 * @exception IllegalStateException if this component doesn't belong to the specified scope
	 */
	public Object setAttribute(String name, Object value, int scope);

	/** Sets the custom attribute associated with this component, i.e.,
	 * {@link #COMPONENT_SCOPE}.
	 * @return the previous value, or null if not set
	 * @see #setAttribute(String, Object, int)
	 */
	public Object setAttribute(String name, Object value);

	/** Removes the specified custom attribute in the specified scope.
	 * <p>If scope is {@link #COMPONENT_SCOPE}, it means attributes private
	 * to this component.
	 * <p>If scope is {@link #SPACE_SCOPE}, it means custom attributes shared
	 * by components from the same ID space as this one's.
	 * <p>If scope is {@link #PAGE_SCOPE}, it means custom attributes shared
	 * by components from the same page as this one's.
	 * <p>If scope is {@link #DESKTOP_SCOPE}, it means custom attributes shared
	 * by components from the same desktop as this one's.
	 *
	 * @param name the attribute name
	 * @param scope one of {@link #COMPONENT_SCOPE}, {@link #SPACE_SCOPE},
	 * {@link #PAGE_SCOPE}, {@link #DESKTOP_SCOPE}, {@link #SESSION_SCOPE},
	 * {@link #REQUEST_SCOPE} or {@link #APPLICATION_SCOPE}
	 * @return the previous value, or null if not set
	 */
	public Object removeAttribute(String name, int scope);

	/** Removes the custom attribute associated with this component, i.e.,
	 * {@link #COMPONENT_SCOPE}.
	 */
	public Object removeAttribute(String name);

	/** Returns the custom attribute associated with this component,
	 * or the fellow of this component; or null if not found.
	 *
	 * <p>Notice that it doesn't check any variable defined in
	 * {@link org.zkoss.xel.VariableResolver}
	 * (of {@link Page#addVariableResolver}).
	 *
	 * @param name the attribute name
	 * @param recurse whether to look up the parent component for the
	 * existence of the attribute.<br>
	 * Notice that, if recurse is false and this component is not an ID
	 * space owner, it won't look at the fellow.<br>
	 * If recurse is true, it will look up all parents, page, desktop,
	 * session and application until found. If any of them is a space owner,
	 * the fellows will be searched.
	 * @return the attribute value or the fellow, or null if not found
	 * @since 5.0.0
	 */
	public Object getAttributeOrFellow(String name, boolean recurse);

	/** Returns the shadow variable associated with this component or its parent
	 * component; or null if not found.
	 *
	 * <p>Notice that it doesn't check any variable defined in
	 * {@link org.zkoss.xel.VariableResolver}
	 * (of {@link Page#addVariableResolver}).
	 *
	 * @param name the variable name
	 * @param recurse whether to look up the parent component for the
	 * existence of the shadow variable.<br>
	 * If recurse is true, it looks up all parents until found, searching
	 * the attributes of each parent and the shadow elements it hosts.
	 * @return the shadow variable, or null if not found
	 * @since 8.0.0
	 */
	public Object getShadowVariable(String name, boolean recurse);

	/** Returns the shadow variable enclosed with the base component, which is
	 * associated with this component or its parent component; or null if not found.
	 *
	 * <p>Notice that it doesn't check any variable defined in
	 * {@link org.zkoss.xel.VariableResolver}
	 * (of {@link Page#addVariableResolver}).
	 *
	 * @param baseChild the base component to seek the variable.
	 * @param name the variable name
	 * @param recurse whether to look up the parent component for the
	 * existence of the shadow variable.<br>
	 * If recurse is true, it looks up all parents until found, searching
	 * the attributes of each parent and the shadow elements it hosts.
	 * @return the shadow variable, or null if not found
	 * @see Component#getShadowVariable(String, boolean)
	 * @since 8.0.1
	 */
	public Object getShadowVariable(Component baseChild, String name, boolean recurse);

	/** Returns whether a custom attribute is associated with this component,
	 * or the fellow of this component.
	 *
	 * <p>Notice that it doesn't check any variable defined in
	 * {@link org.zkoss.xel.VariableResolver}
	 * (of {@link Page#addVariableResolver}).
	 *
	 * @param name the attribute name or the fellow's ID
	 * @param recurse whether to look up the parent component for the
	 * existence of the attribute.<br>
	 * Notice that, if recurse is false and this component is not an ID
	 * space owner, it won't look at the fellow.<br>
	 * If recurse is true, it will look up all parents, page, desktop,
	 * session and application until found. If any of them is a space owner,
	 * the fellows will be searched.
	 * @return true if the attribute or the fellow exists
	 * @since 5.0.0
	 */
	public boolean hasAttributeOrFellow(String name, boolean recurse);

	/** Returns whether this component is stub-only.
	 * By stub-only, we mean we don't need to maintain the states of
	 * the component at the server side.
	 * <p>There are three possible values: "true", "false" and "inherit".
	 * <p>Default: "inherit".
	 * <p>Notice that the native components will be stub-ized, no matter
	 * whether this property is set. Though rarely required, you could control
	 * whether to stub-ize the native components with
	 * a component attribute called {@link org.zkoss.zk.ui.sys.Attributes#STUB_NATIVE}.
	 * @return "true", "false" or "inherit"
	 * @since 5.0.4
	 * @see #setStubonly(String)
	 */
	public String getStubonly();

	/** Sets whether this component is stub-only.
	 * By stub-only, we mean we don't need to maintain the states of
	 * the component at the server side.
	 * <p>"inherit" means the same as the parent's stub-only;
	 * "false" is assumed if none of the parents is specified with stub-only.
	 * <p>If a component is set to stub-only, the application running at
	 * the server shall not access it anymore after it is rendered to the client.
	 * The ZK loader will try to minimize the memory footprint by merging
	 * stub-only components and replacing with light-weight components.
	 * <p>However, the event listeners and handlers are preserved, so
	 * they will be invoked if the corresponding event is received.
	 * Since the original component is gone, the event is the more generic
	 * format: an instance of {@link org.zkoss.zk.ui.event.Event}
	 * (rather than MouseEvent or others).
	 * <p>If a component is stub-only, the application usually accesses it only
	 * at the client since all widgets are preserved at the client (so are events).
	 * @param stubonly whether it is stub-only. The allowed values include
	 * "true", "false" and "inherit".
	 * @exception UiException if the value is not one of the allowed values
	 * @since 5.0.4
	 * @see #getStubonly
	 */
	public void setStubonly(String stubonly);

	/** Sets whether this component is stub-only.
	 * It is the same as {@code setStubonly(stubonly ? "true" : "false")}.
	 * @param stubonly true for stub-only, false for not
	 * @since 6.0.0
	 */
	public void setStubonly(boolean stubonly);

	/** Returns the component names declared on this component, or null if not specified.
	 * <p>The default implementation returns null.
	 * @return the component names, or null if not specified
	 * @since 11.0.0
	 * @see #setStubonlyDescendants
	 */
	default String getStubonlyDescendants() {
		return null;
	}

	/** Sets the names of the descendant components that are stub-only.
	 * <p>A descendant becomes stub-only if this component or any other ancestor
	 * lists its component name, or lists "*". The component name is the name of
	 * its component definition, i.e., the ZUL element name (case-sensitive).
	 * A component that specifies "true" or "false" by {@link #setStubonly(String)}
	 * is not matched, and neither are its descendants by the names of its ancestors.
	 * A component implementing {@link IdSpace}, with binding annotations, or registered
	 * with a binder is not matched; its descendants can still be matched.
	 * A component in the paging mold, using child cropping (such as render-on-demand),
	 * or hosting shadow elements, such as forEach, and all its descendants are never
	 * matched, even by the names they declare.
	 * Components that require server-side child state, such as a Grid without a model,
	 * also exclude their entire subtree from these rules. This preserves sorting that
	 * is enabled after rendering.
	 * Unlike {@link #setStubonly(String)}, a matched descendant does not make its
	 * own children stub-only, and this component itself is not affected.
	 * <p>Do not match the children that a live component manages, such as
	 * listitem, row, treeitem, tab or comboitem. List listcell, cell or treecell
	 * instead only if the server neither sorts nor reads them.
	 * Likewise, do not match a component whose unmatched children rely on it as
	 * their parent, such as tabbox, tabs, tabpanels, grid, rows, listbox, tree,
	 * treechildren, combobox, radiogroup, hbox or vbox.
	 * "*" matches these components too, so exclude them with stubonly="false"
	 * or list the names explicitly instead.
	 * Nor list a component the server still accesses after rendering, such as one
	 * wired to a composer or looked up by getFellow, since a stub-only component
	 * is replaced and the reference no longer reaches the client.
	 * <p>Default: null.
	 * <p>The default implementation throws {@link UnsupportedOperationException};
	 * {@link AbstractComponent} implements it.
	 * @param names the component names separated by comma or space,
	 * such as "div, label", or "*" for all descendants. Null or empty clears it.
	 * @since 11.0.0
	 */
	default void setStubonlyDescendants(String names) {
		throw new UnsupportedOperationException();
	}

	/** Returns the parent component, or null if this is the root component.
	 * @return the parent, or null if this is the root component
	 */
	public Component getParent();

	/** Sets the parent component.
	 *
	 * <p>Note: {@link #setParent} always calls back {@link #insertBefore}
	 * and/or {@link #removeChild},
	 * while {@link #insertBefore} and {@link #removeChild}
	 * always call back {@link #setParent},
	 * if the parent is changed. Thus, you don't need to override
	 * both {@link #insertBefore} and {@link #setParent}, if you want
	 * to customize the behavior.
	 * @param parent the new parent, or null to detach this component
	 * from its parent
	 * @see #getParent
	 */
	public void setParent(Component parent);

	/** Returns a live list of children.
	 * By live, we mean the developer could add or remove a child by manipulating the returned list directly.
	 * @param <T> the type of the child components
	 * @return the live list of children
	 */
	public <T extends Component> List<T> getChildren();

	/** Returns the root of this component.
	 * @return the topmost ancestor, or this component itself if it has no parent
	 */
	public Component getRoot();

	/** Returns whether this component is visible.
	 * <p>Default: true.
	 * @return true if this component itself is visible
	 * @see Components#isRealVisible
	 * @see #setVisible
	 */
	public boolean isVisible();

	/** Sets whether this component is visible.
	 * Both visible and invisible components are rendered in the browser's DOM,
	 * but an invisible component's DOM elements are hidden with CSS {@code display:none}.
	 * Since a DOM element is hidden with its parent, a component is
	 * visible only if all of its parents are also visible.
	 * To remove a component's DOM elements, use {@link #detach()}.
	 * @param visible whether this component is visible
	 * @return the previous visibility
	 * @see #isVisible
	 */
	public boolean setVisible(boolean visible);

	/** Inserts a child before the reference child.
	 *
	 * <p>You could use {@link #setParent} or {@link #appendChild}
	 * instead of this method, unless
	 * you want to control where to put the child.
	 *
	 * <p>Note: {@link #setParent} always calls back {@link #insertBefore}
	 * and/or {@link #removeChild},
	 * while {@link #insertBefore} and {@link #removeChild}
	 * always call back {@link #setParent},
	 * if the parent is changed. Thus, you don't need to override
	 * both {@link #insertBefore} and {@link #setParent}, if you want
	 * to customize the behavior.
	 *
	 * <p>If you would like to monitor whether a component is attached to or detached
	 * from a page, you could register a desktop listener implementing
	 * {@link org.zkoss.zk.ui.util.UiLifeCycle}.
	 *
	 * @param newChild the new child to be inserted.
	 * @param refChild the child before which you want the new child
	 * to be inserted. If null, the new child is appended to the end.
	 * @return true if newChild is added successfully or moved;
	 * false if it already has the specified child and the order doesn't
	 * change.
	 */
	public boolean insertBefore(Component newChild, Component refChild);

	/** Appends a child.
	 * A shortcut to {@code insertBefore(child, null)}.
	 *
	 * @param child the child to append
	 * @return true if the child is added successfully or moved
	 * @see #insertBefore
	 */
	public boolean appendChild(Component child);

	/** Removes a child. The child is not actually removed.
	 * Rather, it is detached (see {@link #detach}) and it will be removed
	 * if it is no longer used.
	 *
	 * <p>You could use {@link #setParent} with null instead of this method.
	 *
	 * <p>Note: {@link #setParent} always calls back {@link #insertBefore}
	 * and/or {@link #removeChild},
	 * while {@link #insertBefore} and {@link #removeChild}
	 * always call back {@link #setParent},
	 * if the parent is changed. Thus, you don't need to override
	 * both {@link #insertBefore} and {@link #setParent}, if you want
	 * to customize the behavior.
	 *
	 * <p>If you would like to monitor whether a component is attached to or detached
	 * from a page, you could register a desktop listener implementing
	 * {@link org.zkoss.zk.ui.util.UiLifeCycle}.
	 *
	 * @param child the child to remove
	 * @return true if child is removed successfully; false if it doesn't
	 * have the specified child
	 */
	public boolean removeChild(Component child);

	/** Detaches this component such that it won't belong to any page.
	 * If you don't call {@link #setParent} or {@link #setPage} to
	 * attach it to any page, it will be removed automatically
	 * (from the client) after the current event is processed.
	 */
	public void detach();

	/** Returns the mold used to render this component.
	 * <p>Default: "default"
	 * <p>Since 5.0, the default can be overridden by specifying a library property.
	 * For example, if the component's class name is {@code org.zkoss.zul.Button},
	 * then you can override the default mold by specifying the property
	 * called "org.zkoss.zul.Button.mold" with the mold you want
	 * in zk.xml. For example,
	 * <pre>{@code
	 * <library-property>
	 *   <name>org.zkoss.zul.Button.mold</name>
	 *   <value>trendy</value>
	 * </library-property>
	 * }</pre>
	 * <p>Notice that it doesn't affect the deriving classes. If you want
	 * to change the deriving class's default mold, you have to specify
	 * them explicitly, too.
	 *
	 * @return the mold
	 * @see #setMold
	 * @see org.zkoss.zk.ui.metainfo.ComponentDefinition
	 */
	public String getMold();

	/** Sets the mold to render this component.
	 *
	 * <p>If the mold changes the widget class, the component is
	 * invalidated (re-rendered); otherwise, only the mold is updated at the client.
	 *
	 * @param mold the mold. If null or empty, "default" is assumed.
	 * @exception UiException if the mold is not defined for this component
	 * @see #getMold
	 * @see org.zkoss.zk.ui.metainfo.ComponentDefinition
	 */
	public void setMold(String mold);

	/** Adds an event listener to the specified event name for this component
	 * with the given priority.
	 *
	 * <p>You could register a listener to all components in the same page
	 * by use of {@link Page#addEventListener}.
	 *
	 * <h4>Version Difference</h4>
	 * <p>In ZK 5.0 and earlier, the second registration is ignored if an event
	 * listener has been registered twice.
	 * However, since 6.0.0, it won't be ignored. If a listener has
	 * been registered multiple times, it will be invoked multiple times.
	 * <p>If you prefer to ignore the second registration, you could specify
	 * a library property called "org.zkoss.zk.ui.EventListener.duplicateIgnored"
	 * to true. Then, if the listener has been registered with the same priority,
	 * false is returned; with a different priority, it is re-registered with
	 * the new one.
	 *
	 * @param priority the priority of the event. The higher the priority is, the earlier it
	 * is invoked.<br>
	 * <b>Notice:</b>
	 * <ul>
	 * <li>If the priority equals or is greater than 1000, the event listener will
	 * be invoked before the event handlers registered in a ZUML page
	 * (i.e., the onXxx attribute declared in ZUML).
	 * On the other hand, if the priority is lower than 1000, it is invoked
	 * after the ZUML's event handler.</li>
	 * <li>The priority registered by {@link #addEventListener(String, EventListener)} is 0.</li>
	 * <li>Applications shall not use the priority higher than 10,000 and
	 * lower than -10,000 since they are reserved for component development.</li>
	 * </ul>
	 * @param evtnm what event to listen to (never null)
	 * @param listener the event listener (never null)
	 * @return whether the listener is added successfully
	 * @exception IllegalArgumentException if evtnm or listener is null,
	 * or evtnm is not a valid event name
	 * @see Page#addEventListener
	 * @since 6.0.0
	 */
	public boolean addEventListener(int priority, String evtnm, EventListener<? extends Event> listener);

	/** Adds an event listener to the specified event name for this component.
	 * The priority is assumed to be 0.
	 *
	 * <p>You could register a listener to all components in the same page
	 * by use of {@link Page#addEventListener}.
	 *
	 * <h4>Version Difference</h4>
	 * <p>In ZK 5.0 and earlier, the second registration is ignored if an event
	 * listener has been registered twice.
	 * However, since 6.0.0, it won't be ignored. If a listener has
	 * been registered multiple times, it will be invoked multiple times.
	 * <p>If you prefer to ignore the second registration, you could specify
	 * a library property called "org.zkoss.zk.ui.EventListener.duplicateIgnored"
	 * to true.
	 *
	 * @param evtnm what event to listen to (never null)
	 * @param listener the event listener (never null)
	 * @return whether the listener is added successfully
	 * @see #addEventListener(int, String, EventListener)
	 * @see Page#addEventListener
	 */
	public boolean addEventListener(String evtnm, EventListener<? extends Event> listener);

	/** Removes an event listener.
	 * @param evtnm the event name (never null)
	 * @param listener the event listener to remove (never null)
	 * @return whether the listener is removed; false if it was never added.
	 */
	public boolean removeEventListener(String evtnm, EventListener<? extends Event> listener);

	/** Returns whether the event listener is available.
	 *
	 * <p>Unlike {@link org.zkoss.zk.ui.event.Events#isListened},
	 * this method checks only the event listener registered by
	 * {@link #addEventListener}.
	 *
	 * @param evtnm the event name
	 * @param asap whether to check only non-deferrable listeners,
	 * i.e., not implementing {@link org.zkoss.zk.ui.event.Deferrable},
	 * or {@link org.zkoss.zk.ui.event.Deferrable#isDeferrable} is false.
	 * @return true if a listener is available
	 * @see org.zkoss.zk.ui.event.Deferrable
	 * @see org.zkoss.zk.ui.event.Events#isListened
	 * @see Component#addEventListener
	 */
	public boolean isListenerAvailable(String evtnm, boolean asap);

	/** Returns an iterable collection of the event listeners for the given event.
	 * <p>Note: it is OK to invoke {@link #addEventListener} or {@link #removeEventListener}
	 * when iterating through the event listeners with the returned collection.
	 * <p>To remove an event listener from the returned iterable collection,
	 * you could invoke {@link Iterable#iterator}'s {@link Iterator#remove}.
	 * @param evtnm the event name
	 * @return the iterable of the listeners, or an empty one if there is none
	 * @since 6.0.0
	 */
	public Iterable<EventListener<? extends Event>> getEventListeners(String evtnm);

	/** Adds a forward condition to forward the event received
	 * by this component to another component.
	 *
	 * <p>Default: no forward condition at all.
	 *
	 * <p>Once the condition is added, an event called {@code targetEvent}
	 * is posted to the {@code target} component
	 * when this component receives the {@code originalEvent} event.
	 *
	 * @param originalEvent the original event that was received
	 * by this component. If null, "onClick" is assumed.
	 * @param target the target component to receive the event.
	 * If null, the space owner {@link #getSpaceOwner} is assumed.
	 * If null and the space owner is the page, the root component is assumed.
	 * @param targetEvent the target event that the target component
	 * will receive.
	 * If null, it is the same as the original event.
	 * @return whether it is added successfully.
	 * It returns false if the condition was already added before.
	 * @since 3.0.0
	 * @see #removeForward(String, Component, String)
	 * @see #addForward(String, Component, String, Object)
	 */
	public boolean addForward(String originalEvent, Component target, String targetEvent);

	/** Adds a forward condition to forward the event received
	 * by this component to another component, specified with a path.
	 *
	 * <p>Note: the target component is retrieved from the path each time
	 * the event is received. Thus, you can reference a component
	 * that is created later.
	 *
	 * @param originalEvent the original event that was received
	 * by this component. If null, "onClick" is assumed.
	 * @param targetPath the target component's path related to this component.
	 * If ".", this component is assumed.
	 * If null, the space owner is assumed.
	 * If null and the space owner is the page, the root component is assumed.
	 * @param targetEvent the target event that the target component
	 * will receive.
	 * If null, it is the same as the original event.
	 * @return whether it is added successfully.
	 * It returns false if the condition was already added before.
	 * @see #addForward(String, Component, String)
	 * @see #removeForward(String, String, String)
	 * @since 3.0.0
	 */
	public boolean addForward(String originalEvent, String targetPath, String targetEvent);

	/** Adds a forward condition to forward the event received
	 * by this component to another component with extra event data.
	 *
	 * @param originalEvent the original event that was received by this component
	 * @param target the target component to receive the event
	 * @param targetEvent the target event that the target component will receive
	 * @param eventData the extra data that can be retrieved by
	 * {@link org.zkoss.zk.ui.event.ForwardEvent#getData}.
	 * @return true if the forward is added or its event data is updated; false if the
	 * same forward already exists
	 * @see #addForward(String, Component, String)
	 * @since 3.0.6
	 */
	public boolean addForward(String originalEvent, Component target, String targetEvent, Object eventData);

	/** Adds a forward condition to forward the event received
	 * by this component to another component of the specified path
	 * with extra event data.
	 *
	 * @param originalEvent the original event that was received by this component
	 * @param targetPath the target component's path related to this component
	 * @param targetEvent the target event that the target component will receive
	 * @param eventData the extra data that can be retrieved by
	 * {@link org.zkoss.zk.ui.event.ForwardEvent#getData}.
	 * @return true if the forward is added or its event data is updated; false if the
	 * same forward already exists
	 * @see #addForward(String, String, String)
	 * @since 3.0.6
	 */
	public boolean addForward(String originalEvent, String targetPath, String targetEvent, Object eventData);

	/** Removes a forward condition that was added by
	 * {@link #addForward(String, Component, String)}.
	 * If no such forward condition exists, nothing happens and false is returned.
	 *
	 * @param originalEvent the original event that was received
	 * by this component.
	 * It must be the same as the one passed to {@link #addForward(String, Component, String)}.
	 * @param target the target component to receive the event.
	 * It must be the same as the one passed to {@link #addForward(String, Component, String)}.
	 * @param targetEvent the target event that the target component will receive.
	 * It must be the same as the one passed to {@link #addForward(String, Component, String)}.
	 * @return whether the forward is removed successfully.
	 * It returns false if the forward condition is not found.
	 * @see #addForward(String, Component, String)
	 * @since 3.0.0
	 */
	public boolean removeForward(String originalEvent, Component target, String targetEvent);

	/** Removes a forward condition that was added by
	 * {@link #addForward(String, String, String)}.
	 * If no such forward condition exists, nothing happens and false is returned.
	 *
	 * @param originalEvent the original event that was received
	 * by this component.
	 * It must be the same as the one passed to {@link #addForward(String, String, String)}.
	 * @param targetPath the target component's path related to this component.
	 * If ".", this component is assumed.
	 * If null, the space owner is assumed.
	 * If null and the space owner is the page, the root component is assumed.
	 * @param targetEvent the target event that the target component will receive.
	 * It must be the same as the one passed to {@link #addForward(String, String, String)}.
	 * @return whether the forward is removed successfully.
	 * It returns false if the forward condition is not found.
	 * @see #addForward(String, String, String)
	 * @since 3.0.0
	 */
	public boolean removeForward(String originalEvent, String targetPath, String targetEvent);

	/** Returns whether this component needs to be redrawn at the client.
	 * <p>Application developers rarely need to call this method.
	 * <p>Note:
	 * <ol>
	 * <li>It always returns true if it doesn't belong to any page
	 * (since redraw is required if it is attached to a page later).</li>
	 * <li>It always returns true if the current execution is not an
	 * asynchronous update (so redrawing is always required).</li>
	 * <li>If its parent is invalidated, this component will be redrawn
	 * too, but this method returns false if {@link #invalidate}
	 * was not called against this component.</li>
	 * </ol>
	 * @return true if this component needs to be redrawn
	 * @since 3.0.5
	 */
	public boolean isInvalidated();

	/** Invalidates this component by setting the dirty flag
	 * such that the whole content of this component and its dependencies
	 * will be redrawn later.
	 * And, the widget associated with this component and all its
	 * descendants at the client will be deleted and recreated, too.
	 *
	 * <p>If the application is totally controlled by the server side
	 * (i.e., you don't write client codes), you rarely need to access
	 * this method.
	 *
	 * <p>It can be called only in the request-processing and event-processing
	 * phases. However, it is NOT allowed in the rendering phase.
	 * It does nothing if this component doesn't belong to any page.
	 */
	public void invalidate();

	/** Initializes the properties (a.k.a. members)
	 * based on what are defined in the component definition.
	 *
	 * <p>This method is invoked automatically if a component is created
	 * by evaluating a ZUML page, i.e., if it is specified as an element
	 * of a ZUML page.
	 *
	 * <p>On the other hand, if it is created manually (by program),
	 * developers might choose to invoke this method or not,
	 * depending on whether they want to
	 * initialize the component with the properties
	 * defined in the ZUML page ({@link org.zkoss.zk.ui.metainfo.PageDefinition})
	 * and the language definition ({@link org.zkoss.zk.ui.metainfo.LanguageDefinition}).
	 *
	 * <p>Notice that, since 5.0.7, custom-attributes are applied automatically
	 * in the constructor of {@link AbstractComponent}, so they are always
	 * available no matter whether this method is called or not.
	 */
	public void applyProperties();

	/** Sets or removes an event listener of the peer widget.
	 * If there is an event listener associated with the same event,
	 * the previous one will be replaced and returned.
	 *
	 * @param evtnm the event name, such as onClick (never null)
	 * @param script the script to handle the event. If null, the event
	 * handler is removed.
	 * @return the previous script if any
	 * @see #getWidgetListener
	 * @since 5.0.0
	 */
	public String setWidgetListener(String evtnm, String script);

	/** Returns the script of the client event, or null if not found.
	 * @param evtnm the event name, such as onClick
	 * @return the script, or null if not found
	 * @since 5.0.0
	 * @see #setWidgetListener
	 */
	public String getWidgetListener(String evtnm);

	/** Returns a read-only collection of event names (String) to which
	 * listeners of the peer widget are assigned, or
	 * an empty collection if none is registered.
	 * @return the event names, or an empty set if none
	 * @since 5.0.0
	 */
	public Set<String> getWidgetListenerNames();

	/** Sets or removes a method or a property of the peer widget (at the client).
	 * If there is a method or a property associated with the same name,
	 * the previous one will be replaced and returned.
	 * <p>For example,
	 * <pre>{@code
	 * comp.setWidgetOverride("setValue", "function (value) {}"); //override a method
	 * comp.setWidgetOverride("myfield", "new Date()"); //override a property
	 * }</pre>
	 *
	 * <p>If there is no previous method or property, the method/property will
	 * be assigned directly.
	 *
	 * <p>Notice that, unlike {@link #setWidgetListener}, if the method has been sent
	 * to the client for update, it cannot be removed by calling this method
	 * with a null value.
	 * In other words, invoking this method with a null value only removes
	 * the method override if it has not YET been sent to the client.
	 *
	 * <p>The previous method/property can be accessed by {@code this.$xxx}. For example
	 * <pre>{@code
	 * function (value, fromServer) {
	 *   this.$setValue(value, fromServer);
	 *   if (this.desktop) {
	 *     this._cnt = !this._cnt;
	 *     this.setStyle('background:' + (this._cnt ? 'red' : 'green'));
	 *   }
	 * }
	 * }</pre>
	 *
	 * <p>Notice that, since it is not extending, {@code this.$super} references
	 * the superclass's method, rather than the <i>old</i> method.
	 *
	 * @param name the property name to override,
	 * such as {@code setValue} and {@code miles}.
	 * @param script the method definition, such as {@code function (arg) {...}},
	 * or a value, such as {@code 123} and {@code new Date()}.
	 * If not null, this method will be added to the peer widget.
	 * If there was a method with the same name, it will be renamed to
	 * <code>$<i>name</i></code> so you can call it back.
	 * <pre>{@code
	 * <label w:setValue="function (value) {
	 *   this.$setValue(value); //old method
	 * }"/>
	 * }</pre>
	 * If null, the previous method, if any, will be restored.
	 * @return the previous script if any
	 * @see #getWidgetOverride
	 * @since 5.0.0
	 */
	public String setWidgetOverride(String name, String script);

	/** Returns the script of the method definition to override
	 * the widget's method, or null if not found.
	 * @param name the property name
	 * @return the script of the method definition, or null if not found
	 * @since 5.0.0
	 * @see #setWidgetOverride
	 */
	public String getWidgetOverride(String name);

	/** Returns a read-only collection of the property names (String) that
	 * shall be overridden, or an empty collection if none is registered.
	 * @return the property names, or an empty set if none
	 * @since 5.0.0
	 */
	public Set<String> getWidgetOverrideNames();

	/** Sets or removes a DOM attribute of the peer widget (at the client).
	 * ZK passes the attributes directly to the DOM element generated
	 * at the client.
	 * <p>Notice that {@link #setWidgetOverride} or {@link #setWidgetListener}
	 * are used to customize the peer widget, while {@link #setClientAttribute(String, String)}
	 * customizes the DOM element of the peer widget directly.
	 *
	 * <p>Unlike {@link #setWidgetOverride} or {@link #setWidgetListener},
	 * {@link #setClientAttribute} has no effect if the widget has been
	 * generated at the client, unless {@link #invalidate} is called.
	 *
	 * @param name the attribute name to generate to the DOM element,
	 * such as {@code onload} (never null).
	 * Unlike {@link #setWidgetOverride}, the name might contain
	 * non-alphanumeric characters, such as colon and dash.
	 * @param value the value of the attribute. It could be anything
	 * depending on the attribute.
	 * If null, the attribute will be removed. Make sure to specify an empty
	 * string if you want an attribute with an empty value.
	 * @return the previous value if any
	 * @since 8.0.0
	 * @see #getClientAttribute
	 */
	public String setClientAttribute(String name, String value);

	/** Returns the value of a DOM attribute, or null if not set.
	 * @param name the attribute name
	 * @return the value of the attribute, or null if not set
	 * @since 8.0.0
	 * @see #setClientAttribute(String, String)
	 */
	public String getClientAttribute(String name);

	/** Sets a DOM data attribute of the peer widget (at the client).
	 * If it had a previous value, the component is invalidated.
	 * ZK passes the attributes directly to the DOM element generated
	 * at the client.
	 * <p>Notice that the name is prefixed with "data-" automatically.
	 * @param name the attribute name to generate to the DOM element,
	 * such as {@code mask}.
	 * @param value the value of the attribute. It could be anything
	 * depending on the attribute.
	 * If null, the attribute will be removed. Make sure to specify an empty
	 * string if you want an attribute with an empty value.
	 * @return the previous value if any
	 * @since 8.0.0
	 * @see #getClientDataAttribute(String)
	 */
	public String setClientDataAttribute(String name, String value);

	/** Returns the value of a DOM data attribute, or null if not set.
	 * <p>Notice that the name is prefixed with "data-" automatically.
	 * @param name the attribute name, without the "data-" prefix
	 * @return the value of the attribute, or null if not set
	 * @since 8.0.0
	 * @see #setClientDataAttribute(String, String)
	 */
	public String getClientDataAttribute(String name);

	/** Returns a read-only collection of additional DOM attributes that shall be
	 * generated. That is, they are the attributes added by {@link #setClientAttribute}.
	 * @return the names of the DOM attributes, or an empty set if none
	 * @since 5.0.3
	 */
	public Set<String> getWidgetAttributeNames();

	/** Returns the template of the given name, or null if not available.
	 * @param name the template's name
	 * @return the template, or null if not available
	 * @since 6.0.0
	 * @see #setTemplate
	 */
	public Template getTemplate(String name);

	/** Sets a UI template which could be retrieved later
	 * with {@link #getTemplate}.
	 * @param name the template's name. It cannot be empty or null.
	 * @param template the template to assign. If it is null, the previous
	 * template, if any, will be removed
	 * @return the previous template, if any
	 * @see #getTemplate
	 */
	public Template setTemplate(String name, Template template);

	/** Returns a read-only set of the names of all templates.
	 * @return the names of the templates, or an empty set if none
	 * @since 6.0.0
	 */
	public Set<String> getTemplateNames();

	/** Sets an AU service to process the AU request before the component's
	 * default handling.
	 * This method is used if you want to send some custom requests
	 * from the client (by your application).
	 * <p>If {@link AuService#service} returns true, the request is considered
	 * processed and the component's default handling is skipped; otherwise,
	 * the component handles it as usual (converting it to an event).
	 * <p>To provide an AU service for the AU requests
	 * targeting the desktop, use {@link Desktop#addListener}.
	 * @param service the AU service, or null to remove it
	 * @since 5.0.0
	 * @see #getAuService
	 */
	public void setAuService(AuService service);

	/** Returns an AU service to process the AU request before the component's
	 * default handling.
	 * <p>Default: null
	 * @return the AU service, or null if none
	 * @since 5.0.0
	 * @see #setAuService
	 */
	public AuService getAuService();

	/** Returns the AU tag for this widget.
	 * The AU tag is used to tag the AU requests sent by the peer widget.
	 * For instance, if the AU tag is {@code xxx,yyy} and the desktop's
	 * request path ({@link Desktop#getRequestPath}) is {@code /foo.zul}, then
	 * the URL of the AU request will contain {@code /_/foo.zul/xxx,yyy}.
	 * <p>Default: null (no AU tag for this widget).
	 * @return the AU tag, or null if none
	 * @since 6.0.0
	 * @see #setAutag
	 */
	public String getAutag();

	/** Sets the AU tag for this widget.
	 * The AU tag is used to tag the AU requests sent by the peer widget.
	 * @param tag the AU tag. Both an empty string and null are considered as null,
	 * i.e., no AU tag for this widget.
	 * @since 6.0.0
	 * @see #getAutag
	 */
	public void setAutag(String tag);

	/** Clones the component.
	 * All of its children and descendants are cloned.
	 * Also, IDs are preserved.
	 * @return the new component. Notice that it doesn't belong to any page, nor
	 * desktop. It doesn't have a parent, either.
	 */
	public Object clone();

	/** Finds the first component that matches the given CSS3 selector.
	 * @param selector the CSS3 selector. For example, {@code comp.query("#id div")}.
	 * @return the first matched component, or null if not found
	 * @since 6.0.0
	 * @see #queryAll
	 */
	public Component query(String selector);

	/** Returns an iterable object for components that match the given CSS3 selector.
	 * <p>Notice: this method traverses the whole component tree, only if
	 * you iterate through the whole iterable object.
	 * In other words, the performance is good, and you can iterate it to
	 * find the object that matches your criteria.
	 *
	 * @param selector the CSS3 selector. For example, {@code comp.queryAll("#id div")}.
	 * @return all matched components, or an empty iterable if none is found.
	 * @since 6.0.0
	 * @see #query
	 */
	public Iterable<Component> queryAll(String selector);
}
