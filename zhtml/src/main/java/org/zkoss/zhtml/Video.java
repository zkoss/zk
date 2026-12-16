/* Video.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 14 10:19:42 2017, Created by jameschu

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <video>} element: video content, from the {@code src} attribute or from child
 * {@link Source} elements.
 *
 * @author jameschu
 */
public class Video extends AbstractTag {
	/** Creates a {@code <video>} element. */
	public Video() {
		super("video");
	}

	/**
	 * Returns whether the {@code autoplay} attribute was set to {@code true}; the attribute makes
	 * the media start playing as soon as it can. It also returns {@code false} after
	 * {@code setAutoplay(false)}, which still renders the attribute.
	 * <p>Default: {@code false}.
	 * @return whether the attribute is set to {@code true}
	 * @since 8.5.1
	 */
	public boolean isAutoplay() {
		Boolean autoplay = (Boolean) getDynamicProperty("autoplay");
		return autoplay != null && autoplay;
	}

	/**
	 * Sets whether the media starts playing as soon as it can (the {@code autoplay} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param autoplay the value; {@code false} is rendered as {@code autoplay="false"} rather than
	 * removing the attribute, and browsers still treat the attribute as on
	 * @see #isAutoplay
	 * @since 8.5.1
	 */
	public void setAutoplay(boolean autoplay) throws WrongValueException {
		setDynamicProperty("autoplay", autoplay);
	}

	/**
	 * Returns the {@code controls} attribute, which, when present, makes the browser show its
	 * playback controls.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getControls() {
		return (String) getDynamicProperty("controls");
	}

	/**
	 * Sets the {@code controls} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param controls the value, or {@code null} to remove the attribute
	 * @see #getControls
	 * @since 8.5.1
	 */
	public void setControls(String controls) throws WrongValueException {
		setDynamicProperty("controls", controls);
	}

	/**
	 * Returns the {@code crossorigin} attribute, the CORS mode used to fetch the video:
	 * {@code "anonymous"} or {@code "use-credentials"}.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getCrossorigin() {
		return (String) getDynamicProperty("crossorigin");
	}

	/**
	 * Sets the {@code crossorigin} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param crossorigin the value, or {@code null} to remove the attribute
	 * @see #getCrossorigin
	 * @since 8.5.1
	 */
	public void setCrossorigin(String crossorigin) throws WrongValueException {
		setDynamicProperty("crossorigin", crossorigin);
	}

	/**
	 * Returns the {@code height} attribute, the height of the video area, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getHeight() {
		return (String) getDynamicProperty("height");
	}

	/**
	 * Sets the {@code height} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param height the value, or {@code null} to remove the attribute
	 * @see #getHeight
	 * @since 8.5.1
	 */
	public void setHeight(String height) throws WrongValueException {
		setDynamicProperty("height", height);
	}

	/**
	 * Returns whether the {@code loop} attribute was set to {@code true}; the attribute makes the
	 * media start over when it reaches the end. It also returns {@code false} after
	 * {@code setLoop(false)}, which still renders the attribute.
	 * <p>Default: {@code false}.
	 * @return whether the attribute is set to {@code true}
	 * @since 8.5.1
	 */
	public boolean isLoop() {
		Boolean loop = (Boolean) getDynamicProperty("loop");
		return loop != null && loop;
	}

	/**
	 * Sets whether the media starts over when it reaches the end (the {@code loop} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param loop the value; {@code false} is rendered as {@code loop="false"} rather than
	 * removing the attribute, and browsers still treat the attribute as on
	 * @see #isLoop
	 * @since 8.5.1
	 */
	public void setLoop(boolean loop) throws WrongValueException {
		setDynamicProperty("loop", loop);
	}

	/**
	 * Returns whether the {@code muted} attribute was set to {@code true}; the attribute makes the
	 * audio initially muted. It also returns {@code false} after {@code setMuted(false)}, which
	 * still renders the attribute.
	 * <p>Default: {@code false}.
	 * @return whether the attribute is set to {@code true}
	 * @since 8.5.1
	 */
	public boolean isMuted() {
		Boolean muted = (Boolean) getDynamicProperty("muted");
		return muted != null && muted;
	}

	/**
	 * Sets whether the audio is initially muted (the {@code muted} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param muted the value; {@code false} is rendered as {@code muted="false"} rather than
	 * removing the attribute, and browsers still treat the attribute as on
	 * @see #isMuted
	 * @since 8.5.1
	 */
	public void setMuted(boolean muted) throws WrongValueException {
		setDynamicProperty("muted", muted);
	}

	/**
	 * Returns the {@code preload} attribute, a hint of what to preload: {@code "none"},
	 * {@code "metadata"} or {@code "auto"}.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getPreload() {
		return (String) getDynamicProperty("preload");
	}

	/**
	 * Sets the {@code preload} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param preload the value, or {@code null} to remove the attribute
	 * @see #getPreload
	 * @since 8.5.1
	 */
	public void setPreload(String preload) throws WrongValueException {
		setDynamicProperty("preload", preload);
	}

	/**
	 * Returns the {@code poster} attribute, the URL of an image shown until the video plays.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getPoster() {
		return (String) getDynamicProperty("poster");
	}

	/**
	 * Sets the {@code poster} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param poster the value, or {@code null} to remove the attribute
	 * @see #getPoster
	 * @since 8.5.1
	 */
	public void setPoster(String poster) throws WrongValueException {
		setDynamicProperty("poster", poster);
	}

	/**
	 * Returns {@code null} if the {@code src} attribute, the URL of the video, has never been set.
	 * <p>Once it is set, by {@link #setSrc} or {@link #setDynamicProperty}, even to {@code null},
	 * this method throws {@link ClassCastException}: the value is held as an internal wrapper that
	 * encodes the URL when the tag is rendered, not as a {@link String}.
	 * @return {@code null} if {@code src} has never been set; once it is set, this method
	 * fails as described above
	 * @see #setSrc
	 * @since 8.5.1
	 */
	public String getSrc() {
		return (String) getDynamicProperty("src");
	}

	/**
	 * Sets the {@code src} attribute.
	 * <p>The URL is encoded by {@link org.zkoss.zk.ui.Execution#encodeURL} when the tag is
	 * rendered; {@code null} does not remove the attribute but sets it to the data URL of a blank
	 * 1x1 GIF image.
	 * @param src the URL
	 * @see #getSrc
	 * @since 8.5.1
	 */
	public void setSrc(String src) throws WrongValueException {
		setDynamicProperty("src", src);
	}

	/**
	 * Returns the {@code width} attribute, the width of the video area, in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getWidth() {
		return (String) getDynamicProperty("width");
	}

	/**
	 * Sets the {@code width} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param width the value, or {@code null} to remove the attribute
	 * @see #getWidth
	 * @since 8.5.1
	 */
	public void setWidth(String width) throws WrongValueException {
		setDynamicProperty("width", width);
	}

	/**
	 * Returns whether the {@code playsinline} attribute was set to {@code true}; the attribute
	 * makes the video play inline instead of in full screen on mobile browsers. It also returns
	 * {@code false} after {@code setPlaysinline(false)}, which still renders the attribute.
	 * <p>Default: {@code false}.
	 * @return whether the attribute is set to {@code true}
	 * @since 8.5.1
	 */
	public boolean isPlaysinline() {
		Boolean playsinline = (Boolean) getDynamicProperty("playsinline");
		return playsinline != null && playsinline;
	}

	/**
	 * Sets whether the video plays inline instead of in full screen on mobile browsers (the
	 * {@code playsinline} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param playsinline the value; {@code false} is rendered as {@code playsinline="false"}
	 * rather than removing the attribute, and browsers still treat the attribute as on
	 * @see #isPlaysinline
	 * @since 8.5.1
	 */
	public void setPlaysinline(boolean playsinline) throws WrongValueException {
		setDynamicProperty("playsinline", playsinline);
	}
}
