/* Track.java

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
 * The {@code <track>} element: a timed text track, such as subtitles, of an {@link Audio} or a
 * {@link Video}.
 *
 * @author jameschu
 */
public class Track extends AbstractTag {
	/** Creates a {@code <track>} element. */
	public Track() {
		super("track");
	}

	/**
	 * Returns the {@code default} attribute, which, when present, enables this track unless the
	 * user preferences choose another one.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getDefault() {
		return (String) getDynamicProperty("default");
	}

	/**
	 * Sets the {@code default} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param propDefault the value, or {@code null} to remove the attribute
	 * @see #getDefault
	 * @since 8.5.1
	 */
	public void setDefault(String propDefault) throws WrongValueException {
		setDynamicProperty("default", propDefault);
	}
	/**
	 * Returns the {@code kind} attribute, the kind of the text track: {@code "subtitles"},
	 * {@code "captions"}, {@code "descriptions"}, {@code "chapters"} or {@code "metadata"}.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getKind() {
		return (String) getDynamicProperty("kind");
	}

	/**
	 * Sets the {@code kind} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param kind the value, or {@code null} to remove the attribute
	 * @see #getKind
	 * @since 8.5.1
	 */
	public void setKind(String kind) throws WrongValueException {
		setDynamicProperty("kind", kind);
	}
	/**
	 * Returns the {@code label} attribute, the title of the text track, shown when the browser
	 * lists the available tracks.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getLabel() {
		return (String) getDynamicProperty("label");
	}

	/**
	 * Sets the {@code label} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param label the value, or {@code null} to remove the attribute
	 * @see #getLabel
	 * @since 8.5.1
	 */
	public void setLabel(String label) throws WrongValueException {
		setDynamicProperty("label", label);
	}
	/**
	 * Returns {@code null} if the {@code src} attribute, the URL of the track file, in WebVTT
	 * format, has never been set.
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
	 * Returns the {@code srclang} attribute, the language of the text track, such as {@code "en"}.
	 * <p>Default: {@code null}.
	 * @return the value of the attribute, or {@code null} if not set
	 * @since 8.5.1
	 */
	public String getSrclang() {
		return (String) getDynamicProperty("srclang");
	}

	/**
	 * Sets the {@code srclang} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param srclang the value, or {@code null} to remove the attribute
	 * @see #getSrclang
	 * @since 8.5.1
	 */
	public void setSrclang(String srclang) throws WrongValueException {
		setDynamicProperty("srclang", srclang);
	}
}
