/* Tab.ts

{{IS_NOTE
	Purpose:

	Description:

	History:
		Fri Jan 23 10:32:51 TST 2009, Created by Flyworld
}}IS_NOTE

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
// ZK-886, called by unbind_ and rerender
// this._oldId used in tab.js
// this.$n() will be cleared during rerender
// but LinkedPanel.firstChild will not,
// the condition LinkedPanel.firstChild != this.$n()
// will get the wrong result
// delete it later for the invalidate() case
function _logId(wgt: zul.tab.Tab): void {
	if (!wgt._oldId) {
		wgt._oldId = wgt.uuid;
		setTimeout(function () {
			delete wgt._oldId;
		}, 0);
	}
}
/**
 * A tab of a {@link Tabbox}, showing a label and an image. Its parent must be a
 * {@link Tabs}; the n-th tab is linked to the n-th {@link Tabpanel}
 * ({@link getLinkedPanel}), which is shown while the tab is selected.
 *
 * Events: `onSelect` when the user selects the tab, and `onClose` when the user
 * clicks its close button ({@link setClosable}).
 *
 * The default {@link getZclass} is `z-tab`.
 */
@zk.WrapClass('zul.tab.Tab')
export class Tab extends zul.LabelImageWidget implements zul.LabelImageWidgetWithDisable {
	override parent!: zul.tab.Tabs | undefined;

	/** @internal */
	_oldId?: string;
	/** @internal */
	_closable?: boolean;
	/** @internal */
	_disabled?: boolean;

	/**
	 * Constructs a tab. It listens to its own `onClose` event with the lowest
	 * priority, so that {@link onClose} runs after the other client listeners.
	 */
	constructor() {
		super(); // FIXME: params?
		this.listen({ onClose: this }, -1000);
	}

	/**
	 * Returns whether this tab is closable. If closable, a close button is displayed
	 * and the `onClose` event is sent if an user clicks the button, unless the tab
	 * is disabled.
	 * @returns whether this tab is closable
	 * @defaultValue `false`
	 */
	isClosable(): boolean {
		return !!this._closable;
	}

	/**
	 * Sets whether this tab is closable. The tab is redrawn if it changed.
	 * @param closable - whether this tab is closable
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see isClosable
	 */
	setClosable(closable: boolean, opts?: Record<string, boolean>): this {
		const o = this._closable;
		this._closable = closable;

		if (o !== closable || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the image URI of this tab.
	 * @returns the URI of the image, or `undefined` if none
	 */
	override getImage(): string | undefined {
		return this._image;
	}

	/**
	 * Sets the image URI of this tab. The tab is redrawn if it changed.
	 * @param image - the URI of the image, or `undefined` or empty for none
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see getImage
	 */
	override setImage(image: string, opts?: Record<string, boolean>): this {
		const o = this._image;
		this._image = image;

		if (o !== image || opts?.force) {
			if (image && this._preloadImage) zUtl.loadImage(image);
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether this tab is disabled. The user can neither select nor
	 * close a disabled tab, but the application still can.
	 * @returns whether this tab is disabled
	 * @defaultValue `false`
	 */
	isDisabled(): boolean {
		return !!this._disabled;
	}

	/**
	 * Sets whether this tab is disabled. If a tab is disabled, then it can't
	 * be selected or closed by user, but it still can be controlled by server
	 * side program. The tab is redrawn if it changed.
	 * @param disabled - whether this tab is disabled
	 * @param opts - set `force` to `true` to redraw even if the value is unchanged
	 * @returns this widget
	 * @see isDisabled
	 */
	setDisabled(disabled: boolean, opts?: Record<string, boolean>): this {
		const o = this._disabled;
		this._disabled = disabled;

		if (o !== disabled || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether this tab is selected, i.e., it is the selected tab of its
	 * tabbox.
	 * @returns whether this tab is selected, `false` if it is not in a tabbox
	 */
	isSelected(): boolean {
		const tabbox = this.getTabbox();
		return tabbox?.getSelectedTab() == this;
	}

	/**
	 * Selects this tab, with {@link Tabbox.setSelectedTab}, which deselects the
	 * previously selected tab. `false` does nothing: select another tab instead.
	 * It does nothing if this tab is not in a tabbox.
	 * @param selected - `true` to select this tab
	 * @param fromServer - whether the call comes from the server, so that no
	 * `onSelect` event is sent back
	 * @returns this widget
	 * @see isSelected
	 */
	setSelected(selected: boolean, fromServer?: boolean): this {
		const tabbox = this.getTabbox();
		if (tabbox && selected) {
			tabbox.setSelectedTab(this, fromServer);
		}
		return this;
	}

	/**
	 * Returns the tabbox that owns this component.
	 * @returns the tabbox, or `undefined` if this tab is not in one
	 */
	getTabbox(): zul.tab.Tabbox | undefined {
		return this.parent ? this.parent.parent : undefined;
	}

	/**
	 * Returns the index of this tab.
	 * @returns the index of this tab among the tabs, or -1 if it doesn't belong to
	 * any tabs
	 */
	getIndex(): number {
		return this.getChildIndex();
	}

	/**
	 * Returns the tab panel at the same index as this tab.
	 * @returns the linked tab panel, or `undefined` if there is none
	 */
	getLinkedPanel(): zul.tab.Tabpanel | undefined {
		return this.getTabbox()?.getTabpanels()?.getChildAt<zul.tab.Tabpanel>(this.getIndex());
	}

	/** @internal */
	_doCloseClick(evt: zk.Event): void {
		if (!this._disabled) {
			this.fire('onClose');
			evt.stop();
		}
	}

	/** @internal */
	_sel(toSel: boolean, notify?: boolean): void {
		const tabbox = this.getTabbox();

		/* ZK-1441
		 * If tabbox is animating (end-user click different tabs quickly), ignore this action.
		 */
		if (!tabbox || tabbox._animating) return;

		const panel = this.getLinkedPanel(),
			inAccordion = tabbox.inAccordionMold();

		if (toSel) {
			const ps = tabbox.tabpanels;
			if (ps) {
				if (ps._selPnl && ps._selPnl != panel) ps._selPnl._sel(false, inAccordion);
				ps._selPnl = panel; //stored in tabpanels
			}
			tabbox._selTab = this;
		}

		if (!this.desktop) return;

		if (toSel)
			jq(this).addClass(this.$s('selected'));
		else
			jq(this).removeClass(this.$s('selected'));

		if (panel?.isVisible()) //Bug ZK-1618: not show tabpanel if visible is false
			panel._sel(toSel, true);

		if (!inAccordion) {
			this.parent?._fixWidth(toSel); //ZK-2810: don't set height to tabbox when deselect
		}

		if (toSel) {
			if (tabbox.isVertical())
				this.parent?._scrollcheck('vsel', this);
			else if (!tabbox.inAccordionMold())
				this.parent?._scrollcheck('sel', this);
		}

		if (notify)
			this.fire('onSelect', { items: [this], reference: this });
	}

	/**
	 * Sets the height of this tab, and re-calculates the height of the tab bar.
	 * @param height - the height, such as `"50px"`
	 * @returns this widget
	 */
	override setHeight(height: string | undefined): this {
		super.setHeight(height);
		if (this.desktop) {
			this._calcHgh();
			zUtl.fireSized(this.parent!);
		}
		return this;
	}

	/**
	 * Sets the width of this tab, and re-sizes the tabs. Unlike the server, the client
	 * does not reject it if the tabbox is vertical.
	 * @param width - the width, such as `"100px"`
	 * @returns this widget
	 */
	override setWidth(width: string | undefined): this {
		super.setWidth(width);
		if (this.desktop)
			zUtl.fireSized(this.parent!);
		return this;
	}

	/** @internal */
	_calcHgh(): void {
		const tabbox = this.getTabbox()!;

		if (!tabbox.isVertical()) {
			const r = tabbox.$n('right'),
				l = tabbox.$n('left'),
				tb = tabbox.toolbar?.$n(),
				tabs = tabbox.tabs!.$n(),
				hgh = jq.px0(tabs ? tabs.offsetHeight : 0);

			if (r && l) {
				r.style.height = l.style.height = hgh;
			}
			if (tb) {
				tb.style.height = hgh;
			}
		}
	}

	/**
	 * Selects this tab when it is clicked, unless it is disabled or the tabbox is
	 * animating, then lets the base class handle the event.
	 * @param evt - the click event
	 * @param popupOnly - whether to handle only the `popup` of the widget
	 * @protected
	 */
	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		if (this._disabled) return;
		/* ZK-1441
		 * If tabbox is animating (end-user click different tabs quickly), ignore this action.
		 */
		if (this.getTabbox()?._animating) return;
		this.setSelected(true);
		super.doClick_(evt, popupOnly);
	}

	/**
	 * Adds the style classes `z-tab-disabled` and `z-tab-selected` for a disabled
	 * and a selected tab.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		let sclsHTML = super.domClass_(no);
		if (!no || !no.zclass) {
			if (this.isDisabled()) sclsHTML += ' ' + this.$s('disabled');
			if (this.isSelected()) sclsHTML += ' ' + this.$s('selected');
		}
		return sclsHTML;
	}

	/**
	 * Returns the HTML content of the tab: the image, the icon and the encoded
	 * label (a blank if there is none).
	 * @returns the HTML content
	 * @protected
	 */
	override domContent_(): string {
		let label = zUtl.encodeXML(this.getLabel()),
			img = this.getImage();
		const /*safe*/ iconSclass = this.domIcon_();

		if (!label) label = '&nbsp;';
		if (!img && !iconSclass) return label;
		if (!img) {
			img = iconSclass;
		} else
			/*safe*/ img = '<img src="' + zUtl.encodeXMLAttribute(img) + '" class="' + this.$s('image') + '" alt="" aria-hidden="true"/>'
				+ (iconSclass ? ' ' + /*safe*/ iconSclass : '');
		return label ? img + ' ' + label : img;
	}

	/**
	 * Sets the vertical flex. A tab supports only `"min"`: any other value cancels
	 * the flex.
	 * @param vflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setVflex(vflex: boolean | string | undefined): this {
		if (vflex != 'min') vflex = false;
		return super.setVflex(vflex);
	}

	/**
	 * Sets the horizontal flex. A tab supports only `"min"`: any other value cancels
	 * the flex.
	 * @param hflex - `"min"`, or anything else to cancel the flex
	 * @returns this widget
	 */
	//bug #3014664
	override setHflex(hflex: boolean | string | undefined): this {
		if (hflex != 'min') hflex = false;
		return super.setHflex(hflex);
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		const closebtn = this.isClosable() ? this.$n('cls') : undefined;
		if (closebtn) {
			this.domListen_(closebtn, 'onClick', '_doCloseClick');
		}
		if (this.getHeight())
			this._calcHgh();

		//ZK-3016 make sure parent always do scrollCheck on child bind
		this.parent!._shallCheck = true;
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		const closebtn = this.$n('cls');
		// ZK-886
		_logId(this);
		if (closebtn) {
			this.domUnlisten_(closebtn, 'onClick', '_doCloseClick');
		}
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Re-sizes the tabbox when a tab of an accordion is closed. The event is sent to
	 * the server afterwards, which removes the tab.
	 */
	onClose(): void {
		if (this.getTabbox()!.inAccordionMold()) {
			this.getTabbox()!._syncSize();
		}
	}

	/**
	 * Draws the placeholder of the tab (an `li`, or a `div` in an accordion)
	 * while its content is not rendered yet.
	 * @protected
	 */
	override deferRedrawHTML_(out: string[]): void {
		const tag = this.getTabbox()!.inAccordionMold() ? 'div' : 'li';
		out.push(`<${tag} ${this.domAttrs_({ domClass: true })} class="z-renderdefer"></${tag}>`);
	}

	/**
	 * Redraws this tab.
	 * @param skipper - the skipper, or the timeout in milliseconds
	 * @returns this widget
	 */
	override rerender(skipper?: number | zk.Skipper): this {
		// ZK-886
		if (this.desktop)
			_logId(this);
		super.rerender(skipper);
		return this;
	}

	/**
	 * Draws the content of the tab: a `span` holding the image, the icon and the
	 * label. It is called by the `tab` mold.
	 * @param out - an array to append the HTML to
	 * @internal
	 */
	contentRenderer_(out: string[]): void {
		out.push(`<span id="${this.uuid}-cnt" class="${this.$s('text')}">`, this.domContent_(), '</span>');
	}
}
/**
 * The renderer used to render a {@link Tab}.
 * It is designed to be overridden.
 * @since 5.0.5
 */
export var TabRenderer = {
	/**
	 * Returns whether the tab requires a frame to be rendered. Nothing in
	 * ZK calls it for a tab.
	 * @returns `false`
	 */
	isFrameRequired(): boolean {
		return false;
	}
};
zul.tab.TabRenderer = TabRenderer;