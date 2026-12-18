/* Grid.java

	Purpose:

	Description:

	History:
		Tue Oct 25 15:40:35     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import static org.zkoss.lang.Generics.cast;

import java.lang.reflect.Method;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.io.Serializables;
import org.zkoss.lang.Classes;
import org.zkoss.lang.Exceptions;
import org.zkoss.lang.Library;
import org.zkoss.lang.Objects;
import org.zkoss.lang.Strings;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.au.out.AuInvoke;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.CloneableEventListener;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SerializableEventListener;
import org.zkoss.zk.ui.ext.render.Cropper;
import org.zkoss.zk.ui.ext.render.StubonlyControl;
import org.zkoss.zk.ui.sys.IntegerPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.util.ComponentCloneListener;
import org.zkoss.zul.event.DataLoadingEvent;
import org.zkoss.zul.event.GroupsDataEvent;
import org.zkoss.zul.event.GroupsDataListener;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.event.ListDataListener;
import org.zkoss.zul.event.PageSizeEvent;
import org.zkoss.zul.event.PagingEvent;
import org.zkoss.zul.event.PagingListener;
import org.zkoss.zul.event.RenderEvent;
import org.zkoss.zul.event.ZulEvents;
import org.zkoss.zul.ext.Pageable;
import org.zkoss.zul.ext.Paginal;
import org.zkoss.zul.ext.Sortable;
import org.zkoss.zul.impl.DataLoader;
import org.zkoss.zul.impl.GridDataLoader;
import org.zkoss.zul.impl.GroupsListModel;
import org.zkoss.zul.impl.MeshElement;
import org.zkoss.zul.impl.Padding;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * A grid shows data, or any components, in rows and columns.
 * It is made of an optional {@link Columns} header, a {@link Rows} body
 * and an optional {@link Foot}; each child of a {@link Row} fills the next cell.
 *
 * <p>Allowed children: at most one {@link Columns}, one {@link Rows},
 * one {@link Foot} and one {@link Frozen}, and any number of {@link Auxhead}.
 * In the "paging" mold the grid also owns the {@link Paging} child it creates
 * (see {@link #getPagingChild}).
 *
 * <p>Example:
 * <pre>{@code
 * <grid>
 *   <columns sizable="true">
 *     <column label="Type" sort="auto"/>
 *     <column label="Content"/>
 *   </columns>
 *   <rows>
 *     <row>
 *       <label value="File:"/>
 *       <textbox width="98%"/>
 *     </row>
 *   </rows>
 * </grid>
 * }</pre>
 *
 * <h2>Model and renderer</h2>
 *
 * <p>Instead of creating {@link Row} components yourself, you can assign
 * a data model, a {@link ListModel} or a {@link GroupsModel}, with
 * {@link #setModel(ListModel)} or {@link #setModel(GroupsModel)}.
 * The grid then creates one row per element, reading the data with
 * {@link ListModel#getElementAt} when needed, and renders each row
 * with a {@code <template name="model">} or a {@link RowRenderer}
 * ({@link #setRowRenderer}). Without either, the default renderer adds
 * one label holding the element's {@code toString()} to each row.
 *
 * <p>Example with MVVM (the template variable is {@code each} unless
 * {@code var} names it):
 * <pre>{@code
 * <grid model="@bind(vm.items)">
 *   <columns>
 *     <column label="index"/>
 *     <column label="name"/>
 *   </columns>
 *   <template name="model" var="item" status="s">
 *     <row>
 *       <label value="@bind(s.index)"/>
 *       <label value="@bind(item.name)"/>
 *     </row>
 *   </template>
 * </grid>
 * }</pre>
 *
 * <p>The same with a renderer in Java:
 * <pre>{@code
 * RowRenderer<String> renderer = (row, data, index) -> row.appendChild(new Label(data));
 * grid.setRowRenderer(renderer);
 * grid.setModel(new ListModelList<>(List.of("A", "B", "C")));
 * }</pre>
 *
 * <h2>Scrolling and paging</h2>
 *
 * <p>Long content is either scrolled or split into pages.
 * In the "default" mold, the grid scrolls when its height is limited, by
 * {@link #setHeight}, {@link #setVflex(String)} or {@link #setVisibleRows}.
 * In the "paging" mold, the grid shows one page at a time;
 * {@link #setPageSize} sets the number of rows per page.
 *
 * <p>In the "paging" mold, the grid creates a {@link Paging} child, unless
 * you assign an external paging controller with {@link #setPaginal}.
 * An external controller can be placed anywhere on the page,
 * and can control several grids at once.
 *
 * <p>Default {@link #getZclass}: "z-grid" (since 3.5.0).
 *
 * <p>To show a grid without striping, set {@link #setOddRowSclass} to a style
 * class that does not exist.
 *
 * <p>Events: onAfterRender is sent when the model's data has been rendered (since 5.0.4).
 *
 * <h2>Clustering and Serialization</h2>
 *
 * <p>In a clustering environment, make the {@link RowRenderer}
 * ({@link #setRowRenderer}) and the {@link ListModel} ({@link #setModel})
 * serializable, or assign them again when {@link #sessionDidActivate} is called.
 *
 * <h2>Render on Demand (ROD)</h2>
 *
 * <p>Available in ZK EE only (since 5.0.0).
 *
 * <p>For a large amount of data, turn on ROD: the grid then loads only the
 * needed chunk of data from the {@link ListModel}, creates only the needed
 * {@link Row} components, and renders only the needed DOM elements in the
 * browser. This saves memory and processing time on both the server and the
 * browser. Without a {@link ListModel}, ROD still renders only a chunk of DOM
 * elements in the browser. ROD works only if the grid has a limited view port:
 * it is in the "paging" mold, or its height is limited by {@link #setHeight(String)}
 * or {@link #setVflex(String)}.
 *
 * <p>To turn on ROD for all grids in the application, set the library property
 * {@code org.zkoss.zul.grid.rod} to {@code true} in {@code WEB-INF/zk.xml}
 * (default: false):
 * <pre>{@code
 * <library-property>
 *   <name>org.zkoss.zul.grid.rod</name>
 *   <value>true</value>
 * </library-property>
 * }</pre>
 *
 * <p>To turn it on for one grid, set the custom attribute of the same name:
 * <pre>{@code
 * <grid>
 *   <custom-attributes org.zkoss.zul.grid.rod="true"/>
 * </grid>
 * }</pre>
 *
 * <p>The custom attribute takes priority over the library property, so you can
 * turn ROD on in general and off for some grids, or the other way round.
 *
 * <p>With ROD and a {@link ListModel}, {@link Rows} holds only the rows of the
 * current view port, so the index of a child row is not the index of its element
 * in the model. For example, the following throws {@link IndexOutOfBoundsException}
 * if {@link Rows} holds 100 rows or fewer, and otherwise returns the row of model
 * element 100 only if the view port starts at the first element:
 * <pre>{@code
 * Row rowAt100 = (Row) getRows().getChildren().get(100);
 * }</pre>
 * <p>Do not keep references to rows either, because they may be removed later.
 * Reach the data through the model ({@link ListModel#getElementAt}) rather than
 * through the rows.
 *
 * <h2>Custom Attributes</h2>
 *
 * <p>Each attribute below can also be set on an ancestor component; the grid inherits it.
 * <dl>
 * <dt>org.zkoss.zul.grid.rod</dt>
 * <dd>Whether to enable ROD (render on demand).</dd>
 * <dt>org.zkoss.zul.grid.autoSort (since 5.0.7)</dt>
 * <dd>Whether to sort the model again when:
 * <ol>
 * <li>{@link #setModel} is called and {@link Column#setSortDirection} is set,</li>
 * <li>{@link Column#setSortDirection} is called, or</li>
 * <li>the model sends a {@link ListDataEvent} and {@link Column#setSortDirection} is set.</li>
 * </ol>
 * To skip the sorting when a {@link ListDataEvent} arrives, specify {@code "ignore.change"}.</dd>
 * <dt>org.zkoss.zul.grid.preloadSize (since 5.0.8)</dt>
 * <dd>The number of rows to preload when the client requests rows to render.
 * It is used only with a model ({@link #setModel(ListModel)}) and not in the
 * "paging" mold ({@link #getPagingChild}).</dd>
 * <dt>org.zkoss.zul.grid.initRodSize (since 5.0.8)</dt>
 * <dd>The number of rows rendered when the grid is rendered the first time.
 * It is used only with a model ({@link #setModel(ListModel)}) and not in the
 * "paging" mold ({@link #getPagingChild}).</dd>
 * </dl>
 *
 * @author tomyeh
 * @see ListModel
 * @see RowRenderer
 * @see RowRendererExt
 */
public class Grid extends MeshElement {
	private static final Logger log = LoggerFactory.getLogger(Grid.class);
	private static final long serialVersionUID = 20091111L;

	private static final String ATTR_ON_INIT_RENDER_POSTED = "org.zkoss.zul.Grid.onInitLaterPosted";
	private static final String ATTR_ON_PAGING_INIT_RENDERER_POSTED = "org.zkoss.zul.Grid.onPagingInitLaterPosted";

	private static final int INIT_LIMIT = 50;

	private transient DataLoader _dataLoader;
	private transient Rows _rows;
	private transient Columns _cols;
	private transient Foot _foot;
	private transient Frozen _frozen;
	private transient Collection<Component> _heads;
	private transient ListModel<?> _model;
	private transient RowRenderer<?> _renderer;
	private transient ListDataListener _dataListener;
	private transient GroupsDataListener _groupsDataListener;
	/** The paging controller, used only if mold = "paging". */
	private transient Paginal _pgi;
	/** The paging controller, used only if mold = "paging" and user
	 * doesn't assign a controller via {@link #setPaginal}.
	 * If exists, it is the last child.
	 */
	private transient Paging _paging;
	private EventListener<Event> _pgListener, _pgImpListener, _modelInitListener;
	private String _scOddRow = null;
	private int _preloadsz = 50;
	private String _innerWidth = "100%";
	private int _currentTop = 0; //since 5.0.0 scroll position
	private int _currentLeft = 0;
	private int _topPad; //since 5.0.0 top padding
	private boolean _renderAll; //since 5.0.0

	private transient boolean _rod;
	private String _emptyMessage;
	private int _visibleRows; //since 8.5.0

	/** Responsive policy: null (unset), "stacking", "none". @since 11.0.0 */
	private String _responsive;
	/** Responsive columns token string, e.g. "sm-1 md-2 lg-none". Null means unset
	 * (client falls back to default "sm-1 md-none"). Server stores the raw string;
	 * parsing and cascade resolution happen on the client. @since 11.0.0 */
	private String _responsiveColumns;

	static {
		addClientEvent(Grid.class, Events.ON_RENDER, CE_DUPLICATE_IGNORE | CE_IMPORTANT | CE_NON_DEFERRABLE);
		addClientEvent(Grid.class, Events.ON_INNER_WIDTH, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
		addClientEvent(Grid.class, Events.ON_SCROLL_POS, CE_DUPLICATE_IGNORE | CE_IMPORTANT); //since 5.0.0
		addClientEvent(Grid.class, Events.ON_TOP_PAD, CE_DUPLICATE_IGNORE); //since 5.0.0
		addClientEvent(Grid.class, Events.ON_DATA_LOADING, CE_DUPLICATE_IGNORE | CE_IMPORTANT | CE_NON_DEFERRABLE); //since 5.0.0
		addClientEvent(Grid.class, ZulEvents.ON_PAGE_SIZE, CE_DUPLICATE_IGNORE | CE_IMPORTANT | CE_NON_DEFERRABLE); //since 5.0.2
		addClientEvent(Grid.class, ZulEvents.ON_RESPONSIVE_MODE_CHANGE, CE_DUPLICATE_IGNORE); //since 11.0.0
	}

	/** Creates an empty grid. */
	public Grid() {
		init();
	}

	private void init() {
		_heads = new AbstractCollection<Component>() {
			public int size() {
				int sz = getChildren().size();
				if (_rows != null)
					--sz;
				if (_foot != null)
					--sz;
				if (_paging != null)
					--sz;
				if (_frozen != null)
					--sz;
				return sz;
			}

			public Iterator<Component> iterator() {
				return new Iter();
			}
		};
	}

	public void onPageAttached(Page newpage, Page oldpage) {
		super.onPageAttached(newpage, oldpage);
		if (oldpage == null) {
			Executions.getCurrent().setAttribute("zkoss.Grid.deferInitModel_" + getUuid(), Boolean.TRUE);
			//prepare a right moment to init Grid(must be as early as possible)
			this.addEventListener("onInitModel", _modelInitListener = new ModelInitListener());
			Events.postEvent(20000, new Event("onInitModel", this)); //first event to be called
		}
		GroupsModel groupsModel = getGroupsModel();
		if (_model != null || groupsModel != null) {
			getDataLoader().syncModel(-1, -1);
			postOnInitRender();
		}
		if (_model != null && _dataListener != null) {
			_model.removeListDataListener(_dataListener);
			_model.addListDataListener(_dataListener);
		}
		if (_model instanceof PageableModel && _pgListener != null) {
			((PageableModel) _model).removePagingEventListener((PagingListener) _pgListener);
			((PageableModel) _model).addPagingEventListener((PagingListener) _pgListener);
		}
		if (groupsModel != null && _groupsDataListener != null) {
			groupsModel.removeGroupsDataListener(_groupsDataListener);
			groupsModel.addGroupsDataListener(_groupsDataListener);
		}
	}

	public void onPageDetached(Page page) {
		super.onPageDetached(page);
		if (_model != null && _dataListener != null)
			_model.removeListDataListener(_dataListener);
		if (_model instanceof PageableModel && _pgListener != null)
			((PageableModel) _model).removePagingEventListener((PagingListener) _pgListener);
		GroupsModel groupsModel = getGroupsModel();
		if (groupsModel != null && _groupsDataListener != null)
			groupsModel.removeGroupsDataListener(_groupsDataListener);
	}

	private void resetDataLoader() {
		resetDataLoader(true);
	}

	private void resetDataLoader(boolean shallReset) {
		if (_dataLoader != null) {
			if (shallReset) {
				_dataLoader.reset();
				smartUpdate("_lastoffset", 0); //reset for bug 3357641
			}
			_dataLoader = null;
		}

		if (shallReset) {
			// Bug ZK-373
			smartUpdate("resetDataLoader", true);
			_currentTop = 0;
			_currentLeft = 0;
			_topPad = 0;
		}
	}

	private class ModelInitListener implements SerializableEventListener<Event>, CloneableEventListener<Event> {
		public void onEvent(Event event) throws Exception {
			if (_modelInitListener != null) {
				Grid.this.removeEventListener("onInitModel", _modelInitListener);
				_modelInitListener = null;
			}
			//initialize data loader
			//Tricky! might has been initialized when apply properties
			if (_dataLoader != null) {
				final boolean rod = evalRod();
				if (_rod != rod || getRows() == null || getRows().getChildren().isEmpty()) {
					if (_model != null) { //so has to recreate rows and items
						if (getRows() != null)
							getRows().getChildren().clear();
						resetDataLoader(); //enforce recreate dataloader, must after getRows().getChildren().clear()
						initModel();
					} else {
						resetDataLoader();

						// Bug ZK-1895
						//The attribute shall be removed, otherwise DataLoader will not syncModel when setModel
						Executions.getCurrent().removeAttribute("zkoss.Grid.deferInitModel_" + getUuid());
					}
				}
			} else if (_model != null) { //rows not created yet
				initModel();
			} else {
				//bug# 3039282: NullPointerException when assign a model to Grid at onCreate
				//The attribute shall be removed, otherwise DataLoader will not syncModel when setModel
				Executions.getCurrent().removeAttribute("zkoss.Grid.deferInitModel_" + getUuid());
			}
			final DataLoader loader = getDataLoader();

			Paginal pgi = getPaginal();
			if (pgi != null)
				pgi.setTotalSize(loader.getTotalSize());
		}

		private void initModel() {
			Executions.getCurrent().removeAttribute("zkoss.Grid.deferInitModel_" + getUuid());
			setModel(_model);
		}

		public Object willClone(Component comp) {
			return null; // skip to clone
		}
	}

	/**
	 * Returns whether the grid grows and shrinks vertically to fit its given space,
	 * the so-called vertical flexibility.
	 * It is true if {@link #getVflex} is "true", "min" or a positive number.
	 *
	 * <p>Default: false.
	 * @return true if the grid is vertically flexible
	 * @since 3.5.0
	 */
	public boolean isVflex() {
		final String vflex = getVflex();
		if ("true".equals(vflex) || "min".equals(vflex)) {
			return true;
		}
		if (Strings.isBlank(vflex) || "false".equals(vflex)) {
			return false;
		}
		return Integer.parseInt(vflex) > 0;
	}

	/**
	 * Sets whether the grid grows and shrinks vertically to fit its given space,
	 * the so-called vertical flexibility. It is the same as calling
	 * {@link #setVflex(String)} with "true" or "false".
	 * @param vflex whether to fit the given space vertically
	 * @see #isVflex
	 * @since 3.5.0
	 */
	public void setVflex(boolean vflex) {
		if (isVflex() != vflex) {
			setVflex(String.valueOf(vflex));
		}
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>The vertical flex cannot be combined with {@link #setVisibleRows}.
	 * @throws UiException if {@link #getVisibleRows} is not 0
	 */
	@Override
	public void setVflex(String flex) { //ZK-4296: Error indicating incorrect usage when using both vflex and rows
		if (_visibleRows != 0)
			throw new UiException("Not allowed to set vflex and visibleRows at the same time");

		super.setVflex(flex);
	}

	/**
	 * Returns the {@link Rows} child, or null if there is none.
	 * The grid creates one if a model is assigned and it has no rows yet.
	 * @return the rows, or null if there is none
	 */
	public Rows getRows() {
		return _rows;
	}

	/**
	 * Returns the {@link Columns} child, or null if there is none.
	 * @return the columns, or null if there is none
	 */
	public Columns getColumns() {
		return _cols;
	}

	/**
	 * Returns the {@link Foot} child, or null if there is none.
	 * @return the foot, or null if there is none
	 */
	public Foot getFoot() {
		return _foot;
	}

	/**
	 * Returns the {@link Frozen} child, or null if there is none.
	 * @return the frozen child, or null if there is none
	 * @since 5.0.0
	 */
	public Frozen getFrozen() {
		return _frozen;
	}

	/**
	 * Returns a live, read-only collection of the heads: {@link #getColumns}
	 * and the auxiliary heads ({@link Auxhead}), in the order they appear (never null).
	 * @return the heads (never null)
	 * @since 3.0.0
	 */
	public Collection<Component> getHeads() {
		return _heads;
	}

	/**
	 * Returns the child component at the given row and column of {@link #getRows},
	 * or null if there is no such cell.
	 * @param row the index of the row, starting at 0
	 * @param col the index of the child in that row, starting at 0
	 * @return the component, or null if the grid has no rows, {@code row} is not less
	 * than the number of rows, or {@code col} is not less than the number of children
	 * in that row
	 * @throws IndexOutOfBoundsException if {@code row} or {@code col} is negative
	 */
	public Component getCell(int row, int col) {
		final Rows rows = getRows();
		if (rows == null)
			return null;

		List children = rows.getChildren();
		if (children.size() <= row)
			return null;

		children = ((Row) children.get(row)).getChildren();
		return children.size() <= col ? null : (Component) children.get(col);
	}

	/**
	 * Returns the number of rows the grid shows at a time; the grid body is sized
	 * to fit that many rows, and the rest are reached by scrolling.
	 * 0 means no limit.
	 *
	 * <p>Default: 0.
	 * @return the number of rows shown at a time, or 0 for no limit
	 * @since 8.5.0
	 */
	public int getVisibleRows() {
		return _visibleRows;
	}

	/**
	 * Sets the number of rows the grid shows at a time.
	 * It cannot be combined with {@link #setHeight} or {@link #setVflex(String)}.
	 * @param visibleRows the number of rows, or 0 for no limit
	 * @throws WrongValueException if {@code visibleRows} is negative
	 * @throws UiException if the height or the vflex is already set
	 * @see #getVisibleRows
	 * @since 8.5.0
	 */
	public void setVisibleRows(int visibleRows) throws WrongValueException {
		checkBeforeSetRows();

		if (visibleRows < 0)
			throw new WrongValueException("Illegal rows: " + visibleRows);

		if (_visibleRows != visibleRows) {
			_visibleRows = visibleRows;
			smartUpdate("visibleRows", _visibleRows);
		}
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>The height cannot be combined with {@link #setVisibleRows}.
	 * @throws UiException if {@link #getVisibleRows} is not 0
	 */
	@Override
	public void setHeight(String height) {
		if (_visibleRows != 0)
			throw new UiException("Not allowed to set height and visibleRows at the same time");

		super.setHeight(height);
	}

	/**
	 * Returns the paging controller, or null if there is none.
	 * The paging controller is used only if {@link #getMold} is "paging".
	 *
	 * <p>In the "paging" mold it is never null: it is either the controller assigned
	 * with {@link #setPaginal}, or the {@link Paging} child the grid creates
	 * ({@link #getPagingChild}). The grid then shows one page at a time,
	 * instead of scrolling.
	 * @return the paging controller, or null if there is none
	 */
	public Paginal getPaginal() {
		return _pgi;
	}

	/**
	 * Sets an external paging controller, such as a {@link Paging} placed elsewhere
	 * on the page. The paging controller is used only if {@link #getMold} is "paging";
	 * one assigned in another mold is used once the mold becomes "paging".
	 * Several grids can share the same controller.
	 * @param pgi the paging controller. If null and {@link #getMold} is "paging",
	 * the grid creates a {@link Paging} child instead (see {@link #getPagingChild}).
	 * @see #getPaginal
	 */
	public void setPaginal(Paginal pgi) {
		if (!Objects.equals(pgi, _pgi)) {
			final Paginal old = _pgi;
			_pgi = pgi; //assign before detach paging, since removeChild assumes it

			if (inPagingMold()) {
				if (old != null)
					removePagingListener(old);
				if (_pgi == null) {
					if (_paging != null) {
						_pgi = _paging;
					} else
						newInternalPaging();
				} else {
					if (_pgi != _paging) {
						if (_paging != null)
							_paging.detach();
						_pgi.setTotalSize(_rows != null ? getDataLoader().getTotalSize() : 0);
						addPagingListener(_pgi);
						if (_pgi instanceof Component)
							smartUpdate("paginal", _pgi);
					}
				}
				// Bug ZK-1696: model also preserves paging information
				if (_model instanceof Pageable) {
					Pageable m = (Pageable) _model;
					m.setActivePage(_pgi.getActivePage());
					m.setPageSize(_pgi.getPageSize());
				}
			}
		}
	}

	private void newInternalPaging() {
		final Paging paging = new InternalPaging();
		paging.setDetailed(true);
		paging.applyProperties();
		//min page size is 1
		if (_model instanceof Pageable && ((Pageable) _model).getPageSize() > 0) {
			paging.setPageSize(((Pageable) _model).getPageSize());
		}
		paging.setTotalSize(_rows != null ? getDataLoader().getTotalSize() : 0);
		//min page index is 0
		if (_model instanceof Pageable && ((Pageable) _model).getActivePage() >= 0) {
			paging.setActivePage(((Pageable) _model).getActivePage());
		}
		paging.setParent(this);

		if (_pgi != null)
			addPagingListener(_pgi);
	}

	private class PGListener implements PagingListener {
		public void onEvent(Event event) {
			if (event instanceof PagingEvent) {
				PagingEvent pe = (PagingEvent) event;
				int pgsz = pe.getPageable().getPageSize();
				int actpg = pe.getActivePage();
				if (PageableModel.INTERNAL_EVENT.equals(pe.getName())) {
					if (pgsz > 0) //min page size is 1
						_pgi.setPageSize(pgsz);
					if (actpg >= 0) //min page index is 0
						_pgi.setActivePage(actpg);
				} else if (_model instanceof Pageable) {
					//Bug ZK-1696: model also preserves paging information
					((Pageable) _model).setActivePage(actpg);
				}
				Events.postEvent(new PagingEvent(event.getName(), Grid.this, pe.getPageable(), actpg));
			}
		}

		public Object willClone(Component comp) {
			return null; // skip to clone
		}
	}

	private class PGImpListener implements PagingListener {
		public void onEvent(Event event) {
			if (_rows != null && _model != null && inPagingMold()) {
				//theoretically, _rows shall not be null if _model is not null when
				//this method is called. But, just in case -- if sent manually
				final Paginal pgi = getPaginal();
				int pgsz = pgi.getPageSize();
				int ofs = pgi.getActivePage() * pgsz;
				if (event instanceof PagingEvent) {
					// Bug ZK-1696: PagingEvent have the newest paging information
					pgsz = ((PagingEvent) event).getPageable().getPageSize();
					ofs = ((PagingEvent) event).getActivePage() * pgsz;
				}
				if (_model instanceof Pageable) {
					((Pageable) _model).setPageSize(pgsz);
					((Pageable) _model).setActivePage(pgi.getActivePage());
				}
				if (_rod) {
					getDataLoader().syncModel(ofs, pgsz);
				}
				postOnPagingInitRender();
			}

			if (getModel() != null || getPagingPosition().equals("both"))
				invalidate(); // just in case.
			else if (_rows != null) {
				_rows.invalidate();

				// Bug 3218078
				if (_frozen != null)
					_frozen.invalidate();
			}
		}

		public Object willClone(Component comp) {
			return null; // skip to clone
		}
	}

	private void addPagingListener(Paginal pgi) {
		if (_pgListener == null)
			_pgListener = new PGListener();
		pgi.addEventListener(ZulEvents.ON_PAGING, _pgListener);
		if (_model instanceof PageableModel) {
			((PageableModel) _model).addPagingEventListener((PagingListener) _pgListener);
		}

		if (_pgImpListener == null)
			_pgImpListener = new PGImpListener();
		pgi.addEventListener("onPagingImpl", _pgImpListener);
	}

	private void removePagingListener(Paginal pgi) {
		if (_model instanceof PageableModel) {
			((PageableModel) _model).removePagingEventListener((PagingListener) _pgListener);
		}
		pgi.removeEventListener(ZulEvents.ON_PAGING, _pgListener);
		pgi.removeEventListener("onPagingImpl", _pgImpListener);
	}

	/**
	 * Returns the {@link Paging} child that the grid creates in the "paging" mold,
	 * or null if the mold is not "paging" or an external controller is assigned
	 * with {@link #setPaginal}.
	 * @return the paging child, or null if there is none
	 * @since 3.0.7
	 */
	public Paging getPagingChild() {
		return _paging;
	}

	protected Paginal pgi() {
		if (_pgi == null)
			throw new IllegalStateException("Available only the paging mold");
		return _pgi;
	}

	boolean inPagingMold() {
		return "paging".equals(getMold());
	}

	/**
	 * Returns the model associated with this grid, or null if there is none.
	 *
	 * <p>If {@link #setModel(GroupsModel)} was called with a groups model,
	 * it returns a {@link ListModel} that wraps it.
	 * @param <T> the type of the elements of the model
	 * @return the model, or null if there is none
	 * @see #setModel(ListModel)
	 * @see #setModel(GroupsModel)
	 */
	@SuppressWarnings("unchecked")
	public <T> ListModel<T> getModel() {
		return (ListModel) _model;
	}

	/**
	 * Returns the list model associated with this grid, or null if the grid is
	 * associated with a {@link GroupsModel} or has no model.
	 * @param <T> the type of the elements of the model
	 * @return the list model, or null if there is none
	 * @see #setModel(ListModel)
	 * @since 3.5.0
	 */
	@SuppressWarnings("unchecked")
	public <T> ListModel<T> getListModel() {
		return _model instanceof GroupsListModel ? null : (ListModel) _model;
	}

	/**
	 * Returns the groups model associated with this grid, or null if the grid is
	 * associated with a {@link ListModel} or has no model.
	 * @param <D> the type of each item of data
	 * @param <G> the type of a group header
	 * @param <F> the type of a group footer
	 * @return the groups model, or null if there is none
	 * @since 3.5.0
	 * @see #setModel(GroupsModel)
	 */
	@SuppressWarnings("unchecked")
	public <D, G, F> GroupsModel<D, G, F> getGroupsModel() {
		return _model instanceof GroupsListModel ? ((GroupsListModel) _model).getGroupsModel() : null;
	}

	/**
	 * Sets the list model associated with this grid.
	 * Assigning a non-null model, even the same one again, always re-renders the rows.
	 * The grid creates its {@link Rows} child if it has none.
	 * @param model the list model to associate, or null to remove the current model
	 * (the rows are then removed).
	 * @exception UiException if it failed to initialize with the model
	 * @see #getListModel
	 * @see #setModel(GroupsModel)
	 */
	public void setModel(ListModel<?> model) {
		//ZK-3514: speed up
		if (_model != null && _model != model) {
			int threshold = Utils.getIntAttribute(this, "org.zkoss.zul.invalidateThreshold", 10, true);
			int diff = Math.abs((model != null ? model.getSize() : 0) - _model.getSize());
			if (diff > threshold)
				invalidate();
		}
		if (model != null) {
			if (_model != model) {
				if (_model != null) {
					_model.removeListDataListener(_dataListener);
					if (_model instanceof PageableModel && _pgListener != null)
						((PageableModel) _model).removePagingEventListener((PagingListener) _pgListener);
					GroupsModel groupsModel = getGroupsModel();
					if (groupsModel != null) {
						((GroupsListModel) _model).cleanInternalListener();
						groupsModel.removeGroupsDataListener(_groupsDataListener);
					}
					/* Bug ZK-1512: should clear row anyway
					if (_model instanceof GroupsListModel)
						_rows.getChildren().clear();*/

					resetDataLoader(); // Bug 3357641

					if (!isAutosort()) {
						Columns cols = getColumns();
						if (cols != null) {
							for (Component column : cols.getChildren()) {
								((Column) column).setSortDirection("natural");
							}
						}
					}
				}
				if (_rows != null)
					_rows.getChildren().clear(); //Bug 1807414, ZK-1512

				smartUpdate("model", model instanceof GroupsListModel || model instanceof GroupsModel ? "group" : true);

				_model = model;
				initDataListener();
				setAttribute(Attributes.BEFORE_MODEL_ITEMS_RENDERED, Boolean.TRUE);
				//ZK-3173: move the block here to avoid modifying pgi "again" before PagingEvent is handled
				if (inPagingMold()) {
					if (_model instanceof PageableModel)
						((PageableModel) _model).addPagingEventListener((PagingListener) _pgListener);
					//B30-2129667, B36-2782751, (ROD) exception when zul applyProperties
					//must update paginal totalSize or exception in setActivePage
					final Paginal pgi = getPaginal();
					Pageable m = _model instanceof Pageable ? (Pageable) _model : null;
					//if pageable model contain non-default values, sync from model to pgi
					//otherwise, sync from pgi to model
					if (m != null) {
						if (m.getPageSize() > 0) { //min page size is 1
							pgi.setPageSize(m.getPageSize());
						} else {
							m.setPageSize(pgi.getPageSize());
						}
					}
					pgi.setTotalSize(getDataLoader().getTotalSize());
					if (m != null) {
						if (m.getActivePage() >= 0) { //min page index is 0
							pgi.setActivePage(m.getActivePage());
						} else {
							m.setActivePage(pgi.getActivePage());
						}
					}
				}
			}


			final Execution exec = Executions.getCurrent();
			final boolean defer = exec == null ? false
					: exec.getAttribute("zkoss.Grid.deferInitModel_" + getUuid()) != null;
			final boolean rod = evalRod();
			//Always syncModel because it is easier for user to enforce reload
			if (!defer || !rod) { //if attached and rod, defer the model sync
				getDataLoader().syncModel(-1, -1); //create rows if necessary
				removeAttribute(Attributes.BEFORE_MODEL_ITEMS_RENDERED);
			}
			if (!doSort(this))
				postOnInitRender();
			//Since user might setModel and setRender separately or repeatedly,
			//we don't handle it right now until the event processing phase
			//such that we won't render the same set of data twice
			//For better performance, we shall load the first few row now
			//(to save a round trip)
		} else if (_model != null) {
			_model.removeListDataListener(_dataListener);
			if (_model instanceof PageableModel && _pgListener != null)
				((PageableModel) _model).removePagingEventListener((PagingListener) _pgListener);
			GroupsModel g = getGroupsModel();
			if (g != null)
				g.removeGroupsDataListener(_groupsDataListener);
			_model = null;
			if (_rows != null)
				_rows.getChildren().clear();
			smartUpdate("model", false);
			getDataLoader().updateModelInfo();
		}
	}

	/**
	 * Sets the groups model associated with this grid; it represents data
	 * divided into groups, rendered as {@link Group}, {@link Row} and {@link Groupfoot}.
	 * Assigning a non-null model, even the same one again, always re-renders the rows.
	 * @param model the groups model to associate, or null to remove the current model.
	 * @exception UiException if it failed to initialize with the model
	 * @since 3.5.0
	 * @see #setModel(ListModel)
	 * @see #getGroupsModel()
	 */
	public void setModel(GroupsModel<?, ?, ?> model) {
		setModel((model != null ? GroupsListModel.toListModel(model) : null));
	}

	private void initDataListener() {
		if (_dataListener == null)
			_dataListener = new ListDataListener() {
				public void onChange(ListDataEvent event) {
					// ZK-1864: share listmodelist cause un-predictable reload
					if (event.getType() != ListDataEvent.SELECTION_CHANGED)
						onListDataChange(event);
				}
			};
		_model.addListDataListener(_dataListener);

		// ZK-3088: for updating group status
		GroupsModel g = getGroupsModel();
		if (g != null) {
			if (_groupsDataListener == null) {
				_groupsDataListener = new GroupsDataListener() {
					public void onChange(GroupsDataEvent event) {
						onGroupsDataChange(event);
					}
				};
			}
			g.addGroupsDataListener(_groupsDataListener);
		}
	}

	/**
	 * Sort the rows based on {@link Column#getSortDirection}.
	 * @return whether the method susseed or not
	 */
	private static boolean doSort(Grid grid) {
		Columns cols = grid.getColumns();
		if (!grid.isAutosort() || cols == null)
			return false;
		for (Iterator it = cols.getChildren().iterator(); it.hasNext();) {
			final Column hd = (Column) it.next();
			String dir = hd.getSortDirection();
			if (!"natural".equals(dir)) {
				return hd.doSort("ascending".equals(dir));
			}
		}
		return false;
	}

	/**
	 * Returns the renderer that renders each row, or null if the default renderer is used.
	 * @param <T> the type of the data rendered by the renderer
	 * @return the renderer, or null if the default renderer is used
	 * @see #setRowRenderer(RowRenderer)
	 */
	@SuppressWarnings("unchecked")
	public <T> RowRenderer<T> getRowRenderer() {
		return (RowRenderer) _renderer;
	}

	/**
	 * Sets the renderer that renders each row from {@link #getModel}.
	 *
	 * <p>If a model is already assigned, the rows rendered so far are replaced
	 * with unloaded rows, so they are rendered again with the new renderer.
	 * @param renderer the renderer, or null to use the default renderer,
	 * which renders each row with the {@code <template name="model">}
	 * (or {@code model:group} / {@code model:groupfoot} for group rows) if any,
	 * and otherwise adds one label holding the element's {@code toString()}.
	 * @exception UiException if it failed to initialize with the model
	 * @see #getRowRenderer
	 */
	public void setRowRenderer(RowRenderer<?> renderer) {
		if (_renderer != renderer) {
			_renderer = renderer;

			if (_model != null) {
				if ((renderer instanceof RowRendererExt) || (_renderer instanceof RowRendererExt)) {
					//bug# 2388345, a new renderer that might new own Row, shall clean all Row first
					getRows().getChildren().clear();
					getDataLoader().syncModel(-1, -1); //we have to recreate all
				} else if (getAttribute(ATTR_ON_INIT_RENDER_POSTED) == null) {
					getDataLoader().syncModel(-1, -1); //we have to recreate all
				} else {
					//bug# 3039282, we need to resyncModel if not in a defer mode
					final Execution exec = Executions.getCurrent();
					final boolean defer = exec == null ? false
							: exec.getAttribute("zkoss.Grid.deferInitModel_" + getUuid()) != null;
					final boolean rod = evalRod();
					if (!defer || !rod)
						getDataLoader().syncModel(-1, -1);
				}
			}
		}
	}

	/**
	 * Sets the renderer by the name of a class that implements {@link RowRenderer};
	 * an instance is created with the class's no-argument constructor.
	 * @param clsnm the class name; null is ignored
	 * @throws ClassNotFoundException if the class is not found
	 * @throws NoSuchMethodException if the class has no public no-argument constructor
	 * @throws IllegalAccessException if the class or its constructor is not accessible
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws java.lang.reflect.InvocationTargetException if the constructor throws
	 * @see #setRowRenderer(RowRenderer)
	 */
	public void setRowRenderer(String clsnm) throws ClassNotFoundException, NoSuchMethodException,
			IllegalAccessException, InstantiationException, java.lang.reflect.InvocationTargetException {
		if (clsnm != null)
			setRowRenderer((RowRenderer) Classes.newInstanceByThread(clsnm));
	}

	/**
	 * Sets the inner width of this component, that is, the width of the inner table.
	 * It is the same as the width of this component until the user resizes
	 * a column.
	 *
	 * <p>You rarely need to call it, unless you want to keep the column widths
	 * the user has changed. To do so, store the widths of all columns and the inner
	 * width ({@link #getInnerWidth}), and restore them when re-creating this component.
	 * @param innerWidth the inner width. If null, "100%" is assumed.
	 * @see #getInnerWidth
	 * @since 3.0.0
	 */
	public void setInnerWidth(String innerWidth) {
		if (innerWidth == null)
			innerWidth = "100%";
		if (!_innerWidth.equals(innerWidth)) {
			_innerWidth = innerWidth;
			smartUpdate("innerWidth", innerWidth);
		}
	}

	/**
	 * Returns the inner width of this component, that is, the width of the inner table.
	 * It is updated when the user resizes a column.
	 *
	 * <p>Default: "100%".
	 * @return the inner width, such as "100%" or "800px"
	 * @see #setInnerWidth
	 * @since 3.0.0
	 */
	public String getInnerWidth() {
		return _innerWidth;
	}

	/**
	 * Handles the internal onInitRender event, which renders the rows from the model.
	 * It is used only by the implementation; you rarely need to call it.
	 */
	public void onInitRender() {
		removeAttribute(ATTR_ON_INIT_RENDER_POSTED);
		doInitRenderer();
	}

	/**
	 * Handles the internal onPagingInitRender event, which renders the rows from
	 * the model when the active page changes.
	 * It is used only by the implementation; you rarely need to call it.
	 */
	public void onPagingInitRender() {
		removeAttribute(ATTR_ON_PAGING_INIT_RENDERER_POSTED);
		doInitRenderer();
	}

	private void doInitRenderer() {
		if (getPage() == null)
			return;
		final Renderer renderer = new Renderer();
		try {
			int pgsz, ofs;
			if (inPagingMold()) {
				pgsz = _pgi.getPageSize();
				ofs = _pgi.getActivePage() * pgsz;
			} else {
				pgsz = getDataLoader().getLimit();
				ofs = getDataLoader().getOffset();
				//we don't know # of visible rows, so a 'smart' guess
				//It is OK since client will send back request if not enough
			}
			final List<Component> rowChildren = _rows != null ? _rows.getChildren() : Collections.emptyList();
			final int cnt = rowChildren.size() + getDataLoader().getOffset();
			if (ofs >= cnt) { //not possible; just in case
				ofs = cnt - pgsz;
				if (ofs < 0)
					ofs = 0;
			}

			int j = 0;
			int index = 0; // ZK-1867: Set visible of row doesn't work correctly
			int realOfs = ofs - getDataLoader().getOffset();
			if (realOfs < 0)
				realOfs = 0;
			boolean open = true;
			for (Row row = rowChildren.size() <= realOfs ? null
					: (Row) rowChildren.get(realOfs), nxt; j < pgsz && row != null; row = nxt) {
				nxt = (Row) row.getNextSibling();

				if (row.isVisible() && (open || row instanceof Groupfoot || row instanceof Group)) {
					renderer.render(row, index + ofs);
					++j;
				}
				if (row instanceof Group)
					open = ((Group) row).isOpen();

				// B65-ZK-1867 and Z60-Grid-GroupsModelArray-Paging-noROD.zul
				index++;
			}

		} catch (Throwable ex) {
			renderer.doCatch(ex);
		} finally {
			renderer.doFinally();
		}
		Events.postEvent(ZulEvents.ON_AFTER_RENDER, this, null);
		removeAttribute(Attributes.BEFORE_MODEL_ITEMS_RENDERED);
	}

	private void postOnInitRender() {
		//20080724, Henri Chen: optimize to avoid postOnInitRender twice
		if (getAttribute(ATTR_ON_INIT_RENDER_POSTED) == null) {
			setAttribute(ATTR_ON_INIT_RENDER_POSTED, Boolean.TRUE);
			Events.postEvent("onInitRender", this, null);
		}
	}

	private void postOnPagingInitRender() {
		if (getAttribute(ATTR_ON_PAGING_INIT_RENDERER_POSTED) == null
				&& getAttribute(ATTR_ON_INIT_RENDER_POSTED) == null) { // B50-ZK-345
			setAttribute(ATTR_ON_PAGING_INIT_RENDERER_POSTED, Boolean.TRUE);
			Events.postEvent("onPagingInitRender", this, null);
		}
	}

	private void onGroupsDataChange(GroupsDataEvent event) {
		getDataLoader().doGroupsDataChange(event);
	}

	private void onListDataChange(ListDataEvent event) {
		int type = event.getType();
		// ZK-4549: should ignore before handling sorting
		if (getAttribute(Attributes.BEFORE_MODEL_ITEMS_RENDERED) != null
				&& (type == ListDataEvent.INTERVAL_ADDED || type == ListDataEvent.INTERVAL_REMOVED))
			return;
		if ((type == ListDataEvent.INTERVAL_ADDED || type == ListDataEvent.CONTENTS_CHANGED)
				&& !isIgnoreSortWhenChanged()) {
			if (doSort(this)) {
				getDataLoader().updateModelInfo();
			} else {
				getDataLoader().doListDataChange(event);
				postOnInitRender(); // to improve performance
			}
		} else {
			getDataLoader().doListDataChange(event);
			postOnInitRender(); // to improve performance

			// TODO: We have to skip the synchronization of the target component
			// when the event is fired from it, i.e. No need to sync the sorting
			// status here.
			if (type == ListDataEvent.STRUCTURE_CHANGED && _model instanceof Sortable && _cols != null) { //ZK-1704 added null check for _cols
				Sortable<Object> smodel = cast(_model);
				List<Column> cols = cast(_cols.getChildren());
				boolean found = false;
				for (Column col : cols) {
					if (found) {
						col.setSortDirection("natural");
					} else {
						Comparator<Object> cmpr = cast(col.getSortAscending());
						String dir = smodel.getSortDirection(cmpr);
						found = !"natural".equals(dir);
						if (!found) {
							cmpr = cast(col.getSortDescending());
							dir = smodel.getSortDirection(cmpr);
							found = !"natural".equals(dir);
						}
						col.setSortDirection(dir);
					}
				}
			}
		}
	}

	/** Returns the label for the cell generated by the default renderer.
	 */
	private static Label newRenderLabel(String value) {
		final Label label = new Label(value != null && value.length() > 0 ? value : " ");
		label.setPre(true); //to make sure &nbsp; is generated, and then occupies some space
		return label;
	}

	/** Used to render row if _model is specified. */
	class Renderer {
		private final RowRenderer _renderer;
		private boolean _rendered, _ctrled;

		Renderer() {
			_renderer = (RowRenderer) getDataLoader().getRealRenderer();
		}

		@SuppressWarnings("unchecked")
		void render(Row row, int index) throws Throwable {
			if (row.isLoaded())
				return;

			if (!_rendered && (_renderer instanceof RendererCtrl)) {
				((RendererCtrl) _renderer).doTry();
				_ctrled = true;
			}

			final Component cell = row.getFirstChild();
			if (!(_renderer instanceof RowRendererExt)
					|| (((RowRendererExt) _renderer).getControls() & RowRendererExt.DETACH_ON_RENDER) != 0) { //detach (default)
				cell.detach();
			}

			final boolean oldFlag = _rows.setReplacingRow(true);
			try {
				final Object value = _model.getElementAt(index);
				try {
					_renderer.render(row, value, index);
				} catch (AbstractMethodError ex) {
					final Method m = _renderer.getClass().getMethod("render",
							new Class<?>[] { Row.class, Object.class });
					m.setAccessible(true);
					m.invoke(_renderer, new Object[] { row, value });
				}
				Object v = row.getAttribute(Attributes.MODEL_RENDERAS);
				if (v != null) //a new row is created to replace the existent one
					row = (Row) v;
			} catch (Throwable ex) {
				try {
					final Label label = newRenderLabel(Exceptions.getMessage(ex));
					label.applyProperties();
					label.setParent(row);
				} catch (Throwable t) {
					log.error("", t);
				}
				row.setLoaded(true);
				throw ex;
			} finally {
				_rows.setReplacingRow(oldFlag);
				if (row.getChildren().isEmpty())
					cell.setParent(row);
			}

			row.setLoaded(true);
			_rendered = true;
		}

		void doCatch(Throwable ex) {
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

		void doFinally() {
			if (_ctrled)
				((RendererCtrl) _renderer).doFinally();
		}
	}

	/**
	 * Renders the given {@link Row} with {@link #getRowRenderer}, if it is not loaded yet.
	 *
	 * <p>It does nothing if {@link #getModel} returns null; that is,
	 * it is meaningful only if a model is used.
	 * @param row the row to render
	 */
	public void renderRow(Row row) {
		if (_model == null)
			return;

		final Renderer renderer = new Renderer();
		try {
			renderer.render(row, row.getIndex());
		} catch (Throwable ex) {
			renderer.doCatch(ex);
		} finally {
			renderer.doFinally();
		}
	}

	/**
	 * Renders all {@link Row} components that are not loaded yet, with {@link #getRowRenderer}.
	 *
	 * <p>It does nothing if {@link #getModel} returns null.
	 * Otherwise it also turns off render on demand for this grid from then on,
	 * so every row is rendered.
	 */
	public void renderAll() {
		if (_model == null)
			return;

		_renderAll = true;
		getDataLoader().setLoadAll(_renderAll);

		final Renderer renderer = new Renderer();
		if (!_rows.getChildren().isEmpty())
			try {
				Row row = (Row) _rows.getChildren().get(0);
				int index = row.getIndex();
				for (Row nxt; row != null; row = nxt) {
					nxt = (Row) row.getNextSibling(); //retrieve first since it might be changed
					renderer.render(row, index++);
				}
			} catch (Throwable ex) {
				renderer.doCatch(ex);
			} finally {
				renderer.doFinally();
			}
	}

	/**
	 * Renders the given rows that are not loaded yet. It is the same as {@link #renderItems}.
	 * @param rows the rows to render
	 */
	public void renderRows(Set<? extends Row> rows) {
		renderItems(rows);
	}

	/**
	 * Renders the given rows that are not loaded yet, with {@link #getRowRenderer}.
	 *
	 * <p>It does nothing if {@link #getModel} returns null.
	 * @param rows the rows to render
	 */
	public void renderItems(Set<? extends Row> rows) {
		if (_model == null) { //just in case that application developers might change it
			if (log.isDebugEnabled())
				log.debug("No model no render");
			return;
		}

		if (rows.isEmpty())
			return;

		final Renderer renderer = new Renderer();
		try {
			for (final Row row : rows)
				renderer.render(row, row.getIndex());
		} catch (Throwable ex) {
			renderer.doCatch(ex);
		} finally {
			renderer.doFinally();
		}
	}

	/**
	 * Returns the style class for the odd rows.
	 *
	 * <p>Default: {@link #getZclass()}-odd (since 3.5.0).
	 * @return the style class
	 * @since 3.0.0
	 */
	public String getOddRowSclass() {
		return _scOddRow == null ? getZclass() + "-odd" : _scOddRow;
	}

	/**
	 * Sets the style class for the odd rows.
	 * If the style class does not exist, the striping disappears; you can give
	 * other effects by providing your own style classes.
	 * @param scls the style class; null or empty means the default
	 * @see #getOddRowSclass
	 * @since 3.0.0
	 */
	public void setOddRowSclass(String scls) {
		if (scls != null && scls.length() == 0)
			scls = null;
		if (!Objects.equals(_scOddRow, scls)) {
			_scOddRow = scls;
			smartUpdate("oddRowSclass", scls);
		}
	}

	/**
	 * Sets the mold to render this component.
	 * Switching to "paging" creates a {@link Paging} child unless an external
	 * controller is assigned ({@link #setPaginal}); switching away from "paging"
	 * removes it.
	 * @param mold the mold. If null or empty, "default" is assumed.
	 * Allowed values: "default", "paging".
	 * @see org.zkoss.zk.ui.metainfo.ComponentDefinition
	 */
	public void setMold(String mold) {
		final String old = getMold();
		if (!Objects.equals(old, mold)) {
			super.setMold(mold);
			//we have to change model before detaching paging,
			//since removeChild assumes it

			if ("paging".equals(old)) {
				if (_paging != null) {
					removePagingListener(_paging);
					_paging.detach();
				} else if (_pgi != null) {
					removePagingListener(_pgi);
				}
				if (getModel() != null) {
					getDataLoader().syncModel(0, initRodSize()); //change offset back to 0
					postOnInitRender();
				}
				invalidate();
			} else if (inPagingMold()) {
				if (_pgi != null)
					addPagingListener(_pgi);
				else
					newInternalPaging();
				_topPad = 0;
				_currentTop = 0;
				_currentLeft = 0;
				//enforce a page loading
				// B50-ZK-345: speed up onPagingImpl to surpass onInitRender
				Events.postEvent(10001, new PagingEvent("onPagingImpl", (Component) _pgi, _pgi.getActivePage()));
				invalidate();
			}
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-grid" : _zclass;
	}

	public void beforeChildAdded(Component newChild, Component refChild) {
		if (newChild instanceof Rows) {
			if (_rows != null && _rows != newChild)
				throw new UiException("Only one rows child is allowed: " + this
						+ "\nNote: rows is created automatically if live data");
		} else if (newChild instanceof Columns) {
			if (_cols != null && _cols != newChild)
				throw new UiException("Only one columns child is allowed: " + this);
		} else if (newChild instanceof Frozen) {
			if (_frozen != null && _frozen != newChild)
				throw new UiException("Only one frozen child is allowed: " + this);
		} else if (newChild instanceof Paging) {
			if (_pgi != null)
				throw new UiException("External paging cannot coexist with child paging");
			if (_paging != null && _paging != newChild)
				throw new UiException("Only one paging is allowed: " + this);
			if (!inPagingMold())
				throw new UiException("The child paging is allowed only in the paging mold");
		} else if (newChild instanceof Foot) {
			if (_foot != null && _foot != newChild)
				throw new UiException("Only one foot child is allowed: " + this);
		} else if (!(newChild instanceof Auxhead)) {
			throw new UiException("Unsupported child for grid: " + newChild);
		}

		super.beforeChildAdded(newChild, refChild);
	}

	public boolean insertBefore(Component newChild, Component refChild) {
		if (newChild instanceof Rows) {
			if (super.insertBefore(newChild, refChild)) {
				_rows = (Rows) newChild;
				return true;
			}
		} else if (newChild instanceof Columns) {
			if (super.insertBefore(newChild, refChild)) {
				_cols = (Columns) newChild;
				return true;
			}
		} else if (newChild instanceof Frozen) {
			if (super.insertBefore(newChild, refChild)) {
				_frozen = (Frozen) newChild;
				return true;
			}
		} else if (newChild instanceof Paging) {
			if (super.insertBefore(newChild, refChild)) {
				_pgi = _paging = (Paging) newChild;
				return true;
			}
		} else if (newChild instanceof Foot) {
			if (super.insertBefore(newChild, refChild)) {
				_foot = (Foot) newChild;
				return true;
			}
		} else {
			return super.insertBefore(newChild, refChild);
		}
		return false;
	}

	/**
	 * {@inheritDoc}
	 * @throws IllegalStateException if the child is the {@link Paging} the grid
	 * created in the "paging" mold; it is removed when the mold changes.
	 */
	public boolean removeChild(Component child) {
		if (_paging == child && _pgi == child && inPagingMold())
			throw new IllegalStateException(
					"The paging component cannot be removed manually. It is removed automatically when changing the mold");
		//Feature 1906110: prevent developers from removing it accidently

		if (!super.removeChild(child))
			return false;

		if (_rows == child)
			_rows = null;
		else if (_cols == child)
			_cols = null;
		else if (_frozen == child)
			_frozen = null;
		else if (_foot == child)
			_foot = null;
		else if (_paging == child) {
			_paging = null;
			if (_pgi == child)
				_pgi = null;
		}
		return true;
	}

	protected boolean isAutohidePaging() {
		return Utils.testAttribute(this, "org.zkoss.zul.grid.autohidePaging", true, true);
	}

	boolean evalRod() {
		return Utils.testAttribute(this, "org.zkoss.zul.grid.rod", false, true) && !(_model instanceof GroupsListModel);
		//TODO: performance enhancement: support GroupsModel in ROD
	}

	/** Returns whether to sort all items when model or sort direction be changed.
	 * @since 5.0.7
	 */
	boolean isAutosort() {
		String attr = "org.zkoss.zul.grid.autoSort";
		Object val = getAttribute(attr, true);
		if (val == null)
			val = Library.getProperty(attr);
		return val instanceof Boolean ? ((Boolean) val).booleanValue()
				: val != null ? "true".equals(val) || "ignore.change".equals(val) : false;
	}

	/**
	 * Returns the number of rows to preload when receiving the rendering
	 * request from the client.
	 * <p>
	 * Default: 50. (since 6.0.1)
	 * <p>
	 * It is used only if live data ({@link #setModel(ListModel)} and not paging
	 * ({@link #getPagingChild}.
	 */
	private int preloadSize() {
		final String size = (String) getAttribute("pre-load-size");
		int sz = size != null ? Integer.parseInt(size) : _preloadsz;

		if ((sz = Utils.getIntAttribute(this, "org.zkoss.zul.grid.preloadSize", sz, true)) < 0)
			throw new UiException("nonnegative is required: " + sz);
		return sz;
	}

	/**
	 * Returns the number of rows rendered when the Grid first render.
	 *  <p>
	 * Default: 50. (since 6.0.1)
	 * <p>
	 * It is used only if live data ({@link #setModel(ListModel)} and not paging
	 * ({@link #getPagingChild}.
	 */
	private int initRodSize() {
		int sz = Utils.getIntAttribute(this, "org.zkoss.zul.grid.initRodSize", INIT_LIMIT, true);
		if ((sz) < 0)
			throw new UiException("nonnegative is required: " + sz);
		return sz;
	}

	/** Returns whether to sort all of item when model or sort direction be changed.
	 * @since 5.0.7
	 */
	private boolean isIgnoreSortWhenChanged() {
		String attr = "org.zkoss.zul.grid.autoSort";
		Object val = getAttribute(attr, true);
		if (val == null)
			val = Library.getProperty(attr);
		return val == null ? true : "ignore.change".equals(val);
	}

	DataLoader getDataLoader() {
		if (_dataLoader == null) {
			_rod = evalRod();
			final String loadercls = Library.getProperty("org.zkoss.zul.grid.DataLoader.class");
			try {
				_dataLoader = _rod && loadercls != null ? (DataLoader) Classes.forNameByThread(loadercls).newInstance()
						: new GridDataLoader();
			} catch (Exception e) {
				throw UiException.Aide.wrap(e);
			}
			_dataLoader.init(this, 0, initRodSize());
		}
		return _dataLoader;
	}

	public Object clone() {
		final Grid clone = (Grid) super.clone();
		clone.init();

		clone._pgListener = null;
		clone._pgImpListener = null;

		final int offset = clone.getDataLoader().getOffset();

		int cnt = 0;
		if (clone._rows != null)
			++cnt;
		if (clone._cols != null)
			++cnt;
		if (clone._foot != null)
			++cnt;
		if (clone._frozen != null)
			++cnt;
		if (clone._paging != null)
			++cnt;
		if (cnt > 0)
			clone.afterUnmarshal(cnt);

		// after _pgi ready, and then getLimit() will work
		final int limit = clone.getDataLoader().getLimit();
		clone.resetDataLoader(false);
		clone.getDataLoader().init(clone, offset, limit);

		if (clone._model != null) {
			if (clone._model instanceof ComponentCloneListener) {
				final ListModel model = (ListModel) ((ComponentCloneListener) clone._model).willClone(clone);
				if (model != null)
					clone._model = model;
			}
			clone._dataListener = null;
			clone.initDataListener();

			// As the bug in tree - B30-1892446.zul, the component clone won't
			// clone the posted event, so we need to remove the attributes here.
			clone.removeAttribute(ATTR_ON_INIT_RENDER_POSTED);
			clone.removeAttribute(ATTR_ON_PAGING_INIT_RENDERER_POSTED);

			clone.getDataLoader().setLoadAll(_renderAll);
		}

		return clone;
	}

	/** @param cnt # of children that need special handling (used for optimization).
	 * -1 means process all of them
	 */
	private void afterUnmarshal(int cnt) {
		for (Iterator it = getChildren().iterator(); it.hasNext();) {
			final Object child = it.next();
			if (child instanceof Rows) {
				_rows = (Rows) child;
				if (--cnt == 0)
					break;
			} else if (child instanceof Columns) {
				_cols = (Columns) child;
				if (--cnt == 0)
					break;
			} else if (child instanceof Paging) {
				_pgi = _paging = (Paging) child;
				addPagingListener(_pgi);
				if (--cnt == 0)
					break;
			} else if (child instanceof Frozen) {
				_frozen = (Frozen) child;
				if (--cnt == 0)
					break;
			} else if (child instanceof Foot) {
				_foot = (Foot) child;
				if (--cnt == 0)
					break;
			}
		}
	}

	/**
	 * Returns the message to display when there are no rows.
	 *
	 * <p>Default: null.
	 * @return the message, or null if none
	 * @since 5.0.7
	 */
	public String getEmptyMessage() {
		return _emptyMessage;
	}

	/**
	 * Sets the message to display when there are no rows.
	 * @param emptyMessage the message, or null to display none
	 * @see #getEmptyMessage
	 * @since 5.0.7
	 */
	public void setEmptyMessage(String emptyMessage) {
		if (!Objects.equals(emptyMessage, _emptyMessage)) {
			_emptyMessage = emptyMessage;
			smartUpdate("emptyMessage", _emptyMessage);
		}
	}

	//NOTE: they must be declared as private
	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		willSerialize(_model);
		Serializables.smartWrite(s, _model);
		willSerialize(_renderer);
		Serializables.smartWrite(s, _renderer);

		// keep the scrolling status after serialized
		if (_dataLoader != null) {
			s.writeInt(_dataLoader.getOffset());
			s.writeInt(_dataLoader.getLimit());
		} else {
			s.writeInt(0);
			s.writeInt(100);
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		_model = (ListModel) s.readObject();
		didDeserialize(_model);
		_renderer = (RowRenderer) s.readObject();
		didDeserialize(_renderer);

		init();
		afterUnmarshal(-1);

		int offset = s.readInt();
		int limit = s.readInt();
		resetDataLoader(false); // no need to reset, it will reset the old reference.
		getDataLoader().init(this, offset, limit);

		//TODO: how to marshal _pgi if _pgi != _paging
		//TODO: re-register event listener for onPaging

		if (_model != null) {
			initDataListener();
			getDataLoader().setLoadAll(_renderAll);

			// Map#Entry cannot be serialized, we have to restore them
			if (_model instanceof ListModelMap && _rows != null) {
				for (Component o : _rows.getChildren()) {
					Row item = (Row) o;
					item.setValue(_model.getElementAt(item.getIndex()));
				}
			}
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "oddRowSclass", _scOddRow);

		if (_model != null)
			render(renderer, "model",
					_model instanceof GroupsListModel || _model instanceof GroupsModel ? "group" : true);

		if (!"100%".equals(_innerWidth))
			render(renderer, "innerWidth", _innerWidth);
		if (_currentTop != 0)
			renderer.render("_currentTop", _currentTop);
		if (_currentLeft != 0)
			renderer.render("_currentLeft", _currentLeft);

		renderer.render("_topPad", _topPad);

		renderer.render("emptyMessage", _emptyMessage);

		renderer.render("_totalSize", getDataLoader().getTotalSize());
		renderer.render("_offset", getDataLoader().getOffset());

		if (_visibleRows > 0)
			renderer.render("visibleRows", _visibleRows);

		if (_rod && !_renderAll) {
			if (((Cropper) getDataLoader()).isCropper())//bug #2936064
				renderer.render("_grid$rod", true);
			int sz = initRodSize();
			if (sz != INIT_LIMIT)
				renderer.render("initRodSize", initRodSize());
		}

		if (_pgi != null && _pgi instanceof Component)
			renderer.render("paginal", _pgi);

		// EE-only behavior: zkmax's grid-responsive.ts augments zul.grid.Grid with
		// the actual stacking logic. CE without zkmax just stores the values.
		String effResp = getEffectiveResponsive();
		if (effResp != null)
			render(renderer, "responsive", effResp);
		String effCols = getEffectiveResponsiveColumns();
		if (effCols != null)
			render(renderer, "responsiveColumns", effCols);
	}

	/**
	 * Returns the responsive policy set on this grid.
	 *
	 * <p>Default: null, which inherits the attribute
	 * {@code org.zkoss.zul.grid.responsive} found on this grid or an ancestor (its
	 * page, desktop, session and application included), or else the library property
	 * of that name; if neither is set, the grid is not responsive.
	 *
	 * <p>The stacking behavior is provided by ZK EE (zkmax); ZK CE stores the value only.
	 * @return the responsive policy, or null if not set.
	 * @see #setResponsive(String)
	 * @since 11.0.0
	 */
	public String getResponsive() {
		return _responsive;
	}

	/**
	 * Sets the responsive policy.
	 * <ul>
	 *   <li>{@code "stacking"}: the rows become vertical key-value blocks when
	 *       the container width falls below the breakpoint (ZK EE only).</li>
	 *   <li>{@code "none"}: turns responsive off, overriding any global setting.</li>
	 *   <li>{@code null}: inherits the attribute or library property, as
	 *       {@link #getResponsive} describes.</li>
	 * </ul>
	 * @param responsive the responsive policy; an empty string is treated as null
	 * @throws WrongValueException if {@code responsive} is neither
	 *     {@code "stacking"}, {@code "none"}, nor {@code null}.
	 * @see #getResponsive()
	 * @since 11.0.0
	 */
	public void setResponsive(String responsive) throws WrongValueException {
		if (responsive != null && responsive.isEmpty())
			responsive = null;
		if (!isValidResponsive(responsive))
			throw new WrongValueException(
					"responsive cannot be " + responsive
					+ "; allowed: stacking, none");
		if (!Objects.equals(_responsive, responsive)) {
			_responsive = responsive;
			// Send the effective value: clearing the own value falls back to the
			// library property, not to "no responsive".
			smartUpdate("responsive", getEffectiveResponsive());
		}
	}

	private static boolean isValidResponsive(String v) {
		return v == null || "stacking".equals(v) || "none".equals(v);
	}

	/**
	 * Returns the responsive columns token string set on this grid.
	 *
	 * <p>Default: null, which inherits the attribute
	 * {@code org.zkoss.zul.grid.responsive.columns} found on this grid or an ancestor
	 * (its page, desktop, session and application included), or else the library
	 * property of that name; if neither is set, the client uses {@code "sm-1 md-none"}.
	 * @return the responsive columns token string, or null if not set.
	 * @see #setResponsiveColumns(String)
	 * @since 11.0.0
	 */
	public String getResponsiveColumns() {
		return _responsiveColumns;
	}

	/**
	 * Sets the responsive columns token string for the stacking mode.
	 *
	 * <p>The string holds breakpoint tokens separated by whitespace. Each token
	 * is {@code <breakpoint>-<value>}, where the breakpoint is one of
	 * {@code sm}, {@code md}, {@code lg} and {@code xl}, and the value is either
	 * a positive integer (the number of cards per row in stacking) or {@code none}
	 * (switch back to the table mode at and above this breakpoint).
	 *
	 * <p>The string is stored as is; the client parses it, resolves the cascade
	 * and matches it against the current container width.
	 * The client drops invalid tokens. If every kept token is {@code none}
	 * and there is no {@code sm} token, the client discards the whole value
	 * and falls back to its default cascade.
	 * @param columns the responsive columns token string; an empty string is treated as null
	 * @see #getResponsiveColumns()
	 * @since 11.0.0
	 */
	public void setResponsiveColumns(String columns) {
		if (columns != null && columns.isEmpty())
			columns = null;
		if (!Objects.equals(_responsiveColumns, columns)) {
			_responsiveColumns = columns;
			smartUpdate("responsiveColumns", getEffectiveResponsiveColumns());
		}
	}

	/**
	 * Returns the effective responsive policy. Resolution order:
	 * <ol>
	 *   <li>This component's own {@code _responsive} field (set via
	 *       {@link #setResponsive(String)}).</li>
	 *   <li>{@code Utils.getStringAttribute(this, name, null, true)} which
	 *       walks the component-ancestor chain (parent components, then
	 *       page, then desktop) and finally falls back to
	 *       {@link org.zkoss.lang.Library} (zk.xml's
	 *       {@code org.zkoss.zul.grid.responsive} property).</li>
	 *   <li>{@code null} if none of the above set a value.</li>
	 * </ol>
	 * <p>Values resolved from the fallback chain are validated; an invalid
	 * value (anything other than {@code "stacking"}, {@code "none"}, or null)
	 * is logged as a warning and clamped to null.
	 * @since 11.0.0
	 */
	String getEffectiveResponsive() {
		if (_responsive != null)
			return _responsive;
		String v = Utils.getStringAttribute(this, "org.zkoss.zul.grid.responsive", null, true);
		if (!isValidResponsive(v)) {
			// The setter rejects invalid values via WrongValueException, but the
			// library-property / ancestor-attribute path bypasses the setter. A
			// typo there would otherwise reach the client as an unrecognized
			// mode and silently enable stacking with a bogus _responsiveMode.
			// Clamp to null and warn so the misconfiguration is debuggable.
			log.warn("Ignoring invalid org.zkoss.zul.grid.responsive value: {}; allowed: stacking, none", v);
			return null;
		}
		return v;
	}

	/**
	 * Returns the effective responsive columns token string, resolving the
	 * same fallback chain. Null means the client supplies its own default
	 * {@code "sm-1 md-none"}.
	 * @since 11.0.0
	 */
	String getEffectiveResponsiveColumns() {
		if (_responsiveColumns != null)
			return _responsiveColumns;
		return Utils.getStringAttribute(this, "org.zkoss.zul.grid.responsive.columns", null, true);
	}

	boolean isRod() {
		return _rod;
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

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/** A utility class to implement {@link #getExtraCtrl}.
	 * It is used only by component developers.
	 */
	protected class ExtraCtrl extends XulElement.ExtraCtrl implements Padding, StubonlyControl {
		public boolean isStubonlyDescendantsAllowed() {
			// ZK-6096: the default RowComparator reads the row's Label children, and sorting can be enabled later.
			return getModel() != null;
		}

		public int getHeight() {
			return _topPad;
		}

		public void setHeight(int height) {
			_topPad = height;
		}
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(3);

	static {
		_properties.put("_currentTop", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer currentTop) {
				((Grid) cmp)._currentTop = currentTop;
			}

			public Integer getValue(Component cmp) {
				return ((Grid) cmp)._currentTop;
			}
		});
		_properties.put("_currentLeft", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer currentLeft) {
				((Grid) cmp)._currentLeft = currentLeft;
			}

			public Integer getValue(Component cmp) {
				return ((Grid) cmp)._currentLeft;
			}
		});
		_properties.put("_topPad", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer topPad) {
				((Grid) cmp)._topPad = topPad;
			}

			public Integer getValue(Component cmp) {
				return ((Grid) cmp)._topPad;
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	/**
	 * Processes an AU request.
	 *
	 * <p>In addition to what {@link XulElement#service(AuRequest, boolean)} handles,
	 * it handles onDataLoading, onPageSize, onScrollPos, onTopPad, onInnerWidth and onRender.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_DATA_LOADING)) {
			Events.postEvent(DataLoadingEvent.getDataLoadingEvent(request, preloadSize()));
		} else if (inPagingMold() && cmd.equals(ZulEvents.ON_PAGE_SIZE)) {
			final Map<String, Object> data = request.getData();
			final int oldsize = getPageSize();
			int size = AuRequests.getInt(data, "size", oldsize);
			if (size != oldsize) {
				int begin = getActivePage() * oldsize;
				int end = begin + oldsize;
				end = Math.min(getPaginal().getTotalSize(), end);
				int sel = size > oldsize ? (end - 1) : begin;
				int newpg = sel / size;
				setPageSize(size);
				setActivePage(newpg);
				// Bug: B50-3204965: onPageSize is not fired in autopaging scenario
				Events.postEvent(new PageSizeEvent(cmd, this, pgi(), size));
			}
		} else if (cmd.equals(Events.ON_SCROLL_POS)) {
			final Map<String, Object> data = request.getData();
			_currentTop = AuRequests.getInt(data, "top", 0);
			_currentLeft = AuRequests.getInt(data, "left", 0);
		} else if (cmd.equals(Events.ON_TOP_PAD)) {
			_topPad = AuRequests.getInt(request.getData(), "topPad", 0);
		} else if (cmd.equals(Events.ON_INNER_WIDTH)) {
			final String width = AuRequests.getInnerWidth(request);
			_innerWidth = width == null ? "100%" : width;
		} else if (cmd.equals(Events.ON_RENDER)) {
			final RenderEvent<Row> event = RenderEvent.getRenderEvent(request);
			final Set<Row> items = event.getItems();

			int cnt = items.size();
			if (cnt == 0)
				return;

			cnt = 20 - cnt;
			if (cnt > 0 && _preloadsz > 0) { //Feature 1740072: pre-load
				if (cnt > _preloadsz)
					cnt = _preloadsz;

				//1. locate the first item found in items
				final List<Row> toload = new LinkedList<Row>();
				Iterator<Component> it = getRows().getChildren().iterator();
				while (it.hasNext()) {
					final Row row = (Row) it.next();
					if (items.contains(row))
						break;
					if (!row.isLoaded())
						toload.add(0, row); //reverse order
				}

				//2. add unload items before the found one
				if (!toload.isEmpty()) {
					int bfcnt = cnt / 3;
					for (Iterator<Row> e = toload.iterator(); bfcnt > 0 && e.hasNext(); --bfcnt, --cnt) {
						items.add(e.next());
					}
				}

				//3. add unloaded after the found one
				while (cnt > 0 && it.hasNext()) {
					final Row row = (Row) it.next();
					if (!row.isLoaded() && items.add(row))
						--cnt;
				}
			}
			renderItems(items);
		} else
			super.service(request, everError);
	}

	/** An iterator used by _heads.
	 */
	private class Iter implements Iterator<Component> {
		private final ListIterator<Component> _it = getChildren().listIterator();

		public boolean hasNext() {
			while (_it.hasNext()) {
				Component o = _it.next();
				if (o instanceof Columns || o instanceof Auxhead) {
					_it.previous();
					return true;
				}
			}
			return false;
		}

		public Component next() {
			for (;;) {
				Component o = _it.next();
				if (o instanceof Columns || o instanceof Auxhead)
					return o;
			}
		}

		public void remove() {
			throw new UnsupportedOperationException();
		}
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>If the model implements {@link Pageable}, the active page is stored in
	 * the model as well.
	 */
	@Override
	public void setActivePage(int pg) throws WrongValueException {
		// Bug ZK-1696: model also preserves paging information
		if (_model instanceof Pageable) {
			((Pageable) _model).setActivePage(pg);
		}
		super.setActivePage(pg);
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>If the model implements {@link Pageable}, the page size is stored in
	 * the model as well.
	 */
	@Override
	public void setPageSize(int pgsz) throws WrongValueException {
		// Bug ZK-1696: model also preserves paging information
		if (_model instanceof Pageable) {
			((Pageable) _model).setPageSize(pgsz);
		}
		super.setPageSize(pgsz);
	}

	/**
	 * Handles the onAfterRender event. In the "paging" mold with a model that
	 * implements {@link Pageable}, it synchronizes the page size, the total size
	 * and the active page between the model and the paging controller.
	 * It is used only by the implementation; you rarely need to call it.
	 */
	public void onAfterRender() {
		if (inPagingMold() && _model instanceof Pageable) {
			Pageable m = (Pageable) _model;
			if (m.getPageSize() > 0) { //min page size is 1
				_pgi.setPageSize(m.getPageSize());
			} else {
				m.setPageSize(_pgi.getPageSize());
			}
			_pgi.setTotalSize(getDataLoader().getTotalSize());
			if (m.getActivePage() >= 0) { //min page index is 0
				_pgi.setActivePage(m.getActivePage());
			} else {
				m.setActivePage(_pgi.getActivePage());
			}
		}
	}

	/**
	 * Scrolls the grid so that the row at the given index is visible.
	 * @param index the index of the row, starting at 0
	 * @throws IndexOutOfBoundsException if the index is negative or not less than
	 * the number of rows (the model's size if a model is assigned)
	 * @since 8.5.2
	 */
	public void scrollToIndex(int index) {
		ListModel<Object> model = getModel();
		int rowCount = model != null ? model.getSize() : getRows().getChildren().size();
		if (index < 0 || index > rowCount - 1) {
			throw new IndexOutOfBoundsException("Illegal index: " + index);
		}
		response(new AuInvoke(this, "scrollToIndex", index, (double) index / rowCount));
	}
}
