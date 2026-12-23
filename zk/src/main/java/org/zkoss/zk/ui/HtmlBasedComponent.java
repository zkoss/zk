/* HtmlBasedComponent.java

	Purpose:

	Description:

	History:
		Sat Dec 31 12:30:18     2005, Created by tomyeh

Copyright (C) 2004 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.util.HashMap;
import java.util.Objects;
import java.util.Set;

import org.zkoss.lang.Strings;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.out.AuFocus;
import org.zkoss.zk.ui.event.AfterSizeEvent;
import org.zkoss.zk.ui.event.DropEvent;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.KeyEvent;
import org.zkoss.zk.ui.event.MouseEvent;
import org.zkoss.zk.ui.event.MoveEvent;
import org.zkoss.zk.ui.event.SizeEvent;
import org.zkoss.zk.ui.event.SwipeEvent;
import org.zkoss.zk.ui.event.ZIndexEvent;
import org.zkoss.zk.ui.ext.DragControl;
import org.zkoss.zk.ui.ext.render.PrologAllowed;
import org.zkoss.zk.ui.impl.Utils;
import org.zkoss.zk.ui.sys.IntPropertyAccess;
import org.zkoss.zk.ui.sys.IntegerPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;

/**
 * A skeletal implementation of HTML based components.
 * It implements the properties and events common to components rendered as HTML elements.
 *
 * <p>Events:<br>
 * onClick, onDoubleClick, onRightClick, onDrop, onMouseOver, onMouseOut,
 * onOK, onCancel, onCtrlKey, onSwipe and onAfterSize.
 *
 * <p>It supports
 * <ul>
 * <li>{@link #getSclass}, {@link #getZclass} and {@link #getStyle}</li>
 * <li>{@link #getWidth}, {@link #getHeight}, {@link #getHflex}, {@link #getVflex},
 * {@link #getLeft}, {@link #getTop} and {@link #getZIndex}</li>
 * <li>{@link #getTooltiptext}, {@link #getDraggable}, {@link #getDroppable},
 * {@link #getTabindex} and {@link #getClientAction}</li>
 * <li>{@link #focus}</li>
 * </ul>
 *
 * @author tomyeh
 * @since 5.0.0 supports onOK event.
 * @since 5.0.0 supports onCancel event.
 * @since 5.0.0 supports onCtrlKey event.
 * @since 6.5.0 supports onSwipe event for tablet.
 */
public abstract class HtmlBasedComponent extends AbstractComponent {
	private static final Set<String> SKELETON_MODES = Set.of("rect", "circle", "text");

	/** The ZK CSS class. */
	protected String _zclass;
	/** The prolog content that shall be generated before real content. */
	private String _prolog;
	/** AuxInfo: use a class (rather than multiple member) to save footprint */
	private AuxInfo _auxinf;

	static {
		addClientEvent(HtmlBasedComponent.class, Events.ON_CLICK, 0);
		addClientEvent(HtmlBasedComponent.class, Events.ON_DOUBLE_CLICK, 0);
		addClientEvent(HtmlBasedComponent.class, Events.ON_RIGHT_CLICK, 0);
		addClientEvent(HtmlBasedComponent.class, Events.ON_OK, 0);
		addClientEvent(HtmlBasedComponent.class, Events.ON_CANCEL, 0);
		addClientEvent(HtmlBasedComponent.class, Events.ON_CTRL_KEY, 0);
		addClientEvent(HtmlBasedComponent.class, Events.ON_DROP, 0);
		addClientEvent(HtmlBasedComponent.class, Events.ON_MOUSE_OVER, 0); //not to use CE_DUPLICATE_IGNORE since there is an order issue
		addClientEvent(HtmlBasedComponent.class, Events.ON_MOUSE_OUT, 0);
		addClientEvent(HtmlBasedComponent.class, Events.ON_SWIPE, CE_DUPLICATE_IGNORE);
		addClientEvent(HtmlBasedComponent.class, Events.ON_AFTER_SIZE, CE_DUPLICATE_IGNORE);
	}

	/** Constructs a component. */
	protected HtmlBasedComponent() {
	}

	/** Returns the left position, such as {@code "10px"}.
	 * <p>Default: null.
	 * @return the left position, or null if not set
	 */
	public String getLeft() {
		return _auxinf != null ? _auxinf.left : null;
	}

	/** Sets the left position.
	 * <p>To specify {@code right}, use {@link #setStyle} instead,
	 * for example, {@code setStyle("right: 0px")}.
	 * @param left the left position, including the unit such as {@code px}, {@code pt} or {@code %}.
	 * @see #getLeft
	 */
	public void setLeft(String left) {
		if (!Objects.equals(_auxinf != null ? _auxinf.left : null, left)) {
			initAuxInfo0().left = left;
			smartUpdate("left", left);
		}
	}

	/** Returns the top position, such as {@code "10px"}.
	 * <p>Default: null.
	 * @return the top position, or null if not set
	 */
	public String getTop() {
		return _auxinf != null ? _auxinf.top : null;
	}

	/** Sets the top position.
	 * <p>To specify {@code bottom}, use {@link #setStyle} instead,
	 * for example, {@code setStyle("bottom: 0px")}.
	 * @param top the top position, including the unit such as {@code px}, {@code pt} or {@code %}.
	 * @see #getTop
	 */
	public void setTop(String top) {
		if (!Objects.equals(_auxinf != null ? _auxinf.top : null, top)) {
			initAuxInfo0().top = top;
			smartUpdate("top", top);
		}
	}

	/** Returns the Z index.
	 * <p>Default: -1 (the system default is used).
	 * @return the Z index, or -1 if the system default is used
	 */
	public int getZIndex() {
		return _auxinf != null ? _auxinf.zIndex : -1;
	}

	/** Sets the Z index.
	 * @param zIndex the Z index; a value less than -1 is treated as -1,
	 * and a negative value means the system default.
	 * @see #getZIndex
	 */
	public void setZIndex(int zIndex) {
		if (zIndex < -1)
			zIndex = -1;
		if ((_auxinf != null ? _auxinf.zIndex : -1) != zIndex) {
			initAuxInfo0().zIndex = zIndex;
			if (zIndex < 0)
				smartUpdate("zIndex", (Object) null);
			else
				smartUpdate("zIndex", zIndex);
		}
	}

	/** Returns the Z index.
	 * It is the same as {@link #getZIndex}.
	 * @return the Z index, or -1 if the system default is used
	 * @since 3.5.2
	 */
	public int getZindex() {
		return getZIndex();
	}

	/** Sets the Z index.
	 * It is the same as {@link #setZIndex}.
	 * @param zIndex the Z index
	 * @since 3.5.2
	 */
	public void setZindex(int zIndex) {
		setZIndex(zIndex);
	}

	/** Returns the height, such as {@code "100px"}. If null, the best fit is used.
	 * <p>Default: null.
	 * @return the height, or null if not set (the best fit)
	 * @see #getVflex
	 */
	public String getHeight() {
		return _auxinf != null ? _auxinf.height : null;
	}

	/** Sets the height.
	 * @param height the height; null or an empty string means the best fit
	 * @throws UiException if {@link #getVflex} is set to a value other than {@code "min"}
	 * and height is not null (an empty string included)
	 * @see #getHeight
	 */
	public void setHeight(String height) {
		if (getVflex() != null && !(height == null || getVflex().equals("min"))) {
			throw new UiException("Not allowed to set vflex and height at the same time except vflex=\"min\"");
		}
		setHeight0(height);
	}

	/**
	 * Internal use only.
	 * Sets the height without checking {@link #getVflex}.
	 * @param height the height; an empty string is treated as null
	 */
	protected void setHeight0(String height) {
		if (height != null && height.length() == 0)
			height = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.height : null, height)) {
			initAuxInfo0().height = height;
			smartUpdate("height", height);
		}
	}

	/** Returns the width, such as {@code "100px"}. If null, the best fit is used.
	 * <p>Default: null.
	 * @return the width, or null if not set (the best fit)
	 * @see #getHflex
	 */
	public String getWidth() {
		return _auxinf != null ? _auxinf.width : null;
	}

	/** Sets the width.
	 * @param width the width; null or an empty string means the best fit
	 * @throws UiException if {@link #getHflex} is set to a value other than {@code "min"}
	 * and width is not null (an empty string included)
	 * @see #getWidth
	 * @see #setWidthDirectly
	 * @see #disableClientUpdate
	 */
	public void setWidth(String width) {
		if (getHflex() != null && !(width == null || getHflex().equals("min"))) {
			throw new UiException("Not allowed to set hflex and width at the same time except hflex=\"min\"");
		}
		setWidth0(width);
	}

	/**
	 * Internal use only.
	 * Sets the width without checking {@link #getHflex}.
	 * @param width the width; an empty string is treated as null
	 */
	protected void setWidth0(String width) {
		if (width != null && width.length() == 0)
			width = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.width : null, width)) {
			initAuxInfo0().width = width;
			smartUpdate("width", width);
		}
	}

	/** Sets the width directly without sending it back to the client
	 * (no smart update). It is used when the client has already changed the value.
	 * @param width the width to store as is
	 * @since 5.0.4
	 */
	protected void setWidthDirectly(String width) {
		initAuxInfo0().width = width;
	}

	/** Sets the height directly without sending it back to the client
	 * (no smart update). It is used when the client has already changed the value.
	 * @param height the height to store as is
	 * @since 5.0.4
	 */
	protected void setHeightDirectly(String height) {
		initAuxInfo0().height = height;
	}

	/** Sets the left directly without sending it back to the client
	 * (no smart update). It is used when the client has already changed the value.
	 * @param left the left position to store as is
	 * @since 5.0.4
	 */
	protected void setLeftDirectly(String left) {
		initAuxInfo0().left = left;
	}

	/** Sets the top directly without sending it back to the client
	 * (no smart update). It is used when the client has already changed the value.
	 * @param top the top position to store as is
	 * @since 5.0.4
	 */
	protected void setTopDirectly(String top) {
		initAuxInfo0().top = top;
	}

	/** Sets the z-index directly without sending it back to the client
	 * (no smart update). It is used when the client has already changed the value.
	 * @param zIndex the Z index to store as is
	 * @since 5.0.4
	 */
	protected void setZIndexDirectly(int zIndex) {
		initAuxInfo0().zIndex = zIndex;
	}

	/** Sets the hflex directly without sending it back to the client
	 * (no smart update). It is used when the client has already changed the value.
	 * @param hflex the horizontal flex hint to store as is
	 * @since 5.0.6
	 */
	protected void setHflexDirectly(String hflex) {
		initAuxInfo0().hflex = hflex;
	}

	/** Sets the vflex directly without sending it back to the client
	 * (no smart update). It is used when the client has already changed the value.
	 * @param vflex the vertical flex hint to store as is
	 * @since 8.0.1
	 */
	protected void setVflexDirectly(String vflex) {
		initAuxInfo0().vflex = vflex;
	}

	/** Returns the text shown as the tooltip.
	 * <p>Default: null.
	 * @return the tooltip text, or null if not set
	 */
	public String getTooltiptext() {
		return _auxinf != null ? _auxinf.tooltiptext : null;
	}

	/** Sets the text shown as the tooltip.
	 * @param tooltiptext the tooltip text; an empty string is treated as null
	 * @see #getTooltiptext
	 */
	public void setTooltiptext(String tooltiptext) {
		if (tooltiptext != null && tooltiptext.length() == 0)
			tooltiptext = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.tooltiptext : null, tooltiptext)) {
			initAuxInfo0().tooltiptext = tooltiptext;
			smartUpdate("tooltiptext", tooltiptext);
		}
	}

	/**
	  * Returns the ZK CSS class of this component.
	  * It usually depends on the mold ({@link #getMold()}).
	  *
	  * <p>Default: null in HtmlBasedComponent; a subclass usually overrides it to return
	  * its own default ZK CSS class, such as {@code "z-button"}, when none is set.
	  *
	  * <p>{@link #setZclass} replaces the default style of a component
	  * completely: the default style is associated with the default value of
	  * {@link #getZclass}, so once it is changed, the default style is not applied at all.
	  * To make a small adjustment, use {@link #setSclass} instead.
	  *
	  * @return the ZK CSS class; null by default in this class
	  * @since 3.5.1
	  * @see #getSclass
	  */
	public String getZclass() {
		return _zclass;
	}

	/**
	 * Sets the ZK CSS class of this component.
	 *
	 * @param zclass the CSS class applied to the whole widget; an empty string is treated as null
	 * @since 3.5.0
	 * @see #setSclass
	 * @see #getZclass
	 */
	public void setZclass(String zclass) {
		if (zclass != null && zclass.length() == 0)
			zclass = null;
		if (!Objects.equals(_zclass, zclass)) {
			_zclass = zclass;
			smartUpdate("zclass", _zclass);
		}
	}

	/** Returns the CSS class(es).
	 *
	 * <p>Default: null.
	 *
	 * <p>The default style of a ZK component does not depend on
	 * {@link #getSclass}; {@link #setSclass} is for small adjustments,
	 * such as changing the font size. The default style is still applied
	 * after you change {@link #getSclass}, unless your CSS overrides it.
	 * To replace the default style completely, use {@link #setZclass} instead.
	 *
	 * @return the CSS class(es), or null if not set
	 * @see #getZclass
	 */
	public String getSclass() {
		return _auxinf != null ? _auxinf.sclass : null;
	}

	/** Sets the CSS class(es).
	 *
	 * @param sclass one or more space-separated CSS classes; an empty string is treated as null
	 * @see #getSclass
	 * @see #setZclass
	 */
	public void setSclass(String sclass) {
		if (sclass != null && sclass.length() == 0)
			sclass = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.sclass : null, sclass)) {
			initAuxInfo0().sclass = sclass;
			smartUpdate("sclass", sclass);
		}
	}

	/** Sets the CSS class(es). It is the same as {@link #setSclass};
	 * it is provided for XUL compatibility, despite the name's clash with Java's class.
	 * @param sclass one or more space-separated CSS classes
	 */
	public void setClass(String sclass) {
		setSclass(sclass);
	}

	/** Adds the CSS class(es) to {@link #getSclass}, skipping each class the component already has.
	 *
	 * @param cssClass one or more space-separated CSS classes to add; null or empty does nothing
	 * @since 8.6.1
	 */
	public void addSclass(String cssClass) {
		if (!Strings.isEmpty(cssClass)) {
			String sclass = getSclass();
			if (sclass == null) {
				setSclass(cssClass);
			} else {
				String[] input = cssClass.split(" ");
				StringBuilder stringBuilder = new StringBuilder(sclass);
				String cur = " " + sclass + " ";
				for (String inputClass : input) {
					if (!cur.contains(" " + inputClass + " ")) {
						stringBuilder.append(" ").append(inputClass);
					}
				}
				setSclass(stringBuilder.toString());
			}
		}
	}

	/** Removes the CSS class(es) from {@link #getSclass}.
	 * A class the component does not have is ignored.
	 *
	 * @param cssClass one or more space-separated CSS classes to remove
	 * @since 8.6.1
	 */
	public void removeSclass(String cssClass) {
		String sclass = getSclass();
		if (sclass != null) {
			String[] input = cssClass.split(" ");
			String cur = " " + sclass + " ";
			for (String inputClass : input) {
				String curInput = " " + inputClass + " ";
				if (cur.contains(curInput)) {
					cur = cur.replace(curInput, " ");
				}
			}
			setSclass(cur.trim());
		}
	}

	/** Removes all CSS classes from {@link #getSclass}, i.e., sets it to null.
	 *
	 * @since 8.6.1
	 */
	public void removeSclass() {
		setSclass("");
	}

	/** Returns the CSS style.
	 * <p>Default: null.
	 * @return the CSS style, or null if not set
	 */
	public String getStyle() {
		return _auxinf != null ? _auxinf.style : null;
	}

	/** Sets the CSS style.
	 * @param style the inline CSS style; an empty string is treated as null
	 * @see #getStyle
	 */
	public void setStyle(String style) {
		if (style != null && style.length() == 0)
			style = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.style : null, style)) {
			initAuxInfo0().style = style;
			smartUpdate("style", style);
		}
	}

	/** Sets whether this component is draggable ("true" or "false"),
	 * or the identifier of its draggable type.
	 *
	 * <p>The simplest way to make a component draggable is to set
	 * this attribute to "true". To disable it, set it to "false".
	 *
	 * <p>If there are several types of draggable objects, you can
	 * assign an identifier to each type, and list the accepted identifiers
	 * in {@link #setDroppable} of the drop targets.
	 * The identifier can be anything but empty.
	 *
	 * @param draggable "false" or "" to denote non-draggable; "true" for draggable
	 * with an anonymous identifier; any other value for the identifier of a draggable type.
	 * null means the default, which is draggable if the parent is a {@link DragControl},
	 * and non-draggable otherwise.
	 * @see #getDraggable
	 */
	public void setDraggable(String draggable) {
		if (draggable != null && draggable.length() == 0) //empty means false (but not null)
			draggable = "false";

		if (!Objects.equals(_auxinf != null ? _auxinf.draggable : null, draggable)) {
			initAuxInfo0().draggable = draggable;
			smartUpdate("draggable", draggable); //getDraggable is final
		}
	}

	/** Returns the identifier of the draggable type, "true" if draggable with an anonymous
	 * identifier, or "false" if not draggable (never null nor empty).
	 * <p>Default: "true" if the parent is a {@link DragControl}; "false" otherwise.
	 * @return the draggable type identifier, "true" for an anonymous one, or "false"
	 * if not draggable; never null
	 */
	public String getDraggable() {
		return _auxinf != null && _auxinf.draggable != null ? _auxinf.draggable
				: getParent() instanceof DragControl ? "true" : "false";
	}

	/** Sets whether this component is droppable ("true" or "false"),
	 * or the list of draggable types that can be dropped on this component.
	 *
	 * <p>The simplest way to make a component droppable is to set
	 * this attribute to "true". To disable it, set it to "false".
	 *
	 * <p>If there are several types of draggable objects and this
	 * component accepts only some of them, assign the comma-separated
	 * identifiers it accepts. For example, if this component accepts
	 * dg1 and dg2, assign "dg1, dg2".
	 *
	 * @param droppable "false", null or "" to denote non-droppable;
	 * "true" to accept any draggable type; a comma-separated list of the
	 * identifiers of the draggable types this component accepts.
	 * @see #getDroppable
	 * @see #setDraggable
	 */
	public void setDroppable(String droppable) {
		if (droppable != null && (droppable.length() == 0 || "false".equals(droppable)))
			droppable = null;

		if (!Objects.equals(_auxinf != null ? _auxinf.droppable : null, droppable)) {
			initAuxInfo0().droppable = droppable;
			smartUpdate("droppable", droppable);
		}
	}

	/** Returns "true" if any draggable type can be dropped, the comma-separated identifiers
	 * of the accepted draggable types, or "false" if not droppable (never null nor empty).
	 * <p>Default: "false".
	 * @return "true", the accepted draggable types, or "false"; never null
	 */
	public String getDroppable() {
		return _auxinf != null && _auxinf.droppable != null ? _auxinf.droppable : "false";
	}

	/** Sets the focus to this component at the client. If the widget does not accept
	 * the focus, this method has no effect.
	 */
	public void focus() {
		response(new AuFocus(this));
	}

	/** Sets the focus to this component.
	 * It is the same as {@link #focus}, but lets ZUML set the focus
	 * to a particular component, for example:
	 *
	 * <pre>{@code <textbox focus="true"/>}</pre>
	 *
	 * @param focus whether to set focus. If false, this method has no effect.
	 * @since 3.0.5
	 */
	public void setFocus(boolean focus) {
		if (focus)
			focus();
	}

	/**
	 * Sets the vertical flex hint of this component.
	 * <p>A number flex indicates how this component's container distributes
	 * the remaining empty space among its children vertically. Flexible components
	 * grow and shrink to fit their given space. Components with larger flex values
	 * are made larger than those with smaller values, at the ratio determined by
	 * all flexible components. The actual flex value matters only if there are
	 * other flexible components in the same container: once the default sizes of
	 * the components in a container are calculated, the remaining space is divided
	 * among the flexible components according to their flex ratios.
	 * <p>A negative value, 0 or "false" has the same effect as not specifying flex at all.
	 * "true" has the same effect as 1.
	 * <p>The special hint {@code "min"} gives this component the minimum space
	 * that encloses all of its children, i.e., it grows and shrinks to fit its children.
	 *
	 * @param flex the vertical flex hint; an empty string is treated as null
	 * @throws UiException if {@link #getHeight} is set and flex is neither null nor {@code "min"} (an empty string included)
	 * @since 5.0.0
	 * @see #setHflex
	 * @see #getVflex
	 */
	public void setVflex(String flex) {
		if (getHeight() != null && !(flex == null || "min".equals(flex))) {
			throw new UiException("Not allowed to set vflex and height at the same time except vflex=\"min\"");
		}
		setVflex0(flex);
	}

	/**
	 * Internal use only.
	 * Sets the vertical flex hint without checking {@link #getHeight}.
	 * @param flex the vertical flex hint; an empty string is treated as null
	 */
	protected void setVflex0(String flex) {
		if (flex != null && flex.length() == 0)
			flex = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.vflex : null, flex)) {
			initAuxInfo0().vflex = flex;
			smartUpdate("vflex", flex);
		}
	}

	/**
	 * Returns the vertical flex hint of this component.
	 * <p>Default: null.
	 * @return the vertical flex hint, or null if not set
	 * @since 5.0.0
	 * @see #setVflex
	 */
	public String getVflex() {
		return _auxinf != null ? _auxinf.vflex : null;
	}

	/**
	 * Sets the horizontal flex hint of this component.
	 * <p>A number flex indicates how this component's container distributes
	 * the remaining empty space among its children horizontally. Flexible components
	 * grow and shrink to fit their given space. Components with larger flex values
	 * are made larger than those with smaller values, at the ratio determined by
	 * all flexible components. The actual flex value matters only if there are
	 * other flexible components in the same container: once the default sizes of
	 * the components in a container are calculated, the remaining space is divided
	 * among the flexible components according to their flex ratios.
	 * <p>A negative value, 0 or "false" has the same effect as not specifying flex at all.
	 * "true" has the same effect as 1.
	 * <p>The special hint {@code "min"} gives this component the minimum space
	 * that encloses all of its children, i.e., it grows and shrinks to fit its children.
	 *
	 * @param flex the horizontal flex hint; an empty string is treated as null
	 * @throws UiException if {@link #getWidth} is set and flex is neither null nor {@code "min"} (an empty string included)
	 * @since 5.0.0
	 * @see #setVflex
	 * @see #getHflex
	 */
	public void setHflex(String flex) {
		if (getWidth() != null && !(flex == null || "min".equals(flex))) {
			throw new UiException("Not allowed to set hflex and width at the same time except hflex=\"min\"");
		}
		setHflex0(flex);
	}

	/**
	 * Internal use only.
	 * Sets the horizontal flex hint without checking {@link #getWidth}.
	 * @param flex the horizontal flex hint; an empty string is treated as null
	 */
	protected void setHflex0(String flex) {
		if (flex != null && flex.length() == 0)
			flex = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.hflex : null, flex)) {
			initAuxInfo0().hflex = flex;
			smartUpdate("hflex", flex);
		}
	}

	/**
	 * Returns the horizontal flex hint of this component.
	 * <p>Default: null.
	 * @return the horizontal flex hint, or null if not set
	 * @since 5.0.0
	 * @see #setHflex
	 */
	public String getHflex() {
		return _auxinf != null ? _auxinf.hflex : null;
	}

	/** Returns the number of milliseconds to wait before rendering this component
	 * at the client.
	 * <p>Default: -1 (do not wait).
	 * @return the delay in milliseconds, or -1 if not set
	 * @since 5.0.2
	 * @see #setRenderdefer
	 */
	public int getRenderdefer() {
		return _auxinf != null ? _auxinf.renderdefer : -1;
	}

	/** Sets the number of milliseconds to wait before rendering this component
	 * at the client.
	 *
	 * <p>It is useful for a sophisticated page that takes long to render
	 * at a slow client: a positive delay lets the other parts of the UI
	 * appear earlier. The render-deferred widget is styled by the CSS class
	 * {@code z-renderdefer}.
	 *
	 * <p>It has no effect if the component has been rendered at the client.
	 * @param ms the time to wait in milliseconds before rendering; 0 or a
	 * negative value means not to wait.
	 * @since 5.0.2
	 * @see #getRenderdefer
	 */
	public void setRenderdefer(int ms) {
		initAuxInfo0().renderdefer = ms;
	}

	/** Returns the client-side action (CSA).
	 * It is the same as {@link #getClientAction}.
	 * @return the client-side action, or null if none
	 * @since 5.0.6
	 * @deprecated As of release 10.0.0, use {@link #getClientAction()} instead.
	 */
	@Deprecated
	public String getAction() {
		return getClientAction();
	}
	/** Returns the client-side action (CSA).
	 * <p>Default: null (no CSA at all).
	 * @return the client-side action, or null if none
	 * @since 10.0.0
	 * @see #setClientAction
	 */
	public String getClientAction() {
		return _auxinf != null ? _auxinf.action : null;
	}

	/** Sets the client-side action (CSA).
	 * It is the same as {@link #setClientAction}.
	 * @param action the client-side action
	 * @since 5.0.6
	 * @deprecated As of release 10.0.0, use {@link #setClientAction(String)} instead.
	 */
	@Deprecated
	public void setAction(String action) {
		setClientAction(action);
	}

	/** Sets the client-side action (CSA).
	 * <p>The format is {@code action1: action-effect1; action2: action-effect2}.
	 *
	 * <p>The supported actions are {@code show} and {@code hide}, called when
	 * the widget becomes visible (show) and invisible (hide).
	 * The action effect ({@code action-effect1}) is the name of a method
	 * of the client-side {@code zk.eff.Actions}, such as
	 * {@code show: slideDown; hide: slideUp}. Options can be passed to an effect,
	 * such as {@code show: slideDown({duration:1000})}.
	 * <p>Security: the action is not encoded and may embed JavaScript.
	 * If users can specify the action, you have to encode it.
	 * @param action the client-side action; an empty string is treated as null
	 * @since 10.0.0
	 * @see #getClientAction
	 */
	public void setClientAction(String action) {
		if (action != null && action.length() == 0)
			action = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.action : null, action)) {
			initAuxInfo0().action = action;
			smartUpdate("action", action);
		}
	}

	/** Returns the tab order of this component.
	 * <p>Default: 0. Use {@link #getTabindexInteger} to tell an unset tab order
	 * (null) from 0.
	 * @return the tab order, or 0 if not set
	 * @see #getTabindexInteger
	 */
	public int getTabindex() {
		return (_auxinf != null && _auxinf.tabindex != null) ? _auxinf.tabindex : 0;
	}

	/**
	 * Returns the tab order of this component, or null if not set.
	 * <p>Default: null.
	 * @return the tab order, or null if not set
	 * @since 8.0.2
	 * @see #getTabindex
	 */
	public Integer getTabindexInteger() {
		return (_auxinf != null && _auxinf.tabindex != null) ? _auxinf.tabindex : null;
	}

	/** Sets the tab order of this component.
	 * @param tabindex the tab order
	 * @see #getTabindex
	 */
	public void setTabindex(int tabindex) throws WrongValueException {
		setTabindex((Integer) tabindex);
	}

	/**
	 * Sets the tab order of this component.
	 * @param tabindex the tab order; null removes the tabindex attribute
	 * @see #getTabindexInteger
	 */
	public void setTabindex(Integer tabindex) {
		if (!Objects.equals((_auxinf != null ? _auxinf.tabindex : null),
				tabindex)) {
			initAuxInfo0().tabindex = tabindex;
			smartUpdate("tabindex", tabindex);
		}
	}

	/** Returns the skeleton placeholder mode, or null when skeleton mode is off.
	 * <p>Default: null.
	 * @return the skeleton mode, or null if skeleton mode is off
	 * @since 11.0.0
	 */
	public String getSkeleton() {
		return _auxinf != null ? _auxinf.skeleton : null;
	}

	/** Sets the skeleton placeholder mode. When non-null, the component is rendered
	 * as a muted, animated placeholder block of the given shape until skeleton mode
	 * is cleared.
	 * <p>The animated placeholder is drawn by ZK PE (zkex); on CE the value is
	 * stored and sent to the client, but no placeholder is rendered.
	 * @param skeleton one of "rect", "circle", "text" (case-sensitive); null or an
	 * empty string disables skeleton mode.
	 * @throws WrongValueException if skeleton is not one of the values above
	 * @since 11.0.0
	 * @see #getSkeleton
	 */
	public void setSkeleton(String skeleton) throws WrongValueException {
		if (skeleton != null && skeleton.length() == 0)
			skeleton = null; //empty means off, consistent with the other string setters
		if (skeleton != null) {
			if (!SKELETON_MODES.contains(skeleton))
				throw new WrongValueException(
						"skeleton must be one of \"rect\", \"circle\", \"text\", or null (case-sensitive); got: \""
								+ skeleton + "\"");
		}
		if (!Objects.equals((_auxinf != null ? _auxinf.skeleton : null), skeleton)) {
			initAuxInfo0().skeleton = skeleton;
			smartUpdate("skeleton", skeleton);
		}
	}

	/**
	 * Returns whether CSS flexbox is used to implement hflex and vflex.
	 * <p>In HtmlBasedComponent, it tests the {@code org.zkoss.zul.css.flex} attribute, looked
	 * up in this component, its ancestors and the page, desktop, session and application
	 * scopes, then in the library property of the same name, and returns true if none is
	 * set. A subclass may override it; one that does not use CSS flexbox returns false.
	 * @return true if CSS flexbox is used to implement hflex and vflex
	 */
	public boolean evalCSSFlex() {
		return Utils.testAttribute(this, "org.zkoss.zul.css.flex", true, true);
	}

	/** Renders the properties of this component, excluding the enclosing
	 * tags and children.
	 *
	 * <p>It renders the properties declared in this class; a derived class
	 * overrides it to render its own properties, calling the super method first.
	 * @since 5.0.0
	 */
	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (_auxinf != null) {
			render(renderer, "width", _auxinf.width);
			render(renderer, "height", _auxinf.height);
			render(renderer, "left", _auxinf.left);
			render(renderer, "top", _auxinf.top);
			render(renderer, "vflex", _auxinf.vflex);
			render(renderer, "hflex", _auxinf.hflex);
			render(renderer, "sclass", _auxinf.sclass);
			render(renderer, "style", _auxinf.style);
			render(renderer, "tooltiptext", _auxinf.tooltiptext);

			if (_auxinf.zIndex >= 0)
				renderer.render("zIndex", _auxinf.zIndex);
			if (_auxinf.renderdefer >= 0)
				renderer.render("renderdefer", _auxinf.renderdefer);
			if (_auxinf.tabindex != null)
				renderer.render("tabindex", _auxinf.tabindex);

			final String draggable = _auxinf.draggable;
			if (draggable != null && (getParent() instanceof DragControl || !draggable.equals("false")))
				render(renderer, "draggable", draggable);

			render(renderer, "droppable", _auxinf.droppable);
			render(renderer, "action", _auxinf.action);
			render(renderer, "skeleton", _auxinf.skeleton);
		}

		render(renderer, "zclass", _zclass);
		render(renderer, "prolog", _prolog);
		if (!evalCSSFlex())
			renderer.render("cssflex", false);
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(20);

	static {
		_properties.put("prolog", new StringPropertyAccess() {
			public void setValue(Component cmp, String prolog) {
				((HtmlBasedComponent) cmp)._prolog = prolog;
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp)._prolog;
			}
		});
		_properties.put("width", new StringPropertyAccess() {
			public void setValue(Component cmp, String width) {
				((HtmlBasedComponent) cmp).setWidth(width);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getWidth();
			}
		});
		_properties.put("height", new StringPropertyAccess() {
			public void setValue(Component cmp, String height) {
				((HtmlBasedComponent) cmp).setHeight(height);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getHeight();
			}
		});
		_properties.put("sclass", new StringPropertyAccess() {
			public void setValue(Component cmp, String sclass) {
				((HtmlBasedComponent) cmp).setSclass(sclass);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getSclass();
			}
		});
		_properties.put("zclass", new StringPropertyAccess() {
			public void setValue(Component cmp, String zclass) {
				((HtmlBasedComponent) cmp).setZclass(zclass);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getZclass();
			}
		});
		_properties.put("style", new StringPropertyAccess() {
			public void setValue(Component cmp, String style) {
				((HtmlBasedComponent) cmp).setStyle(style);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getStyle();
			}
		});
		_properties.put("left", new StringPropertyAccess() {
			public void setValue(Component cmp, String left) {
				((HtmlBasedComponent) cmp).setLeft(left);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getLeft();
			}
		});
		_properties.put("top", new StringPropertyAccess() {
			public void setValue(Component cmp, String top) {
				((HtmlBasedComponent) cmp).setTop(top);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getTop();
			}
		});
		_properties.put("draggable", new StringPropertyAccess() {
			public void setValue(Component cmp, String draggable) {
				((HtmlBasedComponent) cmp).setDraggable(draggable);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getDraggable();
			}
		});
		_properties.put("droppable", new StringPropertyAccess() {
			public void setValue(Component cmp, String droppable) {
				((HtmlBasedComponent) cmp).setDroppable(droppable);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getDroppable();
			}
		});
		_properties.put("tooltiptext", new StringPropertyAccess() {
			public void setValue(Component cmp, String tooltiptext) {
				((HtmlBasedComponent) cmp).setTooltiptext(tooltiptext);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getTooltiptext();
			}
		});
		_properties.put("zindex", new IntPropertyAccess() {
			public void setValue(Component cmp, Integer zindex) {
				((HtmlBasedComponent) cmp).setZindex(zindex);
			}

			public Integer getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getZIndex();
			}
		});
		_properties.put("renderdefer", new IntPropertyAccess() {
			public void setValue(Component cmp, Integer renderdefer) {
				((HtmlBasedComponent) cmp).setRenderdefer(renderdefer);
			}

			public Integer getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getRenderdefer();
			}
		});
		_properties.put("action", new StringPropertyAccess() {
			public void setValue(Component cmp, String action) {
				((HtmlBasedComponent) cmp).setAction(action);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getAction();
			}
		});
		_properties.put("hflex", new StringPropertyAccess() {
			public void setValue(Component cmp, String hflex) {
				((HtmlBasedComponent) cmp).setHflex(hflex);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getHflex();
			}
		});
		_properties.put("vflex", new StringPropertyAccess() {
			public void setValue(Component cmp, String vflex) {
				((HtmlBasedComponent) cmp).setVflex(vflex);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getVflex();
			}
		});
		_properties.put("tabindex", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer tabindex) {
				((HtmlBasedComponent) cmp).setTabindex(tabindex);
			}

			public Integer getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getTabindexInteger();
			}
		});
		_properties.put("skeleton", new StringPropertyAccess() {
			public void setValue(Component cmp, String skeleton) {
				((HtmlBasedComponent) cmp).setSkeleton(skeleton);
			}

			public String getValue(Component cmp) {
				return ((HtmlBasedComponent) cmp).getSkeleton();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	/** Processes an AU request.
	 *
	 * <p>Default: it handles onClick, onDoubleClick, onRightClick, onMouseOver,
	 * onMouseOut, onOK, onCancel, onCtrlKey, onMove, onSize, onAfterSize,
	 * onZIndex, onDrop and onSwipe, and passes the others to the super method.
	 * onMove, onSize and onZIndex also update the corresponding properties
	 * without sending them back to the client; onSize clears hflex and vflex.
	 * @since 5.0.0
	 */
	public void service(AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CLICK) || cmd.equals(Events.ON_DOUBLE_CLICK) || cmd.equals(Events.ON_RIGHT_CLICK)
				|| cmd.equals(Events.ON_MOUSE_OVER) || cmd.equals(Events.ON_MOUSE_OUT)) {
			Events.postEvent(MouseEvent.getMouseEvent(request));
		} else if (cmd.equals(Events.ON_OK) || cmd.equals(Events.ON_CANCEL) || cmd.equals(Events.ON_CTRL_KEY)) {
			Events.postEvent(KeyEvent.getKeyEvent(request));
		} else if (cmd.equals(Events.ON_MOVE)) {
			MoveEvent evt = MoveEvent.getMoveEvent(request);
			setLeftDirectly(evt.getLeft());
			setTopDirectly(evt.getTop());
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_SIZE)) {
			SizeEvent evt = SizeEvent.getSizeEvent(request);
			setWidthDirectly(evt.getWidth());
			setHeightDirectly(evt.getHeight());
			setHflexDirectly(null);
			setVflexDirectly(null);
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_AFTER_SIZE)) {
			AfterSizeEvent evt = AfterSizeEvent.getAfterSizeEvent(request);
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_Z_INDEX)) {
			ZIndexEvent evt = ZIndexEvent.getZIndexEvent(request);
			setZIndexDirectly(evt.getZIndex());
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_DROP)) {
			DropEvent evt = DropEvent.getDropEvent(request);
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_SWIPE)) {
			SwipeEvent evt = SwipeEvent.getSwipeEvent(request);
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	/** Returns the extra controls of this component.
	 * It is used only by component developers.
	 *
	 * <p>Default: creates an instance of {@link HtmlBasedComponent.ExtraCtrl}.
	 */
	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/** A utility class to implement {@link #getExtraCtrl}.
	 * It is used only by component developers.
	 *
	 * <p>If a component requires more extra controls, override
	 * {@link #getExtraCtrl} to return an instance of a class extending this one.
	 */
	protected class ExtraCtrl implements PrologAllowed {
		public void setPrologContent(String prolog) {
			_prolog = prolog;
		}
	}

	public Object clone() {
		final HtmlBasedComponent clone = (HtmlBasedComponent) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	private final AuxInfo initAuxInfo0() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	/** Merge multiple members into an single object (and create on demand)
	 * to minimize the footprint
	 * @since 5.0.4
	 */
	private static class AuxInfo implements java.io.Serializable, Cloneable {
		private String width;
		private String height;
		private String left;
		private String top;
		private String vflex;
		private String hflex;
		private String sclass;
		private String style;
		private String tooltiptext;
		private String draggable;
		private String droppable;
		private String action;
		private int zIndex = -1;
		private int renderdefer = -1;
		private Integer tabindex;
		/** The skeleton placeholder mode (rect/circle/text), or null when off. */
		private String skeleton;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}
