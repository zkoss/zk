/* EmptyUtl.ts

	Purpose:

	Description:

	History:
		Wed Dec 30 17:30:12 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
type EmptyMesh = zul.sel.Listbox | zul.grid.Grid;

/**
 * The empty message of {@link zul.sel.Listbox} and {@link zul.grid.Grid}; each widget passes its own
 * test for having items and the head whose columns the message spans.
 * @internal
 */
export var EmptyUtl = {
	/** Hides the empty body if the widget has items, and otherwise shows it across the columns of `head`. */
	fix(wgt: EmptyMesh, hasItems: boolean, head: zk.Widget | undefined): void {
		if (wgt.desktop) {
			var empty = wgt.$n_<HTMLTableCellElement>('empty'),
				colspan = 0;
			if (hasItems) {
				empty.style.display = 'none';
			} else {
				if (head) {
					for (var w = head.firstChild; w; w = w.nextSibling)
						colspan++;
				}
				empty.colSpan = colspan || 1;
				// ZK-2365 table cell needs the "display:table-cell" when colspan is enable.
				empty.style.display = 'table-cell';
			}
			wgt._updateEmptyBody();
		}
		wgt._shallFixEmpty = false;
	},
	setEmptyMessage(wgt: EmptyMesh, emptyMessage: string, opts?: Record<string, boolean>): void {
		const o = wgt._emptyMessage;
		wgt._emptyMessage = emptyMessage;

		if (o !== emptyMessage || opts?.force) {
			if (wgt.desktop) {
				var emptyContentDiv = jq(wgt.$n_('empty-content')),
					emptyContentClz = wgt.$s('emptybody-content');
				if (emptyMessage && emptyMessage.trim().length != 0)
					emptyContentDiv.addClass(emptyContentClz);
				else
					emptyContentDiv.removeClass(emptyContentClz);
				emptyContentDiv.text(emptyMessage);
				wgt._updateEmptyBody();
			}
		}
	},
	redrawEmpty(wgt: EmptyMesh, out: string[]): void {
		out.push('<tbody class="', wgt.$s('emptybody'), '"><tr><td id="',
			/*safe*/ wgt.uuid, '-empty" style="display:none">',
			'<div id="', /*safe*/ wgt.uuid, '-empty-content"');
		if (wgt._emptyMessage && wgt._emptyMessage.trim().length != 0)
			out.push('class="', wgt.$s('emptybody-content'), '"');
		out.push('>', zUtl.encodeXML(wgt._emptyMessage!), '</div></td></tr></tbody>');
	}
};
zul.mesh.EmptyUtl = EmptyUtl;
