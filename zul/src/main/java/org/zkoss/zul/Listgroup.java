/* Listgroup.java

	Purpose:

	Description:

	History:
		Apr 23, 2008 10:34:35 AM , Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;

import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.OpenEvent;
import org.zkoss.zul.impl.GroupsListModel;
import org.zkoss.zul.impl.XulElement;

/**
 * An item that starts a group of items in a {@link Listbox}. The items after it,
 * up to the next group, belong to this group, and the user can open or close it
 * to show or hide them. A {@link Listgroupfoot} can end the group with a summary item.
 *
 * <p>Available in ZK PE and EE.
 *
 * <p>Event:
 * <ol>
 * <li>onOpen is sent when the user opens or closes this listgroup.</li>
 * </ol>
 *
 * <p>Default {@link #getZclass}: "z-listgroup" (since 5.0.0).
 * @author jumperchen
 * @since 3.5.0
 */
public class Listgroup extends Listitem {
	private boolean _open = true;
	private transient List<Listitem> _items;

	static {
		addClientEvent(Listgroup.class, Events.ON_OPEN, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
	}

	/**
	 * Constructs a listgroup with no label.
	 */
	public Listgroup() {
		init();
	}

	/**
	 * Constructs a listgroup with a label.
	 * @param label the label of the first cell
	 */
	public Listgroup(String label) {
		this();
		setLabel(label);
	}

	/**
	 * Constructs a listgroup with a label and a value.
	 * @param <T> the type of the value
	 * @param label the label of the first cell
	 * @param value the value of this listgroup, see {@link #getValue}
	 */
	public <T> Listgroup(String label, T value) {
		this();
		setLabel(label);
		setValue(value);
	}

	private void init() {
		_items = new AbstractList<Listitem>() {
			public int size() {
				return getItemCount();
			}

			public Iterator<Listitem> iterator() {
				return new IterItems();
			}

			public Listitem get(int index) {
				final Listbox lb = getListbox();
				if (lb == null)
					throw new IndexOutOfBoundsException("Index: " + index);
				return lb.getItemAtIndex(getIndex() + index + 1);
			}
		};
	}

	/**
	 * Returns a read-only list of the items in this group, without the listgroup
	 * itself and its {@link Listgroupfoot}.
	 * @return a read-only live view of the items
	 */
	public List<Listitem> getItems() {
		return _items;
	}

	/**
	 * Returns the number of items in this group, without the listgroup itself and
	 * its {@link Listgroupfoot}.
	 * @return the number of items in this group
	 */
	public int getItemCount() {
		final Listbox lb = getListbox();
		if (lb != null) {
			int[] g = lb.getGroupsInfoAt(getIndex(), true);
			if (g != null) {
				if (g[2] == -1)
					return g[1] - 1;
				else
					return g[1] - 2;
			}
		}
		return 0;
	}

	/**
	 * Returns this listgroup itself.
	 */
	public Listgroup getListgroup() {
		return this;
	}

	/**
	 * Returns the number of visible items ({@link Listitem#isVisible}) in this group,
	 * whether the group is open or not; the listgroup itself and its
	 * {@link Listgroupfoot} are not counted.
	 * @return the number of visible items in this group
	 * @since 3.5.1
	 */
	public int getVisibleItemCount() {
		int count = getItemCount();
		int visibleCount = 0;
		if (getNextSibling() instanceof Listitem) {
			Listitem item = (Listitem) getNextSibling();
			while (count-- > 0 && item != null) {
				if (item.isVisible())
					visibleCount++;
				if (!(item.getNextSibling() instanceof Listitem))
					break;
				item = (Listitem) item.getNextSibling();
			}
		}
		return visibleCount;
	}

	/**
	 * Returns the index of the {@link Listgroupfoot} of this group in the listbox
	 * (see {@link Listitem#getIndex}), or -1 if there is none.
	 * @return the index of the Listgroupfoot, or -1 if there is none
	 */
	public int getListgroupfootIndex() {
		final Listbox lb = (Listbox) getParent();
		if (lb != null) {
			int[] g = lb.getGroupsInfoAt(getIndex(), true);
			if (g != null)
				return g[2];
		}
		return -1;
	}

	/**
	 * Returns null if this group has no {@link Listgroupfoot}.
	 *
	 * <p>Despite its name, it does not return the {@link Listgroupfoot} of this group:
	 * if there is one, it throws {@link ClassCastException}. To get the
	 * listgroupfoot, call {@link Listbox#getItemAtIndex} with
	 * {@link #getListgroupfootIndex}.
	 * @return null if this group has no Listgroupfoot (see the description otherwise)
	 */
	public Listfoot getListfoot() {
		int index = getListgroupfootIndex();
		if (index < 0)
			return null;
		final Listbox lb = (Listbox) getParent();
		return (Listfoot) lb.getChildren().get(index);
	}

	/**
	 * Returns whether this listgroup is open, which shows its items.
	 *
	 * <p>Default: true.
	 * @return whether this listgroup is open
	 */
	public boolean isOpen() {
		return _open;
	}

	/**
	 * Sets whether this listgroup is open, which shows its items.
	 * @param open whether to open the group
	 * @see #isOpen
	 */
	public void setOpen(boolean open) {
		if (_open != open) {
			_open = open;
			smartUpdate("open", _open);
			final Listbox listbox = getListbox();
			if (listbox != null)
				listbox.addVisibleItemCount(isOpen() ? getVisibleItemCount() : -getVisibleItemCount());
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-listgroup" : _zclass;
	}

	public Object clone() {
		final Listgroup clone = (Listgroup) super.clone();
		clone.init();
		return clone;
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		init();
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (!isOpen())
			renderer.render("open", false);
	}

	/**
	 * Processes an AU request.
	 *
	 * <p>Default: in addition to what {@link XulElement#service(org.zkoss.zk.au.AuRequest, boolean)}
	 * handles, it handles onOpen.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_OPEN)) {
			OpenEvent evt = OpenEvent.getOpenEvent(request);
			_open = evt.isOpen();

			// Fix B70-ZK-2812.zul, that bind_clean should run after normal AU event.
			Events.postEvent(evt);

			final Listbox listbox = getListbox();
			if (listbox != null) {
				listbox.addVisibleItemCount(_open ? getVisibleItemCount() : -getVisibleItemCount());
				final ListModel model = listbox.getModel();
				if (model instanceof GroupsListModel) {
					// Listbox support ROD but Model doesn't support.
					// So, we have to update the open group manually.
					int gindex = listbox.getGroupIndex(getIndex());
					GroupsListModel groupsListModel = (GroupsListModel) model;
					GroupsModel gmodel = groupsListModel.getGroupsModel();
					int offset = listbox.getDataLoader().getOffset();
					if (offset > 0) {
						List groupsInfos = groupsListModel.getGroupsInfos();
						gindex += getGroupIndex(groupsInfos, offset) + 1;
					}
					if (_open)
						gmodel.addOpenGroup(gindex);
					else
						gmodel.removeOpenGroup(gindex);
				}
			}
		} else
			super.service(request, everError);
	}

	private static int getGroupIndex(List<int[]> groupInfo, int index) {
		int j = 0, gindex = -1;
		int[] g = null;
		for (Iterator<int[]> it = groupInfo.iterator(); it.hasNext(); ++j) {
			g = it.next();
			if (index == g[0])
				gindex = j;
			else if (index < g[0])
				break;
		}
		return gindex != -1 ? gindex
				: g != null && index < (g[0] + g[1]) ? (j - 1)
						: g != null && index == (g[0] + g[1]) && g[2] == -1 ? (j - 1) : gindex;
	}

	private class IterItems implements Iterator<Listitem> {
		private final Iterator<Listitem> _it = getListbox().getItems().listIterator(getIndex() + 1);
		private int _j;

		public boolean hasNext() {
			return _j < getItemCount();
		}

		public Listitem next() {
			++_j;
			return _it.next();
		}

		public void remove() {
			throw new UnsupportedOperationException();
		}
	}
}
