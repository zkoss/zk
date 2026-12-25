/* Treechildren.ts

	Purpose:

	Description:

	History:
		Wed Jun 10 15:32:40     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _prevsib(child: zul.sel.Treeitem): zul.sel.Treeitem | undefined {
	const p = child.parent;
	if (p && p.lastChild == child)
		return child.previousSibling;
	return undefined;
}
function _fixOnAdd(oldsib: zul.sel.Treeitem | undefined, child: zul.sel.Treeitem, ignoreDom?: boolean): void {
	if (!ignoreDom) {
		if (oldsib) oldsib._syncIcon();
		const p = child.parent, q = child.previousSibling;
		if (p && p.lastChild == child && q)
			q._syncIcon();
	}
}

function _syncFrozen(wgt: zul.sel.Treechildren): void {
	var tree = wgt.getTree(),
		frozen: zul.mesh.Frozen | undefined;
	if (tree?._nativebar && (frozen = tree.frozen))
		frozen._syncFrozen();
}

/**
 * The container of the {@link Treeitem} of a {@link Tree} (the top-level items) or
 * of a {@link Treeitem} (its child items). It is not a real DOM element.
 */
@zk.WrapClass('zul.sel.Treechildren')
export class Treechildren extends zul.Widget {
	override parent?: zul.sel.Tree | zul.sel.Treeitem;
	override firstChild?: zul.sel.Treeitem;
	override lastChild?: zul.sel.Treeitem;
	override nextSibling?: zul.sel.Treerow | zul.sel.Treechildren;
	override previousSibling?: zul.sel.Treerow | zul.sel.Treechildren;

	/**
	 * Binds the widget and, after the rendering, synchronizes the frozen columns if
	 * the tree has them and uses the native scrollbar.
	 */
	override bind_(desktop: zk.Desktop | undefined, skipper: zk.Skipper | undefined, after: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		zWatch.listen({ onResponse: this });

		after.push(() => _syncFrozen(this));
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		zWatch.unlisten({ onResponse: this });
		super.unbind_(skipper, after, keepRod);
	}

	/** Re-sizes the tree after the server's response if it has frozen columns. */
	onResponse(): void {
		if (this.desktop) {
			var tree = this.getTree();
			if (tree?.frozen) {
				tree._shallSyncFrozen = true;
				tree.onSize();
			}
		}
	}

	/**
	 * @returns the {@link Tree} instance containing this element, or `undefined` if
	 * it is not attached to one.
	 */
	getTree(): zul.sel.Tree | undefined {
		return this.isTopmost() ? this.parent as zul.sel.Tree : this.parent ? (this.parent as zul.sel.Treeitem).getTree() : undefined;
	}

	/**
	 * @returns the {@link Treerow} that is associated with
	 * this treechildren (the row of its parent item), or `undefined` if no such
	 * treerow, e.g. for the top-level treechildren.
	 */
	getLinkedTreerow(): zul.sel.Treerow | undefined {
		// optimised to assume the tree doesn't have treerow property
		return this.parent ? (this.parent as zul.sel.Treeitem).treerow : undefined;
	}

	/**
	 * @returns whether this treechildren is topmost.
	 * @since 5.0.6
	 */
	isTopmost(): boolean {
		// null/undefined can only be instanceof null/undefined, respectively
		return this.parent instanceof zul.sel.Tree;
	}

	/** @returns always `false`: it has no DOM element of its own. */
	override isRealElement(): boolean {
		return false; // fixed for ZK Client selector issue
	}

	/**
	 * Inserts the item and refreshes the tree lines of the neighbors.
	 * @param child - the item to insert
	 * @param sibling - the item to insert before; append if omitted
	 * @param ignoreDom - whether to skip the DOM update
	 * @returns whether the item was inserted.
	 */
	override insertBefore(child: zul.sel.Treeitem, sibling?: zk.Widget, ignoreDom?: boolean): boolean {
		var oldsib = _prevsib(child);
		if (super.insertBefore(child, sibling, ignoreDom)) {
			_fixOnAdd(oldsib, child, ignoreDom);
			return true;
		}
		return false;
	}

	/**
	 * Appends the item and refreshes the tree lines of the neighbors.
	 * @param child - the item to append
	 * @param ignoreDom - whether to skip the DOM update
	 * @returns whether the item was appended.
	 */
	override appendChild(child: zul.sel.Treeitem, ignoreDom?: boolean): boolean {
		var oldsib = _prevsib(child);
		if (super.appendChild(child, ignoreDom)) {
			if (!this.insertingBefore_)
				_fixOnAdd(oldsib, child, ignoreDom);
			return true;
		}
		return false;
	}

	override insertChildHTML_(child: zk.Widget, before_?: zk.Widget, desktop?: zk.Desktop): void {
		var ben: HTMLElement | undefined,
			isTopmost = this.isTopmost(),
			before: zk.Widget | HTMLElement | undefined = before_;
		if (before)
			before = before.$n() ? before.getFirstNode_() : undefined; //Bug ZK-1424: fine tune performance when open with rod
		if (!before && !isTopmost)
			ben = this.getCaveNode() ?? this.parent!.getCaveNode();

		if (before)
			jq(before).before(/*safe*/ child.redrawHTML_());
		else if (ben)
			jq(ben).after(/*safe*/child.redrawHTML_());
		else {
			if (isTopmost)
				jq(this.parent!.$n_('rows')).append(/*safe*/child.redrawHTML_());
			else
				jq(this).append(/*safe*/child.redrawHTML_());
		}
		child.bind(desktop);
	}

	override getCaveNode(): HTMLElement | undefined {
		for (var w = this.lastChild; w; w = w.previousSibling) {
			let cn = w.getCaveNode();
			if (cn) {
				// Bug 2909820
				if (w.treechildren) {
					const _cn = w.treechildren.getCaveNode();
					if (_cn)
						cn = _cn;
				}
				return cn;
			}
		}
		return undefined;
	}

	/**
	 * Returns whether it is visible, which also needs every ancestor item to be open.
	 * @param opts - the options
	 */
	override isRealVisible(opts?: zk.RealVisibleOptions): boolean {
		return !!this._isRealVisible() && super.isRealVisible(opts);
	}

	/** @internal */
	_isRealVisible(): boolean {
		const p = this.parent as zul.sel.Treeitem | undefined;
		return this.isVisible() && !!(this.isTopmost() || (p?.isOpen() && p._isRealVisible()));
	}

	/**
	 * Returns all descending {@link Treeitem} (children's children and so on), in
	 * display order. The performance of this method is no good for a large tree.
	 * @param items - the array to append to; a new one is created if omitted
	 * @param opts - `skipHidden` to skip the invisible items and the items of closed
	 * parents
	 * @returns the array of items.
	 */
	getItems(items?: zul.sel.Treeitem[], opts?: { skipHidden?: boolean }): zul.sel.Treeitem[] {
		items = items ?? [];
		var skiphd = opts?.skipHidden;
		for (var w = this.firstChild; w; w = w.nextSibling)
			if (!skiphd || w.isVisible()) {
				items.push(w);
				if (w.treechildren && (!skiphd || w.isOpen()))
					w.treechildren.getItems(items, opts);
			}
		return items;
	}

	/**
	 * Returns the number of child {@link Treeitem} including all descendants, the
	 * same as the length of {@link getItems}. The performance is no good for a large
	 * tree.
	 * @param opts - `skipHidden` to skip the invisible items and the items of closed
	 * parents
	 * @returns the number of items.
	 */
	getItemCount(opts?: { skipHidden?: boolean }): number {
		var sz = 0,
			skiphd = opts?.skipHidden;
		for (var w = this.firstChild; w; w = w.nextSibling)
			if (!skiphd || w.isVisible()) {
				sz++;
				if (w.treechildren && (!skiphd || w.isOpen()))
					sz += w.treechildren.getItemCount(opts);
			}
		return sz;
	}

	/**
	 * Tells the old and the new tree that this treechildren leaves or joins, so as to
	 * maintain their selection.
	 * @param newParent - the new parent; omitted if it is detached
	 */
	override beforeParentChanged_(newParent?: zul.sel.Tree | zul.sel.Treeitem): void {
		var oldtree = this.getTree();
		if (oldtree)
			oldtree._onTreechildrenRemoved(this);

		if (newParent) {
			var tree = newParent instanceof zul.sel.Tree ? newParent : newParent.getTree();
			if (tree) tree._onTreechildrenAdded(this);
		}
		super.beforeParentChanged_(newParent);
	}

	override removeHTML_(n: HTMLElement | HTMLElement[]): void {
		for (var w = this.firstChild; w; w = w.nextSibling) {
			const cn = w.$n();
			if (cn)
				w.removeHTML_(cn);
		}
		super.removeHTML_(n);
	}

	override getOldWidget_(n: HTMLElement | string): zk.Widget | undefined {
		var old = super.getOldWidget_(n);
		if (old && old instanceof zul.sel.Treerow) {
			var ti = old.parent;
			if (ti)
				return ti.treechildren;
			return undefined;
		}
		return old;
	}

	/**
	 * Returns the DOM element: the `rows` element of the tree if it is topmost,
	 * otherwise the one of the first child item.
	 * @param nm - the sub-name of the element
	 * @returns the element, or `undefined` if not available.
	 */
	// FIXME: make this generic? Note that its super method is generic.
	override $n<T extends HTMLElement>(nm?: string): T | undefined {
		if (this.isTopmost()) {
			return this.getTree()!.$n('rows');
		}
		// to support @treechildren selector on zk.Widget.$(),
		// the original implementation may not work properly, because
		// its firstChild.$n() may not exists (in ROD case) but itself does, so
		// we use parent.$n() instead here to prevent this issue, and from the
		// other part of the implementation in Treechildren.js seems not to
		// depend on this.$n() if isTopmost() is returned with false
		return this.firstChild ? (nm ? this.firstChild.$n(nm) : this.firstChild.$n()) as T : undefined;
	}

	override replaceWidget(newwgt: zul.sel.Treechildren, skipper?: zk.Skipper): void {
		while (this.firstChild != this.lastChild)
			this.lastChild!.detach();

		this.firstChild?.treechildren?.detach();

		zul.sel.Treeitem._syncSelItems(this, newwgt);

		super.replaceWidget(newwgt, skipper);
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (this.desktop)
			this.getTree()!._syncSize();
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (this.desktop)
			this.getTree()!._syncSize();
	}

	override replaceChildHTML_(child: zk.Widget, n: HTMLElement | string, desktop?: zk.Desktop, skipper?: zk.Skipper, _trim_?: boolean): void {
		var oldwgt = child.getOldWidget_(n);
		if (oldwgt) oldwgt.unbind(skipper); //unbind first (w/o removal)
		else if (this.shallChildROD_(child))
			(this.$class as typeof Treechildren)._unbindrod(child); //possible (e.g., Errorbox: jq().replaceWith)
		jq(n).replaceWith(/*safe*/ child.redrawHTML_(skipper, _trim_));
		child.bind(desktop, skipper);
	}

	/**
	 * Returns the last item that is visible in the tree.
	 * @returns the item, or `undefined` if there is none.
	 * @internal
	 */
	getLastVisibleItem_(): zul.sel.Treeitem | undefined {
		for (let w = this.lastChild; w; w = w.previousSibling) {
			if (w._isVisibleInTree()) return w;
		}
		return undefined;
	}
}