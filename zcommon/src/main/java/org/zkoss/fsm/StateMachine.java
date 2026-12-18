/* StateMachine.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:05:45 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.fsm;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * A Finite State Machine implementation. This state machine is callback based,
 * which differs from the standard FSM from textbook. Easier to use and faster 
 * to develop and debug.
 * @param <E> the type of the state token
 * @param <C> the type of the input class
 * @param <IN> the type of the input
 * @since 6.0.0
 * @author simonpai
 */
public abstract class StateMachine<E, C, IN> {
	
	/** The states by token. */
	protected final Map<E, StateCtx<E, C, IN>> _states = 
		new HashMap<E, StateCtx<E, C, IN>>();
	/** The token of the current state, or null if the machine has not started. */
	protected E _current;
	/** Whether the machine is consuming input. */
	protected boolean _run;
	/** The number of inputs accepted since the machine was reset. */
	protected int _step;
	/** Whether the debug mode is on. */
	protected boolean _debug = false;
	
	/**
	 * Construct a state machine
	 */
	public StateMachine() {
		init();
		reset();
	}
	
	
	
	/**
	 * Set debug mode, where {@link #onDebug(String)} is called at certain timing to
	 * assist user develop the state machine
	 * @param mode true to turn the debug mode on
	 * @return this machine
	 */
	public StateMachine<E, C, IN> setDebugMode(boolean mode) {
		_debug = mode;
		return this;
	}
	
	
	
	/**
	 * Set the state by token
	 * @param token the token of the state
	 * @param state the state, which replaces the one of the token
	 * @return the state
	 * @throws IllegalArgumentException if the state is null
	 */
	public StateCtx<E, C, IN> setState(E token, StateCtx<E, C, IN> state) {
		if(state == null) throw new IllegalArgumentException(
				"State cannot be null. Use removeState() to remove a state.");
		_states.put(token, state.setMaster(this));
		return state;
	}
	
	/**
	 * Remove the state by token.
	 * @param token the token of the state, which must have been set
	 * @return the removed state
	 */
	public StateCtx<E, C, IN> removeState(E token) {
		return _states.remove(token).setMaster(null);
	}
	
	/**
	 * Get the state by token. Automatically creates one if it does not exist.
	 * @param token the token of the state
	 * @return the state
	 */
	public StateCtx<E, C, IN> getState(E token) {
		return getState(token, true);
	}
	
	/**
	 * Get the state by token. 
	 * @param token the token of the state
	 * @param autoCreate if true, automatically creates one if it does not exist.
	 * @return the state, or null if it does not exist and autoCreate is false
	 */
	public StateCtx<E, C, IN> getState(E token, boolean autoCreate) {
		StateCtx<E, C, IN> result = _states.get(token);
		if(result == null && autoCreate) 
			_states.put(token, result = new StateCtx<E, C, IN>().setMaster(this));
		return result;
	}
	
	/**
	 * Called at the constructor of state machine
	 */
	protected void init() {}
	
	/**
	 * Determines the initial state upon meeting the input character and class
	 * @param input the first input character
	 * @param inputClass the class of the input
	 * @return the token of the initial state, or null to reject the input
	 */
	protected abstract E getLandingState(IN input, C inputClass);
	
	/**
	 * Determines the class for an input character.
	 * @param input the input character
	 * @return the class of the input, or null to reject the input
	 */
	protected abstract C getClass(IN input);
	
	
	
	/**
	 * This method is called at constructor and when reseting the machine.
	 */
	protected void onReset() {}
	
	/**
	 * This method is called when the machine takes the first character.
	 * @param input the first input character
	 * @param inputClass the class of the input
	 * @param landing the token of the state the machine lands on
	 */
	protected void onStart(IN input, C inputClass, E landing) {}
	
	/**
	 * This method is called before executing a step
	 * @param input the input character
	 * @param inputClass the class of the input
	 * @param origin the token of the current state, or null if the machine has
	 * not started
	 */
	protected void beforeStep(IN input, C inputClass, E origin) {}
	
	/**
	 * This method is called after executing a step, unless the input was rejected
	 * @param input the input character
	 * @param inputClass the class of the input
	 * @param origin the token of the state before the step, or null if the
	 * machine has not started
	 * @param destination the token of the state after the step
	 */
	protected void afterStep(IN input, C inputClass, E origin, E destination) {}
	
	/**
	 * This method is called when the machine stops
	 * @param endOfInput true if the machine stops due to end of input
	 */
	protected void onStop(boolean endOfInput) {}
	
	/**
	 * This method is called when the machine rejects an input character.
	 * The default implementation throws a {@link StateMachineException}.
	 * @param input the rejected input character
	 */
	protected void onReject(IN input) {
		throw new StateMachineException(_step, _current, input);
	}
	
	/**
	 * This method is call at certain situations when debug mode is on.
	 * @param message the debug message
	 * @see #setDebugMode(boolean)
	 */
	protected void onDebug(String message){}
	
	
	
	/**
	 * Feed the machine a stream of characters until they run out or the machine
	 * is suspended. Then {@link #onStop(boolean)} is called. A rejected character
	 * goes to {@link #onReject(Object)}, which throws by default, so
	 * {@code onStop} is called after a rejection only if that method returns.
	 * @param inputs the input characters
	 */
	public final void run(Iterator<IN> inputs) { // TODO: iterable
		_run = true;
		while(_run && inputs.hasNext())
			run(inputs.next());
		
		boolean endOfInput = !inputs.hasNext();
		onStop(endOfInput);
		if(_current != null)
			getState(_current).onStop(endOfInput);
		doDebug("");
		doDebug("Stop");
		doDebug("");
	}
	
	/**
	 * Feed the machine a single character
	 * @param input the input character
	 */
	public final void run(IN input) {
		
		C inputClass = getClass(input);
		
		doDebug("");
		doDebug("Step " + _step);
		doDebug("* Input: " + input + " (" + inputClass + ")");
		
		final E origin = _current;
		E destination = null;
		
		beforeStep(input, inputClass, origin);
		
		if(inputClass == null) {
			doReject(input);
			return;
		}
		if(origin == null){
			destination = getLandingState(input, inputClass);
			if(destination == null) {
				doReject(input);
				return;
			}
			onStart(input, inputClass, destination);
			getState(destination).onLand(input, inputClass, origin);
			
		} else {
			StateCtx<E, C, IN> state = getState(origin);
			
			if(state.isLeaving(input, inputClass)) {
				destination = state.getDestination(input, inputClass);
				if(destination == null) {
					doReject(input);
					return;
				}
				state.onLeave(input, inputClass, destination);
				state.doTransit(input, inputClass);
				getState(destination).onLand(input, inputClass, origin);
				
			} else if(state.isReturning(input, inputClass)) {
				destination = origin;
				state.onReturn(input, inputClass);
				
			} else {
				state.onReject(input, inputClass);
				doReject(input);
				return;
			}
		}
		
		_current = destination;
		
		doDebug("* State: " + origin + " -> " + destination);
		
		afterStep(input, inputClass, origin, destination);
		_step++;
	}
	
	/**
	 * Starts the machine with a stream of input characters.
	 * It resets the machine first.
	 * @param inputs the input characters
	 */
	public final void start(Iterator<IN> inputs) { // TODO: take iterable
		reset();
		run(inputs);
	}
	
	/**
	 * Starts the machine with a single input character.
	 * It resets the machine first.
	 * @param input the input character
	 */
	public final void start(IN input) {
		reset();
		run(input);
	}
	
	/**
	 * Terminates the machine, which is reset to the state before it started.
	 */
	public final void terminate() {
		reset();
	}
	
	
	
	// TODO: enhance
	/**
	 * Return the current state
	 * @return the token of the current state, or null if the machine has not
	 * started or was terminated
	 */
	public E getCurrentState() {
		return _current;
	}
	
	/**
	 * Return true if the machine is stopped
	 * @return true if it is not running and has no current state
	 */
	public boolean isTerminated() {
		return !_run && _current == null;
	}
	
	/**
	 * Return true if the machine is suspended
	 * @return true if it is not running but has a current state
	 */
	public boolean isSuspended() {
		return !_run && _current != null;
	}
	
	
	
	/**
	 * Suspend the machine
	 */
	protected final void suspend() {
		_run = false;
	}
	
	/**
	 * Reject a character
	 * @param input the input character to reject
	 */
	protected final void doReject(IN input) {
		_run = false;
		onReject(input);
	}
	
	/**
	 * Manually send a debug message
	 * @param message the debug message, which is passed to {@link #onDebug} only
	 * when the debug mode is on
	 * @see #onDebug(String)
	 * @see #setDebugMode(boolean)
	 */
	protected final void doDebug(String message) {
		if(_debug) onDebug(message);
	}
	
	private final void reset() {
		_current = null;
		_run = false;
		_step = 0;
		doDebug("");
		doDebug("Reset");
		onReset();
	}
	
	final void terminateAt(IN input) {
		getState(_current).onLeave(input, null, null);
		reset();
	}
	
	
	
	/** The exception thrown when the machine rejects an input. */
	public static class StateMachineException extends RuntimeException {
		private static final long serialVersionUID = -6580348498729948101L;
		
		private int _step;
		private Object _state;
		private Object _input;
		
		/**
		 * Constructs the exception with a default message.
		 * @param step the step at which the input was rejected
		 * @param state the current state
		 * @param input the rejected input
		 */
		public StateMachineException(int step, Object state, Object input) {
			this(step, state, input, "Rejected at step " + step + 
					" with current state: " + state + ", input: " + input);
		}
		
		/**
		 * Constructs the exception with the given message.
		 * @param step the step at which the input was rejected
		 * @param state the current state
		 * @param input the rejected input
		 * @param message the detail message
		 */
		public StateMachineException(int step, Object state, Object input, 
				String message) {
			super(message);
			_step = step;
			_state = state;
			_input = input;
		}
		
		/**
		 * Constructs the exception with a message only, so that {@link #getStep}
		 * returns 0 and {@link #getState} and {@link #getInput} return null.
		 * @param message the detail message
		 */
		public StateMachineException(String message) {
			super(message);
		}
		
		/**
		 * Returns the step at which the input was rejected.
		 * @return the step
		 */
		public int getStep() {
			return _step;
		}
		
		/**
		 * Returns the state the machine was in when the input was rejected.
		 * @return the state
		 */
		public Object getState() {
			return _state;
		}
		
		/**
		 * Returns the rejected input.
		 * @return the input
		 */
		public Object getInput() {
			return _input;
		}
	}
	

}
