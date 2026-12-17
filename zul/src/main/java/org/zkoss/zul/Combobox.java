/* Combobox.java

	Purpose:

	Description:

	History:
		Thu Dec 15 17:33:01     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import static org.zkoss.lang.Generics.cast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Exceptions;
import org.zkoss.xel.VariableResolver;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.out.AuInvoke;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Components;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zk.ui.event.OpenEvent;
import org.zkoss.zk.ui.event.SelectEvent;
import org.zkoss.zk.ui.ext.Blockable;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.ShadowElementsCtrl;
import org.zkoss.zk.ui.util.ComponentCloneListener;
import org.zkoss.zk.ui.util.ForEachStatus;
import org.zkoss.zk.ui.util.Template;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.event.ListDataListener;
import org.zkoss.zul.event.ZulEvents;
import org.zkoss.zul.ext.Selectable;
import org.zkoss.zul.impl.Utils;

/**
 * A text box with a drop-down list of {@link Comboitem}s. The user can type any
 * text or pick an item from the list; picking an item sets the value of the
 * combobox to the label of the item. Each child must be a {@link Comboitem}.
 *
 * <pre>{@code
 * <combobox>
 *     <comboitem label="Simple and Rich"/>
 *     <comboitem label="Cool!" description="The coolest technology"/>
 * </combobox>
 * }</pre>
 *
 * <p>Instead of declaring the items, you can assign a {@link ListModel} that
 * implements {@link org.zkoss.zul.ext.Selectable}, such as {@link ListModelList}
 * ({@link #setModel}). The items are then created from the model; with a
 * {@link ListSubModel} (see {@link ListModels#toListSubModel(ListModel)}) the
 * list holds only the elements matching what the user types. Each item is
 * rendered by the renderer ({@link #setItemRenderer}), or else by a template
 * named "model", or else it shows the element's {@code toString()} as its label
 * and takes the element as its value. With MVVM:
 *
 * <pre>{@code
 * <combobox model="@init(vm.items)" selectedItem="@bind(vm.selected)">
 *     <template name="model">
 *         <comboitem label="@init(each.name)"/>
 *     </template>
 * </combobox>
 * }</pre>
 *
 * <p>Events: onOpen, onSelect and onAfterRender (since 5.0.4), in addition to
 * those of {@link Textbox}.
 * <ul>
 * <li>An {@link org.zkoss.zk.ui.event.OpenEvent} is sent when the user opens or
 * closes the list; {@link org.zkoss.zk.ui.event.OpenEvent#isOpen} tells which.
 * The browser always reports the change so that {@link #isOpen} stays in sync;
 * it is sent at once if a non-deferrable listener is registered (see
 * {@link org.zkoss.zk.ui.event.Deferrable}), otherwise it waits for the next
 * request.</li>
 * <li>A {@link SelectEvent} is sent when the user picks an item; see
 * {@link #isInstantSelect} for keyboard navigation.</li>
 * <li>onAfterRender is posted after {@link #onInitRender} has rendered the
 * items from the model.</li>
 * </ul>
 *
 * <p>Like {@link Datebox}, the value of a read-only combobox ({@link #isReadonly})
 * can still be changed by picking an item from the list, though the user cannot
 * type in it.
 *
 * <p>Default {@link #getZclass}: "z-combobox" (since 3.5.0).
 *
 * @author tomyeh
 * @see Comboitem
 */
@SuppressWarnings("serial")
public class Combobox extends Textbox {
	/** The default {@link #getIconSclass}: "z-icon-caret-down". */
	public static final String ICON_SCLASS = "z-icon-caret-down";

	private static final Logger log = LoggerFactory.getLogger(Combobox.class);
	private boolean _autodrop, _autocomplete = true, _btnVisible = true, _open;
	//Note: _selItem is maintained loosely, i.e., its value might not be correct
	//unless syncValueToSelection is called. So call getSelectedItem/getSelectedIndex
	//if you want the correct value
	private transient Comboitem _selItem;
	/** The last checked value for selected item.
	 * If null, it means syncValueToSelection is required.
	 */
	private transient String _lastCkVal;
	private ListModel<?> _model;
	/** The submodel used if _model is ListSubModel. */
	private Object[] _subModel;
	private ComboitemRenderer<?> _renderer;
	private transient ListDataListener _dataListener;
	private transient EventListener<InputEvent> _eventListener;
	private boolean _syncItemIndicesLater;
	private String _popupWidth;
	private String _emptySearchMessage;
	private boolean _instantSelect = true;
	private String _iconSclass = ICON_SCLASS;

	private static final String ATTR_ON_INIT_RENDER = "org.zkoss.zul.Combobox.onInitRender";

	private int INVALIDATE_THRESHOLD = -1;
	private Boolean SELECTIVE_COMPONENT_UPDATE = null; // since 10.2.0

	static {
		addClientEvent(Combobox.class, Events.ON_OPEN, CE_IMPORTANT | CE_DUPLICATE_IGNORE);
		addClientEvent(Combobox.class, Events.ON_SELECT, CE_IMPORTANT | CE_DUPLICATE_IGNORE);
	}

	/**
	 * Constructs a combobox with no value and no items.
	 */
	public Combobox() {
	}

	/**
	 * Constructs a combobox with a value and no items.
	 * @param value the value, see {@link #setValue}
	 * @throws WrongValueException if the value does not pass the constraint
	 */
	public Combobox(String value) throws WrongValueException {
		this();
		setValue(value);
	}

	/**
	 * Coerces the value to a string. If the constraint is a
	 * {@link SimpleConstraint} with the {@link SimpleConstraint#STRICT} flag, and
	 * the string matches the label of an item ignoring case, the label of that item
	 * is returned, so the value takes the case of the item.
	 */
	protected String coerceToString(Object value) {
		final Constraint constr = getConstraint();
		final String val = super.coerceToString(value);
		if (val.length() > 0 && constr != null && constr instanceof SimpleConstraint
				&& (((SimpleConstraint) constr).getFlags() & SimpleConstraint.STRICT) != 0) {
			for (Iterator<Comboitem> it = getItems().iterator(); it.hasNext();) {
				final String label = ((Comboitem) it.next()).getLabel();
				if (val.equalsIgnoreCase(label))
					return label;
			}
		}
		return val;
	}

	/**
	 * Returns the list model of this combobox, or null if it has none.
	 *
	 * <p>If the model implements {@link ListSubModel}, the items hold only the
	 * subset returned by {@link ListSubModel#getSubModel(Object, int)} for the
	 * current text, so an index in the model is not the index of an item
	 * ({@link #getItemAtIndex}).
	 *
	 * <p>Default: null.
	 * @param <T> the type of the elements of the model
	 * @return the model, or null if none is set
	 * @since 3.0.2
	 * @see ListSubModel#getSubModel(Object, int)
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public <T> ListModel<T> getModel() {
		return (ListModel) _model;
	}

	/**
	 * Sets the list model of this combobox. The items are created from the model
	 * later, when the posted onInitRender event is processed ({@link #onInitRender}),
	 * so they are not there yet when this method returns.
	 *
	 * <p>A non-null model is rendered again even if it is the same as the
	 * current one, and the items created from it replace all current items. If
	 * the model implements {@link ListSubModel}, the items are created again each
	 * time the user changes the text (onChanging).
	 *
	 * @param model the list model, or null to remove the current model together
	 * with all items
	 * @throws UiException if model does not implement
	 * {@link org.zkoss.zul.ext.Selectable}
	 * @since 3.0.2
	 * @see #getModel
	 */
	public void setModel(ListModel<?> model) {
		if (model != null) {
			if (!(model instanceof Selectable))
				throw new UiException(model.getClass() + " must implement " + Selectable.class);

			if (_model != model) {
				if (_model != null) {
					_model.removeListDataListener(_dataListener);
				}
				// ZK-1702: do not clear Comboitems if using Data Binding 1
				if (_model != null
						&& !_model.getClass().getName().equals("org.zkoss.zkplus.databind.BindingListModelList")) {
					// Bug B60-ZK-1202.zul
					// Remove current items anyway, when changing models
					if (!getItems().isEmpty()) {
						getItems().clear();
					}
				}

				_model = model;
				_subModel = null; //clean up (generated later)
				initDataListener();
				setAttribute(Attributes.BEFORE_MODEL_ITEMS_RENDERED, Boolean.TRUE);
			}

			postOnInitRender(null);
			//Since user might setModel and setRender separately or repeatedly,
			//we don't handle it right now until the event processing phase
			//such that we won't render the same set of data twice
			//For better performance, we shall load the first few row now
			//(to save a round trip)
		} else if (_model != null) {
			_model.removeListDataListener(_dataListener);
			if (_model instanceof ListSubModel)
				removeEventListener(Events.ON_CHANGING, _eventListener);
			_model = null;
			_subModel = null;
			if (!getItems().isEmpty())
				getItems().clear();
		}
	}

	/**
	 * Sets the message shown in the drop-down list when it has no item, such
	 * as when a {@link ListSubModel} finds no match for what the user types.
	 * @param msg the message, or null for none; once the combobox is rendered,
	 * only a change from one non-empty message to another takes effect
	 * @since 8.5.1
	 * @see #getEmptySearchMessage
	 */
	public void setEmptySearchMessage(String msg) {
		if (!Objects.equals(_emptySearchMessage, msg)) {
			_emptySearchMessage = msg;
			smartUpdate("emptySearchMessage", _emptySearchMessage);
		}
	}

	/**
	 * Returns the message shown in the drop-down list when it has no item.
	 *
	 * <p>Default: null (nothing is shown).
	 * @return the message, or null if nothing is shown
	 * @since 10.0.0
	 * @see #setEmptySearchMessage
	 */
	public String getEmptySearchMessage() {
		return _emptySearchMessage;
	}

	private void initDataListener() {
		if (INVALIDATE_THRESHOLD == -1) {
			INVALIDATE_THRESHOLD = Utils.getIntAttribute(this, "org.zkoss.zul.invalidateThreshold", 10, true);
		}

		if (_dataListener == null)
			_dataListener = new ListDataListener() {
				public void onChange(ListDataEvent event) {
					// ZK-5504
					if (SELECTIVE_COMPONENT_UPDATE == null) {
						SELECTIVE_COMPONENT_UPDATE = Utils.testAttribute(Combobox.this,
								Attributes.SELECTIVE_COMPONENT_UPDATE, false,
								true);
					}

					int type = event.getType();
					if (getAttribute(Attributes.BEFORE_MODEL_ITEMS_RENDERED) != null
							&& (type == ListDataEvent.INTERVAL_ADDED || type == ListDataEvent.INTERVAL_REMOVED))
						return;
					final ListModel _model = getModel();
					final int newsz = _model.getSize(), oldsz = getItemCount();
					int min = event.getIndex0(), max = event.getIndex1(), cnt;

					// Bug B30-1906748.zul
					switch (type) {
					case ListDataEvent.SELECTION_CHANGED:
						doSelectionChanged();
						return; //nothing changed so need to rerender
					case ListDataEvent.MULTIPLE_CHANGED:
						return;
					case ListDataEvent.INTERVAL_ADDED:
						cnt = newsz - oldsz;
						if (cnt < 0)
							throw new UiException("Adding causes a smaller list?");
						if (cnt == 0)
							return;
						if ((oldsz <= 0 || cnt > INVALIDATE_THRESHOLD) && !isOpen())//ZK-2704: don't invalidate when the combobox is open
							invalidate();
						//Also better performance (outer better than remove a lot)
						if (min < 0)
							if (max < 0)
								min = 0;
							else
								min = max - cnt + 1;
						if (min > oldsz)
							min = oldsz;

						final Renderer renderer = new Renderer();
						final Component next = min < oldsz ? getItemAtIndex(min) : null;
						int index = min;
						try {
							ComboitemRenderer cirenderer = null;
							while (--cnt >= 0) {
								if (cirenderer == null)
									cirenderer = (ComboitemRenderer) getRealRenderer();
								Comboitem item = newUnloadedItem(cirenderer);
								insertBefore(item, next);
								renderer.render(item, _model.getElementAt(index), index++);
							}

							if (!SELECTIVE_COMPONENT_UPDATE) {
								// Fix ZK-5468: the content of the subsequence item might be changed
								List<Comboitem> comboitems = new ArrayList<>(
										getItems());
								Iterator<Comboitem> iterator = comboitems.iterator();
								int start = 0;
								for (int i = max + 1, j = comboitems.size();
									 i < j && iterator.hasNext(); start++) {
									if (start < i) {
										iterator.next();
										continue;
									}
									renderer.render(iterator.next(),
											_model.getElementAt(i), i++);
								}
							}
						} catch (Throwable ex) {
							renderer.doCatch(ex);
						} finally {
							renderer.doFinally();
						}
						break;
					case ListDataEvent.INTERVAL_REMOVED:
						cnt = oldsz - newsz;
						if (cnt < 0)
							throw new UiException("Removal causes a larger list?");
						if (cnt == 0)
							return;
						if (min >= 0)
							max = min + cnt - 1;
						else if (max < 0)
							max = cnt - 1; //0 ~ cnt - 1
						if (max > oldsz - 1)
							max = oldsz - 1;

						if ((newsz <= 0 || cnt > INVALIDATE_THRESHOLD) && !isOpen())//ZK-2704: don't invalidate when the combobox is open
							invalidate();
						//Also better performance (outer better than remove a lot)

						//detach from end (due to groupfoot issue)
						Component comp = getItemAtIndex(max);
						while (--cnt >= 0) {
							Component p = comp.getPreviousSibling();
							comp.detach();
							comp = p;
						}

						if (!SELECTIVE_COMPONENT_UPDATE) {
							// Fix ZK-5468: the content of the subsequence item might be changed
							List<Comboitem> comboitems = new ArrayList<>(
									getItems());
							Iterator<Comboitem> iterator = comboitems.iterator();
							final Renderer renderer1 = new Renderer();
							try {
								int start = 0;
								// no need to plus one for "max" here for removal
								for (int i = max, j = comboitems.size();
									 i < j && iterator.hasNext(); start++) {
									if (start < i) {
										iterator.next();
										continue;
									}
									renderer1.render(iterator.next(),
											_model.getElementAt(i), i++);
								}
							} catch (Throwable ex) {
								renderer1.doCatch(ex);
							} finally {
								renderer1.doFinally();
							}
						}
						break;
					default:
						postOnInitRender(null);
					}
				}
			};
		if (_eventListener == null)
			_eventListener = new EventListener<InputEvent>() {
				public void onEvent(InputEvent event) throws Exception {
					if (getModel() instanceof ListSubModel) {
						if (!event.isChangingBySelectBack())
							postOnInitRender(event.getValue());
					}
				}
			};

		_model.addListDataListener(_dataListener);
		if (_model instanceof ListSubModel)
			addEventListener(Events.ON_CHANGING, _eventListener);
	}

	private void doSelectionChanged() {
		final Selectable<Object> smodel = getSelectableModel();
		if (smodel.isSelectionEmpty()) {
			if (_selItem != null)
				setSelectedItem(null);
			return;
		}

		if (_selItem != null && smodel.isSelected(getElementAt(_selItem.getIndex())))
			return;

		int j = 0;
		for (final Comboitem item : getItems()) {
			if (smodel.isSelected(getElementAt(j++))) {
				setSelectedItem(item);
				return;
			}
		}

		//Possible to reach here if _model is ListSubModel, because
		//getText() might be different (so is the list of comboitems).
		if (_model instanceof ListSubModel) {
			//Unfortunately, we can't really fix it because the conversion from
			//Object to String is done by ComboitemRenderer
			//So, we only handle the very simple case
			//(though it could be wrong too -- at least less obvious to users)
			final Object selObj = smodel.getSelection().iterator().next();
			if (selObj instanceof String || selObj == null) {
				setValue((String) selObj);
				postOnInitRender(null); //cause Comboitem to be generated
			}
			return;
		}

		//don't call setSelectedItem(null) either. or, it will clear _value
	}

	private Object getElementAt(int index) {
		return _subModel != null ? _subModel[index] : _model.getElementAt(index);
	}

	@SuppressWarnings("unchecked")
	private Selectable<Object> getSelectableModel() {
		return (Selectable<Object>) _model;
	}

	/**
	 * Returns the renderer that renders each item from the model, or null if the
	 * default rendering is used (see the class description).
	 *
	 * <p>Default: null.
	 * @param <T> the type of the elements of the model
	 * @return the renderer, or null if the default rendering is used
	 * @since 3.0.2
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public <T> ComboitemRenderer<T> getItemRenderer() {
		return (ComboitemRenderer) _renderer;
	}

	/**
	 * Sets the renderer that renders each item from the model ({@link #getModel}).
	 *
	 * <p>Changing the renderer does not render the items again. To do so, assign
	 * the model again ({@code setModel(getModel())}), or have the model fire a
	 * {@link ListDataEvent}.
	 *
	 * @param renderer the renderer, or null to use the default rendering
	 * @since 3.0.2
	 * @see #getItemRenderer
	 */
	public void setItemRenderer(ComboitemRenderer<?> renderer) {
		_renderer = renderer;
	}

	/**
	 * Sets the renderer by the name of a class that implements
	 * {@link ComboitemRenderer}; an instance is created with its no-argument
	 * constructor. Like {@link #setItemRenderer(ComboitemRenderer)}, it does not
	 * render the items again.
	 * @param clsnm the class name, or null to keep the current renderer
	 * @throws ClassNotFoundException if the class cannot be found
	 * @throws NoSuchMethodException if the class has no no-argument constructor
	 * @throws IllegalAccessException if the constructor is not accessible
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws java.lang.reflect.InvocationTargetException if the constructor throws
	 * @throws ClassCastException if the class does not implement
	 * {@link ComboitemRenderer}
	 * @since 3.0.2
	 */
	@SuppressWarnings("rawtypes")
	public void setItemRenderer(String clsnm) throws ClassNotFoundException, NoSuchMethodException,
			IllegalAccessException, InstantiationException, java.lang.reflect.InvocationTargetException {
		if (clsnm != null)
			setItemRenderer((ComboitemRenderer) Classes.newInstanceByThread(clsnm));
	}

	private ListModel<?> syncModel(Object index) {
		ComboitemRenderer<?> renderer = null;
		final ListModel<?> subset = _model instanceof ListSubModel ? ((ListSubModel<?>) _model).getSubModel(index, -1)
				: _model;
		final int newsz = subset.getSize();

		if (!getItems().isEmpty())
			getItems().clear();

		for (int j = 0; j < newsz; ++j) {
			if (renderer == null)
				renderer = getRealRenderer();
			newUnloadedItem(renderer).setParent(this);
		}
		return subset;
	}

	private Comboitem newUnloadedItem(ComboitemRenderer<?> renderer) {
		Comboitem item = null;
		if (renderer instanceof ComboitemRendererExt)
			item = ((ComboitemRendererExt) renderer).newComboitem(this);

		if (item == null) {
			item = new Comboitem();
			item.applyProperties();
		}
		return item;
	}

	/**
	 * Handles the onInitRender event that {@link #setModel} posts: creates the
	 * items from the model, renders them, selects the item of the element that the
	 * model has selected, and posts onAfterRender. It is used only for
	 * implementation; you rarely need to call it.
	 * @param data the event, whose data is the text to pass to
	 * {@link ListSubModel#getSubModel(Object, int)}, or null to use the current text
	 * @since 3.0.2
	 */
	@SuppressWarnings("rawtypes")
	public void onInitRender(Event data) {
		//Bug #2010389
		removeAttribute(ATTR_ON_INIT_RENDER);
		final Renderer renderer = new Renderer();
		final List<Object> subModel = _model instanceof ListSubModel ? new ArrayList<Object>() : null;
		final ListModel subset = syncModel(data.getData() != null ? data.getData() : getRawText());
		try {
			int pgsz = subset.getSize(), ofs = 0, j = 0;
			for (Comboitem item = getItems().size() <= ofs ? null : getItems().get(ofs), nxt; j < pgsz
					&& item != null; ++j, item = nxt) {
				nxt = (Comboitem) item.getNextSibling(); //store it first
				final int index = j + ofs;
				final Object value = subset.getElementAt(index);
				if (subModel != null)
					subModel.add(value);
				renderer.render(item, value, index);
			}
			if (subModel != null)
				_subModel = subModel.toArray(new Object[subModel.size()]);
		} catch (Throwable ex) {
			renderer.doCatch(ex);
		} finally {
			renderer.doFinally();
		}
		Events.postEvent("onInitRenderLater", this, null); // notify databinding load-when.
		Events.postEvent(ZulEvents.ON_AFTER_RENDER, this, null);
		removeAttribute(Attributes.BEFORE_MODEL_ITEMS_RENDERED);
	}

	private void postOnInitRender(String idx) {
		//20080724, Henri Chen: optimize to avoid postOnInitRender twice
		if (getAttribute(ATTR_ON_INIT_RENDER) == null) {
			//Bug #2010389
			setAttribute(ATTR_ON_INIT_RENDER, Boolean.TRUE); //flag syncModel
			Events.postEvent("onInitRender", this, idx);
		}
	}

	@SuppressWarnings("rawtypes")
	private static final ComboitemRenderer _defRend = new ComboitemRenderer() {
		public void render(final Comboitem item, final Object data, final int index) {
			final Combobox cb = (Combobox) item.getParent();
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

				final Comboitem nci = (Comboitem) items[0];
				if (nci.getValue() == null) //template might set it
					nci.setValue(data);
				item.setAttribute(Attributes.MODEL_RENDERAS, nci);
				//indicate a new item is created to replace the existent one
				item.detach();
			}
		}
	};

	@SuppressWarnings("unchecked")
	private <T> ComboitemRenderer<T> getRealRenderer() {
		return _renderer != null ? (ComboitemRenderer<T>) _renderer : _defRend;
	}

	/** Used to render comboitem if _model is specified. */
	private class Renderer implements java.io.Serializable {
		@SuppressWarnings("rawtypes")
		private final ComboitemRenderer _renderer;
		private boolean _rendered, _ctrled;

		private Renderer() {
			_renderer = getRealRenderer();
		}

		@SuppressWarnings("unchecked")
		private void render(Comboitem item, Object value, int index) throws Throwable {
			if (!_rendered && (_renderer instanceof RendererCtrl)) {
				((RendererCtrl) _renderer).doTry();
				_ctrled = true;
			}

			try {
				try {
					_renderer.render(item, value, index);
				} catch (AbstractMethodError ex) {
					final Method m = _renderer.getClass().getMethod("render",
							new Class<?>[] { Comboitem.class, Object.class });
					m.setAccessible(true);
					m.invoke(_renderer, new Object[] { item, value });
				}
				Object v = item.getAttribute(Attributes.MODEL_RENDERAS);
				if (v != null) //a new item is created to replace the existent one
					item = (Comboitem) v;
			} catch (Throwable ex) {
				try {
					item.setLabel(Exceptions.getMessage(ex));
				} catch (Throwable t) {
					log.error("", t);
				}
				throw ex;
			}
			if (getSelectableModel().isSelected(value))
				setSelectedItem(item);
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

	/**
	 * Returns whether to open the drop-down list automatically when the user
	 * types in the text box.
	 *
	 * <p>Default: false.
	 * @return whether the list opens automatically while typing
	 */
	public boolean isAutodrop() {
		return _autodrop;
	}

	/**
	 * Sets whether to open the drop-down list automatically when the user types
	 * in the text box.
	 * @param autodrop whether to open the list automatically
	 * @see #isAutodrop
	 */
	public void setAutodrop(boolean autodrop) {
		if (_autodrop != autodrop) {
			_autodrop = autodrop;
			smartUpdate("autodrop", autodrop);
		}
	}

	/**
	 * Returns whether to complete the text as the user types (type-ahead).
	 *
	 * <p>If true, an enabled, visible item whose label starts with the typed
	 * text, ignoring case, is highlighted, and the rest of its label is filled in
	 * and selected in the text box. If false, the text is not changed and only an
	 * item whose label equals the text, ignoring case, is highlighted; the user
	 * picks an item by clicking it or with the Up and Down keys.
	 *
	 * <p>It does not change which items are listed. To list only the items that
	 * match the text, use a {@link ListSubModel} or listen to onChanging.
	 *
	 * <p>Default: true (since 5.0.0).
	 * @return whether the text is completed as the user types
	 */
	public boolean isAutocomplete() {
		return _autocomplete;
	}

	/**
	 * Sets whether to complete the text as the user types (type-ahead).
	 * @param autocomplete whether to complete the text
	 * @see #isAutocomplete
	 */
	public void setAutocomplete(boolean autocomplete) {
		if (_autocomplete != autocomplete) {
			_autocomplete = autocomplete;
			smartUpdate("autocomplete", autocomplete);
		}
	}

	/**
	 * Returns whether the drop-down list is open, as last set on the server or
	 * reported by the browser through onOpen.
	 *
	 * <p>Default: false.
	 * @return whether the drop-down list is open
	 * @since 6.0.0
	 */
	public boolean isOpen() {
		return _open;
	}

	/**
	 * Opens or closes the drop-down list. It is ignored if this combobox is not
	 * visible ({@link #isVisible}). The browser opens the list only if the
	 * combobox is really visible there, and sends no onOpen event for it.
	 * @param open whether to open the list
	 * @since 3.0.1
	 * @see #isOpen
	 * @see #open
	 * @see #close
	 */
	public void setOpen(boolean open) {
		if (isVisible()) {
			if (_open != open) {
				_open = open;
				smartUpdate("open", open);
			}
		}
	}

	/**
	 * Opens the drop-down list. Unlike {@link #setOpen}, it does not check
	 * {@link #isVisible} and asks the browser to open the list even if
	 * {@link #isOpen} is already true.
	 * @since 3.0.1
	 */
	public void open() {
		_open = true;
		response("open", new AuInvoke(this, "setOpen", true)); //don't use smartUpdate
	}

	/**
	 * Closes the drop-down list. Unlike {@link #setOpen}, it does not check
	 * {@link #isVisible} and asks the browser to close the list even if
	 * {@link #isOpen} is already false.
	 * @since 3.0.1
	 */
	public void close() {
		_open = false;
		response("open", new AuInvoke(this, "setOpen", false)); //don't use smartUpdate
	}

	/**
	 * Returns whether the button that opens the drop-down list, at the end of the
	 * text box, is visible. Without the button, the list can still be opened with
	 * the keyboard (Alt+Down), by {@link #isAutodrop} or by {@link #open}.
	 *
	 * <p>Default: true.
	 * @return whether the button is visible
	 */
	public boolean isButtonVisible() {
		return _btnVisible;
	}

	/**
	 * Sets whether the button that opens the drop-down list is visible.
	 * @param visible whether to show the button
	 * @see #isButtonVisible
	 */
	public void setButtonVisible(boolean visible) {
		if (_btnVisible != visible) {
			_btnVisible = visible;
			smartUpdate("buttonVisible", visible);
		}
	}

	/**
	 * Returns whether moving to an item with the Up and Down keys selects it at
	 * once.
	 *
	 * <p>If true, each move sets the text and sends onChange and onSelect. If
	 * false, a move while the drop-down list is open highlights the item and
	 * puts its label in the text box but sends no onChange or onSelect; Enter
	 * confirms the selection and Escape restores the previous text.
	 * With the list closed, the keys select at once either way, unless
	 * {@link #isAutodrop} is true: then the key opens the list, and with instant
	 * select off it only highlights the item.
	 *
	 * <p>Default: true.
	 * @return whether moving with the Up and Down keys selects at once
	 * @since 8.6.1
	 */
	public boolean isInstantSelect() {
		return _instantSelect;
	}

	/**
	 * Sets whether moving to an item with the Up and Down keys selects it at once.
	 * @param instantSelect whether to select at once
	 * @since 8.6.1
	 * @see #isInstantSelect
	 */
	public void setInstantSelect(boolean instantSelect) {
		if (_instantSelect != instantSelect) {
			_instantSelect = instantSelect;
			smartUpdate("instantSelect", instantSelect);
		}
	}

	/**
	 * Returns a live list of all {@link Comboitem}s: adding to or removing from it
	 * adds or removes the items of this combobox. It is the same as
	 * {@link #getChildren}.
	 * @return the live list of items
	 */
	public List<Comboitem> getItems() {
		return cast(getChildren());
	}

	/**
	 * Returns the number of items.
	 * @return the number of items
	 */
	public int getItemCount() {
		return getItems().size();
	}

	/**
	 * Returns the item at the index, starting at 0.
	 * @param index the index of the item
	 * @return the item at the index
	 * @throws IndexOutOfBoundsException if index is negative or not less than
	 * {@link #getItemCount}
	 */
	public Comboitem getItemAtIndex(int index) {
		return getItems().get(index);
	}

	/**
	 * Creates a {@link Comboitem} with the label and appends it as the last item.
	 * @param label the label of the new item
	 * @return the new item
	 */
	public Comboitem appendItem(String label) {
		final Comboitem item = new Comboitem(label);
		item.setParent(this);
		return item;
	}

	/**
	 * Removes the item at the index.
	 * @param index the index of the item, starting at 0
	 * @return the removed item
	 * @throws IndexOutOfBoundsException if index is negative or not less than
	 * {@link #getItemCount}
	 */
	public Comboitem removeItemAt(int index) {
		final Comboitem item = getItemAtIndex(index);
		removeChild(item);
		return item;
	}

	/**
	 * Returns the selected item, or null if none is selected.
	 *
	 * <p>The selection follows the value: once the value has changed, the
	 * selected item is the first item whose label equals the value exactly, or null
	 * if there is none, and the selection of the model, if any, is updated to
	 * match.
	 * @return the selected item, or null if none is selected
	 * @since 2.4.0
	 */
	public Comboitem getSelectedItem() {
		syncValueToSelection();
		return _selItem;
	}

	/**
	 * Selects the item, and sets the value to its label; passing null clears the
	 * selection and sets the value to "" without validating it against the
	 * constraint. The item is compared with the selected item as last recorded:
	 * by this method, by the user, or by {@link #getSelectedItem} or
	 * {@link #getSelectedIndex}, which re-derive it from the value.
	 * {@link #setValue} alone does not update it: if they are the same, nothing
	 * changes, even if the value has changed since.
	 * No onSelect or onChange event is sent, and the selection of the
	 * model, if any, is not changed.
	 *
	 * <p>If several items have the same label, the browser highlights the first of
	 * them; unlike {@link Listbox}, a combobox cannot tell them apart.
	 * @param item the item to select, or null to clear the selection
	 * @throws UiException if item is not a child of this combobox
	 * @throws WrongValueException if the label of the item does not pass the
	 * constraint
	 * @since 3.0.2
	 * @see #getSelectedItem
	 */
	public void setSelectedItem(Comboitem item) {
		if (item != null && item.getParent() != this)
			throw new UiException("Not a child: " + item);

		if (item != _selItem) {
			_selItem = item;
			if (item != null) {
				setValue(item.getLabel());
				smartUpdate("selectedItemUuid_", item.getUuid());
			} else {
				//Bug#2919037: don't call setRawValue(), or the error message will be cleared
				if (_value != null && !"".equals(_value)) {
					_value = "";
					smartUpdate("value", coerceToString(_value));
				}
			}
			_lastCkVal = getValue();
		}
	}

	/**
	 * Selects the item at the index, as {@link #setSelectedItem} does.
	 * @param jsel the index of the item; -1 or any smaller value clears the selection
	 * @throws UiException if jsel is not less than {@link #getItemCount}
	 * @throws WrongValueException if the label of the item does not pass the
	 * constraint
	 * @since 3.0.2
	 * @see #getSelectedIndex
	 */
	public void setSelectedIndex(int jsel) {
		if (jsel >= getItemCount())
			throw new UiException("Out of bound: " + jsel + " while size=" + getItemCount());
		if (jsel < -1)
			jsel = -1;
		setSelectedItem(jsel >= 0 ? getItemAtIndex(jsel) : null);
		//Bug#2919037: setSelectedIndex(-1) shall unselect even with constraint
	}

	/**
	 * Returns the index of the selected item ({@link #getSelectedItem}), or -1 if
	 * none is selected.
	 * @return the index of the selected item, or -1 if none is selected
	 * @since 3.0.1
	 */
	public int getSelectedIndex() {
		syncValueToSelection();
		return _selItem != null ? _selItem.getIndex() : -1;
	}

	/**
	 * Returns the width of the drop-down list, or null if the list is sized to its
	 * content and is at least as wide as the combobox.
	 *
	 * <p>Default: null.
	 * @return the width, or null if the list is sized to its content
	 * @since 8.0.3
     */
	public String getPopupWidth() {
		return _popupWidth;
	}

	/**
	 * Sets the width of the drop-down list. A percentage is relative to the width
	 * of the combobox: "130%" on a 300px combobox makes a 390px list. Any other
	 * value, such as "400px", is used as the CSS width of the list.
	 * @param popupWidth the width of the list, or null to size it to its content
	 * @since 8.0.3
	 * @see #getPopupWidth
     */
	public void setPopupWidth(String popupWidth) {
		if (!Objects.equals(popupWidth, _popupWidth)) {
			_popupWidth = popupWidth;
			smartUpdate("popupWidth", popupWidth);
		}
	}

	/**
	 * Not supported: a combobox has a single line.
	 * @param multiline must be false
	 * @throws UnsupportedOperationException if multiline is true
	 */
	public void setMultiline(boolean multiline) {
		if (multiline)
			throw new UnsupportedOperationException("Combobox doesn't support multiline");
	}

	/**
	 * Not supported: a combobox has a single row.
	 * @param rows must be 1
	 * @throws UnsupportedOperationException if rows is not 1
	 */
	public void setRows(int rows) {
		if (rows != 1)
			throw new UnsupportedOperationException("Combobox doesn't support multiple rows, " + rows);
	}

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/**
	 * A utility class to implement {@link #getExtraCtrl}. It is used only by
	 * component developers.
	 *
	 * <p>As a {@link Blockable}, it blocks the requests from the browser while
	 * the combobox is disabled or not really visible, and onChanging while it is
	 * read-only; onOpen is never blocked. A subclass that needs more client
	 * controls can override {@link #getExtraCtrl} to return an instance of a class
	 * extending this one.
	 */
	protected class ExtraCtrl extends Textbox.ExtraCtrl implements Blockable {
		public boolean shallBlock(AuRequest request) {
			// B50-3316103: special case of readonly component: do not block onChange and onSelect
			final String cmd = request.getCommand();
			if (Events.ON_OPEN.equals(cmd))
				return false;
			return isDisabled() || (isReadonly() && Events.ON_CHANGING.equals(cmd))
					|| !Components.isRealVisible(Combobox.this);
		}
	}

	private void syncSelectionToModel() {
		if (_model != null) {
			List<Object> selObjs = new ArrayList<Object>();
			if (_selItem != null)
				selObjs.add(getElementAt(_selItem.getIndex()));
			getSelectableModel().setSelection(selObjs);
		}
	}

	/**
	 * Sets the CSS class of the icon in the button that opens the drop-down list.
	 * @param iconSclass the CSS class of the icon
	 * @since 8.6.2
	 * @see #getIconSclass
	 */
	public void setIconSclass(String iconSclass) {
		if (!Objects.equals(_iconSclass, iconSclass)) {
			_iconSclass = iconSclass;
			smartUpdate("iconSclass", iconSclass);
		}
	}

	/**
	 * Returns the CSS class of the icon in the button that opens the drop-down list.
	 *
	 * <p>Default: {@link #ICON_SCLASS}, "z-icon-caret-down".
	 * @return the CSS class of the icon
	 * @since 8.6.2
	 */
	public String getIconSclass() {
		return _iconSclass;
	}

	public String getZclass() {
		return _zclass == null ? "z-combobox" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "autodrop", _autodrop);
		if (!_autocomplete)
			renderer.render("autocomplete", false);
		if (!_btnVisible)
			renderer.render("buttonVisible", false);
		if (_selItem != null)
			renderer.render("selectedItemUuid_", _selItem.getUuid());
		if (_popupWidth != null)
			renderer.render("popupWidth", _popupWidth);
		if (_emptySearchMessage != null)
			renderer.render("emptySearchMessage", _emptySearchMessage);
		if (!_instantSelect)
			renderer.render("instantSelect", false);
		if (!ICON_SCLASS.equals(_iconSclass))
			renderer.render("iconSclass", _iconSclass);

		// handle open state here instead of send AuInvoke for Stateless
		if (_open)
			renderer.render("open", true);
	}

	/**
	 * Processes an AU request. In addition to what {@link Textbox#service} handles,
	 * it handles onOpen, which updates {@link #isOpen}, and onSelect, which updates
	 * the selected item and the selection of the model, if any, before the
	 * {@link SelectEvent} is posted. After onChange, the selected item is synchronized
	 * with the new value.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_OPEN)) {
			OpenEvent evt = OpenEvent.getOpenEvent(request);
			_open = evt.isOpen();
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_SELECT)) {
			final Set<Comboitem> prevSelectedItems = new LinkedHashSet<Comboitem>();
			Comboitem prevSeld = (Comboitem) request.getDesktop()
					.getComponentByUuidIfAny((String) request.getData().get("prevSeld"));
			// ZK-2089: should skip when selected item is null
			if (prevSeld != null)
				prevSelectedItems.add(prevSeld);
			SelectEvent<Comboitem, Object> evt = SelectEvent.getSelectEvent(request,
					new SelectEvent.SelectedObjectHandler<Comboitem>() {
						public Set<Object> getObjects(Set<Comboitem> items) {
							if (items == null || items.isEmpty() || _model == null)
								return null;
							Set<Object> objs = new LinkedHashSet<Object>();
							// ZK-5047: we cannot use index here (if it's ListSubModel case)
							if (_model instanceof ListSubModel) {
								for (Comboitem i : items) {
									objs.add(i.getValue());
								}
							} else {
								for (Comboitem i : items) {
									objs.add(_model.getElementAt(i.getIndex()));
								}
							}
							return objs;
						}

						public Set<Comboitem> getPreviousSelectedItems() {
							return prevSelectedItems;
						}

						// in single selection, getPreviousSelectedItems() is same as getPreviousSelectedItems()
						public Set<Comboitem> getUnselectedItems() {
							return getPreviousSelectedItems();
						}

						public Set<Object> getPreviousSelectedObjects() {
							Set<Comboitem> items = getPreviousSelectedItems();
							if (_model == null || items.size() < 1)
								return null;
							else {
								Set<Object> s = new LinkedHashSet<Object>();
								s.add(_model.getElementAt(((Comboitem) items.iterator().next()).getIndex()));
								return s;
							}
						}

						// in single selection, getUnselectedObjects() is same as getPreviousSelectedObjects()
						public Set<Object> getUnselectedObjects() {
							return getPreviousSelectedObjects();
						}
					});
			Comboitem oldSel = _selItem;
			Set<Comboitem> selItems = evt.getSelectedItems();
			_selItem = selItems != null && !selItems.isEmpty() ? (Comboitem) selItems.iterator().next() : null;
			if (getModel() instanceof ListSubModel && _selItem == null && ((List) request.getData().get("items")).size() != 0) {
				_selItem = oldSel; // selItem might be missing when new items are created in the same AU, sync back
				if (selItems != null) {
					selItems.add(oldSel);
				}
			}
			_lastCkVal = getValue(); //onChange is sent before onSelect

			syncSelectionToModel();
			//ZK-1987: Combobox item selection rely items label string
			String val = _lastCkVal;
			if (_selItem != null && oldSel != null && !oldSel.equals(_selItem) && oldSel.getLabel().equals(val))
				Events.postEvent(new InputEvent(Events.ON_CHANGE, this, val, val));
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_CHANGE)) {
			super.service(request, everError);
			// Bug ZK-1492: synchronize the input value to selection
			syncValueToSelection();
		} else
			super.service(request, everError);
	}

	/**
	 * Checks that the new child is a {@link Comboitem}.
	 * @throws UiException if newChild is not a {@link Comboitem}
	 */
	public void beforeChildAdded(Component newChild, Component refChild) {
		if (!(newChild instanceof Comboitem))
			throw new UiException("Unsupported child for Combobox: " + newChild);
		super.beforeChildAdded(newChild, refChild);
	}

	/**
	 * Returns true: a combobox can have {@link Comboitem} children.
	 */
	protected boolean isChildable() {
		return true;
	}

	public void onChildAdded(Component child) {
		super.onChildAdded(child);
		_syncItemIndicesLater = true;
		smartUpdate("repos", true);
	}

	public void onChildRemoved(Component child) {
		super.onChildRemoved(child);
		_syncItemIndicesLater = true;
		if (child == _selItem) {
			// Bug B60-ZK-1202.zul
			_selItem = null;
			schedSyncValueToSelection();
		}
		smartUpdate("repos", true);
	}

	void syncItemIndices() { //called by Comboitem
		if (_syncItemIndicesLater) {
			_syncItemIndicesLater = false;
			int j = 0;
			for (final Comboitem item : getItems())
				item.setIndexDirectly(j++);
		}
	}

	private void syncValueToSelection() {
		final String value = getValue();
		if (!Objects.equals(_lastCkVal, value)) {
			_lastCkVal = value;
			_selItem = null;
			for (final Comboitem item : getItems()) {
				if (Objects.equals(value, item.getLabel())) {
					_selItem = item;
					break;
				}
			}
			syncSelectionToModel();
		}
	}

	void schedSyncValueToSelection() {
		_lastCkVal = null;
	}

	Comboitem getSelectedItemDirectly() {
		return _selItem;
	}

	@SuppressWarnings("rawtypes")
	public Object clone() {
		final Combobox clone = (Combobox) super.clone();
		clone._selItem = null;
		clone.schedSyncValueToSelection();
		if (clone._model != null) {
			if (clone._model instanceof ComponentCloneListener) {
				final ListModel model = (ListModel) ((ComponentCloneListener) clone._model).willClone(clone);
				if (model != null)
					clone._model = model;
			}
			clone._dataListener = null;
			clone._eventListener = null;
			clone.initDataListener();
		}
		return clone;
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		schedSyncValueToSelection();
		if (_model != null) {
			initDataListener();

			// Map#Entry cannot be serialized, we have to restore them
			if (_model instanceof ListModelMap) {
				for (final Comboitem item : getItems()) {
					item.setValue(getElementAt(item.getIndex()));
				}
			}
		}
	}

	public void sessionWillPassivate(Page page) {
		super.sessionWillPassivate(page);
		willPassivate(_model);
		willPassivate(_renderer);
	}

	public void sessionDidActivate(Page page) {
		super.sessionDidActivate(page);
		didActivate(_model);
		didActivate(_renderer);
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(3);

	static {
		_properties.put("buttonVisible", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean value) {
				((Combobox) cmp).setButtonVisible(value);
			}

			public Boolean getValue(Component cmp) {
				return ((Combobox) cmp).isButtonVisible();
			}
		});
		_properties.put("autocomplete", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean value) {
				((Combobox) cmp).setAutocomplete(value);
			}

			public Boolean getValue(Component cmp) {
				return ((Combobox) cmp).isAutocomplete();
			}
		});
		_properties.put("autodrop", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean value) {
				((Combobox) cmp).setAutodrop(value);
			}

			public Boolean getValue(Component cmp) {
				return ((Combobox) cmp).isAutodrop();
			}
		});
		_properties.put("instantSelect", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean value) {
				((Combobox) cmp).setInstantSelect(value);
			}

			public Boolean getValue(Component cmp) {
				return ((Combobox) cmp).isInstantSelect();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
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
}
