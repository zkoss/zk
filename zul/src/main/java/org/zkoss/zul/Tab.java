/* Tab.java

	Purpose:

	Description:

	History:
		Tue Jul 12 10:43:18     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
 */
package org.zkoss.zul;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SelectEvent;
import org.zkoss.zul.impl.LabelImageElement;

/**
 * A tab of a {@link Tabbox}, showing a label and an image. Its parent must be a
 * {@link Tabs}; the n-th tab is linked to the n-th {@link Tabpanel}
 * ({@link #getLinkedPanel}), which is shown while the tab is selected.
 *
 * <p>Events: onSelect ({@link SelectEvent}) when the user selects the tab, and
 * onClose when the user clicks its close button ({@link #setClosable}).
 *
 * <p>A tab accepts one {@link Caption} child (since 6.5.0), which is rendered only
 * in ZK EE.
 *
 * <p>Default {@link #getZclass}: "z-tab" (since 3.5.0).
 *
 * @author tomyeh
 */
@SuppressWarnings("serial")
public class Tab extends LabelImageElement {

	private static final Logger log = LoggerFactory.getLogger(Tab.class);

	private boolean _selected;
	private boolean _closable;

	private boolean _disabled;
	private transient Caption _caption;
	private transient Object _value;

	static {
		addClientEvent(Tab.class, Events.ON_CLOSE, 0);
		addClientEvent(Tab.class, Events.ON_SELECT, CE_IMPORTANT);
	}

	/**
	 * Constructs a tab with no label and no image.
	 */
	public Tab() {
	}

	/**
	 * Constructs a tab with a label.
	 * @param label the label, or null for no label
	 */
	public Tab(String label) {
		super(label);
	}

	/**
	 * Constructs a tab with a label and an image.
	 * @param label the label, or null for no label
	 * @param image the URI of the image, or null for no image
	 */
	public Tab(String label, String image) {
		super(label, image);
	}

	/** Returns the value, an application-defined object kept at the server only.
	 * <p>Default: null.
	 * @param <T> the type to cast the value to
	 * @return the value, or null if none is set
	 * @see #setValue
	 * @since 7.0.0
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue() {
		return (T) _value;
	}

	/** Sets the value, an application-defined object. It is not sent to the client.
	 * @param value the value, or null
	 * @param <T> the type of the value
	 * @see #getValue
	 * @since 7.0.0
	 */
	public <T> void setValue(T value) {
		if (!Objects.equals(_value, value)) {
			_value = value;
		}
	}

	/** Returns the caption of this tab, or null if it has none.
	 * @return the caption, or null
	 * @since 6.5.0
	 */
	public Caption getCaption() {
		return _caption;
	}

	/**
	 * Sets the width.
	 * @throws UnsupportedOperationException if the tabbox is vertical; set the
	 * width of {@link Tabs} instead
	 */
	public void setWidth(String width) {
		Tabbox tb = getTabbox();
		if (tb != null && tb.isVertical())
			throw new UnsupportedOperationException("Set Tabs' width instead");
		super.setWidth(width);
	}

	/**
	 * Returns whether this tab is closable. If closable, a close button is displayed,
	 * and the onClose event is sent when the user clicks it, unless the tab is disabled.
	 * <p>
	 * Default: false.
	 * @return whether this tab is closable
	 * @see #setClosable
	 */
	public boolean isClosable() {
		return _closable;
	}

	/**
	 * Sets whether this tab is closable.
	 *
	 * <p>By default, {@link #onClose} closes the tab ({@link #close}). To keep it open,
	 * override {@link #onClose}, or call
	 * {@link org.zkoss.zk.ui.event.Event#stopPropagation} in an onClose event listener.
	 *
	 * <p>If {@link Tabbox#getModel()} is assigned, closing does not remove the tab;
	 * listen to onClose and remove the item from the model instead (since 7.0.0).
	 * @param closable whether this tab is closable
	 * @see #isClosable
	 */
	public void setClosable(boolean closable) {
		if (_closable != closable) {
			_closable = closable;
			smartUpdate("closable", _closable);
		}
	}

	/**
	 * Processes the onClose event sent when the close button is clicked.
	 * <p>
	 * Default: invokes {@link #close}.
	 */
	public void onClose() {
		close();
	}

	/** Closes this tab and its linked tab panel.
	 *
	 * <p>If this tab is selected, it first selects the next tab that is not disabled
	 * (or, if there is none, the previous one) and posts an onSelect event
	 * ({@link SelectEvent}) to that tab. Then, if {@link Tabbox#getModel()} is null,
	 * it detaches this tab and the linked {@link Tabpanel}; with a model, nothing is
	 * detached (since 7.0.0).
	 * @since 5.0.0
	 */
	public void close() {
		if (_selected) {
			final Tab tab = selectNextTab();
			if (tab != null) {
				final Set<Tab> selItems = new HashSet<Tab>(2);
				selItems.add(tab);
				Events.postEvent(new SelectEvent<Tab, Object>(Events.ON_SELECT, tab, selItems));
			}
		}
		Tabbox tabbox = getTabbox();

		// Nothing to do according to ZK-2027 issue, let application developer to do so.
		if (tabbox != null && tabbox.getModel() != null)
			return;

		//Cache panel before detach , or we couldn't get it after tab is detached.
		final Tabpanel panel = getLinkedPanel();

		detach();

		if (panel != null) {
			// B60-ZK-1160: Exception when closing tab with included content
			// Must clean up included content before detaching tab panel
			Component include = panel.getFirstChild();
			if (include instanceof Include) {
				include.detach();
			}
			panel.detach();
		}
	}

	private Tab selectNextTab() {
		for (Tab tab = (Tab) getNextSibling(); tab != null; tab = (Tab) tab.getNextSibling())
			if (!tab.isDisabled()) {
				tab.setSelected(true);
				return tab;
			}
		for (Tab tab = (Tab) getPreviousSibling(); tab != null; tab = (Tab) tab.getPreviousSibling())
			if (!tab.isDisabled()) {
				tab.setSelected(true);
				return tab;
			}
		return null;
	}

	/**
	 * Returns the tabbox that owns this component, or null if it is not in a tabbox.
	 * @return the tabbox, or null if this tab is not in one
	 */
	public Tabbox getTabbox() {
		final Tabs tabs = (Tabs) getParent();
		return tabs != null ? tabs.getTabbox() : null;
	}

	/**
	 * Returns the tab panel at the same index as this tab, or null if there is none.
	 * @return the linked tab panel, or null if there is none
	 */
	public Tabpanel getLinkedPanel() {
		final int j = getIndex();
		if (j >= 0) {
			final Tabbox tabbox = getTabbox();
			if (tabbox != null) {
				final Tabpanels tabpanels = tabbox.getTabpanels();
				if (tabpanels != null && tabpanels.getChildren().size() > j)
					return (Tabpanel) tabpanels.getChildren().get(j);
			}
		}
		return null;
	}

	/**
	 * Returns whether this tab is selected. It is updated when the user selects a tab.
	 * <p>Default: false.
	 * @return whether this tab is selected
	 * @see #setSelected
	 */
	public boolean isSelected() {
		return _selected;
	}

	/**
	 * Sets whether this tab is selected. It does not send onSelect.
	 *
	 * <p>In a tabbox, true selects this tab with {@link Tabbox#setSelectedTab}, which
	 * deselects the previously selected tab; false deselects this tab at the server if
	 * it is selected, leaving no tab selected, but this is not sent to the client, so
	 * select another tab as well.
	 * @param selected whether to select this tab
	 * @see #isSelected
	 */
	public void setSelected(boolean selected) {
		final Tabbox tabbox = (Tabbox) getTabbox();
		if (tabbox != null) {
			// Note: we don't update it here but let its parent does the job
			if (selected) { //Note that if already selected , tabbox will ignore it.
				tabbox.setSelectedTab(this);
			} else if (tabbox.getSelectedTab() == this) {

				//clean selected tab , not set any others selected , if user call setSelected(false) manually ,
				//they should set another tab to be selected or no any tab will be selected.
				tabbox.clearSelectedTab();
				_selected = false;
			}
		} else if (_selected != selected) {
			_selected = selected;
			smartUpdate("selected", _selected);
		}
	}

	/**
	 * Returns whether this tab is disabled. The user can neither select nor
	 * close a disabled tab, but the application still can.
	 * <p>
	 * Default: false.
	 * @return whether this tab is disabled
	 * @see #setDisabled
	 * @since 3.0.0
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Sets whether this tab is disabled.
	 * @param disabled whether this tab is disabled
	 * @see #isDisabled
	 * @since 3.0.0
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", _disabled);
		}
	}

	/**
	 * Updates _selected directly without updating the client.
	 */
	void setSelectedDirectly(boolean selected) {
		_selected = selected;
	}

	/**
	 * Returns the index of this tab, or -1 if it doesn't belong to any tabs.
	 * @return the index of this tab among the tabs, or -1 if it has no parent
	 */
	public int getIndex() {
		final Tabs tabs = (Tabs) getParent();
		if (tabs == null)
			return -1;
		int j = 0;
		for (Iterator<Component> it = tabs.getChildren().iterator();; ++j)
			if (it.next() == this)
				return j;
	}

	public String getZclass() {
		return _zclass == null ? "z-tab" : _zclass;
	}

	/**
	 * Returns true: a tab accepts a {@link Caption} child.
	 * @since 6.5.0
	 */
	protected boolean isChildable() {
		return true;
	}

	/**
	 * Checks the new child.
	 * @throws UiException if child is not a {@link Caption} or a {@link Label},
	 * or if the tab already has another caption
	 */
	public void beforeChildAdded(Component child, Component refChild) {
		if (child instanceof Caption) {
			if (_caption != null && _caption != child)
				throw new UiException("Only one caption is allowed: " + this);
			super.beforeChildAdded(child, refChild);
		} else if (child instanceof Label) { // backward compatible
			super.beforeChildAdded(child, refChild);
		} else
			throw new UiException("Only caption is allowed: " + this);
	}

	// backward compatible
	private transient Label _tmpLabel;

	/**
	 * Internal use only. It moves the value of a {@link Label} child, if any,
	 * to the label of this tab and removes that child.
	 * @param evt the onCreate event
	 * @since 6.5.0
	 */
	public void onCreate(Event evt) {
		if (_tmpLabel != null) {
			setLabel(_tmpLabel.getValue());
			removeChild(_tmpLabel);
		}
		_tmpLabel = null;
	}

	public boolean insertBefore(Component child, Component refChild) {
		if (child instanceof Caption) {
			refChild = getFirstChild();
			if (super.insertBefore(child, refChild)) {
				_caption = (Caption) child;
				invalidate();
				return true;
			}
			return false;
		} else if (child instanceof Label) { // backward compatible
			_tmpLabel = (Label) child;
			log.warn("Please use Tab#setLabel(msg) instead! [" + this + "]");
		}
		return super.insertBefore(child, refChild);

	}

	public void onChildRemoved(Component child) {
		if (child instanceof Caption) {
			_caption = null;
			invalidate();
		}
		super.onChildRemoved(child);
	}

	/**
	 * Checks the new parent.
	 * @throws UiException if parent is not null and not a {@link Tabs}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Tabs))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}

	public Object clone() {
		final Tab clone = (Tab) super.clone();
		if (clone._caption != null)
			clone.afterUnmarshal();
		return clone;
	}

	private void afterUnmarshal() {
		for (Iterator<Component> it = getChildren().iterator(); it.hasNext();) {
			final Object child = it.next();
			if (child instanceof Caption) {
				_caption = (Caption) child;
				break;
			}
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		afterUnmarshal();
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link LabelImageElement#service},
	 * it also handles onSelect: it selects this tab and posts the {@link SelectEvent}.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_SELECT)) {
			final Tabbox tabbox = getTabbox();
			final Set<Tab> prevSeldItems = new LinkedHashSet<Tab>();
			if (tabbox.getSelectedTab() != null)
				prevSeldItems.add(tabbox.getSelectedTab());
			final SelectEvent<Tab, Object> evt = SelectEvent.getSelectEvent(request,
					new SelectEvent.SelectedObjectHandler<Tab>() {
						public Set<Object> getObjects(Set<Tab> items) {
							if (items == null || items.isEmpty() || tabbox.getModel() == null)
								return null;
							Set<Object> objs = new LinkedHashSet<Object>();
							ListModel<Object> model = tabbox.getModel();
							for (Tab i : items)
								objs.add(model.getElementAt(i.getIndex()));
							return objs;
						}

						public Set<Tab> getPreviousSelectedItems() {
							return prevSeldItems;
						}

						// in single selection, getUnselectedItems() is same as getPreviousSelectedItems()
						public Set<Tab> getUnselectedItems() {
							return getPreviousSelectedItems();
						}

						public Set<Object> getPreviousSelectedObjects() {
							ListModel<Object> model = tabbox.getModel();
							Set<Tab> items = getPreviousSelectedItems();
							if (model == null || items.size() < 1)
								return null;
							else {
								Set<Object> s = new LinkedHashSet<Object>();
								s.add(model.getElementAt(((Tab) items.iterator().next()).getIndex()));
								return s;
							}
						}

						// in single selection, getUnselectedObjects() is same as getPreviousSelectedObjects()
						public Set<Object> getUnselectedObjects() {
							return getPreviousSelectedObjects();
						}
					});

			final Set<Tab> selItems = evt.getSelectedItems();
			if (selItems == null || selItems.size() != 1)
				throw new UiException("Exactly one selected tab is required: " + selItems);

			if (tabbox != null)
				tabbox.selectTabDirectly((Tab) selItems.iterator().next(), true);

			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (_disabled)
			render(renderer, "disabled", _disabled);
		if (_selected)
			render(renderer, "selected", _selected);
		if (_closable)
			render(renderer, "closable", _closable);
	}
}
