/* SimpleNumberInputConstraint.java

        Purpose:
                
        Description:
                
        History:
                Tue Apr 24 13:17:43 CST 2025, Created by jamson

Copyright (C) 2025 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.mesg.MZul;

/**
 * A {@link SimpleConstraint} for number inputs that also limits the value to
 * a range. In addition to the flags of {@link SimpleConstraint}, the
 * constraint string accepts {@code min <number>} and {@code max <number>},
 * either as separate items ({@code "min 0, max 10"}) or as one item
 * ({@code "min 0 max 10"}).
 * The number is parsed by {@link #parseValue}.
 *
 * <p>{@link Spinner} and {@link Doublespinner} use the subclasses
 * {@link SimpleSpinnerConstraint} and {@link SimpleDoubleSpinnerConstraint}
 * for a constraint string, and their client widgets also check the min and
 * max of the string and stop the spin buttons at the range.
 *
 * <p>Like {@link SimpleConstraint}, a constraint string is parsed the first
 * time {@link #validate} is called, so {@link #getMin} and {@link #getMax}
 * reflect its {@code min} and {@code max} only after that.
 *
 * @param <T> the number type of the value
 *
 * @author Jamson Chan
 * @since 10.2.0
 */
public abstract class SimpleNumberInputConstraint<T extends Number & Comparable<T>> extends SimpleConstraint {
    
    private T _min;
    private T _max;

    /** Constructs a constraint without flags or range.
     */
    public SimpleNumberInputConstraint() {
        super(0);
    }

    /** Constructs a constraint with flags and no range.
     *
     * @param flags a combination of {@link #NO_POSITIVE}, {@link #NO_NEGATIVE},
     * {@link #NO_ZERO}, and so on.
     */
    public SimpleNumberInputConstraint(int flags) {
        super(flags);
    }

    /** Constructs a constraint with a list of constraints separated by comma.
     * The string is parsed the first time {@link #validate} is called; an
     * unknown item, an unparsable number, or a min greater than the max in a
     * single {@code min ... max ...} item throws {@link UiException} then.
     *
     * @param constraint a list of constraints separated by comma, in the
     * syntax of {@link SimpleConstraint#SimpleConstraint(String)} plus
     * {@code min} and {@code max}.
     * Example: {@code "no zero, min -10 max 10"}
     */
    public SimpleNumberInputConstraint(String constraint) {
        super(constraint);
    }

    /**
     * Returns the minimum value allowed, or null if there is no lower bound.
     * <p>Default: null.
     * @return the minimum value, or null for no lower bound
     */
    public T getMin() {
        return _min;
    }

    /**
     * Sets the minimum value allowed.
     * The value is checked at the server only: the client widget knows only
     * the min of the constraint string. If this constraint was created from a
     * string that has a min, parsing the string on the first validation
     * replaces the value set here.
     *
     * @param min the minimum value, or null for no lower bound
     * @see #getMin
     */
    public void setMin(T min) {
        _min = min;
    }

    /**
     * Returns the maximum value allowed, or null if there is no upper bound.
     * <p>Default: null.
     * @return the maximum value, or null for no upper bound
     */
    public T getMax() {
        return _max;
    }

    /**
     * Sets the maximum value allowed.
     * The value is checked at the server only: the client widget knows only
     * the max of the constraint string. If this constraint was created from a
     * string that has a max, parsing the string on the first validation
     * replaces the value set here.
     *
     * @param max the maximum value, or null for no upper bound
     * @see #getMax
     */
    public void setMax(T max) {
        _max = max;
    }

    /**
     * Parses the number that follows {@code min} or {@code max} in the
     * constraint string.
     *
     * @param value the string representation of a number, trimmed
     * @return the parsed number
     * @throws NumberFormatException if the value is not a number; the caller
     * turns it into a {@link UiException}
     */
    protected abstract T parseValue(String value);

    @Override
    protected int parseConstraint(String constraint) throws UiException {
        int minIndex = constraint.indexOf("min");
        int maxIndex = constraint.indexOf("max");

        try {
            if (minIndex >= 0 && maxIndex >= 0) {
                if (maxIndex > minIndex) {
                    _min = parseValue(constraint.substring(minIndex + 3, maxIndex).trim());
                    _max = parseValue(constraint.substring(maxIndex + 3).trim());
                } else {
                    _min = parseValue(constraint.substring(minIndex + 3).trim());
                    _max = parseValue(constraint.substring(maxIndex + 3, minIndex).trim());
                }
                if (_min.compareTo(_max) > 0)
                    throw new UiException("Constraint error: " + _min + " > " + _max);
                return 0;
            } else if (minIndex >= 0) {
                _min = parseValue(constraint.substring(minIndex + 3).trim());
                return 0;
            } else if (maxIndex >= 0) {
                _max = parseValue(constraint.substring(maxIndex + 3).trim());
                return 0;
            }
        } catch (NumberFormatException e) {
            throw new UiException("Constraint error: " + constraint);
        }
        return super.parseConstraint(constraint);
    }

    /** Validates the value as {@link SimpleConstraint#validate} does, then
     * checks a non-null value against {@link #getMin} and {@link #getMax}
     * (both inclusive).
     *
     * @throws WrongValueException if the value is not acceptable
     */
    public void validate(Component comp, Object value) throws WrongValueException {
        super.validate(comp, value);
        if (value == null) // ZK-5990: null is valid when NO_EMPTY is not set; super.validate already handles NO_EMPTY
            return;
        T typedValue;
        try {
            typedValue = (T) value;
        } catch (ClassCastException e) {
            throw new WrongValueException(comp, "Type mismatch");
        }
        if (_min != null && _min.compareTo(typedValue) > 0)
            throw outOfRangeValue(comp);
        if (_max != null && _max.compareTo(typedValue) < 0)
            throw outOfRangeValue(comp);
    }

    /**
     * Returns the exception to throw when the value is out of the range.
     * It carries the custom error message of this constraint, if any, or
     * else the localized out-of-range message showing the range.
     *
     * @param comp the component being validated
     * @return the exception to throw
     */
    protected WrongValueException outOfRangeValue(Component comp) {
        final String errmsg = getErrorMessage(comp);
        if (errmsg != null)
            return new WrongValueException(comp, errmsg);

        final String s = _min != null ? _max != null ? _min + " ~ " + _max : ">= " + _min : "<= " + _max;
        return new WrongValueException(comp, MZul.OUT_OF_RANGE, s);
    }
}
