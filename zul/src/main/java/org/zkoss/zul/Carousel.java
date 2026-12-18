/* Carousel.java

	Purpose:

	Description:

	History:
		Wed Apr 22 2026, Created by yuehfeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul;

import java.util.Map;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * A carousel (slideshow) container. Children must be {@link Carouselitem}.
 * One slide is active at a time; the user can move between slides with the
 * arrows, the indicators or the keyboard, and the carousel can advance by itself
 * ({@link #setAutoplay autoplay}).
 *
 * <p>Events:
 * <ul>
 * <li>onSelect ({@link org.zkoss.zk.ui.event.SelectEvent}): sent after the
 * carousel moves to another slide, by the user or by autoplay.
 * {@code getSelectedItems()} and
 * {@code getReference()} hold the newly active {@link Carouselitem}, and the
 * server-side {@link #getActiveIndex active index} is updated before the event is
 * posted.</li>
 * <li>onChanging ({@link InputEvent}): sent before the carousel moves to another
 * slide, by the user or by autoplay (an autoplay move is sent only if a
 * listener is registered). {@code getValue()} is the target index (a String) and
 * {@code getPreviousValue()} is the old index (an Integer). It cannot veto the
 * change.</li>
 * </ul>
 * An event whose index is out of range of the current children is dropped.
 * Adding a child re-renders the carousel; removing one also moves the active
 * index back into range.
 *
 * <p>Default {@link #getZclass}: "z-carousel".
 *
 * @author yuehfeng
 * @since 11.0.0
 */
public class Carousel extends XulElement {
	private static final long serialVersionUID = 6938934209815550099L;

	static {
		addClientEvent(Carousel.class, Events.ON_SELECT, CE_IMPORTANT | CE_DUPLICATE_IGNORE);
		// onChanging fires before the index changes and cannot veto it; getValue() is the target index (String), getPreviousValue() the old Integer
		addClientEvent(Carousel.class, Events.ON_CHANGING, CE_DUPLICATE_IGNORE);
	}

	private int _activeIndex;
	private boolean _autoplay;
	private int _interval = 5000;
	private boolean _showArrows = true;
	private boolean _showIndicators = true;
	private boolean _loop = true;
	private boolean _pause = true;
	private boolean _keyboard = true;
	private String _orient = "horizontal";
	private String _effect = "slide";

	/** Creates an empty carousel.
	 */
	public Carousel() {
	}

	/** Returns the index of the currently active slide.
	 * <p>Default: 0.
	 * <p>Matches what {@link #renderProperties} actually sends to the client:
	 * when the stored {@code _activeIndex} exceeds the current child count
	 * (e.g. ZUL set <code>activeIndex='5'</code> before adding children),
	 * the value is clamped to {@code count - 1} — or 0 when there are no
	 * slides — for both render and getter so callers never observe an index
	 * that doesn't correspond to a real slide.
	 * @return the zero-based index of the active slide
	 * @see #setActiveIndex
	 * @see #getSelectedItem
	 */
	public int getActiveIndex() {
		final int count = getChildren().size();
		if (_activeIndex >= count)
			return count == 0 ? 0 : count - 1;
		return _activeIndex;
	}

	/** Sets the index of the currently active slide.
	 * <p>No onSelect or onChanging event is sent for a change made by this method.
	 * @param activeIndex the zero-based index of the slide to activate; must be
	 *     in {@code [0, slideCount-1]} once the carousel has been rendered to the
	 *     client for the first time (0 is also accepted when there is no slide).
	 *     Setting a different value pushes the new value to the client via
	 *     {@code smartUpdate}.
	 * @throws WrongValueException if {@code activeIndex} is negative, or if the
	 *     carousel is already initialized and {@code activeIndex} is not less than the
	 *     slide count. Until the carousel is initialized a non-negative value is
	 *     stored unchecked, because a ZUL page may set it above the carousel's own
	 *     {@code carouselitem} children.
	 * @see #getActiveIndex
	 */
	public void setActiveIndex(int activeIndex) throws WrongValueException {
		if (activeIndex < 0)
			throw new WrongValueException("Out of bound: " + activeIndex);
		if (!isInitialized()) {
			_activeIndex = activeIndex;
			return;
		}
		final int count = getChildren().size();
		// An empty carousel accepts 0, or setActiveIndex(getActiveIndex()) would throw
		if (activeIndex >= count && !(count == 0 && activeIndex == 0))
			throw new WrongValueException("Out of bound: " + activeIndex + " while size=" + count);
		if (_activeIndex != activeIndex) {
			_activeIndex = activeIndex;
			smartUpdate("activeIndex", _activeIndex);
		}
	}

	/** Returns whether the carousel advances through its slides automatically.
	 * <p>Default: false.
	 * @return whether autoplay is enabled
	 * @see #setAutoplay
	 * @since 11.0.0
	 */
	public boolean isAutoplay() {
		return _autoplay;
	}

	/** Sets whether the carousel advances through its slides automatically.
	 * <p>Autoplay pauses while the cursor hovers over the carousel
	 * (see {@link #setPause}), while the page is hidden, and stays stopped when the
	 * browser asks for reduced motion; while autoplay is on, the user can also
	 * toggle it with the Space key when the keyboard is enabled
	 * ({@link #setKeyboard}).
	 * @param autoplay true to start advancing slides automatically (using the
	 *     {@link #getInterval interval}), false to leave navigation manual.
	 * @see #isAutoplay
	 */
	public void setAutoplay(boolean autoplay) {
		if (_autoplay != autoplay) {
			_autoplay = autoplay;
			smartUpdate("autoplay", _autoplay);
		}
	}

	/** Returns the autoplay interval in milliseconds.
	 * <p>Default: 5000.
	 * @return the interval in milliseconds
	 * @see #setInterval
	 * @since 11.0.0
	 */
	public int getInterval() {
		return _interval;
	}

	/** Sets the autoplay interval in milliseconds.
	 * @param interval the time in milliseconds a slide stays before autoplay
	 * advances to the next one; at least 500
	 * @throws WrongValueException if {@code interval} is less than 500ms — the
	 *     animation cannot reliably finish (and screen readers cannot
	 *     announce the slide change) inside a tighter window.
	 * @see #getInterval
	 */
	public void setInterval(int interval) throws WrongValueException {
		if (interval < 500)
			throw new WrongValueException("interval must be >= 500ms: " + interval);
		if (_interval != interval) {
			_interval = interval;
			smartUpdate("interval", _interval);
		}
	}

	/** Returns whether the previous/next navigation arrows are shown.
	 * <p>Default: true.
	 * @return whether the arrows are shown
	 * @see #setShowArrows
	 * @since 11.0.0
	 */
	public boolean isShowArrows() {
		return _showArrows;
	}

	/** Sets whether the previous/next navigation arrows are shown.
	 * @param showArrows true to display the navigation arrows, false to hide them.
	 * @see #isShowArrows
	 */
	public void setShowArrows(boolean showArrows) {
		if (_showArrows != showArrows) {
			_showArrows = showArrows;
			smartUpdate("showArrows", _showArrows);
		}
	}

	/** Returns whether the slide indicators (the position dots) are shown.
	 * <p>Default: true.
	 * @return whether the indicators are shown
	 * @see #setShowIndicators
	 * @since 11.0.0
	 */
	public boolean isShowIndicators() {
		return _showIndicators;
	}

	/** Sets whether the slide indicators (the position dots) are shown.
	 * @param showIndicators true to display the indicators, false to hide them.
	 * @see #isShowIndicators
	 */
	public void setShowIndicators(boolean showIndicators) {
		if (_showIndicators != showIndicators) {
			_showIndicators = showIndicators;
			smartUpdate("showIndicators", _showIndicators);
		}
	}

	/** Returns whether the carousel wraps around from the last slide back to the
	 * first (and vice versa).
	 * <p>Default: true.
	 * @return whether the carousel wraps around
	 * @see #setLoop
	 * @since 11.0.0
	 */
	public boolean isLoop() {
		return _loop;
	}

	/** Sets whether the carousel wraps around from the last slide back to the
	 * first (and vice versa).
	 * @param loop true to wrap around continuously, false to stop at the ends.
	 * @see #isLoop
	 */
	public void setLoop(boolean loop) {
		if (_loop != loop) {
			_loop = loop;
			smartUpdate("loop", _loop);
		}
	}

	/** Whether autoplay pauses while the cursor hovers over the carousel.
	 * <p>Default: true.
	 * @return whether autoplay pauses on hover
	 * @see #setPause
	 * @since 11.0.0
	 */
	public boolean isPause() {
		return _pause;
	}

	/** Sets whether autoplay pauses while the cursor hovers over the carousel.
	 * @param pause true to pause autoplay on hover, false to keep advancing.
	 * @see #isPause
	 */
	public void setPause(boolean pause) {
		if (_pause != pause) {
			_pause = pause;
			smartUpdate("pause", _pause);
		}
	}

	/** Whether the carousel reacts to left/right arrow keys when focused.
	 * When the orientation is "vertical", the up/down arrow keys work as well.
	 * <p>Default: true.
	 * @return whether keyboard navigation is enabled
	 * @see #setKeyboard
	 * @since 11.0.0
	 */
	public boolean isKeyboard() {
		return _keyboard;
	}

	/** Sets whether the carousel reacts to left/right arrow keys when focused.
	 * @param keyboard true to enable arrow-key navigation, false to disable it.
	 * @see #isKeyboard
	 */
	public void setKeyboard(boolean keyboard) {
		if (_keyboard != keyboard) {
			_keyboard = keyboard;
			smartUpdate("keyboard", _keyboard);
		}
	}

	/** Returns the orientation along which the slides advance.
	 * <p>Default: "horizontal".
	 * @return "horizontal" or "vertical"
	 * @see #setOrient
	 * @since 11.0.0
	 */
	public String getOrient() {
		return _orient;
	}

	/** Sets the orientation along which the slides advance.
	 * @param orient one of "horizontal" or "vertical"; a null value is treated
	 *     as "horizontal".
	 * @throws WrongValueException if {@code orient} is neither "horizontal" nor
	 *     "vertical".
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		orient = Utils.checkEnum(orient, "horizontal", "orient must be horizontal or vertical: ", "horizontal", "vertical");
		if (!Objects.equals(_orient, orient)) {
			_orient = orient;
			smartUpdate("orient", _orient);
		}
	}

	/** Returns the transition effect used when moving between slides.
	 * <p>Default: "slide".
	 * @return "slide", "fade" or "none"
	 * @see #setEffect
	 * @since 11.0.0
	 */
	public String getEffect() {
		return _effect;
	}

	/** Sets the transition effect used when moving between slides.
	 * @param effect one of "slide", "fade" or "none"; a null value is treated
	 *     as "slide".
	 * @throws WrongValueException if {@code effect} is none of "slide", "fade"
	 *     or "none".
	 * @see #getEffect
	 */
	public void setEffect(String effect) throws WrongValueException {
		effect = Utils.checkEnum(effect, "slide", "effect must be slide/fade/none: ", "slide", "fade", "none");
		if (!Objects.equals(_effect, effect)) {
			_effect = effect;
			smartUpdate("effect", _effect);
		}
	}

	@Override
	public String getZclass() {
		return _zclass == null ? "z-carousel" : _zclass;
	}

	@Override
	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		final int effectiveIdx = getActiveIndex();
		super.renderProperties(renderer);
		render(renderer, "activeIndex", effectiveIdx);
		render(renderer, "autoplay", _autoplay);
		if (_interval != 5000)
			render(renderer, "interval", _interval);
		if (!_showArrows)
			renderer.render("showArrows", false);
		if (!_showIndicators)
			renderer.render("showIndicators", false);
		if (!_loop)
			renderer.render("loop", false);
		if (!_pause)
			renderer.render("pause", false);
		if (!_keyboard)
			renderer.render("keyboard", false);
		if (!"horizontal".equals(_orient))
			render(renderer, "orient", _orient);
		if (!"slide".equals(_effect))
			render(renderer, "effect", _effect);
	}

	@Override
	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Carouselitem))
			throw new UiException("Unsupported child for carousel: " + child);
		super.beforeChildAdded(child, refChild);
	}

	@Override
	public void onChildAdded(Component child) {
		super.onChildAdded(child);
		// No clamp here: children attach one by one after activeIndex="N" is set; getActiveIndex() clamps at read time.
		// Rerender: the mold draws the arrows and dots from the child count, and the track has no cave for a native insert.
		invalidate();
	}

	@Override
	public void onChildRemoved(Component child) {
		super.onChildRemoved(child);
		final int count = getChildren().size();
		if (count == 0) {
			if (_activeIndex != 0) {
				_activeIndex = 0;
				smartUpdate("activeIndex", _activeIndex);
			}
		} else if (_activeIndex >= count) {
			_activeIndex = count - 1;
			smartUpdate("activeIndex", _activeIndex);
		}
		invalidate();
	}

	@Override
	public void service(AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (everError && (cmd.equals(Events.ON_SELECT) || cmd.equals(Events.ON_CHANGING)))
			return;
		if (cmd.equals(Events.ON_SELECT)) {
			final Map<String, Object> data = request.getData();
			// Drop a bad or out-of-range index (the client may race onChildRemoved): clamping would select a slide the user did not click
			final Object idxObj = data.get("index");
			if (idxObj instanceof Number) {
				final int idx = ((Number) idxObj).intValue();
				final int count = getChildren().size();
				if (idx >= 0 && idx < count) {
					_activeIndex = idx;
					// Keep a data map holding only the validated index so event.data.index bindings still resolve
					final Carouselitem item = (Carouselitem) getChildren().get(idx);
					Events.postEvent(new org.zkoss.zk.ui.event.SelectEvent<Carouselitem, Object>(
							Events.ON_SELECT, this,
							java.util.Collections.singleton(item),
							null, null, null, null, null,
							item,
							java.util.Collections.singletonMap("index", idx),
							0));
				}
			}
		} else if (cmd.equals(Events.ON_CHANGING)) {
			final Map<String, Object> data = request.getData();
			final Object fromObj = data.get("fromIndex");
			final Object toObj = data.get("toIndex");
			if (fromObj instanceof Number && toObj instanceof Number) {
				final int fromIdx = ((Number) fromObj).intValue();
				final int toIdx = ((Number) toObj).intValue();
				final int count = getChildren().size();
				if (fromIdx >= 0 && fromIdx < count
						&& toIdx >= 0 && toIdx < count) {
					Events.postEvent(new InputEvent(Events.ON_CHANGING, this,
							String.valueOf(toIdx), fromIdx));
				}
			}
		} else {
			super.service(request, everError);
		}
	}

	/** Returns the currently active item, or null when there are no slides.
	 * <p>The lookup uses the same clamped index as {@link #getActiveIndex} so
	 * the two getters stay in agreement when {@code _activeIndex} was set
	 * out of range before any child was attached.
	 * @return the active {@link Carouselitem}, or null if there is no slide
	 * @see #getActiveIndex
	 */
	public Carouselitem getSelectedItem() {
		java.util.List<?> children = getChildren();
		int idx = getActiveIndex();
		if (idx >= 0 && idx < children.size())
			return (Carouselitem) children.get(idx);
		return null;
	}
}
