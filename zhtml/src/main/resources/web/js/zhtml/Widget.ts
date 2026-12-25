/* Widget.ts

	Purpose:
		
	Description:
		
	History:
		Sun Jan  4 11:03:40     2009, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The base widget of the ZHTML components, which render plain HTML tags.
 *
 * When the server changes an attribute of a bound tag (such as `style`, `class` or
 * `value`), it sends a dynamic property, which {@link setDynamicProperty} applies to
 * the DOM element directly. The initial attributes arrive in the native HTML
 * (`prolog`/`epilog` via `renderProperties`, then {@link zk.Native}). The widget uses
 * the ID as the DOM ID without a UUID suffix
 * ({@link rawId} is `true`) and renders itself through {@link zk.Native}.
 */
@zk.WrapClass('zhtml.Widget')
export class Widget extends zk.Widget<HTMLInputElement> {
	override rawId = true;
	/** The class name (`zhtml.Widget`) */
	override className = 'zhtml.Widget';
	/** The widget name (`zhtml`) */
	override widgetName = 'zhtml';
	/** @internal */
	_defChecked?: boolean;
	/** @internal */
	_defValue?: string;

	/**
	 * Applies a dynamic property (an HTML attribute from the server) to the DOM element.
	 *
	 * Nothing happens if the widget is not bound to a DOM element yet.
	 * The special names are handled as follows; any other name is assigned
	 * to the property of the same name of the DOM element.
	 * - `checked`: checked unless `val` is `null`; the result is also the
	 * value the widget compares with when it fires `onCheck`.
	 * - `value`: the value of the element, also the one `onChange` compares with.
	 * - `style`: clears the inline styles and applies the given CSS text.
	 * - `class`: the class name of the element.
	 * - `disabled` and `readOnly`: `true` only if `val` is the string `'true'`.
	 * @param dynamicProperty - a pair of the property name and its value
	 * @returns this widget
	 */
	setDynamicProperty(dynamicProperty: [string, string]): this {
		var n = this.$n();
		if (n) {
			var nm = dynamicProperty[0], val = dynamicProperty[1];
			switch (nm) {
			case 'checked':
				n.checked = this._defChecked = val != null;
				break;
			case 'value':
				n.value = this._defValue = val;
				break;
			case 'style':
				zk(n).clearStyles().jq.css(jq.parseStyle(val));
				break;
			case 'class':
				n.className = val;
				break;
			case 'disabled':
			case 'readOnly':
				n[nm] = 'true' == val;
				break;
			default:
				(n as unknown as Record<string, unknown>)[nm] = val;
			}
		}
		return this;
	}

	/**
	 * Handles a click on the DOM element.
	 *
	 * For a tag other than `INPUT`, it delegates to the super method, so the click is
	 * fired and propagated to the parent as usual. For an enabled `INPUT`, a checkbox or
	 * radio fires `onCheck` first if its checked state differs from the last known one,
	 * then the click is fired ({@link fireX}) without propagating to the parent.
	 * A disabled `INPUT` ignores the click.
	 * @param wevt - the widget event of the click
	 */
	override doClick_(wevt: zk.Event): void {
		var n = this.$n();
		if (n) {
			if (n.tagName != 'INPUT')
				super.doClick_(wevt);
			else if (!n.disabled) {
				if (n.type == 'checkbox' || n.type == 'radio')
					this._doCheck();
					//continue to fire onClick_ for backward compatibility
				this.fireX(wevt); //no propagation
			}
		}
	}

	/** @internal */
	_doCheck(): void {
		var n = this.$n();
		if (n) {
			var val = n.checked;
			if (val != this._defChecked) {
				this._defChecked = val;
				this.fire('onCheck', val);
			}
		}
	}

	/**
	 * Renders the tag with {@link zk.Native}, from the native HTML sent by the server.
	 * @param out - the array to which the HTML fragments are appended
	 */
	override redraw(out: string[]): void {
		return zk.Native.$redraw.call(this, out);
	}
}