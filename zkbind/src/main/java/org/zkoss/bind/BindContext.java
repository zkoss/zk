/* BindContext.java

	Purpose:
		
	Description:
		
	History:
		Jun 22, 2011 9:50:12 AM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

import java.util.Map;

import org.zkoss.bind.sys.Binding;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;

/**
 * The context of one binding operation, such as a load, a save, a validation or a command:
 * it gives access to the binder, the binding, the component, the triggering event, and the
 * arguments given to the command, the binding, the converter and the validator.
 * A {@link Converter} receives it in {@code coerceToUi} and {@code coerceToBean}, and a
 * {@link PhaseListener} in {@code prePhase} and {@code postPhase}.
 * @author henrichen
 * @since 6.0.0
 */
public interface BindContext {
	/**
	 * Returns the binder of this context.
	 * @return the binder
	 */
	public Binder getBinder();

	/**
	 * Returns the binding of this context.
	 * @return the binding, or {@code null} if the operation does not involve one binding,
	 * such as a global command
	 */
	public Binding getBinding();

	/**
	 * Returns the value of the given key in this context.
	 * @param key the key
	 * @return the value, or {@code null} if none
	 * @see #setAttribute(Object, Object)
	 */
	public Object getAttribute(Object key);

	/**
	 * Sets the value of the given key in this context. The contexts that ZK's binders create
	 * remove the key when the value is {@code null}.
	 * @param key the key
	 * @param value the value
	 * @return the previous value of the key, or {@code null} if none
	 * @see #getAttribute(Object)
	 */
	public Object setAttribute(Object key, Object value);

	/**
	 * Returns all attributes of this context.
	 * @return a read-only view of the attributes
	 */
	public Map<Object, Object> getAttributes();

	/**
	 * Returns whether the operation is a save.
	 * @return {@code true} if saving a value to the view model
	 */
	public boolean isSave();

	/**
	 * Returns the name of the command of this context.
	 * @return the command name, or {@code null} if no command is involved; during
	 * {@link Phase#INITIAL_BINDING}, the name of the component attribute whose bindings are being created
	 */
	public String getCommandName();

	/**
	 * Returns the component of this context.
	 * @return the component
	 */
	public Component getComponent();

	/**
	 * Returns the event that triggered the operation, such as the event that triggered a
	 * command.
	 * @return the event, or {@code null} if no event is involved
	 */
	public Event getTriggerEvent();

	/**
	 * Returns the command argument of the given name, as in
	 * {@code @command('save', item=each)}.
	 * @param key the argument name
	 * @return the argument value, or {@code null} if none
	 */
	public Object getCommandArg(String key);

	/**
	 * Returns the binding argument of the given name, as in
	 * {@code @load(vm.name, myArg='a')}.
	 * @param key the argument name
	 * @return the argument value, or {@code null} if none
	 */
	public Object getBindingArg(String key);

	/**
	 * Returns the converter argument of the given name, as in
	 * {@code @converter('formattedDate', format='yyyy/MM/dd')}.
	 * @param key the argument name
	 * @return the argument value, or {@code null} if none
	 */
	public Object getConverterArg(String key);

	/**
	 * Returns the validator argument of the given name, as in
	 * {@code @validator('beanValidator', key='fn')}.
	 * @param key the argument name
	 * @return the argument value, or {@code null} if none
	 */
	public Object getValidatorArg(String key);
}
