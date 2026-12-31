/* Doublespinner.ts

	Purpose:

	Description:

	History:
		Mon Dec 20 10:17:24     2010, Created by jumperchen

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _digitsAfterDecimal(v, DECIMAL?: string): number {
	var vs = '' + v,
		i = vs.indexOf(DECIMAL!);
	return i < 0 ? 0 : vs.length - i - 1;
}
function _shiftedSum(v1: number, v2: number, exp: number, asc: boolean): number {
	var mul;
	if (exp) {
		mul = Math.pow(10, exp);
		v1 *= mul;
		v2 *= mul;
		v1 = Math.round(v1);
		v2 = Math.round(v2);
	}
	var res = asc ? v1 + v2 : v1 - v2;
	if (exp)
		res /= mul;
	return res;
}
function _updateFixedDigits(wgt: Doublespinner, val?: number): void {
	var decimal = wgt._localizedSymbols ? wgt._localizedSymbols.DECIMAL : zk.DECIMAL,
			stepd = _digitsAfterDecimal(wgt._step, decimal),
			vald = _digitsAfterDecimal(val || wgt._value, decimal);
	wgt._fixedDigits = Math.max(stepd, vald);
}

/**
 * An edit box for holding a constrained double.
 *
 * @remarks
 * The user can step the value by the Up and Down keys, and by pressing the buttons
 * (which keep stepping while pressed, unless the za11y module is loaded). A value
 * that would go beyond the constraint's `min` or `max` is not applied. The number of
 * decimal digits is kept as that of the step or the value, whichever has more, so
 * `0.1 + 0.2` shows `0.3`.
 *
 * @defaultValue {@link getZclass}: z-doublespinner.
 * @since 5.0.6
 */
@zk.WrapClass('zul.inp.Doublespinner')
export class Doublespinner extends zul.inp.NumberInputWidget<number> {
	/** @internal */
	_step = 1;
	/** @internal */
	_buttonVisible = true;
	/** The id of the interval that keeps stepping while a button is pressed, if any. */
	timerId?: number;
	/** @internal */
	_currentbtn?: HTMLElement;
	/** @internal which half of the spin button was pressed; used only when {@link shallStepOnRelease_} */
	_stepUp?: boolean;
	/** @internal */
	_fixedDigits?: number;

	/**
	 * Returns the step of the double spinner: how much one step by a button or a key
	 * adds to, or subtracts from, the value.
	 * @returns the step.
	 * @defaultValue `1`
	 */
	getStep(): number {
		return this._step;
	}

	/**
	 * Sets the step of the double spinner.
	 * @param step - the step.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getStep}
	 */
	setStep(step: number, opts?: Record<string, boolean>): this {
		const o = this._step;
		this._step = step;

		if (o !== step || opts?.force) {
			_updateFixedDigits(this);
		}

		return this;
	}

	/**
	 * Returns whether the button (on the right of the textbox) is visible.
	 * @returns `true` if the button is shown.
	 * @defaultValue `true`.
	 */
	isButtonVisible(): boolean {
		return zul.inp.SpinUtl.isButtonVisible(this);
	}

	/**
	 * Sets whether the button (on the right of the textbox) is visible.
	 * @param buttonVisible - whether to show the button.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link isButtonVisible}
	 */
	setButtonVisible(buttonVisible: boolean, opts?: Record<string, boolean>): this {
		zul.inp.SpinUtl.setButtonVisible(this, buttonVisible, opts);
		return this;
	}

	/**
	 * Returns the value in double.
	 * @returns the value, or `undefined` if there is none (unlike the server side,
	 * which returns zero).
	 */
	doubleValue(): number | undefined {
		return super.getValue();
	}

	/**
	 * Sets the constraint. A string that does not start with `[` is parsed as a
	 * {@link SimpleDoubleSpinnerConstraint}, and its `min` and `max` bound the stepping.
	 * @param constraint - the constraint, such as `no negative, min 0 max 10`.
	 * @returns this widget.
	 */
	override setConstraint(constraint: string): this {
		if (typeof constraint == 'string' && !constraint.startsWith('[')/*by server*/) {
			var simpleDoubleSpinnerConstraint = new zul.inp.SimpleDoubleSpinnerConstraint(constraint);
			this._min = simpleDoubleSpinnerConstraint._min;
			this._max = simpleDoubleSpinnerConstraint._max;
			super.setConstraint(simpleDoubleSpinnerConstraint);
		} else
			super.setConstraint(constraint);
		return this;
	}

	/**
	 * Coerces the text into a `number`, as {@link Doublebox} does, and keeps the number
	 * of the decimal digits for stepping.
	 * @param value - the text.
	 * @returns `undefined` for an empty text; an error for a text that is not a
	 * number or is too long to keep its digits; otherwise the number.
	 */
	override coerceFromString_(value: string | undefined): zul.inp.CoerceFromStringResult | number | undefined {
		// B50-3322816
		if (!value) return undefined;

		var parsed = this.parseDouble_(value);
		if ('error' in parsed) return parsed;
		var val = parsed.val;

		if (parsed.divscale) val = val / Math.pow(10, parsed.divscale);

		// B50-3322795
		_updateFixedDigits(this, val);
		return val;
	}

	/**
	 * Coerces the value into text. A whole number is shown with the same number of
	 * decimal digits as the step has, and at least one (step 1: 3 gives `3.0`).
	 * If a format is set, the format is used.
	 * @param value - the value.
	 * @returns the text, formatted if a format is specified.
	 */
	override coerceToString_(value?: number | string): string {//copy from intbox
		var fmt = this._format,
			DECIMAL = this._localizedSymbols ? this._localizedSymbols.DECIMAL : zk.DECIMAL;

		// ZK-2084: fix display for different step
		if (typeof value === 'number' && value % 1 == 0) {
			var precision = 1,
				decimal: string;
			if (this._step && (decimal = (this._step + '').split('.')[1])) {
				precision = decimal.length;
			}
			value = parseFloat(value as unknown as string).toFixed(precision);
		}

		return value == null ? '' : fmt ?
			zk.fmt.Number.format(fmt, parseFloat(value as string) as unknown as string, this._rounding!, this._localizedSymbols) :
				DECIMAL == '.' ? ('' + value) : ('' + value).replace('.', DECIMAL!);
	}

	onHide = undefined; // FIXME: requires further observation
	validate = undefined; // FIXME: requires further observation

	override doKeyDown_(evt: zk.Event): void {
		var inp = this.getInputNode()!;
		if (inp.disabled || inp.readOnly)
			return;

		switch (evt.keyCode) {
		case 38://up
			this.checkValue();
			this._increase(true);
			evt.stop();
			return;
		case 40://down
			this.checkValue();
			this._increase(false);
			evt.stop();
			return;
		}
		super.doKeyDown_(evt);
	}

	/** @internal */
	_ondropbtnup(evt: zk.Event): void {
		zul.inp.SpinUtl._ondropbtnup(this);
	}

	/** @internal */
	_btnDown(evt: zk.Event): void {
		zul.inp.SpinUtl._btnDown(this, evt);
	}

	/**
	 * Whether the spin buttons step on the up-event instead of the down-event, without
	 * auto-repeat, so that pressing an arrow and releasing elsewhere leaves the value
	 * untouched (WCAG 2.5.2 Pointer Cancellation, Level A).
	 *
	 * @returns `false`; the za11y module overrides this to `true`.
	 * @protected
	 */
	shallStepOnRelease_(): boolean {
		return zul.inp.SpinUtl.shallStepOnRelease_();
	}

	/**
	 * Performs one step of the spin button. Kept separate from {@link _btnDown} so it
	 * can also be invoked from {@link _btnUp} when {@link shallStepOnRelease_} returns
	 * true.
	 *
	 * @internal
	 */
	_btnStep(isUp: boolean): void {
		zul.inp.SpinUtl._btnStep(this, isUp);
	}

	/** @internal */
	_isUpHalf(btn: HTMLElement, evt: zk.Event): boolean {
		return zul.inp.SpinUtl._isUpHalf(btn, evt);
	}

	/**
	 * Fills the input with a start value if it is empty: `0` if it is within the
	 * constraint's `min` and `max`, otherwise `min` (or `max` if only `max` is set).
	 * It does nothing if the input has a text.
	 */
	checkValue(): void {
		var inp = this.getInputNode()!,
			min = this._min,
			max = this._max;

		if (!inp.value) {
			if (min && max)
				inp.value = String((min <= 0 && 0 <= max) ? 0 : min);
			else if (min)
				inp.value = String(min <= 0 ? 0 : min);
			else if (max)
				inp.value = String(0 <= max ? 0 : max);
			else
				inp.value = String(0);
		}
	}

	/** @internal */
	_btnUp(evt: zk.Event): void {
		zul.inp.SpinUtl._btnUp(this, evt);
	}

	/** @internal */
	_increase(asc: boolean): void {
		var inp = this.getInputNode()!,
			value = this.coerceFromString_(inp.value);

		if (value && (value as zul.inp.CoerceFromStringResult).error)
			return;

		var	shiftLen = Math.max(_digitsAfterDecimal(value), this._fixedDigits!),
			result = _shiftedSum(value as number, this._step, shiftLen, asc); // B50-3301517

		if (result > Math.pow(2, 63) - 1)	result = Math.pow(2, 63) - 1;
		else if (result < -Math.pow(2, 63)) result = -Math.pow(2, 63);

		//over bound shall restore value
		if (this._max != null && result > this._max) result = value as number;
		else if (this._min != null && result < this._min) result = value as number;

		inp.value = this.coerceToString_(result);

		this._onChanging();

	}

	/** @internal */
	_clearValue(): boolean {
		return zul.inp.SpinUtl._clearValue(this);
	}

	/** @internal */
	_startAutoIncProc(isup: boolean): void {
		zul.inp.SpinUtl._startAutoIncProc(this, isup);
	}

	/** @internal */
	_stopAutoIncProc(): void {
		zul.inp.SpinUtl._stopAutoIncProc(this);
	}

	override doFocus_(evt: zk.Event): void {
		super.doFocus_(evt);

		zul.inp.RoundUtl.doFocus_(this);
	}

	override doBlur_(evt: zk.Event): void {
		super.doBlur_(evt);
		zul.inp.RoundUtl.doBlur_(this);
	}

	override afterKeyDown_(evt: zk.Event, simulated?: boolean): boolean {
		this._toggleInplaceOnKey(evt, simulated, true);
		return super.afterKeyDown_(evt, simulated);
	}

	override getAllowedKeys_(): string {
		var symbols = this._localizedSymbols;
		return super.getAllowedKeys_()
			+ (symbols ? symbols : zk).DECIMAL + 'e';
		//supports scientific expression such as 1e2
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);

		var btn: HTMLElement | undefined;
		if (btn = this.$n('btn'))
			this.domListen_(btn, 'onZMouseDown', '_btnDown')
				.domListen_(btn, 'onZMouseUp', '_btnUp');

		zWatch.listen({onSize: this});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (this.timerId) {
			clearInterval(this.timerId);
			this.timerId = undefined;
		}
		// a spin button is still pressed: its release must not reach a widget without DOM
		if (this._currentbtn) {
			this.domUnlisten_(document.body, 'onZMouseup', '_ondropbtnup')
				.domUnlisten_(document.body, 'onTouchCancel', '_ondropbtnup');
			this._currentbtn = undefined;
			this._stepUp = undefined;
		}
		zWatch.unlisten({onSize: this});
		var btn = this.$n('btn');
		if (btn)
			this.domUnlisten_(btn, 'onZMouseDown', '_btnDown')
				.domUnlisten_(btn, 'onZMouseUp', '_btnUp');

		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Returns the CSS class of the icon of the up button.
	 * @returns the icon class.
	 * @defaultValue `'z-icon-angle-up'`
	 * @protected
	 */
	getBtnUpIconClass_(): string {
		return zul.inp.SpinUtl.getBtnUpIconClass_();
	}

	/**
	 * Returns the CSS class of the icon of the down button.
	 * @returns the icon class.
	 * @defaultValue `'z-icon-angle-down'`
	 * @protected
	 */
	getBtnDownIconClass_(): string {
		return zul.inp.SpinUtl.getBtnDownIconClass_();
	}

	override shallHtmlAutocompleteOff_(): boolean {
		return zul.inp.SpinUtl.shallHtmlAutocompleteOff_(this);
	}
}