/* Desktop.java

	Purpose:
		
	Description:
		
	History:
		Fri Dec  9 16:27:21     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.util.Collection;
import java.util.Map;

import org.zkoss.util.media.Media;
import org.zkoss.zk.device.Device;
import org.zkoss.zk.ui.ext.Scope;
import org.zkoss.zk.ui.sys.Storage;

/**
 * Represents a desktop: the page that a browser window (or tab) loads from a
 * URL, together with the pages that this page includes (such as with the
 * {@code include} component).
 * A desktop belongs to a {@link Session} and holds desktop-scoped
 * attributes ({@link #getAttributes}).
 *
 * <p>A desktop is created automatically when the first page is created
 * during a request.
 *
 * <p>To access a {@link Page}, its desktop must be locked first.
 * Once a desktop is locked to a request (an {@link Execution}), all pages
 * contained in this desktop are free to access. A working thread locks
 * a desktop with {@link Executions#activate}, after server push is
 * enabled ({@link #enableServerPush}).
 *
 * @author tomyeh
 */
public interface Desktop extends Scope {
	/** Returns the device type that this desktop belongs to.
	 *
	 * <p>A device type identifies the type of a client. For example, "ajax"
	 * represents the Web browsers with Ajax support, and it is the device type
	 * of all ZUL components.
	 *
	 * <p>A desktop can use the languages belonging to the same device type.
	 * See also {@link org.zkoss.zk.ui.metainfo.LanguageDefinition#getDeviceType}.
	 *
	 * <p>A component can be added to a desktop only if they belong to the same
	 * device type.
	 *
	 * <p>Default: depends on the extension of the resource path;
	 * "ajax" if the path or extension is not available.
	 * If a {@link Richlet} is used, its language definition's device type is
	 * assumed.
	 * @return the device type, such as "ajax"
	 * @see #setDeviceType
	 */
	public String getDeviceType();

	/** Sets the device type that this desktop belongs to.
	 *
	 * <p>Note: you can change the device type only before any component
	 * is attached to a page of the desktop.
	 * In other words, you can set the device type only at the initialization
	 * stage.
	 *
	 * <p>If the device type is changed, any device allocated for this desktop
	 * ({@link #getDevice}) will be dropped and recreated at the next
	 * invocation of {@link #getDevice}.
	 *
	 * @param deviceType the device type, such as "ajax"
	 * @exception UiException if any component is attached to a page of the desktop.
	 * @see #getDeviceType
	 */
	public void setDeviceType(String deviceType);

	/** Returns the device that is associated with this desktop.
	 * <p>Note: the device is shared by all desktops of the same device type.
	 * @return the device of this desktop's device type
	 */
	public Device getDevice();

	/** Returns whether the desktop is still alive.
	 * It returns false once it is destroyed.
	 * @return false if the desktop has been destroyed, otherwise true
	 * @see org.zkoss.zk.ui.sys.DesktopCtrl#destroy
	 */
	public boolean isAlive();

	/** Returns the ID of this desktop.
	 * It is unique in the whole session.
	 * @return the desktop ID
	 */
	public String getId();

	/** Returns the execution, or null if this desktop is not 
	 * serving any execution (a.k.a., not locked).
	 * @return the execution, or null if this desktop is not serving any
	 */
	public Execution getExecution();

	/** Returns the session of this desktop.
	 * @return the session this desktop belongs to
	 */
	public Session getSession();

	/** Returns the Web application this desktop belongs to.
	 * @return the Web application this desktop belongs to
	 */
	public WebApp getWebApp();

	/** Returns the page of the specified ID or UUID.
	 *
	 * <p>This is one of the few methods you can call
	 * before activating an execution.
	 *
	 * @param pageId the page's ID or UUID. ID has the higher priority.
	 * @return the page
	 * @exception ComponentNotFoundException if page not found
	 */
	public Page getPage(String pageId) throws ComponentNotFoundException;

	/** Returns the page of the specified ID or UUID, or null if no such page.
	 *
	 * @param pageId the page's ID or UUID. ID has the higher priority.
	 * @return the page, or null if no such page
	 * @since 2.4.1
	 */
	public Page getPageIfAny(String pageId);

	/** Returns a read-only collection of all {@link Page}s in this desktop.
	 * @return a read-only collection of the pages
	 */
	public Collection<Page> getPages();

	/** Returns the first page, or null if there is no page at all (which happens
	 * when the desktop has been destroyed).
	 * @return the first page, or null if there is no page
	 * @since 5.0.3
	 */
	public Page getFirstPage();

	/** Returns whether a page with the specified ID or UUID exists.
	 * @param pageId the page's ID or UUID
	 * @return true if a page with the ID or UUID exists
	 */
	public boolean hasPage(String pageId);

	/** Returns all custom attributes associated with this desktop.
	 */
	public Map<String, Object> getAttributes();

	/** Returns the value of the specified custom attribute associated with the desktop.
	 */
	public Object getAttribute(String name);

	/** Sets the value of the specified custom attribute associated with the desktop.
	 * @return the previous value if any
	 */
	public Object setAttribute(String name, Object value);

	/** Removes the specified custom attribute associated with the desktop.
	 * @return the previous value if any
	 */
	public Object removeAttribute(String name);

	/** Returns all components contained in this desktop.
	 * @return a live collection of the components of this desktop; do not modify it
	 */
	public Collection<Component> getComponents();

	/** Returns the component of the specified UUID ({@link Component#getUuid}).
	 * @param uuid the UUID of the component
	 * @return the component
	 * @exception ComponentNotFoundException if the component is not found
	 */
	public Component getComponentByUuid(String uuid);

	/** Returns the component of the specified UUID
	 * ({@link Component#getUuid}), or null if not found.
	 * @param uuid the UUID of the component
	 * @return the component, or null if not found
	 */
	public Component getComponentByUuidIfAny(String uuid);

	/** Returns the URI for asynchronous update.
	 *
	 * <p>You rarely need this method unless you implement special
	 * components, such as file upload.
	 *
	 * @param pathInfo the path to append to the returned URI, or null
	 * to ignore
	 * @return the URI, encoded with {@link Execution#encodeURL}
	 */
	public String getUpdateURI(String pathInfo);

	/** Returns the path of the request that caused
	 * this desktop to be created, or "" if not available.
	 * In other words, it is the request path of the first page
	 * (see {@link Page#getRequestPath}).
	 *
	 * <p>For example, "/foo/index.zul" (a ZUML page is requested)
	 * or "/test" (a richlet).
	 *
	 * @return the request path of the first page, or "" if not available
	 * @see Page#getRequestPath
	 * @since 3.0.0
	 */
	public String getRequestPath();

	/** Returns the query string that is contained in the request URL after the
	 * path ({@link #getRequestPath}), or null if the URL does not have a query
	 * string.
	 * @return the query string, or null if the URL has none
	 * @since 5.0.2
	 */
	public String getQueryString();

	/** Returns the current directory (never null).
	 * It is empty if there is no current directory at all.
	 * Otherwise, it ends with '/'.
	 * In other words, you can use {@code getCurrentDirectory() + relativePath}.
	 * @return the current directory, never null
	 * @see #setCurrentDirectory
	 */
	public String getCurrentDirectory();

	/** Sets the current directory.
	 * @param dir the current directory. If null, an empty string is assumed
	 * (meaning no current directory at all). A '/' is appended if it does not
	 * end with one.
	 * @see #getCurrentDirectory
	 */
	public void setCurrentDirectory(String dir);

	/** Returns the current bookmark (never null), i.e., the hash part of the
	 * browser's URL without '#'.
	 * The returned value might differ from the one passed to the last call of
	 * {@link #setBookmark}, because the user might use BACK, FORWARD or others
	 * to change the bookmark.
	 * <p>While the first page is being created, it does not reflect the hash
	 * of the URL (it is empty unless {@link #setBookmark} is called), because
	 * the browser does not send the hash with the request; the client reports
	 * it with onBookmarkChange after the page is loaded.
	 * @return the current bookmark, never null
	 * @see #setBookmark(String)
	 */
	public String getBookmark();

	/** Sets a bookmark to this desktop, i.e., adds an entry to the browser's
	 * history. Then, when the user presses BACK, FORWARD
	 * or specifies a URL with this bookmark, the onBookmarkChange event
	 * ({@link org.zkoss.zk.ui.event.BookmarkEvent})
	 * is sent to all root components of the desktop.
	 * <p>It is the same as {@code setBookmark(name, false)}.
	 * @param name the name of the bookmark
	 * @exception IllegalStateException if this desktop is not the one
	 * of the current execution
	 * @see #getBookmark
	 */
	public void setBookmark(String name);

	/**
	 * Sets a bookmark to this desktop, with control over the browser's history.
	 * @param name the name of the bookmark
	 * @param replace if true, the current entry in the browser's history
	 * is replaced instead of adding a new one
	 * @exception IllegalStateException if this desktop is not the one
	 * of the current execution
	 * @since 3.6.4
	 * @see #setBookmark(String)
	 */
	public void setBookmark(String name, boolean replace);

	/** Returns the URI of a dynamically generated media associated with a component.
	 * When the URI is requested, ZK Update Engine calls
	 * {@link org.zkoss.zk.ui.ext.render.DynamicMedia#getMedia} to respond.
	 *
	 * <p>Note: to use with this method, {@link org.zkoss.zk.ui.ext.render.DynamicMedia}
	 * must be implemented as part of the object returned by
	 * {@link org.zkoss.zk.ui.sys.ComponentCtrl#getExtraCtrl}.
	 *
	 * <p>Used mainly for component implementation.
	 * @param comp the component that owns the dynamic media
	 * @param pathInfo the path to append to the returned URI, or null to ignore
	 * @return the URI of the dynamic media
	 * @throws UiException if the extra controller of comp does not implement
	 * {@link org.zkoss.zk.ui.ext.render.DynamicMedia}
	 */
	public String getDynamicMediaURI(Component comp, String pathInfo);

	/** Returns the URI of a media that the client downloads.
	 * The client will open a Save As dialog to save the specified file.
	 *
	 * <p>Note: once called, the media belongs to the desktop and it is
	 * purged automatically. Thus, don't access it again after calling
	 * this method.
	 * @param media the media to download. It cannot be null
	 * @param pathInfo the file name of the download, or null to ignore
	 * @return the URI to download the media
	 * @throws IllegalArgumentException if media is null
	 */
	public String getDownloadMediaURI(Media media, String pathInfo);

	/** Enables or disables the server-push feature.
	 * Before using any server-push threads, you have to enable it
	 * for the particular desktop first by use of this method.
	 * Refer to {@link Executions#activate} for more details.
	 *
	 * <p>This method uses the default class
	 * (defined by {@link Device#getServerPushClass})
	 * to instantiate the server-push controller.
	 *
	 * @param enable whether to enable or to disable the server-push
	 * feature.
	 * @return whether the server push was enabled before this call; false,
	 * with nothing enabled or disabled, if server push is also held by an enabler of
	 * {@link org.zkoss.zk.ui.sys.DesktopCtrl#enableServerPush(boolean, java.io.Serializable)}
	 * @exception IllegalStateException if it is enabled in a working thread
	 * (without the current execution)
	 * @exception UiException if enabling when the session already has the maximum
	 * number of server-push connections
	 * ({@link org.zkoss.zk.ui.util.Configuration#getSessionMaxPushes}; 0 means
	 * server push is disabled), or when no server-push class is defined for the device
	 * @see #isServerPushEnabled
	 * @see Executions#activate
	 * @see Device#getServerPushClass
	 * @see org.zkoss.zk.ui.sys.DesktopCtrl#enableServerPush(org.zkoss.zk.ui.sys.ServerPush)
	 * @since 3.0.0
	 */
	public boolean enableServerPush(boolean enable);

	/** Returns whether the server-push feature is enabled for this
	 * desktop.
	 *
	 * <p>Default: false.
	 *
	 * @return true if server push is enabled
	 * @since 3.0.0
	 */
	public boolean isServerPushEnabled();

	/** Adds a listener to this desktop. Which callbacks are invoked depends
	 * on the interfaces that the listener implements.
	 *
	 * <p>Note: if the listener is added twice, it will be invoked
	 * twice when a corresponding event occurs.
	 *
	 * @param listener the listener. It cannot be null.
	 * It must be an instance that implements
	 * {@link org.zkoss.zk.ui.util.DesktopCleanup},
	 * {@link org.zkoss.zk.ui.util.ExecutionInit},
	 * {@link org.zkoss.zk.ui.util.ExecutionCleanup},
	 * {@link org.zkoss.zk.ui.util.UiLifeCycle},
	 * {@link org.zkoss.zk.ui.util.EventInterceptor}
	 * and/or {@link org.zkoss.zk.au.AuService}.<br/>
	 * Note: {@link org.zkoss.zk.ui.util.DesktopInit},
	 * {@link org.zkoss.zk.ui.event.EventThreadInit},
	 * {@link org.zkoss.zk.ui.event.EventThreadCleanup},
	 * {@link org.zkoss.zk.ui.event.EventThreadSuspend} and
	 * {@link org.zkoss.zk.ui.event.EventThreadResume} are not supported.
	 * @exception IllegalArgumentException if not a valid listener.
	 * @since 3.0.6
	 */
	public void addListener(Object listener);

	/** Removes a listener that was added by {@link #addListener}.
	 *
	 * @param listener the listener to remove
	 * @return whether the listener is removed successfully.
	 * {@link Object#equals} is used to check whether a listener is added.
	 * @since 3.0.6
	 */
	public boolean removeListener(Object listener);

	/** Invalidates the desktop, so that all its pages are redrawn.
	 * @since 3.0.6
	 */
	public void invalidate();

	/**
	 * Returns the storage of the desktop scope.
	 * @return a storage implementation, never null.
	 * @since 8.0.0
	 */
	public Storage getStorage();

	/**
	 * Pushes a new history state to the browser's history, like the
	 * {@code history.pushState()} of the browser. When the user navigates back
	 * to it, the {@code onHistoryPopState} event
	 * ({@link org.zkoss.zk.ui.event.HistoryPopStateEvent}) is sent.
	 * @param state a state object.
	 * @param title a title for the state. May be ignored by some browsers.
	 * @param url the history entry's URL. Could be null.
	 * @since 8.5.0
	 */
	public void pushHistoryState(Object state, String title, String url);

	/**
	 * Replaces the current history state, like the
	 * {@code history.replaceState()} of the browser.
	 * @param state a state object.
	 * @param title a title for the state. May be ignored by some browsers.
	 * @param url the history entry's URL. Could be null.
	 * @since 8.5.0
	 */
	public void replaceHistoryState(Object state, String title, String url);

	/**
	 * Returns the URI for ZK resources.
	 * @param pathInfo the path to append to the returned URI, or null to ignore
	 * @return the URI, encoded with {@link Execution#encodeURL}
	 * @since 9.5.0
	 */
	public default String getResourceURI(String pathInfo) {
		return getUpdateURI(pathInfo);
	}
}
