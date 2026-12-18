/* Treecol.java

	Purpose:
		
	Description:
		
	History:
		Wed Jul  6 18:55:59     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Iterator;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Objects;
import org.zkoss.lang.Strings;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Components;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.ext.Scopes;
import org.zkoss.zul.ext.Sortable;
import org.zkoss.zul.impl.HeaderElement;

/**
 * A column header of a {@link Tree}. Its parent must be a {@link Treecols}.
 * A treecol shows the header of the cells below it, sets the width and the
 * maximal label length ({@link #setMaxlength}) of its column, and lets the user
 * sort the items by this column ({@link #setSort}).
 *
 * <p>Default {@link #getZclass}: "z-treecol" (since 5.0.0).
 * @author tomyeh
 */
public class Treecol extends HeaderElement {
	private static final long serialVersionUID = 20110131122933L;

	private String _sortDir = "natural";
	private transient Comparator<?> _sortAsc, _sortDsc;
	private String _sortAscNm = "none";
	private String _sortDscNm = "none";
	private int _maxlength;
	private boolean _ignoreSort = false;
	private boolean _isCustomAscComparator = false;
	private boolean _isCustomDscComparator = false;

	static {
		addClientEvent(Treecol.class, Events.ON_SORT, CE_DUPLICATE_IGNORE);
	}

	/**
	 * Constructs a treecol without a label.
	 */
	public Treecol() {
	}

	/**
	 * Constructs a treecol with a label.
	 * @param label the label, or null for no label
	 */
	public Treecol(String label) {
		super(label);
	}

	/**
	 * Constructs a treecol with a label and an image.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null or empty for no image
	 */
	public Treecol(String label, String src) {
		super(label, src);
	}

	/**
	 * Constructs a treecol with a label, an image and a width.
	 * @param label the label, or null for no label
	 * @param src the URI of the image, or null or empty for no image
	 * @param width the width of the column, or null or empty for no width
	 * @since 3.0.4
	 */
	public Treecol(String label, String src, String width) {
		super(label, src);
		setWidth(width);
	}

	/**
	 * Returns the tree that this treecol belongs to, or null if it is not in a tree.
	 * @return the tree, or null
	 */
	public Tree getTree() {
		final Component comp = getParent();
		return comp != null ? (Tree) comp.getParent() : null;
	}

	/**
	 * Returns the sort direction: "ascending", "descending" or "natural".
	 *
	 * <p>Default: "natural".
	 * @return "ascending", "descending" or "natural"
	 * @see #setSortDirection
	 * @since 5.0.6
	 */
	public String getSortDirection() {
		return _sortDir;
	}

	/**
	 * Sets the sort direction. It does not sort the items; it only shows how the
	 * tree is sorted, unless {@code org.zkoss.zul.tree.autoSort} is enabled (a custom
	 * attribute on the tree or an ancestor, or else the library property), in which
	 * case "ascending" and "descending" also sort the items.
	 *
	 * <p>{@link #sort(boolean)} maintains the sort direction for you; if you sort
	 * the items yourself, set the sort direction too.
	 * @param sortDir one of "ascending", "descending" and "natural"
	 * @throws WrongValueException if sortDir is null or another value
	 * @see #getSortDirection
	 * @since 5.0.6
	 */
	public void setSortDirection(String sortDir) throws WrongValueException {
		if (sortDir == null
				|| (!"ascending".equals(sortDir) && !"descending".equals(sortDir) && !"natural".equals(sortDir)))
			throw new WrongValueException("Unknown sort direction: " + sortDir);
		if (!Objects.equals(_sortDir, sortDir)) {
			_sortDir = sortDir;
			if (!"natural".equals(sortDir) && !_ignoreSort) {
				Tree tree = getTree();
				if (tree != null && tree.isAutosort()) {
					doSort("ascending".equals(sortDir));
				}
			}
			smartUpdate("sortDirection", _sortDir);
		}
	}

	/**
	 * Sets the type of the sorter, which sets the ascending and descending
	 * comparators ({@link #setSortAscending}, {@link #setSortDescending}):
	 * <ul>
	 * <li>"auto": a case-insensitive {@link TreeitemComparator} that compares the
	 * cell of this column, or, with a model, the model elements themselves, which
	 * must then be {@link Comparable}.</li>
	 * <li>"auto(FIELD_NAME1[,FIELD_NAME2] ...)": a case-sensitive
	 * {@link FieldComparator} that compares the given fields of the data of each item.
	 * "auto(LOWER(FIELD_NAME))" and "auto(UPPER(FIELD_NAME))" compare case-insensitively.</li>
	 * <li>"auto(<i>number</i>)": an {@link ArrayComparator}; the data of each item
	 * must be an array whose element at that index is {@link Comparable}.</li>
	 * <li>"client" or "client(number)": the browser sorts the items as strings or
	 * as numbers, without notifying the server, so the order of the items at the server
	 * no longer matches the browser. It does not work with a model or in the "paging" mold.</li>
	 * <li>"none": removes both comparators, so the user can no longer sort by this
	 * column on the server; it does not undo "client".</li>
	 * </ul>
	 * <p>The "auto" types keep a comparator you set with {@link #setSortAscending}
	 * or {@link #setSortDescending}. Other values and null are ignored.
	 * @param type the sorter type
	 * @throws UiException if it starts with "auto" but is neither "auto" nor in
	 * the form "auto(...)"
	 * @throws IllegalArgumentException if the text in the parentheses starts with a
	 * digit but is not a number
	 * @throws ClassNotFoundException not thrown: a failure to load a class is
	 * wrapped in a {@link UiException}
	 * @throws InstantiationException not thrown, see above
	 * @throws IllegalAccessException not thrown, see above
	 * @since 5.0.6
	 */
	public void setSort(String type) throws ClassNotFoundException, InstantiationException, IllegalAccessException {
		if (type == null)
			return;
		if (type.startsWith("client")) {
			try {
				setSortAscending(type);
				setSortDescending(type);
			} catch (Throwable ex) {
				throw UiException.Aide.wrap(ex); //not possible to throw ClassNotFoundException...
			}
		} else if ("auto".equals(type)) {
			if (getSortAscending() == null)
				setSortAscending(new TreeitemComparator(this, true, true));
			if (getSortDescending() == null)
				setSortDescending(new TreeitemComparator(this, false, true));
		} else if (!Strings.isBlank(type) && type.startsWith("auto")) {
			final int j = type.indexOf('(');
			final int k = type.lastIndexOf(')');
			if (j >= 0 && k >= 0) {
				final String name = type.substring(j + 1, k);
				char cc;
				int index = -1;
				if (name.length() > 0 && (cc = name.charAt(0)) >= '0' && cc <= '9')
					if ((index = Integer.parseInt(name)) < 0)
						throw new IllegalArgumentException("Nonnegative number is required: " + name);
				if (getSortAscending() == null || !_isCustomAscComparator) {
					if (index < 0)
						setSortAscending(new FieldComparator(name, true));
					else
						setSortAscending(new ArrayComparator(index, true));
					_isCustomAscComparator = false;
				}
				if (getSortDescending() == null || !_isCustomDscComparator) {
					if (index < 0)
						setSortDescending(new FieldComparator(name, false));
					else
						setSortDescending(new ArrayComparator(index, false));
					_isCustomDscComparator = false;
				}
			} else {
				throw new UiException("Unknown sort type: " + type);
			}
		} else if ("none".equals(type)) {
			setSortAscending((Comparator) null);
			setSortDescending((Comparator) null);
		}
	}

	/**
	 * Returns the comparator used to sort in ascending order, or null if there is none.
	 * @return the comparator, or null
	 * @see #setSortAscending(Comparator)
	 * @since 5.0.6
	 */
	public Comparator<?> getSortAscending() {
		return _sortAsc;
	}

	/**
	 * Sets the comparator used to sort in ascending order.
	 * @param sorter the comparator, or null so that the column cannot be sorted
	 * in ascending order
	 * @see #getSortAscending
	 * @since 5.0.6
	 */
	public void setSortAscending(Comparator<?> sorter) {
		if (!Objects.equals(_sortAsc, sorter)) {
			_sortAsc = sorter;
			_isCustomAscComparator = _sortAsc != null;
			String nm = _isCustomAscComparator ? "fromServer" : "none";
			if (!_sortAscNm.equals(nm)) {
				_sortAscNm = nm;
				smartUpdate("sortAscending", _sortAscNm);
			}
		}
	}

	/**
	 * Sets the comparator used to sort in ascending order by its class name.
	 * A name starting with "client" makes the browser sort the items (see {@link #setSort}).
	 * @param clsnm the class name of the comparator, or null or empty for no comparator
	 * @throws ClassNotFoundException if the class cannot be found
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws IllegalAccessException if the constructor of the class is not accessible
	 * @throws UiException if the class does not implement {@link Comparator}
	 * @see #getSortAscending
	 * @since 5.0.6
	 */
	public void setSortAscending(String clsnm)
			throws ClassNotFoundException, InstantiationException, IllegalAccessException {
		if (!Strings.isBlank(clsnm) && clsnm.startsWith("client") && !_sortAscNm.equals(clsnm)) {
			_sortAscNm = clsnm;
			smartUpdate("sortAscending", clsnm);
		} else
			setSortAscending(toComparator(clsnm));
	}

	/**
	 * Returns the comparator used to sort in descending order, or null if there is none.
	 * @return the comparator, or null
	 * @see #setSortDescending(Comparator)
	 * @since 5.0.6
	 */
	public Comparator<?> getSortDescending() {
		return _sortDsc;
	}

	/**
	 * Sets the comparator used to sort in descending order.
	 * @param sorter the comparator, or null so that the column cannot be sorted
	 * in descending order
	 * @see #getSortDescending
	 * @since 5.0.6
	 */
	public void setSortDescending(Comparator<?> sorter) {
		if (!Objects.equals(_sortDsc, sorter)) {
			_sortDsc = sorter;
			_isCustomDscComparator = _sortDsc != null;
			String nm = _isCustomDscComparator ? "fromServer" : "none";
			if (!_sortDscNm.equals(nm)) {
				_sortDscNm = nm;
				smartUpdate("sortDescending", _sortDscNm);
			}
		}
	}

	/**
	 * Sets the comparator used to sort in descending order by its class name.
	 * A name starting with "client" makes the browser sort the items (see {@link #setSort}).
	 * @param clsnm the class name of the comparator, or null or empty for no comparator
	 * @throws ClassNotFoundException if the class cannot be found
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws IllegalAccessException if the constructor of the class is not accessible
	 * @throws UiException if the class does not implement {@link Comparator}
	 * @see #getSortDescending
	 * @since 5.0.6
	 */
	public void setSortDescending(String clsnm)
			throws ClassNotFoundException, InstantiationException, IllegalAccessException {
		if (!Strings.isBlank(clsnm) && clsnm.startsWith("client") && !_sortDscNm.equals(clsnm)) {
			_sortDscNm = clsnm;
			smartUpdate("sortDescending", clsnm);
		} else
			setSortDescending(toComparator(clsnm));
	}

	private Comparator<?> toComparator(String clsnm)
			throws ClassNotFoundException, InstantiationException, IllegalAccessException {
		if (clsnm == null || clsnm.length() == 0)
			return null;

		final Page page = getPage();
		final Class cls = page != null ? page.resolveClass(clsnm) : Classes.forNameByThread(clsnm);
		if (cls == null)
			throw new ClassNotFoundException(clsnm);
		if (!Comparator.class.isAssignableFrom(cls))
			throw new UiException("Comparator must be implemented: " + clsnm);
		return (Comparator<?>) cls.newInstance();
	}

	/**
	 * Returns the maximal number of characters shown in the label of this
	 * treecol and of the cells of its column.
	 *
	 * <p>Default: 0, which means no limit.
	 * @return the maximal length, or 0 for no limit
	 */
	public int getMaxlength() {
		return _maxlength;
	}

	/**
	 * Sets the maximal number of characters shown in the label of this
	 * treecol and of the cells of its column ({@link Treecell#getMaxlength}).
	 * @param maxlength the maximal length; 0 for no limit; a negative value is
	 * taken as 0
	 * @see #getMaxlength
	 */
	public void setMaxlength(int maxlength) {
		if (maxlength < 0)
			maxlength = 0;
		if (_maxlength != maxlength) {
			_maxlength = maxlength;
			smartUpdate("maxlength", maxlength);
		}
	}

	/**
	 * Returns the index of this treecol in its {@link Treecols}, starting at 0.
	 * @return the index, starting at 0
	 */
	public int getColumnIndex() {
		int j = 0;
		for (Iterator it = getParent().getChildren().iterator(); it.hasNext(); ++j)
			if (it.next() == this)
				break;
		return j;
	}

	/**
	 * Sorts the items ({@link Treeitem}) with {@link #getSortAscending} or
	 * {@link #getSortDescending}, unless they are already sorted in that direction.
	 *
	 * <p>If {@link #getSortDirection} already matches the requested direction, nothing
	 * happens. To sort anyway, call {@link #sort(boolean, boolean)} with force true.
	 * After sorting, it sets the sort direction of this treecol and resets the
	 * other treecols to "natural".
	 *
	 * <p>Without a model, it sorts the items of each level on their own. With a
	 * model ({@link Tree#getModel}), it calls {@link Sortable#sort}, so the model
	 * must implement {@link Sortable}.
	 * @param ascending true to sort with {@link #getSortAscending}; false with
	 * {@link #getSortDescending}
	 * @return whether the items are sorted; false if the comparator is not set,
	 * the direction already matches, or the treecol is not in a tree
	 * @throws UiException if {@link Tree#getModel} does not implement {@link Sortable}
	 * @since 5.0.6
	 */
	public boolean sort(boolean ascending) {
		final String dir = getSortDirection();
		if (ascending) {
			if ("ascending".equals(dir))
				return false;
		} else {
			if ("descending".equals(dir))
				return false;
		}
		return doSort(ascending);
	}
	
	/**
	 * Sorts the items ({@link Treeitem}) with {@link #getSortAscending} or
	 * {@link #getSortDescending}.
	 * @param ascending true to sort with {@link #getSortAscending}; false with
	 * {@link #getSortDescending}
	 * @param force whether to sort whatever {@link #getSortDirection} is;
	 * if false, it is the same as {@link #sort(boolean)}.
	 * If true, the sort direction is first reset to "natural", even if the method
	 * then returns false.
	 * @return whether the items are sorted; false if the comparator is not set,
	 * the treecol is not in a tree, or force is false and the direction already
	 * matches
	 * @throws UiException if {@link Tree#getModel} does not implement {@link Sortable}
	 * @since 5.0.6
	 */
	public boolean sort(boolean ascending, boolean force) {
		if (force)
			setSortDirection("natural");
		return sort(ascending);
	}

	@SuppressWarnings("unchecked")
	boolean doSort(boolean ascending) {
		final Comparator cmpr = ascending ? _sortAsc : _sortDsc;
		if (cmpr == null)
			return false;

		final Tree tree = getTree();
		if (tree == null)
			return false;

		//comparator might be zscript
		Scopes.beforeInterpret(this);
		try {
			final TreeModel model = tree.getModel();
			boolean isPagingMold = tree.inPagingMold();
			int activePg = isPagingMold ? tree.getPaginal().getActivePage() : 0;
			if (model != null) {
				if (!(model instanceof Sortable))
					throw new UiException(Sortable.class + " must be implemented in " + model.getClass().getName());
				((Sortable) model).sort(cmpr, ascending);
			} else {
				sort0(tree.getTreechildren(), cmpr);
			}
			if (isPagingMold)
				tree.getPaginal().setActivePage(activePg);
			// Because of maintaining the number of the visible item, we cause
			// the wrong active page when dynamically add/remove the item (i.e. sorting).
			// Therefore, we have to reset the correct active page.
		} finally {
			Scopes.afterInterpret();
		}

		_ignoreSort = true;
		for (Iterator it = tree.getTreecols().getChildren().iterator(); it.hasNext();) {
			final Treecol col = (Treecol) it.next();
			col.setSortDirection(col != this ? "natural" : ascending ? "ascending" : "descending");
		}
		_ignoreSort = false;

		// sometimes the items at client side are out of date
		tree.invalidate();

		return true;
	}

	/** Sorts the treechildren.
	 * @since 5.0.6
	 */
	@SuppressWarnings("unchecked")
	private static void sort0(Treechildren treechildren, Comparator cmpr) {
		if (treechildren == null)
			return;
		Components.sort(treechildren.getChildren(), cmpr);
		for (Iterator it = treechildren.getChildren().iterator(); it.hasNext();) {
			Treeitem item = (Treeitem) it.next();
			sort0(item.getTreechildren(), cmpr);
		}
	}

	/**
	 * Sorts the items in the other direction; it is the default handler of the
	 * onSort event. If the items are sorted in ascending order, it sorts them
	 * in descending order, and vice versa; if they are not sorted, it sorts them
	 * in ascending order, or in descending order if there is no ascending comparator.
	 * See {@link #sort(boolean)}.
	 * @since 5.0.6
	 */
	public void onSort() {
		final String dir = getSortDirection();
		if ("ascending".equals(dir))
			sort(false);
		else if ("descending".equals(dir))
			sort(true);
		else if (!sort(true))
			sort(false);
	}

	public String getZclass() {
		return _zclass == null ? "z-treecol" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (!"none".equals(_sortDscNm))
			render(renderer, "sortDescending", _sortDscNm);

		if (!"none".equals(_sortAscNm))
			render(renderer, "sortAscending", _sortAscNm);

		if (!"natural".equals(_sortDir))
			render(renderer, "sortDirection", _sortDir);

		if (_maxlength > 0)
			renderer.render("maxlength", _maxlength);
		org.zkoss.zul.impl.Utils.renderCrawlableText(getLabel());
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Treecols))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public Object clone() {
		final Treecol clone = (Treecol) super.clone();
		clone.fixClone();
		return clone;
	}

	private void fixClone() {
		if (_sortAsc instanceof TreeitemComparator) {
			final TreeitemComparator c = (TreeitemComparator) _sortAsc;
			if (c.getTreecol() == this && c.isAscending())
				_sortAsc = new TreeitemComparator(this, true, c.shallIgnoreCase());
		}
		if (_sortDsc instanceof TreeitemComparator) {
			final TreeitemComparator c = (TreeitemComparator) _sortDsc;
			if (c.getTreecol() == this && !c.isAscending())
				_sortDsc = new TreeitemComparator(this, false, c.shallIgnoreCase());
		}
	}

	//NOTE: they must be declared as private
	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		boolean written = false;
		if (_sortAsc instanceof TreeitemComparator) {
			final TreeitemComparator c = (TreeitemComparator) _sortAsc;
			if (c.getTreecol() == this && c.isAscending()) {
				s.writeBoolean(true);
				s.writeBoolean(c.shallIgnoreCase());
				s.writeBoolean(c.byValue());
				written = true;
			}
		}
		if (!written) {
			s.writeBoolean(false);
			if (_sortAsc instanceof Serializable) {
				s.writeObject(_sortAsc);
			} else if (_sortAsc != null) {
				throw new java.io.NotSerializableException(_sortAsc.getClass().getName());
			} else {
				s.writeObject(null);
			}
		}

		written = false;
		if (_sortDsc instanceof TreeitemComparator) {
			final TreeitemComparator c = (TreeitemComparator) _sortDsc;
			if (c.getTreecol() == this && !c.isAscending()) {
				s.writeBoolean(true);
				s.writeBoolean(c.shallIgnoreCase());
				s.writeBoolean(c.byValue());
				written = true;
			}
		}
		if (!written) {
			s.writeBoolean(false);
			if (_sortDsc instanceof Serializable) {
				s.writeObject(_sortDsc);
			} else if (_sortDsc != null) {
				throw new java.io.NotSerializableException(_sortDsc.getClass().getName());
			} else {
				s.writeObject(null);
			}
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		boolean b = s.readBoolean();
		if (b) {
			final boolean igcs = s.readBoolean();
			final boolean byval = s.readBoolean();
			_sortAsc = new TreeitemComparator(this, true, igcs, byval);
		} else {
			//bug #2830325 FieldComparator not castable to ListItemComparator
			_sortAsc = (Comparator) s.readObject();
		}

		b = s.readBoolean();
		if (b) {
			final boolean igcs = s.readBoolean();
			final boolean byval = s.readBoolean();
			_sortDsc = new TreeitemComparator(this, false, igcs, byval);
		} else {
			//bug #2830325 FieldComparator not castable to ListItemComparator
			_sortDsc = (Comparator) s.readObject();
		}
	}
}
