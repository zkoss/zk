/* Breadcrumbitem.ts

        Purpose:
                
        Description:
                
        History:
                Mon May 11 15:03:53 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

/**
 * An item inside a {@link zul.wgt.Breadcrumb}.
 * @defaultValue {@link getZclass}: "z-breadcrumbitem".
 */
@zk.WrapClass('zul.wgt.Breadcrumbitem')
export class Breadcrumbitem extends zul.LabelImageWidget {
	/** @internal */
	_href?: string;
	/** @internal */
	_target?: string;
	/** @internal */
	_disabled = false;

	/**
	 * Returns the navigation target URL. When undefined, the item renders as
	 * plain text (typically the last item).
	 * @returns the URL, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getHref(): string | undefined { return this._href; }
	/**
	 * Sets the navigation target URL. An unsafe scheme (javascript:, vbscript:,
	 * blob:, filesystem:, or a non-image data: URI) is rejected and leaves the
	 * value unchanged.
	 * The item is rerendered.
	 * @param href - the URL the item links to; an empty string renders the item
	 * as plain text
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getHref
	 */
	setHref(href: string, opts?: Record<string, boolean>): this {
		if (href != null && href !== '') {
			// Same control-char strip as Breadcrumbitem.java#setHref: browsers drop \t\n\r inside a scheme, so "java\tscript:" still runs
			var t = href.replace(/[\x00-\x1F\x7F]/g, '').trim().toLowerCase(); // eslint-disable-line no-control-regex
			if (t.startsWith('javascript:') || t.startsWith('vbscript:')
					|| t.startsWith('blob:') || t.startsWith('filesystem:')
					|| t.startsWith('data:image/svg+xml')
					|| (t.startsWith('data:') && !t.startsWith('data:image/'))) {
				zk.error('Breadcrumbitem: unsafe href scheme rejected — ' + href);
				return this;
			}
		}
		const o = this._href;
		this._href = href;
		if (o !== href || opts?.force) this.rerender();
		return this;
	}

	/**
	 * Returns the browsing context target (e.g. `"_blank"`).
	 * @returns the target, or `undefined` if it is not set
	 * @defaultValue `undefined` (the server's `null`).
	 */
	getTarget(): string | undefined { return this._target; }
	/**
	 * Sets the browsing context target (e.g. `"_blank"`). The item is rerendered.
	 * @param target - the target browsing context; an empty string clears it
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getTarget
	 */
	setTarget(target: string, opts?: Record<string, boolean>): this {
		const o = this._target;
		this._target = target;
		if (o !== target || opts?.force) this.rerender();
		return this;
	}

	/**
	 * Returns whether this item is disabled (non-clickable). A disabled item is
	 * rendered as plain text, even if it has an href.
	 * @returns whether the item is disabled
	 * @defaultValue `false`.
	 */
	isDisabled(): boolean { return this._disabled; }
	/**
	 * Sets whether this item is disabled (non-clickable). The item is rerendered.
	 * @param disabled - whether the item is disabled
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isDisabled
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;
		// rerender, not updateDomClass_: the mold renders <a> or <span> by (_href && !_disabled)
		if (o !== disabled || opts?.force) this.rerender();
		return this;
	}

	/**
	 * Returns the widget's CSS class.
	 * @returns the style class prefix
	 * @defaultValue `z-breadcrumbitem`.
	 */
	override getZclass(): string {
		return this._zclass == null ? 'z-breadcrumbitem' : this._zclass;
	}

	/**
	 * Asks the parent {@link zul.wgt.Breadcrumb} to re-apply its collapse, since a
	 * rerender of this item drops the collapse markers.
	 * @protected
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		// A self-rerender drops the parent's collapse markers and Breadcrumb.bind_ does not re-run, so re-apply them here.
		var bc = this.parent as unknown as
				{ _applyCollapse?: () => void; _collapseReady?: boolean } | undefined;
		if (bc && bc._collapseReady && typeof bc._applyCollapse === 'function')
			bc._applyCollapse();
	}

	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ sc = super.domClass_(no);
		if (!no || !no.zclass) {
			if (this._disabled) sc += ' ' + this.$s('disabled');
		}
		return sc;
	}

	/**
	 * Stops the event if the item is disabled; otherwise as the base class.
	 * @protected
	 */
	override doClick_(evt: zk.Event): void {
		if (this._disabled) {
			evt.stop();
			return;
		}
		super.doClick_(evt);
	}
}
