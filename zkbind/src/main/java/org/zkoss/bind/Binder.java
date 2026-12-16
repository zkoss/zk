/* Binder.java

	Purpose:
		
	Description:
		
	History:
		Jun 22, 2011 9:54:23 AM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

import java.util.Map;
import java.util.Set;

import org.zkoss.bind.sys.BindEvaluatorX;
import org.zkoss.zk.ui.Component;

/**
 * The binder that drives MVVM data binding: it holds the bindings between the attributes of
 * the components under a root component and the properties of a view model, loads values
 * into the components, saves the values that users enter, validates them, and executes the
 * commands of the view model.
 *
 * <p>Applications seldom implement or create a binder: {@link BindComposer} creates an
 * {@link AnnotateBinder} that builds the bindings from the annotations of a ZUL page.
 * Use {@link DefaultBinder} to add bindings by calling the {@code add...Binding} methods
 * of this interface instead.
 *
 * <p>The {@code add...Bindings} methods take {@code beforeCmds} and {@code afterCmds}: when
 * both are {@code null} or empty, the binding is a prompt binding; otherwise it is a
 * conditional binding that runs only before or after the named commands. A prompt load
 * binding loads when its component is loaded, again whenever a property it depends on is
 * notified as changed, and on the {@link #LOAD_EVENT} of the component property if its
 * language definition declares one; a prompt save binding saves whenever the
 * {@link #SAVE_EVENT} of the component property fires. A form-save binding must be
 * conditional. A command name there is a plain name, not an EL expression.
 *
 * @author henrichen
 * @author dennischen
 * @since 6.0.0
 */
public interface Binder {

	/**
	 * The name of the component annotation that declares how ZK Bind binds a component
	 * property, in a language definition ({@code lang-addon.xml}). Its attributes are the
	 * other {@code String} constants of this interface.
	 */
	public static final String ZKBIND = "ZKBIND";

	/**
	 * The attribute of the {@link #ZKBIND} annotation that names the renderer used for
	 * binding, such as the item renderer of a listbox.
	 */
	public static final String RENDERER = "RENDERER";

	/**
	 * The attribute of the {@link #ZKBIND} annotation that names the event that triggers a
	 * load; meaningful only when {@link #ACCESS} is {@code "both"} or {@code "load"}, or is
	 * absent (which means {@code "load"}).
	 */
	public static final String LOAD_EVENT = "LOAD_EVENT";
	/**
	 * The attribute of the {@link #ZKBIND} annotation that names the event that triggers a
	 * save; meaningful only when {@link #ACCESS} is {@code "both"} or {@code "save"}.
	 */
	public static final String SAVE_EVENT = "SAVE_EVENT";
	/**
	 * The attribute of the {@link #ZKBIND} annotation that sets the access direction:
	 * {@code "both"}, {@code "save"} or {@code "load"}. Default: {@code "load"} if absent.
	 */
	public static final String ACCESS = "ACCESS";
	/**
	 * The attribute of the {@link #ZKBIND} annotation that names the system converter of a
	 * special property, such as the {@code selectedItem} of a listbox, which uses
	 * {@link org.zkoss.bind.converter.sys.ListboxSelectedItemConverter}.
	 */
	public static final String CONVERTER = "CONVERTER";
	/**
	 * The attribute of the {@link #ZKBIND} annotation that names the system validator of a
	 * special property.
	 */
	public static final String VALIDATOR = "VALIDATOR";
	/**
	 * The attribute of the {@link #ZKBIND} annotation that names the property loaded in place
	 * of the bound one; for example, the {@code value} of a textbox is loaded into its
	 * {@code rawValue}.
	 */
	public static final String LOAD_REPLACEMENT = "LOAD_REPLACEMENT";
	/**
	 * The attribute of the {@link #ZKBIND} annotation that names the type of the loaded
	 * property; for example, the {@code rawValue} of a textbox is a {@code java.lang.String}.
	 */
	public static final String LOAD_TYPE = "LOAD_TYPE";
	/**
	 * The attribute of the {@link #ZKBIND} annotation that names the property saved in place
	 * of the bound one; for example, the {@code selectedItem} of a selectbox is saved from its
	 * {@code selectedIndex} through a converter.
	 */
	public static final String SAVE_REPLACEMENT = "SAVE_REPLACEMENT";

	/**
	 * The result of {@link #sendCommand(String, Map)} when the command is executed.
	 * @since 8.0.1
	 */
	public static final int COMMAND_SUCCESS = 0;

	/**
	 * The result of {@link #sendCommand(String, Map)} when validation fails and the command is
	 * not executed.
	 * @since 8.0.1
	 */
	public static final int COMMAND_FAIL_VALIDATE = 1;

	/**
	 * Initializes this binder with a root component and a view model, and calls the
	 * {@link org.zkoss.bind.annotation.Init &#64;Init} methods of the view model.
	 * Do not call it when {@link BindComposer} creates the binder: the composer calls it.
	 * @param root the root component of this binder
	 * @param viewModel the view model
	 * @param initArgs the arguments passed to the {@code @Init} methods, or {@code null}
	 * @since 6.0.1
	 */
	public void init(Component root, Object viewModel, Map<String, Object> initArgs);

	/**
	 * Destroys this binder and calls the {@link org.zkoss.bind.annotation.Destroy &#64;Destroy}
	 * methods of the view model.
	 * When {@link BindComposer} creates the binder for a root component with a {@code viewModel}
	 * annotation, ZK calls it when the root component or one of its ancestors is detached, or its
	 * page is destroyed; do not call it yourself. Without that annotation ZK never calls it, so
	 * the {@link org.zkoss.bind.annotation.Destroy &#64;Destroy} methods do not run.
	 * @param root the root component of this binder
	 * @param viewModel the view model
	 * @since 8.5.2
	 */
	public void destroy(Component root, Object viewModel);

	/**
	 * Loads the values of all load bindings of the given component and its descendants into
	 * the components.
	 * @param comp the component to load
	 * @param loadinit whether to load the init bindings too
	 */
	public void loadComponent(Component comp, boolean loadinit);

	/**
	 * Returns the {@link BindEvaluatorX} that this binder uses to evaluate binding
	 * expressions.
	 * @return the evaluator
	 */
	public BindEvaluatorX getEvaluatorX();

	/**
	 * Adds a command binding: the given event of the component executes a command of the
	 * view model.
	 * @param comp the associated component
	 * @param evtnm the name of the event that triggers the command, such as {@code onClick}
	 * @param commandExpr the command expression, which evaluates to the command name
	 * @param commandArgs the arguments of the command, or {@code null}
	 */
	public void addCommandBinding(Component comp, String evtnm, String commandExpr, Map<String, Object> commandArgs);

	/**
	 * Adds a global-command binding: the given event of the component posts a global command
	 * to the event queue of this binder.
	 * @param comp the associated component
	 * @param evtnm the name of the event that triggers the global command, such as
	 * {@code onClick}
	 * @param commandExpr the command expression, which evaluates to the command name
	 * @param commandArgs the arguments of the command, or {@code null}
	 */
	public void addGlobalCommandBinding(Component comp, String evtnm, String commandExpr,
			Map<String, Object> commandArgs);

	/**
	 * Sets the template that renders a property of a component, such as the {@code model}
	 * of a listbox, by an expression that evaluates to the template name.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param attr the associated attribute of the component, such as {@code model}; must not
	 * be {@code null}
	 * @param templateExpr the template expression; must not be {@code null}
	 * @param templateArgs the arguments of the template, or {@code null}
	 */
	public void setTemplate(Component comp, String attr, String templateExpr, Map<String, Object> templateArgs);

	/**
	 * Adds a property-init binding, which loads a component attribute once from an
	 * expression.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param attr the associated attribute of the component, such as {@code label} or
	 * {@code style}; must not be {@code null}
	 * @param initExpr the init expression; must not be {@code null}
	 * @param initArgs the arguments of the binding, or {@code null}
	 * @param converterExpr the converter expression, or {@code null}
	 * @param converterArgs the arguments of the converter, or {@code null}
	 * @throws IllegalArgumentException if {@code initExpr} is {@code null}
	 */
	public void addPropertyInitBinding(Component comp, String attr, String initExpr, Map<String, Object> initArgs,
			String converterExpr, Map<String, Object> converterArgs);

	/**
	 * Adds property-load bindings, which load a component attribute from an expression: a
	 * prompt binding if {@code beforeCmds} and {@code afterCmds} are both {@code null} or
	 * empty, otherwise one conditional binding for each command. Nothing is added if the
	 * {@link #ACCESS} of the attribute's {@link #ZKBIND} annotation is {@code "save"}.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param attr the associated attribute of the component, such as {@code label} or
	 * {@code style}; must not be {@code null}
	 * @param loadExpr the load expression; must not be {@code null}
	 * @param beforeCmds the commands before which to load, or {@code null}
	 * @param afterCmds the commands after which to load, or {@code null}
	 * @param bindingArgs the arguments of the binding, or {@code null}
	 * @param converterExpr the converter expression, or {@code null}
	 * @param converterArgs the arguments of the converter, or {@code null}
	 * @throws IllegalArgumentException if {@code loadExpr} is {@code null}
	 */
	public void addPropertyLoadBindings(Component comp, String attr, String loadExpr, String[] beforeCmds,
			String[] afterCmds, Map<String, Object> bindingArgs, String converterExpr,
			Map<String, Object> converterArgs);

	/**
	 * Adds property-save bindings, which save a component attribute to an expression: a
	 * prompt binding if {@code beforeCmds} and {@code afterCmds} are both {@code null} or
	 * empty, otherwise one conditional binding for each command. Nothing is added, and a
	 * warning may be logged, unless the attribute's {@link #ZKBIND} annotation has an
	 * {@link #ACCESS} of {@code "both"} or {@code "save"} and a {@link #SAVE_EVENT}.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param attr the associated attribute of the component, such as {@code value} or
	 * {@code checked}; must not be {@code null}
	 * @param saveExpr the save expression; must not be {@code null}
	 * @param beforeCmds the commands before which to save, or {@code null}
	 * @param afterCmds the commands after which to save, or {@code null}
	 * @param bindingArgs the arguments of the binding, or {@code null}
	 * @param converterExpr the converter expression, or {@code null}
	 * @param converterArgs the arguments of the converter, or {@code null}
	 * @param validatorExpr the validator expression, or {@code null}
	 * @param validatorArgs the arguments of the validator, or {@code null}
	 * @throws IllegalArgumentException if {@code saveExpr} is {@code null}
	 */
	public void addPropertySaveBindings(Component comp, String attr, String saveExpr, String[] beforeCmds,
			String[] afterCmds, Map<String, Object> bindingArgs, String converterExpr,
			Map<String, Object> converterArgs, String validatorExpr, Map<String, Object> validatorArgs);

	/**
	 * Adds a form-init binding, which initializes a form of a component once from an
	 * expression.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param id the form id; must not be blank
	 * @param initExpr the init expression; must not be {@code null}
	 * @param initArgs the arguments of the binding, or {@code null}
	 * @throws IllegalArgumentException if {@code id} is blank or {@code initExpr} is
	 * {@code null}
	 */
	public void addFormInitBinding(Component comp, String id, String initExpr, Map<String, Object> initArgs);

	/**
	 * Adds form-load bindings, which load a form of a component from an expression: a prompt
	 * binding if {@code beforeCmds} and {@code afterCmds} are both {@code null} or empty,
	 * otherwise one conditional binding for each command.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param id the form id; must not be blank
	 * @param loadExpr the load expression; must not be {@code null}
	 * @param beforeCmds the commands before which to load, or {@code null}
	 * @param afterCmds the commands after which to load, or {@code null}
	 * @param bindingArgs the arguments of the binding, or {@code null}
	 * @throws IllegalArgumentException if {@code id} is blank or {@code loadExpr} is
	 * {@code null}
	 */
	public void addFormLoadBindings(Component comp, String id, String loadExpr, String[] beforeCmds, String[] afterCmds,
			Map<String, Object> bindingArgs);

	/**
	 * Adds form-save bindings, which save a form of a component to an expression, one
	 * conditional binding for each command. A form is always saved by a command, so
	 * {@code beforeCmds} and {@code afterCmds} must not both be {@code null} or empty.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param id the form id; must not be blank
	 * @param saveExpr the save expression; must not be {@code null}
	 * @param beforeCmds the commands before which to save, or {@code null}
	 * @param afterCmds the commands after which to save, or {@code null}
	 * @param bindingArgs the arguments of the binding, or {@code null}
	 * @param validatorExpr the validator expression, or {@code null}
	 * @param validatorArgs the arguments of the validator, or {@code null}
	 * @throws IllegalArgumentException if {@code id} is blank, {@code saveExpr} is
	 * {@code null}, or {@code beforeCmds} and {@code afterCmds} are both {@code null} or empty
	 */
	public void addFormSaveBindings(Component comp, String id, String saveExpr, String[] beforeCmds, String[] afterCmds,
			Map<String, Object> bindingArgs, String validatorExpr, Map<String, Object> validatorArgs);

	/**
	 * Adds a children-init binding, which creates the children of a component once from an
	 * expression.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param initExpr the init expression; must not be {@code null}
	 * @param initArgs the arguments of the binding, or {@code null}
	 * @param converterExpr the converter expression, or {@code null}
	 * @param converterArgs the arguments of the converter, or {@code null}
	 * @throws IllegalArgumentException if {@code initExpr} is {@code null}
	 * @since 6.0.1
	 */
	public void addChildrenInitBinding(Component comp, String initExpr, Map<String, Object> initArgs,
			String converterExpr, Map<String, Object> converterArgs);

	/**
	 * Adds children-load bindings, which create the children of a component from an
	 * expression: a prompt binding if {@code beforeCmds} and {@code afterCmds} are both
	 * {@code null} or empty, otherwise one conditional binding for each command.
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param loadExpr the load expression; must not be {@code null}
	 * @param beforeCmds the commands before which to load, or {@code null}
	 * @param afterCmds the commands after which to load, or {@code null}
	 * @param bindingArgs the arguments of the binding, or {@code null}
	 * @param converterExpr the converter expression, or {@code null}
	 * @param converterArgs the arguments of the converter, or {@code null}
	 * @throws IllegalArgumentException if {@code loadExpr} is {@code null}
	 * @since 6.0.1
	 */
	public void addChildrenLoadBindings(Component comp, String loadExpr, String[] beforeCmds, String[] afterCmds,
			Map<String, Object> bindingArgs, String converterExpr, Map<String, Object> converterArgs);

	/**
	 * Adds a reference binding, which stores a reference to the value of an expression as a
	 * component attribute. It needs a reference binding handler, which ZK PE and EE provide (library
	 * property {@code org.zkoss.bind.ReferenceBindingHandler.class}).
	 *
	 * @param comp the associated component; must not be {@code null}
	 * @param attr the name of the component attribute that holds the reference, such as
	 * {@code myval}; must not be {@code null}
	 * @param loadExpr the load expression; must not be {@code null}
	 * @param bindingArgs the arguments of the binding, or {@code null}
	 * @throws IllegalArgumentException if {@code loadExpr} is {@code null}
	 * @throws org.zkoss.zk.ui.UiException if no reference binding handler is configured, as in ZK CE
	 * @since 6.0.1
	 */
	public void addReferenceBinding(Component comp, String attr, String loadExpr, Map<String, Object> bindingArgs);

	/**
	 * Removes all bindings of this binder that are associated with the given component.
	 * @param comp the component
	 */
	public void removeBindings(Component comp);

	/**
	 * Removes all bindings of this binder that are associated with the given components.
	 * @param comps the components
	 * @since 7.0.2
	 */
	public void removeBindings(Set<Component> comps);

	/**
	 * Removes all bindings of this binder that are associated with the given component and
	 * the given attribute name, event name or form id.
	 * @param comp the associated component
	 * @param key the associated attribute name, event name or form id
	 */
	public void removeBindings(Component comp, String key);

	/**
	 * Returns the converter of the given name: the one the view model's
	 * {@code getConverter(String)} method returns, if it has one and the result is not
	 * {@code null}, otherwise a system-wide converter registered under that name, such as a
	 * built-in one, otherwise an instance of the class of that name if the name contains a
	 * dot, created on first use and then shared.
	 * @param name the converter name
	 * @return the converter of the given name
	 * @throws org.zkoss.zk.ui.UiException if no converter of that name can be found or created
	 */
	public Converter getConverter(String name);

	/**
	 * Returns the validator of the given name: the one the view model's
	 * {@code getValidator(String)} method returns, if it has one and the result is not
	 * {@code null}, otherwise a system-wide validator registered under that name, such as a
	 * built-in one, otherwise an instance of the class of that name if the name contains a
	 * dot, created on first use and then shared.
	 * @param name the validator name
	 * @return the validator of the given name
	 * @throws org.zkoss.zk.ui.UiException if no validator of that name can be found or created
	 */
	public Validator getValidator(String name);

	/**
	 * Notifies the binders that share the event queue of this binder, this one included, that
	 * a property of a bean has changed, so the bindings that depend on it are reloaded.
	 * @param bean the bean whose property has changed
	 * @param property the name of the changed property
	 * @see BindUtils#postNotifyChange(Object, String)
	 */
	public void notifyChange(Object bean, String property);

	/**
	 * Executes a command of the view model immediately.
	 * @param command the command name
	 * @param args the arguments of the command, passed to the command method of the view
	 * model, or {@code null}
	 * @return {@link #COMMAND_SUCCESS}, or {@link #COMMAND_FAIL_VALIDATE} if validation fails
	 * (since 8.0.1)
	 */
	public int sendCommand(String command, Map<String, Object> args);

	/**
	 * Posts a command of the view model to this binder, which queues it and executes it
	 * later.
	 * @param command the command name
	 * @param args the arguments of the command, passed to the command method of the view
	 * model, or {@code null}
	 */
	public void postCommand(String command, Map<String, Object> args);

	/**
	 * Returns the view model of this binder.
	 * @return the view model
	 * @see #setViewModel(Object)
	 */
	public Object getViewModel();

	/**
	 * Sets the view model of this binder.
	 * @param viewModel the view model
	 * @see #getViewModel()
	 */
	public void setViewModel(Object viewModel);

	/**
	 * Adds a phase listener that is notified before and after each phase of the binding life
	 * cycle. The binders that ZK provides, {@link AnnotateBinder} and {@link DefaultBinder},
	 * keep the listeners already registered rather than replacing them.
	 * @param listener the phase listener
	 * @see Phase
	 */
	public void setPhaseListener(PhaseListener listener);

	/**
	 * Returns the root component of this binder.
	 * @return the root component
	 */
	public Component getView();
}