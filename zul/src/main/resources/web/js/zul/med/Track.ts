/* Track.ts

	Purpose:
		
	Description:
		
	History:
		Tue Sep 01 09:53:34 CST 2020, Created by rudyhuang

Copyright (C) 2020 Potix Corporation. All Rights Reserved.
*/
/**
 * A representation of `<track>`.
 *
 * It is expected to use with `<audio>` or `<video>`.
 * `<track>` is not supported in Internet Explorer 9.
 * The corresponding Java class is `org.zkoss.zul.Track`.
 *
 * @author rudyhuang
 * @since 9.5.0
 */
@zk.WrapClass('zul.med.Track')
export class Track extends zul.Widget<HTMLTrackElement> {
	/** @internal */
	_default?: boolean;
	/** @internal */
	_kind?: string;
	/** @internal */
	_label?: string;
	/** @internal */
	_src?: string;
	/** @internal */
	_srclang?: string;

	/**
	 * Returns if this track should be enabled by default.
	 * @returns `true` if it is enabled by default.
	 * @defaultValue `false`
	 * @see {@link setDefault}
	 */
	isDefault(): boolean {
		return !!this._default;
	}

	/**
	 * Sets if this track should be enabled by default.
	 * @param isDefault - if this track should be enabled by default.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isDefault}
	 */
	// eslint-disable-next-line zk/javaStyleSetterSignature
	setDefault(isDefault: boolean, opts?: Record<string, boolean>): this {
		const o = this._default;
		this._default = isDefault;

		if (o !== isDefault || opts?.force) {
			const n = this.$n();
			if (n) n.default = isDefault;
		}

		return this;
	}

	/**
	 * Returns what kind of track it is.
	 * @returns the kind; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setKind}
	 */
	getKind(): string | undefined {
		return this._kind;
	}

	/**
	 * Set what kind of track it is. The following keywords are accepted:
	 * - `subtitles`
	 * - `captions`
	 * - `descriptions`
	 * - `chapters`
	 * - `metadata`
	 * @param kind - what kind of track it is.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getKind}
	 */
	setKind(kind: string, opts?: Record<string, boolean>): this {
		const o = this._kind;
		this._kind = kind;

		if (o !== kind || opts?.force) {
			const n = this.$n();
			if (n) n.kind = kind;
		}

		return this;
	}

	/**
	 * Returns a readable description of this track.
	 * @returns the description; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setLabel}
	 */
	getLabel(): string | undefined {
		return this._label;
	}

	/**
	 * Sets a readable description of this track.
	 * @param label - a readable description of this track.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getLabel}
	 */
	setLabel(label: string, opts?: Record<string, boolean>): this {
		const o = this._label;
		this._label = label;

		if (o !== label || opts?.force) {
			const n = this.$n();
			if (n) n.label = label;
		}

		return this;
	}

	/**
	 * Returns the source address of this track.
	 * @returns the source address; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setSrc}
	 */
	getSrc(): string | undefined {
		return this._src;
	}

	/**
	 * Sets the source address of this track. Must be a valid URL.
	 * This attribute must be specified.
	 * The URL must have the same origin as the parent `<audio>` or `<video>`,
	 * unless the `crossorigin` attribute is set.
	 *
	 * @param src - the source address of this track.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getSrc}
	 */
	setSrc(src: string, opts?: Record<string, boolean>): this {
		const o = this._src;
		this._src = src;

		if (o !== src || opts?.force) {
			const n = this.$n();
			if (n) n.src = src;
		}

		return this;
	}

	/**
	 * Returns the language of the source.
	 * @returns the language tag; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setSrclang}
	 */
	getSrclang(): string | undefined {
		return this._srclang;
	}

	/**
	 * Sets the language of the source.
	 * It must be a valid BCP 47 language tag.
	 * This attribute must be specified if kind is "subtitles".
	 * @param srclang - the language of the source.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getSrclang}
	 */
	setSrclang(srclang: string, opts?: Record<string, boolean>): this {
		const o = this._srclang;
		this._srclang = srclang;

		if (o !== srclang || opts?.force) {
			const n = this.$n();
			if (n) n.srclang = srclang;
		}

		return this;
	}

	/**
	 * Returns the DOM attributes; it also adds `kind`, `label`, `src`, `srclang` and
	 * `default`.
	 * @param no - the attributes to exclude
	 * @returns the DOM attributes
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		let /*safe*/ attr = super.domAttrs_(no)
			+ /*safe*/ zUtl.appendAttr('kind', this._kind)
			+ /*safe*/ zUtl.appendAttr('label', this._label)
			+ /*safe*/ zUtl.appendAttr('src', this._src)
			+ /*safe*/ zUtl.appendAttr('srclang', this._srclang);
		if (this._default)
			attr += ' default="default"';
		return attr;
	}
}