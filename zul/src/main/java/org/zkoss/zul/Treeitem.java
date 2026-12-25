/* Treeitem.java

	Purpose:

	Description:

	History:
		Wed Jul  6 18:56:15     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.IOException;
import java.io.Writer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApps;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.OpenEvent;
import org.zkoss.zk.ui.ext.Scope;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.ComponentCtrl;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zul.event.PagingEvent;
import org.zkoss.zul.ext.Paginal;
import org.zkoss.zul.ext.TreeOpenableModel;
import org.zkoss.zul.impl.XulElement;

/**
 * An item of a {@link Tree}. Its parent must be a {@link Treechildren}. It has at
 * most one {@link Treerow}, the cells shown for the item, and at most one
 * {@link Treechildren}, its child items, which are shown when the item is open
 * ({@link #setOpen}).
 *
 * <p>Event:
 * <ol>
 * <li>onOpen is sent when the user opens or closes the item.</li>
 * <li>onDoubleClick is sent when the user double-clicks the item.</li>
 * <li>onRightClick is sent when the user right-clicks the item.</li>
 * </ol>
 *
 * @author tomyeh
 */
public class Treeitem extends XulElement implements org.zkoss.zk.ui.ext.Disable {
	private transient Treerow _treerow;
	private transient Treechildren _treechildren;
	private Object _value;
	private boolean _open = true;
	private boolean _selected;
	private boolean _disabled;
	private boolean _selectable = true;

	/** whether the content of this item is loaded; used if
	 * the tree owning this item is using a tree model.
	 */
	private boolean _loaded;
	private boolean _rendered;

	static {
		addClientEvent(Treeitem.class, Events.ON_OPEN, CE_IMPORTANT);
	}

	/**
	 * Constructs a treeitem with no row.
	 */
	public Treeitem() {
	}

	/**
	 * Constructs a treeitem with a {@link Treerow} of one {@link Treecell} that shows the label.
	 * @param label the label of the first cell
	 */
	public Treeitem(String label) {
		setLabel(label);
	}

	/**
	 * Constructs a treeitem with a {@link Treerow} of one {@link Treecell} that shows
	 * the label, and a value.
	 * @param label the label of the first cell
	 * @param value the value of this item, see {@link #getValue}
	 */
	public Treeitem(String label, Object value) {
		setLabel(label);
		setValue(value);
	}

	/**
	 * Returns whether the user can select this item.
	 *
	 * <p>Default: true.
	 * @return true if the user can select this item
	 * @since 8.0.0
	 */
	public boolean isSelectable() {
		return _selectable;
	}

	/**
	 * Sets whether the user can select this item. Making it not selectable also
	 * deselects it. In the checkmark mode of the tree ({@link Tree#isCheckmark}),
	 * a non-selectable item shows no checkbox or radio button.
	 * @param selectable whether the item can be selected
	 * @see #isSelectable
	 */
	public void setSelectable(boolean selectable) {
		if (_selectable != selectable) {
			_selectable = selectable;

			if (!_selectable)
				setSelected(false);
			smartUpdate("selectable", selectable);
		}
	}

	/**
	 * Unloads the child items of this item: if they are loaded, it removes them,
	 * marks this item as not loaded ({@link #isLoaded}) and closes it.
	 * To load them again, call {@link Tree#renderItem(Treeitem)},
	 * {@link Tree#renderItem(Treeitem, Object)} or {@link Tree#renderItems(java.util.Set)}.
	 * @since 3.0.4
	 */
	public void unload() {
		if (isLoaded()) {
			if (getTreechildren() != null)
				getTreechildren().getChildren().clear();
			setLoaded(false);
			//Change the "+/-" sign icon
			setOpen(false);
		}
	}

	/**
	 * Sets whether it is disabled.
	 * A disabled item is drawn dimmed and the user cannot select or deselect it.
	 * It does not make the item read-only for your application, and it does not
	 * disable the item's children, see below.
	 *
	 * <p>What the user cannot do with a disabled item:
	 * <ul>
	 * <li>Select it by clicking its row, or its checkmark in the checkmark mode,
	 * or by Shift+click or Ctrl+click. Such a click sends neither onSelect nor
	 * onClick (to the {@link Treerow}).</li>
	 * <li>Reach it with the keyboard. Up, Down, Home and End skip it, and
	 * Shift+Up or Shift+Down does not select it.</li>
	 * <li>Select it as part of a range or of "select all". A Shift+click range
	 * and the select-all checkbox in the header of {@link Treecols} leave it
	 * out, while the enabled items around it are selected.</li>
	 * <li>Drop a dragged item on it, in ZK EE. ZK CE delivers onDrop to a
	 * disabled item that is {@link #setDroppable droppable}. ZK EE enables the
	 * Inaccessible Widget Block Service by default, and it ignores every event
	 * the browser sends to a disabled item except onOpen. You can turn it off
	 * with the library property <code>org.zkoss.zkmax.au.IWBS.disable</code>,
	 * or limit it to some events with <code>org.zkoss.zkmax.au.IWBS.events</code>.</li>
	 * </ul>
	 *
	 * <p>What still works:
	 * <ul>
	 * <li>The open icon. The user can still open and close the item, and onOpen
	 * is sent. When the disabled item is the selected one, the Left and Right
	 * keys open and close it too.</li>
	 * <li>The other mouse events. Double-click and right-click are still sent
	 * (to the {@link Treerow}, or to a {@link Treecell} that listens to them),
	 * and a context popup, a tooltip and a Treecell's onClick still work.</li>
	 * <li>The components inside the cells, such as a {@link Textbox} or a
	 * {@link Button}.</li>
	 * <li>Dragging it. A disabled item that is
	 * {@link #setDraggable draggable} can still be dragged to an enabled target.</li>
	 * <li>Selecting it from your code. {@link Tree#setSelectedItem},
	 * {@link #setSelected} and {@link Tree#selectAll} do not check this
	 * property, so they select a disabled item on the server. Note that the
	 * browser does not show the item as selected after
	 * {@link Tree#selectAll}, so the browser and the server then disagree about
	 * it. Once selected, the user cannot deselect it by clicking it, but
	 * in a single-selection tree, selecting another item deselects it as usual.</li>
	 * </ul>
	 *
	 * <p>The children of a disabled item are not disabled. The user can select
	 * them, unless they are disabled themselves.
	 *
	 * <p>Default: false.
	 * @since 3.0.1
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", disabled);
		}
	}

	/** Returns whether it is disabled.
	 * See {@link #setDisabled} for what the user can and cannot do with a
	 * disabled item.
	 * <p>Default: false.
	 * @since 3.0.1
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Returns whether this item has been rendered from the model. If the tree has no
	 * model, it returns true. Unlike {@link #isLoaded()}, which tells whether the
	 * child items are loaded, it is about this item itself.
	 *
	 * <p>It returns false for an item that has not been rendered and either is not
	 * in a tree or is in a tree with a model.
	 * @return true if this item has been rendered
	 * @since 7.0.0
	 */
	public boolean isRendered() {
		if (_rendered) return true;
		Tree tree = getTree();
		if (tree != null) {
			return tree.getModel() == null;
		}
		return false;
	}

	// Component developer use only. (since 7.0.0)
	void setRendered(boolean rendered) {
		if (_rendered != rendered) {
			_rendered = rendered;
			smartUpdate("_loaded", _rendered);
		}
	}

	/**
	 * Returns whether the child items of this item, if any, are loaded from the model.
	 * @return whether the child items are loaded
	 * @since 3.0.0
	 */
	public boolean isLoaded() {
		return _loaded;
	}

	/**
	 * Sets whether all children of this tree item, if any, is loaded.
	 * @since 3.0.0
	 */
	void setLoaded(boolean loaded) {
		if (_loaded != loaded) {
			_loaded = loaded;

			smartUpdate("_loadedChildren", _loaded);
		}
	}

	/**
	 * Sets whether this item is a stub-only component.
	 * @deprecated as of release 7.0.3. Use {@link Treecell} or {@link Tree} instead.
	 */
	@Deprecated
	public void setStubonly(String stubonly) {
		// Don't remove this method, it's to override super.setStubonly().
		super.setStubonly(stubonly);
	}

	/**
	 * Sets whether this item is a stub-only component.
	 * @deprecated as of release 7.0.3. Use {@link Treecell} or {@link Tree} instead.
	 */
	@Deprecated
	public void setStubonly(boolean stubonly) {
		// Don't remove this method, it's to override super.setStubonly().
		super.setStubonly(stubonly);
	}

	/**
	 * Returns the index of this item among the items of its {@link Treechildren},
	 * starting at 0. It is not the index in the whole tree.
	 * @return the index of this item among its siblings
	 * @since 5.0.9
	 */
	public int getIndex() {
		List list = this.getParent().getChildren();
		return list.indexOf(this);
	}

	/**
	 * Returns the {@link Treerow} of this item, or null if it has none.
	 * An item has at most one treerow.
	 * @return the treerow, or null
	 */
	public Treerow getTreerow() {
		return _treerow;
	}

	/**
	 * Returns the {@link Treechildren} of this item, or null if it has none.
	 * @return the treechildren, or null
	 */
	public Treechildren getTreechildren() {
		return _treechildren;
	}

	/**
	 * Returns whether this item can have child items, that is, whether it has a
	 * {@link Treechildren}.
	 * @return true if this item has a treechildren
	 */
	public boolean isContainer() {
		return _treechildren != null;
	}

	/**
	 * Returns whether this item has no child items.
	 * @return true if there is no child item
	 */
	public boolean isEmpty() {
		return _treechildren == null || _treechildren.getChildren().isEmpty();
	}

	/**
	 * Returns the value of this item. It can be any object you want. Only a
	 * String value is sent to the browser (as the widget's value) when the item
	 * is rendered; any other object stays on the server.
	 *
	 * <p>Default: null.
	 * @param <T> the type of the value
	 * @return the value, or null
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue() {
		return (T) _value;
	}

	/**
	 * Sets the value of this item. It can be any object you want.
	 * @param <T> the type of the value
	 * @param value the value
	 * @see #getValue
	 */
	public <T> void setValue(T value) {
		_value = value;
	}

	/**
	 * Returns whether this item is open, which shows its child items.
	 *
	 * <p>Default: true.
	 * @return true if this item is open
	 */
	public boolean isOpen() {
		return _open;
	}

	/**
	 * Sets whether this item is open, which shows its child items.
	 * If the tree has a model and the child items are not loaded yet, opening the
	 * item renders them.
	 * @param open whether to open the item
	 * @see #isOpen
	 */
	public void setOpen(boolean open) {
		if (_open != open) {
			_open = open;
			//Note: _treerow might not be ready yet because it might be
			//initialized before creating child components (for ZK pages)
			smartUpdate("open", _open);
			//If the item is open, its tree has model and not rendered, render the item
			if (_treechildren != null)
				addVisibleItemCount((_open ? 1 : -1) * _treechildren.getVisibleItemCount());

			Tree tree = getTree();
			if (tree != null && tree.getModel() != null) {
				if (_open && !isLoaded())
					tree.renderItem(this);
			}
		}
	}

	/**
	 * Returns whether this item is selected.
	 *
	 * <p>Default: false.
	 * @return true if this item is selected
	 */
	public boolean isSelected() {
		return _selected;
	}

	/**
	 * Sets whether this item is selected. In a tree, it is the same as
	 * {@link Tree#toggleItemSelection} when the state changes, so in single
	 * selection mode selecting this item deselects the others.
	 * @param selected whether to select the item
	 * @see #isSelected
	 */
	public void setSelected(boolean selected) {
		if (_selected != selected) {
			final Tree tree = getTree();
			if (tree != null) {
				//Note: we don't update it here but let its parent does the job
				tree.toggleItemSelection(this);
			} else {
				_selected = selected;
			}
		}
	}

	void setSelectedDirectly(boolean selected) {
		_selected = selected;
	}

	/**
	 * Returns the level of this item. A top-level item is at level 0.
	 * @return the level, 0 for a top-level item
	 */
	public int getLevel() {
		int level = 0;
		for (Component item = this;; ++level) {
			final Component tch = item.getParent();
			if (tch == null)
				break;

			item = tch.getParent();
			if (item == null || item instanceof Tree)
				break;
		}
		return level;
	}

	/**
	 * Returns the label of the first {@link Treecell} of the {@link Treerow},
	 * or null if there is no such cell.
	 * @return the label, or null
	 */
	public String getLabel() {
		return _treerow != null ? _treerow.getLabel() : null;
	}

	/**
	 * Sets the label of the first {@link Treecell} of the {@link Treerow}, creating
	 * the treerow and the cell if there are none. Since an item has at most one
	 * treerow, you cannot add another treerow afterwards.
	 * @param label the label
	 * @see #getLabel
	 */
	public void setLabel(String label) {
		autoTreerow().setLabel(label);
	}

	private Treerow autoTreerow() {
		if (_treerow == null) {
			final Treerow row = new Treerow();
			row.applyProperties();
			row.setParent(this);
		}
		return _treerow;
	}

	/**
	 * Returns the image of the first {@link Treecell} of the {@link Treerow},
	 * or null if there is no such cell.
	 * @return the URI of the image, or null if there is no cell or the cell has no image
	 */
	public String getImage() {
		return _treerow != null ? _treerow.getImage() : null;
	}

	/**
	 * Sets the image of the first {@link Treecell} of the {@link Treerow}, creating
	 * the treerow and the cell if there are none. Since an item has at most one
	 * treerow, you cannot add another treerow afterwards.
	 * @param image the URI of the image
	 * @see #getImage
	 */
	public void setImage(String image) {
		autoTreerow().setImage(image);
	}

	/**
	 * Returns the parent item, or null if this item is a top-level item.
	 * The parent item is the parent of the {@link Treechildren} that contains this item.
	 * @return the parent item, or null
	 * @since 3.0.0
	 */
	public Treeitem getParentItem() {
		final Component p = getParent();
		final Component gp = p != null ? p.getParent() : null;
		return gp instanceof Treeitem ? (Treeitem) gp : null;
	}

	/**
	 * Returns the tree that contains this item, or null if it is not in a tree.
	 * @return the tree, or null
	 */
	public Tree getTree() {
		for (Component p = this; (p = p.getParent()) != null;)
			if (p instanceof Tree)
				return (Tree) p;
		return null;
	}

	boolean isRealVisible() {
		if (!isVisible())
			return false;
		Component comp = getParent();
		return comp == null
				|| ((comp instanceof Treechildren) ? ((Treechildren) comp).isRealVisible() : comp.isVisible());
	}

	public boolean setVisible(boolean visible) {
		if (isVisible() != visible) {
			smartUpdate("visible", visible);
			int count = isOpen() && _treechildren != null ? _treechildren.getVisibleItemCount() + 1 : 1;
			if (visible) {
				boolean result = super.setVisible(visible);
				addVisibleItemCount(count);
				return result;
			} else {
				addVisibleItemCount(-count);
				return super.setVisible(visible);
			}
		}
		return visible;
	}

	/**
	 * Returns the number of visible items in the subtree of this item: 0 if this
	 * item is not visible; otherwise 1 for this item, plus the visible items under
	 * it if it is open.
	 * @return the number of visible items
	 * @since 3.6.1
	 */
	public int getVisibleItemCount() {
		return isVisible() ? 1 + (_open && _treechildren != null ? _treechildren.getVisibleItemCount() : 0) : 0;
	}

	/**
	 * adds the number of the visible item to the count of its parent.
	 * @param count
	 * @since 3.0.7
	 */
	void addVisibleItemCount(int count) {
		Treechildren tc = (Treechildren) getParent();
		if (tc != null && super.isVisible())
			tc.addVisibleItemCount(count);
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of tree components,
	 * use {@link Tree} and {@link Treecol} instead.
	 */
	@Deprecated
	public void setWidth(String width) {
		// Don't remove this method, it's to override super.setWidth().
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of tree components,
	 * use {@link Tree} and {@link Treecol} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't remove this method, it's to override super.setHflex().
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Treechildren))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public void setParent(Component parent) {
		final Component oldp = getParent();
		if (oldp == parent)
			return;

		final Tree oldtree = oldp != null ? getTree() : null;
		super.setParent(parent);

		//maintain the selected status
		if (oldtree != null)
			oldtree.onTreeitemRemoved(this);
		if (parent != null) {
			final Tree tree = getTree();
			if (tree != null)
				tree.onTreeitemAdded(this);
		}
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (child instanceof Treerow) {
			if (_treerow != null && _treerow != child)
				throw new UiException("Only one treerow is allowed: " + this);
		} else if (child instanceof Treechildren) {
			if (_treechildren != null && _treechildren != child)
				throw new UiException("Only one treechildren is allowed: " + this);
		} else {
			throw new UiException("Unsupported child for tree item: " + child);
		}
		super.beforeChildAdded(child, refChild);
	}

	public boolean insertBefore(Component child, Component refChild) {
		if (child instanceof Treerow) {
			if (super.insertBefore(child, refChild)) {
				_treerow = (Treerow) child;
				return true;
			}
		} else if (child instanceof Treechildren) {
			if (super.insertBefore(child, refChild)) {
				_treechildren = (Treechildren) child;
				return true;
			}
		} else {
			return super.insertBefore(child, refChild);
			//impossible but more extensible
		}
		return false;
	}

	public void onChildAdded(Component child) {
		super.onChildAdded(child);
		if (_treechildren == child)
			addVisibleItemCount(_treechildren.getVisibleItemCount());
	}

	public void onChildRemoved(Component child) {
		if (child instanceof Treerow) {
			_treerow = null;
		} else if (child instanceof Treechildren) {
			if (isOpen())
				addVisibleItemCount(-_treechildren.getVisibleItemCount());
			_treechildren = null;
		}
		super.onChildRemoved(child);
	}

	private static boolean shallVisitTree(Tree tree, Component child) {
		final Treeitem item = (Treeitem) child;
		int count = item.isOpen() && item.getTreechildren() != null ? item.getTreechildren().getVisibleItemCount() : 0;
		Integer visited = (Integer) tree.getAttribute(Attributes.VISITED_ITEM_COUNT);
		final Paginal pgi = tree.getPaginal();
		final int ofs = pgi.getActivePage() * pgi.getPageSize();
		int visit = visited != null ? visited.intValue() + 1 : 1;
		boolean shoulbBeVisited = ofs < visit + count;
		if (visited == null)
			visited = Integer.valueOf(shoulbBeVisited ? 1 : count + 1);
		else
			visited = Integer.valueOf(visited.intValue() + (shoulbBeVisited ? 1 : count + 1));

		Integer total = (Integer) tree.getAttribute(Attributes.VISITED_ITEM_TOTAL);
		if (total == null)
			total = Integer.valueOf(count + 1);
		else
			total = Integer.valueOf(total.intValue() + count + 1);
		tree.setAttribute(Attributes.VISITED_ITEM_COUNT, visited);
		tree.setAttribute(Attributes.VISITED_ITEM_TOTAL, total);
		return shoulbBeVisited;
	}

	private static boolean shallRenderTree(Tree tree) {
		Integer visited = (Integer) tree.getAttribute(Attributes.VISITED_ITEM_COUNT);
		final Paginal pgi = tree.getPaginal();
		final int ofs = pgi.getActivePage() * pgi.getPageSize();
		if (ofs < visited.intValue()) {
			Integer renderedCount = (Integer) tree.getAttribute(Attributes.RENDERED_ITEM_COUNT);
			if (renderedCount == null)
				renderedCount = Integer.valueOf(1);
			else
				renderedCount = Integer.valueOf(renderedCount.intValue() + 1);
			tree.setAttribute(Attributes.RENDERED_ITEM_COUNT, renderedCount);
			return true;
		}
		return false;
	}

	protected void redrawChildren(Writer out) throws IOException {
		Tree tree = getTree();
		if (!tree.inPagingMold()) {
			super.redrawChildren(out);
		} else if (isRealVisible() && shallVisitTree(tree, this)) {
			if (shallRenderTree(tree)) {
				ComponentCtrl child = getTreerow();
				if (child != null)
					child.redraw(out);
			}
			boolean close = !isOpen();
			ComponentCtrl child = getTreechildren();
			if (child != null) {
				if (close)
					((Component) child).setAttribute(Attributes.SHALL_RENDER_ITEM, Boolean.TRUE);
				child.redraw(out);
				if (close)
					((Component) child).removeAttribute(Attributes.SHALL_RENDER_ITEM);
			}
		}
	}

	public Object clone() {
		final Treeitem clone = (Treeitem) super.clone();

		int cnt = 0;
		if (clone._treerow != null)
			++cnt;
		if (clone._treechildren != null)
			++cnt;
		if (cnt > 0)
			clone.afterUnmarshal(cnt);

		return clone;
	}

	private void afterUnmarshal(int cnt) {
		for (Iterator it = getChildren().iterator(); it.hasNext();) {
			final Object child = it.next();
			if (child instanceof Treerow) {
				_treerow = (Treerow) child;
				if (--cnt == 0)
					break;
			} else if (child instanceof Treechildren) {
				_treechildren = (Treechildren) child;
				if (--cnt == 0)
					break;
			}
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		afterUnmarshal(-1);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "selected", isSelected());
		render(renderer, "disabled", isDisabled());
		if (!isOpen())
			renderer.render("open", false);
		if (!isSelectable())
			renderer.render("checkable", false);
		render(renderer, "_loadedChildren", isLoaded());
		render(renderer, "_loaded", isRendered());

		if (_value instanceof String)
			render(renderer, "value", _value);
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(2);

	static {
		_properties.put("_loadedChildren", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean loadedChildren) {
				((Treeitem) cmp).setLoaded(loadedChildren != null && loadedChildren);
			}

			public Boolean getValue(Component cmp) {
				return ((Treeitem) cmp).isLoaded();
			}
		});
		_properties.put("_loaded", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean rendered) {
				((Treeitem) cmp).setRendered(rendered != null && rendered);
			}

			public Boolean getValue(Component cmp) {
				return ((Treeitem) cmp).isRendered();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	/**
	 * Processes an AU request.
	 *
	 * <p>Default: it handles onOpen: it updates the open state, renders the child
	 * items from the model if needed, and posts the {@link OpenEvent}, which is then
	 * processed by {@link XulElement#service(Event, Scope)}. Other requests are
	 * handled by the superclass.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_OPEN)) {
			OpenEvent evt = OpenEvent.getOpenEvent(request);

			final boolean open = evt.isOpen();

			final Tree tree = getTree();
			boolean hasOpenableModel = false;
			if (tree != null && tree.getModel() != null) {
				if (open && !isLoaded()) {
					tree.renderItem(Treeitem.this);

					// better client side performance with invalidate
					if (_treechildren != null && _treechildren.getChildren().size() >= 5)
						invalidate();
				}
				@SuppressWarnings("rawtypes")
				TreeModel model = tree.getModel();
				if (model instanceof TreeOpenableModel) {
					if (open)
						hasOpenableModel = ((TreeOpenableModel) model).addOpenPath(tree.getTreeitemPath(tree, this));
					else
						hasOpenableModel = ((TreeOpenableModel) model).removeOpenPath(tree.getTreeitemPath(tree, this));
				}
			}

			if (!hasOpenableModel && _treechildren != null && super.isVisible()) {
				if (open)
					addVisibleItemCount(_treechildren.getVisibleItemCount());
				else {
					addVisibleItemCount(-_treechildren.getVisibleItemCount());
				}
			}

			// Bug #3170417 the status should update after update the visibleItemCount
			_open = open;

			if (tree != null && tree.inPagingMold()) {
				//bug ZK-2375 clear the closed children and fire a paging event to make sure
				//everything on the current active page will be rendered correctly
				@SuppressWarnings("rawtypes")
				TreeModel model = tree.getModel();
				if (!open && model != null && WebApps.getFeature("ee")) {
					int activePage = tree.getActivePage();
					getChildren().clear();
					setRendered(false);
					setLoaded(false);
					Events.postEvent(new PagingEvent("onPagingImpl", (Paging) tree.getPaginal(), activePage));
				}
				// Bug #2838782
				tree.focus();
			}

			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}
}
