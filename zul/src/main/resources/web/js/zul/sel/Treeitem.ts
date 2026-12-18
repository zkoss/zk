/* Treeitem.ts

	Purpose:

	Description:

	History:
		Wed Jun 10 15:32:43     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _closed(treechildren: zul.sel.Treechildren | undefined): boolean {
	interface WidgetWithOpen extends zk.Widget {
		isOpen?(): boolean;
	}
	for (let ti: WidgetWithOpen | undefined = treechildren; ti && !(ti instanceof zul.sel.Tree); ti = ti.parent)
		if (ti.isOpen && !ti.isOpen())
			return true;
	return false;
}

function _rmSelItemsDown(items: zul.sel.Treeitem[], wgt: zul.sel.Treeitem): void {
	if (wgt.isSelected())
		items.$remove(wgt);
	for (let w = wgt.treechildren?.firstChild; w && items.length; w = w.nextSibling)
		_rmSelItemsDown(items, w);
}
function _addSelItemsDown(items: zul.sel.Treeitem[], wgt: zul.sel.Treeitem): void {
	if (wgt.isSelected())
		items.push(wgt);
	for (let w = wgt.treechildren?.firstChild; w; w = w.nextSibling)
		_addSelItemsDown(items, w);
}

function _showDOM(wgt: zul.sel.Treeitem, visible: boolean): void {
	const n = wgt.$n();
	if (n)
		n.style.display = visible ? '' : 'none';
	for (let w = wgt.treechildren?.firstChild; w; w = w.nextSibling)
		if (w._visible && w._open) // optimized, need to recurse only if open and visible
			_showDOM(w, visible);
}

function _getTreePath(tree: zul.sel.Tree | undefined, node: zul.sel.Treeitem | undefined): number[] {
	const paths: number[] = [];
	for (let p: zk.Widget | undefined = node; p && p instanceof zul.sel.Treeitem; p = p.parent!.parent)
		paths.unshift(p.getChildIndex());
	return paths;
}

// return -1 if thisPath is before itemPath,
// return 1 if thisPath is after itemPath,
function _compareTreePath(thisPath: number[], itemPath: number[]): 1 | -1 {
	var depth = 0;
	while (true) {
		if (thisPath[depth] < itemPath[depth]) {
			return -1;
		} else if (thisPath[depth] > itemPath[depth]) {
			return 1;
		} else if (thisPath[depth] == itemPath[depth]) {
			if (thisPath[depth] == undefined) //just in case, it should never be run into this line.
				break;
			depth++;
			continue;
		} else {
			if (thisPath[depth] == undefined) { // shorter is at before
				return -1;
			} else {
				return 1;
			}
		}
	}
	return 1;
}

/**
 * A treeitem: an item of a {@link Tree}, which holds a {@link Treerow} and, to
 * make it a container, a {@link Treechildren} of its child items. It is not
 * rendered itself; its row is.
 *
 * Events:
 * - `onOpen` is sent when a tree item is opened or closed by user.
 * - `onDoubleClick` is sent when user double-clicks the treeitem.
 * - `onRightClick` is sent when user right-clicks the treeitem.
 */
@zk.WrapClass('zul.sel.Treeitem')
export class Treeitem extends zul.sel.ItemWidget {
	override parent!: zul.sel.Treechildren | undefined;
	override firstChild!: zul.sel.Treerow | zul.sel.Treechildren | undefined;
	override lastChild!: zul.sel.Treerow | zul.sel.Treechildren | undefined;
	override nextSibling!: zul.sel.Treeitem | undefined;
	override previousSibling!: zul.sel.Treeitem | undefined;

	/** @internal */
	_open = true;
	/** The {@link Treerow} child, or `undefined` if there is none. */
	treerow?: zul.sel.Treerow | undefined;
	/** The {@link Treechildren} child, or `undefined` if the item is not a container. */
	treechildren?: zul.sel.Treechildren | undefined;

	/**
	 * @returns whether this container is open.
	 * @defaultValue `true`.
	 */
	isOpen(): boolean {
		return this._open;
	}

	/**
	 * Sets whether this container is open. If its open icon is rendered and no
	 * ancestor is closed, its children are shown or hidden, `onOpen` is sent (unless
	 * the change comes from the server; immediately in the paging mold, with a model
	 * or when the item has an `onOpen` listener, deferred otherwise), and the tree is
	 * re-sized.
	 * Otherwise only the icon and the state change.
	 * @param open - whether this container is open
	 * @param fromServer - whether the change comes from the server, so no `onOpen`
	 * is fired
	 * @param opts - `force` to apply the change even if the value is unchanged
	 * @see {@link isOpen}
	 */
	setOpen(open: boolean, fromServer?: boolean, opts?: Record<string, boolean>): this {
		const o = this._open;
		this._open = open;

		if (o !== open || opts?.force) {
			var img = this.$n('open'),
				icon = this.$n('icon');
			if (!img || _closed(this.parent)) {
				if (icon) {
					// B65-ZK-1609: Tree close/open icon is not correct after calling clearOpen and reopen a node
					var cn = icon.className;
					icon.className = open ?
						cn.replace('-right', '-down').replace('-close', '-open') :
						cn.replace('-down', '-right').replace('-open', '-close');
				}
				return this;
			}

			// (just in case)
			if (icon) {
				var cn = icon.className;
				icon.className = open ?
					cn.replace('-right', '-down').replace('-close', '-open') :
					cn.replace('-down', '-right').replace('-open', '-close');
			}

			var tree = this.getTree(),
				ebodytbl = tree ? tree.ebodytbl : undefined,
				oldwd = ebodytbl ? ebodytbl.clientWidth : 0; // ebodytbl shall not be null

			if (!open)
				zWatch.fireDown('onHide', this);

			// For B100-ZK-5476, the onOpen should be sent before onDataLoading, which is in side this._showKids.
			if (tree) {
				if (!fromServer)
					this.fire('onOpen', {open: open},
						{toServer: tree.inPagingMold() || tree.isModel()});
			}

			this._showKids(open);
			if (open) {
				zUtl.fireShown(this);
				tree!._updHeaderCM();
			}
			if (tree) {
				tree._sizeOnOpen();

				tree._syncFocus(this);

				if (ebodytbl) {
					tree._fixhdwcnt = tree._fixhdwcnt || 0;
					if (!tree._fixhdwcnt++)
						tree._fixhdoldwd = oldwd;
					setTimeout(function () {
						if (!--tree!._fixhdwcnt!
								&& tree!.$n()
								&& (tree!._fixhdoldwd != ebodytbl!.clientWidth))
							tree!._calcSize();
					}, 250);
				}
			}
		}

		return this;
	}

	/** @internal */
	_showKids(open: boolean): void {
		var tc = this.treechildren;
		if (tc)
			for (var w = tc.firstChild, vi = tc._isRealVisible(); w; w = w.nextSibling) {
				var n = w.$n();
				if (n)
					n.style.display = vi && w.isVisible() && open ? '' : 'none';
				if (w.isOpen())
					w._showKids(open);
			}
	}

	/** @returns always `false`: the rows of a tree are not striped. */
	override isStripeable_(): boolean {
		return false;
	}

	/**
	 * @returns the mesh widget, i.e. the {@link Tree}, or `undefined` if it is not
	 * attached to one.
	 */
	override getMeshWidget(): zul.sel.Tree | undefined {
		return this.parent ? this.parent.getTree() : undefined;
	}

	/**
	 * The same as {@link getMeshWidget}.
	 * @returns the {@link Tree}.
	 */
	getTree = Treeitem.prototype.getMeshWidget;

	/** @returns the style class of its row; it is not used, since the item has no DOM. */
	override getZclass(): string {
		// NOTE: Dead code. Treeitem is not rendered. A treerow is rendered instead,
		// so this function will not be called.
		if (this.treerow) return this.treerow.getZclass();
		return '';
	}

	/**
	 * Returns the DOM element of its {@link Treerow}, since the item has none of its
	 * own.
	 * @param nm - the sub-name of the element
	 * @returns the element, or `undefined` if there is no row.
	 */
	override $n(): HTMLTableRowElement | undefined
	override $n(nm?: string): HTMLElement | undefined
	override $n(nm?: string): HTMLElement | undefined {
		if (this.treerow)
			return nm ? this.treerow.$n(nm) : this.treerow.$n() || jq(this.treerow.uuid, zk)[0];
		return undefined;
	}

	/**
	 * @returns whether the element is to act as a container
	 * which can have child elements, i.e. it has a {@link Treechildren}.
	 */
	isContainer(): boolean {
		return this.treechildren != null;
	}

	/**
	 * @returns whether this element contains no child items.
	 */
	isEmpty(): boolean {
		return !this.treechildren || !this.treechildren.nChildren;
	}

	/**
	 * @returns the level of this item. The top-level item is level 0.
	 */
	getLevel(): number {
		var level = 0;
		for (var item: zul.sel.Tree | zul.sel.Treeitem | undefined = this; ; ++level) {
			if (!item.parent)
				break;

			item = item.parent.parent;
			if (!item || item instanceof zul.sel.Tree)
				break;
		}
		return level;
	}

	/**
	 * @returns the label of the first {@link Treecell} it contains, or `undefined`
	 * if no such cell.
	 */
	override getLabel(): string | undefined {
		var cell = this.getFirstCell();
		return cell ? cell.getLabel() : undefined;
	}

	/**
	 * Sets the label of the {@link Treecell} it contains.
	 * If it is not created, we automatically create it.
	 * @param label - the label
	 */
	setLabel(label: string): this {
		this._autoFirstCell().setLabel(label);
		return this;
	}

	/**
	 * @returns the first treecell, or `undefined` if there is no row or cell.
	 */
	getFirstCell(): zul.sel.Treecell | undefined {
		return this.treerow ? this.treerow.firstChild : undefined;
	}

	/** @internal */
	_autoFirstCell(): zul.sel.Treecell {
		if (!this.treerow)
			this.appendChild(new zul.sel.Treerow());

		var cell = this.treerow!.firstChild;
		if (!cell) {
			cell = new zul.sel.Treecell();
			this.treerow!.appendChild(cell);
		}
		return cell;
	}

	/**
	 * @returns the image of the first {@link Treecell} it contains, or `undefined`
	 * if no such cell.
	 */
	getImage(): string | undefined {
		var cell = this.getFirstCell();
		return cell ? cell.getImage() : undefined;
	}

	/**
	 * Sets the image of the {@link Treecell} it contains.
	 * If it is not created, we automatically create it.
	 * @param image - the URI of the image
	 */
	setImage(image: string): this {
		this._autoFirstCell().setImage(image);
		return this;
	}

	/**
	 * @returns the parent tree item,
	 * or `undefined` if this item is already the top level of the tree.
	 * The parent tree item is actually the grandparent if any.
	 */
	getParentItem(): zul.sel.Treeitem | undefined {
		const p = this.parent?.parent; // null/undefined are not instances of any Object
		return p instanceof zul.sel.Treeitem ? p : undefined;
	}

	/** @internal */
	_isRealVisible(): boolean {
		const p = this.parent;
		return this.isVisible() && !!p && p._isRealVisible();
	}

	/** @internal */
	_isVisibleInTree(): boolean {
		// used by Treecell#_isLastVisibleChild
		if (!this.isVisible())
			return false;
		var c = this.parent,
			p: zul.sel.Tree | zul.sel.Treeitem | undefined;
		if (!c || !c.isVisible() || !(p = c.parent))
			return false;
		if (p instanceof zul.sel.Tree)
			return true;
		return p._isVisibleInTree(); // timing issue, does not concern open state
	}

	/**
	 * Shows or hides the item, its row and its descendants in the DOM.
	 * @param visible - whether to show the item
	 */
	override setVisible(visible: boolean): this {
		if (this.isVisible() != visible) {
			super.setVisible(visible);
			if (this.treerow) this.treerow.setVisible(visible);
			// Bug: B50-3293724
			_showDOM(this, this._isRealVisible());
		}
		return this;
	}

	/**
	 * Tells the old and the new tree that this item leaves or joins, so as to
	 * maintain their selection.
	 * @param newParent - the new parent; omitted if it is detached
	 */
	override beforeParentChanged_(newParent?: zul.sel.Treechildren): void {
		var oldtree = this.getTree();
		if (oldtree)
			oldtree._onTreeitemRemoved(this);

		if (newParent) {
			var tree = newParent.getTree();
			if (tree)
				tree._onTreeitemAdded(this);
		}
		super.beforeParentChanged_(newParent);
	}

	/** @returns always `false`: it has no DOM element of its own. */
	override isRealElement(): boolean {
		return false; // fixed for ZK Client selector issue
	}

	override insertBefore(child: zk.Widget, sibling: zk.Widget | undefined, ignoreDom?: boolean): boolean {
		if (super.insertBefore(child, sibling,
		ignoreDom || (!this.z_rod && child instanceof zul.sel.Treechildren))) {
			this._fixOnAdd(child, ignoreDom);
			return true;
		}
		return false;
	}

	override appendChild(child: zk.Widget, ignoreDom?: boolean): boolean {
		if (super.appendChild(child,
		ignoreDom || (!this.z_rod && child instanceof zul.sel.Treechildren))) {
			if (!this.insertingBefore_)
				this._fixOnAdd(child, ignoreDom);
			return true;
		}
		return false;
	}

	/** @internal */
	_fixOnAdd(child: zk.Widget, ignoreDom?: boolean): void {
		if (child instanceof zul.sel.Treerow)
			this.treerow = child;
		else if (child instanceof zul.sel.Treechildren) {
			this.treechildren = child;
			if (!ignoreDom && this.treerow)
				this.rerender();
		}
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		if (child == this.treerow) {
			this.treerow = undefined;
		} else if (child == this.treechildren) {
			this.treechildren = undefined;
			if (!this.childReplacing_)
				this._syncIcon(true); // remove the icon
		}
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		if (this.childReplacing_)
			this._fixOnAdd(child, true);
		else if (this.desktop)
			this._fixOnAdd(child, true); // fixed dynamically change treerow. B65-ZK-1608
	}

	override removeHTML_(n: HTMLElement | HTMLElement[]): void {
		for (var w: zk.Widget | undefined = this.firstChild; w; w = w.nextSibling) {
			const cn = w.$n();
			if (cn)
				w.removeHTML_(cn);
		}
		super.removeHTML_(n);
	}

	override replaceWidget(newwgt: zul.sel.Treeitem, skipper?: zk.Skipper): void {
		zul.sel.Treeitem._syncSelItems(this, newwgt);
		if (this.treechildren)
			this.treechildren.detach();
		super.replaceWidget(newwgt, skipper);
	}

	/** @internal */
	_removeChildHTML(n: HTMLElement | string): void {
		for (var cn: HTMLElement | undefined, w = this.firstChild; w; w = w.nextSibling) {
			if (w != this.treerow && (cn = w.$n()))
				w.removeHTML_(cn);
		}
	}

	/** @internal */
	_renderChildHTML(childHTML: string): void {
		var tree = this.getTree()!,
			erows = tree.ebodyrows;

		if (erows && erows.childNodes.length) {
			// do binary search for the insertion point
			var low = 0,
				children = erows.childNodes as NodeListOf<HTMLElement>,
				high = children.length - 1,
				mid = 0,
				thisPath = _getTreePath(tree, this);

			while (low <= high) {
				mid = (low + high) >>> 1;

				var item = zk.Widget.$<zul.sel.Treerow>(children[mid].id)!.parent,
					itemPath = _getTreePath(tree, item);

				if (_compareTreePath(thisPath, itemPath) == 1) {
					low = mid + 1;
				} else {
					high = mid - 1;
					if (low >= high)
						mid -= 1;
				}
			}

			if (mid >= 0)
				jq(children[mid]).after(/*safe*/ childHTML);
			else if (erows.firstChild)
				jq(erows.firstChild).before(/*safe*/ childHTML);
			else
				jq(erows).append(/*safe*/ childHTML);
		} else {
			jq(erows).append(/*safe*/ childHTML);
		}
	}

	override insertChildHTML_(child: zk.Widget, before?: zk.Widget, desktop?: zk.Desktop): void {
		const nodeOfBefore = before ? before.getFirstNode_() : undefined;
		if (nodeOfBefore)
			jq(nodeOfBefore).before(/*safe*/ child.redrawHTML_());
		else
			this._renderChildHTML(/*safe*/ child.redrawHTML_());

		child.bind(desktop);
	}

	override getOldWidget_(n: HTMLElement | string): zk.Widget | undefined {
		var old = super.getOldWidget_(n);
		if (old && old instanceof zul.sel.Treerow)
			return old.parent;
		return old;
	}

	override replaceHTML(n: HTMLElement | string, desktop: zk.Desktop, skipper?: zk.Skipper, _trim_?: boolean, _callback_?: CallableFunction[]): void {
		this._removeChildHTML(n);
		super.replaceHTML(n, desktop, skipper, _trim_, _callback_);
	}

	/** @internal */
	_syncIcon(isRemoved?: boolean): void {
		if (this.desktop && this.treerow) {
			const treecell = this.treerow.firstChild;
			if (treecell)
				treecell._syncIcon(isRemoved);
			for (let i = this.treechildren?.firstChild; i; i = i.nextSibling)
				i._syncIcon(isRemoved);
		}
	}

	/**
	 * Compares the position of the given item with this item in display order.
	 * @param item - the item to compare with
	 * @returns -1 if item is before this object, 0 if the same, 1 if after.
	 */
	override compareItemPos_(item: zul.sel.Treeitem): number {
		if (this == item)
			return 0;
		var tree = this.getTree();
		return _compareTreePath(_getTreePath(tree, item), _getTreePath(tree, this));
	}

	//package utiltiy: sync selected items for replaceWidget
	/** @internal */
	static _syncSelItems<T extends (zul.sel.Treeitem | zul.sel.Treechildren)>(oldwgt: T, newwgt: T): void {
		const items = oldwgt.getTree()?._selItems;
		if (items)
			if (oldwgt instanceof zul.sel.Treechildren) { // If true, newwgt would also be Treechildren.
				for (var item = oldwgt.firstChild; item; item = item.nextSibling)
					_rmSelItemsDown(items, item);
				for (var item = (newwgt as zul.sel.Treechildren).firstChild; item; item = item.nextSibling)
					_addSelItemsDown(items, item);
			} else { // Both oldwgt and newwgt would be Treeitem.
				_rmSelItemsDown(items, oldwgt);
				_addSelItemsDown(items, newwgt as zul.sel.Treeitem);
			}
	}
}