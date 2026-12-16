/* Column.java

	Purpose:
		
	Description:
		
	History:
		Tue Oct 25 16:02:36     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Objects;
import org.zkoss.lang.Strings;
import org.zkoss.mesg.Messages;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Components;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SortEvent;
import org.zkoss.zk.ui.ext.Scopes;
import org.zkoss.zul.ext.GroupsSortableModel;
import org.zkoss.zul.ext.Sortable;
import org.zkoss.zul.impl.HeaderElement;
import org.zkoss.zul.mesg.MZul;

/**
 * A column of a {@link Grid}. Its parent must be a {@link Columns}.
 * A column shows the header of the cells below it, and lets the user sort
 * ({@link #setSort}) and group ({@link #group}) the rows by this column.
 *
 * <p>Default {@link #getZclass}: "z-column" (since 3.5.0).
 *
 * @author tomyeh
 */
public class Column extends HeaderElement {
	private String _sortDir = "natural";
	private transient Comparator<?> _sortAsc, _sortDsc;
	private String _sortAscNm = "none";
	private String _sortDscNm = "none";
	private Object _value;
	private boolean _ignoreSort = false;
	private boolean _isCustomAscComparator = false;
	private boolean _isCustomDscComparator = false;
	/** Responsive column visibility flag. Default true (visible in stacking).
	 * @since 11.0.0 */
	private boolean _responsiveVisible = true;

	static {
		addClientEvent(Column.class, Events.ON_SORT, CE_DUPLICATE_IGNORE);
		addClientEvent(Column.class, Events.ON_GROUP, CE_DUPLICATE_IGNORE);
		addClientEvent(Column.class, Events.ON_UNGROUP, CE_DUPLICATE_IGNORE);
	}

	/**
	 * Constructs a column with no label.
	 */
	public Column() {
	}

	/**
	 * Constructs a column with a label.
	 * @param label the label, or null for no label
	 */
	public Column(String label) {
		super(label);
	}

	/**
	 * Constructs a column with a label and an image.
	 * @param label the label, or null or empty for no label
	 * @param src the URI of the image, or null for no image
	 */
	public Column(String label, String src) {
		super(label, src);
	}

	/**
	 * Constructs a column with a label, an image and a width.
	 * @param label the label, or null or empty for no label
	 * @param src the URI of the image, or null or empty for no image
	 * @param width the width of the column, or null or empty for no width
	 * @since 3.0.4
	 */
	public Column(String label, String src, String width) {
		super(label, src);
		setWidth(width);
	}

	/**
	 * Returns the grid that contains this column, or null if the column is not in a grid.
	 * @return the grid, or null if the column is not in a grid
	 */
	public Grid getGrid() {
		final Component parent = getParent();
		return parent != null ? (Grid) parent.getParent() : null;
	}

	/**
	 * Returns the sort direction: "ascending", "descending" or "natural".
	 *
	 * <p>Default: "natural".
	 * @return "ascending", "descending" or "natural"
	 * @see #setSortDirection
	 */
	public String getSortDirection() {
		return _sortDir;
	}

	/**
	 * Sets the sort direction. It does not sort the rows; it only shows how the
	 * grid is sorted, unless the custom attribute {@code org.zkoss.zul.grid.autoSort}
	 * is enabled, in which case "ascending" and "descending" also sort the rows.
	 *
	 * <p>{@link #sort(boolean)} maintains the sort direction for you; if you sort
	 * the rows yourself, set the sort direction too.
	 * @param sortDir one of "ascending", "descending" and "natural"
	 * @throws WrongValueException if sortDir is null or another value
	 * @see #getSortDirection
	 */
	public void setSortDirection(String sortDir) throws WrongValueException {
		if (sortDir == null
				|| (!"ascending".equals(sortDir) && !"descending".equals(sortDir) && !"natural".equals(sortDir)))
			throw new WrongValueException("Unknown sort direction: " + sortDir);
		if (!Objects.equals(_sortDir, sortDir)) {
			_sortDir = sortDir;
			if (!"natural".equals(sortDir) && !_ignoreSort) {
				Grid grid = getGrid();
				if (grid != null && grid.isAutosort()) {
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
	 * <li>"auto": a case-sensitive {@link RowComparator} that compares the cell
	 * of this column, or, with a model, the model elements themselves, which must
	 * then be {@link Comparable}.</li>
	 * <li>"auto(FIELD_NAME1[,FIELD_NAME2] ...)" (since 3.5.3): a case-sensitive
	 * {@link FieldComparator} that compares the given fields of the data of each row.
	 * "auto(LOWER(FIELD_NAME))" and "auto(UPPER(FIELD_NAME))" compare case-insensitively.</li>
	 * <li>"auto(<i>number</i>)" (since 5.0.6): an {@link ArrayComparator}; the data of
	 * each row must be an array whose element at that index is {@link Comparable}.</li>
	 * <li>"client" or "client(number)": the browser sorts the rows as strings or
	 * as numbers, without notifying the server, so the order of the rows at the server
	 * no longer matches the browser. It does not work with a model (since 5.0.0) or with groups.</li>
	 * <li>"none": removes both comparators and sets the sort direction to "natural",
	 * so the user can no longer sort by this column on the server;
	 * it does not undo "client".</li>
	 * </ul>
	 * <p>The "auto" types keep a comparator you set with {@link #setSortAscending}
	 * or {@link #setSortDescending}. Other values and null are ignored.
	 * @param type the sorter type
	 * @throws UiException if it starts with "auto" but is neither "auto" nor in
	 * the form "auto(...)"
	 * @throws IllegalArgumentException if the text in the parentheses starts with a
	 * digit but is not a number
	 * @throws ClassNotFoundException if the class of the comparator cannot be found
	 * @throws InstantiationException if the comparator cannot be instantiated
	 * @throws IllegalAccessException if the constructor of the comparator is not accessible
	 * @since 3.5.3
	 */
	public void setSort(String type) throws ClassNotFoundException, InstantiationException, IllegalAccessException {
		if (type == null)
			return;
		if (type.startsWith("client")) {
			setSortAscending(type);
			setSortDescending(type);
		} else if ("auto".equals(type)) {
			if (getSortAscending() == null)
				setSortAscending(new RowComparator(this, true, false, false));
			if (getSortDescending() == null)
				setSortDescending(new RowComparator(this, false, false, false));
		} else if (type.startsWith("auto")) {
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
			setSortDirection("natural");
		}
	}

	/**
	 * Returns the comparator used to sort in ascending order, or null if there is none.
	 * @return the comparator, or null if there is none
	 * @see #setSortAscending(Comparator)
	 */
	public Comparator<?> getSortAscending() {
		return _sortAsc;
	}

	/**
	 * Sets the comparator used to sort in ascending order.
	 * @param sorter the comparator, or null so that the column cannot be sorted
	 * in ascending order. With groups, pass a {@link GroupComparator} to control
	 * grouping: {@link GroupComparator#compareGroup} groups the rows and
	 * {@link GroupComparator#compare} sorts the rows within a group. With a plain
	 * {@link Comparator}, {@link Comparator#compare} does both.
	 * @see #getSortAscending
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
	 * A name starting with "client" makes the browser sort the rows (see {@link #setSort}).
	 * @param clsnm the class name of the comparator, or null or empty for no comparator
	 * @throws ClassNotFoundException if the class cannot be found
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws IllegalAccessException if the constructor of the class is not accessible
	 * @throws UiException if the class does not implement {@link Comparator}
	 * @see #getSortAscending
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
	 * @return the comparator, or null if there is none
	 * @see #setSortDescending(Comparator)
	 */
	public Comparator<?> getSortDescending() {
		return _sortDsc;
	}

	/**
	 * Sets the comparator used to sort in descending order.
	 * @param sorter the comparator, or null so that the column cannot be sorted
	 * in descending order. With groups, pass a {@link GroupComparator} to control
	 * grouping: {@link GroupComparator#compareGroup} groups the rows and
	 * {@link GroupComparator#compare} sorts the rows within a group. With a plain
	 * {@link Comparator}, {@link Comparator#compare} does both.
	 * @see #getSortDescending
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
	 * A name starting with "client" makes the browser sort the rows (see {@link #setSort}).
	 * @param clsnm the class name of the comparator, or null or empty for no comparator
	 * @throws ClassNotFoundException if the class cannot be found
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws IllegalAccessException if the constructor of the class is not accessible
	 * @throws UiException if the class does not implement {@link Comparator}
	 * @see #getSortDescending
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
	 * Sorts the rows ({@link Row}) with {@link #getSortAscending} or
	 * {@link #getSortDescending}, unless they are already sorted in that direction.
	 *
	 * <p>If {@link #getSortDirection} already matches the requested direction, nothing
	 * happens. To sort anyway, call {@link #sort(boolean, boolean)} with force true.
	 * After sorting, it sets the sort direction of this column and resets the
	 * other columns to "natural".
	 *
	 * <p>Without a model, it sorts the rows themselves; each group is sorted
	 * on its own. With a model ({@link Grid#getModel}), it calls
	 * {@link Sortable#sort} (or {@link GroupsSortableModel#sort} for a groups model),
	 * so the model must implement it.
	 * @param ascending true to sort with {@link #getSortAscending}; false with
	 * {@link #getSortDescending}
	 * @return whether the rows are sorted; false if the comparator is not set,
	 * the direction already matches, or the column is not in a grid with rows
	 * @throws UiException if {@link Grid#getModel} does not implement {@link Sortable}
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
	 * Sorts the rows ({@link Row}) with {@link #getSortAscending} or
	 * {@link #getSortDescending}.
	 * @param ascending true to sort with {@link #getSortAscending}; false with
	 * {@link #getSortDescending}
	 * @param force whether to sort whatever {@link #getSortDirection} is;
	 * if false, it is the same as {@link #sort(boolean)}.
	 * If true, the sort direction is first reset to "natural", even if the method
	 * then returns false.
	 * @return whether the rows are sorted; false if the comparator is not set
	 * or the column is not in a grid with rows
	 * @throws UiException if {@link Grid#getModel} does not implement {@link Sortable}
	 */
	public boolean sort(boolean ascending, boolean force) {
		if (force)
			setSortDirection("natural");
		return sort(ascending);
	}

	boolean doSort(boolean ascending) {
		final Comparator<?> cmpr = ascending ? _sortAsc : _sortDsc;
		if (cmpr == null)
			return false;

		final Grid grid = getGrid();
		if (grid == null)
			return false;
		final Rows rows = grid.getRows();
		if (rows == null)
			return false;

		//comparator might be zscript
		Scopes.beforeInterpret(this);
		try {
			final ListModel<?> model = grid.getModel();
			boolean isPagingMold = grid.inPagingMold();
			int activePg = isPagingMold ? grid.getPaginal().getActivePage() : 0;
			if (model != null) {
				if (model instanceof GroupsSortableModel) {
					sortGroupsModel(grid, (GroupsSortableModel) model, cmpr, ascending);
				} else {
					if (!(model instanceof Sortable))
						throw new UiException("Sortable must be implemented in " + model.getClass());
					sortListModel((Sortable) model, cmpr, ascending);
				}
			} else {
				sort0(grid, cmpr);
			}
			if (isPagingMold)
				grid.getPaginal().setActivePage(activePg);
			// Because of maintaining the number of the visible item, we cause
			// the wrong active page when dynamically add/remove the item (i.e. sorting).
			// Therefore, we have to reset the correct active page.
		} finally {
			Scopes.afterInterpret();
		}
		fixDirection(grid, ascending);

		// sometimes the items at client side are out of date
		grid.getRows().invalidate();
		return true;
	}

	@SuppressWarnings("unchecked")
	private void sortGroupsModel(Grid grid, GroupsSortableModel model, Comparator cmpr, boolean ascending) {
		model.sort(cmpr, ascending, grid.getColumns().getChildren().indexOf(this));
	}

	@SuppressWarnings("unchecked")
	private void sortListModel(Sortable model, Comparator cmpr, boolean ascending) {
		model.sort(cmpr, ascending);
	}

	/** Sorts the rows. If with group, each group is sorted independently.
	 */
	@SuppressWarnings("unchecked")
	private static void sort0(Grid grid, Comparator cmpr) {
		final Rows rows = grid.getRows();
		if (rows.hasGroup())
			for (Group g : rows.getGroups()) {
				int index = g.getIndex() + 1;
				Components.sort(rows.getChildren(), index, index + g.getItemCount(), cmpr);
			}
		else
			Components.sort(rows.getChildren(), cmpr);
	}

	private void fixDirection(Grid grid, boolean ascending) {
		_ignoreSort = true;
		for (Iterator it = grid.getColumns().getChildren().iterator(); it.hasNext();) {
			final Column hd = (Column) it.next();
			hd.setSortDirection(hd != this ? "natural" : ascending ? "ascending" : "descending");
		}
		_ignoreSort = false;
	}

	/**
	 * Groups the rows ({@link Row}) by this column and sorts them, with
	 * {@link #getSortAscending} or {@link #getSortDescending}.
	 *
	 * <p>Without a model, it removes the existing groups and inserts a {@link Group}
	 * before each run of rows that the comparator treats as equal; the label of the
	 * group is taken from the {@link Label} of the cell of this column. With a model,
	 * it calls {@link GroupsSortableModel#group}.
	 * @param ascending true to use {@link #getSortAscending}; false to use
	 * {@link #getSortDescending}
	 * @return whether the rows are grouped; false if the comparator is not set,
	 * {@link #getSortDirection} already matches, the column is not in a grid, or the
	 * grid has neither a model nor rows
	 * @throws UiException if {@link Grid#getModel} does not implement
	 * {@link GroupsSortableModel}
	 * @since 3.5.0
	 */
	public boolean group(boolean ascending) {
		final String dir = getSortDirection();
		if (ascending) {
			if ("ascending".equals(dir))
				return false;
		} else {
			if ("descending".equals(dir))
				return false;
		}
		final Comparator<?> cmpr = ascending ? _sortAsc : _sortDsc;
		if (cmpr == null)
			return false;

		final Grid grid = getGrid();
		if (grid == null)
			return false;

		//comparator might be zscript
		Scopes.beforeInterpret(this);
		try {
			final ListModel model = grid.getModel();
			int index = grid.getColumns().getChildren().indexOf(this);
			if (model != null) {
				if (!(model instanceof GroupsSortableModel))
					throw new UiException(
							GroupsSortableModel.class + " must be implemented in " + model.getClass().getName());
				groupGroupsModel((GroupsSortableModel) model, cmpr, ascending, index);
			} else {
				final Rows rows = grid.getRows();
				if (rows == null)
					return false; //Avoid grid with null group		
				if (rows.hasGroup()) {
					for (Group group : new ArrayList<Group>(rows.getGroups()))
						group.detach(); // Groupfoot is removed automatically, if any.
				}

				Comparator<?> cmprx;
				if (cmpr instanceof GroupComparator) {
					cmprx = new GroupToComparator((GroupComparator) cmpr);
				} else {
					cmprx = cmpr;
				}

				final List<Component> children = new LinkedList<Component>(rows.getChildren());
				rows.getChildren().clear();
				sortCollection(children, cmprx);

				Row previous = null;
				for (Iterator<Component> it = children.iterator(); it.hasNext();) {
					final Row row = (Row) it.next();
					it.remove();
					if (previous == null || compare(cmprx, previous, row) != 0) {
						final List<Component> cells = row.getChildren();
						if (cells.size() < index)
							throw new IndexOutOfBoundsException("Index: " + index + " but size: " + cells.size());
						Group group;
						Component cell = cells.get(index);
						if (cell instanceof Label) {
							String val = ((Label) cell).getValue();
							group = new Group(val);
						} else {
							Component cc = cell.getFirstChild();
							if (cc instanceof Label) {
								String val = ((Label) cc).getValue();
								group = new Group(val);
							} else {
								group = new Group(Messages.get(MZul.GRID_OTHER));
							}
						}
						rows.appendChild(group);
					}
					rows.appendChild(row);
					previous = row;
				}

				if (cmprx != cmpr)
					sort0(grid, cmpr); //need to sort each group
			}
		} finally {
			Scopes.afterInterpret();
		}

		fixDirection(grid, ascending);

		// sometimes the items at client side are out of date
		grid.getRows().invalidate();
		return true;
	}

	@SuppressWarnings("unchecked")
	private void groupGroupsModel(GroupsSortableModel model, Comparator cmpr, boolean ascending, int index) {
		model.group(cmpr, ascending, index);
	}

	@SuppressWarnings("unchecked")
	private static void sortCollection(List<Component> comps, Comparator cmpr) {
		Collections.sort(comps, cmpr);
	}

	@SuppressWarnings("unchecked")
	private static int compare(Comparator cmpr, Object a, Object b) {
		return cmpr.compare(a, b);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (!"none".equals(_sortDscNm))
			render(renderer, "sortDescending", _sortDscNm);

		if (!"none".equals(_sortAscNm))
			render(renderer, "sortAscending", _sortAscNm);

		if (!"natural".equals(_sortDir))
			render(renderer, "sortDirection", _sortDir);

		if (!_responsiveVisible)
			// Direct renderer.render — the AbstractComponent.render(..., boolean)
			// helper skips false values (treats false as default). We need the
			// false to reach the client widget so the stacking-hide class is
			// applied. ContentRenderer#render(String, boolean) renders regardless.
			renderer.render("responsiveVisible", _responsiveVisible);

		org.zkoss.zul.impl.Utils.renderCrawlableText(getLabel());
	}

	/**
	 * Returns whether this column is visible when the grid is in responsive
	 * (stacking) mode. Unlike the grid's {@code responsiveColumns}, a list of
	 * breakpoints, it is a single flag for this column.
	 *
	 * <p>Hiding the column needs ZK EE; ZK CE only keeps the value.
	 *
	 * <p>Default: true.
	 * @return true if the column is visible in stacking mode
	 * @since 11.0.0
	 */
	public boolean isResponsiveVisible() {
		return _responsiveVisible;
	}

	/**
	 * Sets whether this column is visible when the grid is in responsive
	 * (stacking) mode. A column hidden this way is still visible when the grid is
	 * shown as a table.
	 * @param responsiveVisible false to hide the column in stacking mode
	 * @see #isResponsiveVisible
	 * @since 11.0.0
	 */
	public void setResponsiveVisible(boolean responsiveVisible) {
		if (_responsiveVisible != responsiveVisible) {
			_responsiveVisible = responsiveVisible;
			smartUpdate("responsiveVisible", _responsiveVisible);
		}
	}

	/**
	 * Returns the value of this column. It can be any object you want; it stays on
	 * the server and is not sent to the browser.
	 *
	 * <p>Default: null.
	 * @param <T> the type of the value
	 * @return the value, or null if none
	 * @since 3.6.0
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue() {
		return (T) _value;
	}

	/**
	 * Sets the value of this column. It can be any object you want.
	 * @param <T> the type of the value
	 * @param value the value
	 * @see #getValue
	 * @since 3.6.0
	 */
	public <T> void setValue(T value) {
		_value = value;
	}

	/**
	 * Sorts the rows in the direction of the event; it is the default handler
	 * of the onSort event. See {@link #sort(boolean)}.
	 * @param event the sort event
	 * @since 5.0.8
	 */
	public void onSort(SortEvent event) {
		sort(event.isAscending());
	}

	/**
	 * Internal use only.
	 * @param event the sort event
	 * @since 6.5.0
	 */
	public void onGroupLater(SortEvent event) {
		group(event.isAscending());
	}

	/**
	 * Removes the groups and sorts the rows ({@link Row}) with
	 * {@link #getSortAscending} or {@link #getSortDescending}.
	 * If that comparator is not set, nothing happens. With a model, only the sort
	 * direction is updated.
	 * @param ascending true to use {@link #getSortAscending}; false to use
	 * {@link #getSortDescending}
	 * @since 6.5.0
	 */
	public void ungroup(boolean ascending) {
		final Comparator<?> cmpr = ascending ? _sortAsc : _sortDsc;
		if (cmpr != null) {

			final Grid grid = getGrid();
			if (grid.getModel() == null) {

				// comparator might be zscript
				Scopes.beforeInterpret(this);
				try {
					final Rows rows = grid.getRows();
					if (rows != null) {
						if (rows.hasGroup()) {
							for (Group group : new ArrayList<Group>(rows.getGroups()))
								group.detach(); // Groupfoot is removed
												// automatically, if any.
						}

						Comparator<?> cmprx;
						if (cmpr instanceof GroupComparator) {
							cmprx = new GroupToComparator((GroupComparator) cmpr);
						} else {
							cmprx = cmpr;
						}

						final List<Component> children = new LinkedList<Component>(rows.getChildren());
						rows.getChildren().clear();
						sortCollection(children, cmprx);
						for (Component c : children)
							rows.appendChild(c);
					}
				} finally {
					Scopes.afterInterpret();
				}
			}
			fixDirection(grid, ascending);

			// sometimes the items at client side are out of date
			grid.getRows().invalidate();
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-column" : _zclass;
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Columns))
			throw new UiException("Unsupported parent for column: " + parent);
		super.beforeParentChanged(parent);
	}

	/**
	 * Processes an AU request.
	 *
	 * <p>Default: in addition to what its superclass handles, it handles onSort,
	 * onGroup and onUngroup.
	 * @since 5.0.8
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_SORT)) {
			SortEvent evt = SortEvent.getSortEvent(request);
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_GROUP)) {
			final Map<String, Object> data = request.getData();
			final boolean ascending = AuRequests.getBoolean(data, "");
			Events.postEvent(new SortEvent(cmd, this, ascending));

			// internal use, and it should be invoked after onGroup event.
			Events.postEvent(-1000, new SortEvent("onGroupLater", this, ascending));
		} else if (cmd.equals(Events.ON_UNGROUP)) {
			final Map<String, Object> data = request.getData();
			final boolean ascending = AuRequests.getBoolean(data, "");
			ungroup(ascending);
			Events.postEvent(new SortEvent(cmd, request.getComponent(), ascending));
		} else
			super.service(request, everError);
	}

	public Object clone() {
		final Column clone = (Column) super.clone();
		clone.fixClone();
		return clone;
	}

	private void fixClone() {
		if (_sortAsc instanceof RowComparator) {
			final RowComparator c = (RowComparator) _sortAsc;
			if (c.getColumn() == this && c.isAscending())
				_sortAsc = new RowComparator(this, true, c.shallIgnoreCase(), false);
		}
		if (_sortDsc instanceof RowComparator) {
			final RowComparator c = (RowComparator) _sortDsc;
			if (c.getColumn() == this && !c.isAscending())
				_sortDsc = new RowComparator(this, false, c.shallIgnoreCase(), false);
		}
	}

	//NOTE: they must be declared as private
	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		boolean written = false;
		if (_sortAsc instanceof RowComparator) {
			final RowComparator c = (RowComparator) _sortAsc;
			if (c.getColumn() == this && c.isAscending()) {
				s.writeBoolean(true);
				s.writeBoolean(c.shallIgnoreCase());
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
		if (_sortDsc instanceof RowComparator) {
			final RowComparator c = (RowComparator) _sortDsc;
			if (c.getColumn() == this && !c.isAscending()) {
				s.writeBoolean(true);
				s.writeBoolean(c.shallIgnoreCase());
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
			_sortAsc = new RowComparator(this, true, igcs, false);
		} else {
			//bug #2830325 FieldComparator not castable to ListItemComparator
			_sortAsc = (Comparator<?>) s.readObject();
		}

		b = s.readBoolean();
		if (b) {
			final boolean igcs = s.readBoolean();
			_sortDsc = new RowComparator(this, false, igcs, false);
		} else {
			//bug #2830325 FieldComparator not castable to ListItemComparator
			_sortDsc = (Comparator<?>) s.readObject();
		}
	}

	private static class GroupToComparator implements Comparator {
		private final GroupComparator _gcmpr;

		private GroupToComparator(GroupComparator gcmpr) {
			_gcmpr = gcmpr;
		}

		@SuppressWarnings("unchecked")
		public int compare(Object o1, Object o2) {
			return _gcmpr.compareGroup(o1, o2);
		}
	}
}
