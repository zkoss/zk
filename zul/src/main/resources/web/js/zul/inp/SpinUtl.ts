/* SpinUtl.ts

	Purpose:

	Description:

	History:
		Wed Dec 30 14:26:01 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
type SpinWidget = zul.inp.Spinner | zul.inp.Doublespinner | zul.db.Timebox;
type NumberSpinner = zul.inp.Spinner | zul.inp.Doublespinner;

/**
 * The spin-button members of {@link zul.inp.Spinner}, {@link zul.inp.Doublespinner} and {@link zul.db.Timebox},
 * and the `setButtonVisible` of {@link zul.inp.ComboWidget} and {@link zul.db.Datebox} too, which delegate
 * to it; it calls the widget's members through the widget, so an override applies.
 * @internal
 */
export var SpinUtl = {
	isButtonVisible(wgt: SpinWidget): boolean {
		return wgt._buttonVisible;
	},
	/** @returns whether the button was updated: the value changed or `opts.force` is set. */
	setButtonVisible(wgt: SpinWidget | zul.inp.ComboWidget | zul.db.Datebox, buttonVisible: boolean, opts?: Record<string, boolean>): boolean {
		const o = wgt._buttonVisible;
		wgt._buttonVisible = buttonVisible;

		if (o !== buttonVisible || opts?.force) {
			zul.inp.RoundUtl.buttonVisible(wgt, buttonVisible);
			return true;
		}
		return false;
	},
	/** @internal */
	_ondropbtnup(wgt: SpinWidget): void {
		wgt.domUnlisten_(document.body, 'onZMouseup', '_ondropbtnup')
			.domUnlisten_(document.body, 'onTouchCancel', '_ondropbtnup');
		wgt._stopAutoIncProc();
		wgt._currentbtn = undefined;
		wgt._stepUp = undefined;
	},
	shallStepOnRelease_(): boolean {
		return false;
	},
	/** @internal */
	_isUpHalf(btn: HTMLElement, evt: zk.Event): boolean {
		return (evt.pageY - zk(btn).revisedOffset()[1]) < btn.offsetHeight / 2;
	},
	/**
	 * @param btnRequired - whether to look the button up with `$n_`, which throws once the widget is detached, as Spinner does
	 * @internal
	 */
	_stopAutoIncProc(wgt: SpinWidget, btnRequired?: boolean): void {
		if (wgt.timerId)
			clearInterval(wgt.timerId);

		wgt.timerId = undefined;
		jq('.' + wgt.$s('icon'), btnRequired ? wgt.$n_('btn') : wgt.$n('btn')).removeClass(wgt.$s('active'));
	},
	getBtnUpIconClass_(): string {
		return 'z-icon-angle-up';
	},
	getBtnDownIconClass_(): string {
		return 'z-icon-angle-down';
	},
	shallHtmlAutocompleteOff_(wgt: SpinWidget): boolean {
		return !wgt.hasCustomHtmlAutocomplete_();
	},
	/** @internal */
	_btnDown(wgt: NumberSpinner, evt: zk.Event): void {
		if (!wgt._buttonVisible || wgt._disabled) return;

		var btn = wgt.$n_('btn');

		if (!zk.dragging) {
			if (wgt._currentbtn) // just in case
				wgt._ondropbtnup(evt);

			wgt.domListen_(document.body, 'onZMouseup', '_ondropbtnup')
				.domListen_(document.body, 'onTouchCancel', '_ondropbtnup');
			wgt._currentbtn = btn;
		}

		var isOverUpBtn = wgt._isUpHalf(btn, evt);

		if (wgt.shallStepOnRelease_())
			wgt._stepUp = isOverUpBtn; // _btnUp does the work
		else {
			wgt._btnStep(isOverUpBtn);
			if (wgt._currentbtn) // an onChanging listener may have detached, moved or redrawn this widget
				wgt._startAutoIncProc(isOverUpBtn);
		}

		// disable browser's text selection
		evt.stop();
	},
	/** @internal */
	_btnStep(wgt: NumberSpinner, isUp: boolean): void {
		wgt.checkValue();
		wgt._increase(isUp);
	},
	/** @internal */
	_btnUp(wgt: NumberSpinner, evt: zk.Event): void {
		if (!wgt._buttonVisible || wgt._disabled || zk.dragging) return;

		if (wgt.shallStepOnRelease_()) {
			const btn = wgt._currentbtn;
			if (btn && jq.isAncestor(btn, evt.domTarget) && wgt._isUpHalf(btn, evt) === wgt._stepUp)
				wgt._btnStep(!!wgt._stepUp); // _increase fires _onChanging itself
		} else
			wgt._onChanging();
		wgt._stopAutoIncProc();

		var inp = wgt.getInputNode()!;
		inp.focus();
	},
	/** @internal */
	_clearValue(wgt: NumberSpinner): boolean {
		wgt.getInputNode()!.value = wgt._defRawVal = '';
		return true;
	},
	/**
	 * @param btnRequired - as in {@link _stopAutoIncProc}
	 * @internal
	 */
	_startAutoIncProc(wgt: NumberSpinner, isup: boolean, btnRequired?: boolean): void {
		if (wgt.timerId)
			clearInterval(wgt.timerId);

		wgt.timerId = setInterval(function () {wgt._increase(isup);}, 200);
		const subId = 'btn-' + (isup ? 'up' : 'down');
		jq(btnRequired ? wgt.$n_(subId) : wgt.$n(subId)).addClass(wgt.$s('active'));
	}
};
zul.inp.SpinUtl = SpinUtl;
