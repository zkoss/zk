/* Audio.java

	Purpose:

	Description:

	History:
		Wed Nov 16 11:48:27     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.List;

import org.zkoss.util.media.Media;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.out.AuInvoke;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.StateChangeEvent;
import org.zkoss.zk.ui.ext.render.DynamicMedia;
import org.zkoss.zul.ext.MediaElement;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * An audio clip, rendered as an HTML5 <code>audio</code> element.
 * It plays the clip from the URLs of {@link #setSrc(String)} or from the
 * content of {@link #setContent}.
 *
 * <p>An extension to XUL.
 * Only works for browsers supporting HTML5 audio tag (since ZK 7.0.0).
 * <p>The only legal child is {@link Track}.
 * <p>Events: onStateChange ({@link StateChangeEvent}) is sent when the client
 * reports a change of the play state.
 *
 * @author tomyeh
 */
public class Audio extends XulElement implements MediaElement {
	/**
	 * Represent the stop state
	 * @since 9.6.0
	 */
	public static final int STOP = 0;
	/**
	 * Represent the play state
	 * @since 9.6.0
	 */
	public static final int PLAY = 1;
	/**
	 * Represent the pause state
	 * @since 9.6.0
	 */
	public static final int PAUSE = 2;
	/**
	 * Represent the end state
	 * @since 9.6.0
	 */
	public static final int END = 3;

	/** The source URLs. It becomes null once {@link #setContent}
	 * has replaced it.
	 */
	protected List<String> _src = new ArrayList<>();
	/** The audio. _src and _audio cannot be nonnull at the same time. */
	private org.zkoss.sound.Audio _audio;
	private byte _audver;
	private boolean _autoplay, _controls, _loop, _muted;
	private String _preload;
	private int _currentState = STOP;

	static {
		addClientEvent(Audio.class, Events.ON_STATE_CHANGE, CE_IMPORTANT);
	}

	/** Constructs an audio with no source.
	 */
	public Audio() {
	}

	/** Constructs an audio with the given source.
	 * @param src the URLs separated by commas (white spaces around each URL are
	 * trimmed). It cannot be null.
	 * @see #setSrc(String)
	 */
	public Audio(String src) {
		setSrc(src);
	}

	/** Handles the onStateChange request from the client: records the play state
	 * (see {@link #isPlaying}) and posts a {@link StateChangeEvent}.
	 */
	@Override
	public void service(AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (Events.ON_STATE_CHANGE.equals(cmd)) {
			StateChangeEvent event = StateChangeEvent.getStateChangeEvent(request);
			_currentState = event.getState();
			Events.postEvent(event);
		} else {
			super.service(request, everError);
		}
	}

	/** Plays the audio at the client.
	 * <p>Nothing is sent if the last state reported by the client is playing.
	 */
	public void play() {
		if (_currentState != PLAY) {
			response("ctrl", new AuInvoke(this, "play"));
		}
	}

	/** Stops the audio at the client, and reset its currentTime to zero. (i.e. reset to begin)
	 * <p>Nothing is sent if the last state reported by the client is stopped.
	 */
	public void stop() {
		if (_currentState != STOP) {
			response("ctrl", new AuInvoke(this, "stop"));
		}
	}

	/** Pauses the audio at the client.
	 * <p>Nothing is sent if the last state reported by the client is paused.
	 */
	public void pause() {
		if (_currentState != PAUSE) {
			response("ctrl", new AuInvoke(this, "pause"));
		}
	}

	/** Returns the src.
	 * <p>Default: [].
	 * @return the source URLs as set, or null once {@link #setContent} has
	 * replaced it. It is the internal list rather than a copy.
	 */
	public List<String> getSrc() {
		return _src;
	}

	/** Sets the src.
	 *
	 * <p>Calling this method implies setContent(null).
	 * In other words, the last invocation of {@link #setSrc} overrides
	 * the previous {@link #setContent}, if any.
	 * <p>The client is updated if the list differs from the current one or
	 * a content was set.
	 * @param src the URLs separated by commas. White spaces around each URL
	 * are trimmed. It cannot be null.
	 * @see #setContent
	 */
	public void setSrc(String src) {
		String[] split = src.split(",");
		List<String> list = new ArrayList<>(split.length);

		for (String s : split) {
			list.add(s.trim());
		}

		if (_audio != null || !_src.equals(list)) {
			_audio = null;
			setSrc(list);
		}
	}

	/** Sets the source list.
	 * <p>The client is updated if the list differs from the current one.
	 * Unlike {@link #setSrc(String)}, it does not clear the content set by
	 * {@link #setContent}.
	 * @param src the list of URLs, which is kept without copying. It cannot be
	 * null.
	 * @see #getSrc
	 * @since 7.0.0
	 */
	public void setSrc(List<String> src) {
		if (!src.equals(_src)) {
			_src = src;
			smartUpdate("src", new EncodedSrc());
		}
	}

	/** Returns whether to auto start playing the audio.
	 *
	 * <p>Default: false.
	 * @return true if the audio starts playing automatically.
	 * @since 7.0.0
	 */
	public boolean isAutoplay() {
		return _autoplay;
	}

	/** Sets whether to auto start playing the audio.
	 * <p>If the value changes, the client is updated.
	 * @param autoplay true to start playing once loaded.
	 * @see #isAutoplay
	 * @since 7.0.0
	 */
	public void setAutoplay(boolean autoplay) {
		if (_autoplay != autoplay) {
			_autoplay = autoplay;
			smartUpdate("autoplay", _autoplay);
		}
	}

	/** Returns whether and how the audio should be loaded.
	 * "none" or "metadata" or "auto" or null
	 * <p>Default: null (the client leaves it to the browser).
	 * @return "none", "metadata", "auto" or null.
	 * @since 7.0.0
	 */
	public String getPreload() {
		return _preload;
	}

	/** Sets whether and how the audio should be loaded.
	 * Refer to <a href="http://www.w3.org/TR/html5/embedded-content-0.html#attr-media-preload">Preload Attribute Description</a> for details.
	 * <p>If the value changes, the client is updated.
	 * @param preload which could be one of "none", "metadata", "auto"
	 * (case-insensitive). Any other value, null included, is taken as "auto".
	 * @see #getPreload
	 * @since 7.0.0
	 */
	public void setPreload(String preload) {
		if ("none".equalsIgnoreCase(preload)) {
			preload = "none";
		} else if ("metadata".equalsIgnoreCase(preload)) {
			preload = "metadata";
		} else {
			preload = "auto";
		}
		if (!preload.equals(_preload)) {
			_preload = preload;
			smartUpdate("preload", _preload);
		}
	}

	/** Returns whether to display the audio controls.
	 *
	 * <p>Default: false.
	 * @return true if the controls are displayed.
	 * @since 7.0.0
	 */
	public boolean isControls() {
		return _controls;
	}

	/** Sets whether to display the audio controls.
	 * <p>If the value changes, the client is updated.
	 * @param controls true to display the controls.
	 * @see #isControls
	 * @since 7.0.0
	 */
	public void setControls(boolean controls) {
		if (_controls != controls) {
			_controls = controls;
			smartUpdate("controls", _controls);
		}
	}

	/** Returns whether to play the audio repeatedly.
	 *
	 * <p>Default: false.
	 * @return true if the audio is played repeatedly.
	 * @since 3.6.1
	 */
	public boolean isLoop() {
		return _loop;
	}

	/** Sets whether to play the audio repeatedly.
	 * <p>If the value changes, the client is updated.
	 * @param loop true to play repeatedly.
	 * @see #isLoop
	 * @since 3.6.1
	 */
	public void setLoop(boolean loop) {
		if (_loop != loop) {
			_loop = loop;
			smartUpdate("loop", _loop);
		}
	}

	/** Returns whether to mute the audio.
	 *
	 * <p>Default: false.
	 * @return true if the audio is muted.
	 * @since 7.0.0
	 */
	public boolean isMuted() {
		return _muted;
	}

	/** Sets whether to mute the audio.
	 * <p>If the value changes, the client is updated.
	 * @param muted true to mute.
	 * @see #isMuted
	 * @since 7.0.0
	 */
	public void setMuted(boolean muted) {
		if (_muted != muted) {
			_muted = muted;
			smartUpdate("muted", _muted);
		}
	}

	/**
	 * Return whether the audio is playing, according to the last state
	 * reported by the client.
	 *
	 * @return true if audio is playing;
	 * @since 9.6.0
	 */
	public boolean isPlaying() {
		return _currentState == PLAY;
	}

	/**
	 * Return whether the audio is paused.
	 *
	 * @return true if audio is paused;
	 * @since 9.6.0
	 */
	public boolean isPaused() {
		return _currentState == PAUSE;
	}

	/**
	 * Return whether the audio is stopped.
	 * While the audio is ended, also means it is stopped.
	 *
	 * @return true if audio is stopped or ended;
	 * @since 9.6.0
	 */
	public boolean isStopped() {
		return _currentState == STOP || _currentState == END;
	}

	/**
	 * Return whether the audio is ended.
	 *
	 * @return true if audio is ended;
	 * @since 9.6.0
	 */
	public boolean isEnded() {
		return _currentState == END;
	}

	/** Sets the content directly.
	 *
	 * <p>Default: null.
	 *
	 * <p>Calling this method clears the source list set by {@link #setSrc(String)}
	 * ({@link #getSrc} then returns null).
	 * In other words, the last invocation of {@link #setContent} overrides
	 * the previous {@link #setSrc}, if any.
	 * <p>The client is updated if the content differs from the current one or
	 * a source was set; a non-null content then reloads.
	 * After setContent(null), neither source nor content is set; getSrc()
	 * returns null.
	 *
	 * @param audio the audio to play, or null to clear the content.
	 * @see #setSrc
	 */
	public void setContent(org.zkoss.sound.Audio audio) {
		if (_src != null || audio != _audio) {
			_audio = audio;
			_src = null;
			if (_audio != null)
				++_audver; //enforce browser to reload
			smartUpdate("src", new EncodedSrc());
		}
	}

	/** Returns the content set by {@link #setContent}.
	 * <p>Note: it won't fetch what is set thru by {@link #setSrc}.
	 * It simply returns what is passed to {@link #setContent}.
	 * @return the audio passed to {@link #setContent}, or null if none.
	 */
	public org.zkoss.sound.Audio getContent() {
		return _audio;
	}

	private List<String> getEncodedSrc() {
		final Desktop dt = getDesktop();
		List<String> list = new ArrayList<String>();
		if (_audio != null) {
			list.add(getAudioSrc());
		} else if (dt != null) {
			for (String src : _src) {
				list.add(dt.getExecution().encodeURL(src));
			}
		}
		return list;
	}

	/** Returns the encoded URL for the current audio content.
	 * Don't call this method unless _audio is not null;
	 */
	private String getAudioSrc() {
		return Utils.getDynamicMediaURI(this, _audver, _audio.getName(), _audio.getFormat());
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "src", getEncodedSrc());
		render(renderer, "autoplay", _autoplay);
		render(renderer, "preload", _preload);
		render(renderer, "controls", _controls);
		render(renderer, "loop", _loop);
		render(renderer, "muted", _muted);
	}

	@Override
	public void beforeChildAdded(Component child, Component insertBefore) {
		if (!(child instanceof Track))
			throw new UiException("Unsupported child for audio: " + child);
		super.beforeChildAdded(child, insertBefore);
	}

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/** A utility class to implement {@link #getExtraCtrl}.
	 * It is used only by component developers.
	 */
	protected class ExtraCtrl extends XulElement.ExtraCtrl implements DynamicMedia {
		public Media getMedia(String pathInfo) {
			return _audio;
		}
	}

	private class EncodedSrc implements org.zkoss.zk.au.DeferredValue {
		public Object getValue() {
			return getEncodedSrc();
		}
	}
}
