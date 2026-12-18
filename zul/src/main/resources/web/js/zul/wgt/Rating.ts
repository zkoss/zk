/* Rating.ts

	Purpose:

	Description:

	History:
		Thu Jul 12 10:24:21 CST 2018, Created by wenninghsu

Copyright (C) 2018 Potix Corporation. All Rights Reserved.
*/

/**
 * An icon based rating component: a row (or column) of icons, of which the first
 * `rating` ones are highlighted. A click on an icon sends `onChange` with the new
 * `rating`, unless the widget is disabled or readonly; clicking the current rating
 * again resets it to 0 if the rating is cancelable (the default). The number of
 * icons defaults to 5 and the orientation to horizontal.
 *
 * @author wenninghsu
 * @since 8.6.0
 */
@zk.WrapClass('zul.wgt.Rating')
export class Rating extends zul.Widget {
	/** @internal */
	_orient = 'horizontal';
	/** @internal */
	_rating = 0;
	/** @internal */
	_cancelable = true;
	/** @internal */
	_max = 5;
	/** @internal */
	_disabled = false;
	/** @internal */
	_iconSclass = 'z-icon-star';
	/** @internal */
	_readonly?: boolean;

	/**
	 * Sets the style class of the icons. The widget is rerendered.
	 * @param iconSclass - the style class of the icon
	 * @param opts - set `force` to `true` to rerender even if the value is unchanged
	 * @returns this widget
	 * @see getIconSclass
	 */
	setIconSclass(iconSclass: string, opts?: Record<string, boolean>): this {
		const o = this._iconSclass;
		this._iconSclass = iconSclass;

		if (o !== iconSclass || opts?.force) {
			if (this.desktop) {
				this.rerender();
			}
		}

		return this;
	}

	/**
	 * Returns the style class of the icons.
	 * @returns the style class of the icon
	 * @defaultValue `"z-icon-star"`.
	 */
	getIconSclass(): string {
		return this._iconSclass;
	}

	/**
	 * Sets the rating, i.e., how many icons are highlighted.
	 * @param rating - the rating; 0 highlights none
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see getRating
	 */
	setRating(rating: number, opts?: Record<string, boolean>): this {
		const o = this._rating;
		this._rating = rating;

		if (o !== rating || opts?.force) {
			if (this.desktop) {
				this._toggleClass('selected', rating);
			}
		}

		return this;
	}

	/**
	 * Returns the rating.
	 * @returns the rating
	 * @defaultValue `0`.
	 */
	getRating(): number {
		return this._rating;
	}

	/**
	 * Sets whether this widget is disabled. A disabled rating ignores the clicks.
	 * @param disabled - whether this widget is disabled
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isDisabled
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;

		if (o !== disabled || opts?.force) {
			if (this.desktop) {
				jq(this).children().toggleClass(this.$s('disabled'), disabled);
			}
		}

		return this;
	}

	/**
	 * Returns whether this widget is disabled.
	 * @returns whether this widget is disabled
	 * @defaultValue `false`.
	 */
	isDisabled(): boolean {
		return this._disabled;
	}

	/**
	 * Sets whether this widget is readonly. A readonly rating shows its value but
	 * ignores the clicks.
	 * @param readonly - whether this widget is readonly
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isReadonly
	 */
	setReadonly(readonly: boolean, opts?: Record<string, boolean>): this {
		const o = this._readonly;
		this._readonly = readonly;

		if (o !== readonly || opts?.force) {
			if (this.desktop) {
				jq(this).children().toggleClass(this.$s('readonly'), readonly);
			}
		}

		return this;
	}

	/**
	 * Returns whether this widget is readonly.
	 * @returns whether this widget is readonly
	 * @defaultValue `false`.
	 */
	isReadonly(): boolean {
		return !!this._readonly;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var wgt = this,
			isVertical = 'vertical' == wgt._orient;
		jq(wgt).children().each(function (i) {
			jq(this).data('rate', isVertical ? wgt._max - i : i + 1);
			wgt.domListen_(this, 'onMouseOver', '_doMouseOver').domListen_(this, 'onMouseOut', '_doMouseOut');
		});
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		var wgt = this;
		jq(wgt).children().each(function () {
			wgt.domUnlisten_(this, 'onMouseOver', '_doMouseOver').domUnlisten_(this, 'onMouseOut', '_doMouseOut');
		});
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Adds the style class of the orientation.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var scHTML = super.domClass_(no);
		if (!no || !no.zclass) {
			scHTML += ' ' + this.$s(zUtl.encodeXML(this._orient));
		}
		return scHTML;
	}

	/**
	 * Changes the rating to the clicked icon, unless disabled or readonly.
	 * @protected
	 */
	override doSelect_(evt: zk.Event): void {
		if (this._disabled || this._readonly)
			return;
		this._changeRating(evt);
	}

	/** @internal */
	_changeRating(evt: zk.Event): void {
		var rating = jq(evt.domTarget).data('rate') as number,
			isCanceling = this._cancelable && this._rating == rating;
		jq(this).children().removeClass(this.$s('hover'));
		this.setRating(isCanceling ? 0 : rating);
		this.fire('onChange', {rating: this._rating});
	}

	/** @internal */
	_doMouseOver(evt: zk.Event): void {
		if (this._disabled || this._readonly)
			return;
		this._toggleClass('hover', jq(evt.domTarget).data('rate') as number);
	}

	/** @internal */
	_doMouseOut(evt: zk.Event): void {
		if (this._disabled || this._readonly)
			return;
		jq(this).children().removeClass(this.$s('hover'));
	}

	/** @internal */
	_toggleClass(name: string, rate: number): void {
		const wgt = this;
		jq(wgt).children().each(function () {
			var jqCh = jq(this);
			jqCh.toggleClass(wgt.$s(name), jqCh.data('rate') <= rate);
		});
	}
}