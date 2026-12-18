/* BinderCtrl.java

	Purpose:
		
	Description:
		
	History:
		2011/11/7 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.sys;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.zkoss.bind.Binder;
import org.zkoss.bind.Form;
import org.zkoss.bind.PhaseListener;
import org.zkoss.bind.sys.debugger.BindingAnnotationInfoChecker;
import org.zkoss.bind.sys.debugger.BindingExecutionInfoCollector;
import org.zkoss.bind.sys.tracker.Tracker;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.EventQueues;

/**
 * An addition interface to {@link Binder}
 * that is used for implementation or tools. <br/>
 *  <br/>
 * Application developers rarely need to access methods in this interface.
 * @author dennis
 * @author jumperchen
 * @since 6.0.0
 */
public interface BinderCtrl {
	/**
	 * Default queue name of a binder to share the bean notification and global commands
	 */
	public static final String DEFAULT_QUEUE_NAME = "$ZKBIND_DEFQUE$";

	/**
	 * Default queue scope of a binder to share the bean notification and global commands
	 */
	public static final String DEFAULT_QUEUE_SCOPE = EventQueues.DESKTOP;

	/**
	 * PhaseListener key
	 */
	public static final String PHASE_LISTENER_CLASS_KEY = "org.zkoss.bind.PhaseListener.class";

	/**
	 * Key of the relation from viewmodel id to binder
	 */
	public static final String VIEWMODELID_BINDER_MAP_KEY = "org.zkoss.bind.vmId_binder";

	//control keys
	/**
	 * Internal use only: the attribute key holding the current {@link Binding}.
	 */
	public static final String BINDING = "$BINDING$";
	/**
	 * Internal use only: the attribute key holding the {@link Binder} of a component.
	 */
	public static final String BINDER = "$BINDER$";
	/**
	 * Internal use only: the attribute key holding the current bind context.
	 */
	public static final String BINDCTX = "$BINDCTX$";
	/**
	 * Internal use only: the attribute key holding the variable name of a
	 * collection item.
	 */
	public static final String VAR = "$VAR$"; //variable name in a collection
	/**
	 * Internal use only: the attribute key of the view model in the root component.
	 */
	public static final String VM = "$VM$";
	/**
	 * Internal use only: the attribute key of the properties to be notified as changed.
	 */
	public static final String NOTIFYS = "$NOTIFYS$"; //changed properties to be notified
	/**
	 * Internal use only: the attribute key of the properties to be validated.
	 */
	public static final String VALIDATES = "$VALIDATES$"; //properties to be validated
	/**
	 * Internal use only: the attribute key of the source path that triggers
	 * {@code @DependsOn} tracking.
	 */
	public static final String SRCPATH = "$SRCPATH$"; //source path that trigger @DependsOn tracking
	/**
	 * Internal use only: the attribute key of the component that a dependency
	 * belongs to.
	 */
	public static final String DEPENDS_ON_COMP = "$DEPENDS_ON_COMP";
	/**
	 * Internal use only: marks a component whose bind renderer is installed.
	 */
	public static final String RENDERER_INSTALLED = "$RENDERER_INSTALLED$";
	/**
	 * Internal use only: marks the root component of a nested binder whose bindings
	 * were removed on detach, so that they are initialized again when it is attached.
	 */
	public static final String REMOVE_BINDINGS = "$REMOVE_BINDINGS$";
	/**
	 * Internal use only: the attribute key for enabling the template model.
	 */
	public static final String IS_TEMPLATE_MODEL_ENABLED_ATTR = "$isTemplateModelEnabled$"; // for template model enable, internal use only

	/**
	 * Internal use only: the component attribute key of the expression of the last
	 * loaded form bean.
	 */
	public static final String LOAD_FORM_EXPRESSION = "$LOAD_FORM_EXPR$"; //The attribute name of a loaded bean class, internal use only
	/**
	 * Internal use only: an internal control key of the component of a loaded form
	 * bean.
	 */
	public static final String LOAD_FORM_COMPONENT = "$LOAD_FORM_COMP$"; //The attribute name of a loaded bean class, internal use only

	/**
	 * Internal use only: when set to true, the current binding is not added to the
	 * tracker, e.g. in an init binding.
	 */
	public static final String IGNORE_TRACKER = "$IGNORE_TRACKER$"; //ignore adding currently binding to tracker, ex in init

	/**
	 * Internal use only: when true, the reference binding itself is returned
	 * instead of its nested value during EL evaluation.
	 */
	public static final String IGNORE_REF_VALUE = "$IGNORE_REF_VALUE$"; //ignore getting nested value form ref-binding when doing el evaluation.
	/**
	 * Internal use only: when true, the cache of a reference binding is invalidated
	 * after its nested value is read during EL evaluation.
	 */
	public static final String INVALIDATE_REF_VALUE = "$INVALIDATE_REF_VALUE$"; //invalidate getting nested value form ref-binding when doing el evaluation.

	/**
	 * Internal use only: set while the equal beans of the saved bean are updated,
	 * to stop the update from recursing.
	 */
	public static final String SAVE_BASE = "$SAVE_BASE$"; //bean base of a save operation
	/**
	 * Internal use only: the name of the event that initializes and loads the
	 * bindings of a component.
	 */
	public static final String ON_BIND_INIT = "onBindInit";
	/**
	 * Internal use only: the name of the event that cleans up the bindings of a
	 * component.
	 */
	public static final String ON_BIND_CLEAN = "onBindClean";
	/**
	 * Internal use only: the prefix of the name of the component attribute that
	 * holds the collection model; the component UUID follows.
	 */
	public static final String MODEL = "$MODEL$"; //collection model for index tracking

	//private control key
	/**
	 * Internal use only: the attribute key of the form id stored in a component.
	 */
	public static final String FORM_ID = "$FORM_ID$";
	/**
	 * Internal use only: an internal control key.
	 */
	public static final String CHILDREN_ATTR = "$CHILDREN$";
	/**
	 * Internal use only: the attribute key of the activator stored in the root
	 * component.
	 */
	public static final String ACTIVATOR = "$ACTIVATOR$"; //the activator that is stored in root comp

	// since ZK 8.0.0
	/**
	 * Internal use only: marks a shadow element while its bindings are being
	 * initialized.
	 * @since 8.0.0
	 */
	public static final String BINDRENDERING = "$BINDRENDERING$"; //for bind renderer to use

	//ZK-2545 - Children binding support list model
	/**
	 * Internal use only: the attribute key of the components rendered by a
	 * children binding.
	 */
	public static final String CHILDREN_BINDING_RENDERED_COMPONENTS = "$CHILDREN_BINDING_RENDERED_COMPONENTS$";
	/**
	 * Internal use only: the attribute key of the model of a children binding.
	 */
	public static final String CHILDREN_BINDING_MODEL = "$CHILDREN_BINDING_MODEL$";
	/**
	 * Internal use only: the attribute key of the model listener of a children
	 * binding.
	 */
	public static final String CHILDREN_BINDING_MODEL_LISTENER = "$CHILDREN_BINDING_MODEL_LISTENER$";

	// since ZK 8.0.2
	// CLIENT_INFO is also declared in ClientInfoEvent
	/**
	 * Internal use only: the argument key of the client information of a command.
	 * @since 8.0.2
	 */
	public static final String CLIENT_INFO = "$ZKCLIENTINFO$";
	/**
	 * Internal use only: the prefix of the keys of {@link #getMatchMediaValue()}
	 * and of the command names generated for {@code @MatchMedia} values.
	 * @since 8.0.2
	 */
	public static final String MATCHMEDIAVALUE_PREFIX = "$$ZKMATCHMEDIA$$";

	// since ZK 9.0.1
	/**
	 * Internal use only: the argument key of the upload event of a command.
	 * @since 9.0.1
	 */
	public static final String CLIENT_UPLOAD_INFO = "$ZKCLIENTUPLOADINFO$";

	/**
	 * Add a association between formId and a associated save binding(save binding inside a form), the form has to exist in the parent components
	 * @param associatedComp associated component inside a form binding
	 * @param formId the form id
	 * @param saveBinding the nested save binding in side a form binding
	 * @param fieldName the associated form fieldName for the associated save binding
	 * @throws org.zkoss.zk.ui.UiException if the binder is not initialized, or if
	 * neither the associated component nor any of its ancestors holds a form with
	 * the form id
	 * @since 6.0.1
	 */
	public void addFormAssociatedSaveBinding(Component associatedComp, String formId, SaveBinding saveBinding,
			String fieldName);

	/**
	 * Get associated save bindings of a form in a component
	 * @param formComp the component that contains the form
	 * @return a copy, in the order of association, of all the associated save bindings
	 * of the form; an empty set if none
	 */
	public Set<SaveBinding> getFormAssociatedSaveBindings(Component formComp);

	/**
	 * Store the form in the component with id.
	 * Storing a form again with the same id replaces the previous form.
	 * @param comp the component to store the form
	 * @param id the form id
	 * @param form the form instance
	 * @throws IllegalArgumentException if the component already stores a form with
	 * another id
	 */
	public void storeForm(Component comp, String id, Form form);

	/**
	 * Get the form of the component
	 * @param comp the component has the form
	 * @param id the form id
	 * @return the form if there is a form inside the component with the id,
	 * otherwise null
	 */
	public Form getForm(Component comp, String id);

	/**
	 * Returns associated dependency tracker of this binder.
	 * @return associated dependency tracker of this binder.
	 */
	public Tracker getTracker();

	/**
	 * Get the {@link ValidationMessages}
	 * @return null if no one set the instance by {@link #setValidationMessages(ValidationMessages)}
	 */
	public ValidationMessages getValidationMessages();

	/**
	 * Set the {@link ValidationMessages}
	 * @param messages the {@link ValidationMessages}
	 */
	public void setValidationMessages(ValidationMessages messages);

	/**
	 * is there a validator on the attribute of component
	 * @param comp the component to check
	 * @param attr the attribute to check
	 * @return true if there is a validator
	 */
	public boolean hasValidator(Component comp, String attr);

	/**
	 * get the template resolver that sets by {@link Binder#setTemplate(Component, String, String, java.util.Map)}
	 * @param comp the component has resolvers
	 * @param attr the attribute to get the resolver
	 * @return the resolver, null if not existed.
	 */
	public TemplateResolver getTemplateResolver(Component comp, String attr);

	/**
	 * get all load prompt binding of the component and attribute
	 * @param comp the component is relative to the bindings
	 * @param attr the attribute is relative to the bindings
	 * @return a new list of the prompt-load-bindings; empty if there is none
	 */
	public List<Binding> getLoadPromptBindings(Component comp, String attr);

	/**
	 * Returns the {@link PhaseListener}s of this binder.
	 * @return the registered {@link PhaseListener}s
	 */
	public List<PhaseListener> getPhaseListeners();

	/**
	 * Add the {@link PhaseListener}
	 * @param listener the listener to add
	 * @since 8.0.0
	 */
	public void addPhaseListener(PhaseListener listener);

	/**
	 * check if binder is in activating state
	 * @return true if binder is currently in activating state
	 * @since 6.0.1
	 */
	public boolean isActivating();

	/**
	 * Internal use only.
	 * Check and init queue
	 * @since 10.0.0
	 */
	public void initQueue();

	/**
	 * Internal use only.
	 * Check and init Activator
	 * @since 10.0.0
	 */
	public void initActivator();

	/** 
	 * get binding execution info collector
	 * @return the collector instance or null if no collector is existed
	 * @since 6.5.2 
	 */
	public BindingExecutionInfoCollector getBindingExecutionInfoCollector();

	/** 
	 * get binding annotation info checker
	 * @return the collector instance or null if no collector is existed
	 * @since 6.5.2 
	 */
	public BindingAnnotationInfoChecker getBindingAnnotationInfoChecker();

	/**
	 * Returns the queue name of this binder
	 * @return the queue name
	 * @since 8.0.0
	 */
	public String getQueueName();

	/**
	 * Returns the queue scope of this binder
	 * @return the queue scope
	 * @since 8.0.0
	 */
	public String getQueueScope();

	/**
	 * Adds a field name for saving with the given Form.
	 * @param form the form
	 * @param fieldName field name to be saved into.
	 * @since 8.0.0
	 */
	public void addSaveFormFieldName(Form form, String fieldName);

	/**
	 * Adds all field names for saving with the given Form.
	 * @param form the form
	 * @param fieldNames field name to be saved into.
	 * @since 8.0.0
	 */
	public void addSaveFormFieldName(Form form, Set<String> fieldNames);

	/**
	 * Returns all field names for saving with the given Form.
	 * @param self the form
	 * @return the field names; an empty set if none
	 * @since 8.0.0
	 */
	public Set<String> getSaveFormFieldNames(Form self);

	/**
	 * Remove all field names for saving with the given Form.
	 * @param self the form
	 * @return the removed field names; an empty set if none
	 * @since 8.0.0
	 */
	public Set<String> removeSaveFormFieldNames(Form self);

	/**
	 * Returns an unmodifiable Map containing all the MatchMedia annotation values of this binder.
	 * If there's no MatchMedia annotation, it returns an empty Map.
	 * @return the annotated view model methods, keyed by the
	 * {@link #MATCHMEDIAVALUE_PREFIX} followed by the trimmed annotation value
	 * @since 8.0.2
	 */
	public Map<String, Method> getMatchMediaValue();
}
