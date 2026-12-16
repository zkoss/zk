/* Group.java

	Purpose:

	Description:

	History:
		Apr 25, 2008 4:15:11 PM , Created by jumperchen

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

import org.zkoss.image.Images;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.OpenEvent;
import org.zkoss.zul.impl.GroupsListModel;
import org.zkoss.zul.impl.XulElement;

/**
 * A row that starts a group of rows in a {@link Grid}. The rows after it, up
 * to the next group, belong to this group, and the user can open or close it
 * to show or hide them. A {@link Groupfoot} can end the group with a summary row.
 *
 * <p>Available in ZK PE and EE.
 *
 * <p>Event:
 * <ol>
 * <li>onOpen is sent when the user opens or closes this group.</li>
 * </ol>
 *
 * <p>Default {@link #getZclass}: "z-group".
 *
 * <p>Each child other than a {@link Cell} is wrapped in
 * {@code td.z-group-inner > div.z-group-content} (with the default zclass), which carries the
 * group-cell style; override it with CSS, since the child's sclass does not reach the wrapper.
 * @author jumperchen
 * @since 3.5.0
 */
public class Group extends Row {
	private boolean _open = true;
	private transient List<Row> _items;

	static {
		addClientEvent(Group.class, Events.ON_OPEN, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
	}

	/**
	 * Constructs a group with no label.
	 */
	public Group() {
		init();
	}

	/**
	 * Constructs a group with a label.
	 * @param label the text of the label
	 */
	public Group(String label) {
		this();
		setLabel(label);
	}

	/**
	 * Constructs a group with a label and a value.
	 * @param <T> the type of the value
	 * @param label the text of the label
	 * @param value the value of this group, see {@link #getValue}
	 */
	public <T> Group(String label, T value) {
		this();
		setLabel(label);
		setValue(value);
	}

	private void init() {
		_items = new AbstractList<Row>() {
			public int size() {
				return getItemCount();
			}

			public Iterator<Row> iterator() {
				return new IterItems();
			}

			public Row get(int index) {
				final Rows rows = (Rows) getParent();
				if (rows != null) {
					int i = 0;
					for (Iterator<Component> it = rows.getChildren().listIterator(getIndex() + 1); it.hasNext()
							&& i <= index; i++) {
						if (i == index)
							return (Row) it.next();
						it.next();
					}
				}
				throw new IndexOutOfBoundsException("Index: " + index);
			}
		};
	}

	/**
	 * Returns a read-only list of the rows in this group, without the group
	 * itself and its {@link Groupfoot}.
	 * @return a live read-only list of the rows in this group
	 */
	public List<Row> getItems() {
		return _items;
	}

	/**
	 * Returns the number of rows in this group, without the group itself and its
	 * {@link Groupfoot}.
	 * @return the number of rows in this group, or 0 if there are none or this group
	 *         is not in a rows
	 */
	public int getItemCount() {
		final Rows rows = (Rows) getParent();
		if (rows != null) {
			int[] g = rows.getGroupsInfoAt(getIndex(), true);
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
	 * Returns this group itself.
	 */
	public Group getGroup() {
		return this;
	}

	/**
	 * Returns the number of visible rows ({@link Row#isVisible}) in this group,
	 * whether the group is open or not; the group itself and its {@link Groupfoot}
	 * are not counted.
	 * @return the number of visible rows
	 * @since 3.5.1
	 */
	public int getVisibleItemCount() {
		int count = getItemCount();
		int visibleCount = 0;
		Row row = (Row) getNextSibling();
		while (count-- > 0 && row != null) {
			if (row.isVisible())
				visibleCount++;
			row = (Row) row.getNextSibling();
		}
		return visibleCount;
	}

	/**
	 * Returns the index of the {@link Groupfoot} of this group in its {@link Rows},
	 * or -1 if there is none.
	 * @return the index, or -1 if there is no groupfoot
	 */
	public int getGroupfootIndex() {
		final Rows rows = (Rows) getParent();
		if (rows != null) {
			int[] g = rows.getGroupsInfoAt(getIndex(), true);
			if (g != null)
				return g[2];
		}
		return -1;
	}

	/**
	 * Returns the {@link Groupfoot} of this group, or null if there is none.
	 * @return the groupfoot, or null if there is none
	 */
	public Groupfoot getGroupfoot() {
		int index = getGroupfootIndex();
		if (index < 0)
			return null;
		final Rows rows = (Rows) getParent();
		return (Groupfoot) rows.getChildren().get(index);
	}

	/**
	 * Returns whether this group is open, which shows its rows.
	 *
	 * <p>Default: true.
	 * @return true if this group is open
	 */
	public boolean isOpen() {
		return _open;
	}

	/**
	 * Sets whether this group is open, which shows its rows.
	 *
	 * <p>If the grid is rendered from a model, do not call this method; open or
	 * close the group in the model instead, with {@link GroupsModel#addOpenGroup}
	 * and {@link GroupsModel#removeOpenGroup}.
	 * @param open whether to open the group
	 * @see #isOpen
	 */
	public void setOpen(boolean open) {
		if (_open != open) {
			_open = open;
			smartUpdate("open", _open);
			final Rows rows = (Rows) getParent();
			if (rows != null)
				rows.addVisibleItemCount(isOpen() ? getVisibleItemCount() : -getVisibleItemCount());
		}
	}

	/**
	 * Returns the HTML IMG tag of the open/close icon. It is used by component
	 * templates, not by applications.
	 * @return the IMG tag, followed by a space if the label is not empty
	 */
	public String getImgTag() {
		final StringBuffer sb = new StringBuffer(64).append("<img src=\"")
				.append(Images.BASE64SPACERIMAGE).append("\" class=\"")
				.append(getZclass()).append("-img ").append(getZclass()).append(isOpen() ? "-img-open" : "-img-close")
				.append("\" align=\"absmiddle\"/>");

		final String label = getLabel();
		if (label != null && label.length() > 0)
			sb.append(' ');

		return sb.toString(); //keep a space
	}

	/**
	 * Returns the value of the {@link Label} in the first cell of this group, or null
	 * if the first cell is neither a label nor a {@link Cell} whose first child is a label.
	 * @return the label, or null if there is none
	 */
	public String getLabel() {
		final Component cell = getFirstChild();
		if (cell != null) {
			if (cell instanceof Label)
				return ((Label) cell).getValue();
			else if (cell instanceof Cell) {
				final Component child = cell.getFirstChild();
				return child instanceof Label ? ((Label) child).getValue() : null;
			}
		}
		return null;
	}

	/**
	 * Sets the value of the {@link Label} that is the first child of this group,
	 * appending a new label if this group has no child.
	 *
	 * <p>If the first child is a {@link Cell}, the label is not put in the cell:
	 * the first child of the cell, if it is a label, is moved to the end of this group;
	 * otherwise a new label is appended. Either way, {@link #getLabel} reads the
	 * cell and does not find this label.
	 * @param label the text of the label
	 * @throws UiException if the first child is neither a {@link Label} nor a {@link Cell}
	 * @see #getLabel
	 */
	public void setLabel(String label) {
		autoFirstCell().setValue(label);
	}

	private Label autoFirstCell() {
		Component cell = getFirstChild();
		if (cell == null || cell instanceof Label || cell instanceof Cell) {
			if (cell == null)
				cell = new Label();
			if (cell instanceof Cell) {
				final Component child = cell.getFirstChild();
				if (child != null && child instanceof Label)
					cell = child;
				else
					cell = new Label();
			}
			cell.applyProperties();
			cell.setParent(this);
			return (Label) cell;
		}
		throw new UiException("Unsupported child for setLabel: " + cell);
	}

	public String getZclass() {
		return _zclass == null ? "z-group" : _zclass;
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

			final Rows rows = (Rows) getParent();
			if (rows != null) {
				rows.addVisibleItemCount(_open ? getVisibleItemCount() : -getVisibleItemCount());
				final Grid grid = getGrid();
				if (grid != null) {
					final ListModel model = grid.getModel();
					if (model instanceof GroupsListModel) {
						int gindex = rows.getGroupIndex(grid.getDataLoader().getOffset() + getIndex());
						GroupsListModel groupsListModel = (GroupsListModel) model;
						GroupsModel gmodel = groupsListModel.getGroupsModel();
						int offset = grid.getDataLoader().getOffset();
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

	private class IterItems implements Iterator<Row> {
		private final Iterator<Component> _it = getParent().getChildren().listIterator(getIndex() + 1);
		private int _j;

		public boolean hasNext() {
			return _j < getItemCount();
		}

		public Row next() {
			++_j;
			return (Row) _it.next();
		}

		public void remove() {
			throw new UnsupportedOperationException();
		}
	}

	public Object clone() {
		final Group clone = (Group) super.clone();
		clone.init();
		return clone;
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		init();
	}
}
