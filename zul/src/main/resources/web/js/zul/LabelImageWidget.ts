/* LabelImageWidget.ts

	Purpose:

	Description:

	History:
		Sun Nov 16 14:59:07     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

// `zul.wgt.ADBS.prototype.autodisable` requires the properties _adbs, _disabled,
// and _autodisable to be public.
/** A {@link LabelImageWidget} that can be disabled, such as a button. */
export interface LabelImageWidgetWithDisable extends LabelImageWidget {
	/** @internal */
	_adbs?: boolean;
	/** @internal */
	_adbsBlurOff?: boolean;
	/** @internal */
	_disabled?: boolean;
	isDisabled(): boolean;
	setDisabled(disabled?: boolean, opts?: Record<string, boolean>): this;
}

/** A {@link LabelImageWidget} that can be disabled and supports `autodisable`. */
export interface LabelImageWidgetWithAutodisable extends LabelImageWidgetWithDisable {
	/** @internal */
	_autodisable?: string;
	getAutodisable(): string | undefined;
	setAutodisable(autodisable: string): this;
}

/**
 * A skeletal implementation for ZUL widgets that support both label and image.
 *
 * The corresponding Java class is `org.zkoss.zul.impl.LabelImageElement`.
 *
 * @remarks
 * A subclass renders the content with {@link domContent_} (the image, the icon and
 * the label, in this order), and overrides {@link updateDomContent_} if it can
 * update the DOM tree smartly when the label, an icon or the image changes.
 */
@zk.WrapClass('zul.LabelImageWidget')
export abstract class LabelImageWidget<TElement extends HTMLElement = HTMLElement> extends zul.Widget<TElement> {
	/** @internal */
	_label = '';
	/** @internal */
	_iconSclass?: string;
	/** @internal */
	_iconSclasses?: string[];
	/** @internal */
	_iconTooltip?: string;
	/** @internal */
	_iconTooltips?: string[];
	/** @internal */
	_image?: string;
	/** @internal */
	_hoverImage?: string;
	/** @internal */
	_eimg?: HTMLImageElement;
	/** @internal */
	_preloadImage?: boolean;

	/**
	 * Sets the label.
	 *
	 * If the widget is bound and its DOM element holds nothing but a text node, the
	 * text is replaced directly; otherwise {@link updateDomContent_} is called, which
	 * re-renders the widget unless overridden.
	 * @param label - the label.
	 * @param opts - `force` to update the DOM tree even if the label is unchanged.
	 * @see {@link getLabel}
	 */
	setLabel(label: string, opts?: Record<string, boolean>): this {
		const o = this._label;
		this._label = label;

		if (o !== label || opts?.force) {
			if (this.desktop) {
				const n = this.$n();

				// avoid to invalidate the whole widget if only changed by label.
				if (n && n.firstChild == n.lastChild && n.firstChild instanceof Text) {
					jq(n).text(label);
					return this;
				}
				this.updateDomContent_();
			}
		}

		return this;
	}

	/**
	 * Returns the label.
	 * @returns the label (never `undefined`).
	 * @defaultValue `""`
	 * @see {@link setLabel}
	 */
	getLabel(): string {
		return this._label;
	}

	/**
	 * Sets the icon font. If {@link setIconSclasses} is set, `iconSclass` is ignored.
	 * The DOM tree is updated with {@link updateDomContent_} if the widget is bound.
	 * @param iconSclass - a CSS class name for the icon font
	 * @param opts - `force` to update the DOM tree even if the value is unchanged.
	 * @see {@link getIconSclass}
	 * @since 7.0.0
	 */
	setIconSclass(iconSclass: string, opts?: Record<string, boolean>): this {
		const o = this._iconSclass;
		this._iconSclass = iconSclass;

		if (o !== iconSclass || opts?.force) {
			if (this.desktop)
				this.updateDomContent_();
		}
		return this;
	}

	/**
	 * Sets multiple icon fonts, rendered as a stack. If it is set, `iconSclass` is
	 * ignored. The DOM tree is updated with {@link updateDomContent_} if the widget is
	 * bound.
	 * @param iconSclasses - a CSS class name array for the icon font
	 * @param opts - `force` to update the DOM tree even if the value is unchanged.
	 * @see {@link getIconSclasses}
	 * @since 10.0.0
	 */
	setIconSclasses(iconSclasses: string[], opts?: Record<string, boolean>): this {
		const o = this._iconSclasses;
		this._iconSclasses = iconSclasses;

		if (o !== iconSclasses || opts?.force) {
			if (this.desktop)
				this.updateDomContent_();
		}
		return this;
	}

	/**
	 * Returns the CSS class name for the icon font.
	 * @returns the CSS class name; `undefined` if not set.
	 * @defaultValue `undefined`
	 * @see {@link setIconSclass}
	 * @since 7.0.0
	 */
	getIconSclass(): string | undefined {
		return this._iconSclass;
	}

	/**
	 * Returns the CSS class names for the stacked icon fonts.
	 * @returns the CSS class name array; `undefined` if not set.
	 * @defaultValue `undefined`
	 * @see {@link setIconSclasses}
	 * @since 10.0.0
	 */
	getIconSclasses(): string[] | undefined {
		return this._iconSclasses;
	}

	/**
	 * Sets the tooltip text (the `title` attribute) of the icon. If
	 * {@link setIconTooltips} is set, `iconTooltip` is ignored. The DOM tree is
	 * updated with {@link updateDomContent_} if the widget is bound.
	 * @param iconTooltip - the tooltip text of the icon
	 * @param opts - `force` to update the DOM tree even if the value is unchanged.
	 * @see {@link getIconTooltip}
	 * @since 10.0.0
	 */
	setIconTooltip(iconTooltip: string, opts?: Record<string, boolean>): this {
		const o = this._iconTooltip;
		this._iconTooltip = iconTooltip;

		if (o !== iconTooltip || opts?.force) {
			if (this.desktop)
				this.updateDomContent_();
		}
		return this;
	}

	/**
	 * Sets the tooltip texts of the stacked icons, in the order of
	 * {@link setIconSclasses}. If it is set, `iconTooltip` is ignored. The DOM tree is
	 * updated with {@link updateDomContent_} if the widget is bound.
	 * @param iconTooltips - the tooltip texts of the icons
	 * @param opts - `force` to update the DOM tree even if the value is unchanged.
	 * @see {@link getIconTooltips}
	 * @since 10.0.0
	 */
	setIconTooltips(iconTooltips: string[], opts?: Record<string, boolean>): this {
		const o = this._iconTooltips;
		this._iconTooltips = iconTooltips;

		if (o !== iconTooltips || opts?.force) {
			if (this.desktop)
				this.updateDomContent_();
		}
		return this;
	}

	/**
	 * Returns the tooltip text of the icon.
	 * @returns the tooltip text; `undefined` if not set.
	 * @defaultValue `undefined`
	 * @see {@link setIconTooltip}
	 * @since 10.0.0
	 */
	getIconTooltip(): string | undefined {
		return this._iconTooltip;
	}

	/**
	 * Returns the tooltip texts of the stacked icons.
	 * @returns the tooltip text array; `undefined` if not set.
	 * @defaultValue `undefined`
	 * @see {@link setIconTooltips}
	 * @since 10.0.0
	 */
	getIconTooltips(): string[] | undefined {
		return this._iconTooltips;
	}

	/**
	 * Sets the image URI.
	 *
	 * If the image node exists, it is updated in place and hidden when `image` is
	 * empty; otherwise, if the widget is bound, {@link updateDomContent_} is called.
	 * The image is preloaded if the server enabled the preload.
	 * @param image - the URI of the image
	 * @param opts - `force` to update the DOM tree even if the image is unchanged.
	 * @see {@link getImage}
	 */
	setImage(image: string, opts?: Record<string, boolean>): this {
		const o = this._image;
		this._image = image;

		if (o !== image || opts?.force) {
			if (image && this._preloadImage) zUtl.loadImage(image);
			var n = this.getImageNode(),
				jqn = jq(n);
			if (n) {
				var img = image || '';
				if (jq.nodeName(n, 'img')) // ZK-1100
					n.src = img;
				else
					jqn.css('background-image', 'url(' + img + ')');
				jqn[!img ? 'hide' : 'show']();
			} else if (this.desktop) //<IMG> might not be generated (Bug 3007738)
				this.updateDomContent_();
		}

		return this;
	}

	/**
	 * Returns the image URI.
	 * @returns the image URI; `undefined` if not set.
	 * @defaultValue `undefined`
	 * @see {@link setImage}
	 */
	getImage(): string | undefined {
		return this._image;
	}

	/**
	 * Sets the URI of the hover image.
	 * The hover image is used when the mouse is moving over this component.
	 * @param hoverImage - the URI of the hover image
	 * @see {@link getHoverImage}
	 */
	setHoverImage(hoverImage: string): this {
		this._hoverImage = hoverImage;
		return this;
	}

	/**
	 * Returns the URI of the hover image.
	 * The hover image is used when the mouse is moving over this component.
	 * @returns the URI of the hover image; `undefined` if not set.
	 * @defaultValue `undefined`
	 * @see {@link setHoverImage}
	 */
	getHoverImage(): string | undefined {
		return this._hoverImage;
	}

	/**
	 * Returns the image URI; it is the `image` property under another name, for
	 * stateless and client MVVM to treat the image content as `image`.
	 * @returns the image URI; `undefined` if not set.
	 * @see {@link getImage}
	 */
	getImageContent(): string | undefined {
		return this.getImage();
	}
	/**
	 * Sets the image URI; it is {@link setImage} under another name, for stateless and
	 * client MVVM to treat the image content as `image`.
	 * @param imageContent - the URI of the image
	 * @param opts - `force` to update the DOM tree even if the image is unchanged.
	 * @see {@link getImageContent}
	 */
	setImageContent(imageContent: string, opts?: Record<string, boolean>): this {
		return this.setImage(imageContent, opts);
	}

	/**
	 * Returns the URI of the hover image; it is the `hoverImage` property under
	 * another name, for stateless and client MVVM.
	 * @returns the URI of the hover image; `undefined` if not set.
	 * @see {@link getHoverImage}
	 */
	getHoverImageContent(): string | undefined {
		return this.getHoverImage();
	}
	/**
	 * Sets the URI of the hover image; it is {@link setHoverImage} under another name,
	 * for stateless and client MVVM.
	 * @param hoverImageContent - the URI of the hover image
	 * @see {@link getHoverImageContent}
	 */
	setHoverImageContent(hoverImageContent: string): this {
		return this.setHoverImage(hoverImageContent);
	}

	/**
	 * Updates the DOM tree for the modified label, icon or image.
	 *
	 * It is called, only if the widget is bound, by {@link setLabel},
	 * {@link setImage} and the icon setters when they cannot update the DOM tree
	 * directly. This implementation calls {@link zk.Widget.rerender} to redraw and
	 * re-bind. A subclass overrides it to update only the content part, for example
	 * with {@link domContent_}, and calls `super` if it cannot.
	 * @protected
	 */
	updateDomContent_(): void {
		this.rerender();
	}

	/**
	 * Returns the HTML of the image.
	 *
	 * A subclass overrides it to render the image differently. The result is
	 * inserted as HTML by {@link domContent_} and the molds.
	 * @returns an `img` tag with the encoded image URI, or `""` if there is no image.
	 * @protected
	 */
	domImage_(): string {
		var img = this._image;
		return img ? '<img src="' + zUtl.encodeXMLAttribute(img) + '" align="absmiddle" alt="" aria-hidden="true">' : '';
	}

	/**
	 * Returns the HTML of the icon: an `i` tag for {@link getIconSclass}, or a
	 * `z-icon-stack` `span` of them for {@link getIconSclasses}, with the tooltips as
	 * `title`. Called by {@link domContent_} and by the subclasses that render the
	 * icon themselves.
	 * @returns the HTML of the icon, or `""` if there is no icon.
	 * @since 7.0.0
	 * @internal
	 */
	domIcon_(): string {
		const iconSclass = this.getIconSclass(),
			iconSclasses = this.getIconSclasses(),
			iconTooltip = this.getIconTooltip(),
			iconTooltips = this.getIconTooltips(),
			icon = iconSclasses ? iconSclasses : iconSclass ? [iconSclass] : undefined,
			tooltip = iconTooltips ? iconTooltips : iconTooltip ? [iconTooltip] : undefined;
		if (icon) {
			if (icon.length > 1) {
				let html = '<span class="z-icon-stack" aria-hidden="true">';
				for (let i = 0, icon_length = icon.length; i < icon_length; i++) {
					if (icon[i]) {
						html += '<i class="' + /*safe*/ zUtl.encodeXMLAttribute(icon[i]) + '"';
						if (tooltip?.[i]) {
							html += ' title="' + /*safe*/ zUtl.encodeXMLAttribute(tooltip[i]) + '"';
						}
						html += '></i>';
					}
				}
				html += '</span>';
				return html;
			} else {
				return '<i class="' + zUtl.encodeXMLAttribute(icon[0]) + '"' + (tooltip?.[0] ? ' title="' + zUtl.encodeXMLAttribute(tooltip[0]) + '"' : '') + ' aria-hidden="true"></i>';
			}
		}
		return '';
	}

	/**
	 * Returns the HTML of the label.
	 *
	 * A subclass overrides it to render the label differently, such as not encoding.
	 * @returns the label encoded with {@link zUtl.encodeXML}.
	 * @see {@link getLabel}
	 * @protected
	 */
	domLabel_(): string {
		return zUtl.encodeXML(this.getLabel());
	}

	/**
	 * Returns the HTML content of the image, the icon and the label, in this order and
	 * separated by a space. It is a fragment of HTML that you can use in the mold.
	 *
	 * A subclass overrides it to add its own markup around the parts.
	 * @returns the HTML content; `""` if there is none.
	 * @see {@link domImage_}
	 * @see {@link domIcon_}
	 * @see {@link domLabel_}
	 * @protected
	 */
	domContent_(): string {
		const labelHTML = this.domLabel_(),
			iconHTML = this.domIcon_(),
			imgHTML = this.domImage_();

		if (imgHTML) {
			if (iconHTML) {
				return imgHTML + ' ' + iconHTML + (labelHTML ? ' ' + labelHTML : '');
			} else {
				return labelHTML ? imgHTML + ' ' + labelHTML : imgHTML;
			}
		} else {
			return iconHTML ? labelHTML ? iconHTML + ' ' + labelHTML : iconHTML : labelHTML;
		}
	}

	/**
	 * Shows the hover image, if any, and then calls the super method.
	 * @param evt - the widget event.
	 */
	override doMouseOver_(evt: zk.Event): void {
		this._updateHoverImage(true);
		super.doMouseOver_(evt);
	}

	/**
	 * Restores the image, if there is a hover image, and then calls the super method.
	 * @param evt - the widget event.
	 */
	override doMouseOut_(evt: zk.Event): void {
		this._updateHoverImage();
		super.doMouseOut_(evt);
	}

	/**
	 * Returns the DOM node of the image: the first `img` element of the widget.
	 * The node is cached until {@link clearCache} is called.
	 * @returns the image node; `undefined` if there is no image or the widget is not
	 * bound.
	 */
	getImageNode(): HTMLImageElement | undefined {
		if (!this._eimg && this._image) {
			var n = this.$n();
			if (n) this._eimg = jq(n).find<HTMLImageElement>('img:first')[0];
		}
		return this._eimg;
	}

	/** @internal */
	_updateHoverImage(inHover?: boolean): void {
		var n = this.getImageNode(),
			img = inHover ? this._hoverImage : this._image;
		if (n && this._hoverImage) {
			if (jq.nodeName(n, 'img'))
				n.src = img!;
			else
				jq(n).css('background-image', 'url(' + img + ')');
		}
	}

	/**
	 * Clears the cached image node, and then calls the super method.
	 */
	override clearCache(): void {
		this._eimg = undefined;
		super.clearCache();
	}
}