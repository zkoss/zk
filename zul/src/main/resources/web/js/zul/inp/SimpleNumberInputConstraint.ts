/* SimpleNumberInputConstraint.ts

		Purpose:
				
		Description:
				
		History:
				Thu Apr 17 15:35:22 CST 2025, Created by Jamson Chan

Copyright (C) 2025 Potix Corporation. All Rights Reserved.
*/
/**
 * A simple NumberInput constraint.
 *
 * @remarks
 * It adds `min` and `max` to the constraint string of {@link SimpleConstraint}, such
 * as `no zero, min -5 max 10`. The error message of the bounds is the one after the
 * bounds (`min`, `max`, or both in one item), or the out-of-range message with the
 * range.
 */
@zk.WrapClass('zul.inp.SimpleNumberInputConstraint')
export class SimpleNumberInputConstraint extends zul.inp.SimpleConstraint {
	/** @internal */
	_min?: number;
	/** @internal */
	_max?: number;

	/**
	 * Returns the minimum value.
	 * @returns the minimum, or `undefined` if there is none.
	 */
	getMin(): number | undefined {
		return this._min;
	}

	/**
	 * Sets the minimum value.
	 * @param min - the minimum.
	 * @returns this constraint.
	 * @see {@link getMin}
	 */
	setMin(min: number): this {
		this._min = min;
		return this;
	}

	/**
	 * Returns the maximum value.
	 * @returns the maximum, or `undefined` if there is none.
	 */
	getMax(): number | undefined {
		return this._max;
	}

	/**
	 * Sets the maximum value.
	 * @param max - the maximum.
	 * @returns this constraint.
	 * @see {@link getMax}
	 */
	setMax(max: number): this {
		this._max = max;
		return this;
	}

	/**
	 * Parses `min` and `max`, each followed by a number; the other items are left to
	 * {@link SimpleConstraint.parseConstraint_}.
	 * @param cst - one item of the constraint, trimmed and in lower case.
	 */
	override parseConstraint_(cst: string): void {
		var cstList = cst.replace(/ +/g, ' ').split(/[, ]/),
			len = cstList.length,
			isSpinner,
			arr = this._cstArr;
		if (cstList.$contains('max') && cstList.$contains('min')) {
			arr[arr.length] = 'maxmin';
			isSpinner = true;
		}
		for (var i = 0; i < len + 1; i++) {
			var csti = cstList[i];
			if (csti == 'min' || csti == 'max') {
				if (!isSpinner) {
					arr[arr.length] = csti;
					isSpinner = true;
				}
				this['_' + csti] = +cstList[++i];
			}
		}
		if (isSpinner) {
			return;
		} else
			return super.parseConstraint_(cst);
	}

	/**
	 * Validates a value against the flags, and a number against `min` and `max`.
	 * A bound that is `0` is not checked.
	 * @param wgt - the widget that holds the value.
	 * @param val - the value: a string, a number or a number-like such as `zk.Long`.
	 * @returns the error message, or `undefined` if the value is valid.
	 */
	override validate(wgt: zk.Widget, val: unknown): zul.inp.SimpleConstraintErrorMessages | string | undefined {
		const result = super.validate(wgt, val),
			isNumber = typeof val === 'number',
			isZkNumber = val instanceof zk.BigDecimal || val instanceof zk.Long;
		if (isNumber || isZkNumber) {
			const realVal = isZkNumber ? val.$toNumber() : val,
				maxErr = this._max && realVal > this._max,
				minErr = this._min && realVal < this._min;
			if (maxErr || minErr) {
				var maxminErrMsg = this._errmsg.maxmin,
					errmsg = maxminErrMsg ? maxminErrMsg : (maxErr ? this._errmsg.max : this._errmsg.min),
					msg: string | undefined = errmsg ? errmsg : msgzul.OUT_OF_RANGE + ': ' + (this._min != null ? this._max != null ?
						this._min + ' - ' + this._max : '>= ' + this._min : '<= ' + this._max);
			}
		}
		return msg || result;
	}
}