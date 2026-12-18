/* Absolutechildren.ts

	Purpose:

	Description:

	History:
		Mon Oct  3 11:14:17 TST 2011, Created by jumperchen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/**
 * A container of any components that is positioned absolutely inside its parent,
 * which must be an {@link Absolutelayout}, at the offsets {@link getX} and
 * {@link getY}.
 *
 * The default {@link getZclass} is `z-absolutechildren`.
 *
 * @author ashish
 * @since 6.0.0
 */
@zk.WrapClass('zul.layout.Absolutechildren')
export class Absolutechildren extends zul.Widget {
    /** @internal */
    _x = 0;
    /** @internal */
    _y = 0;

    /**
     * Sets the horizontal offset, in pixels, from the left edge of the parent. The
     * widget moves at once if it is bound to the desktop.
     * @param x - the x position in pixels
     * @param opts - set `force` to `true` to update the DOM even if the value is
     * unchanged
     * @returns this widget
     * @see getX
     */
    setX(x: number, opts?: Record<string, boolean>): this {
        const o = this._x;
        this._x = x;

        if (o !== x || opts?.force) {
			if (this.desktop) {
				this._rePositionX();
			}
		}

        return this;
    }

    /**
     * Returns the horizontal offset, in pixels, from the left edge of the parent
     * {@link Absolutelayout}.
     * @returns the horizontal offset in pixels
     * @defaultValue `0`
     */
    getX(): number | undefined {
        return this._x;
    }

    /**
     * Sets the vertical offset, in pixels, from the top edge of the parent. The
     * widget moves at once if it is bound to the desktop.
     * @param y - the y position in pixels
     * @param opts - set `force` to `true` to update the DOM even if the value is
     * unchanged
     * @returns this widget
     * @see getY
     */
    setY(y: number, opts?: Record<string, boolean>): this {
        const o = this._y;
        this._y = y;

        if (o !== y || opts?.force) {
			if (this.desktop) {
				this._rePositionY();
			}
		}

        return this;
    }

    /**
     * Returns the vertical offset, in pixels, from the top edge of the parent
     * {@link Absolutelayout}.
     * @returns the vertical offset in pixels
     * @defaultValue `0`
     */
    getY(): number | undefined {
        return this._y;
    }

    /** @internal */
    _rePositionBoth(): void {
		this._rePositionX();
		this._rePositionY();
	}

    /** @internal */
    _rePositionX(): void {
		jq(this.$n()).css('left', this._x);
	}

    /** @internal */
    _rePositionY(): void {
		jq(this.$n()).css('top', this._y);
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		this._rePositionBoth();
	}
}