/* Audio.java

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
 * The {@code <audio>} element: sound content, from the {@code src} attribute or from child
 * {@link Source} elements.
 *
 * @author jameschu
 */
public class Audio extends AbstractTag {
	/**
	 * Creates a component for the HTML {@code <audio>} element.
	 */
	public Audio() {
		super("audio");
	}

	/**
	 * Returns whether the {@code autoplay} attribute was set to {@code true}; the attribute makes
	 * the media start playing as soon as it can. It also returns {@code false} after
	 * {@code setAutoplay(false)}, which still renders the attribute.
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute was set to {@code true}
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
	 * @return the value, or {@code null} if the attribute is not set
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
	 * Returns whether the {@code loop} attribute was set to {@code true}; the attribute makes the
	 * media start over when it reaches the end. It also returns {@code false} after
	 * {@code setLoop(false)}, which still renders the attribute.
	 * <p>Default: {@code false}.
	 * @return {@code true} if the attribute was set to {@code true}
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
	 * @return {@code true} if the attribute was set to {@code true}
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
	 * @return the value, or {@code null} if the attribute is not set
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
	 * Returns {@code null} if the {@code src} attribute, the URL of the audio, has never been set.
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
	 * Returns the {@code volume} attribute. HTML defines no such attribute on {@code <audio>}, so
	 * browsers ignore it when the page loads.
	 * <p>Default: {@code null}.
	 * @return the value, or {@code null} if the attribute is not set
	 * @since 8.5.1
	 */
	public String getVolume() {
		return (String) getDynamicProperty("volume");
	}

	/**
	 * Sets the {@code volume} attribute.
	 * <p>The attribute is rendered as is, but browsers ignore it when the page loads. A change after
	 * rendering sets the DOM {@code volume} property of the element, which takes effect.
	 * @param volume the value. {@code null} removes the attribute server-side, but after rendering the
	 * client assigns it to the {@code volume} property, which sets the volume to 0 (silent, without setting {@link #setMuted muted})
	 * rather than restoring the default
	 * @see #getVolume
	 * @since 8.5.1
	 */
	public void setVolume(String volume) throws WrongValueException {
		setDynamicProperty("volume", volume);
	}
}
