/* SimpleGroupsModel.java

	Purpose:
		
	Description:
		
	History:
		Sep 2, 2008 9:50:12 AM     2008, Created by Dennis.Chen

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.zkoss.lang.Objects;
import org.zkoss.util.ArraysX;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.util.ComponentCloneListener;
import org.zkoss.zul.event.GroupsDataEvent;
import org.zkoss.zul.ext.GroupsSortableModel;

/**
 * A {@link GroupsModel} whose data is grouped already: you give the children
 * of each group, and optionally the head, the foot and the open state of
 * each group. The groups do not change: {@link #group} does nothing unless
 * a subclass overrides it, and {@link #sort} only sorts the children within
 * each group. To let the user regroup the data, use {@link GroupsModelArray}.
 *
 * <pre>{@code
 * String[][] data = {{"Apple", "Banana"}, {"Carrot"}};
 * String[] heads = {"Fruit", "Vegetable"};
 * grid.setModel(new SimpleGroupsModel<String, String, Object, Object>(data, heads));
 * }</pre>
 *
 * <p>The constructors that take arrays copy the data into new lists; those
 * that take lists use the given lists directly, so sorting reorders them.
 * Without heads, the head of a group is the list of its children.
 * All groups are open unless the open states are given.
 *
 * <p>It implements {@link ComponentCloneListener} (since 6.0.0):
 * {@link #willClone} returns a copy of this model.
 *
 * <p>Generics:
 * <dl>
 * <dt>D</dt><dd>The class of each data</dd>
 * <dt>H</dt><dd>The class of each group header</dd>
 * <dt>F</dt><dd>The class of each group footer</dd>
 * <dt>E</dt><dd>The class of each selection. It is the common base class
 * of D, H, F. In other words, D, H and F must extend from E.</dd>
 * </dl>
 * @author Dennis.Chen
 * @since 3.5.0
 * @see GroupsModel
 * @see GroupsModelArray
 * @see ComponentCloneListener
 */
public class SimpleGroupsModel<D, H, F, E> extends AbstractGroupsModel<D, Object, F, E>
		implements GroupsSortableModel<D>, ComponentCloneListener, Cloneable {

	/**
	 * The children of each group: {@code _data.get(i)} holds the children of
	 * group {@code i}.
	 */
	protected List<List<D>> _data;

	/**
	 * The head of each group, or null if no heads were given.
	 */
	protected List<H> _heads;

	/**
	 * The foot of each group, or null if no feet were given. A null element
	 * means the group has no foot.
	 */
	protected List<F> _foots;

	/**
	 * Whether each group is open, or null if every group is open.
	 */
	protected boolean[] _opens;

	/**
	 * The comparator of the last {@link #sort}, or null if it was never called.
	 */
	protected Comparator<D> _sorting;

	/**
	 * The {@code ascending} argument of the last {@link #sort}.
	 */
	protected boolean _sortDir;

	/**
	 * Creates a model from a two-dimensional array: {@code data[0]} holds the
	 * children of the first group, {@code data[1]} those of the second group,
	 * and so on. Groups may have different numbers of children.
	 *
	 * <p>The data is copied into new lists. The groups have no head data (the
	 * head of a group is the list of its children) and no foot.
	 *
	 * @param data the children of each group
	 * @throws NullPointerException if {@code data} is null
	 */
	public SimpleGroupsModel(D[][] data) {
		this(data, null, (F[]) null);
	}

	/**
	 * Creates a model from a two-dimensional array of children and the head of
	 * each group. The data is copied into new lists. The groups have no foot.
	 * @param data the children of each group; see {@link #SimpleGroupsModel(Object[][])}
	 * @param heads the head of each group, returned by {@link #getGroup}, or
	 * null to use the list of the children as the head
	 * @throws NullPointerException if {@code data} is null
	 */
	public SimpleGroupsModel(D[][] data, H[] heads) {
		this(data, heads, (F[]) null);
	}

	/**
	 * Creates a model from a two-dimensional array of children and the head
	 * and foot of each group. The data is copied into new lists.
	 * @param data the children of each group; see {@link #SimpleGroupsModel(Object[][])}
	 * @param heads the head of each group, returned by {@link #getGroup}, or
	 * null to use the list of the children as the head
	 * @param foots the foot of each group, or null for no feet. A group whose
	 * element is null, or missing, has no foot.
	 * @throws NullPointerException if {@code data} is null
	 */
	public SimpleGroupsModel(D[][] data, H[] heads, F[] foots) {
		this(data != null ? ArraysX.asList(data) : (List<List<D>>) null,
				heads != null ? ArraysX.asList(heads) : (List<H>) null,
				foots != null ? ArraysX.asList(foots) : (List<F>) null);
	}

	/**
	 * Creates a model from a two-dimensional array of children and the head,
	 * foot and open state of each group. The data is copied into new lists.
	 * @param data the children of each group; see {@link #SimpleGroupsModel(Object[][])}
	 * @param heads the head of each group, returned by {@link #getGroup}, or
	 * null to use the list of the children as the head
	 * @param foots the foot of each group, or null for no feet. A group whose
	 * element is null, or missing, has no foot.
	 * @param closes despite its name, whether each group is <b>open</b>:
	 * {@code true} opens the group. A group without an element is open; null
	 * opens every group.
	 * @throws NullPointerException if {@code data} is null
	 */
	public SimpleGroupsModel(D[][] data, H[] heads, F[] foots, boolean[] closes) {
		this(data != null ? ArraysX.asList(data) : (List<List<D>>) null,
				heads != null ? ArraysX.asList(heads) : (List<H>) null,
				foots != null ? ArraysX.asList(foots) : (List<F>) null, closes);
	}

	/**
	 * Creates a model from a two-dimensional list: {@code data.get(0)} holds
	 * the children of the first group, {@code data.get(1)} those of the second
	 * group, and so on. Groups may have different numbers of children.
	 *
	 * <p>The lists are used directly, not copied: {@link #sort} reorders the
	 * list of each group, so they must be modifiable to be sorted. The groups
	 * have no head data (the head of a group is the list of its children) and
	 * no foot.
	 *
	 * @param data the children of each group
	 * @throws NullPointerException if {@code data} is null
	 * @since 6.0.1
	 */
	public SimpleGroupsModel(List<List<D>> data) {
		this(data, null, null);
	}

	/**
	 * Creates a model from a two-dimensional list of children and the head of
	 * each group. The lists are used directly, not copied. The groups have no
	 * foot.
	 * @param data the children of each group; see {@link #SimpleGroupsModel(List)}
	 * @param heads the head of each group, returned by {@link #getGroup}, or
	 * null to use the list of the children as the head
	 * @throws NullPointerException if {@code data} is null
	 * @since 6.0.1
	 */
	public SimpleGroupsModel(List<List<D>> data, List<H> heads) {
		this(data, heads, null);
	}

	/**
	 * Creates a model from a two-dimensional list of children and the head and
	 * foot of each group. The lists are used directly, not copied.
	 * @param data the children of each group; see {@link #SimpleGroupsModel(List)}
	 * @param heads the head of each group, returned by {@link #getGroup}, or
	 * null to use the list of the children as the head
	 * @param foots the foot of each group, or null for no feet. A group whose
	 * element is null, or missing, has no foot.
	 * @throws NullPointerException if {@code data} is null
	 * @since 6.0.1
	 */
	public SimpleGroupsModel(List<List<D>> data, List<H> heads, List<F> foots) {
		if (data == null)
			throw new NullPointerException();
		_data = data;
		_heads = heads;
		_foots = foots;
	}

	/**
	 * Creates a model from a two-dimensional list of children and the head,
	 * foot and open state of each group. The lists are used directly, not
	 * copied; the open states are copied.
	 * @param data the children of each group; see {@link #SimpleGroupsModel(List)}
	 * @param heads the head of each group, returned by {@link #getGroup}, or
	 * null to use the list of the children as the head
	 * @param foots the foot of each group, or null for no feet. A group whose
	 * element is null, or missing, has no foot.
	 * @param closes despite its name, whether each group is <b>open</b>:
	 * {@code true} opens the group. A group without an element is open; null
	 * opens every group.
	 * @throws NullPointerException if {@code data} is null
	 * @since 6.0.1
	 */
	public SimpleGroupsModel(List<List<D>> data, List<H> heads, List<F> foots, boolean[] closes) {
		if (data == null)
			throw new NullPointerException();
		_data = data;
		_heads = heads;
		_foots = foots;
		if (closes != null) {
			int length = _data.size();
			int paramLen = Math.min(closes.length, length);
			_opens = new boolean[length];
			for (int i = 0; i < paramLen; i++)
				_opens[i] = closes[i];
			for (int i = paramLen; i < length; i++)
				_opens[i] = true;
		}
	}

	public D getChild(int groupIndex, int index) {
		return _data.get(groupIndex).get(index);
	}

	public int getChildCount(int groupIndex) {
		return _data.get(groupIndex).size();
	}

	/** Returns the head of the group: the element of the heads given to the
	 * constructor, or the list of the group's children ({@code List<D>}) if
	 * no heads were given.
	 */
	public Object getGroup(int groupIndex) {
		return _heads == null ? _data.get(groupIndex) : _heads.get(groupIndex);
	}

	public int getGroupCount() {
		return _data.size();
	}

	public F getGroupfoot(int groupIndex) {
		return _foots == null ? null : _foots.get(groupIndex);
	}

	public boolean hasGroupfoot(int groupIndex) {
		return _foots != null && groupIndex > -1 && groupIndex < _foots.size() && _foots.get(groupIndex) != null;
	}

	public boolean isGroupOpened(int groupIndex) {
		return _opens == null || _opens[groupIndex];
	}

	/** {@inheritDoc}
	 * <p>On a change, it fires a {@link GroupsDataEvent#GROUPS_OPENED} event.
	 * Unlike what {@link GroupsModel#addOpenGroup} describes, it returns true,
	 * without any change, while the model was created without a {@code closes}
	 * array and no group has been closed since.
	 */
	public boolean addOpenGroup(int groupIndex) {
		return setOpenGroup0(groupIndex, true);
	}

	/** {@inheritDoc}
	 * <p>On a change, it fires a {@link GroupsDataEvent#GROUPS_OPENED} event.
	 */
	public boolean removeOpenGroup(int groupIndex) {
		return setOpenGroup0(groupIndex, false);
	}

	/** Opens or closes the group at the specified index. It implements
	 * {@link #addOpenGroup} and {@link #removeOpenGroup}.
	 * <p>On a change, it fires a {@link GroupsDataEvent#GROUPS_OPENED} event.
	 * @param groupIndex the index of the group
	 * @param open whether to open the group
	 * @return true if the state changed, or if {@code open} is true while the
	 * model was created without a {@code closes} array and no group has been
	 * closed since; false otherwise
	 */
	public boolean setOpenGroup0(int groupIndex, boolean open) {
		if (_opens == null) {
			if (open)
				return true; // _opens == null means all open
			int length = getGroupCount();
			_opens = new boolean[length];
			for (int i = 0; i < length; i++)
				_opens[i] = true;
		}
		if (_opens[groupIndex] != open) {
			_opens[groupIndex] = open;
			fireEvent(GroupsDataEvent.GROUPS_OPENED, groupIndex, -1, -1);
			return true;
		}
		return false;
	}

	/**
	 * Does nothing: the groups of this model are fixed. A subclass can
	 * override it to regroup the data by changing {@link #_data},
	 * {@link #_heads}, {@link #_foots} and {@link #_opens}, and then firing a
	 * {@link GroupsDataEvent#GROUPS_RESET} event with {@link #fireEvent}.
	 */
	public void group(Comparator<D> cmpr, boolean ascending, int colIndex) {
	}

	/**
	 * Sorts the children of each group with the given comparator, by calling
	 * {@link #sortGroupData(Object, List, Comparator, boolean, int)} (since
	 * 6.0.1) for each group; the order of the groups does not change.
	 * It keeps {@code cmpr} and {@code ascending} for {@link #getSortDirection}
	 * and fires a {@link GroupsDataEvent#STRUCTURE_CHANGED} event.
	 * @param cmpr the comparator that decides the order
	 * @param ascending kept for {@link #getSortDirection}; the order comes
	 * from {@code cmpr}
	 * @param colIndex the index of the column, passed to
	 * {@link #sortGroupData(Object, List, Comparator, boolean, int)}
	 */
	public void sort(Comparator<D> cmpr, boolean ascending, int colIndex) {
		_sorting = cmpr;
		_sortDir = ascending;
		for (int i = 0, j = _data.size(); i < j; i++) {
			List<D> d = _data.get(i);
			sortGroupData(_heads == null ? d : _heads.get(i), d, cmpr, ascending, colIndex);
		}
		fireEvent(GroupsDataEvent.STRUCTURE_CHANGED, -1, -1, -1);
	}

	/** @deprecated As of release 6.0.1, replaced with {@link #sortGroupData(Object, List, Comparator, boolean, int)}.
	 * @param group the head of the group
	 * @param groupdata the children of the group; the default implementation sorts
	 * a list copy, so this array keeps its order
	 * @param cmpr the comparator that decides the order
	 * @param ascending whether the order is ascending
	 * @param colIndex the index of the column
	 */
	@Deprecated
	protected void sortGroupData(Object group, D[] groupdata, Comparator<D> cmpr, boolean ascending, int colIndex) {
		sortGroupData(group, ArraysX.asList(groupdata), cmpr, ascending, colIndex);
	}

	/**
	 * Sorts the children of one group in place. It fires no event.
	 * <p>Default: {@code Collections.sort(groupdata, cmpr)}; {@code ascending}
	 * and {@code colIndex} are ignored.
	 * @param group the head of the group (the same as {@link #getGroup})
	 * @param groupdata the children of the group to sort
	 * @param cmpr the comparator that decides the order
	 * @param ascending whether the order is ascending
	 * @param colIndex the index of the column
	 * @since 6.0.1
	 */
	protected void sortGroupData(Object group, List<D> groupdata, Comparator<D> cmpr, boolean ascending, int colIndex) {
		Collections.sort(groupdata, cmpr);
	}

	/** Returns a copy of this model, as {@link AbstractGroupsModel#clone} does,
	 * with copies of the data, head and foot lists and of the open states.
	 * The lists are copied one level deep: the list of children of each
	 * group is shared with this model.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		SimpleGroupsModel clone = (SimpleGroupsModel) super.clone();
		if (_data != null)
			clone._data = new ArrayList(_data);
		if (_heads != null)
			clone._heads = new ArrayList(_heads);
		if (_foots != null)
			clone._foots = new ArrayList(_foots);
		if (_opens != null)
			clone._opens = (boolean[]) ArraysX.duplicate(_opens);
		if (_sorting != null)
			clone._sorting = _sorting;
		if (_sortDir)
			clone._sortDir = true;
		return clone;
	}

	/**
	 * Returns {@link #clone()}.
	 * @since 6.0.0
	 */
	public Object willClone(Component comp) {
		return clone();
	}

	/** Returns "ascending" or "descending" if {@code cmpr} equals the
	 * comparator of the last {@link #sort}, according to its
	 * {@code ascending} argument; otherwise "natural".
	 */
	@Override
	public String getSortDirection(Comparator<D> cmpr) {
		if (Objects.equals(_sorting, cmpr))
			return _sortDir ? "ascending" : "descending";
		return "natural";
	}
}
