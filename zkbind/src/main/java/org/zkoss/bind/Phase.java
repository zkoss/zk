/* Phase.java

	Purpose:
		
	Description:
		
	History:
		2011/10/25 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

/**
 * The phases of the binding life cycle that a {@link PhaseListener} is notified of.
 *
 * <p>A command runs {@link #COMMAND}, which encloses the whole command and, within it, these
 * phases in this order:
 * <ul>
 * <li>{@link #VALIDATE}: validate the values to save; if validation fails, the remaining
 * phases are skipped</li>
 * <li>{@link #SAVE_BEFORE}: run the save bindings that run before the command</li>
 * <li>{@link #LOAD_BEFORE}: run the load bindings that run before the command</li>
 * <li>{@link #EXECUTE}: execute the command method of the view model</li>
 * <li>{@link #SAVE_AFTER}: run the save bindings that run after the command</li>
 * <li>{@link #LOAD_AFTER}: run the load bindings that run after the command</li>
 * </ul>
 * <p>A global command runs {@link #GLOBAL_COMMAND}, which encloses {@link #EXECUTE}.
 * Each save or load binding runs {@link #SAVE_BINDING} or {@link #LOAD_BINDING} whenever it
 * runs: within a command, on its own trigger event, on the initial load or on a reload after
 * a change notification. A prompt save binding with a validator also runs {@link #VALIDATE}.
 * The binder runs {@link #INITIAL_BINDING} once for each component attribute other than
 * {@code form} and {@code children} that has a {@code @bind}, {@code @load}, {@code @save} or
 * {@code @ref} annotation, while it creates the bindings of that attribute.
 *
 * @author dennis
 * @since 6.0.0
 */
public enum Phase {
	/**
	 * The phase of a whole command.
	 */
	COMMAND,
	/**
	 * The phase of a whole global command.
	 */
	GLOBAL_COMMAND,
	/**
	 * The phase that validates the values to save.
	 */
	VALIDATE,
	/**
	 * The phase that runs the save bindings before a command is executed.
	 */
	SAVE_BEFORE,
	/**
	 * The phase that runs the load bindings before a command is executed.
	 */
	LOAD_BEFORE,
	/**
	 * The phase that executes the command method of the view model.
	 */
	EXECUTE,
	/**
	 * The phase that runs the save bindings after a command is executed.
	 */
	SAVE_AFTER,
	/**
	 * The phase that runs the load bindings after a command is executed.
	 */
	LOAD_AFTER,
	/**
	 * The phase of one save binding.
	 */
	SAVE_BINDING,
	/**
	 * The phase of one load binding.
	 */
	LOAD_BINDING,
	/**
	 * The phase that creates the bindings of a component attribute from its {@code @bind},
	 * {@code @load}, {@code @save} and {@code @ref} annotations; not run for the {@code form} or
	 * {@code children} attribute.
	 * @since 8.0.0
	 */
	INITIAL_BINDING
}
