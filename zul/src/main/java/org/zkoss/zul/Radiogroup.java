/* Radiogroup.java

	Purpose:

	Description:

	History:
		Fri Jun 17 09:20:41     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Exceptions;
import org.zkoss.lang.MutableInteger;
import org.zkoss.lang.Objects;
import org.zkoss.lang.Strings;
import org.zkoss.xel.VariableResolver;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.CheckEvent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.ext.Disable;
import org.zkoss.zk.ui.sys.ShadowElementsCtrl;
import org.zkoss.zk.ui.util.ComponentCloneListener;
import org.zkoss.zk.ui.util.ForEachStatus;
import org.zkoss.zk.ui.util.Template;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.event.ListDataListener;
import org.zkoss.zul.event.ZulEvents;
import org.zkoss.zul.ext.Selectable;
import org.zkoss.zul.impl.XulElement;

/**
 * A group of {@link Radio}s, of which at most one is selected. The radios of a
 * group are its descendants, except those inside a nested radiogroup, followed by
 * the radios assigned to it elsewhere with {@link Radio#setRadiogroup}. A
 * radiogroup accepts any children, so its radios can be laid out freely.
 *
 * <pre>{@code
 * <radiogroup id="fruit" orient="vertical">
 *     <radio label="Apple" value="apple"/>
 *     <radio label="Orange" value="orange" selected="true"/>
 * </radiogroup>
 * <grid>
 *     <rows>
 *         <row><radio label="Banana" radiogroup="fruit"/></row>
 *     </rows>
 * </grid>
 * }</pre>
 *
 * <p>The radios can also be created from a {@link ListModel} that implements
 * {@link org.zkoss.zul.ext.Selectable} ({@link #setModel}), rendered by
 * {@link #setRadioRenderer}; if no renderer is set, by a template named "model",
 * or else with the element's {@code toString()} as the label and the element as
 * the value.
 *
 * <p>Events: onCheck, and onAfterRender after the radios are rendered from the
 * model. The {@link CheckEvent} is sent when the user selects a radio of the
 * group; {@link CheckEvent#getTarget} is the selected radio
 * ({@link #getSelectedItem}).
 *
 * <p>Default {@link #getZclass}: null, in which case the browser uses
 * "z-radiogroup".
 *
 * @author tomyeh
 */
public class Radiogroup extends XulElement implements Disable {
	private static final Logger log = LoggerFactory.getLogger(Radiogroup.class);

	private static final String ZUL_RADIOGROUP_ON_INITRENDER = "zul.Radiogroup.ON_INITRENDER";
	private String _orient = "horizontal";
	/** The name of all child radio buttons. */
	private String _name;
	/** A list of external radio ({@link Radio}) components. */
	private List<Radio> _externs;
	private int _jsel = -1;
	private ListModel<?> _model;
	private RadioRenderer<?> _renderer;
	private transient ListDataListener _dataListener;
	private boolean _disabled;

	static {
		addClientEvent(Radiogroup.class, Events.ON_CHECK, CE_IMPORTANT | CE_REPEAT_IGNORE);
	}

	/**
	 * Constructs a radiogroup with a generated name ({@link #getName}).
	 */
	public Radiogroup() {
		_name = genGroupName();
	}

	/**
	 * Returns how the radios of this group are arranged: "horizontal", side by
	 * side, or "vertical", each radio followed by a line break.
	 *
	 * <p>Default: "horizontal".
	 * @return "horizontal" or "vertical"
	 */
	public String getOrient() {
		return _orient;
	}

	/**
	 * Sets how the radios of this group are arranged.
	 * @param orient either "horizontal" or "vertical"
	 * @throws WrongValueException if orient is neither "horizontal" nor "vertical"
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		if (!"horizontal".equals(orient) && !"vertical".equals(orient))
			throw new WrongValueException("orient cannot be " + orient);

		if (!Objects.equals(_orient, orient)) {
			_orient = orient;
			smartUpdate("orient", _orient);
		}
	}

	/**
	 * Returns the radios of this group: its descendants, except those inside a
	 * nested radiogroup, in document order, followed by the radios assigned with
	 * {@link Radio#setRadiogroup} that are not descendants. The index of a radio in
	 * this list is the index used by {@link #getSelectedIndex} and
	 * {@link #getItemAtIndex}.
	 *
	 * <p>It returns a new list each time; changing it does not change this group.
	 * @return a new list of the radios of this group
	 * @since 5.0.4
	 */
	public List<Radio> getItems() {
		//FUTURE: the algorithm is stupid and it shall be similar to Listbox
		//however, it is OK since there won't be many radio buttons in a group
		final List<Radio> items = new ArrayList<Radio>();
		getItems0(this, items);
		if (_externs != null)
			for (Radio radio : _externs) {
				if (!isRedudant(radio))
					items.add(radio);
			}
		return items;
	}

	private static void getItems0(Component comp, List<Radio> items) {
		for (Component child : comp.getChildren()) {
			if (child instanceof Radio)
				items.add((Radio) child);
			else if (!(child instanceof Radiogroup))
				getItems0(child, items);
		}
	}

	/**
	 * Returns the radio at the index in {@link #getItems}.
	 * @param index the index of the radio, starting at 0
	 * @return the radio at the index
	 * @throws IndexOutOfBoundsException if index is negative or not less than
	 * {@link #getItemCount}
	 */
	public Radio getItemAtIndex(int index) {
		if (index < 0)
			throw new IndexOutOfBoundsException("Wrong index: " + index);

		final MutableInteger cur = new MutableInteger(0);
		Radio radio = getAt(this, cur, index);
		if (radio != null)
			return radio;
		if (_externs != null)
			for (Radio r : _externs) {
				if (!isRedudant(r) && cur.value++ == index)
					return r;
			}
		throw new IndexOutOfBoundsException(index + " out of 0.." + (cur.value - 1));
	}

	private static Radio getAt(Component comp, MutableInteger cur, int index) {
		for (Iterator it = comp.getChildren().iterator(); it.hasNext();) {
			final Component child = (Component) it.next();
			if (child instanceof Radio) {
				if (cur.value++ == index)
					return (Radio) child;
			} else if (!(child instanceof Radiogroup)) {
				Radio r = getAt(child, cur, index);
				if (r != null)
					return r;
			}
		}
		return null;
	}

	private boolean isRedudant(Radio radio) {
		for (Component p = radio; (p = p.getParent()) != null;)
			if (p instanceof Radiogroup)
				return p == this;
		return false;
	}

	/**
	 * Returns the number of radios in this group ({@link #getItems}).
	 * @return the number of radios
	 */
	public int getItemCount() {
		int sum = countItems(this);
		if (_externs != null)
			for (Radio radio : _externs) {
				if (!isRedudant(radio))
					++sum;
			}
		return sum;
	}

	private static int countItems(Component comp) {
		int sum = 0;
		for (Iterator it = comp.getChildren().iterator(); it.hasNext();) {
			final Component child = (Component) it.next();
			if (child instanceof Radio)
				++sum;
			else if (!(child instanceof Radiogroup))
				sum += countItems(child);
		}
		return sum;
	}

	/**
	 * Returns the index of the selected radio in {@link #getItems}, or -1 if none
	 * is selected. Radios assigned with {@link Radio#setRadiogroup} are counted
	 * after the descendants, whatever their position on the page.
	 * @return the index of the selected radio, or -1 if none is selected
	 */
	public int getSelectedIndex() {
		return _jsel;
	}

	/**
	 * Selects the radio at the index, deselecting the others, as
	 * {@link Radio#setSelected} does. No onCheck event is sent.
	 * @param jsel the index of the radio; -1 or any smaller value deselects the
	 * selected radio
	 * @throws IndexOutOfBoundsException if jsel is not less than {@link #getItemCount}
	 * @see #getSelectedIndex
	 */
	public void setSelectedIndex(int jsel) {
		if (jsel < 0)
			jsel = -1;
		if (_jsel != jsel) {
			if (jsel < 0) {
				Radio r = getSelectedItem();
				if (r != null)
					r.setSelected(false);
			} else {
				getItemAtIndex(jsel).setSelected(true);
			}
		}
	}

	/**
	 * Returns the selected radio, or null if none is selected.
	 * @return the selected radio, or null if none is selected
	 */
	public Radio getSelectedItem() {
		return _jsel >= 0 ? getItemAtIndex(_jsel) : null;
	}

	/**
	 * Selects the radio, deselecting the others, as {@link Radio#setSelected}
	 * does. No onCheck event is sent.
	 * @param item the radio to select, or null to deselect the selected radio
	 * @throws UiException if item does not belong to this group
	 * ({@link Radio#getRadiogroup})
	 * @see #getSelectedItem
	 */
	public void setSelectedItem(Radio item) {
		if (item == null) {
			setSelectedIndex(-1);
		} else {
			if (item.getRadiogroup() != this)
				throw new UiException("Not a child: " + item);
			item.setSelected(true);
		}
	}

	/**
	 * Creates a {@link Radio} with the label and value and appends it as the last
	 * child of this group.
	 * @param label the label of the new radio
	 * @param value the value of the new radio
	 * @return the new radio
	 */
	public Radio appendItem(String label, String value) {
		final Radio item = new Radio();
		item.setLabel(label);
		item.setValue(value);
		item.setParent(this);
		return item;
	}

	/**
	 * Removes the radio at the index in {@link #getItems} from this group. A radio
	 * assigned with {@link Radio#setRadiogroup(Radiogroup)} is not detached: it
	 * stays where it is and still refers to this group
	 * ({@link Radio#getRadiogroup} returns it), and if it is not a descendant it
	 * is no longer listed in {@link #getItems}; call
	 * <code>radio.setRadiogroup((Radiogroup) null)</code> to detach it fully. Any
	 * other radio is removed from its parent.
	 * @param index the index of the radio, starting at 0
	 * @return the removed radio
	 * @throws IndexOutOfBoundsException if index is negative or not less than
	 * {@link #getItemCount}
	 */
	public Radio removeItemAt(int index) {
		final Radio item = getItemAtIndex(index);
		if (item != null && !removeExternal(item)) {
			final Component p = item.getParent();
			if (p != null)
				p.removeChild(item);
		}
		return item;
	}

	/**
	 * Returns the name shared by the HTML input elements of the radios of this
	 * group ({@link Radio#getName}). The browser uses it to keep one radio
	 * selected, and it is the name submitted with an HTML form.
	 *
	 * <p>Default: a name generated to be unique.
	 * @return the name shared by the radios
	 */
	public String getName() {
		return _name;
	}

	/**
	 * Sets the name shared by the HTML input elements of the radios of this group,
	 * which is needed only when they are submitted with an HTML form to an
	 * application that reads the request directly, such as a servlet.
	 * @param name the name; "" is the same as null. Neither restores the generated
	 * name: {@link #getName} then returns null.
	 * @see #getName
	 */
	public void setName(String name) {
		if (name != null && name.length() == 0)
			name = null;
		if (!Objects.equals(_name, name)) {
			_name = name;
			smartUpdate("name", _name);
		}
	}

	void fixOnAdd(Radio child, boolean external) {
		if (external && _jsel >= 0 && child.isSelected()) {
			child.setSelected(false); //it will call fixSelectedIndex
		} else {
			fixSelectedIndex();
		}
	}

	void fixOnRemove(Radio child) {
		if (child.isSelected()) {
			_jsel = -1;
		} else if (_jsel > 0) { //excluding 0
			fixSelectedIndex();
		}
	}

	/** Fix the selected index, _jsel, assuming there are no selected one
	 * before (and excludes) j-the radio button.
	 */
	void fixSelectedIndex() {
		final MutableInteger cur = new MutableInteger(0);
		_jsel = fixSelIndex(this, cur);

		if (_jsel < 0 && _externs != null)
			for (Radio radio : _externs) {
				if (!isRedudant(radio)) {
					if (radio.isSelected()) {
						_jsel = cur.value;
						break;
					}
					++cur.value;
				}
			}
	}

	private static int fixSelIndex(Component comp, MutableInteger cur) {
		for (Iterator it = comp.getChildren().iterator(); it.hasNext();) {
			final Component child = (Component) it.next();
			if (child instanceof Radio) {
				if (((Radio) child).isSelected())
					return cur.value;
				++cur.value;
			} else if (!(child instanceof Radiogroup)) {
				int jsel = fixSelIndex(child, cur);
				if (jsel >= 0)
					return jsel;
			}
		}
		return -1;
	}

	/** Adds an external radio. An external radio is a radio that is NOT a
	 * descendant of the radio group.
	 */
	void addExternal(Radio radio) {
		if (_externs == null)
			_externs = new LinkedList<Radio>();
		// ZK-5259: prevent duplicate external registration
		if (_externs.contains(radio))
			return;
		_externs.add(radio);
		if (_disabled)
			radio.setDisabled(true);
		if (!isRedudant(radio))
			fixOnAdd(radio, true);
	}

	boolean removeExternal(Radio radio) {
		if (_externs != null && _externs.remove(radio)) {
			if (!isRedudant(radio))
				fixOnRemove(radio);
			return true;
		}
		return false;
	}

	private String genGroupName() {
		return Strings.encode(new StringBuffer(16).append("_pg"), System.identityHashCode(this)).toString();
	}

	/**
	 * Returns whether this radiogroup is disabled.
	 *
	 * <p>Default: false.
	 * @since 9.6.0
	 * @see #setDisabled
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Sets whether this radiogroup is disabled. A change disables or enables
	 * every radio of the group ({@link Radio#setDisabled}), so enabling the group
	 * also enables a radio that was disabled on its own. While the group is
	 * disabled, a radio added to it, including one assigned with
	 * {@link Radio#setRadiogroup}, is disabled too.
	 * @param disabled whether to disable the radiogroup
	 * @since 9.6.0
	 * @see #isDisabled
	 */
	public void setDisabled(boolean disabled) {
		if (this._disabled != disabled) {
			this._disabled = disabled;
			smartUpdate("_disabled", _disabled);
			List<Radio> items = getItems();
			for (Radio radio : items) {
				radio.setDisabled(disabled);
			}
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (_name != null)
			render(renderer, "name", _name);
		if (!"horizontal".equals(_orient))
			render(renderer, "orient", _orient);
		if (isDisabled()) {
			render(renderer, "_disabled", true);
		}
		if (_jsel >= 0) {
			render(renderer, "selectedIndex", _jsel);
		}
	}

	/**
	 * Returns the list model of this radiogroup, or null if it has none.
	 *
	 * <p>Default: null.
	 * @param <T> the type of the elements of the model
	 * @return the model, or null if none is set
	 * @since 6.0.0
	 */
	@SuppressWarnings("unchecked")
	public <T> ListModel<T> getModel() {
		return (ListModel) _model;
	}

	/**
	 * Sets the list model of this radiogroup. The radios are created from the
	 * model later, when the posted onInitRender event is processed
	 * ({@link #onInitRender}), so they are not there yet when this method returns.
	 *
	 * <p>A non-null model is rendered again even if it is the same as the current
	 * one. Rendering removes all children of the radiogroup, not only the radios,
	 * and appends one radio for each element. Radios outside the radiogroup that
	 * are assigned with {@link Radio#setRadiogroup} are not removed, and
	 * {@link #getItems} lists them after the rendered radios. A change of the
	 * model's data is rendered again in the same way; a change of its selection
	 * only changes the selected radio.
	 *
	 * @param model the list model, or null to remove the current model together
	 * with all children
	 * @throws UiException if model does not implement
	 * {@link org.zkoss.zul.ext.Selectable}
	 * @since 6.0.0
	 * @see #getModel
	 */
	public void setModel(ListModel<?> model) {
		if (model != null) {
			if (!(model instanceof Selectable))
				throw new UiException(model.getClass() + " must implement " + Selectable.class);

			if (_model != model) {
				if (_model != null) {
					_model.removeListDataListener(_dataListener);
					//2012/1/11 TonyQ:Here we only clear children but not external radioss.
				} else if (!getChildren().isEmpty())
					getChildren().clear();
				_model = model;
				initDataListener();
			}

			postOnInitRender(null);
			//Since user might setModel and setRender separately or repeatedly,
			//we don't handle it right now until the event processing phase
			//such that we won't render the same set of data twice
			//For better performance, we shall load the first few row now
			//(to save a round trip)
		} else if (_model != null) {
			_model.removeListDataListener(_dataListener);
			_model = null;
			if (!getChildren().isEmpty())
				getChildren().clear();
		}
	}

	private void initDataListener() {
		if (_dataListener == null) {
			_dataListener = new ListDataListener() {
				public void onChange(ListDataEvent event) {
					// Bug B30-1906748.zul
					switch (event.getType()) {
					case ListDataEvent.SELECTION_CHANGED:
						doSelectionChanged();
						return; //nothing changed so need to rerender
					case ListDataEvent.MULTIPLE_CHANGED:
						return;
					}
					postOnInitRender(null);
				}
			};
		}

		_model.addListDataListener(_dataListener);
	}

	private void doSelectionChanged() {
		final Selectable<Object> smodel = getSelectableModel();
		if (smodel.isSelectionEmpty()) {
			if (_jsel >= 0)
				setSelectedItem(null);
			return;
		}

		if (_jsel >= 0 && smodel.isSelected(_model.getElementAt(_jsel)))
			return;

		int j = 0;
		for (final Radio item : getItems()) {
			if (smodel.isSelected(_model.getElementAt(j++))) {
				setSelectedItem(item);
				return;
			}
		}
		setSelectedItem(null); //something wrong but be self-protected
	}

	@SuppressWarnings("unchecked")
	private Selectable<Object> getSelectableModel() {
		return (Selectable<Object>) _model;
	}

	private void postOnInitRender(String idx) {
		//20080724, Henri Chen: optimize to avoid postOnInitRender twice
		if (getAttribute(ZUL_RADIOGROUP_ON_INITRENDER) == null) {
			//Bug #2010389
			setAttribute(ZUL_RADIOGROUP_ON_INITRENDER, Boolean.TRUE); //flag syncModel
			Events.postEvent("onInitRender", this, idx);
		}
	}

	/**
	 * Handles the onInitRender event that {@link #setModel} posts: removes all
	 * children, appends and renders one radio for each element of the model,
	 * selects the radio of the element that the model has selected, and posts
	 * onAfterRender. It is used only for implementation; you rarely need to call
	 * it.
	 * @param data the event; its data is not used
	 */
	@SuppressWarnings("rawtypes")
	public void onInitRender(Event data) {
		//Bug #2010389
		removeAttribute(ZUL_RADIOGROUP_ON_INITRENDER);
		final Renderer renderer = new Renderer();
		final ListModel subset = _model;
		try {
			if (!getChildren().isEmpty())
				getChildren().clear();
			int pgsz = subset.getSize(), ofs = 0;
			for (int j = 0; j < pgsz; ++j) {
				Radio item = new Radio();
				item.applyProperties();
				item.setParent(this);
				final int index = j + ofs;
				final Object value = subset.getElementAt(index);
				renderer.render(item, value, index);
				Object v = item.getAttribute(Attributes.MODEL_RENDERAS);
				if (v != null) //a new item is created to replace the existent one
					item = (Radio) v;
				if (getSelectableModel().isSelected(value))
					setSelectedItem(item);
			}
		} catch (Throwable ex) {
			renderer.doCatch(ex);
		} finally {
			renderer.doFinally();
		}
		Events.postEvent("onInitRenderLater", this, null); // notify databinding load-when.
		Events.postEvent(ZulEvents.ON_AFTER_RENDER, this, null);
	}

	/**
	 * We need to sync model selection to keep select status .
	 * @see Radio#service(org.zkoss.zk.au.AuRequest, boolean)
	 */
	void syncSelectionToModel() {
		if (_model != null) {
			List<Object> selObjs = new ArrayList<Object>();
			if (_jsel >= 0)
				selObjs.add(_model.getElementAt(_jsel));
			getSelectableModel().setSelection(selObjs);
		}
	}

	@SuppressWarnings("unchecked")
	private <T> RadioRenderer<T> getRealRenderer() {
		return _renderer != null ? (RadioRenderer<T>) _renderer : _defRend;
	}

	/**
	 * Returns the renderer that renders each radio from the model, or null if the
	 * default rendering is used (see the class description).
	 *
	 * <p>Default: null.
	 * @param <T> the type of the elements of the model
	 * @return the renderer, or null if the default rendering is used
	 * @since 6.0.0
	 */
	@SuppressWarnings("unchecked")
	public <T> RadioRenderer<T> getRadioRenderer() {
		return (RadioRenderer<T>) _renderer;
	}

	/**
	 * Sets the renderer that renders each radio from the model ({@link #getModel}).
	 *
	 * <p>Changing the renderer does not render the radios again. To do so, assign
	 * the model again ({@code setModel(getModel())}), or have the model fire a
	 * {@link ListDataEvent}.
	 *
	 * @param renderer the renderer, or null to use the default rendering
	 * @since 6.0.0
	 * @see #getRadioRenderer
	 */
	public void setRadioRenderer(RadioRenderer<?> renderer) {
		_renderer = renderer;
	}

	/**
	 * Sets the renderer by the name of a class that implements
	 * {@link RadioRenderer}; an instance is created with its no-argument
	 * constructor. Like {@link #setRadioRenderer(RadioRenderer)}, it does not
	 * render the radios again.
	 * @param clsnm the class name, or null to keep the current renderer
	 * @throws ClassNotFoundException if the class cannot be found
	 * @throws NoSuchMethodException if the class has no no-argument constructor
	 * @throws IllegalAccessException if the constructor is not accessible
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws java.lang.reflect.InvocationTargetException if the constructor throws
	 * @throws ClassCastException if the class does not implement {@link RadioRenderer}
	 * @since 6.0.0
	 */
	public void setRadioRenderer(String clsnm) throws ClassNotFoundException, NoSuchMethodException,
			IllegalAccessException, InstantiationException, java.lang.reflect.InvocationTargetException {
		if (clsnm != null)
			setRadioRenderer((RadioRenderer) Classes.newInstanceByThread(clsnm));
	}

	@SuppressWarnings("rawtypes")
	private static final RadioRenderer _defRend = new RadioRenderer() {
		public void render(final Radio item, final Object data, final int index) throws Exception {
			final Radiogroup cb = (Radiogroup) item.getParent();
			final Template tm = cb.getTemplate("model");
			if (tm == null) {
				item.setLabel(Objects.toString(data));
				item.setValue(data);
			} else {
				final Component[] items = ShadowElementsCtrl
						.filterOutShadows(tm.create(item.getParent(), item, new VariableResolver() {
					public Object resolveVariable(String name) {
						if ("each".equals(name)) {
							return data;
						} else if ("forEachStatus".equals(name)) {
							return new ForEachStatus() {
								public ForEachStatus getPrevious() {
									return null;
								}

								public Object getEach() {
									return getCurrent();
								}

								public int getIndex() {
									return index;
								}

								public Integer getBegin() {
									return 0;
								}

								public Integer getEnd() {
									return cb.getModel().getSize();
								}

								public Object getCurrent() {
									return data;
								}

								public boolean isFirst() {
									return getCount() == 1;
								}

								public boolean isLast() {
									return getIndex() + 1 == getEnd();
								}

								public Integer getStep() {
									return null;
								}

								public int getCount() {
									return getIndex() + 1;
								}
							};
						} else {
							return null;
						}
					}
				}, null));
				if (items.length != 1)
					throw new UiException("The model template must have exactly one item, not " + items.length);

				final Radio nci = (Radio) items[0];
				if (nci.getValue() == null) //template might set it
					nci.setValue(data);
				item.setAttribute(Attributes.MODEL_RENDERAS, nci);
				//indicate a new item is created to replace the existent one
				item.detach();
			}

		}
	};

	/** Used to render Radio if _model is specified. */
	private class Renderer implements java.io.Serializable {
		@SuppressWarnings("rawtypes")
		private final RadioRenderer _renderer;
		private boolean _rendered, _ctrled;

		private Renderer() {
			_renderer = getRealRenderer();
		}

		@SuppressWarnings("unchecked")
		private void render(Radio item, Object value, int index) throws Throwable {
			if (!_rendered && (_renderer instanceof RendererCtrl)) {
				((RendererCtrl) _renderer).doTry();
				_ctrled = true;
			}

			try {
				_renderer.render(item, value, index);
			} catch (Throwable ex) {
				try {
					item.setLabel(Exceptions.getMessage(ex));
				} catch (Throwable t) {
					log.error("", t);
				}
				throw ex;
			}
			_rendered = true;
		}

		private void doCatch(Throwable ex) {
			if (_ctrled) {
				try {
					((RendererCtrl) _renderer).doCatch(ex);
				} catch (Throwable t) {
					throw UiException.Aide.wrap(t);
				}
			} else {
				throw UiException.Aide.wrap(ex);
			}
		}

		private void doFinally() {
			if (_ctrled)
				((RendererCtrl) _renderer).doFinally();
		}
	}

	public Object clone() {
		final Radiogroup clone = (Radiogroup) super.clone();
		fixClone(clone);
		if (clone._model != null) {
			if (clone._model instanceof ComponentCloneListener) {
				final ListModel model = (ListModel) ((ComponentCloneListener) clone._model).willClone(clone);
				if (model != null)
					clone._model = model;
			}
			clone._dataListener = null;
			clone.initDataListener();
		}
		return clone;
	}

	private static void fixClone(Radiogroup clone) {
		if (clone._name.startsWith("_pg"))
			clone._name = clone.genGroupName();
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		if (_model != null) {
			initDataListener();
		}
	}
	/**
	 * Processes an AU request. It handles onCheck, which the browser sends to the
	 * radiogroup after the selected radio: it posts to this radiogroup a
	 * {@link CheckEvent} whose target is the selected radio
	 * ({@link #getSelectedItem}).
	 * @since 10.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHECK)) {
			// for compatibility (before 10.0.0), the target of check event in radio group should be the checked radio
			CheckEvent evt = new CheckEvent(request.getCommand(), getSelectedItem(), (Boolean) request.getData().get(""));
			Events.postEvent(this, evt);
		} else
			super.service(request, everError);
	}

	public void onPageAttached(Page newpage, Page oldpage) {
		super.onPageAttached(newpage, oldpage);
		if (_model != null) {
			postOnInitRender(null);
			if (_dataListener != null) {
				_model.removeListDataListener(_dataListener);
				_model.addListDataListener(_dataListener);
			}
		}
	}

	public void onPageDetached(Page page) {
		super.onPageDetached(page);
		if (_model != null && _dataListener != null)
			_model.removeListDataListener(_dataListener);
	}

	@Override
	public void onChildAdded(Component child) {
		super.onChildAdded(child);
		if (_disabled) {
			if (child instanceof Radio) {
				((Radio) child).setDisabled(true);
			} else {
				// ZK-4810: find all nested radio
				List<Radio> items = new ArrayList<Radio>();
				getItems0(child, items);
				for (Radio radio : items) {
					radio.setDisabled(true);
				}
			}
		}
	}
}
