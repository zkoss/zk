/** ShadowInfo.java.

	Purpose:
		
	Description:
		
	History:
		3:04:11 PM Oct 23, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.metainfo;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.zkoss.util.resource.Location;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.ext.DynamicTag;
import org.zkoss.zk.ui.sys.ComponentsCtrl;
import org.zkoss.zk.ui.util.ConditionImpl;

/**
 * Represent a shadow element.
 * @author jumperchen
 * @since 8.0.0
 */
public class ShadowInfo extends BranchInfo {
	private ComponentDefinition _compdef;
	/** A list of {@link Property}, or null if no property at all. */
	private List<Property> _props;
	private final String _tag;
	/** the annotation map. Note: it doesn't include what are defined in _compdef. */
	private AnnotationMap _annots;
	//F80 - store subtree's binder annotation count
	private boolean _hasBindingAnnotation = false;

	private boolean _isAnnotationNamespacedRoot = false;

	/** Creates a shadow.
	 *
	 * @param parent the parent node (never null)
	 * @param compdef the component definition; never null
	 * @param tag the tag name. It is kept for {@link #toString} only; unlike
	 * {@link ComponentInfo}, it is not passed to a {@link DynamicTag} component.
	 * @param cond the effectiveness condition, or null if always effective
	 * @throws IllegalArgumentException if compdef is null
	 */
	public ShadowInfo(NodeInfo parent, ComponentDefinition compdef, String tag, ConditionImpl cond) {
		super(parent, cond);
		_tag = tag;
		if (compdef == null)
			throw new IllegalArgumentException();
		_compdef = compdef;
	}

	/** Returns the annotation map defined in this info, or null
	 * if no annotation is ever defined.
	 *
	 * @return the annotation map, or null if {@link #addAnnotation} was never called
	 */
	public AnnotationMap getAnnotationMap() {
		return _annots;
	}

	/** Applies the event handlers and properties of the component definition
	 * to the specified component, i.e., it invokes
	 * {@link ComponentDefinition#applyProperties}.
	 * The properties added by {@link #addProperty} are not applied here;
	 * {@link #apply} applies them.
	 *
	 * <p>Note: annotations are applied to the component when a component
	 * is created. So, this method doesn't and need not to copy them.
	 * See also {@link org.zkoss.zk.ui.AbstractComponent#AbstractComponent}.
	 *
	 * @param comp the component to apply to
	 */
	public void applyProperties(Component comp) {
		_compdef.applyProperties(comp);
	}

	/** Adds an annotation to the specified property of this component
	 * info.
	 *
	 * @param propName the property name.
	 * If null, the annotation is associated with the whole component rather than
	 * a particular property.
	 * @param annotName the annotation name (never null, nor empty).
	 * @param annotAttrs a map of attributes, or null if no attribute at all.
	 * The attribute must be in a pair of strings (String name, String value),
	 * or (String name, String[] value).
	 * @param loc the location information of the annotation in
	 * the document, or null if not available.
	 */
	public void addAnnotation(String propName, String annotName, Map<String, String[]> annotAttrs, Location loc) {
		if (_annots == null)
			_annots = new AnnotationMap();
		_annots.addAnnotation(propName, annotName, annotAttrs, loc);
	}

	/** Assigns the properties added by {@link #addProperty} to the specified
	 * component, in the order they were added.
	 * A property whose own condition is not effective is skipped by
	 * {@link Property#assign}.
	 * <p>Note: this method does nothing if {@link #isEffective} returns false.
	 *
	 * @param comp the component to assign the properties to
	 */
	public void apply(Component comp) {
		if (_props != null && isEffective(comp)) {
			for (Property prop : _props) {
				prop.assign(comp);
			}
		}
	}

	/** Creates a shadow element based on this info (never null).
	 * It is the same as newInstance(page, null).
	 *
	 * <p>If the implementation class doesn't have any EL expression,
	 * or its EL expression doesn't have reference to the self variable,
	 * the result is the same.
	 *
	 * <p>This method is preserved for backward compatibility.
	 * It is better to use {@link #newInstance(Page, Component)}.
	 *
	 * @param page the page the new component belongs to
	 * @return the new component
	 * @throws UiException if failed to create the component
	 */
	public Component newInstance(Page page) {
		return newInstance(page, null);
	}

	/** Creates an component based on this info (never null).
	 * It always instantiates the default implementation class of the
	 * component definition.
	 *
	 * <p>Like {@link ComponentDefinition#newInstance},
	 * this method doesn't invoke {@link #applyProperties}.
	 * It is caller's job to invoke them if necessary.
	 * Since the value of properties might depend on the component tree,
	 * it is better to assign the component with a proper parent
	 * before calling {@link #applyProperties}.
	 *
	 * @param page the page the new component belongs to
	 * @param parent ignored; the new component is not attached to it
	 * @return the new component
	 * @throws UiException if failed to create the component
	 */
	public Component newInstance(Page page, Component parent) {
		ComponentsCtrl.setCurrentInfo(this);
		final Component comp;
		try {
			comp = _compdef.newInstance(page, null); // use the default one
		} catch (Exception ex) {
			throw UiException.Aide.wrap(ex);
		} finally {
			ComponentsCtrl.setCurrentInfo((ComponentInfo) null);
		}
		return comp;
	}

	/** Returns the language definition that {@link #getComponentDefinition}
	 * belongs to, or null if the component definition is temporary.
	 *
	 * @return the language definition, or null if the component definition
	 * is temporary
	 */
	public LanguageDefinition getLanguageDefinition() {
		return _compdef.getLanguageDefinition();
	}

	/** Returns the component definition (never null).
	 *
	 * @return the component definition passed to the constructor
	 */
	public ComponentDefinition getComponentDefinition() {
		return _compdef;
	}

	/** Returns a readonly list of properties ({@link Property}) (never null).
	 * Do not modify it; use {@link #addProperty} instead.
	 *
	 * @return the properties in the order they were added, or an empty list
	 * if none was added
	 */
	public List<Property> getProperties() {
		if (_props != null)
			return _props;
		return Collections.emptyList();
		//it is better to protect with Collections.unmodifiableList
		//but for better performance...
	}

	/** Adds a property initializer.
	 * It will initialize a component when created with this info.
	 * @param name the member name. The component must have a valid setter
	 * for it.
	 * @param value the value. It might contain expressions (${}).
	 * @param cond the effectiveness condition of this property, or null if
	 * always effective
	 * @throws IllegalArgumentException if name is null or empty
	 */
	public void addProperty(String name, String value, ConditionImpl cond) {
		if (name == null || name.length() == 0)
			throw new IllegalArgumentException("name cannot be empty");

		if (_props == null)
			_props = new LinkedList<Property>();
		_props.add(new Property(_evalr, name, value, cond));
	}

	/** Adds a child.
	 *
	 * @param child the child to add. It must be a {@link ShadowInfo} or a
	 * {@link TemplateInfo}.
	 * @exception IllegalStateException if child is neither a
	 * {@link TemplateInfo} nor a {@link ShadowInfo}.
	 */
	public void appendChild(NodeInfo child) {
		if (!((child instanceof ShadowInfo) || (child instanceof TemplateInfo)))
			throw new IllegalStateException("Only accept template and shadow element to be a child of " + this);
		super.appendChild(child);
	}

	public String toString() {
		final StringBuffer sb = new StringBuffer(40).append("[shadow element(").append(_tag).append(")");
		if (_props != null)
			for (Property name : _props)
				sb.append(' ').append(name.getName());
		return sb.append(']').toString();
	}

	/** Returns whether a binder annotation was found in the properties of
	 * this shadow element when it was parsed
	 * (see {@link org.zkoss.zk.ui.util.Configuration#getBinderAnnotations}).
	 *
	 * @return true if {@link #enableBindingAnnotation} was called and
	 * {@link #disableBindingAnnotation} was not called afterwards
	 */
	public boolean hasBindingAnnotation() {
		return _hasBindingAnnotation;
	}

	/** Marks that this shadow element has a binder annotation.
	 * @see #hasBindingAnnotation
	 */
	public void enableBindingAnnotation() {
		this._hasBindingAnnotation = true;
	}

	/** Marks that this shadow element has no binder annotation.
	 * @see #hasBindingAnnotation
	 */
	public void disableBindingAnnotation() {
		this._hasBindingAnnotation = false;
	}

	/**
	 * Returns whether this ShadowInfo is the first ShadowInfo that has
	 * annotation namespace or binding annotation.
	 *
	 * @return whether this ShadowInfo is the first ShadowInfo that has annotation namespace or binding annotation.
	 * @since 8.5.2
	 */
	public boolean isAnnotationNamespacedRoot() {
		return _isAnnotationNamespacedRoot;
	}

	/**
	 * Sets whether this ShadowInfo is the first ShadowInfo that has annotation namespace or binding annotation.
	 * @param annotationNamespacedRoot true if it is such a ShadowInfo
	 * @see #isAnnotationNamespacedRoot
	 * @since 8.5.2
	 */
	public void setAnnotationNamespacedRoot(boolean annotationNamespacedRoot) {
		_isAnnotationNamespacedRoot = annotationNamespacedRoot;
	}
}
