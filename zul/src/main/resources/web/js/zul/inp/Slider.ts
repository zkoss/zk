/* Slider.ts

	Purpose:

	Description:

	History:
		Thu May 22 11:17:24     2009, Created by kindalu

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/** The position of the thumb of a slider, as CSS lengths. */
export interface SliderPosition {
	/** The offset from the top, of a vertical slider. */
	top?: string;
	/** The offset from the left, of a horizontal slider. */
	left?: string;
}

/**
 * A slider.
 *
 * @remarks
 * The user drags the thumb, or clicks the track. The widget sends `onScrolling`
 * while the thumb is dragged and `onScroll` when the drag ends or the track
 * is clicked; the data is the position (an integer), or `{decimal: position}`
 * for a decimal slider. Nothing of that applies to the `knob` mold.
 *
 * @defaultValue {@link getZclass}: z-slider.
 */
@zk.WrapClass('zul.inp.Slider')
export class Slider extends zul.Widget {
	/** @internal */
	_orient = 'horizontal';
	/** @internal */
	_curpos = 0;
	/** @internal */
	_minpos = 0;
	/** @internal */
	_maxpos = 100;
	/** @internal */
	_slidingtext = '{0}';
	/** @internal */
	_pageIncrement = -1;
	/** @internal */
	_step = -1;
	/** @internal */
	_mode = 'integer';
	/** @internal */
	_name?: string;
	/** The hidden input that carries the position to a form, if there is a name. */
	efield?: HTMLInputElement;
	/** The tip that shows the sliding text while the thumb is dragged, if any. */
	slidetip?: HTMLElement;
	/** The thumb that the mouse is pressed on, until the mouse is released. */
	static down_btn?: HTMLElement;
	/** The position that the sliding text last showed, while the thumb is dragged. */
	slidepos?: number;

	/**
	 * Returns the orient.
	 * @returns either `"horizontal"` or `"vertical"`.
	 * @defaultValue `"horizontal"`.
	 */
	getOrient(): string {
		return this._orient;
	}

	/**
	 * Sets the orient. It re-renders the widget.
	 * @param orient - either "horizontal" or "vertical".
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getOrient}
	 */
	setOrient(orient: string, opts?: Record<string, boolean>): this {
		const o = this._orient;
		this._orient = orient;

		if (o !== orient || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the current position of the slider.
	 * @returns the current position; it normally lies between {@link getMinpos} and
	 * {@link getMaxpos}, but {@link setCurpos} does not clamp it.
	 * @defaultValue `0`.
	 */
	getCurpos(): number {
		return this._curpos;
	}

	/**
	 * Sets the current position of the slider, and moves the thumb. The value is kept
	 * as is, even if out of range (the server clamps only the initial position), but
	 * the thumb stays on the track.
	 * @param curpos - the position.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getCurpos}
	 */
	setCurpos(curpos: number, opts?: Record<string, boolean>): this {
		const o = this._curpos;
		this._curpos = curpos;

		if (o !== curpos || opts?.force) {
			if (this.desktop) {
				this._fixPos();
			}
		}

		return this;
	}

	/**
	 * Returns the minimum position of the slider.
	 * @returns the minimum position.
	 * @defaultValue `0`.
	 * @since 7.0.1
	 */
	getMinpos(): number {
		return this._minpos;
	}

	/**
	 * Sets the minimum position of the slider. The current position is raised to it
	 * if it is smaller.
	 * @param minpos - the minimum position.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getMinpos}
	 * @since 7.0.1
	 */
	setMinpos(minpos: number, opts?: Record<string, boolean>): this {
		const o = this._minpos;
		this._minpos = minpos;

		if (o !== minpos || opts?.force) {
			if (this._curpos < minpos) {
				this._curpos = minpos;
			}
			this._fixStep();
			if (this.desktop)
				this._fixPos();
		}

		return this;
	}

	/**
	 * Returns the maximum position of the slider.
	 * @returns the maximum position.
	 * @defaultValue `100`.
	 * @since 7.0.1
	 */
	getMaxpos(): number {
		return this._maxpos;
	}

	/**
	 * Sets the maximum position of the slider. The current position is lowered to it
	 * if it is larger.
	 * @param maxpos - the maximum position.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getMaxpos}
	 * @since 7.0.1
	 */
	setMaxpos(maxpos: number, opts?: Record<string, boolean>): this {
		const o = this._maxpos;
		this._maxpos = maxpos;

		if (o !== maxpos || opts?.force) {
			if (this._curpos > maxpos) {
				this._curpos = maxpos;
			}
			this._fixStep();
			if (this.desktop)
				this._fixPos();
		}

		return this;
	}

	/**
	 * Returns the sliding text, which is shown in a tip while the thumb is dragged.
	 * @returns the sliding text, where `{0}` stands for the position.
	 * @defaultValue `"{0}"`
	 */
	getSlidingtext(): string | undefined {
		return this._slidingtext;
	}

	/**
	 * Sets the sliding text.
	 * The syntax `"{0}"` will be replaced with the position at client side. The text
	 * is sanitized as HTML before it is shown.
	 * @param slidingtext - the sliding text.
	 * @returns this widget.
	 * @see {@link getSlidingtext}
	 */
	setSlidingtext(slidingtext: string): this {
		this._slidingtext = slidingtext;
		return this;
	}

	/**
	 * Sets the amount that the value of {@link getCurpos}
	 * changes by when the tray of the scroll bar is clicked.
	 * @param pageIncrement - the page increment. If negative, and the step is not
	 * positive, the slider scrolls to the position that the user clicks.
	 * @returns this widget.
	 * @see {@link getPageIncrement}
	 */
	setPageIncrement(pageIncrement: number): this {
		this._pageIncrement = pageIncrement;
		return this;
	}

	/**
	 * Returns the amount that the value of {@link getCurpos}
	 * changes by when the tray of the scroll bar is clicked.
	 * @returns the page increment.
	 * @defaultValue `-1` (means it will scroll to the position the user clicks).
	 */
	getPageIncrement(): number {
		return this._pageIncrement;
	}

	/**
	 * Returns the step of the slider: the thumb snaps to the multiples of it.
	 * In the `"decimal"` mode, the position has as many digits after the decimal
	 * point as the most precise of the step (0.1 when there is none), minpos and maxpos.
	 * @returns the step; a negative one means no stepping.
	 * @defaultValue `-1` (the slider scrolls to the position the user clicks).
	 * @since 7.0.1
	 */
	getStep(): number {
		return this._step;
	}

	/**
	 * Sets the step of slider.
	 * @param step - the step. If negative, the slider will not step.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getStep}
	 * @since 7.0.1
	 */
	setStep(step: number, opts?: Record<string, boolean>): this {
		const o = this._step;
		this._step = step;

		if (o !== step || opts?.force) {
			this._fixStep();
		}

		return this;
	}

	/**
	 * Returns the name of this component.
	 *
	 * The name is used only to work with "legacy" Web application that
	 * handles user's request by servlets.
	 * It works only with HTTP/HTML-based browsers. It doesn't work
	 * with other kind of clients.
	 *
	 * Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 * @returns the name, or `undefined` if not set.
	 * @defaultValue `undefined` (`null` on the server)
	 */
	getName(): string | undefined {
		return this._name;
	}

	/**
	 * Sets the name of this component.
	 *
	 * The name is used only to work with "legacy" Web application that
	 * handles user's request by servlets.
	 * It works only with HTTP/HTML-based browsers. It doesn't work
	 * with other kind of clients.
	 *
	 * Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 *
	 * @param name - the name of this component.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getName}
	 */
	setName(name: string, opts?: Record<string, boolean>): this {
		const o = this._name;
		this._name = name;

		if (o !== name || opts?.force) {
			if (this.efield)
				this.efield.name = this._name;
		}

		return this;
	}

	/**
	 * Returns the current mode of the slider.
	 * @returns one of `"integer"`, `"decimal"`.
	 * @defaultValue `"integer"`
	 * @since 7.0.1
	 */
	getMode(): string {
		return this._mode;
	}

	/**
	 * Sets the mode to integer or decimal.
	 *
	 * @param mode - the mode which could be one of `"integer"`, `"decimal"`.
	 * @param opts - `force: true` applies the value even if it is unchanged.
	 * @returns this widget.
	 * @see {@link getMode}
	 * @since 7.0.1
	 */
	setMode(mode: string, opts?: Record<string, boolean>): this {
		const o = this._mode;
		this._mode = mode;

		if (o !== mode || opts?.force) {
			this._fixStep();
			if (this.desktop) {
				this._fixPos();
			}
		}

		return this;
	}

	/**
	 * Sets the width, and re-fits the track (except in the `knob` mold).
	 * @param width - the CSS width.
	 * @returns this widget.
	 */
	override setWidth(width?: string): this {
		super.setWidth(width);
		if (this.desktop && this._mold != 'knob') {
			this.onSize();
		}
		return this;
	}

	/**
	 * Sets the height, and re-fits the track (except in the `knob` mold).
	 * @param height - the CSS height.
	 * @returns this widget.
	 */
	override setHeight(height?: string): this {
		super.setHeight(height);
		if (this.desktop && this._mold != 'knob') {
			this.onSize();
		}
		return this;
	}

	override domClass_(no?: zk.DomClassOptions): string {
		var sclsHTML = super.domClass_(no);
		if (this._mold == 'knob')
			return sclsHTML;

		var isVertical = this.isVertical();
		if (isVertical)
			sclsHTML += ' ' + this.$s('vertical');
		else
			sclsHTML += ' ' + this.$s('horizontal');
		if (this.inSphereMold())
			sclsHTML += ' ' + this.$s('sphere');
		else if (this.inScaleMold() && !isVertical)
			sclsHTML += ' ' + this.$s('scale');

		return sclsHTML;
	}

	/** @internal */
	onup_(evt: zk.Event): void {
		var btn = zul.inp.Slider.down_btn,
			widget: Slider | undefined;
		if (btn) {
			widget = zk.Widget.$<Slider>(btn);
		}

		zul.inp.Slider.down_btn = undefined;
		if (widget)
			jq(document).off('zmouseup', widget.onup_);
	}

	override doMouseDown_(evt: zk.Event): void {
		if (this._mold == 'knob') {
			super.doMouseDown_(evt);
			return;
		}
		jq(document).on('zmouseup', this.onup_);
		zul.inp.Slider.down_btn = this.$n('btn');
		super.doMouseDown_(evt);
	}

	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		if (this._mold == 'knob') {
			super.doClick_(evt, popupOnly);
			return;
		}
		var $btn = jq(this.$n_('btn')),
			pos: zk.Offset | number = $btn.zk.revisedOffset(),
			wgt = this,
			pageIncrement = this._pageIncrement,
			moveToCursor = pageIncrement < 0 && Slider._getStep(this) < 0,
			isVertical = this.isVertical(),
			height = this._getHeight(),
			width = this._getWidth(),
			offset: number | undefined = isVertical ? evt.pageY - pos[1] : evt.pageX - pos[0];

		if (!$btn[0] || $btn.is(':animated')) return;

		if (!moveToCursor) {
			if (pageIncrement > 0) {
				var curpos = this._curpos + (offset > 0 ? pageIncrement : -pageIncrement);
				this._curpos = this._constraintPos(curpos);
			} else {
				var total = isVertical ? height : width,
					to = (offset / total) * (this._maxpos - this._minpos);
				this._curpos = this._getSteppedPos(to + this._curpos);
			}
			offset = undefined; // update by _curpos
		}
		// B65-ZK-1884: Avoid button's animation out of range
		// B86-ZK-4125: Vertical slider area is not aligned with button
		if (offset != null) {
			var n = this.$n_(),
				sign = offset >= 0 ? 1 : -1,
				wgtDim = isVertical ? n.clientHeight : n.clientWidth,
				stepDim = wgtDim / (this._maxpos - this._minpos),
				stepOffset = Math.floor(Math.abs(offset / stepDim));
			if (stepOffset < 1) stepOffset = 1;
			offset = wgtDim ? stepOffset * stepDim * sign : 0;
		}
		var nextPos = Slider._getNextPos(this, offset),
			speed = $btn.zk.getAnimationSpeed('slow');
		if (isVertical && zk.parseInt(nextPos.top) > height)
			nextPos.top = jq.px0(height);
		if (!isVertical && zk.parseInt(nextPos.left) > width)
			nextPos.left = jq.px0(width);
		//ZK-2332 use the speed set in the client-attribute, use the default value 'slow'
		$btn.animate(nextPos, speed, function () {
			pos = moveToCursor ? wgt._realpos() : wgt._curpos;
			pos = wgt._constraintPos(pos);

			var btn = wgt.$n_('btn');
			btn.title = wgt.isDecimal()
				? pos.toFixed(Slider._getPosDigits(wgt))
				: pos.toString();

			wgt.fire('onScroll', wgt.isDecimal() ? {decimal: pos} : pos);
		});
		jq(this.$n_('area')).animate(isVertical ? {height: nextPos.top} : {width: nextPos.left}, speed);
		super.doClick_(evt, popupOnly);
	}

	/** @internal */
	_makeDraggable(): void {
		var opt: Partial<zk.DraggableOptions> = {
			constraint: this._orient || 'horizontal',
			starteffect: this._startDrag,
			change: this._dragging,
			endeffect: this._endDrag
		};
		if (Slider._getStep(this) > 0)
			opt.snap = this._getStepOffset();
		this._drag = new zk.Draggable(this, this.$n_('btn'), opt);
	}

	/** @internal */
	_snap(x: number, y: number): zk.Offset {
		var btn = this.$n('btn'), ofs = zk(this.$n()).revisedOffset();
		ofs = zk(btn).toStyleOffset(ofs[0], ofs[1]);
		if (x <= ofs[0]) {
			x = ofs[0];
		} else {
			var max = ofs[0] + this._getWidth();
			if (x > max)
				x = max;
		}
		if (y <= ofs[1]) {
			y = ofs[1];
		} else {
			var max = ofs[1] + this._getHeight();
			if (y > max)
				y = max;
		}
		return [x, y];
	}

	/** @internal */
	_startDrag(dg: zk.Draggable): void {
		var widget = dg.control as Slider,
			sclassHTML = widget.getSclass();
		widget.$n_('btn').title = ''; //to avoid annoying effect
		var pos = widget.slidepos = widget._curpos,
			text = widget.isDecimal() ? pos.toFixed(Slider._getPosDigits(widget)) : pos;

		jq(document.body)
			.append(/*safe*/ '<div id="zul_slidetip" class="'
			+ widget.$s('popup')
			+ (sclassHTML ? ' ' + sclassHTML + '">' : '">')
			+ DOMPurify.sanitize(widget._slidingtext.replace(/\{0\}/g, text as string))
			+ '</div>');

		widget.slidetip = jq('#zul_slidetip')[0];
		if (widget.slidetip) {
			var slideStyle = widget.slidetip.style;
			if (zk.webkit) { //give initial position to avoid browser scrollbar
				slideStyle.top = '0px';
				slideStyle.left = '0px';
			}
		}
	}

	/** @internal */
	_dragging(dg: zk.Draggable): void {
		var widget = dg.control as Slider,
			isDecimal = widget.isDecimal(),
			pos = widget._realpos();
		if (pos != widget.slidepos) {
			widget.slidepos = widget._curpos = pos = widget._constraintPos(pos);
			var text = isDecimal ? pos.toFixed(Slider._getPosDigits(widget)) : pos;
			if (widget.slidetip) // B70-ZK-2081: Replace "{0}" with the position.
				// eslint-disable-next-line @microsoft/sdl/no-inner-html
				widget.slidetip.innerHTML = DOMPurify.sanitize(widget._slidingtext.replace(/\{0\}/g, text as string));
			widget.fire('onScrolling', isDecimal ? {decimal: pos} : pos);
		}
		widget._fixPos();
	}

	/** @internal */
	_endDrag(dg: zk.Draggable): void {
		var widget = dg.control as Slider,
			pos = widget._constraintPos(widget._realpos());

		widget.fire('onScroll', widget.isDecimal() ? {decimal: pos} : pos);

		widget._fixPos();
		jq(widget.slidetip).remove();
		widget.slidetip = undefined;
	}

	/** @internal */
	_realpos(dg?: zk.Draggable): number {
		var btnofs = zk(this.$n('btn')).revisedOffset(),
			refofs = zk(this.$n()).revisedOffset(),
			maxpos = this._maxpos,
			minpos = this._minpos,
			step = Slider._getStep(this),
			pos: number;
		if (this.isVertical()) {
			var ht = this._getHeight();
			pos = ht ? ((btnofs[1] - refofs[1]) * (maxpos - minpos)) / ht : 0;
		} else {
			var wd = this._getWidth();
			pos = wd ? ((btnofs[0] - refofs[0]) * (maxpos - minpos)) / wd : 0;
		}
		if (!this.isDecimal())
			pos = Math.round(pos);
		if (step > 0) {
			// snap to the nearest step or maxpos: revisedOffset ceils both edges, so pos can read up to 1px off
			var range = maxpos - minpos,
				stepped = Math.round(pos / step) * step;
			if (range - pos < Math.abs(stepped - pos))
				stepped = range;
			return this._curpos = pos > 0 ? Slider._roundDecimal(minpos + stepped, Slider._getPosDigits(this)) : minpos;
		} else
			return this._curpos = (pos > 0 ? pos : 0) + minpos;
	}

	/** @internal */
	_constraintPos(pos: number): number {
		var step = Slider._getStep(this),
			minpos = this._minpos,
			max = this._maxpos;

		if (pos < max) {
			// count steps with a 1e-9 tolerance: the floating-point remainder of an on-step pos can be almost a whole step
			pos = Slider._roundDecimal(minpos + Math.trunc(Slider._roundDecimal((pos - minpos) / step, 9)) * step,
				Slider._getPosDigits(this));
		} else {
			pos = max;
		}
		return pos;
	}

	/** @internal */
	_getSteppedPos(pos: number): number {
		var minpos = this._minpos,
			step = Slider._getStep(this),
			mul = 1,
			rmdPos;
		pos -= minpos;
		if (this.isDecimal()) {
			mul = Math.pow(10, Slider._digitsAfterDecimal(step));
			pos *= mul;
			step *= mul;
		}
		rmdPos = pos % step;
		return (pos - rmdPos + Math.round((rmdPos) / step) * step) / mul + minpos;
	}

	/** @internal */
	_getWidth(): number {
		return this.$n_().clientWidth - this.$n_('btn').offsetWidth;
	}

	/** @internal */
	_getHeight(): number {
		return this.$n_().clientHeight - this.$n_('btn').offsetHeight;
	}

	/** @internal */
	_getStepOffset(): zk.Offset {
		var totalLen = this.isVertical() ? this._getHeight() : this._getWidth(),
			step = Slider._getStep(this),
			ofs: zk.Offset = [0, 0];
		if (step)
			ofs[(this.isVertical() ? 1 : 0)] = totalLen > 0 ? totalLen * step / (this._maxpos - this._minpos) : 0;
		return ofs;
	}

	/** @internal */
	_fixSize(): void {
		var n = this.$n_(),
			btn = this.$n_('btn'),
			inners = this.$n_('inner').style;
		if (this.isVertical()) {
			btn.style.top = '-' + btn.offsetHeight / 2 + 'px';
			var het = n.clientHeight;
			inners.height = jq.px0(het > 0 ? het : (this._height as unknown as number) - btn.offsetHeight);
		} else {
			btn.style.left = '-' + btn.offsetWidth / 2 + 'px';
			var wd = n.clientWidth;
			inners.width = jq.px0(wd > 0 ? wd : (this._width as unknown as number) - btn.offsetWidth);
		}
	}

	/** @internal */
	_fixPos(): void {
		var btn = this.$n_('btn'),
			vert = this.isVertical(),
			newPos = jq.px0(Slider._getBtnNewPos(this));
		this.$n_('area').style[vert ? 'height' : 'width'] = newPos;
		btn.style[vert ? 'top' : 'left'] = newPos;
		if (this.slidetip)
			zk(this.slidetip).position(btn, vert ? 'end_before' : 'before_start');
	}

	/** @internal */
	_fixStep(): void {
		var step = Slider._getStep(this);
		if (this._drag) {
			if (step <= 0) {
				if (this._drag.opts.snap)
					delete this._drag.opts.snap;
			} else
				this._drag.opts.snap = this._getStepOffset();
		}
	}

	/**
	 * Watch callback of `onSize`: re-fits the track and moves the thumb to the current
	 * position.
	 */
	override onSize(): void {
		this._fixSize();
		this._fixPos();
	}

	/**
	 * Returns whether this widget is in the scale mold.
	 * @returns `true` if the mold is `scale`.
	 */
	inScaleMold(): boolean {
		return this.getMold() == 'scale';
	}

	/**
	 * Returns whether this widget is in the sphere mold.
	 * @returns `true` if the mold is `sphere`.
	 */
	inSphereMold(): boolean {
		return this.getMold() == 'sphere';
	}

	/**
	 * Returns whether it is a vertical slider.
	 * @returns `true` if the orient is `vertical`.
	 */
	isVertical(): boolean {
		return 'vertical' == this._orient;
	}

	/**
	 * Returns whether it is a decimal slider.
	 * @returns `true` if the mode is `decimal`.
	 * @since 7.0.1
	 */
	isDecimal(): boolean {
		return 'decimal' == this._mode;
	}

	/**
	 * Puts the position into the hidden input that is submitted with a form. It does
	 * nothing if the widget has no name.
	 * @param val - the position; an empty one is taken as `0`.
	 */
	updateFormData(val: number): void {
		if (this._name) {
			val = val || 0;
			if (!this.efield)
				this.efield = jq.newHidden(this._name, val as unknown as string, this.$n_());
			else
				this.efield.value = val as unknown as string;
		}
	}

	/**
	 * Watch callback of `onShow`: makes the thumb draggable if that was not
	 * possible when the widget was rendered (such as inside a hidden detail).
	 */
	onShow(): void {
		//B70-ZK-2438
		//retrieve snap again for whom is inside detail component
		if (!this._drag) {
			this._makeDraggable();
		}
	}

	override setFlexSize_(flexSize: zk.FlexSize, isFlexMin?: boolean): void {
		super.setFlexSize_(flexSize, isFlexMin);
		if (this._mold != 'knob') {
			this.onSize();
		}
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (this._mold == 'knob')
			return;
		this._fixSize();
		//fix B70-ZK-2438
		if (this.isRealVisible())
			this._makeDraggable();

		zWatch.listen({
			onSize: this,
			//fix B70-ZK-2438
			onShow: this
		});
		this.updateFormData(this._curpos);
		this._fixPos();
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (this._mold == 'knob') {
			super.unbind_(skipper, after, keepRod);
			return;
		}
		this.efield = undefined;
		if (this._drag) {
			this._drag.destroy();
			this._drag = undefined;
		}

		zWatch.unlisten({
			onSize: this,
			//fix B70-ZK-2438
			onShow: this
		});
		super.unbind_(skipper, after, keepRod);
	}

	/** @internal */
	static _digitsAfterDecimal(v: number): number {
		var vs = '' + v,
			i = vs.indexOf('.');
		return i < 0 ? 0 : vs.length - i - 1;
	}

	/** @internal */
	static _roundDecimal(v: number, p: number): number {
		var mul = Math.pow(10, p);
		return Math.round(v * mul) / mul;
	}

	/** @internal */
	static _getBtnNewPos(wgt: Slider): number {
		var btn = wgt.$n_('btn'),
			curpos = wgt._curpos,
			isDecimal = wgt.isDecimal();
	
		btn.title = isDecimal ? curpos.toFixed(Slider._getPosDigits(wgt)) : curpos as unknown as string;
		wgt.updateFormData(curpos);
	
		var isVertical = wgt.isVertical(),
			ofs = zk(wgt.$n()).revisedOffset(),
			totalLen = isVertical ? wgt._getHeight() : wgt._getWidth(),
			x = totalLen > 0 ? ((curpos - wgt._minpos) * totalLen) / (wgt._maxpos - wgt._minpos) : 0;
		if (!isDecimal)
			x = Math.round(x);
	
		ofs = zk(btn).toStyleOffset(ofs[0], ofs[1]);
		ofs = isVertical ? [0, (ofs[1] + x)] : [(ofs[0] + x), 0];
		ofs = wgt._snap(ofs[0], ofs[1]);
	
		return ofs[(isVertical ? 1 : 0)];
	}

	/** @internal */
	static _getNextPos(wgt: Slider, offset?: number): SliderPosition {
		var $btn = jq(wgt.$n_('btn')),
			fum = wgt.isVertical() ? ['top', 'height'] as const : ['left', 'width'] as const,
			newPosition: SliderPosition = {};
	
		newPosition[fum[0]] = jq.px0(offset ?
			(offset + zk.parseInt($btn.css(fum[0])) - $btn[fum[1]]()! / 2) :
			Slider._getBtnNewPos(wgt));
	
		return newPosition;
	}

	/** @internal */
	static _getStep(wgt: Slider): number {
		var step = wgt._step;
		return (!wgt.isDecimal() || step != -1) ? step : 0.1;
	}

	/** @internal */
	static _getPosDigits(wgt: Slider): number {
		// round off float noise first: a step or bound computed as 0.1 * 3 reads 0.30000000000000004
		return Math.max(Slider._digitsAfterDecimal(Slider._roundDecimal(Slider._getStep(wgt), 10)),
			Slider._digitsAfterDecimal(Slider._roundDecimal(wgt._minpos, 10)),
			Slider._digitsAfterDecimal(Slider._roundDecimal(wgt._maxpos, 10)));
	}
}