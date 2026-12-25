/* Radio.ts

	Purpose:

	Description:

	History:
		Tue Dec 16 11:17:26     2008, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A radio button.
 *
 * Radio buttons without an ancestor {@link zul.wgt.Radiogroup} is considered
 * as the same group.
 * The nearest ancestor {@link zul.wgt.Radiogroup} is the group that the radio
 * belongs to. See also {@link getRadiogroup}.
 *
 * Event: `onCheck` is sent when a radio button is checked or unchecked by user;
 * the group gets the event too, as seen by its client-side listeners.
 */
@zk.WrapClass('zul.wgt.Radio')
export class Radio extends zul.wgt.Checkbox {
	/** @internal */
	_attachExternal?: boolean = undefined;
	/** @internal */
	_group?: zul.wgt.Radiogroup;

	/**
	 * Returns the {@link zul.wgt.Radiogroup} that this radio button belongs to.
	 * It is the nearest ancestor {@link zul.wgt.Radiogroup}.
	 * In other words, it searches up the parent, parent's parent
	 * and so on for any {@link zul.wgt.Radiogroup} instance.
	 * If found this radio belongs the found radiogroup.
	 * If not, this radio itself is a group.
	 * @param parent - the widget to start searching from, instead of the parent of
	 * this radio (used when the parent is about to change); the group set by
	 * {@link setRadiogroup} is ignored if given
	 * @returns the radio group, or `undefined` if there is none
	 */
	getRadiogroup(parent?: zk.Widget): zul.wgt.Radiogroup | undefined {
		if (!parent && this._group)
			return this._group;
		var wgt = parent ?? this.parent;
		for (; wgt; wgt = wgt.parent)
			if (wgt instanceof zul.wgt.Radiogroup) return wgt;
		return undefined;
	}

	/**
	 * Sets {@link zul.wgt.Radiogroup} that this radio button belongs to.
	 * The radio automatically belongs to the nearest ancestral radiogroup.
	 * Use this method only if the radio group is not one of its ancestors.
	 * @param radiogroup - the radio group (or its ID, for the stateless mode), or
	 * `undefined` to dis-associate
	 * @returns this widget
	 * @since 5.0.4
	 */
	setRadiogroup(radiogroup?: zul.wgt.Radiogroup | string): this {
		var old = this._group;
		// for stateless to support set radiogroup by id
		if (typeof radiogroup == 'string')
			radiogroup = zk.$<zul.wgt.Radiogroup>('$' + radiogroup);
		if (old !== radiogroup) {
			if (old && this._attachExternal) old._rmExtern(this);
			this._group = radiogroup;
			if (radiogroup && this.desktop) {
				radiogroup._addExtern(this);
				this._attachExternal = true;
			}
			this._fixName();
		}
		return this;
	}

	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		if (this._group && this.desktop && !this._attachExternal) {
			this._group._addExtern(this);
			this._attachExternal = true;
		}
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (this._group && this._attachExternal) {
			this._group._rmExtern(this);
			this._attachExternal = false;
		}
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Sets whether the radio is checked; if checked, the others in the same radio
	 * group ({@link zul.wgt.Radiogroup}) are unchecked and the selected index of the
	 * group is updated. The DOM is updated only if the state changes; `opts` is not
	 * used.
	 * @param checked - whether it is checked
	 * @param opts - not used
	 * @returns this widget
	 * @see isChecked
	 */
	override setChecked(checked: boolean, opts?: Record<string, boolean>): this {
		if (checked != this._checked) {
			this._checked = checked;
			var n = this.$n<HTMLInputElement>('real');
			if (n) {
				n.checked = checked || false;
				if (checked)
					jq(n).attr('checked', 'checked');
				else
					jq(n).removeAttr('checked');
				this.clearStateClassName_();
				jq(this.$n_()).addClass(this.getClassNameByState_());
				// Bug ZK-622
				if (!n.checked)
					jq(n).removeAttr('checked');

				var group = this.getRadiogroup();
				if (group) {
					// bug #1893575 : we have to clean all of the radio at the same group.
					if (checked) {
						for (var items = group.getItems(), i = items.length; i--;) {
							if (items[i] != this) {
								var item = items[i].$n<HTMLInputElement>('real');
								if (item) {
									item.checked = false;
									jq(item).removeAttr('checked');
								}
								items[i].clearStateClassName_();
								jq(items[i].$n()).addClass(this.$s(this.getMoldPrefix_() + 'off'));
								items[i]._checked = false;
							}
						}
					}
					group._fixSelectedIndex();
				}
			}
		}
		return this;
	}

	/**
	 * Sets whether it is selected.
	 *
	 * Don't override this. Override {@link setChecked} instead.
	 * It is the same as {@link setChecked}.
	 * @param selected - whether it is selected
	 * @param opts - see {@link setChecked}
	 * @returns this widget
	 * @see isSelected
	 */
	setSelected(selected: boolean, opts?: Record<string, boolean>): this {
		return this.setChecked(selected, opts);
	}

	/**
	 * Returns whether it is selected.
	 *
	 * Don't override this. Override {@link isChecked} instead.
	 * @returns whether it is selected
	 * @defaultValue `false`.
	 */
	isSelected(): boolean {
		return this.isChecked();
	}

	/**
	 * Returns the name of this radio button.
	 *
	 * Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 *
	 * It is readonly, and it is generated automatically
	 * to be the same as its group's name ({@link zul.wgt.Radiogroup.getName}), or
	 * its UUID if it has no group.
	 * @returns the name
	 */
	override getName(): string | undefined {
		var group = this.getRadiogroup();
		return group != null ? group.getName() : this.uuid;
	}

	/** @internal */
	_fixName(): void {
		var n = this.$n<HTMLInputElement>('real');
		if (n)
			n.name = this.getName()!;
	}

	/**
	 * Moves the radio from the group of the old parent to that of the new parent.
	 * @param newParent - the new parent, or `undefined` if it is removed
	 * @protected
	 */
	override beforeParentChanged_(newParent?: zk.Widget): void {
		var oldGroup = this.getRadiogroup(),
			newGroup = newParent ? this.getRadiogroup(newParent) : undefined;
		if (oldGroup != newGroup || !newParent) {
			if (oldGroup && oldGroup instanceof zul.wgt.Radiogroup) {
				oldGroup._fixOnRemove(this);
				if (this._attachExternal) {
					oldGroup._rmExtern(this);
					this._attachExternal = false;
				}
			}
			if (newGroup && newGroup instanceof zul.wgt.Radiogroup) {
				if (!this._attachExternal && newGroup == this._group) {
					newGroup._addExtern(this);
					this._attachExternal = true;
				}
				newGroup._fixOnAdd(this);
			}
		}
		super.beforeParentChanged_(newParent);
	}

	/**
	 * Sends `onCheck` to the server, and also fires it on the group at the client, so
	 * that the group's listeners (and its selected index) are up to date.
	 * @param checked - the new state
	 * @protected
	 */
	override fireOnCheck_(checked: boolean): void {
		// if Radiogroup listens to onCheck, we shall fire the event too.
		var group = this.getRadiogroup();
		this.fire('onCheck', checked);

		// send event to group at client instead of server side. in ZK 10 for stateless
		if (group) {
			group.fire('onCheck', checked);
		}
	}
}