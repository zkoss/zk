/* Spinner.ts

	Purpose:

	Description:

	History:
		Thu May 27 10:17:24     2009, Created by kindalu

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An edit box for holding a constrained integer.
 *
 * @remarks
 * The user can step the value by the Up and Down keys, and by pressing the buttons
 * (which keep stepping while pressed, unless the za11y module is loaded). A value
 * that would go beyond the constraint's `min` or `max` is not applied. The value is
 * a 32-bit `number`.
 *
 * @defaultValue {@link getZclass}: z-spinner.
 */
@zk.WrapClass('zul.inp.Spinner')
export class Spinner extends zul.inp.NumberInputWidget<number> {
	/** @internal */
	_step = 1;
	/** @internal */
	_buttonVisible = true;
	/** @internal */
	_currentbtn?: HTMLElement;
	/** @internal */
	_noPreviousValue?: boolean;
	/** @internal which half of the spin button was pressed; used only when {@link shallStepOnRelease_} */
	_stepUp?: boolean;
	/** The id of the interval that keeps stepping while a button is pressed, if any. */
	timerId?: number;

	/**
	 * Returns the step of the spinner: how much one step by a button or a key adds
	 * to, or subtracts from, the value.
	 * @returns the step.
	 * @defaultValue `1`
	 */
	getStep(): number | undefined {
		return this._step;
	}

	/**
	 * Sets the step of the spinner.
	 * @param step - the step.
	 * @param opts - not used.
	 * @returns this widget.
	 * @see {@link getStep}
	 */
	setStep(step: number, opts?: Record<string, boolean>): this {
		this._step = step;
		return this;
	}

	/**
	 * Returns whether the button (on the right of the textbox) is visible.
	 * @returns `true` if the button is shown.
	 * @defaultValue `true`.
	 */
	isButtonVisible(): boolean {
		return this._buttonVisible;
	}

	/**
	 * Sets whether the button (on the right of the textbox) is visible.
	 * @param buttonVisible - whether to show the button.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link isButtonVisible}
	 */
	setButtonVisible(buttonVisible: boolean, opts?: Record<string, boolean>): this {
		const o = this._buttonVisible;
		this._buttonVisible = buttonVisible;

		if (o !== buttonVisible || opts?.force) {
			zul.inp.RoundUtl.buttonVisible(this, buttonVisible);
		}

		return this;
	}

	/**
	 * Returns whether the widget is in the rounded mold.
	 * @returns always `true`.
	 */
	override inRoundedMold(): boolean {
		return true;
	}

	/**
	 * Returns the value in int.
	 * @returns the value, or `undefined` if there is none (unlike the server side,
	 * which returns zero).
	 */
	intValue(): number | undefined {
		return super.getValue();
	}

	/**
	 * Sets the constraint. A string that does not start with `[` is parsed as a
	 * {@link SimpleSpinnerConstraint}, and its `min` and `max` bound the stepping.
	 * @param constraint - the constraint, such as `no negative, min 0 max 10`.
	 * @returns this widget.
	 */
	override setConstraint(constraint: string): this {
		if (typeof constraint == 'string' && !constraint.startsWith('[')/*by server*/) {
			var spinnerConstraint = new zul.inp.SimpleSpinnerConstraint(constraint);
			this._min = spinnerConstraint._min;
			this._max = spinnerConstraint._max;
			super.setConstraint(spinnerConstraint);
		} else
			super.setConstraint(constraint);
		return this;
	}

	/**
	 * Coerces the text into an integer.
	 * @param value - the text.
	 * @returns `undefined` for an empty text; an error for a text that is not an
	 * integer or is out of the range of 32 bits; otherwise the number.
	 */
	override coerceFromString_(value: string | undefined): zul.inp.CoerceFromStringResult | number | undefined {//copy from intbox
		if (!value) return undefined;

		var info = zk.fmt.Number.unformat(this._format!, value, false, this._localizedSymbols),
			val = parseInt(info.raw, 10),
			sval;
		// a long text with a fraction is not an integer: only digits go through zk.BigDecimal
		if (info.raw.length < 17 || !/^-?\d+$/.test(info.raw))
			sval = val.toString();
		else
			sval = new zk.BigDecimal(info.raw).$toString(); // Parse raw input by big decimal to avoid scientific notation

		// B65-ZK-1907: Should compare raw input string instead of parsed number(may contain scientific notation)
		if (isNaN(val) || (info.raw != sval && info.raw != '-' + sval))
			return {error: zk.fmt.Text.format(msgzul.INTEGER_REQUIRED, value)};
		if (val > 2147483647 || val < -2147483648)
			return {error: zk.fmt.Text.format(msgzul.OUT_OF_RANGE + '(−2147483648 - 2147483647)')};

		if (info.divscale) val = Math.round(val / Math.pow(10, info.divscale));
		return val;
	}

	override coerceToString_(value: unknown): string {//copy from intbox
		var fmt = this._format;
		return fmt ? zk.fmt.Number.format(fmt, value as string, this._rounding!, this._localizedSymbols)
				: value != null ? '' + String(value) : '';
	}

	onHide = undefined;
	validate = undefined;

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
		this.domUnlisten_(document.body, 'onZMouseup', '_ondropbtnup')
			.domUnlisten_(document.body, 'onTouchCancel', '_ondropbtnup');
		this._stopAutoIncProc();
		this._currentbtn = undefined;
		this._stepUp = undefined;
	}

	/** @internal */
	_btnDown(evt: zk.Event): void {
		if (!this._buttonVisible || this._disabled) return;

		var btn = this.$n_('btn');

		if (!zk.dragging) {
			if (this._currentbtn) // just in case
				this._ondropbtnup(evt);

			this.domListen_(document.body, 'onZMouseup', '_ondropbtnup')
				.domListen_(document.body, 'onTouchCancel', '_ondropbtnup');
			this._currentbtn = btn;
		}

		var isOverUpBtn = this._isUpHalf(btn, evt);

		if (this.shallStepOnRelease_())
			this._stepUp = isOverUpBtn; // _btnUp does the work
		else {
			this._btnStep(isOverUpBtn);
			if (this._currentbtn) // an onChanging listener may have detached, moved or redrawn this widget
				this._startAutoIncProc(isOverUpBtn);
		}

		// disable browser's text selection
		evt.stop();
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
		return false;
	}

	/**
	 * Performs one step of the spin button. Kept separate from {@link _btnDown} so it
	 * can also be invoked from {@link _btnUp} when {@link shallStepOnRelease_} returns
	 * true.
	 *
	 * @internal
	 */
	_btnStep(isUp: boolean): void {
		this.checkValue();
		this._increase(isUp);
	}

	/** @internal */
	_isUpHalf(btn: HTMLElement, evt: zk.Event): boolean {
		return (evt.pageY - zk(btn).revisedOffset()[1]) < btn.offsetHeight / 2;
	}

	/**
	 * Fills the input with a start value if it is empty: `0` if it is within the
	 * constraint's `min` and `max`, otherwise `min` (or `max` if only `max` is set).
	 * It does nothing else if the input has a text. It also records whether the input
	 * was empty (`_noPreviousValue`), which the next step uses.
	 */
	checkValue(): void {
		var inp = this.getInputNode()!,
			min = this._min,
			max = this._max;
		this._noPreviousValue = inp.value == '';

		if (!inp.value) {
			if (min && max)
				inp.value = ((min <= 0 && 0 <= max) ? 0 : min) as unknown as string;
			else if (min)
				inp.value = (min <= 0 ? 0 : min) as unknown as string;
			else if (max)
				inp.value = (0 <= max ? 0 : max) as unknown as string;
			else
				inp.value = (0) as unknown as string;
		}
	}

	/** @internal */
	_btnUp(evt: zk.Event): void {
		if (!this._buttonVisible || this._disabled || zk.dragging) return;

		if (this.shallStepOnRelease_()) {
			const btn = this._currentbtn;
			if (btn && jq.isAncestor(btn, evt.domTarget) && this._isUpHalf(btn, evt) === this._stepUp)
				this._btnStep(!!this._stepUp); // _increase fires _onChanging itself
		} else
			this._onChanging();
		this._stopAutoIncProc();

		var inp = this.getInputNode()!;
		inp.focus();
	}

	/** @internal */
	_increase(is_add: boolean): void {
		var inp = this.getInputNode()!,
			value = this.coerceFromString_(inp.value), //ZK-1851 convert input value using pattern
			result;

		if (value && (value as zul.inp.CoerceFromStringResult).error)
			return;

		if (this._noPreviousValue && (this._min! > 0 || this._max! < 0)) {
			result = value;
			this._noPreviousValue = false;
		} else {
			result = is_add ? ((value as number) + this._step) : ((value as number) - this._step);
		}

		if (result > Math.pow(2, 31) - 1)
			result = Math.pow(2, 31) - 1;
		else if (result < -Math.pow(2, 31))
			result = -Math.pow(2, 31);

		//over bound shall restore value
		if (this._max != null && result > this._max) result = value;
		else if (this._min != null && result < this._min) result = value;

		inp.value = this.coerceToString_(result); //ZK-1851 convert result using pattern

		this._onChanging();

	}

	/** @internal */
	_clearValue(): boolean {
		this.getInputNode()!.value = this._defRawVal = '';
		return true;
	}

	/** @internal */
	_startAutoIncProc(isup: boolean): void {
		var widget = this;
		if (this.timerId)
			clearInterval(this.timerId);

		this.timerId = setInterval(function () {widget._increase(isup);}, 200);
		jq(this.$n_('btn-' + (isup ? 'up' : 'down'))).addClass(this.$s('active'));
	}

	/** @internal */
	_stopAutoIncProc(): void {
		if (this.timerId)
			clearInterval(this.timerId);

		this.timerId = undefined;
		jq('.' + this.$s('icon'), this.$n_('btn')).removeClass(this.$s('active'));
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
		if (!simulated && this._inplace)
			jq(this.$n_()).toggleClass(this.getInplaceCSS(), evt.keyCode == 13);

		return super.afterKeyDown_(evt, simulated);
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {//after compose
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
		return 'z-icon-angle-up';
	}

	/**
	 * Returns the CSS class of the icon of the down button.
	 * @returns the icon class.
	 * @defaultValue `'z-icon-angle-down'`
	 * @protected
	 */
	getBtnDownIconClass_(): string {
		return 'z-icon-angle-down';
	}

	override shallHtmlAutocompleteOff_(): boolean {
		return !this.hasCustomHtmlAutocomplete_();
	}
}