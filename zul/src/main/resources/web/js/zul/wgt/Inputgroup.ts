/* Inputgroup.ts

		Purpose:

		Description:

		History:
				Thu Mar 07 16:51:36 CST 2019, Created by charlesqiu

Copyright (C) 2019 Potix Corporation. All Rights Reserved.

*/
/**
 * An inputgroup.
 *
 * Inspired by Bootstrap’s Input group and Button group.
 * By prepending or appending some components to the input component,
 * you can merge them like a new form-input component.
 *
 * Accepted child components:
 * - Label
 * - InputElement
 * - LabelImageElement
 *
 * Other children (not a button, a toolbar button or an input) are wrapped in a `text`
 * DIV so that they look like part of the group.
 *
 * @defaultValue {@link getZclass}: z-inputgroup.
 *
 * @since 9.0.0
 * @author charlesqiu, rudyhuang
 */
@zk.WrapClass('zul.wgt.Inputgroup')
export class Inputgroup extends zul.Widget {
	/** @internal */
	_vertical = false;

	/**
	 * Returns whether it is a vertical orientation.
	 * @returns whether it is a vertical orientation
	 * @defaultValue `false`.
	 */
	isVertical(): boolean {
		return this._vertical;
	}

	/**
	 * Sets whether it is a vertical orientation.
	 * @param vertical - whether it is a vertical orientation
	 * @param opts - set `force` to `true` to update the DOM even if the value is
	 * unchanged
	 * @returns this widget
	 * @see isVertical
	 */
	setVertical(vertical: boolean, opts?: Record<string, boolean>): this {
		const o = this._vertical;
		this._vertical = vertical;

		if (o !== vertical || opts?.force) {
			if (this.desktop) {
				jq(this.$n()).toggleClass(this.$s('vertical'), vertical);
			}
		}

		return this;
	}

	/**
	 * Sets the orientation; the stateless mode treats it as {@link setVertical}.
	 * @param orient - `"vertical"` for the vertical orientation; any other value for
	 * the horizontal one
	 * @returns this widget
	 */
	setOrient(orient: string): this {
		return this.setVertical(orient == 'vertical');
	}

	/**
	 * Adds the `vertical` style class if it is vertical.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		const classesHTML = super.domClass_(no);
		return classesHTML + (this._vertical ? ' ' + this.$s('vertical') : '');
	}

	override insertChildHTML_(child: zk.Widget, before?: zk.Widget, desktop?: zk.Desktop): void {
		if (before)
			jq(before.$n('chdex') || before.$n()!).before(
				/*safe*/ this.encloseChildHTML_({ child: child })!);
		else
			jq(this.getCaveNode()).append(
				/*safe*/ this.encloseChildHTML_({ child: child })!);

		child.bind(desktop);
	}

	override removeChildHTML_(child: zk.Widget, ignoreDom?: boolean): void {
		super.removeChildHTML_(child, ignoreDom);
		jq(child.uuid + '-chdex', zk).remove();
	}

	/**
	 * Redraws a child, wrapping it in a `text` DIV unless it is a button, a toolbar
	 * button or an input widget.
	 * @param opts - `child` is the widget to redraw; `out` is the buffer to append
	 * to
	 * @returns the HTML if `out` is not given, otherwise `undefined`
	 * @protected
	 */
	encloseChildHTML_(opts: { child: zk.Widget; out?: string[] }): string | undefined {
		const out = opts.out || new zk.Buffer(),
			w = opts.child;
		if (!(w instanceof zul.wgt.Button) && !(w instanceof zul.wgt.Toolbarbutton)
			&& (!zul.inp || !(w instanceof zul.inp.InputWidget))) {
			out.push('<div id="', /*safe*/ w.uuid, '-chdex" class="', this.$s('text'), '">');
			w.redraw(out);
			out.push('</div>');
		} else {
			w.redraw(out);
		}
		if (!opts.out) return out.join('');
		return undefined;
	}
}