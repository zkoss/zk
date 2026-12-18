/* BindELContext.java

	Purpose:
		
	Description:
		
	History:
		Aug 10, 2011 4:52:27 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind.xel.zel;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Binder;
import org.zkoss.bind.Property;
import org.zkoss.bind.annotation.DependsOn;
import org.zkoss.bind.annotation.Immutable;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.bind.annotation.NotifyChangeDisabled;
import org.zkoss.bind.annotation.SmartNotifyChange;
import org.zkoss.bind.impl.AllocUtil;
import org.zkoss.bind.impl.BindContextUtil;
import org.zkoss.bind.impl.BinderImpl;
import org.zkoss.bind.impl.LoadChildrenBindingImpl;
import org.zkoss.bind.impl.LoadFormBindingImpl;
import org.zkoss.bind.impl.LoadPropertyBindingImpl;
import org.zkoss.bind.impl.PropertyImpl;
import org.zkoss.bind.init.ViewModelAnnotationResolvers;
import org.zkoss.bind.sys.BindEvaluatorX;
import org.zkoss.bind.sys.Binding;
import org.zkoss.lang.Primitives;
import org.zkoss.lang.reflect.Fields;
import org.zkoss.xel.ExpressionX;
import org.zkoss.xel.ValueReference;
import org.zkoss.xel.XelContext;
import org.zkoss.xel.zel.XelELContext;
import org.zkoss.zel.ELResolver;
import org.zkoss.zel.impl.parser.AstBracketSuffix;
import org.zkoss.zel.impl.parser.AstDotSuffix;
import org.zkoss.zel.impl.parser.AstMethodParameters;
import org.zkoss.zel.impl.parser.AstValue;
import org.zkoss.zel.impl.parser.Node;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;

/**
 * ELContext for Binding.
 * @author henrichen
 * @since 6.0.0
 */
public class BindELContext extends XelELContext {
	/**
	 * Constructs the context.
	 * @param xelc the XEL context to wrap
	 */
	public BindELContext(XelContext xelc) {
		super(xelc);
	}

	/**
	 * Creates the resolver of this context.
	 * @param xelc the XEL context
	 * @return a {@link BindELResolver}
	 */
	protected ELResolver newELResolver(XelContext xelc) {
		return new BindELResolver(xelc);
	}

	/**
	 * Returns the binding being evaluated.
	 * @return the binding; null if the evaluation is not for a binding
	 */
	public Binding getBinding() {
		return (Binding) getXelContext().getAttribute(BinderImpl.BINDING); //see BindEvaluatorXImpl#newXelContext()
	}

	/**
	 * Returns the bind context of the evaluation.
	 * @return the bind context; null if none
	 */
	public BindContext getBindContext() {
		return (BindContext) getXelContext().getAttribute(BinderImpl.BINDCTX); //see BindEvaluatorXImpl#newXelContext()
	}

	/**
	 * Returns whether to skip tracking the dependency of the evaluation.
	 * @return true if there is no binding, or the
	 * {@link org.zkoss.bind.sys.BinderCtrl#IGNORE_TRACKER} attribute is true
	 */
	public boolean ignoreTracker() {
		return getBinding() == null || Boolean.TRUE.equals(getXelContext().getAttribute(BinderImpl.IGNORE_TRACKER)); //see BindEvaluatorXImpl#newXelContext()
	}

	/**
	 * Returns the attribute of the XEL context.
	 * @param name the attribute name
	 * @return the attribute value; null if not found
	 */
	public Object getAttribute(String name) {
		return getXelContext().getAttribute(name); //see BindEvaluatorXImpl#newXelContext()
	}

	/**
	 * Sets the attribute of the XEL context.
	 * @param name the attribute name
	 * @param value the attribute value
	 * @return the previous value; null if none
	 */
	public Object setAttribute(String name, Object value) {
		return getXelContext().setAttribute(name, value);
	}

	/**
	 * Removes the attribute, if any.
	 * @param name the attribute name
	 * @return the removed value; null if none
	 * @since 8.0.0
	 */
	public Object removeAttribute(String name) {
		return getXelContext().removeAttribute(name);
	}

	private static final String TMPBASE = "$TMPBASE$";

	/**
	 * Creates the property to notify. A property name with brackets is resolved
	 * against the base, so the returned base and property name are the resolved ones.
	 * @param base the base object
	 * @param prop the property name
	 * @param value the value of the property
	 * @param ctx the bind context, used to resolve brackets; may be null
	 * @return the property
	 * @throws UiException if the value reference of a bracketed name is not found
	 */
	public static Property prepareProperty(Object base, String prop, Object value, BindContext ctx) {
		if (ctx != null && prop.indexOf('[') >= 0) {
			final Binder binder = ctx.getBinder();
			final Component comp = ctx.getComponent();
			Object old = null;
			try {
				old = comp.setAttribute(TMPBASE, base);
				final BindEvaluatorX eval = binder.getEvaluatorX();
				final BindContext bctx = BindContextUtil.newBindContext(binder, null, false, null, comp, null);
				final String expression = TMPBASE + (prop.startsWith("[") ? prop : ("." + prop));
				final ExpressionX exprX = eval.parseExpressionX(bctx, expression, Object.class);
				final String propTrim = prop.trim();
				final ValueReference valref = eval.getValueReference(bctx, comp, exprX);
				if (valref == null) {
					throw new UiException(
							"value reference not found by expression [" + exprX.getExpressionString() + "]");
				}
				base = valref.getBase();
				prop = propTrim.endsWith("]") ? "[" + valref.getProperty() + "]" : "" + valref.getProperty();
			} finally {
				comp.setAttribute(TMPBASE, old);
			}
		}
		return new PropertyImpl(base, prop, value);
	}

	/**
	 * Returns the properties to notify after the given method, per its
	 * {@link NotifyChange}, {@link SmartNotifyChange} and {@link NotifyChangeDisabled}
	 * annotations. Without these annotations, it is the given property, if any.
	 * @param m the method; if null, the result is empty
	 * @param base the base object
	 * @param prop the property name; may be null
	 * @param value the value of the property
	 * @param ctx the bind context
	 * @return a new set of the properties to notify
	 * @throws UiException if {@link NotifyChangeDisabled} is combined with
	 * {@link NotifyChange} or {@link SmartNotifyChange}
	 */
	public static Set<Property> getNotifys(Method m, Object base, String prop, Object value, BindContext ctx) {
		//TODO, Dennis, do we really need to pass value here?
		final Set<Property> notifys = new LinkedHashSet<Property>();
		if (m == null)
			return notifys;

		final NotifyChange annt = ViewModelAnnotationResolvers.getAnnotation(m, NotifyChange.class);
		//ZK-687 @NotifyChange should be doing automatically. 
		final NotifyChangeDisabled anntdis = ViewModelAnnotationResolvers.getAnnotation(m, NotifyChangeDisabled.class);

		final SmartNotifyChange sannt = ViewModelAnnotationResolvers.getAnnotation(m, SmartNotifyChange.class);

		if (annt != null && anntdis != null) {
			throw new UiException(
					"don't use " + NotifyChange.class + " with " + NotifyChangeDisabled.class + ", choose only one");
		}
		if (sannt != null && anntdis != null) {
			throw new UiException("don't use " + SmartNotifyChange.class + " with " + NotifyChangeDisabled.class
					+ ", choose only one");
		}

		if (annt != null) {
			//if has annotation, use annotated value or prop (if no value in annotation)
			String[] notifies = annt.value();
			if (notifies.length > 0) {
				for (String notify : notifies) {
					final Property propx = prepareProperty(base, notify, value, ctx);
					notifys.add(propx);
				}
			} else if (prop != null) { //property is null in doExecute case
				notifys.add(new PropertyImpl(base, prop, value));
			}
		} else if (anntdis == null && prop != null) {
			notifys.add(new PropertyImpl(base, prop, value));
		}

		if (sannt != null) {
			//if has annotation, use annotated value or prop (if no value in annotation)
			String[] notifies = sannt.value();
			if (notifies.length > 0) {
				for (String notify : notifies) {
					Property propx = null;
					try {
						if (!("*".equals(notify) || ".".equals(notify)))
							propx = prepareProperty(base, notify, Fields.get(base, notify), ctx);
						else
							propx = prepareProperty(base, notify, value, ctx);
					} catch (NoSuchMethodException e) {
						propx = prepareProperty(base, notify, value, ctx); // eat the exception
					}
					if (propx != null)
						notifys.add(propx);
				}
			} else if (prop != null) { //property is null in doExecute case
				notifys.add(new PropertyImpl(base, prop, value));
			}
		}

		return notifys;
	}
	
	/**
	 * Returns the properties collected to notify in the bind context.
	 * @param ctx the bind context
	 * @return the properties; null if none was added
	 */
	@SuppressWarnings("unchecked")
	public static Set<Property> getNotifys(BindContext ctx) {
		return (Set<Property>) ctx.getAttribute(BinderImpl.NOTIFYS);
	}

	/**
	 * Adds a property to notify to the bind context.
	 * @param base the base object
	 * @param prop the property name
	 * @param value the value of the property
	 * @param ctx the bind context; if null, nothing is added
	 */
	public static void addNotifys(Object base, String prop, Object value, BindContext ctx) {
		final Set<Property> properties = new HashSet<Property>(3);
		properties.add(new PropertyImpl(base, prop, value));
		addNotifys(properties, ctx);
	}

	/**
	 * Adds the properties to notify after the given method to the bind context.
	 * @param m the method
	 * @param base the base object
	 * @param prop the property name
	 * @param value the value of the property
	 * @param ctx the bind context; if null, nothing is added
	 * @see #getNotifys(Method, Object, String, Object, BindContext)
	 */
	public static void addNotifys(Method m, Object base, String prop, Object value, BindContext ctx) {
		final Set<Property> props = getNotifys(m, base, prop, value, ctx);
		addNotifys(props, ctx);
	}

	/**
	 * Adds the properties to notify to the bind context.
	 * @param props the properties
	 * @param ctx the bind context; if null, nothing is added
	 */
	public static void addNotifys(Set<Property> props, BindContext ctx) {
		if (ctx == null) {
			return;
		}
		Set<Property> notifys = getNotifys(ctx);
		if (notifys == null) {
			notifys = new LinkedHashSet<Property>();
			ctx.setAttribute(BinderImpl.NOTIFYS, notifys);
		}
		notifys.addAll(props);
	}

	@SuppressWarnings("unchecked")
	private static Set<Property> getValidates(BindContext ctx) {
		return (Set<Property>) ctx.getAttribute(BinderImpl.VALIDATES);
	}

	@SuppressWarnings("unused")
	private static void addValidates(Set<Property> props, BindContext ctx) {
		if (ctx == null) {
			return;
		}
		Set<Property> validates = getValidates(ctx);
		if (validates == null) {
			validates = new LinkedHashSet<Property>();
			ctx.setAttribute(BinderImpl.VALIDATES, validates);
		}
		validates.addAll(props);
	}

	/**
	 * Appends the source text of an EL node to the path.
	 * @param next the node
	 * @param path the buffer to append to
	 * @return the content of the path
	 */
	public static String toNodeString(Node next, StringBuilder path) {
		if (next instanceof AstBracketSuffix) {
			final String bracketString = toNodeString(next.jjtGetChild(0), new StringBuilder());
			path.append("[").append(bracketString).append("]");
		} else if (next instanceof AstValue) {
			for (int j = 0, len = next.jjtGetNumChildren(); j < len; ++j) {
				final Node kid = next.jjtGetChild(j);
				toNodeString(kid, path);
			}
		} else if (next instanceof AstDotSuffix) {
			path.append(".").append(next.getImage());
		} else if (next instanceof AstMethodParameters) {
			StringBuilder subPath = new StringBuilder();
			for (int j = 0, len = next.jjtGetNumChildren(); j < len; ++j) {
				if (j > 0)
					subPath.append(',');
				final Node kid = next.jjtGetChild(j);
				toNodeString(kid, subPath);
			}
			path.append("(").append(subPath).append(")");
		} else {
			path.append(next.getImage());
		}
		return path.toString();
	}

	/**
	 * Appends the source text of an EL node to the path.
	 * @param next the node
	 * @param path the buffer to append to
	 * @return the content of the path
	 */
	public static String toNodeString(Node next, StringBuffer path) {
		if (next instanceof AstBracketSuffix) {
			final String bracketString = toNodeString(next.jjtGetChild(0), new StringBuffer());
			path.append("[").append(bracketString).append("]");
		} else if (next instanceof AstValue) {
			for (int j = 0, len = next.jjtGetNumChildren(); j < len; ++j) {
				final Node kid = next.jjtGetChild(j);
				toNodeString(kid, path);
			}
		} else if (next instanceof AstDotSuffix) {
			path.append(".").append(next.getImage());
		} else if (next instanceof AstMethodParameters) {
			StringBuilder subPath = new StringBuilder();
			for (int j = 0, len = next.jjtGetNumChildren(); j < len; ++j) {
				if (j > 0)
					subPath.append(',');
				final Node kid = next.jjtGetChild(j);
				toNodeString(kid, subPath);
			}
			path.append("(").append(subPath).append(")");
		} else {
			path.append(next.getImage());
		}
		return path.toString();
	}

	/**
	 * Returns whether the script is enclosed in brackets, e.g. {@code [0]}.
	 * @param script the script
	 * @return true if it starts with {@code [} and ends with {@code ]}
	 */
	public static boolean isBracket(String script) {
		return script.startsWith("[") && script.endsWith("]");
	}

	/**
	 * Appends a field to a path. A bracketed field is appended as is, any other
	 * with a dot before it.
	 * @param prefix the path
	 * @param field the field name
	 * @return the path of the field
	 */
	public static String appendFields(String prefix, String field) {
		return prefix + (isBracket(field) ? "" : '.') + field;
	}

	/**
	 * Adds the depends-on trackings declared by the {@link DependsOn} annotation of
	 * the method. Only load bindings of a property, form or children are affected.
	 * @param m the method to read the annotation from
	 * @param basepath the base path of the method
	 * @param srcpath the source dependent field name series
	 * @param binding the binding to add the trackings to
	 * @param ctx the bind context
	 */
	public static void addDependsOnTrackings(Method m, String basepath, List<String> srcpath, Binding binding,
			BindContext ctx) {
		final DependsOn annt = ViewModelAnnotationResolvers.getAnnotation(m, DependsOn.class);
		if (annt != null) {
			String[] props = annt.value();
			if (props.length > 0) {
				if (binding instanceof LoadPropertyBindingImpl) {
					((LoadPropertyBindingImpl) binding).addDependsOnTrackings(srcpath, basepath, props);
				} else if (binding instanceof LoadFormBindingImpl) {
					((LoadFormBindingImpl) binding).addDependsOnTrackings(srcpath, basepath, props);
				} else if (binding instanceof LoadChildrenBindingImpl) {
					((LoadChildrenBindingImpl) binding).addDependsOnTrackings(srcpath, basepath, props);
				}
			}
		}
	}

	/**
	 * Concatenates the path elements.
	 * @param path the path elements
	 * @return the concatenated path
	 */
	public static String pathToString(List<String> path) {
		final StringBuffer sb = new StringBuffer();
		for (String prop : path) {
			sb.append(prop);
		}
		return sb.toString();
	}

	/**
	 * Prepare the dependsOn nodes
	 * @param srcBinding associated binding of the source dependent field; e.g. {@code <label id="full" value="@bind(vm.fullname)"/>}
	 * @param srcPath the source dependent field name series in list. e.g. "vm", "fullname" for "vm.fullname". 
	 * @param dependsOnBasepath the base path for the depends-on field; e.g. the "vm" of the "vm.firstname"
	 * @param dependsOnProp the property name of the depends-on field; e.g. the "firstname" of the "vm.firstname"
	 */
	public static void addDependsOnTracking(Binding srcBinding, List<String> srcPath, String dependsOnBasepath,
			String dependsOnProp) {
		final String dependsOnPath = BindELContext.appendFields(dependsOnBasepath, dependsOnProp);
		final Component srcComp = srcBinding.getComponent();
		addDependsOnTracking(srcBinding, srcPath, srcComp, dependsOnPath, srcComp); //source component shared as DependsOnComp 
	}

	/**
	 * Prepare the dependsOn nodes
	 * @param srcBinding the binding with the source dependent field; e.g. {@code <label id="full" value="@load(vm.fullname)"/>}
	 * @param srcPath the source dependent field name series in list; e.g. ["vm", "fullname"] for "vm.fullname".
	 * @param srcComp the source component associated with the binding; e.g. {@code <label>}
	 * @param dependsOnPath the depends-on property name series; e.g. "vm.firstname" 
	 * @param dependsOnComp the depends-on component associated with the depends-on property name series binding; e.g. "vm.firstname"
	 */
	public static void addDependsOnTracking(Binding srcBinding, List<String> srcPath, Component srcComp,
			String dependsOnPath, Component dependsOnComp) {
		final Binder binder = srcBinding.getBinder();
		final BindEvaluatorX eval = binder.getEvaluatorX();

		BindContext ctxparse = BindContextUtil.newBindContext(binder, srcBinding, false, null, srcComp, null);
		ctxparse.setAttribute(BinderImpl.SRCPATH, srcPath);
		ctxparse.setAttribute(BinderImpl.DEPENDS_ON_COMP, dependsOnComp);
		ExpressionX expr = eval.parseExpressionX(ctxparse, dependsOnPath, Object.class); //prepare the tracking and association

		//bean association
		BindContext ctx = BindContextUtil.newBindContext(binder, srcBinding, false, null, srcComp, null);
		eval.getValue(ctx, srcComp, expr); //will call tieValue() and recursive back via BindELResolver
	}

	/**
	 * Returns whether the specified Object is an immutable object, i.e. null, a
	 * primitive or its wrapper, a string, an enum, or an object whose class is
	 * annotated with {@link Immutable}.
	 * @param value the object to check
	 * @return whether the object is immutable
	 */
	public static boolean isImmutable(Object value) {
		//null is deemed as primitive
		if (value == null) {
			return true;
		}
		final Class<? extends Object> cls = value.getClass();
		return cls.isPrimitive()
				|| Primitives.toPrimitive(cls) != null
				|| value instanceof String
				|| isAnnotatedImmutable(cls)
				|| cls.isEnum();
	}

	/**
	 * Returns the name of the attribute that holds the collection model of the
	 * component.
	 * @param comp the component
	 * @return the attribute name
	 */
	public static String getModelName(Component comp) {
		return (String) AllocUtil.inst.processScript(BinderImpl.MODEL + comp.getUuid());
	}

	/**
	 * Stores the collection model as an attribute of the component.
	 * @param comp the component
	 * @param model the model
	 */
	public static void addModel(Component comp, Object model) {
		final String name = getModelName(comp);
		comp.setAttribute(name, model);
	}

	/**
	 * Removes the collection model attribute of the component.
	 * @param comp the component
	 * @return the removed model; null if none
	 */
	public static Object removeModel(Component comp) {
		final String name = getModelName(comp);
		return comp.removeAttribute(name);
	}

	private static boolean isAnnotatedImmutable(Class<? extends Object> cls) {
		return cls.getAnnotation(Immutable.class) != null;
	}

	/**
	 * Puts a context object. If the key is {@code Method.class} and the object is a
	 * {@link Method}, its declared annotations are also stored as an attribute of
	 * the bind context, if any, named by the string form of the key.
	 * @param key the key of the context object
	 * @param contextObject the context object
	 */
	public void putContext(@SuppressWarnings("rawtypes") Class key, Object contextObject) {

		// Bug fixed for ZK-2787
		if (contextObject instanceof Method && key == Method.class) {
			BindContext bindCtx = (BindContext) getXelContext().getAttribute(BinderImpl.BINDCTX);
			if (bindCtx != null) {
				bindCtx.setAttribute(String.valueOf(key), ((Method) contextObject).getDeclaredAnnotations());
			}
		}
		super.putContext(key, contextObject);
	}
}
