/* Script.ts

	Purpose:

	Description:

	History:
		Thu Dec 11 15:39:59     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A component to generate script codes that will be evaluated at the client.
 * It is similar to HTML SCRIPT tag.
 *
 * The corresponding Java class is `org.zkoss.zul.Script`.
 */
@zk.WrapClass('zul.utl.Script')
export class Script extends zk.Widget {
	/** @internal */
	_src?: string;
	/** @internal */
	_content?: string;
	/** @internal */
	_charset?: string;
	/** @internal */
	_srcrun?: boolean;
	/** @internal */
		// eslint-disable-next-line @typescript-eslint/no-restricted-types, @typescript-eslint/no-unsafe-function-type
	_fn?: Function;
	/** The packages to load before the script is evaluated, separated by commas; it is
	 * set by the server and cleared after it is used once.
	 */
	packages?: string;

	/**
	 * Returns the content of the script element.
	 * By content we mean the JavaScript codes that will be enclosed
	 * by the HTML SCRIPT element.
	 * @returns the content; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setContent}
	 */
	getContent(): string | undefined {
		return this._content;
	}

	/**
	 * Sets the content of the script element.
	 * By content we mean the JavaScript codes that will be enclosed
	 * by the HTML SCRIPT element.
	 *
	 * A changed non-empty content is compiled into a function, which is evaluated once
	 * after the page is mounted (at once if the widget is already attached), with
	 * `this` being this widget.
	 * @param content - the JavaScript codes
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getContent}
	 */
	setContent(content: string, opts?: Record<string, boolean>): this {
		const o = this._content;
		this._content = content;

		if (o !== content || opts?.force) {
			if (content) {
				// eslint-disable-next-line @typescript-eslint/no-implied-eval -- the content is the JavaScript code this script runs
				this._fn = typeof content == 'function' ? content : new Function(content);
				if (this.desktop) //check parent since no this.$n()
					this._exec();
			} else
				delete this._fn;
		}

		return this;
	}

	/**
	 * Returns the URI of the source that contains the script codes.
	 * @returns the URI; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setSrc}
	 */
	getSrc(): string | undefined {
		return this._src;
	}

	/**
	 * Sets the URI of the source that contains the script codes. A changed non-empty
	 * URI is loaded with a `script` element (at once if the widget is already
	 * attached).
	 *
	 * You either add the script codes directly with the {@link zul.wgt.Label}
	 * children, or set the URI to load the script codes with {@link setSrc}.
	 * But, not both.
	 *
	 * @param src - the URI of the source that contains the script codes
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getSrc}
	 */
	setSrc(src: string, opts?: Record<string, boolean>): this {
		const o = this._src;
		this._src = src;

		if (o !== src || opts?.force) {
			if (src) {
				this._srcrun = false;
				if (this.desktop)
					this._exec();
			}
		}

		return this;
	}

	/**
	 * Returns the character encoding of the source.
	 * It is used with {@link getSrc}.
	 * @returns the character encoding; `undefined` if not set, in which case `UTF-8` is
	 * used.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setCharset}
	 */
	getCharset(): string | undefined {
		return this._charset;
	}

	/**
	 * Sets the character encoding of the source.
	 * It is used with {@link setSrc}.
	 * @param charset - the character encoding, such as `UTF-8`
	 * @see {@link getCharset}
	 */
	setCharset(charset: string): this {
		this._charset = charset;
		return this;
	}

	/** @internal */
	_exec(): void {
		var pkgs = this.packages; //not visible to client (since meaningless)
		if (!pkgs) return this._exec0();

		delete this.packages; //only once
		zk.load(pkgs);

		if (zk.loading)
			zk.afterLoad(this.proxy(this._exec0));
		else
			this._exec0();
	}

	/** @internal */
	_exec0(): void {
		var wgt = this, fn = this._fn;
		if (fn) {
			delete this._fn; //run only once
			zk.afterMount(function () {
				fn!.call(wgt);
			});
		}
		if (this._src && !this._srcrun) {
			this._srcrun = true;
			var e = document.createElement('script');
			e.id = this.uuid;
			e.type = 'text/javascript';
			e.charset = this._charset ?? 'UTF-8';
			e.src = this._src;
			var n = this.$n(),
				// eslint-disable-next-line zk/noNull
				nextSib: ChildNode | null = null;
			if (n) {
				nextSib = n.nextSibling;
				jq(n).remove();
			}

			if (nextSib) //use jq here would load this script twice in IE8/9
				nextSib.parentNode!.insertBefore(e, nextSib);
			else
				document.body.appendChild(e);
		}
		this._node = jq(this.uuid, zk)[0];
		this._nodeSolved = true;
	}

	/**
	 * Ignores the size of the widget in the vflex and hflex calculation.
	 * @param attr - the attribute, `w` or `h`
	 * @returns `true`
	 */
	override ignoreFlexSize_(attr: string): boolean {
		// ZK-2248: ignore widget dimension in vflex/hflex calculation
		return true;
	}

	/**
	 * Renders nothing, since the script element is created when it is evaluated.
	 * @param out - the array to push the HTML into; nothing is pushed
	 * @param skipper - not used
	 */
	override redraw(out: string[], skipper?: zk.Skipper): void {
		// empty
	}

	/**
	 * Binds the widget, which is never visible, and evaluates the script.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		this._visible = false; //Bug ZK-1516: no DOM element widget should always return false.
		this._exec();
	}

	/**
	 * Unbinds the widget; it also removes the `script` element appended to the body.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		jq(this._node).remove(); // ZK-4043: the script DOM is appended in body, a manual remove is needed.
		super.unbind_(skipper, after, keepRod);
	}
}