/* Tabbox.java

	Purpose:

	Description:

	History:
		Tue Jul 12 10:42:31     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
 */
package org.zkoss.zul;

import java.util.Iterator;

import org.zkoss.io.Serializables;
import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApps;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Deferrable;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.event.ListDataListener;
import org.zkoss.zul.event.ZulEvents;
import org.zkoss.zul.ext.Selectable;
import org.zkoss.zul.impl.TabboxEngine;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * A container of tabs: it holds a {@link Tabs} with the {@link Tab}s, a
 * {@link Tabpanels} with one {@link Tabpanel} per tab (in the same order), and
 * optionally a {@link Toolbar}. Only the tab panel of the selected tab is shown.
 *
 * <pre>{@code
 * <tabbox>
 *     <tabs>
 *         <tab label="General"/>
 *         <tab label="Advanced" closable="true"/>
 *     </tabs>
 *     <tabpanels>
 *         <tabpanel>General settings</tabpanel>
 *         <tabpanel>Advanced settings</tabpanel>
 *     </tabpanels>
 * </tabbox>
 * }</pre>
 *
 * <p>Events: onSelect ({@link org.zkoss.zk.ui.event.SelectEvent}) is sent when the user
 * selects a tab; the tabbox receives the onSelect events of its tabs.
 *
 * <p>Molds:
 * <dl>
 * <dt>default</dt>
 * <dd>The tabs are placed on one side of the panels ({@link #setOrient}).</dd>
 * <dt>accordion and accordion-lite</dt>
 * <dd>Each tab is placed above its panel, like an accordion. Only the horizontal
 * orient is supported.</dd>
 * </dl>
 *
 * <p>A {@link Toolbar} is allowed only in a horizontal tabbox, and it is rendered
 * only in the default mold when {@link #isTabscroll()} is true (since 3.6.3).
 *
 * <p>Default {@link #getZclass}: "z-tabbox" (since 3.5.0).
 *
 * <p>[ZK EE] Besides creating {@link Tab} and {@link Tabpanel} components, you
 * could assign a data model ({@link ListModel}, which must implement {@link Selectable})
 * with {@link #setModel(ListModel)} (since 7.0.0). The tabbox then creates a tab and a
 * tab panel for each element and renders them with a {@link TabboxRenderer}
 * ({@link #setTabboxRenderer(TabboxRenderer)}). The default renderer sets the label of
 * the tab to the element's {@code toString()} and adds a {@link Label} with the same
 * text to the tab panel.
 *
 * <p>With a model, use {@link Selectable#getSelection} to get the selected data,
 * rather than {@link Tabbox#getSelectedTab()}:
 * <pre>{@code
 * Set<Object> selection = tabbox.getSelectableModel().getSelection();
 * }</pre>
 *
 * @author tomyeh
 */
public class Tabbox extends XulElement {
	private transient Tabs _tabs;
	private transient Toolbar _toolbar;
	private transient Tabpanels _tabpanels;
	private transient Tab _seltab;
	private String _panelSpacing;
	private String _orient = "top";
	private boolean _tabscroll = true;
	private boolean _maximalHeight = false;
	/** The event listener used to listen onSelect for each tab. */
	transient EventListener<Event> _listener;

	private transient ListModel<?> _model;
	private transient ListDataListener _dataListener;
	private transient TabboxRenderer<?> _renderer;
	private transient TabboxEngine _engine;

	/**
	 * Constructs a tabbox.
	 */
	public Tabbox() {
		init();
	}

	private void init() {
		_listener = new Listener();
	}

	/** Returns the tabbox engine that renders the model, creating the default one
	 * ({@link #newTabboxEngine}) on first use.
	 * @return the tabbox engine
	 * @exception UiException if failed to load the engine
	 * @since 7.0.0
	 */
	public TabboxEngine getEngine() throws UiException {
		if (_engine == null)
			_engine = newTabboxEngine();
		return _engine;
	}

	/** Sets the tabbox engine that renders the model ({@link ListModel}), and posts
	 * an onInitRender event to render it again.
	 * @param engine the engine, or null to use the default one
	 * @since 7.0.0
	 */
	public void setEngine(TabboxEngine engine) {
		if (_engine != engine) {
			_engine = engine;
		}

		postOnInitRender();
	}

	/** Instantiates the default tabbox engine.
	 * It is called, if {@link #setEngine} is not called with non-null
	 * engine.
	 *
	 * <p>By default, it looks up the library property called
	 * {@code org.zkoss.zul.tabbox.engine.class}, which ZK EE sets.
	 * If found, the value is assumed to be
	 * the class name of the tabbox engine (it must implement
	 * {@link TabboxEngine}).
	 * If not found, {@link UiException} is thrown.
	 *
	 * <p>Derived class might override this method to provide your
	 * own default class.
	 *
	 * @return a new instance of the default tabbox engine
	 * @exception UiException if failed to instantiate the engine
	 * @since 7.0.0
	 */
	protected TabboxEngine newTabboxEngine() throws UiException {
		final String PROP = "org.zkoss.zul.tabbox.engine.class";
		final String klass = Library.getProperty(PROP);
		if (klass == null)
			throw new UiException("Library property,  " + PROP + ", required");

		final Object v;
		try {
			v = Classes.newInstanceByThread(klass);
		} catch (Exception ex) {
			throw UiException.Aide.wrap(ex);
		}
		if (!(v instanceof TabboxEngine))
			throw new UiException(TabboxEngine.class + " must be implemented by " + v);
		return (TabboxEngine) v;
	}

	/**
	 * Returns the model as a {@link Selectable}, or null if there is no model.
	 * @return the model as a {@link Selectable}, or null if there is no model
	 * @since 7.0.0
	 */
	@SuppressWarnings("unchecked")
	public Selectable<Object> getSelectableModel() {
		return (Selectable<Object>) _model;
	}

	private static boolean disableFeature() {
		return !WebApps.getFeature("ee");
	}

	/**
	 * Sets the list model associated with this tabbox. [ZK EE]
	 *
	 * <p>A different non-null model clears the selected tab and posts an onInitRender
	 * event to render the tabs; assigning the same model again does nothing. A null
	 * model dissociates the previous model and invalidates the tabbox.
	 *
	 * @param model
	 *            the list model to associate, or null to dissociate any
	 *            previous model. It must implement {@link Selectable}.
	 * @exception UiException
	 *                if the model does not implement {@link Selectable}
	 * @throws IllegalAccessError if it is not ZK EE
	 * @see #getModel
	 * @since 7.0.0
	 */
	public void setModel(ListModel<?> model) {
		if (disableFeature())
			throw new IllegalAccessError("ZK EE version only!");
		if (model != null) {
			if (!(model instanceof Selectable))
				throw new UiException(model.getClass() + " must implement " + Selectable.class);

			if (_model != model) {
				if (_model != null) {
					_model.removeListDataListener(_dataListener);
				}
				_model = model;
				_seltab = null;
				initDataListener();
				postOnInitRender();
			}
		} else if (_model != null) {
			_model.removeListDataListener(_dataListener);
			_model = null;
			invalidate();
		}
	}

	private void initDataListener() {
		if (_dataListener == null)
			_dataListener = new ListDataListener() {
				public void onChange(ListDataEvent event) {
					getEngine().doDataChange(Tabbox.this, event);
				}
			};
		_model.addListDataListener(_dataListener);
	}

	/**
	 * Returns the renderer to render each tab and tabpanel, or null if the default renderer
	 * is used.
	 * @param <T> the type of the data that the renderer renders
	 * @return the renderer, or null if the default renderer is used
	 * @see #setTabboxRenderer(TabboxRenderer)
	 * @since 7.0.0
	 */
	@SuppressWarnings("unchecked")
	public <T> TabboxRenderer<T> getTabboxRenderer() {
		return (TabboxRenderer<T>) _renderer;
	}

	/**
	 * Sets the renderer which is used to render each tab and tabpanel if {@link #getModel}
	 * is not null. [ZK EE]
	 * 
	 * <p>
	 * A different renderer posts an onInitRender event, which renders the tabs again.
	 *
	 * @param renderer
	 *            the renderer, or null to use the default.
	 * @throws IllegalAccessError if it is not ZK EE
	 * @see #getTabboxRenderer
	 * @since 7.0.0
	 */
	public void setTabboxRenderer(TabboxRenderer<?> renderer) {
		if (disableFeature())
			throw new IllegalAccessError("ZK EE version only!");
		if (_renderer != renderer) {
			_renderer = renderer;
			postOnInitRender();
		}
	}

	/**
	 * Sets the renderer by use of a class name. It creates an instance
	 * automatically. [ZK EE]
	 *
	 * @param clsnm the class name of a {@link TabboxRenderer}; null does nothing
	 * @throws ClassNotFoundException if the class is not found
	 * @throws NoSuchMethodException if the class has no public no-argument constructor
	 * @throws IllegalAccessException if the class or its constructor is not accessible
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws java.lang.reflect.InvocationTargetException if the constructor throws
	 * an exception
	 * @since 7.0.0
	 * @see #setTabboxRenderer(TabboxRenderer)
	 */
	public void setTabboxRenderer(String clsnm) throws ClassNotFoundException, NoSuchMethodException,
			IllegalAccessException, InstantiationException, java.lang.reflect.InvocationTargetException {
		if (clsnm != null)
			setTabboxRenderer((TabboxRenderer<?>) Classes.newInstanceByThread(clsnm));
	}

	/**
	 * Processes the onInitRender event, posted by {@link #postOnInitRender}: renders the
	 * tabs from the model with the engine, posts onAfterRender and invalidates the
	 * tabbox.
	 * @throws IllegalAccessError if it is not ZK EE
	 */
	public void onInitRender() {
		if (disableFeature())
			throw new IllegalAccessError("ZK EE version only!");
		removeAttribute(TabboxEngine.ATTR_ON_INIT_RENDER_POSTED);
		doInitRenderer();
		invalidate();
	}

	private void doInitRenderer() {
		if (disableFeature())
			throw new IllegalAccessError("ZK EE version only!");
		getEngine().doInitRenderer(this);
		Events.postEvent(ZulEvents.ON_AFTER_RENDER, this, null);

	}

	/**
	 * Component internal use only. Posts an onInitRender event, unless one is already
	 * pending.
	 * @since 7.0.0
	 */
	public void postOnInitRender() {
		if (getAttribute(TabboxEngine.ATTR_ON_INIT_RENDER_POSTED) == null) {
			setAttribute(TabboxEngine.ATTR_ON_INIT_RENDER_POSTED, Boolean.TRUE);
			Events.postEvent("onInitRender", this, null);
		}
	}

	/**
	 * Returns the model associated with this tabbox, or null if this
	 * tabbox is not associated with any list data model.
	 * @param <T> the type of the elements of the model
	 * @return the model, or null if there is none
	 * @see #setModel
	 */
	@SuppressWarnings("unchecked")
	public <T> ListModel<T> getModel() {
		return (ListModel<T>) _model;
	}

	boolean inAccordionMold() {
		return getMold().startsWith("accordion");
	}

	/**
	 * Returns the tabs that this tabbox owns, or null if it has none.
	 * @return the tabs, or null if there is none
	 */
	public Tabs getTabs() {
		return _tabs;
	}

	/**
	 * Returns the auxiliary toolbar that this tabbox owns, or null if it has none.
	 *
	 * @return the toolbar, or null if there is none
	 * @since 3.6.3
	 */
	public Toolbar getToolbar() {
		return _toolbar;
	}

	/**
	 * Returns the tabpanels that this tabbox owns, or null if it has none.
	 * @return the tabpanels, or null if there is none
	 */
	public Tabpanels getTabpanels() {
		return _tabpanels;
	}

	/**
	 * Returns whether the tab scrolling is enabled: when the tabs do not fit in the
	 * tab bar, scroll buttons are shown.
	 * <p>Default: true.
	 * @return whether the tab scrolling is enabled
	 * @see #setTabscroll
	 * @since 3.5.0
	 */
	public boolean isTabscroll() {
		return _tabscroll;
	}

	/**
	 * Sets whether to enable the tab scrolling.
	 * @param tabscroll whether to enable the tab scrolling
	 * @see #isTabscroll
	 * @since 3.5.0
	 */
	public void setTabscroll(boolean tabscroll) {
		if (_tabscroll != tabscroll) {
			_tabscroll = tabscroll;
			smartUpdate("tabscroll", _tabscroll);
		}
	}

	/**
	 * Returns whether every tab panel gets the height of the tallest one when the
	 * tabbox is first shown, so the tabbox keeps its height when the selection changes.
	 * <p>
	 * Default: false.
	 * @return whether every tab panel gets the height of the tallest one
	 * @see #setMaximalHeight
	 * @since 7.0.0
	 */
	public boolean isMaximalHeight() {
		return _maximalHeight;
	}

	/**
	 * Sets whether every tab panel gets the height of the tallest one.
	 * <p>
	 * If true, client render-on-demand is disabled for this tabbox, so all tab panels
	 * are rendered.
	 * @param maximalHeight whether every tab panel gets the height of the tallest one
	 * @see #isMaximalHeight
	 * @since 7.0.0
	 */
	public void setMaximalHeight(boolean maximalHeight) {
		if (_maximalHeight != maximalHeight) {
			_maximalHeight = maximalHeight;
			smartUpdate("maximalHeight", _maximalHeight);
		}
	}

	/**
	 * Returns the spacing between {@link Tabpanel}s. The molds of this release do
	 * not render it.
	 * <p>
	 * Default: null (no spacing).
	 * @return the spacing, or null if there is none
	 * @see #setPanelSpacing
	 */
	public String getPanelSpacing() {
		return _panelSpacing;
	}

	/**
	 * Sets the spacing between {@link Tabpanel}s. Changing it re-renders the tabbox.
	 * @param panelSpacing the spacing; empty ("") is stored as null
	 * @see #getPanelSpacing
	 */
	public void setPanelSpacing(String panelSpacing) {
		if (panelSpacing != null && panelSpacing.length() == 0)
			panelSpacing = null;

		if (!Objects.equals(_panelSpacing, panelSpacing)) {
			_panelSpacing = panelSpacing;
			smartUpdate("panelSpacing", _panelSpacing);
		}
	}

	/**
	 * Returns the index of the selected tab, or -1 if no tab is selected.
	 * @return the index of the selected tab, or -1 if none
	 * @see #setSelectedIndex
	 */
	public int getSelectedIndex() {
		return _seltab != null ? _seltab.getIndex() : -1;
	}

	/**
	 * Selects the tab at the given index, as {@link #setSelectedTab} does.
	 * @param j the index of the tab; a negative index selects the first tab
	 * @throws IllegalStateException if the tabbox has no {@link Tabs}
	 * @throws IndexOutOfBoundsException if j is not less than the number of tabs
	 * @throws IllegalArgumentException if j is negative and there is no tab
	 * @see #getSelectedIndex
	 */
	public void setSelectedIndex(int j) {
		final Tabs tabs = getTabs();
		if (tabs == null)
			throw new IllegalStateException("No tab at all");
		if (j >= 0)
			setSelectedTab((Tab) tabs.getChildren().get(j));
		else
			setSelectedTab((Tab) tabs.getFirstChild());
	}

	/**
	 * Returns the tab panel of the selected tab, or null if no tab is selected or
	 * the selected tab has no tab panel.
	 * @return the tab panel of the selected tab, or null
	 */
	public Tabpanel getSelectedPanel() {
		return _seltab != null ? _seltab.getLinkedPanel() : null;
	}

	/**
	 * Selects the tab linked to the given tab panel, as {@link #setSelectedTab} does.
	 * It does nothing if the panel has no linked tab.
	 * @param panel the tab panel
	 * @throws IllegalArgumentException if panel is null
	 * @throws UiException if panel does not belong to this tabbox
	 */
	public void setSelectedPanel(Tabpanel panel) {
		if (panel == null)
			throw new IllegalArgumentException("null tabpanel");
		if (panel.getTabbox() != this)
			throw new UiException("Not a child: " + panel);
		final Tab tab = panel.getLinkedTab();
		if (tab != null)
			setSelectedTab(tab);
	}

	/**
	 * Returns the selected tab, or null if no tab is selected.
	 * @return the selected tab, or null
	 * @see #setSelectedTab
	 */
	public Tab getSelectedTab() {
		return _seltab;
	}

	/**
	 * Selects the given tab and deselects the previously selected one. It does not
	 * send onSelect, and it does not change the selection of the model.
	 * @param tab the tab
	 * @throws IllegalArgumentException if tab is null
	 * @throws UiException if tab does not belong to this tabbox
	 * @see #getSelectedTab
	 */
	public void setSelectedTab(Tab tab) {
		selectTabDirectly(tab, false);
	}

	void selectTabDirectly(Tab tab, boolean byClient) {
		if (tab == null)
			throw new IllegalArgumentException("null tab");
		if (tab.getTabbox() != this)
			throw new UiException("Not my child: " + tab);
		if (tab != _seltab) {
			if (_seltab != null)
				_seltab.setSelectedDirectly(false);

			try {
				// avoid recursive invoking
				if (getAttribute(TabboxEngine.ATTR_CHANGING_SELECTION) == null) {
					setAttribute(TabboxEngine.ATTR_CHANGING_SELECTION, Boolean.TRUE);
					_seltab = tab;
					_seltab.setSelectedDirectly(true);
					if (byClient && _model != null) {
						Selectable<Object> sm = getSelectableModel();
						if (!sm.isSelected(_model.getElementAt(_seltab.getIndex()))) {
							sm.clearSelection();
							sm.addToSelection(_model.getElementAt(_seltab.getIndex()));
						}
					}
				}
			} finally {
				removeAttribute(TabboxEngine.ATTR_CHANGING_SELECTION);
			}
			if (!byClient)
				smartUpdate("selectedTab", _seltab);
		}
	}

	/**
	 * Returns the side of the panels where the tabs are placed: "top", "bottom",
	 * "left" or "right".
	 *
	 * <p>
	 * Default: "top".
	 *
	 * <p>
	 * Note: only the default mold supports it (not supported if accordion).
	 * @return "top", "bottom", "left" or "right"
	 * @see #setOrient
	 */
	public String getOrient() {
		return this._orient;
	}

	/**
	 * Sets the mold.
	 *
	 * @param mold "default", "accordion" or "accordion-lite"
	 * @throws WrongValueException if the tabbox is vertical and mold starts with
	 * "accordion"
	 */
	public void setMold(String mold) {
		if (isVertical()) {
			if (mold.startsWith("accordion")) {
				throw new WrongValueException("Unsupported vertical orient in mold : " + mold);
			} else {
				super.setMold(mold);
			}
		} else {
			super.setMold(mold);
		}
	}

	/**
	 * Sets the side of the panels where the tabs are placed.
	 *
	 * <p>Since 7.0.0, "horizontal" is stored as "top" and "vertical" as "left".
	 *
	 * @param orient "top", "left", "bottom" or "right" ("horizontal" and "vertical"
	 * are also accepted)
	 * @throws WrongValueException if orient is another value or null; if the mold is an
	 * accordion mold, whatever the value; or if the tabbox has a toolbar and orient is
	 * vertical
	 * @see #getOrient
	 */
	public void setOrient(String orient) throws WrongValueException {
		if (!"horizontal".equals(orient) && !"top".equals(orient) && !"bottom".equals(orient)
				&& !"vertical".equals(orient) && !"right".equals(orient) && !"left".equals(orient))
			throw new WrongValueException("Unknow orient : " + orient);
		if (inAccordionMold())
			throw new WrongValueException("Unsupported vertical orient in mold : " + getMold());
		if (_toolbar != null && ("vertical".equals(orient) || "right".equals(orient) || "left".equals(orient)))
			throw new WrongValueException("Unsupported vertical orient when there is a toolbar");
		if (!Objects.equals(_orient, orient)) {
			if ("horizontal".equals(orient))
				this._orient = "top";
			else if ("vertical".equals(orient))
				this._orient = "left";
			else
				this._orient = orient;
			smartUpdate("orient", _orient);
		}
	}

	/**
	 * Returns whether it is a horizontal tabbox: the orient is "top" or "bottom".
	 *
	 * @return true if the orient is "top" or "bottom"
	 * @since 3.0.3
	 */
	public boolean isHorizontal() {
		String orient = getOrient();
		return "horizontal".equals(orient) || "top".equals(orient) || "bottom".equals(orient);
	}

	/**
	 * Returns whether it is the top orientation.
	 * @return true if the orient is "top"
	 * @since 7.0.0
	 */
	public boolean isTop() {
		String orient = getOrient();
		return "horizontal".equals(orient) || "top".equals(orient);
	}

	/**
	 * Returns whether it is the bottom orientation.
	 * @return true if the orient is "bottom"
	 * @since 7.0.0
	 */
	public boolean isBottom() {
		return "bottom".equals(getOrient());
	}

	/**
	 * Returns whether it is a vertical tabbox: the orient is "left" or "right".
	 *
	 * @return true if the orient is "left" or "right"
	 * @since 3.0.3
	 */
	public boolean isVertical() {
		String orient = getOrient();
		return "vertical".equals(orient) || "right".equals(orient) || "left".equals(orient);
	}

	/**
	 * Returns whether it is the left orientation.
	 *
	 * @return true if the orient is "left"
	 * @since 7.0.0
	 */
	public boolean isLeft() {
		String orient = getOrient();
		return "vertical".equals(orient) || "left".equals(orient);
	}

	/**
	 * Returns whether it is the right orientation.
	 *
	 * @return true if the orient is "right"
	 * @since 7.0.0
	 */
	public boolean isRight() {
		return "right".equals(getOrient());
	}

	public String getZclass() {
		return _zclass == null ? "z-tabbox" : _zclass;
	}

	//ZK-3678: Provide a switch to enable/disable iscroll
	boolean isNativeScrollbar() {
		return Utils.testAttribute(this, "org.zkoss.zul.nativebar", true, true);
	}
	/**
	 * Checks the new child.
	 * @throws UiException if child is not a {@link Tabs}, {@link Tabpanels} or
	 * {@link Toolbar}, if the tabbox already has another child of that kind, or if child
	 * is a toolbar and the tabbox is vertical
	 */
	public void beforeChildAdded(Component child, Component refChild) {
		if (child instanceof Toolbar) {
			if (_toolbar != null && _toolbar != child)
				throw new UiException("Only one Toolbar is allowed: " + this);
			if (this.isVertical()) //ZK-4270: meaningful message to the developer indicating incorrect usage
				throw new UiException("Toolbar is allowed only when the tabbox is horizontal." + this);
		} else if (child instanceof Tabs) {
			if (_tabs != null && _tabs != child)
				throw new UiException("Only one tabs is allowed: " + this);
		} else if (child instanceof Tabpanels) {
			if (_tabpanels != null && _tabpanels != child)
				throw new UiException("Only one tabpanels is allowed: " + this);
		} else {
			throw new UiException("Unsupported child for tabbox: " + child);
		}
		super.beforeChildAdded(child, refChild);
	}

	public boolean insertBefore(Component child, Component refChild) {
		if (child instanceof Tabs) {
			if (super.insertBefore(child, refChild)) {
				_tabs = (Tabs) child;
				for (Iterator<Component> it = _tabs.getChildren().iterator(); it.hasNext();) {
					final Tab tab = (Tab) it.next();
					if (tab.isSelected()) {
						_seltab = tab;
						break;
					}
				}

				addTabsListeners();
				return true;
			}
		} else if (child instanceof Tabpanels) {
			if (super.insertBefore(child, refChild)) {
				_tabpanels = (Tabpanels) child;
				return true;
			}
		} else if (child instanceof Toolbar) {
			if (super.insertBefore(child, refChild)) {
				_toolbar = (Toolbar) child;
				return true;
			}
		} else {
			return super.insertBefore(child, refChild);
			//impossible but make it more extensible
		}
		return false;
	}

	public void onChildRemoved(Component child) {
		if (_tabs == child) {
			removeTabsListeners();
			_tabs = null;
			_seltab = null;
		} else if (_tabpanels == child) {
			_tabpanels = null;
		} else if (_toolbar == child) {
			_toolbar = null;
		}
		super.onChildRemoved(child);
	}

	private void removeTabsListeners() {
		if (_tabs != null) {
			for (Iterator<Component> it = _tabs.getChildren().iterator(); it.hasNext();) {
				final Tab tab = (Tab) it.next();
				tab.removeEventListener(Events.ON_SELECT, _listener);
			}
		}
	}

	private void addTabsListeners() {
		if (_tabs != null) {
			for (Iterator<Component> it = _tabs.getChildren().iterator(); it.hasNext();) {
				final Tab tab = (Tab) it.next();
				tab.addEventListener(Events.ON_SELECT, _listener);
			}
		}
	}

	/**
	 * Clears the selected tab at the server only, without updating the client.
	 */
	protected void clearSelectedTab() {
		_seltab = null;
	}

	public Object clone() {
		final Tabbox clone = (Tabbox) super.clone();

		clone.removeTabsListeners();
		clone.init();

		int cnt = 0;
		if (clone._tabs != null)
			++cnt;
		if (clone._toolbar != null)
			++cnt;
		if (clone._tabpanels != null)
			++cnt;
		if (cnt > 0)
			clone.afterUnmarshal(cnt);

		return clone;
	}

	private void afterUnmarshal(int cnt) {
		for (Iterator<Component> it = getChildren().iterator(); it.hasNext();) {
			final Object child = it.next();
			if (child instanceof Tabs) {
				_tabs = (Tabs) child;
				for (Iterator<Component> e = _tabs.getChildren().iterator(); e.hasNext();) {
					final Tab tab = (Tab) e.next();
					if (tab.isSelected()) {
						_seltab = tab;
						break;
					}
				}
				if (--cnt == 0)
					break;
			} else if (child instanceof Toolbar) {
				_toolbar = (Toolbar) child;
				if (--cnt == 0)
					break;
			} else if (child instanceof Tabpanels) {
				_tabpanels = (Tabpanels) child;
				if (--cnt == 0)
					break;
			}
		}

		addTabsListeners();
	}

	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		willSerialize(_model);
		Serializables.smartWrite(s, _model);
		willSerialize(_renderer);
		Serializables.smartWrite(s, _renderer);
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		_model = (ListModel) s.readObject();
		didDeserialize(_model);
		_renderer = (TabboxRenderer) s.readObject();
		didDeserialize(_renderer);

		init();
		afterUnmarshal(-1);

		if (_model != null) {
			initDataListener();
		}
	}

	private class Listener implements EventListener<Event>, Deferrable {
		public void onEvent(Event event) {
			Events.sendEvent(Tabbox.this, event);
		}

		public boolean isDeferrable() {
			return !Events.isListened(Tabbox.this, Events.ON_SELECT, true);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (_panelSpacing != null)
			render(renderer, "panelSpacing", _panelSpacing);
		if (!isTop())
			render(renderer, "orient", _orient);
		if (!_tabscroll)
			renderer.render("tabscroll", _tabscroll);
		if (_maximalHeight) {
			renderer.render("z$rod", false);
			renderer.render("maximalHeight", _maximalHeight);
		}
		//ZK-3678: Provide a switch to enable/disable iscroll
		if (!isNativeScrollbar())
			renderer.render("_nativebar", false);
	}

	public void onPageAttached(Page newpage, Page oldpage) {
		super.onPageAttached(newpage, oldpage);
		if (_model != null) {
			postOnInitRender();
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
