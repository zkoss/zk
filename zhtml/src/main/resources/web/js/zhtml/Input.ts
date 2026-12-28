/* Input.ts

	Purpose:
		
	Description:
		
	History:
		Fri Aug 21 15:06:06 CST 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
/**
 * The widget of the HTML `input` tag, `org.zkoss.zhtml.Input`; the widget class
 * `zhtml.Input` is also used by `Select` and `Textarea`.
 *
 * It fires `onChange` when the value of the DOM element differs from the last known
 * one. For an `INPUT` element, a click on an enabled checkbox or radio fires `onCheck`
 * when its checked state differs from the last known one (see {@link doClick_}).
 */
@zk.WrapClass('zhtml.Input')
export class Input extends zhtml.Widget {
	value?: string;
	start?: number;

	/** @internal */
	_doChange(evt: zk.Event): void {
		var n = this.$n();
		if (n) {
			var val = n.value;
			if (val != this._defValue) {
				this._defValue = val;
				this.fire('onChange', this._onChangeData(val));
			}
		}
	}

	/** @internal */
	_onChangeData(val: string, selbak?: boolean): {value: string; start: number; marshal(): [string?, boolean?, number?]} {
		return {value: val,
			start: zk(this.$n()).getSelectionRange()[0],
			marshal: this._onChangeMarshal};
	}

	/** @internal */
	_onChangeMarshal(): [string?, boolean?, number?] {
		return [this.value, false, this.start];
	}

	/**
	 * Listens to the DOM `change` event and remembers the current value to compare
	 * with if the server listens to `onChange`, and remembers the checked state if it
	 * listens to `onCheck` (deferrable listeners included in both).
	 *
	 * `onCheck` is fired from {@link doClick_}, whether or not this method registered
	 * it; the `domListen_` call for `onCheck` binds a DOM event named `check`, which
	 * the browser does not fire.
	 * @param desktop - the desktop the widget belongs to
	 * @param skipper - the skipper passed to the super method
	 * @param after - the functions to invoke after binding, passed to the super method
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var n: HTMLInputElement | undefined;

		if (this.isListen('onChange', {any: true}) && (n = this.$n())) {
			this._defValue = n.value;
			this.domListen_(n, 'onChange');
		}
		if (this.isListen('onCheck', {any: true}) && (n = this.$n())) {
			this._defChecked = n.checked;
			this.domListen_(n, 'onCheck');
		}
	}

	/**
	 * Stops listening to `onChange` and `onCheck` if they were started, and then
	 * unbinds the widget.
	 * @param skipper - the skipper passed to the super method
	 * @param after - the functions to invoke after unbinding, passed to the super method
	 * @param keepRod - passed to the super method
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (this._defValue !== undefined)
			this.domUnlisten_(this.$n_(), 'onChange');
		if (this._defChecked !== undefined)
			this.domUnlisten_(this.$n_(), 'onCheck');
		super.unbind_(skipper, after, keepRod);
	}
}