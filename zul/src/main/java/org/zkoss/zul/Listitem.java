/* Listitem.java

	Purpose:
		
	Description:
		
	History:
		Wed Jun 15 17:38:52     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.Serializable;
import java.util.HashMap;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.IntegerPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zul.impl.LoadStatus;
import org.zkoss.zul.impl.XulElement;

/**
 * An item of a {@link Listbox}. Its parent must be a {@link Listbox}, and each
 * child must be a {@link Listcell}, usually one for each column. In the "select"
 * mold of the listbox, an item is shown as an option of an HTML select element.
 *
 * <p>Default {@link #getZclass}: "z-listitem" (since 5.0.0).
 *
 * @author tomyeh
 */
public class Listitem extends XulElement {

	private transient Object _value;
	private int _index = -1; //no parent at beginning
	private boolean _selected, _disabled, _selectable = true;
	/** whether the content of this item is loaded; used if
	 * the listbox owning this item is using a list model.
	 */
	private boolean _loaded;

	/**
	 * Constructs an item with no cells.
	 */
	public Listitem() {
	}

	/**
	 * Constructs an item with one {@link Listcell} that shows the label.
	 * @param label the label of the first cell
	 */
	public Listitem(String label) {
		setLabel(label);
	}

	/**
	 * Constructs an item with one {@link Listcell} that shows the label, and a value.
	 * @param <T> the type of the value
	 * @param label the label of the first cell
	 * @param value the value of this item, see {@link #getValue}
	 */
	public <T> Listitem(String label, T value) {
		setLabel(label);
		setValue(value);
	}

	/**
	 * Returns the listbox that it belongs to, or null if it has no parent.
	 * It is the same as {@link #getParent}.
	 * @return the listbox, or null if it has no parent
	 */
	public Listbox getListbox() {
		return (Listbox) getParent();
	}

	/**
	 * Returns the {@link Listgroup} that this item belongs to, or null if there is none.
	 * @return the listgroup, or null if there is none
	 * @since 3.5.0
	 */
	public Listgroup getListgroup() {
		final Listbox lb = getListbox();
		if (lb != null)
			return lb.getListgroupAt(getIndex());
		return null;
	}

	public String getZclass() {
		return _zclass == null ? "z-listitem" : _zclass;
	}

	/**
	 * Returns whether the user can select this item.
	 *
	 * <p>Default: true.
	 * @return whether the user can select this item
	 * @since 8.0.0
	 */
	public boolean isSelectable() {
		return _selectable;
	}

	/**
	 * Sets whether the user can select this item. Making it not selectable also
	 * deselects it. In the checkmark mode of the listbox ({@link Listbox#isCheckmark}),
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
	 * Returns the maximal number of characters of the label shown in the "select"
	 * mold of the listbox. It is the same as {@link Listbox#getMaxlength},
	 * or 0 if the item is not in a listbox.
	 * @return the maximal number of characters, or 0 if not in a listbox
	 */
	public int getMaxlength() {
		final Listbox listbox = getListbox();
		return listbox != null ? listbox.getMaxlength() : 0;
	}

	/**
	 * Returns the value of this item. It can be any object you want.
	 *
	 * <p>A String value is sent to the browser when the item is rendered. In the
	 * "select" mold, or if the listbox has a name ({@link Listbox#getName}) so that
	 * it is submitted with an HTML form, a later change of the value is sent too;
	 * use a String value in that case.
	 *
	 * <p>Default: null.
	 * @param <T> the type of the value
	 * @return the value, or null if not set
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
		if (!Objects.equals(_value, value)) {
			_value = value;

			final Listbox listbox = getListbox();
			if (listbox != null)
				if (listbox.inSelectMold())
					smartUpdate("value", _value);
				else if (listbox.getName() != null)
					smartUpdate("value", _value);
		}
	}

	/**
	 * Returns whether this item is disabled, so the user cannot select it.
	 *
	 * <p>Default: false.
	 * @return whether this item is disabled
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Sets whether this item is disabled, so the user cannot select it.
	 * @param disabled whether to disable the item
	 * @see #isDisabled
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", _disabled);
		}
	}

	/**
	 * Returns whether this item is selected.
	 *
	 * <p>Default: false.
	 * @return whether this item is selected
	 */
	public boolean isSelected() {
		return _selected;
	}

	/**
	 * Sets whether this item is selected. In a listbox, it is the same as
	 * {@link Listbox#toggleItemSelection} when the state changes, so in single
	 * selection mode selecting this item deselects the others.
	 * @param selected whether to select the item
	 * @see #isSelected
	 */
	public void setSelected(boolean selected) {
		if (_selected != selected) {
			final Listbox listbox = (Listbox) getParent();
			if (listbox != null) {
				//Note: we don't update it here but let its parent does the job
				listbox.toggleItemSelection(this);
			} else {
				_selected = selected;
			}
		}
	}

	/**
	 * Returns the label of the first {@link Listcell}, or null if there is no cell.
	 * @return the label, or null if there is no cell
	 */
	public String getLabel() {
		final Listcell cell = (Listcell) getFirstChild();
		return cell != null ? cell.getLabel() : null;
	}

	/**
	 * Sets the label of the first {@link Listcell}, creating the cell if there is none.
	 * @param label the label
	 * @see #getLabel
	 */
	public void setLabel(String label) {
		autoFirstCell().setLabel(label);
	}

	private Listcell autoFirstCell() {
		Listcell cell = (Listcell) getFirstChild();
		if (cell == null) {
			cell = new Listcell();
			cell.applyProperties();
			cell.setParent(this);
		}
		return cell;
	}

	/**
	 * Returns the image of the first {@link Listcell}, or null if there is no cell.
	 * @return the URI of the image, or null if there is no cell or the cell has no image
	 */
	public String getImage() {
		final Listcell cell = (Listcell) getFirstChild();
		return cell != null ? cell.getImage() : null;
	}

	/**
	 * Sets the image of the first {@link Listcell}, creating the cell if there is none.
	 * @param image the URI of the image
	 * @see #getImage
	 */
	public void setImage(String image) {
		autoFirstCell().setImage(image);
	}

	/**
	 * Returns the index of this item in the listbox, starting at 0,
	 * or -1 if it is not in a listbox.
	 * @return the index of this item, or -1 if not in a listbox
	 */
	public int getIndex() {
		return _index;
	}

	/** Sets whether the content of this item is loaded; used if
	 * the listbox owning this item is using a list model.
	 */
	void setLoaded(boolean loaded) {
		if (loaded != _loaded) {
			_loaded = loaded;

			final Listbox listbox = getListbox();
			if (listbox != null && listbox.getModel() != null)
				smartUpdate("_loaded", _loaded);
		}
	}

	/**
	 * Returns whether the content of this item has been rendered from the model.
	 * It matters only if the listbox has a model ({@link Listbox#getModel});
	 * an item not loaded yet is rendered when it becomes visible.
	 * @return whether the content of this item has been rendered
	 * @since 2.4.0
	 */
	public boolean isLoaded() {
		return _loaded;
	}

	// Utilities for implementation only (called by Listbox)
	void setIndexDirectly(int index) {
		setIndex(index);
	}

	/**
	 * Sets the index of this item. It is called by {@link Listbox}; do not call it
	 * from an application.
	 * @param index the index of this item in the listbox
	 */
	protected void setIndex(int index) {
		_index = index;
	}

	void setSelectedDirectly(boolean selected) {
		_selected = selected;
	}

	public boolean setVisible(boolean visible) {
		if (isVisible() == visible)
			return visible;

		final boolean result = super.setVisible(visible);
		final Listbox listbox = (Listbox) getParent();
		if (listbox != null) {
			if (listbox.inSelectMold())
				listbox.invalidate();
			final Listgroup g = listbox.getListgroupAt(getIndex());
			if (g == null || g.isOpen())
				listbox.addVisibleItemCount(visible ? 1 : -1);
		}

		// Bug ZK-485, send after invoking listbox.addVisibleItemCount()
		smartUpdate("visible", visible);
		return result;
	}

	protected void smartUpdate(String name, Object value) { //make it accessible in this package
		Listbox box = getListbox();
		if (isVisible() || box == null || !box.inSelectMold())
			super.smartUpdate(name, value);
	}

	protected void smartUpdate(String name, boolean value) { //make it accessible in this package
		Listbox box = getListbox();
		if (isVisible() || box == null || !box.inSelectMold())
			super.smartUpdate(name, value);
	}

	protected void smartUpdate(String name, int value) {
		Listbox box = getListbox();
		if (isVisible() || box == null || !box.inSelectMold())
			super.smartUpdate(name, value);
	}

	/**
	 * Returns the mold of this item: "select" if the listbox is in the "select" mold,
	 * otherwise the mold set on this item ({@link #setMold}).
	 */
	public String getMold() {
		return getParent() != null ? "select".equals(getParent().getMold()) ? "select" : super.getMold()
				: super.getMold();
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of listbox components,
	 * use {@link Listbox} and {@link Listheader} instead.
	 */
	@Deprecated
	public void setWidth(String width) {
		// Don't need to remove this method, it's used to override super.setWidth();
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of listbox components,
	 * use {@link Listbox} and {@link Listheader} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't need to remove this method, it's used to override super.setHflex();
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "selected", isSelected());
		render(renderer, "disabled", isDisabled());
		render(renderer, "_loaded", _loaded ? _loaded : getListbox().getModel() == null);
		renderer.render("_index", _index);

		if (_value instanceof String) {
			render(renderer, "value", _value);
		}

		if (!isSelectable())
			renderer.render("checkable", false);
	}

	protected void addMoved(Component oldparent, Page oldpg, Page newpg) {
		if (oldparent == null || !((Listbox) oldparent).isLoadingModel()) {
			super.addMoved(oldparent, oldpg, newpg);
		}
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(2);

	static {
		_properties.put("_loaded", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean loaded) {
				((Listitem) cmp)._loaded = loaded;
			}

			public Boolean getValue(Component cmp) {
				return ((Listitem) cmp)._loaded;
			}
		});
		_properties.put("_index", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer index) {
				((Listitem) cmp)._index = index;
			}

			public Integer getValue(Component cmp) {
				return ((Listitem) cmp)._index;
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Listbox))
			throw new UiException("Listitem's parent must be Listbox, not " + parent);
		super.beforeParentChanged(parent);
	}

	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Listcell))
			throw new UiException("Unsupported child for listitem: " + child);
		super.beforeChildAdded(child, refChild);
	}

	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		if (_value instanceof Serializable) {
			s.writeBoolean(true);
			s.writeObject(_value);
		} else {
			s.writeBoolean(false);
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		if (s.readBoolean())
			_value = s.readObject();
	}

	public Object clone() {
		final Listitem clone = (Listitem) super.clone();
		clone._index = -1;
		//note: we have to reset, since listbox.insertBefore assumes
		//that a parent-less listitem's index is -1
		return clone;
	}

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/**
	 * The extra controls of a listitem, returned by {@link #getExtraCtrl}.
	 * It is used by component developers only.
	 */
	protected class ExtraCtrl extends XulElement.ExtraCtrl implements LoadStatus {
		public boolean isLoaded() {
			return Listitem.this.isLoaded();
		}

		public void setLoaded(boolean loaded) {
			Listitem.this.setLoaded(loaded);
		}

		public void setIndex(int index) {
			Listitem.this.setIndex(index);
		}
	}

}
