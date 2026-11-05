/* Slider.java

	Purpose:
		
	Description:
		
	History:
		Thu Sep 29 20:16:03     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.IOException;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.ScrollEvent;
import org.zkoss.zul.impl.XulElement;

/**
 * A slider: the user drags its button, or clicks its track, to pick a position
 * between {@link #getMinpos} and {@link #getMaxpos}.
 *
 * <pre>{@code
 * <slider minpos="0" maxpos="200" curpos="50" step="10"/>
 * <slider mode="decimal" maxpos="1" step="0.05" slidingtext="{0} of 1"/>
 * }</pre>
 *
 * <p>Molds: "default", "sphere" and "scale", whose looks depend on the theme
 * ("scale" applies to a horizontal slider only); ZK EE adds "knob", a circular
 * dial that uses {@link #setAngleArc}, {@link #setStrokeWidth} and
 * {@link #setScaleInput}.
 *
 * <p>Events: onScroll and onScrolling. A {@link ScrollEvent} named onScroll is sent
 * when the user releases the button or clicks the track; {@link #getCurpos} is
 * updated before it is posted. A ScrollEvent named onScrolling is sent while the
 * user drags the button; it does not update {@link #getCurpos}. In the EE "knob"
 * mold, onScroll is also sent when the user turns the mouse wheel over the knob
 * or changes the value in its input box (the wheel also sends onScrolling).
 *
 * <p>Default {@link #getZclass}: "z-slider".
 *
 * @author tomyeh
 */
public class Slider extends XulElement {
	private String _orient = "horizontal", _mode = INTEGER;
	private Double _curpos = 0.0, _minpos = 0.0, _maxpos = 100.0, _pginc = -1.0, _step = -1.0;
	private String _name;
	private String _slidingtext = "{0}";

	//knob mode property
	private double _angleArc = 360.0;
	private double _strokeWidth = 10.0;
	private double _scaleInput = 1.0;
	private boolean _isInitialRender = false;

	/**
	 * The mode of a slider whose position is a whole number ({@link #setMode}).
	 * @since 7.0.1
	 */
	public static final String INTEGER = "integer";

	/**
	 * The mode of a slider whose position can have a fraction ({@link #setMode}).
	 * @since 7.0.1
	 */
	public static final String DECIMAL = "decimal";

	static {
		addClientEvent(Slider.class, Events.ON_SCROLL, CE_IMPORTANT | CE_DUPLICATE_IGNORE);
		addClientEvent(Slider.class, Events.ON_SCROLLING, CE_DUPLICATE_IGNORE);
	}

	/**
	 * Constructs a horizontal slider from 0 to 100, at position 0.
	 */
	public Slider() {
	}

	/**
	 * Constructs a horizontal slider from 0 to 100, at the position.
	 * @param curpos the current position, see {@link #setCurpos(int)}
	 */
	public Slider(int curpos) {
		this();
		setCurpos(curpos);
	}

	boolean inScaleMold() {
		return "scale".equals(getMold());
	}

	boolean inSphereMold() {
		return "sphere".equals(getMold());
	}

	public String getZclass() {
		return _zclass == null ? "z-slider" : _zclass;
	}

	/**
	 * Returns the orientation: "horizontal" or "vertical".
	 *
	 * <p>Default: "horizontal".
	 * @return "horizontal" or "vertical"
	 */
	public String getOrient() {
		return _orient;
	}

	/**
	 * Sets the orientation. A vertical slider does not support the "scale" mold
	 * ({@link #setMold}).
	 * @param orient either "horizontal" or "vertical"
	 * @throws WrongValueException if orient is neither "horizontal" nor "vertical"
	 * @since 3.5.0
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		if (!"horizontal".equals(orient) && !"vertical".equals(orient))
			throw new WrongValueException("orient cannot be " + orient);
		if (!Objects.equals(orient, _orient)) {
			_orient = orient;
			smartUpdate("orient", _orient);
		}
	}

	/**
	 * Returns the text of the tooltip shown while the user drags the button, where
	 * "{0}" stands for the position.
	 *
	 * <p>Default: "{0}".
	 * @return the tooltip text, never null
	 * @since 3.0.1
	 */
	public String getSlidingtext() {
		return _slidingtext;
	}

	/**
	 * Sets the text of the tooltip shown while the user drags the button. Each
	 * "{0}" is replaced with the position in the browser, and the result is shown
	 * as sanitized HTML.
	 * @param slidingtext the text; null or "" is the same as "{0}"
	 * @since 3.0.1
	 * @see #getSlidingtext
	 */
	public void setSlidingtext(String slidingtext) {
		if (slidingtext == null || slidingtext.length() == 0)
			slidingtext = "{0}";
		if (!slidingtext.equals(_slidingtext)) {
			_slidingtext = slidingtext;
			smartUpdate("slidingtext", _slidingtext);
		}
	}

	/**
	 * Returns the current position, with any fraction dropped
	 * ({@link #getCurposInDouble} for a "decimal" slider).
	 *
	 * <p>Default: 0.
	 * @return the current position
	 */
	public int getCurpos() {
		return _curpos.intValue();
	}

	/**
	 * Returns the current position.
	 *
	 * <p>Default: 0.
	 * @return the current position
	 * @since 7.0.1
	 */
	public double getCurposInDouble() {
		return _curpos;
	}

	/**
	 * Sets the current position, as {@link #setCurpos(double)} does.
	 * @param curpos the position
	 */
	public void setCurpos(int curpos) {
		setCurpos((double) curpos);
	}

	/**
	 * Sets the current position. No event is sent. The position is stored and
	 * sent to the browser as given; it is clamped to the range from
	 * {@link #getMinpos} to {@link #getMaxpos} when the slider is rendered.
	 * @param curpos the position
	 * @since 7.0.1
	 * @see #getCurposInDouble
	 */
	public void setCurpos(double curpos) throws WrongValueException {
		if (_isInitialRender) // ZK-5631: should defer validate on initial render
			validateCurpos();

		if (Double.compare(_curpos, curpos) != 0) {
			_curpos = curpos;
			smartUpdate("curpos", _curpos);
		}
	}

	private void validateCurpos() {
		if (_curpos < _minpos)
			_curpos = _minpos;
		else if (_curpos > _maxpos)
			_curpos = _maxpos;
		_isInitialRender = true;
	}

	/**
	 * Returns the minimal position, with any fraction dropped.
	 *
	 * <p>Default: 0.
	 * @return the minimal position
	 */
	public int getMinpos() {
		return _minpos.intValue();
	}

	/**
	 * Returns the minimal position.
	 *
	 * <p>Default: 0.
	 * @return the minimal position
	 * @since 7.0.1
	 */
	public double getMinposInDouble() {
		return _minpos;
	}

	/**
	 * Sets the minimal position, as {@link #setMinpos(double)} does.
	 * @param minpos the minimal position, 0 or greater
	 * @throws WrongValueException if minpos is negative
	 */
	public void setMinpos(int minpos) {
		setMinpos((double) minpos);
	}

	/**
	 * Sets the minimal position. If the current position is less than it, the
	 * current position is moved to it. It is not checked against
	 * {@link #getMaxpos}.
	 * @param minpos the minimal position, 0 or greater
	 * @throws WrongValueException if minpos is negative
	 * @since 7.0.1
	 * @see #getMinposInDouble
	 */
	public void setMinpos(double minpos) throws WrongValueException {
		if (minpos < 0)
			throw new WrongValueException("Nonpositive is not allowed: " + minpos);

		if (Double.compare(_minpos, minpos) != 0) {
			if (_curpos < minpos)
				_curpos = minpos;
			_minpos = minpos;
			smartUpdate("minpos", _minpos);
		}
	}

	/**
	 * Returns the maximal position, with any fraction dropped.
	 *
	 * <p>Default: 100.
	 * @return the maximal position
	 */
	public int getMaxpos() {
		return _maxpos.intValue();
	}

	/**
	 * Returns the maximal position.
	 *
	 * <p>Default: 100.
	 * @return the maximal position
	 * @since 7.0.1
	 */
	public double getMaxposInDouble() {
		return _maxpos;
	}

	/**
	 * Sets the maximal position, as {@link #setMaxpos(double)} does.
	 * @param maxpos the maximal position, greater than 0
	 * @throws WrongValueException if maxpos is not positive
	 */
	public void setMaxpos(int maxpos) {
		setMaxpos((double) maxpos);
	}

	/**
	 * Sets the maximal position. If the current position is greater than it, the
	 * current position is moved to it. It is not checked against
	 * {@link #getMinpos}.
	 * @param maxpos the maximal position, greater than 0
	 * @throws WrongValueException if maxpos is not positive
	 * @since 7.0.1
	 * @see #getMaxposInDouble
	 */
	public void setMaxpos(double maxpos) throws WrongValueException {
		if (maxpos <= 0)
			throw new WrongValueException("Nonpositive is not allowed: " + maxpos);

		if (Double.compare(_maxpos, maxpos) != 0) {
			if (_curpos > maxpos)
				_curpos = maxpos;
			_maxpos = maxpos;
			smartUpdate("maxpos", _maxpos);
		}
	}

	/**
	 * Returns whether the orientation is "vertical" ({@link #getOrient}).
	 * @return true if the orientation is "vertical"
	 * @since 3.5.0
	 */
	public boolean isVertical() {
		return "vertical".equals(getOrient());
	}

	/**
	 * Returns the amount the position moves by when the user clicks the track,
	 * with any fraction dropped; -1 if the button moves to the clicked position,
	 * snapped to {@link #getStep} if a step is set.
	 *
	 * <p>Default: -1.
	 * @return the page increment, or a negative value if the button moves to the
	 * clicked position
	 */
	public int getPageIncrement() {
		return _pginc.intValue();
	}

	/**
	 * Returns the amount the position moves by when the user clicks the track;
	 * -1 if the button moves to the clicked position, snapped to
	 * {@link #getStepInDouble} if a step is set.
	 *
	 * <p>Default: -1.
	 * @return the page increment, or a negative value if the button moves to the
	 * clicked position
	 * @since 7.0.1
	 */
	public double getPageIncrementInDouble() {
		return _pginc;
	}

	/**
	 * Sets the amount the position moves by when the user clicks the track, as
	 * {@link #setPageIncrement(double)} does.
	 * @param pginc the page increment; a negative value moves the button to the
	 * clicked position
	 */
	public void setPageIncrement(int pginc) {
		setPageIncrement((double) pginc);
	}

	/**
	 * Sets the amount the position moves by when the user clicks the track.
	 * @param pginc the page increment; a negative value moves the button to the
	 * clicked position
	 * @since 7.0.1
	 * @see #getPageIncrementInDouble
	 */
	public void setPageIncrement(double pginc) throws WrongValueException {
		if (Double.compare(_pginc, pginc) != 0) {
			_pginc = pginc;
			smartUpdate("pageIncrement", _pginc);
		}
	}

	/**
	 * Returns the step, the amount the position snaps to as the user moves the
	 * button, with any fraction dropped; -1 if there is no step.
	 *
	 * <p>Default: -1.
	 * @return the step, or -1 if there is none
	 * @since 7.0.1
	 * @see #getStepInDouble
	 */
	public int getStep() {
		return _step.intValue();
	}

	/**
	 * Returns the step, the amount the position snaps to as the user moves the
	 * button; -1 if there is no step. Without a step, an "integer" slider moves by
	 * whole numbers, and a "decimal" slider moves by 0.1. A "decimal" position has
	 * as many digits after the decimal point as the most precise of the step (0.1
	 * when there is none), minpos and maxpos.
	 *
	 * <p>Default: -1.
	 * @return the step, or -1 if there is none
	 * @since 7.0.1
	 */
	public double getStepInDouble() {
		return _step;
	}

	/**
	 * Sets the step, as {@link #setStep(double)} does.
	 * @param step the step; 0 or a negative value means no step
	 * @since 7.0.1
	 */
	public void setStep(int step) {
		setStep((double) step);
	}

	/**
	 * Sets the step, the amount the position snaps to as the user moves the
	 * button.
	 * @param step the step; 0 or a negative value means no step and is stored
	 * as -1
	 * @since 7.0.1
	 * @see #getStepInDouble
	 */
	public void setStep(double step) throws WrongValueException {
		if (step <= 0)
			step = -1;
		if (Double.compare(_step, step) != 0) {
			_step = step;
			smartUpdate("step", _step);
		}
	}

	/**
	 * Returns the name of a hidden HTML input element that holds the position,
	 * which is needed only when the slider is submitted with an HTML form to an
	 * application that reads the request directly, such as a servlet. An
	 * application based on ZK events does not need it.
	 *
	 * <p>Default: null (no hidden input).
	 * @return the name, or null if there is no hidden input
	 * @since 3.0.0
	 */
	public String getName() {
		return _name;
	}

	/**
	 * Sets the name of a hidden HTML input element that holds the position, for
	 * submitting with an HTML form.
	 * @param name the name; "" is the same as null
	 * @since 3.0.0
	 * @see #getName
	 */
	public void setName(String name) {
		if (name != null && name.length() == 0)
			name = null;
		if (!Objects.equals(_name, name)) {
			_name = name;
			smartUpdate("name", _name);
		}
	}

	/**
	 * Sets the mold: "default", "sphere", "scale", or "knob" with ZK EE.
	 * @param mold the mold
	 * @throws WrongValueException if the slider is vertical and the mold starts
	 * with "scale"
	 */
	public void setMold(String mold) {
		if (isVertical()) {
			if (mold.startsWith("scale")) {
				throw new WrongValueException("Unsupported vertical orient in mold : " + mold);
			} else {
				super.setMold(mold);
			}
		} else {
			super.setMold(mold);
		}
	}

	/**
	 * Sets whether the position is a whole number ({@link #INTEGER}) or can have a
	 * fraction ({@link #DECIMAL}). The "knob" mold ignores the mode; use
	 * {@link #setStep(double)} to control its precision instead.
	 *
	 * <p>Default: {@link #INTEGER}.
	 * @param mode either "integer" or "decimal"
	 * @throws WrongValueException if mode is neither "integer" nor "decimal"
	 * @since 7.0.1
	 * @see #isDecimal
	 */
	public void setMode(String mode) {
		if (!INTEGER.equals(mode) && !DECIMAL.equals(mode))
			throw new WrongValueException("mode cannot be " + mode);
		if (!Objects.equals(_mode, mode)) {
			_mode = mode;
			smartUpdate("mode", _mode);
		}
	}

	/**
	 * Returns whether the mode is {@link #DECIMAL} ({@link #setMode}).
	 *
	 * <p>Default: false.
	 * @return true if the mode is "decimal"
	 * @since 7.0.1
	 */
	public boolean isDecimal() {
		return DECIMAL.equals(_mode);
	}

	/**
	 * Sets the minimal and maximal positions, as {@link #setRange(double, double)}
	 * does.
	 * @param minpos the minimal position, 0 or greater
	 * @param maxpos the maximal position, greater than 0
	 * @throws WrongValueException if minpos is negative or maxpos is not positive
	 * @since 7.0.1
	 */
	public void setRange(int minpos, int maxpos) {
		setRange((double) minpos, (double) maxpos);
	}

	/**
	 * Sets the minimal and maximal positions: {@link #setMinpos(double)} and then
	 * {@link #setMaxpos(double)}.
	 * @param minpos the minimal position, 0 or greater
	 * @param maxpos the maximal position, greater than 0
	 * @throws WrongValueException if minpos is negative or maxpos is not positive;
	 * if only maxpos is wrong, minpos has already been set
	 * @since 7.0.1
	 */
	public void setRange(double minpos, double maxpos) {
		setMinpos(minpos);
		setMaxpos(maxpos);
	}

	/**
	 * Sets the angle of the arc of the "knob" mold, in degrees.
	 * @param angleArc the angle, greater than 0 and at most 360 (a full circle)
	 * @throws WrongValueException if angleArc is not greater than 0 or is greater
	 * than 360
	 * @since 8.6.0
	 * @see #getAngleArc
	 */
	public void setAngleArc(double angleArc) {
		if (angleArc > 360 || angleArc <= 0) {
			throw new WrongValueException("The value of angleArc should be between 0 and 360 degree");
		} else if (_angleArc != angleArc) {
			_angleArc = angleArc;
			smartUpdate("angleArc", _angleArc);
		}
	}

	/**
	 * Returns the angle of the arc of the "knob" mold, in degrees. It is used only
	 * by the "knob" mold, available with ZK EE.
	 *
	 * <p>Default: 360.0 (a full circle).
	 * @return the angle in degrees
	 * @since 8.6.0
	 */
	public double getAngleArc() {
		return _angleArc;
	}

	/**
	 * Sets the width of the stroke of the arc of the "knob" mold.
	 * @param strokeWidth the stroke width, greater than 0
	 * @throws WrongValueException if strokeWidth is not positive
	 * @since 8.6.0
	 * @see #getStrokeWidth
	 */
	public void setStrokeWidth(double strokeWidth) {
		if (strokeWidth <= 0)
			throw new WrongValueException("The value of strokeWidth should be larger than 0");
		if (_strokeWidth != strokeWidth) {
			_strokeWidth = strokeWidth;
			smartUpdate("strokeWidth", _strokeWidth);
		}
	}

	/**
	 * Returns the width of the stroke of the arc of the "knob" mold. It is used
	 * only by the "knob" mold, available with ZK EE.
	 *
	 * <p>Default: 10.0.
	 * @return the stroke width
	 * @since 8.6.0
	 */
	public double getStrokeWidth() {
		return _strokeWidth;
	}

	/**
	 * Sets the scale ratio of the input box in the middle of the "knob" mold; for
	 * example, 1.5 makes it one and a half times as large.
	 *
	 * <p>The new value is not checked: the check is made on the ratio currently
	 * set, so a non-positive value is stored, and the next call then throws.
	 * @param scaleInput the scale ratio; it should be greater than 0
	 * @throws WrongValueException if the ratio currently set is not positive
	 * @since 8.6.0
	 * @see #getScaleInput
	 */
	public void setScaleInput(double scaleInput) {
		if (_scaleInput <= 0)
			throw new WrongValueException("The value of scaleInput should be larger than 0");
		if (_scaleInput != scaleInput) {
			_scaleInput = scaleInput;
			smartUpdate("scaleInput", _scaleInput);
		}
	}

	/**
	 * Returns the scale ratio of the input box in the middle of the "knob" mold. It
	 * is used only by the "knob" mold, available with ZK EE.
	 *
	 * <p>Default: 1.0.
	 * @return the scale ratio
	 * @since 8.6.0
	 */
	public double getScaleInput() {
		return _scaleInput;
	}

	/**
	 * Returns false: a slider cannot have children.
	 */
	protected boolean isChildable() {
		return false;
	}

	/**
	 * Processes an AU request. In addition to what {@link XulElement#service}
	 * handles, it handles onScroll, which updates the current position (to no less
	 * than {@link #getMinpos}) before the {@link ScrollEvent} is posted, and
	 * onScrolling, which posts the {@link ScrollEvent} only.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (Events.ON_SCROLL.equals(cmd)) {
			ScrollEvent evt = ScrollEvent.getScrollEvent(request);
			double curpos = evt.getPosInDouble();
			_curpos = curpos > _minpos ? curpos : _minpos;
			Events.postEvent(evt);
		} else if (Events.ON_SCROLLING.equals(cmd)) {
			ScrollEvent evt = ScrollEvent.getScrollEvent(request);
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws IOException {
		super.renderProperties(renderer);
		validateCurpos();
		if (!"horizontal".equals(_orient))
			renderer.render("orient", _orient);
		if (!"{0}".equals(_slidingtext))
			renderer.render("slidingtext", _slidingtext);
		if (_curpos != 0)
			renderer.render("curpos", _curpos);
		if (_maxpos != 100)
			renderer.render("maxpos", _maxpos);
		if (_minpos != 0)
			renderer.render("minpos", _minpos);
		if (_pginc >= 0)
			renderer.render("pageIncrement", _pginc);
		if (_step > 0)
			renderer.render("step", _step);
		if (_strokeWidth != 10.0)
			renderer.render("strokeWidth", _strokeWidth);
		if (_angleArc != 360.0)
			renderer.render("angleArc", _angleArc);
		if (_scaleInput != 1.0)
			renderer.render("scaleInput", _scaleInput);
		if (_name != null)
			renderer.render("name", _name);
		if (!INTEGER.equals(_mode))
			renderer.render("mode", _mode);
	}
}