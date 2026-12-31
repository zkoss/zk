/* DragOverUtl.ts

	Purpose:

	Description:

	History:
		Wed Dec 30 18:06:55 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The drag hover style shared by {@link zul.sel.Listcell} and {@link zul.sel.Treecell}.
 * @internal
 */
export var DragOverUtl = {
	/** Adds or removes `z-draggable-over` if the cell or its row is draggable; Firefox only. */
	toggle(cell: zul.sel.Listcell | zul.sel.Treecell, evt: zk.Event, over: boolean): void {
		var n = cell.$n();

		// ZK-2136: all children should apply -moz-user-select: none
		if (n && zk.gecko && (cell._draggable || cell.parent!._draggable)
			&& !jq.nodeName(evt.domTarget, 'input', 'textarea')) {
			jq(n).toggleClass('z-draggable-over', over); // Bug ZK-580
		}
	}
};
zul.sel.DragOverUtl = DragOverUtl;
