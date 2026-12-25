/* Doublespinner.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Dec 17, 2010 9:51:04 AM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.IOException;

import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.impl.NumberInputElement;
import org.zkoss.zul.mesg.MZul;

/**
 * An input box for a {@link Double} with spin buttons.
 * The up and down arrow keys and the spin buttons increase and decrease the
 * value by {@link #getStep}; a step that would pass the {@code min} or
 * {@code max} of the constraint string leaves the value unchanged.
 * An empty input has the value null.
 *
 * <p>The constraint string accepts {@code min} and {@code max} in addition to
 * the items of {@link SimpleConstraint}; see {@link #setConstraint(String)}.
 * <pre>{@code
 * <doublespinner constraint="min 0 max 1" step="0.1"/>
 * }</pre>
 *
 * <p>Default {@link #getZclass}: z-doublespinner.
 *
 * @author jumperchen
 * @since 5.0.6
 */
public class Doublespinner extends NumberInputElement {
	private double _step = 1.0;
	private boolean _btnVisible = true;

	/** Constructs a doublespinner with 11 columns and no value.
	 */
	public Doublespinner() {
		setCols(11);
	}

	/** Constructs a doublespinner with 11 columns and the given value.
	 * @param value the initial value
	 */
	public Doublespinner(double value) throws WrongValueException {
		this();
		setValue(Double.valueOf(value));
	}

	/** Returns the value, or null if the input is empty.
	 * @return the value, or null if the input is empty
	 * @exception WrongValueException if the user entered a wrong value, or the
	 * value was not validated yet and the constraint rejects it
	 */
	public Double getValue() throws WrongValueException {
		return (Double) getTargetValue();
	}

	protected Object getTargetValue() throws WrongValueException {
		Object val = super.getTargetValue();

		// ZK-1949, we need to accept the null value when invoking getValue()
		if (val == null)
			return null;

		if (val instanceof Double) {
			return val;
		}
		throw showCustomError(new WrongValueException(this, MZul.NUMBER_REQUIRED, val));
	}

	/** Returns the value as a {@code double}, or 0 if the input is empty.
	 * @return the value as a {@code double}, or 0 if the input is empty
	 * @exception WrongValueException as {@link #getValue} throws
	 */
	public double doubleValue() throws WrongValueException {
		final Object val = getTargetValue();
		return val != null ? ((Double) val).doubleValue() : 0;
	}

	/** Sets the value. The constraint, if any, validates it first.
	 * If the value differs from the current one, or an error message is
	 * shown, the value is sent to the client and the error message is cleared.
	 * @param value the value, or null to clear the input
	 * @exception WrongValueException if the constraint rejects the value
	 * @see #getValue
	 */
	public void setValue(Double value) throws WrongValueException {
		validate(value);
		setRawValue(value);
	}

	/**
	 * Returns the amount the spin buttons and the up and down arrow keys add
	 * to or subtract from the value.
	 * <p>Default: 1.
	 * @return the step
	 */
	public double getStep() {
		return _step;
	}

	/**
	 * Sets the amount the spin buttons and the up and down arrow keys add to
	 * or subtract from the value.
	 * @param step the step
	 * @see #getStep
	 */
	public void setStep(double step) {
		if (Double.compare(_step, step) != 0) {
			_step = step;
			smartUpdate("step", _step);
		}
	}

	/** Returns whether the spin buttons (on the right of the input) are visible.
	 * <p>Default: true.
	 * @return whether the spin buttons are visible
	 */
	public boolean isButtonVisible() {
		return _btnVisible;
	}

	/** Sets whether the spin buttons (on the right of the input) are visible.
	 * @param visible whether to show the spin buttons
	 * @see #isButtonVisible
	 */
	public void setButtonVisible(boolean visible) {
		if (_btnVisible != visible) {
			_btnVisible = visible;
			smartUpdate("buttonVisible", visible);
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-doublespinner" : _zclass;
	}

	/**
	 * Sets the constraint from a constraint string by creating a
	 * {@link SimpleDoubleSpinnerConstraint}: the items of {@link SimpleConstraint} plus
	 * {@code min} and {@code max}, such as {@code "min 0 max 1"}. The client widget
	 * parses the same string and also stops the spin buttons at the range.
	 * @param constr a list of constraints separated by comma, or null to
	 * remove the constraint
	 */
	public void setConstraint(String constr) {
		setConstraint(constr != null ? new SimpleDoubleSpinnerConstraint(constr) : null);
	}

	protected Object coerceFromString(String value) throws WrongValueException {
		final Object[] vals = toNumberOnly(value);
		final String val = (String) vals[0];
		if (val == null || val.length() == 0)
			return null;

		try {
			double v = Double.parseDouble(val);
			double divscale = vals[1] != null ? ((Integer) vals[1]).intValue() : 0;
			while (v != 0 && --divscale >= 0)
				v /= 10;
			return Double.valueOf(v);
		} catch (NumberFormatException ex) {
			throw showCustomError(new WrongValueException(this, MZul.NUMBER_REQUIRED, value));
		}
	}

	protected String coerceToString(Object value) {
		return value != null && getFormat() == null ? value instanceof Double
				? Doublebox.toLocaleString((Double) value, getDefaultLocale()) : value.toString()
				/*just in case*/ : formatNumber(value, null);
	}

	protected Object unmarshall(Object value) {
		if (value instanceof Integer) {
			return Double.valueOf(((Integer) value).doubleValue());
		}
		return value;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws IOException {
		super.renderProperties(renderer);
		if (Double.compare(_step, 1.0) != 0)
			renderer.render("step", _step);
		if (!_btnVisible)
			renderer.render("buttonVisible", _btnVisible);
	}

}
