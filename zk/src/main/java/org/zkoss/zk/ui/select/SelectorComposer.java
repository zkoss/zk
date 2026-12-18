/* SelectorComposer.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:19:39 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.select;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.xel.VariableResolver;
import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SerializableEventListener;
import org.zkoss.zk.ui.metainfo.ComponentInfo;
import org.zkoss.zk.ui.sys.ExecutionCtrl;
import org.zkoss.zk.ui.util.ComponentActivationListener;
import org.zkoss.zk.ui.util.ComponentCloneListener;
import org.zkoss.zk.ui.util.Composer;
import org.zkoss.zk.ui.util.ComposerExt;
import org.zkoss.zk.ui.util.ConventionWires;

/**
 * A composer (the controller of the MVC pattern) that wires components, variables and
 * event listeners into its fields and methods by annotations and CSS-like selectors,
 * instead of by the naming conventions of {@link org.zkoss.zk.ui.util.GenericForwardComposer}.
 *
 * <p>Apply it to a component with the {@code apply} attribute. The composer then handles,
 * for that component and its descendants:
 * <ul>
 * <li>{@link org.zkoss.zk.ui.select.annotation.Wire &#64;Wire} fields and setters receive
 * the components that a selector matches; a field without a selector receives the
 * fellow whose ID equals the field name;</li>
 * <li>{@link org.zkoss.zk.ui.select.annotation.Listen &#64;Listen} methods are registered
 * as event listeners of the components that a selector matches;</li>
 * <li>{@link org.zkoss.zk.ui.select.annotation.WireVariable &#64;WireVariable} fields and
 * setters receive variables from XEL, from the resolvers that
 * {@link org.zkoss.zk.ui.select.annotation.VariableResolver &#64;VariableResolver} lists,
 * or from implicit objects such as {@link org.zkoss.zk.ui.Desktop} and
 * {@link org.zkoss.zk.ui.Session};</li>
 * <li>{@link org.zkoss.zk.ui.annotation.Command &#64;Command} methods can be called from
 * client-side JavaScript.</li>
 * </ul>
 *
 * <p>For example, a page applies a composer to a {@code div}:
 * <pre>{@code
 * <div apply="com.foo.CounterComposer">
 *     <combobox id="cb"/>
 *     <label id="totalCount" value="0"/>
 * </div>
 * }</pre>
 * <p>The composer wires the label by its ID and counts the combobox's {@code onChanging}
 * events:
 * <pre><code>
 * public class CounterComposer extends SelectorComposer&lt;Component&gt; {
 *     &#64;Wire
 *     private Label totalCount;
 *     private int total;
 *
 *     &#64;Listen("onChanging = #cb")
 *     public void countChanging(InputEvent event) {
 *         totalCount.setValue(String.valueOf(++total));
 *     }
 * }
 * </code></pre>
 *
 * <p>The selector syntax follows CSS selectors. For example:
 * <pre><code>
 * &#64;Wire("textbox") // every textbox
 * &#64;Wire("#win") // the component whose ID is "win", looked up in the ID space
 * &#64;Wire(".myclass") // components whose sclass contains "myclass"
 * &#64;Wire("label[value = 'My Label']") // labels whose getValue() returns "My Label"
 * &#64;Wire(":first-child") // components that are the first child of their parent
 * &#64;Wire("window textbox") // textboxes that are descendants of a window
 * &#64;Wire("window &gt; textbox") // textboxes that are children of a window
 * &#64;Wire("window + textbox") // textboxes whose previous sibling is a window
 * &#64;Wire("window ~ textbox") // textboxes that follow a sibling window
 * &#64;Wire("window &gt; textbox.myclass:first-child") // conditions can be combined
 * </code></pre>
 * <p>A type selector matches the component name as declared in the language definition,
 * ignoring case. A class selector also matches a component whose zclass equals the class,
 * but only if the component has an sclass. An attribute selector supports the operators
 * {@code =}, {@code ^=}, {@code $=} and {@code *=}, and reads the value from the
 * component's public {@code getXxx} or {@code isXxx} method, or else from its custom
 * attribute. The pseudo classes are {@code :root}, {@code :first-child},
 * {@code :last-child}, {@code :only-child}, {@code :empty}, {@code :nth-child(an+b|odd|even)},
 * {@code :nth-last-child(an+b|odd|even)} and {@code :host}. Selectors separated by
 * commas match the union of their results, and {@code *} matches any component.
 * The same syntax is used by {@link Selectors#find(Component, String)}.
 *
 * <p>The wiring happens in this order: {@link #doBeforeCompose} wires variables;
 * {@link #doBeforeComposeChildren} stores this composer as attributes of the applied
 * component and wires {@code @Command} methods; {@link #doAfterCompose} wires
 * components and event listeners. Just before the applied component processes
 * {@code onCreate}, the {@code @Wire} setters, and the {@code @Wire} fields that are still
 * {@code null} or hold an empty collection, are wired again; just after it, event listeners
 * are wired for the components created since then.
 *
 * @see <a href="https://docs.zkoss.org/zk_dev_ref/mvc/wire_components">Wire Components</a>
 * @see <a href="https://docs.zkoss.org/zk_dev_ref/mvc/wire_event_listeners">Wire Event Listeners</a>
 * @since 6.0.0
 * @author simonpai
 */
public class SelectorComposer<T extends Component> implements Composer<T>, ComposerExt<T>, ComponentCloneListener,
		ComponentActivationListener, java.io.Serializable {

	private static final long serialVersionUID = 5022810317492589463L;
	private static final String ON_WIRE_CLONE = "onWireCloneSelectorComposer";
	private static final String COMPOSER_CLONE = "COMPOSER_CLONE";

	private T _self;
	/** The variable resolvers used to wire {@code @WireVariable} members, never null.
	 * The constructor instantiates one for each class listed by
	 * {@link org.zkoss.zk.ui.select.annotation.VariableResolver &#64;VariableResolver} on this
	 * class and its superclasses below {@code SelectorComposer}; the list is empty if there is
	 * no such annotation.
	 */
	protected final List<VariableResolver> _resolvers;

	//subscription information, for sharing between doBeforeCompose & doAfterCompose
	private Object _subsInfo;

	/** Creates a composer and instantiates the variable resolvers listed by
	 * {@link org.zkoss.zk.ui.select.annotation.VariableResolver &#64;VariableResolver}
	 * on this class and its superclasses, in {@link #_resolvers}.
	 * @throws UiException if a listed resolver cannot be instantiated with its public
	 * no-argument constructor
	 */
	public SelectorComposer() {
		_resolvers = Selectors.newVariableResolvers(getClass(), SelectorComposer.class);
	}

	/** Wires the {@code @WireVariable} fields and setters, resolving the variables against
	 * the given page, and subscribes annotated methods to event queues through the
	 * {@link UtilityHandler}.
	 * <p>A subclass that overrides this method shall call
	 * {@code super.doBeforeCompose(page, parent, compInfo)}, or the variables are not wired.
	 * @return {@code compInfo}, unchanged
	 */
	public ComponentInfo doBeforeCompose(Page page, Component parent, ComponentInfo compInfo) {
		Selectors.wireVariables(page, this, _resolvers);
		_subsInfo = getUtilityHandler().subscribeEventQueues(this);
		return compInfo;
	}

	/** Stores this composer as attributes of the applied component (see
	 * {@link ConventionWires#wireController(Component, Object)}), so EL expressions can refer
	 * to it as, for example, {@code $composer} or {@code myId$composer}, and wires the
	 * {@code @Command} methods so client-side JavaScript can call them.
	 * @param comp the component this composer is applied to
	 */
	public void doBeforeComposeChildren(T comp) throws Exception {
		_self = comp;
		ConventionWires.wireController(comp, this);

		//feature #ZK-2822
		ConventionWires.wireServiceCommand(comp, this);
	}

	/** Wires the {@code @Wire} fields and setters, registers the {@code @Listen} methods as
	 * event listeners, and registers the listeners that wire again around {@code onCreate}
	 * (see the class description).
	 * <p>A subclass that overrides this method shall call
	 * {@code super.doAfterCompose(comp)} first; the wired fields can be used after that call.
	 * @param comp the component this composer is applied to
	 */
	public void doAfterCompose(T comp) throws Exception {
		_self = comp; // just in case
		Selectors.wireComponents(comp, this, false);
		Selectors.wireEventListeners(comp, this); // first event listener wiring

		if (_subsInfo != null) {
			getUtilityHandler().postSubscriptionHandling(_subsInfo, _self);
			_subsInfo = null; //will not use in further lifetime
		}

		// register event to wire variables just before component onCreate
		comp.addEventListener(1000, "onCreate", new BeforeCreateWireListener());
		comp.addEventListener("onCreate", new AfterCreateWireListener());
	}

	/** Returns the component this composer is applied to, or null before
	 * {@link #doBeforeComposeChildren} is called.
	 * @return the applied component, or null
	 * @since 6.0.1
	 */
	protected T getSelf() {
		return _self;
	}

	/** Returns the page of the component this composer is applied to. If that component
	 * is not known or not attached to a page yet, returns the current page of the current
	 * execution, or null if there is no current execution.
	 * @return the page, or null
	 */
	protected Page getPage() {
		if (_self != null) {
			final Page page = _self.getPage();
			if (page != null)
				return page;
		}
		final Execution exec = Executions.getCurrent();
		return exec != null ? ((ExecutionCtrl) exec).getCurrentPage() : null;
	}

	private class BeforeCreateWireListener implements SerializableEventListener<Event> {
		private static final long serialVersionUID = 1L;

		// brought from GenericAutowireComposer
		public void onEvent(Event event) throws Exception {
			// wire components again so some late created object can be wired in (e.g. DataBinder)
			Selectors.wireComponents(event.getTarget(), SelectorComposer.this, true);
			_self.removeEventListener("onCreate", this); // called only once
		}
	}

	private class AfterCreateWireListener implements SerializableEventListener<Event> {
		private static final long serialVersionUID = 1L;

		public void onEvent(Event event) throws Exception {
			// second event listener wiring, for components created since doAfterCompose()
			Selectors.wireEventListeners(_self, SelectorComposer.this);
			_self.removeEventListener("onCreate", this); // called only once
		}
	}

	private static Method _alert;

	/** Shows the given message in a message box, as {@code org.zkoss.zul.Messagebox.show(String)}
	 * does. Does nothing if that class or method is not available.
	 * @param m the message to show
	 * @throws UiException wrapping the exception that {@code Messagebox.show} throws
	 */
	protected void alert(String m) {
		// brought from GenericAutowireComposer
		try {
			if (_alert == null) {
				final Class<?> mboxcls = Classes.forNameByThread("org.zkoss.zul.Messagebox");
				_alert = mboxcls.getMethod("show", new Class[] { String.class });
			}
			_alert.invoke(null, m);
		} catch (InvocationTargetException e) {
			throw UiException.Aide.wrap(e);
		} catch (Exception e) {
			//ignore
		}
	}

	/** Internal use only; do not call it directly. Called when the applied component is
	 * cloned, it returns a new instance of this composer's class for the clone. Within one
	 * execution, the same instance is returned for the same cloned component. An event
	 * posted to the current execution stores the new composer as attributes of the clone
	 * and subscribes it to event queues, because the cloned component may not be attached
	 * to a page yet.
	 * @param comp the clone of the applied component
	 * @return a new instance of this composer's class
	 */
	public Object willClone(Component comp) {
		try {
			//following code refers to GenericAutowireComposer.
			final Execution exec = Executions.getCurrent();
			final int idcode = System.identityHashCode(comp);

			Composer composerClone = (Composer) exec.getAttribute(COMPOSER_CLONE + idcode);
			if (composerClone == null) {
				composerClone = (Composer) Classes.newInstance(getClass(), null);
				exec.setAttribute(COMPOSER_CLONE + idcode, composerClone);

				//cannot call doAfterCompose directly because the clone 
				//component might not be attach to Page yet
				Component post = new AbstractComponent();
				EventListener<Event> l = new CloneDoAfterCompose();
				Event evt = new Event(ON_WIRE_CLONE, post, new Object[] { comp, composerClone });

				//unlike GenericAutowireComposer, 
				//don't add listener to component when cloning, it cause problem/bugs.
				//use a fake component to handle event;
				post.addEventListener(ON_WIRE_CLONE, l);
				Events.postEvent(evt);
			}
			return composerClone;
		} catch (Exception ex) {
			throw UiException.Aide.wrap(ex);
		}
	}

	//wire, called once after clone
	private class CloneDoAfterCompose implements SerializableEventListener<Event>, java.io.Serializable {
		private static final long serialVersionUID = 1L;

		// brought from GenericAutowireComposer
		@SuppressWarnings("unchecked")
		public void onEvent(Event event) throws Exception {
			//we don't need to remove it actually, since target are not at anywhere after event. 
			event.getTarget().removeEventListener(ON_WIRE_CLONE, this);

			final Component clone = (Component) ((Object[]) event.getData())[0];
			final SelectorComposer<Component> composerClone = (SelectorComposer<Component>) ((Object[]) event.getData())[1];
			ConventionWires.wireController(clone, composerClone);
			Selectors.wireVariables(clone.getPage(), this, composerClone._resolvers);
			Selectors.wireComponents(clone, this, false);
			Selectors.wireEventListeners(clone, this);

			Object subsInfo = getUtilityHandler().subscribeEventQueues(composerClone);
			if (subsInfo != null) {
				getUtilityHandler().postSubscriptionHandling(subsInfo, clone);
			}
		}
	}

	/** Wires again, after the session is activated (for example, after it is deserialized
	 * in a clustering environment): the {@code @Wire} and {@code @WireVariable} members
	 * whose {@code rewireOnActivate} is true, the {@code @WireVariable} members of
	 * type {@link org.zkoss.zk.ui.Session} or {@link org.zkoss.zk.ui.WebApp}, all
	 * {@code @Listen} event listeners, the {@code @Command} methods and the event queue
	 * subscriptions.
	 * @param comp the component this composer is applied to
	 */
	public void didActivate(Component comp) {
		// rewire Session, Webapp and some other variable back, depending on
		// annotation
		Selectors.rewireComponentsOnActivate(comp, this);
		Selectors.rewireVariablesOnActivate(comp, this, _resolvers);
		Selectors.rewireEventListeners(comp, this);

		//feature #ZK-2822
		ConventionWires.wireServiceCommand(comp, this);

		Object subsInfo = getUtilityHandler().resubscribeEventQueues(this);
		if (subsInfo != null) {
			getUtilityHandler().postSubscriptionHandling(subsInfo, comp);
		}
	}

	public void willPassivate(Component comp) { // do nothing
	}

	public boolean doCatch(Throwable ex) throws Exception {
		return false;
	}

	public void doFinally() throws Exception { //do nothing
	}

	/** A plug-in that subscribes the methods of a {@link SelectorComposer} to event queues.
	 * The implementation is the class named by the library property
	 * {@code org.zkoss.zk.ui.select.SelectorComposer.UtilityHandler.class}; it must implement
	 * this interface and have a public no-argument constructor. Without the property,
	 * {@link UtilityHandlerImpl} is used, which subscribes nothing. ZK EE sets the property
	 * to an implementation that supports {@code org.zkoss.zkmax.ui.select.annotation.Subscribe}.
	 * @author simonpai
	 * @since 6.0.1
	 */
	public interface UtilityHandler {

		/** Subscribes the annotated methods of the controller to event queues.
		 * @param controller the composer
		 * @return the subscription information to pass to {@link #postSubscriptionHandling},
		 * or null if nothing is subscribed
		 */
		public Object subscribeEventQueues(Object controller);

		/** Subscribes the annotated methods of the controller to event queues again after the
		 * session is activated, for example, after it is deserialized in a clustering
		 * environment.
		 * @param controller the composer
		 * @return the subscription information to pass to {@link #postSubscriptionHandling},
		 * or null if nothing is subscribed
		 */
		public Object resubscribeEventQueues(Object controller);

		/** Completes the subscription once the component the controller is applied to is
		 * available.
		 * @param subsInfo the non-null value returned by {@link #subscribeEventQueues} or
		 * {@link #resubscribeEventQueues}
		 * @param target the component the controller is applied to
		 * @since 6.5.1
		 */
		public void postSubscriptionHandling(Object subsInfo, Object target);
	}

	/** The default {@link UtilityHandler}, which subscribes nothing: the subscribe methods
	 * return null and {@link #postSubscriptionHandling} does nothing. Extend it to override
	 * only the methods you need.
	 * @author simonpai
	 * @since 6.0.1
	 */
	public static class UtilityHandlerImpl implements UtilityHandler {
		private static final long serialVersionUID = 1L;

		/** Subscribes nothing and returns null. */
		public Object subscribeEventQueues(Object controller) {
			return null;
		}

		/** Subscribes nothing and returns null. */
		public Object resubscribeEventQueues(Object controller) {
			return null;
		}

		/** Does nothing. */
		public void postSubscriptionHandling(Object subsInfo, Object target) {
		}
	}

	private static final String UTILITY_HANDLER_KEY = "org.zkoss.zk.ui.select.SelectorComposer.UtilityHandler.class";
	private static UtilityHandler _handler;

	/** Returns the {@link UtilityHandler} in use, loading it on the first call.
	 * @return the handler, never null
	 * @throws UiException if the class named by the library property cannot be
	 * instantiated or does not implement {@link UtilityHandler}; {@link UtilityHandlerImpl}
	 * is used from then on
	 */
	protected static UtilityHandler getUtilityHandler() {
		loadUtilityHandler();
		return _handler;
	}

	private static final void loadUtilityHandler() {
		if (_handler != null)
			return;
		synchronized (SelectorComposer.class) {
			if (_handler != null)
				return;
			String clsName = Library.getProperty(UTILITY_HANDLER_KEY);
			if (clsName != null) {
				try {
					final Object o = Classes.newInstanceByThread(clsName);
					if (!(o instanceof UtilityHandler)) {
						_handler = new UtilityHandlerImpl();
						throw new UiException(
								o.getClass().getName() + " must implement " + UtilityHandler.class.getName());
					}
					_handler = (UtilityHandler) o;
				} catch (Exception ex) {
					_handler = new UtilityHandlerImpl();
					throw UiException.Aide.wrap(ex, "Unable to construct " + clsName);
				}
			} else {
				_handler = new UtilityHandlerImpl();
			}
		}
	}
}
