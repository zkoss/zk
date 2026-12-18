/*GroupsModelArray.java

	Purpose:
		
	Description:
		
	History:
		Sep 3, 2008 9:50:12 AM     2008, Created by Dennis.Chen

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

import org.zkoss.lang.Objects;
import org.zkoss.util.ArraysX;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.util.ComponentCloneListener;
import org.zkoss.zul.event.GroupsDataEvent;
import org.zkoss.zul.ext.GroupsSortableModel;

/**
 * An array-based {@link GroupsModel} that groups the data itself.
 * It takes an array of elements that are not grouped yet and a comparator;
 * elements that the comparator considers equal form a group.
 * For groups that are already formed and never regrouped, use
 * {@link SimpleGroupsModel}.
 *
 * <pre>{@code
 * Object[][] data = {{"Fruit", "Apple"}, {"Vegetable", "Carrot"}, {"Fruit", "Banana"}};
 * GroupsModelArray<Object[], Object, Object, Object> model =
 *     new GroupsModelArray<>(data, new ArrayComparator<>(0, true));
 * grid.setModel(model); // two groups, with the heads "Fruit" and "Vegetable"
 * }</pre>
 *
 * <p>The data is grouped by the constructor, and again by {@link #group}
 * when the user groups a {@link Listbox} or {@link Grid} by a column.
 * Grouping takes three steps, each a protected method a subclass can
 * override: {@link #sortDataInGroupOrder}, {@link #organizeGroup} and
 * {@link #sortGroupData}. If the comparator is a {@link GroupComparator},
 * {@link GroupComparator#compareGroup} sorts and groups the data and
 * {@link Comparator#compare} sorts the elements within each group;
 * otherwise {@link Comparator#compare} sorts and groups the data and the
 * third step is skipped.
 *
 * <p>By default, the head of a group is its first element or, if that
 * element is an array with more than {@code col} items, its item at the column
 * index ({@link #createGroupHead});
 * groups have no foot ({@link #createGroupFoot}) and are open
 * ({@link #createGroupOpen}).
 *
 * <p>The comparator decides the order; the {@code ascending} argument of
 * {@link #group} is only passed to the protected methods, and that of
 * {@link #sort} is also kept for {@link #getSortDirection}.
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
 * @since 5.0.5
 * @see GroupsModel
 * @see SimpleGroupsModel
 * @see GroupComparator
 * @see ComponentCloneListener
 */
public class GroupsModelArray<D, H, F, E> extends AbstractGroupsModel<D, H, F, E>
		implements GroupsSortableModel<D>, ComponentCloneListener, Cloneable {

	/**
	 * The data before grouping, sorted in the group order by
	 * {@link #sortDataInGroupOrder}.
	 */
	protected D[] _nativedata;

	/**
	 * The comparator given to the constructor.
	 */
	protected Comparator<D> _comparator;

	/**
	 * The children of each group: {@code _data[i]} holds the children of
	 * group {@code i}. Generated in {@link #organizeGroup}.
	 */
	protected D[][] _data;

	/**
	 * The head of each group, generated in {@link #organizeGroup}.
	 */
	protected Object[] _heads;

	/**
	 * The foot of each group, or null for a group without foot. Generated in
	 * {@link #organizeGroup}.
	 */
	protected Object[] _foots;

	/**
	 * Whether each group is open. Generated in {@link #organizeGroup}.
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
	 * Creates a model that groups a copy of the given array with the given
	 * comparator. It is the same as {@code GroupsModelArray(data, cmpr, 0, true)}.
	 * @param data the elements to group. The array is copied, so its order is
	 * not changed.
	 * @param cmpr the comparator that groups the data. Implement
	 * {@link GroupComparator} to group with
	 * {@link GroupComparator#compareGroup} and sort within each group with
	 * {@link Comparator#compare}.
	 * @throws IllegalArgumentException if {@code data} or {@code cmpr} is null
	 */
	public GroupsModelArray(D[] data, Comparator<D> cmpr) {
		this(data, cmpr, 0);
	}

	/**
	 * Creates a model that groups a copy of the given array with the given
	 * comparator. It is the same as {@code GroupsModelArray(data, cmpr, col, true)}.
	 * @param data the elements to group. The array is copied, so its order is
	 * not changed.
	 * @param cmpr the comparator that groups the data. Implement
	 * {@link GroupComparator} to group with
	 * {@link GroupComparator#compareGroup} and sort within each group with
	 * {@link Comparator#compare}.
	 * @param col the index of the column the comparator compares. It is
	 * passed to the protected grouping methods; by default,
	 * {@link #createGroupHead} uses it to pick the head from an array element.
	 * @throws IllegalArgumentException if {@code data} or {@code cmpr} is null
	 */
	public GroupsModelArray(D[] data, Comparator<D> cmpr, int col) {
		this(data, cmpr, col, true); //clone
	}

	/**
	 * Creates a model that groups the given array with the given comparator.
	 * @param data the elements to group
	 * @param cmpr the comparator that groups the data. Implement
	 * {@link GroupComparator} to group with
	 * {@link GroupComparator#compareGroup} and sort within each group with
	 * {@link Comparator#compare}.
	 * @param col the index of the column the comparator compares. It is
	 * passed to the protected grouping methods; by default,
	 * {@link #createGroupHead} uses it to pick the head from an array element.
	 * @param clone whether to copy {@code data} first. If false, the model
	 * uses the array directly and sorts it in place.
	 * @throws IllegalArgumentException if {@code data} or {@code cmpr} is null
	 * @since 5.0.6
	 */
	public GroupsModelArray(D[] data, Comparator<D> cmpr, int col, boolean clone) {
		if (data == null || cmpr == null)
			throw new IllegalArgumentException("null parameter");
		_nativedata = clone ? (D[]) ArraysX.duplicate(data) : data;
		_comparator = cmpr;
		group(_comparator, true, col);
	}

	public D getChild(int groupIndex, int index) {
		return _data[groupIndex][index];
	}

	public int getChildCount(int groupIndex) {
		return _data[groupIndex].length;
	}

	@SuppressWarnings("unchecked")
	public H getGroup(int groupIndex) {
		return (H) _heads[groupIndex];
	}

	public int getGroupCount() {
		return _data.length;
	}

	@SuppressWarnings("unchecked")
	public F getGroupfoot(int groupIndex) {
		return (F) _foots[groupIndex];
	}

	public boolean hasGroupfoot(int groupIndex) {
		return _foots == null ? false : _foots[groupIndex] != null;
	}

	/** Sorts the children of each group with the given comparator, by calling
	 * {@link #sortGroupData} for each group; the order of the groups does not
	 * change. It keeps {@code cmpr} and {@code ascending} for
	 * {@link #getSortDirection} and fires a
	 * {@link GroupsDataEvent#STRUCTURE_CHANGED} event.
	 * @param cmpr the comparator that decides the order
	 * @param ascending kept for {@link #getSortDirection}; the order comes
	 * from {@code cmpr}
	 * @param col the index of the column, passed to {@link #sortGroupData}
	 */
	public void sort(Comparator<D> cmpr, boolean ascending, int col) {
		_sorting = cmpr;
		_sortDir = ascending;
		sortAllGroupData(cmpr, ascending, col);

		fireEvent(GroupsDataEvent.STRUCTURE_CHANGED, -1, -1, -1);
	}

	/** Groups all data again with the given comparator, as described in the
	 * class documentation, and fires a {@link GroupsDataEvent#GROUPS_RESET}
	 * event. The heads, feet and open states of the groups are created again.
	 * @param cmpr the comparator that groups the data; a
	 * {@link GroupComparator} also sorts within each group
	 * @param ascending passed to the protected grouping methods; the order
	 * comes from {@code cmpr}
	 * @param col the index of the column, passed to the protected grouping
	 * methods
	 */
	public void group(final Comparator<D> cmpr, boolean ascending, int col) {
		Comparator<D> cmprx;
		if (cmpr instanceof GroupComparator) {
			cmprx = new Comparator<D>() {
				public int compare(D o1, D o2) {
					return ((GroupComparator<D>) cmpr).compareGroup(o1, o2);
				}
			};
		} else {
			cmprx = cmpr;
		}

		sortDataInGroupOrder(cmprx, ascending, col); //use comparator from constructor to sort native data
		organizeGroup(cmprx, col);
		if (cmprx != cmpr)
			sortAllGroupData(cmpr, ascending, col); //sort by original comparator

		fireEvent(GroupsDataEvent.GROUPS_RESET, -1, -1, -1);
	}

	/** {@inheritDoc}
	 * <p>On a change, it fires a {@link GroupsDataEvent#GROUPS_OPENED} event.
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

	private boolean setOpenGroup0(int groupIndex, boolean open) {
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
			fireEvent(GroupsDataEvent.GROUPS_OPENED, groupIndex, groupIndex, groupIndex);
			return true;
		}
		return false;
	}

	public boolean isGroupOpened(int groupIndex) {
		return _opens == null || _opens[groupIndex];
	}

	/**
	 * Sorts data in each group, the group order will not change. invoke this method doesn't fire event.
	 */
	private void sortAllGroupData(Comparator<D> cmpr, boolean ascending, int col) {
		for (int i = 0; i < _data.length; i++) {
			sortGroupData(getGroup(i), _data[i], cmpr, ascending, col);
		}
	}

	/**
	 * Sorts the children of one group. It fires no event.
	 *
	 * <p>It is the last of the three grouping steps (see
	 * {@link #sortDataInGroupOrder} and {@link #organizeGroup}), run only when
	 * the grouping comparator is a {@link GroupComparator}; {@link #sort}
	 * also calls it for each group.
	 *
	 * <p>Default: {@code Arrays.sort(groupdata, cmpr)}; {@code ascending} and
	 * {@code col} are ignored.
	 * @param group the head of the group
	 * @param groupdata the children of the group, sorted in place
	 * @param cmpr the comparator that decides the order
	 * @param ascending whether the order is ascending
	 * @param col the index of the column
	 */
	protected void sortGroupData(H group, D[] groupdata, Comparator<D> cmpr, boolean ascending, int col) {
		Arrays.sort(groupdata, cmpr);
	}

	/**
	 * Splits the data, already sorted by {@link #sortDataInGroupOrder}, into
	 * groups. It is the second of the three grouping steps.
	 *
	 * <p>Consecutive elements of {@link #_nativedata} for which
	 * {@code cmpr.compare} returns 0 form a group. For each group, it fills
	 * {@link #_data}, and fills {@link #_heads}, {@link #_foots} and
	 * {@link #_opens} by calling {@link #createGroupHead},
	 * {@link #createGroupFoot} and {@link #createGroupOpen}.
	 *
	 * @param cmpr the comparator that compares the data in the group order.
	 * It is never a {@link GroupComparator}: for one, it is a comparator that
	 * calls {@link GroupComparator#compareGroup}.
	 * @param col the index of the column
	 */
	@SuppressWarnings("unchecked")
	protected void organizeGroup(Comparator<D> cmpr, int col) {
		List<List<D>> group = new LinkedList<List<D>>();
		List<D> gdata = null;
		D last = null;
		D curr = null;

		for (int i = 0; i < _nativedata.length; i++) {
			curr = _nativedata[i];
			if (last == null || cmpr.compare(last, curr) != 0) {
				gdata = new LinkedList<D>();
				group.add(gdata);
			}
			gdata.add(curr);
			last = _nativedata[i];
		}

		List<D>[] gd = new List[group.size()];
		group.toArray(gd);

		Class<?> classD = _nativedata.getClass().getComponentType();
		_data = (D[][]) Array.newInstance(classD, gd.length, 0); //new D[gd.length][];
		_foots = new Object[gd.length];
		_heads = new Object[gd.length];
		_opens = new boolean[_data.length];

		for (int i = 0; i < gd.length; i++) {
			gdata = gd[i];
			_data[i] = (D[]) Array.newInstance(classD, gdata.size());
			gdata.toArray(_data[i]);
			_heads[i] = createGroupHead(_data[i], i, col);
			_foots[i] = createGroupFoot(_data[i], i, col);
			_opens[i] = createGroupOpen(_data[i], i, col);
		}
	}

	/**
	 * Creates the head of a group. It is called by {@link #organizeGroup}.
	 * <p>Default: the first element of the group or, if that element is an
	 * array with more than {@code col} items, its item at {@code col}.
	 * @param groupdata the elements of the group
	 * @param index the index of the group
	 * @param col the index of the column
	 * @return the head of the group
	 */
	@SuppressWarnings("unchecked")
	protected H createGroupHead(D[] groupdata, int index, int col) {
		final D o = groupdata[0];
		return o != null && o.getClass().isArray() && col < Array.getLength(o) ? (H) Array.get(o, col) : (H) o;
	}

	/**
	 * Creates the foot of a group. It is called by {@link #organizeGroup}.
	 * <p>Default: null, meaning the group has no foot.
	 * @param groupdata the elements of the group
	 * @param index the index of the group
	 * @param col the index of the column
	 * @return the foot of the group, or null for no foot
	 */
	protected F createGroupFoot(D[] groupdata, int index, int col) {
		return null;
	}

	/**
	 * Sorts {@link #_nativedata} in the group order, so all elements of the
	 * first group come before those of the second group, and so on. It is the
	 * first of the three grouping steps.
	 *
	 * <p>Default: {@code Arrays.sort(_nativedata, cmpr)};
	 * {@code ascending} and {@code colIndex} are ignored.
	 *
	 * @param cmpr the comparator that compares the data in the group order.
	 * It is never a {@link GroupComparator}: for one, it is a comparator that
	 * calls {@link GroupComparator#compareGroup}.
	 * @param ascending whether the order is ascending
	 * @param colIndex the index of the column
	 */
	protected void sortDataInGroupOrder(Comparator<D> cmpr, boolean ascending, int colIndex) {
		Arrays.sort(_nativedata, cmpr);
	}

	/**
	 * Returns whether a group is open when it is created. It is called by
	 * {@link #organizeGroup}.
	 * <p>Default: true.
	 * @param groupdata the elements of the group
	 * @param index the index of the group
	 * @param col the index of the column
	 * @return whether the group is open
	 * @since 6.0.0
	 */
	protected boolean createGroupOpen(D[] groupdata, int index, int col) {
		return true;
	}

	/** Returns a copy of this model, as {@link AbstractGroupsModel#clone} does,
	 * with copies of the data, head, foot and open-state arrays. The arrays
	 * are copied one level deep: the child array of each group is shared
	 * with this model.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		GroupsModelArray clone = (GroupsModelArray) super.clone();
		if (_nativedata != null)
			clone._nativedata = ArraysX.duplicate(_nativedata);
		if (_data != null)
			clone._data = ArraysX.duplicate(_data);
		if (_heads != null)
			clone._heads = ArraysX.duplicate(_heads);
		if (_foots != null)
			clone._foots = ArraysX.duplicate(_foots);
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

	/** Returns whether the given object is a {@code GroupsModelArray} with
	 * equal data, compared element by element in the current order of
	 * {@link #_nativedata}. The grouping and the selection are not compared.
	 */
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o instanceof GroupsModelArray) {
			return Arrays.equals(_nativedata, ((GroupsModelArray) o)._nativedata);
		}
		return false;
	}

	public int hashCode() {
		return Arrays.hashCode(_nativedata);
	}

	public String toString() {
		return Objects.toString(_nativedata);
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
