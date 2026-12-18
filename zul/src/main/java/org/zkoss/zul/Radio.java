/* Radio.java

	Purpose:

	Description:

	History:
		Fri Jun 17 09:20:52     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.CheckEvent;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.sys.ComponentCtrl;
import org.zkoss.zk.ui.sys.ComponentsCtrl;
import org.zkoss.zk.ui.util.Callback;
import org.zkoss.zul.impl.Utils;

/**
 * A radio button. A radio belongs to a {@link Radiogroup}: the one assigned
 * with {@link #setRadiogroup}, or else its nearest ancestor radiogroup. At most
 * one radio of a group is selected, so selecting one deselects the others. A
 * radio that belongs to no radiogroup forms a group of its own.
 *
 * <p>Events: onCheck, onFocus and onBlur. A
 * {@link org.zkoss.zk.ui.event.CheckEvent} is sent to the radio when the user
 * selects it; the browser sends it to its radiogroup too
 * ({@link Radiogroup#service}).
 *
 * <p>Default {@link #getZclass}: "z-radio" (since 3.5.1).
 *
 * @author tomyeh
 */
public class Radio extends Checkbox {

	/** At most one of _group and _groupId will be non-null. */
	private Radiogroup _group;
	/** At most one of _group and _groupId will be non-null. */
	private String _groupId;
	private boolean _attachExternal = false;
	private boolean _explictGroup = false;

	/**
	 * Constructs an unselected radio with no label.
	 */
	public Radio() {
	}

	/**
	 * Constructs an unselected radio with a label.
	 * @param label the label, see {@link #setLabel}
	 */
	public Radio(String label) {
		super(label);
	}

	/**
	 * Constructs an unselected radio with a label and an image.
	 * @param label the label, see {@link #setLabel}
	 * @param image the URI of the image, see {@link #setImage}
	 */
	public Radio(String label, String image) {
		super(label, image);
	}

	/**
	 * Returns the {@link Radiogroup} that this radio belongs to: the one assigned
	 * with {@link #setRadiogroup}, or else the nearest ancestor radiogroup, or null
	 * if there is none, in which case the radio forms a group of its own.
	 * @return the radiogroup, or null if there is none
	 * @throws WrongValueException if a radiogroup assigned by ID
	 * ({@link #setRadiogroup(String)}) cannot be found
	 */
	public Radiogroup getRadiogroup() {
		resolveGroup(false);
		if (_group != null)
			return _group;

		for (Component p = this;;) {
			Component q = p.getParent();
			if ((q instanceof Radiogroup) || q == null)
				return (Radiogroup) q;
			p = q;
		}
	}

	/**
	 * Assigns the radiogroup that this radio belongs to. A radio belongs to its
	 * nearest ancestor radiogroup by itself, so this is needed only for a
	 * radiogroup that is not an ancestor, for example to place the radios of a
	 * group in different cells of a grid. Such a radio is counted after the radios
	 * inside the radiogroup ({@link Radiogroup#getItems}).
	 * @param radiogroup the radiogroup, or null to belong to the nearest ancestor
	 * radiogroup again
	 * @since 5.0.4
	 * @see #getRadiogroup
	 */
	public void setRadiogroup(Radiogroup radiogroup) {
		boolean inGroup = _groupId != null;
		_groupId = null;
		if (inGroup || radiogroup != _group) {
			_explictGroup = radiogroup != null;
			if (_group != null) {
				_group.removeExternal(this);
				_attachExternal = false;
			}
			_group = radiogroup;

			//ZK-1073 it's better not to add the external when component is not attached.
			if (_group != null && getDesktop() != null) {
				_group.addExternal(this);
				_attachExternal = true;
			}

			smartUpdate("radiogroup", _group);
		}
	}

	/**
	 * Assigns the radiogroup that this radio belongs to by its ID, as
	 * {@link #setRadiogroup(Radiogroup)} does. The ID is resolved in the ID space
	 * of this radio; if the radiogroup is not found yet, it is looked up again when
	 * the radio is rendered or {@link #getRadiogroup} is called, which then throws
	 * {@link WrongValueException} if it is still missing.
	 * @param radiogroupId the ID of the radiogroup, or {@code uuid(comp_uuid)} for
	 * its UUID; null to belong to the nearest ancestor radiogroup again
	 * @since 5.0.4
	 */
	public void setRadiogroup(String radiogroupId) {
		if (radiogroupId == null) {
			setRadiogroup((Radiogroup) null);
			return;
		}

		_group = null;
		_groupId = radiogroupId;
		_explictGroup = true;
		if (resolveGroup(true)) //try to bind as soon as possible since they relate to each other
			smartUpdate("radiogroup", _group);
		else
			invalidate(); //delay the retrieval of _group to redraw
	}

	/** @param silent whether NOT to throw an exception if not found. */
	private boolean resolveGroup(boolean silent) {
		if (_groupId != null) {
			_group = (Radiogroup) Utils.getComponentById(this, _groupId);
			if (_group == null) {
				if (!silent)
					throw new WrongValueException("Radiogroup not found: " + _groupId);
				return false;
			}
			_groupId = null;
			_group.addExternal(this);
			_attachExternal = true;
		}
		return true;
	}

	/**
	 * Returns whether this radio is selected. It is the same as {@link #isChecked};
	 * a subclass overrides {@link #isChecked}, not this method.
	 *
	 * <p>Default: false.
	 * @return whether this radio is selected
	 */
	public boolean isSelected() {
		return isChecked();
	}

	/**
	 * Sets whether this radio is selected. It is the same as {@link #setChecked};
	 * a subclass overrides {@link #setChecked}, not this method.
	 * @param selected whether to select the radio
	 * @see #isSelected
	 */
	public void setSelected(boolean selected) {
		setChecked(selected);
	}

	/**
	 * Sets whether this radio is selected. Selecting it deselects the other radio
	 * of its radiogroup, if any, and both update {@link Radiogroup#getSelectedIndex}
	 * and the selection of the model of the radiogroup, if any. No onCheck event
	 * is sent.
	 * @param checked whether to select the radio
	 */
	public void setChecked(boolean checked) {
		if (checked != isChecked()) {
			super.setChecked(checked);
			fixSiblings(checked, false);
		}
	}

	private void fixSiblings(boolean checked, boolean byclient) {
		final Radiogroup group = getRadiogroup();
		if (group != null) {
			if (checked) {
				final Radio sib = group.getSelectedItem();
				if (sib != null && sib != this) {
					if (byclient) {
						sib._checked = false;
					} else {
						sib.setChecked(false); //and fixSelectedIndex
						return;
					}
				}
			}
			group.fixSelectedIndex();
			group.syncSelectionToModel();
		}
	}

	/**
	 * Returns the name of the HTML input element, which is the name of its
	 * radiogroup ({@link Radiogroup#getName}), or the UUID of this radio if it
	 * belongs to no radiogroup. It does not return the name set by
	 * {@link #setName}; a {@link #setName} after the radio is rendered still
	 * renames its input element, until the radio is rendered again or its
	 * radiogroup changes.
	 */
	public String getName() {
		final Radiogroup group = getRadiogroup();
		return group != null ? group.getName() : getUuid();
	}

	/**
	 * Returns the ZK Cascading Style class of this radio.
	 *
	 * <p>Default: "z-radio" (since 3.5.1).
	 */
	public String getZclass() {
		return _zclass == null ? "z-radio" : _zclass;
	}

	/**
	 * Sets the parent. If this moves the radio to another radiogroup, the selected
	 * index of both groups is updated, and the radio is disabled if the new group
	 * is disabled ({@link Radiogroup#isDisabled}).
	 */
	public void setParent(Component parent) {
		Radiogroup oldgp = null;

		if (getParent() != null)
			oldgp = getRadiogroup();

		super.setParent(parent);

		Radiogroup newgp = null;

		if (parent != null) {
			if (!_explictGroup)
				_group = null; // ZK-4763: clear previous group to get new group correctly
			newgp = getRadiogroup();
		}

		if (oldgp != newgp) {
			if (oldgp != null) { //removed from the component tree
				if (_explictGroup && oldgp == _group) {
					_group.removeExternal(this);
					_attachExternal = false;
				}
				oldgp.fixOnRemove(this);
			}
			if (newgp != null) {
				if (_explictGroup && !_attachExternal && newgp == _group) {
					_group.addExternal(this);
					_attachExternal = true;
				}
				newgp.fixOnAdd(this, _explictGroup);
				if (newgp.isDisabled())
					setDisabled(true);
			}
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		resolveGroup(false);
		render(renderer, "radiogroup", _group);
	}

	/**
	 * Processes an AU request. It handles onCheck: it updates the selection of
	 * the radio, of its radiogroup and of the model of the radiogroup, if any, and
	 * posts the {@link CheckEvent}.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHECK)) {
			CheckEvent evt = CheckEvent.getCheckEvent(request);
			_checked = evt.isChecked();
			fixSiblings(_checked, true); //invoke syncSelectionToModel
			Events.postEvent(evt);
			// Bug: B50-3284663: Radio always sends onCheck event
			// ZK 10, we send event from client to Radiogroup directly.
//			final Radiogroup rg = getRadiogroup();
//			if (rg != null)
//				Events.postEvent(rg, evt);
		} else
			super.service(request, everError);
	}

	@Override
	public void onPageDetached(Page page) {
		super.onPageDetached(page);
		//B65-ZK-1768 remove the radio from the radiogroup in case it is an external radio
		final Radiogroup rg = getRadiogroup();
		if (rg != null) {
			rg.removeExternal(this);
			// ZK-5259: reset _attachExternal so that onPageAttached can re-add the radio
			_attachExternal = false;
			// B96-ZK-4784: should fix selectedIndex without adding callback to prevent memory leak
			rg.fixOnRemove(Radio.this);
		}
	}

	public void onPageAttached(Page newpage, Page oldpage) {
		super.onPageAttached(newpage, oldpage);
		Component rootParent = ComponentsCtrl.getRootParent();
		final Radiogroup rg = getRadiogroup();

		// ZK-3818: update selected index in the callback
		if (!_explictGroup) {
			_group = this.getRadiogroup();
		}
		// ZK-5259: re-add external radio to radiogroup after page attachment
		if (_explictGroup && rg != null && !_attachExternal) {
			final boolean selected = isSelected();
			rg.addExternal(this);
			_attachExternal = true;
			if (selected && !isSelected()) {
				setSelected(true);
			}
		}
		if (rg != null && rootParent instanceof ComponentCtrl) {
			((ComponentCtrl) rootParent).addCallback(AFTER_CHILD_ADDED, new Callback<Component>() {
				public void call(Component rootParent) {
					rg.fixOnAdd(Radio.this, false);
				}
			});
		}
	}

	public Object clone() {
		final Radio clone = (Radio) super.clone();
		if (!_explictGroup) {
			clone._group = null;
		}
		return clone;
	}
}
