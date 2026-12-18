/* ClientInfoEvent.java

	Purpose:
		
	Description:
		
	History:
		Tue Jul 25 16:34:05     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import org.zkoss.zk.au.AuRequest;

/**
 * The onClientInfo event, which reports the client's information, such
 * as the time zone, the screen resolution and the size of the browser window.
 *
 * <p>This event is posted to every root component, so listen to it on a root
 * component, such as with an onClientInfo attribute in ZUML or an event listener.
 * It is sent once a root component listens to it (when the page is loaded, or when
 * a listener is added later), and again after the browser window is resized
 * (on a mobile device, after its orientation changes) if any of the information
 * has changed; scrolling alone does not send it.
 *
 * <p>Note: the information carried by this event is not stored in the server.
 * Thus, you might want to store it in a session attribute
 * ({@link org.zkoss.zk.ui.Session#setAttribute}).
 *
 * @author tomyeh
 * @see org.zkoss.zk.ui.util.Clients
 */
public class ClientInfoEvent extends Event {
	private final int _scrnwd, _scrnhgh, _colorDepth;
	private final int _dtwd, _dthgh, _dtx, _dty;
	private final double _dpr;
	private final String _orient, _media;
	private final boolean _mediaMatched;
	private final ZoneId _zoneId;

	/** Converts an AU request to a client-info event.
	 * @param request the AU request sent from the client
	 * @return the event converted from the request
	 * @since 5.0.0
	 */
	public static final ClientInfoEvent getClientInfoEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		//Note: ClientInfoEvent is a broadcast event
		List inf = (List) data.get("");
		return new ClientInfoEvent(request.getCommand(), getInt(inf, 0), getInt(inf, 1), getInt(inf, 2), getInt(inf, 3),
				getInt(inf, 4), getInt(inf, 5), getInt(inf, 6), getInt(inf, 7), getDouble(inf, 8), getString(inf, 9),
				getString(inf, 10), getBoolean(inf, 11), getString(inf, 12));
	}

	private static final int getInt(List inf, int j) {
		return j < inf.size() ? (Integer) inf.get(j) : 0;
	}

	private static final double getDouble(List inf, int j) {
		return j < inf.size() ? Double.parseDouble((String) inf.get(j)) : 0;
	}

	private static final String getString(List inf, int j) {
		return j < inf.size() ? String.valueOf(inf.get(j)) : "";
	}

	private static final boolean getBoolean(List inf, int j) {
		return j < inf.size() && (Boolean) inf.get(j);
	}

	/** Constructs an event to hold the client-info.
	 *
	 * <p>Note: {@link #getTarget} returns null, which means it is a broadcast
	 * event.
	 *
	 * @param name the event name, usually {@link Events#ON_CLIENT_INFO}
	 * @param timeZoneOfs the client's time-zone offset in minutes, as returned by
	 * JavaScript's {@code Date.getTimezoneOffset()}; it is not kept, use {@link #getZoneId} instead
	 * @param scrnwd the screen's width
	 * @param scrnhgh the screen's height
	 * @param colorDepth the screen's color depth
	 * @param dtwd the desktop's width
	 * @param dthgh the desktop's height
	 * @param dtx the desktop's left offset
	 * @param dty the desktop's top offset
	 * @param dpr the device's devicePixelRatio
	 * @param orient the device's orientation: "portrait" or "landscape"
	 * @param zoneId the client's time-zone ID, such as "Asia/Taipei"
	 * @param mediaMatched whether the media query ({@code media}) matches
	 * @param media the serialized media query list, or an empty string; see {@link #getMedia}
	 */
	public ClientInfoEvent(String name, int timeZoneOfs, int scrnwd, int scrnhgh, int colorDepth, int dtwd, int dthgh,
			int dtx, int dty, double dpr, String orient, String zoneId, boolean mediaMatched, String media) {
		super(name, null);

		final StringBuffer sb = new StringBuffer(8).append("GMT");
		_scrnwd = scrnwd;
		_scrnhgh = scrnhgh;
		_colorDepth = colorDepth;

		_dtwd = dtwd;
		_dthgh = dthgh;
		_dtx = dtx;
		_dty = dty;

		//devicePixelRatio and orientation on tablet device
		_dpr = dpr;
		_orient = orient;
		_zoneId = ZoneId.of(zoneId);
		//ZK-3133 for matchMedia
		_mediaMatched = mediaMatched;
		_media = media;
	}

	/** Returns the pixel width of the client's screen.
	 * @return the width of the screen, in pixels
	 */
	public int getScreenWidth() {
		return _scrnwd;
	}

	/** Returns the pixel height of the client's screen.
	 * @return the height of the screen, in pixels
	 */
	public int getScreenHeight() {
		return _scrnhgh;
	}

	/** Returns the color depth of the client's screen, i.e., the number of bits
	 * per pixel ({@code screen.colorDepth}).
	 * @return the number of bits per pixel
	 */
	public int getColorDepth() {
		return _colorDepth;
	}

	/** Returns the pixel width of the client's desktop, i.e., the width of the
	 * viewport, the visible part of the browser window.
	 * @return the width of the desktop, in pixels
	 */
	public int getDesktopWidth() {
		return _dtwd;
	}

	/** Returns the pixel height of the client's desktop, i.e., the height of the
	 * viewport, the visible part of the browser window.
	 * @return the height of the desktop, in pixels
	 */
	public int getDesktopHeight() {
		return _dthgh;
	}

	/** Returns the current horizontal pixel location of the top-left corner of
	 * the document in the window.
	 * It changes when the user scrolls the browser.
	 * <p>To change it programmatically, use {@link org.zkoss.zk.ui.util.Clients#scrollTo}.
	 * @return the horizontal location, in pixels
	 */
	public int getDesktopXOffset() {
		return _dtx;
	}

	/** Returns the current vertical pixel location of the top-left corner of
	 * the document in the window.
	 * It changes when the user scrolls the browser.
	 * <p>To change it programmatically, use {@link org.zkoss.zk.ui.util.Clients#scrollTo}.
	 * @return the vertical location, in pixels
	 */
	public int getDesktopYOffset() {
		return _dty;
	}

	/**
	 * Returns the device pixel ratio of the client ({@code window.devicePixelRatio}),
	 * or 1.0 if the browser does not provide it.
	 * @return the device pixel ratio
	 * @since 6.5.0
	 */
	public double getDevicePixelRatio() {
		return _dpr;
	}

	/**
	 * Returns the current orientation: "portrait" or "landscape". On a mobile device,
	 * it follows the orientation of the device; otherwise, it is portrait when the height
	 * of the browser window is greater than or equal to its width, and landscape if not.
	 * @return "portrait" or "landscape"
	 * @since 6.5.0
	 */
	public String getOrientation() {
		return _orient;
	}

	/**
	 * Returns whether the current orientation is portrait.
	 * @return true if the orientation is portrait
	 * @see #getOrientation
	 * @since 6.5.0
	 */
	public boolean isPortrait() {
		return "portrait".equals(_orient);
	}

	/**
	 * Returns whether the current orientation is portrait; the same as {@link #isPortrait()}.
	 * @return true if the orientation is portrait
	 * @see #isPortrait()
	 * @since 6.5.0
	 */
	public boolean isVertical() {
		return isPortrait();
	}

	/**
	 * Returns whether the current orientation is landscape.
	 * @return true if the orientation is landscape
	 * @see #getOrientation
	 * @since 6.5.0
	 */
	public boolean isLandscape() {
		return "landscape".equals(_orient);
	}

	/**
	 * Returns whether the current orientation is landscape; the same as {@link #isLandscape()}.
	 * @return true if the orientation is landscape
	 * @see #isLandscape()
	 * @since 6.5.0
	 */
	public boolean isHorizontal() {
		return isLandscape();
	}

	/**
	 * Returns the serialized media query list, which is the value of the
	 * {@link org.zkoss.bind.annotation.MatchMedia} annotation.
	 * @return the serialized media query list
	 * @since 8.0.2
	 */
	public String getMedia() {
		return _media;
	}

	/**
	 * Returns whether the serialized media query list ({@link #getMedia}) matches.
	 * @return true if the media query list matches
	 * @since 8.0.2
	 */
	public boolean isMediaMatched() {
		return _mediaMatched;
	}

	/**
	 * Returns the time-zone ID of the client, as a geographical region
	 * such as "Asia/Taipei" rather than a fixed offset.
	 * @return the time-zone ID of the client
	 * @since 9.0.0
	 */
	public ZoneId getZoneId() {
		return _zoneId;
	}
}
