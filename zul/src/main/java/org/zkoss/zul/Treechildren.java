/* Treechildren.java

	Purpose:
		
	Description:
		
	History:
		Wed Jul  6 18:55:45     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import static org.zkoss.lang.Generics.cast;

import java.io.IOException;
import java.io.Writer;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.ext.render.Cropper;
import org.zkoss.zk.ui.sys.ComponentCtrl;
import org.zkoss.zul.impl.XulElement;

/**
 * A container of {@link Treeitem}s. Its parent is either a {@link Tree}, where it
 * holds the top-level items, or a {@link Treeitem}, where it holds the child items
 * of that item. Each child must be a {@link Treeitem}.
 *
 * <p>Default {@link #getZclass}: "z-treechildren".
 *
 * @author tomyeh
 */
public class Treechildren extends XulElement {
	private static final String VISIBLE_ITEM = "org.zkoss.zul.Treechildren.visibleItem";

	private int _visibleItemCount;

	/**
	 * Returns the tree that contains this treechildren, or null if it is not in a tree.
	 * @return the tree, or null if there is none
	 */
	public Tree getTree() {
		for (Component p = this; (p = p.getParent()) != null;)
			if (p instanceof Tree)
				return (Tree) p;
		return null;
	}

	/**
	 * Returns the {@link Treerow} of the parent {@link Treeitem}, that is,
	 * the row whose child items this treechildren holds, or null if the parent is
	 * not a treeitem or has no treerow.
	 * @return the treerow, or null if there is none
	 * @since 2.4.1
	 * @see Treerow#getLinkedTreechildren
	 */
	public Treerow getLinkedTreerow() {
		final Component parent = getParent();
		return parent instanceof Treeitem ? ((Treeitem) parent).getTreerow() : null;
	}

	boolean isRealVisible() {
		if (!isVisible())
			return false;
		Component comp = getParent();
		if (comp == null)
			return true;
		if (!(comp instanceof Treeitem))
			return comp.isVisible();
		Treeitem item = (Treeitem) comp;
		return item.isOpen() && item.isRealVisible();
	}

	/**
	 * Returns a read-only collection of all the {@link Treeitem}s under this
	 * treechildren: its children, their children, and so on.
	 *
	 * <p>The {@code size()} of the collection walks the whole subtree, so it is slow
	 * for a large tree.
	 * @return a read-only collection of the items, never null
	 */
	public Collection<Treeitem> getItems() {
		return new AbstractCollection<Treeitem>() {
			public int size() {
				return getItemCount();
			}

			public boolean isEmpty() {
				return getChildren().isEmpty();
			}

			public Iterator<Treeitem> iterator() {
				return new Iterator<Treeitem>() {
					private final Iterator<Component> _it = getChildren().iterator();
					private Iterator<Treeitem> _sub;

					public boolean hasNext() {
						return (_sub != null && _sub.hasNext()) || _it.hasNext();
					}

					public Treeitem next() {
						if (_sub != null && _sub.hasNext())
							return _sub.next();

						final Treeitem item = (Treeitem) _it.next();
						final Treechildren tc = item.getTreechildren();
						_sub = tc != null ? tc.getItems().iterator() : null;
						return item;
					}

					public void remove() {
						throw new UnsupportedOperationException("readonly");
					}
				};
			}
		};
	}

	/**
	 * Returns the number of all the {@link Treeitem}s under this treechildren,
	 * descendants included. It is the same as {@code getItems().size()} and walks
	 * the whole subtree, so it is slow for a large tree.
	 * @return the number of items, 0 if there is none
	 */
	public int getItemCount() {
		int sz = 0;
		for (Iterator it = getChildren().iterator(); it.hasNext(); ++sz) {
			final Treeitem item = (Treeitem) it.next();
			final Treechildren tchs = item.getTreechildren();
			if (tchs != null)
				sz += tchs.getItemCount();
		}
		return sz;
	}

	/**
	 * Returns the number of visible {@link Treeitem}s under this treechildren:
	 * its visible children, and the visible items under each open child, and so on.
	 * @return the number of visible items, 0 if there is none
	 * @since 3.0.7
	 */
	public int getVisibleItemCount() {
		return _visibleItemCount;
	}

	public void onChildAdded(Component child) {
		super.onChildAdded(child);
		addVisibleItemCount(((Treeitem) child).getVisibleItemCount());
	}

	public void onChildRemoved(Component child) {
		super.onChildRemoved(child);
		addVisibleItemCount(-((Treeitem) child).getVisibleItemCount());
	}

	void addVisibleItemCount(int count) {
		if (count == 0)
			return;
		Component parent = getParent();
		if (parent instanceof Treeitem) {
			if (((Treeitem) parent).isOpen())
				((Treeitem) parent).addVisibleItemCount(count);
		} else if (parent instanceof Tree)
			((Tree) parent).addVisibleItemCount(count);
		_visibleItemCount += count;
	}

	//bug #3051305: Active Page not update when drag & drop item to the end
	public boolean insertBefore(Component newChild, Component refChild) {
		final Tree tree = getTree();
		if (newChild.getParent() == this && tree != null && tree.inPagingMold() && !tree.isInvalidated()) { //might change page, have to invalidate 
			tree.invalidate();
		}
		return super.insertBefore(newChild, refChild);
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
		if (parent != null && !(parent instanceof Tree) && !(parent instanceof Treeitem))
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
			oldtree.onTreechildrenRemoved(this);
		if (parent != null) {
			final Tree tree = getTree();
			if (tree != null)
				tree.onTreechildrenAdded(this);
		}
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Treeitem))
			throw new UiException("Unsupported child for treechildren: " + child);
		super.beforeChildAdded(child, refChild);
	}

	public String getZclass() {
		return _zclass == null ? "z-treechildren" : _zclass;
	}

	@SuppressWarnings("unchecked")
	protected void smartUpdate(String name, Object value) {
		Component comp = getParent();
		if (comp instanceof Treeitem) {
			Treerow tr = ((Treeitem) comp).getTreerow();
			if (tr != null)
				tr.smartUpdate(name, value);
		} else if (comp instanceof Tree) {
			((Tree) comp).smartUpdate(name, value);
		} else {
			// do it later for bug ZK-2206
			Map<String, Object> attributes = (Map<String, Object>) getAttribute(
					"org.zkoss.zul.Treechildren_smartUpdate");
			if (attributes == null) {
				attributes = new LinkedHashMap<String, Object>(3);
				setAttribute("org.zkoss.zul.Treechildren_smartUpdate", attributes);
			}
			attributes.put(name, value);
		}
	}

	@SuppressWarnings("unchecked")
	public void onPageAttached(Page newpage, Page oldpage) {
		Map<String, Object> attributes = (Map<String, Object>) removeAttribute(
				"org.zkoss.zul.Treechildren_smartUpdate");
		if (attributes != null) {
			for (Map.Entry<String, Object> me : attributes.entrySet())
				smartUpdate(me.getKey(), me.getValue());
		}
	}

	private class VisibleChildrenIterator implements Iterator {
		private final Iterator _it = getChildren().iterator();
		private Tree _tree = getTree();

		private VisibleChildrenIterator() {
		}

		public boolean hasNext() {
			if (_tree == null || !_tree.inPagingMold())
				return _it.hasNext();

			Integer renderedCount = (Integer) _tree.getAttribute(Attributes.RENDERED_ITEM_COUNT);
			if (renderedCount == null || renderedCount.intValue() < _tree.getPaginal().getPageSize())
				return _it.hasNext();
			return false;
		}

		public Object next() {
			return _it.next();
		}

		public void remove() {
			throw new UnsupportedOperationException();
		}
	}

	protected void redrawChildren(Writer out) throws IOException {
		if (getAttribute(Attributes.SHALL_RENDER_ITEM) == null) {
			for (Iterator it = new VisibleChildrenIterator(); it.hasNext();)
				((ComponentCtrl) it.next()).redraw(out);
		}
	}

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/**
	 * The extra controls of a treechildren, returned by {@link #getExtraCtrl}.
	 * It is used by component developers only.
	 */
	protected class ExtraCtrl extends XulElement.ExtraCtrl implements Cropper {
		public boolean isCropper() {
			final Tree tree = getTree();
			return tree != null && tree.inPagingMold();
		}

		public Component getCropOwner() {
			return getTree();
			//the whole tree is a single cropping scope
		}

		public Set<? extends Component> getAvailableAtClient() {
			if (!isCropper())
				return null;

			final Tree tree = getTree();
			final Component parent = getParent();
			final Execution exe = Executions.getCurrent();
			final String attrnm = VISIBLE_ITEM + tree.getUuid();
			Map<Treeitem, Boolean> map = cast((Map) exe.getAttribute(attrnm));
			if (map == null) {
				//Test very simple case first since getVisibleItems costly
				if (parent instanceof Treeitem) {
					for (Treeitem ti = (Treeitem) parent;;) {
						if (!ti.isOpen())
							return Collections.emptySet();
						Component gp = ti.getParent().getParent();
						if (!(gp instanceof Treeitem))
							break;
						ti = (Treeitem) gp;
					}
				}

				map = tree.getVisibleItems();
				Executions.getCurrent().setAttribute(attrnm, map);
			}
			return map.keySet();
			//yes, we return all visible items, not just direct children
			//in other words, we consider the whole tree as a single scope
			//See also bug 2814504
		}
	}
}
