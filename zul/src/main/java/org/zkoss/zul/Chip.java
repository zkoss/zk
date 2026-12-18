/* Chip.java

	Purpose:

	Description:

	History:
		Wed Apr 22 2026, Created by yuehfeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.ext.Disable;
import org.zkoss.zul.impl.LabelImageElement;
import org.zkoss.zul.impl.Utils;

/**
 * A small display-only label for a category, a status or a keyword, with an
 * optional icon, an optional close button and a color set by its severity
 * ({@link #setSeverity}). It cannot have children.
 *
 * <pre>{@code
 * <chip label="Approved" severity="success" rounded="true"/>
 * <chip label="Draft" closable="true"/>
 * }</pre>
 *
 * <p>Events: onClose, sent when the user clicks the close button; by default the
 * chip is removed ({@link #onClose}).
 *
 * <p>There is no attribute for the color. To use another color, override the
 * CSS custom properties of the chip in its {@code style} or a stylesheet. Their
 * names depend on the theme: {@code --zk-chip-bg}, {@code --zk-chip-border} and
 * {@code --zk-chip-color} in Marble, the default theme, for example
 * {@code style="--zk-chip-bg: #6366f1;"}; {@code --zk-chip-background-color},
 * {@code --zk-chip-border-color} and {@code --zk-chip-color} in IceBlue.
 *
 * <p>Default {@link #getZclass}: "z-chip".
 *
 * @author yuehfeng
 * @since 11.0.0
 */
public class Chip extends LabelImageElement implements Disable {
	private static final long serialVersionUID = -7935159928926565441L;
	static {
		addClientEvent(Chip.class, Events.ON_CLOSE, 0);
	}

	private static final String DEFAULT_SEVERITY = "info";
	private static final String DEFAULT_SIZE = "medium";

	private String _severity = DEFAULT_SEVERITY;
	private String _size = DEFAULT_SIZE;
	private boolean _rounded;
	private boolean _closable;
	private boolean _disabled;

	/**
	 * Constructs a chip with no label.
	 */
	public Chip() {
	}

	/**
	 * Constructs a chip with a label.
	 * @param label the label, see {@link #setLabel}
	 */
	public Chip(String label) {
		super(label);
	}

	/**
	 * Returns the severity, which sets the color of the chip: "info", "success",
	 * "warning", "error" or "neutral".
	 *
	 * <p>Default: "info".
	 * @return the severity
	 */
	public String getSeverity() {
		return _severity;
	}

	/**
	 * Sets the severity, which sets the color of the chip.
	 * @param severity one of "info", "success", "warning", "error" and "neutral";
	 * null is the same as "info"
	 * @throws WrongValueException if severity is not null and not one of the
	 * values above
	 * @see #getSeverity
	 */
	public void setSeverity(String severity) throws WrongValueException {
		severity = Utils.checkEnum(severity, DEFAULT_SEVERITY,
				"severity must be info/success/warning/error/neutral: ",
				"info", "success", "warning", "error", "neutral");
		if (!Objects.equals(_severity, severity)) {
			_severity = severity;
			smartUpdate("severity", _severity);
		}
	}

	/**
	 * Returns the size of the chip: "medium", or "small", which is shorter and
	 * uses a smaller font, for dense layouts.
	 *
	 * <p>Default: "medium".
	 * @return the size
	 */
	public String getSize() {
		return _size;
	}

	/**
	 * Sets the size of the chip.
	 * @param size "small" or "medium"; null is the same as "medium"
	 * @throws WrongValueException if size is not null and not one of the values
	 * above
	 * @see #getSize
	 */
	public void setSize(String size) throws WrongValueException {
		size = Utils.checkEnum(size, DEFAULT_SIZE, "size must be small or medium: ", "small", "medium");
		if (!Objects.equals(_size, size)) {
			_size = size;
			smartUpdate("size", _size);
		}
	}

	/**
	 * Returns whether this chip is disabled: it is shown faded, its close button
	 * is disabled, and {@link #onClose} does not remove it.
	 *
	 * <p>Default: false.
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Sets whether this chip is disabled.
	 * @param disabled whether to disable the chip
	 * @see #isDisabled
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", _disabled);
		}
	}

	/**
	 * Returns whether this chip has fully rounded ends (pill-shaped).
	 *
	 * <p>Default: false.
	 * @return whether the chip has fully rounded ends
	 */
	public boolean isRounded() {
		return _rounded;
	}

	/**
	 * Sets whether this chip has fully rounded ends (pill-shaped).
	 * @param rounded whether to round the chip
	 * @see #isRounded
	 */
	public void setRounded(boolean rounded) {
		if (_rounded != rounded) {
			_rounded = rounded;
			smartUpdate("rounded", _rounded);
		}
	}

	/**
	 * Returns whether this chip shows a close button, which sends onClose when
	 * clicked.
	 *
	 * <p>Default: false.
	 * @return whether the close button is shown
	 */
	public boolean isClosable() {
		return _closable;
	}

	/**
	 * Sets whether this chip shows a close button.
	 * @param closable whether to show the close button
	 * @see #isClosable
	 */
	public void setClosable(boolean closable) {
		if (_closable != closable) {
			_closable = closable;
			smartUpdate("closable", _closable);
		}
	}

	@Override
	public String getZclass() {
		return _zclass == null ? "z-chip" : _zclass;
	}

	@Override
	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (!"info".equals(_severity))
			render(renderer, "severity", _severity);
		if (!"medium".equals(_size))
			render(renderer, "size", _size);
		if (_rounded)
			render(renderer, "rounded", _rounded);
		if (_closable)
			render(renderer, "closable", _closable);
		if (_disabled)
			render(renderer, "disabled", _disabled);
	}

	/**
	 * Handles the onClose event, sent when the user clicks the close button:
	 * detaches this chip, unless it is disabled ({@link #isDisabled}).
	 *
	 * <p>To keep the chip, override this method, or stop the propagation of the
	 * event in an onClose listener ({@code event.stopPropagation()}): a listener
	 * runs before this method, which is then skipped.
	 * @since 11.0.0
	 */
	public void onClose() {
		// The close button is rendered disabled client-side, but a
		// hand-crafted onClose AU request could still reach here; the server
		// must not trust the client's disabled enforcement.
		if (isDisabled())
			return;
		detach();
	}

	/**
	 * Returns false: a chip cannot have children.
	 */
	@Override
	public boolean isChildable() {
		return false;
	}
}
