/* Row.java

	Purpose:

	Description:

	History:
		Tue Oct 25 16:02:43     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Iterator;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.IntegerPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zul.impl.LoadStatus;
import org.zkoss.zul.impl.XulElement;

/**
 * A row of a {@link Grid}. Its parent must be a {@link Rows}.
 * Each child of a row fills the next cell of the grid; use a {@link Cell} child
 * to span several columns or rows. A row may also have one {@link Detail} child,
 * which is always placed first.
 *
 * <p>Default {@link #getZclass}: "z-row" (since 3.5.0).
 *
 * @author tomyeh
 */
public class Row extends XulElement {
	private static final long serialVersionUID = 20091111L;

	private transient Object _value;
	private String _align, _valign;
	private String _spans;
	private boolean _nowrap;
	/** whether the content of this row is loaded; used if
	 * the grid owning this row is using a list model.
	 */
	private boolean _loaded;

	private transient Detail _detail;
	private transient int _index = -1;

	/**
	 * Returns the {@link Detail} child, or null if there is none.
	 * @return the detail child, or null if there is none
	 * @since 3.5.0
	 */
	public Detail getDetailChild() {
		return _detail;
	}

	/**
	 * Returns the grid that contains this row, or null if the row is not in a grid.
	 * @return the grid, or null if the row is not in a grid
	 */
	public Grid getGrid() {
		final Component parent = getParent();
		return parent != null ? (Grid) parent.getParent() : null;
	}

	/**
	 * Returns the horizontal alignment of the cells of this row.
	 *
	 * <p>Default: null, which means the browser default (left, unless CSS says otherwise).
	 * @return the alignment, or null for the default
	 */
	public String getAlign() {
		return _align;
	}

	/**
	 * Sets the horizontal alignment of the cells of this row.
	 * @param align one of "left", "center", "right", "justify" and "char", or null for the default
	 * @see #getAlign
	 */
	public void setAlign(String align) {
		if (!Objects.equals(_align, align)) {
			_align = align;
			smartUpdate("align", _align);
		}
	}

	/**
	 * Returns whether the content of the cells of this row is kept on one line.
	 *
	 * <p>Default: false, which leaves wrapping to the theme (the default theme keeps
	 * cell text on one line).
	 * @return true if the content is kept on one line
	 */
	public boolean isNowrap() {
		return _nowrap;
	}

	/**
	 * Sets whether the content of the cells of this row is kept on one line.
	 * @param nowrap whether to keep the content on one line
	 * @see #isNowrap
	 */
	public void setNowrap(boolean nowrap) {
		if (_nowrap != nowrap) {
			_nowrap = nowrap;
			smartUpdate("nowrap", _nowrap);
		}
	}

	/**
	 * Returns the vertical alignment of the cells of this row.
	 *
	 * <p>Default: null, which leaves the cells vertically centered (middle).
	 * @return the alignment, or null for the default
	 */
	public String getValign() {
		return _valign;
	}

	/**
	 * Sets the vertical alignment of the cells of this row.
	 * @param valign one of "top", "middle", "bottom" and "baseline", or null for the default
	 * @see #getValign
	 */
	public void setValign(String valign) {
		if (!Objects.equals(_valign, valign)) {
			_valign = valign;
			smartUpdate("valign", _valign);
		}
	}

	public boolean setVisible(boolean visible) {
		if (isVisible() != visible) {
			final Rows rows = (Rows) getParent();
			if (rows != null) {
				final Group g = rows.getGroup(getIndex());
				if (g == null || g.isOpen())
					rows.addVisibleItemCount(visible ? 1 : -1);
			}
		}
		return super.setVisible(visible);
	}

	/**
	 * Returns the value of this row. It can be any object you want; it stays on
	 * the server and is not sent to the browser.
	 *
	 * <p>Default: null.
	 * @param <T> the type of the value
	 * @return the value, or null if none
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue() {
		return (T) _value;
	}

	/**
	 * Sets the value of this row. It can be any object you want.
	 * @param <T> the type of the value
	 * @param value the value
	 * @see #getValue
	 */
	public <T> void setValue(T value) {
		_value = value;
	}

	/** Internal Use only. Sets whether the content of this row is loaded; used if
	 * the grid owning this row is using a list model.
	 */
	void setLoaded(boolean loaded) {
		if (loaded != _loaded) {
			_loaded = loaded;

			final Grid grid = getGrid();
			if (grid != null && grid.getModel() != null)
				smartUpdate("_loaded", _loaded);
		}
	}

	/** Internal Use Only. Returns whether the content of this row is loaded; used if
	 * the grid owning this row is using a list model.
	 */
	boolean isLoaded() {
		return _loaded;
	}

	/**
	 * Returns the index of this row in its {@link Rows}, starting at 0,
	 * or -1 if the row does not belong to any rows.
	 * With render on demand and a model, {@link Rows} holds only the rows in view,
	 * and the index is that of the row's element in the model, not its position
	 * among the children of {@link Rows}.
	 * @return the index, or -1 if the row does not belong to any rows
	 * @since 6.0.0
	 */
	public int getIndex() {
		return _index;
	}

	void setIndexDirectly(int index) {
		_index = index;
	}

	public String getZclass() {
		return _zclass == null ? "z-row" : _zclass;
	}

	/**
	 * Returns the {@link Group} that this row belongs to, or null if there is none.
	 * @return the group, or null if there is none
	 * @since 3.5.0
	 */
	public Group getGroup() {
		final Rows rows = (Rows) getParent();
		return (rows != null) ? rows.getGroup(getIndex()) : null;
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of grid components,
	 * use {@link Grid} and {@link Column} instead.
	 */
	@Deprecated
	public void setWidth(String width) {
		// Don't remove this method, it's override super.setWidth().
	}

	/**
	 * Does nothing.
	 * @deprecated as of release 6.0.0. To control the size of grid components,
	 * use {@link Grid} and {@link Column} instead.
	 */
	@Deprecated
	public void setHflex(String flex) {
		// Don't remove this method, it's override super.setHflex().
	}

	/**
	 * Returns the style class of this row. If none is set with {@link #setSclass},
	 * it returns the style class of the grid.
	 */
	public String getSclass() {
		final String sclass = super.getSclass();
		if (sclass != null)
			return sclass;

		final Grid grid = getGrid();
		return grid != null ? grid.getSclass() : sclass;
	}

	/**
	 * Sets whether this row is a stub-only component.
	 * @deprecated as of release 7.0.3. Use {@link Cell} or {@link Grid} instead.
	 */
	@Deprecated
	public void setStubonly(String stubonly) {
		super.setStubonly(stubonly);
	}

	/**
	 * Sets whether this row is a stub-only component.
	 * @deprecated as of release 7.0.3. Use {@link Cell} or {@link Grid} instead.
	 */
	@Deprecated
	public void setStubonly(boolean stubonly) {
		super.setStubonly(stubonly);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "align", _align);
		render(renderer, "valign", _valign);
		render(renderer, "nowrap", _nowrap);
		render(renderer, "spans", _spans);
		render(renderer, "_loaded", _loaded);
		if (_index >= 0)
			renderer.render("_index", _index);
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(2);

	static {
		_properties.put("_loaded", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean loaded) {
				((Row) cmp)._loaded = loaded;
			}

			public Boolean getValue(Component cmp) {
				return ((Row) cmp)._loaded;
			}
		});
		_properties.put("_index", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer index) {
				((Row) cmp)._index = index;
			}

			public Integer getValue(Component cmp) {
				return ((Row) cmp)._index;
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
		if (parent != null && !(parent instanceof Rows))
			throw new UiException("Unsupported parent for row: " + parent);
		super.beforeParentChanged(parent);
	}

	public void beforeChildAdded(Component newChild, Component refChild) {
		if (newChild instanceof Detail) {
			if (_detail != null && _detail != newChild)
				throw new UiException("Only one detail is allowed: " + this);
		}
		super.beforeChildAdded(newChild, refChild);
	}

	public boolean insertBefore(Component newChild, Component refChild) {
		if (newChild instanceof Detail) {
			refChild = getChildren().isEmpty() ? null : getChildren().get(0);
			if (super.insertBefore(newChild, refChild)) {
				_detail = (Detail) newChild;
				return true;
			}
			return false;
		} else if (refChild != null && refChild == _detail) {
			if (getChildren().size() <= 1)
				refChild = null;
			else
				refChild = getChildren().get(1);
		}
		return super.insertBefore(newChild, refChild);
	}

	public void onChildRemoved(Component child) {
		super.onChildRemoved(child);
		if (_detail == child)
			_detail = null;
	}

	public Object clone() {
		final Row clone = (Row) super.clone();
		if (_detail != null)
			clone.afterUnmarshal();
		return clone;
	}

	private void afterUnmarshal() {
		for (Iterator it = getChildren().iterator(); it.hasNext();) {
			final Object child = it.next();
			if (child instanceof Detail) {
				_detail = (Detail) child;
				break;
			}
		}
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

		afterUnmarshal();
	}

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/** A utility class to implement {@link #getExtraCtrl}.
	 * It is used only by component developers.
	 */
	protected class ExtraCtrl extends XulElement.ExtraCtrl implements LoadStatus {
		public boolean isLoaded() {
			return Row.this.isLoaded();
		}

		public void setLoaded(boolean loaded) {
			Row.this.setLoaded(loaded);
		}

		public void setIndex(int index) {
			Row.this.setIndexDirectly(index);
		}
	}

}
