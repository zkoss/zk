/* HtmlMacroComponent.java

	Purpose:
		
	Description:
		
	History:
		Fri Apr 14 13:54:13     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.zkoss.io.Serializables;
import org.zkoss.lang.Library;
import org.zkoss.lang.Objects;
import org.zkoss.xel.VariableResolver;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SerializableEventListener;
import org.zkoss.zk.ui.ext.Macro;
import org.zkoss.zk.ui.select.Selectors;
import org.zkoss.zk.ui.util.ConventionWires;

/**
 * The implementation of a macro component for HTML-based clients.
 *
 * <p>A macro component is usually created by the ZK loader.
 * To create one manually, instantiate the correct class and then
 * invoke {@link #afterCompose}.
 *
 * <p>To do additional application-specific tasks, override
 * {@link #compose}: both {@link #afterCompose} and {@link #recreate}
 * depend on it.
 *
 * <p>By default, {@link #compose} wires the annotated members with
 * {@link Selectors}, the same way as {@link org.zkoss.zk.ui.select.SelectorComposer} does.
 *
 * <p>To wire the members by naming convention instead, as
 * {@link org.zkoss.zk.ui.util.GenericForwardComposer} does (backward compatible
 * with ZK 5), set the library property
 * {@code org.zkoss.zk.ui.macro.autowire.convention} to true in WEB-INF/zk.xml:
 * <pre>{@code
 * <library-property>
 *     <name>org.zkoss.zk.ui.macro.autowire.convention</name>
 *     <value>true</value>
 * </library-property>
 * }</pre>
 *
 * <p>To disable wiring completely (neither by selector nor by convention),
 * set the library property {@code org.zkoss.zk.ui.macro.autowire.disabled}
 * to true in WEB-INF/zk.xml:
 * <pre>{@code
 * <library-property>
 *     <name>org.zkoss.zk.ui.macro.autowire.disabled</name>
 *     <value>true</value>
 * </library-property>
 * }</pre>
 *
 * @author tomyeh
 */
public class HtmlMacroComponent extends HtmlBasedComponent implements Macro {
	private transient Map<String, Object> _props;
	private String _uri;
	/** An array of components created by this inline macro.
	 * It is used only if {@link #isInline}
	 */
	private Component[] _inlines;
	// B70-ZK-2065: Replace span with div, because block-level element inside an inline element is not valid.
	private String _tag = "div";
	/** A list of resolvers (never null). A variable resolver is added automatically if
	 * {@link org.zkoss.zk.ui.select.annotation.VariableResolver} was annotated.
	 */
	protected final List<VariableResolver> _resolvers;

	/** Constructs a macro component.
	 * Unless wiring is disabled or done by naming convention (see the class description),
	 * the variables annotated with {@link org.zkoss.zk.ui.select.annotation.WireVariable}
	 * are wired here.
	 */
	public HtmlMacroComponent() {
		setAttribute("z$is", Boolean.TRUE); //optional but optimized to mean no need to generate z$is since client handles it
		init();
		_resolvers = Selectors.newVariableResolvers(getClass(), HtmlMacroComponent.class);
		if (getAutowireFlag() == 0)
			Selectors.wireVariables(this, this, _resolvers);
	}

	private void init() {
		_props = new LinkedHashMap<String, Object>();
		_props.put("includer", this);
	}

	/** Returns the component class (a.k.a., widget type), "zk.Macro".
	 * @since 5.0.0
	 */
	public String getWidgetClass() {
		return "zk.Macro";
	}

	/** Returns the name of the HTML tag enclosing this macro component.
	 * <p>Default: "div" (since 7.0.1).
	 * @return the tag name, such as "div" or "span"
	 * @since 5.0.3
	 */
	public String getEnclosingTag() {
		return _tag;
	}

	/** Sets the name of the HTML tag enclosing this macro component.
	 * @param tag the tag name, such as "div" or "span"
	 * @throws IllegalArgumentException if tag is null or empty
	 * @since 5.0.3
	 * @see #getEnclosingTag
	 */
	public void setEnclosingTag(String tag) {
		if (tag == null || tag.length() == 0)
			throw new IllegalArgumentException();
		if (!_tag.equals(tag)) {
			_tag = tag;
			smartUpdate("enclosingTag", _tag);
		}
	}

	/** Creates the child components after the dynamic properties are applied
	 * ({@link #setDynamicProperty}).
	 *
	 * <p>If a macro component is created by the ZK loader, this method is invoked
	 * automatically, so developers rarely need to invoke it.
	 *
	 * <p>Default: it invokes {@link #compose} to compose the macro component.
	 *
	 * <p>Override {@link #compose} rather than this method, since all other
	 * methods depend on {@link #compose}, not on {@link #afterCompose}.
	 */
	public void afterCompose() {
		compose();
	}

	/** Composes the macro component.
	 * It is called by {@link #afterCompose} and others
	 * to create the child components from {@link #getMacroURI}.
	 * <p>The second invocation is ignored. To recreate the
	 * child components, use {@link #recreate} instead.
	 * <p>If this is an inline macro, this method is invoked automatically
	 * when {@link #setParent} or {@link #setPage} is called.
	 * <p>Default: after creating the child components, it wires the components
	 * and event listeners to this component, as described in the class description.
	 * @throws IllegalStateException if there is no current execution
	 * @since 5.0.5
	 */
	protected void compose() {
		final Execution exec = Executions.getCurrent();
		if (exec == null)
			throw new IllegalStateException("No execution available");

		if (isInline()) {
			if (_inlines != null)
				return;

			_inlines = exec.createComponents(_uri != null ? _uri : getDefinition().getMacroURI(), _props);
			//Note: it doesn't belong to any page/component
		} else {
			if (!getChildren().isEmpty())
				return; //don't do twice (silently)

			exec.createComponents(_uri != null ? _uri : getDefinition().getMacroURI(), this, _props);
		}
		switch (getAutowireFlag()) {
		case 0: //by selector
			Selectors.wireComponents(this, this, false);
			Selectors.wireEventListeners(this, this);
			addEventListener(Events.ON_CREATE, new AfterCreateWireListener());
			break;
		case 1: //by convention
			ConventionWires.wireVariables(this, this, '$', true, true); //ignore zscript and variable resolvers
			ConventionWires.addForwards(this, this, '$');
			break;
		}
	}

	//brought from SelectorComposer
	private class AfterCreateWireListener implements SerializableEventListener<Event> {
		private static final long serialVersionUID = 1L;

		public void onEvent(Event event) throws Exception {
			HtmlMacroComponent hmcomp = HtmlMacroComponent.this;
			// second event listener wiring, for components created since doAfterCompose()
			Selectors.wireEventListeners(hmcomp, hmcomp);
			removeEventListener(Events.ON_CREATE, this);
		}
	}

	private static Integer _autowireflag;

	private static int getAutowireFlag() {
		if (_autowireflag == null)
			_autowireflag = "true".equals(Library.getProperty("org.zkoss.zk.ui.macro.autowire.disabled")) ? -1
					/*no wire*/ : "true".equals(Library.getProperty("org.zkoss.zk.ui.macro.autowire.convention")) ? 1
							/*convention*/ : 0/*selector*/;
		return _autowireflag;
	}

	public String getMacroURI() {
		return _uri != null ? _uri : getDefinition().getMacroURI();
	}

	/** Sets the macro URI.
	 * It affects only this component.
	 * <p>If the URI is changed and this component has a parent, {@link #recreate}
	 * is called automatically.
	 * @param uri the URI of this macro; null means the URI of the macro definition
	 * @throws IllegalArgumentException if uri is empty
	 * @see #getMacroURI
	 */
	public void setMacroURI(String uri) {
		if (!Objects.equals(_uri, uri)) {
			if (uri != null && uri.length() == 0)
				throw new IllegalArgumentException("empty");
			_uri = uri;
			if (getParent() != null)
				recreate();
		}
	}

	/** Detaches all child components and then recreates them with
	 * {@link #compose}.
	 */
	public void recreate() {
		if (_inlines != null) {
			for (int j = 0; j < _inlines.length; ++j)
				_inlines[j].detach();
			_inlines = null;
		} else {
			getChildren().clear();
			invalidate();
			//invalidate is redudant, but less memory leak in IE
		}
		compose();
	}

	public boolean isInline() {
		return getDefinition().isInlineMacro();
	}

	/** Changes the parent.
	 *
	 * <p>Note: if this is an inline macro ({@link #isInline}),
	 * this method changes the parent of all components created
	 * from the macro URI instead.
	 * In other words, an inline macro behaves like a controller of
	 * the components it created, and does not belong to any page or parent.
	 * Moreover, it calls {@link #compose} first if it has not been called.
	 */
	public void setParent(Component parent) {
		if (isInline()) {
			if (_inlines == null)
				compose();

			for (int j = 0; j < _inlines.length; ++j)
				_inlines[j].setParent(parent);
		} else {
			super.setParent(parent);
		}
	}

	/** Sets the parent of the components created by this inline macro, inserting
	 * them before the given sibling. It calls {@link #compose} first if it has not been called.
	 * <p>This method is used only internally.
	 * @param parent the parent
	 * @param beforeSibling a child of the parent that the components
	 * are inserted before, or null to append them
	 * @return whether any component has been inserted
	 * @throws InternalError if {@link #isInline} is false
	 */
	public boolean setInlineParent(Component parent, Component beforeSibling) {
		if (!isInline())
			throw new InternalError("inline only");

		if (_inlines == null)
			compose();

		boolean inserted = false;
		for (int j = 0; j < _inlines.length; ++j) {
			if (parent.insertBefore(_inlines[j], beforeSibling))
				inserted = true;
		}
		return inserted;
	}

	/** Changes the page.
	 *
	 * <p>Note: if this is an inline macro ({@link #isInline}),
	 * this method changes the page of all components created
	 * from the macro URI instead.
	 * In other words, an inline macro behaves like a controller of
	 * the components it created, and does not belong to any page or parent.
	 * Moreover, it calls {@link #compose} first if it has not been called.
	 */
	public void setPage(Page page) {
		if (isInline()) {
			if (_inlines == null)
				compose();

			for (int j = 0; j < _inlines.length; ++j)
				_inlines[j].setPage(page);
		} else {
			super.setPage(page);
		}
	}

	protected boolean isChildable() {
		return !isInline();
	}

	//NOTE: they must be declared as private
	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		_props.remove("includer");
		Serializables.smartWrite(s, _props);
		_props.put("includer", this);
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		init();
		Serializables.smartRead(s, _props);
	}

	public Object clone() {
		final HtmlMacroComponent clone = (HtmlMacroComponent) super.clone();
		clone.init();
		clone._props.putAll(_props);
		clone._props.put("includer", clone);

		if (_inlines != null) {
			clone._inlines = new Component[_inlines.length];
			for (int j = 0; j < _inlines.length; ++j)
				clone._inlines[j] = (Component) _inlines[j].clone();
		}
		return clone;
	}

	public boolean hasDynamicProperty(String name) {
		return _props.containsKey(name);
	}

	public Map<String, Object> getDynamicProperties() {
		return _props;
	}

	public Object getDynamicProperty(String name) {
		return _props.get(name);
	}

	public void setDynamicProperty(String name, Object value) throws WrongValueException {
		_props.put(name, value);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		// B70-ZK-2065: Replace span with div, because block-level element inside an inline element is not valid.
		if (!"div".equals(_tag))
			renderer.render("enclosingTag", _tag);
	}
}
