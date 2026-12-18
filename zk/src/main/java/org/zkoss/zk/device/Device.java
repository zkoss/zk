/* Device.java

	Purpose:
		
	Description:
		
	History:
		Mon May 14 19:13:14     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.device;

import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.sys.ServerPush;

/**
 * Represents a client device.
 * For example, the HTML browsers with Ajax are called {@link AjaxDevice},
 * and the XML output called org.zkoss.zml.device.XmlDevice.
 *
 * <p>Note: the same device is shared by all desktops of the same device
 * type.
 *
 * @author tomyeh
 * @since 2.4.0
 */
public interface Device {
	/** Returns whether the specified function is supported.
	 *
	 * @param func the function code. ZK itself defines no function code.
	 * @return whether the device supports the function.
	 * {@link GenericDevice} always returns false.
	 * @since 3.0.3
	 */
	public boolean isSupported(int func);

	/** Returns the device type, such as {@code ajax}.
	 * It is the type given to {@link #init}.
	 *
	 * @return the device type
	 */
	public String getType();

	/** Returns whether the output can be cached by the client.
	 *
	 * @return true if the output can be cached by the client
	 */
	public boolean isCacheable();

	/** Returns the unavailable message that is shown to the client
	 * if the client doesn't support this device.
	 *
	 * @return the unavailable message, or null if no such message
	 * @since 2.4.0
	 */
	public String getUnavailableMessage();

	/** Sets the unavailable message that is shown to the client
	 * if the client doesn't support this device.
	 *
	 * @param unavailmsg the unavailable message.
	 * @return the previous unavailable message, or null if not such message
	 * @since 2.4.0
	 */
	public String setUnavailableMessage(String unavailmsg);

	/** Returns whether this device supports the specified client.
	 *
	 * @param userAgent represents a client.
	 * For HTTP clients, It is the user-agent header.
	 * @return Boolean.TRUE if this device supports the specified client,
	 * Boolean.FALSE if cannot, or null if unknown.
	 * @see org.zkoss.zk.ui.Execution#getUserAgent
	 * @see Devices#getDeviceByClient
	 * @since 3.5.0
	 */
	public Boolean isCompatible(String userAgent);

	/** Returns the class that implements the server-push feature
	 * ({@link ServerPush}) for this device, or null if none is specified.
	 * If null, server push cannot be enabled unless a {@link ServerPush}
	 * instance is given.
	 *
	 * @return the server-push class, or null if none is specified
	 * @since 3.0.0
	 */
	public Class getServerPushClass();

	/** Sets the class that implements the server-push feature
	 * ({@link ServerPush}) for this device, or null if none.
	 *
	 * <p>Default: {@link org.zkoss.zk.ui.impl.PollingServerPush}.
	 *
	 * <p>If ZK EE (with zkmax.jar) is loaded,
	 * the COMET-based server push ({@code org.zkoss.zkmax.ui.comet.CometServerPush})
	 * is the default.
	 *
	 * @param cls the class that implements {@link ServerPush}, or null if none
	 * @return the previous class, or null if not available.
	 * @since 3.0.0
	 */
	public Class setServerPushClass(Class cls);

	/** Returns the default content type (never null).
	 *
	 * @return the default content type, such as {@code text/html}
	 * @since 3.0.0
	 */
	public String getContentType();

	/** Returns the default doc type, or null if no doc type at all.
	 *
	 * @return the default doc type, or null if no doc type at all
	 * @since 3.0.0
	 */
	public String getDocType();

	/** Adds the content that shall be added to the output generated and
	 * sent to the client, when rending a desktop.
	 * What content can be embedded depends on the device.
	 * For Ajax devices, it can be anything that can be placed inside
	 * HTML HEAD, such as JavaScript codes.
	 *
	 * <p>As the method name suggests, the embedded contents are accumulated
	 * and all generated to the output.
	 *
	 * @param content the content to add. Ignored if null or empty.
	 * @since 3.0.6
	 */
	public void addEmbedded(String content);

	/** Returns the content that shall be embedded to the output being
	 * generated to the client, or null if no embedded content.
	 *
	 * @return the embedded content, or null if no embedded content
	 * @since 3.0.6
	 */
	public String getEmbedded();

	/** Initializes the device.
	 * {@link Devices} creates one device for each device type and calls this
	 * method once, right after creating it.
	 *
	 * @param deviceType the device type (never null)
	 * @param config the configuration to initialize the device (never null)
	 * @since 3.0.0
	 */
	public void init(String deviceType, DeviceConfig config);

	/** Notification that a desktop of this device type
	 * is about to be passivated (a.k.a., serialized) by the Web container.
	 *
	 * @param desktop the desktop to be passivated
	 * @since 2.4.0
	 */
	public void sessionWillPassivate(Desktop desktop);

	/** Notification that a desktop of this device type
	 * has just been activated (a.k.a., deserialized) by the Web container.
	 *
	 * @param desktop the desktop that has been activated
	 * @since 2.4.0
	 */
	public void sessionDidActivate(Desktop desktop);

	/** Returns the name and version of the client if the given user agent
	 * matches this client, or null if not matched or it is a standard
	 * browser request.
	 * @param userAgent represents a client (i.e., HTTP's user-agent).
	 * @return a pair of objects or null.
	 * The first element of the pair is the name of the client (String),
	 * the second element is the version (Double, such as 3.5).
	 * @since 6.0.0
	 */
	public Object[] matches(String userAgent);

	/** Reloads the client-side messages in the specified locale.
	 *
	 * <p>Notice that this method only reloads the <i>standard</i> messages.
	 * The application has to update the component's content (such as labels)
	 * manually if necessary.
	 *
	 * <p>Limitation: it reloads only the messages of ZK Client Engine
	 * and ZUL components. It does not reload messages loaded by your
	 * own JavaScript codes.
	 *
	 * @param locale the locale. If null, {@link org.zkoss.util.Locales#getCurrent}
	 * is assumed.
	 * @throws java.io.IOException if it fails to load the messages
	 * @since 5.0.4
	 */
	public void reloadMessages(java.util.Locale locale) throws java.io.IOException;

	/** Converts a package to an absolute path that can be accessible by
	 * the class loader (classpath).
	 *
	 * @param pkg the package name
	 * @return the absolute path of the package
	 * @since 5.0.4
	 */
	public String packageToPath(String pkg);

	/** Converts a relative path to an absolute path that can be accessible by
	 * the class loader (classpath).
	 * @param path the path (never null).
	 * It is assumed to be a relative path if not starting with '/' or '~'.
	 * @return the absolute path
	 * @since 5.0.4
	 */
	public String toAbsolutePath(String path);
}
