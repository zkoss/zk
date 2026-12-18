/* StateCtx.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:05:45 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.fsm;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * A context for a State in a StateMachine, holding returning and transition
 * information.
 * @param <E> the type of the state token
 * @param <C> the type of the input class
 * @param <IN> the type of the input
 * @since 6.0.0
 * @author simonpai
 */
public class StateCtx<E, C, IN> {
	
	/** The owner state machine, or null if this state is not attached. */
	protected StateMachine<E, C, IN> _machine;
	
	/** Whether this state returns to itself on any input not handled otherwise. */
	protected boolean _returnAll = false;
	/** The input classes that make this state return to itself. */
	protected final Set<C> _returners = new HashSet<C>();
	/** The individual inputs that make this state return to itself. */
	protected final Set<IN> _minorReturners = new HashSet<IN>();
	/** The destination state by input class. */
	protected final Map<C, E> _transitions = new HashMap<C, E>();
	/** The transition callbacks by input class. */
	protected final Map<C, TransitionListener<IN, C>> _transitionListeners = 
		new HashMap<C, TransitionListener<IN, C>>();
	/** The destination state by individual input. */
	protected final Map<IN, E> _minorTransitions = new HashMap<IN, E>();
	/** The transition callbacks by individual input. */
	protected final Map<IN, TransitionListener<IN, C>> _minorTransitionListeners = 
		new HashMap<IN, TransitionListener<IN, C>>();
	
	/**
	 * Creates a new state context
	 */
	public StateCtx() {
		init();
	}
	
	/**
	 * Sets the owner state machine.
	 * @param master the owner machine, or null to detach this state
	 * @return this state
	 */
	protected StateCtx<E, C, IN> setMaster(StateMachine<E, C, IN> master) {
		_machine = master;
		return this;
	}
	
	
	
	/**
	 * Initialization method called at the constructor
	 */
	protected void init(){}
	
	/**
	 * Add an input class for returning to this state
	 * @param inputClasses the input classes
	 * @return this state
	 */
	public StateCtx<E, C, IN> addReturningClasses(C ... inputClasses) {
		for(C c : inputClasses) _returners.add(c);
		return this;
	}
	
	/**
	 * Add multiple input classes for returning to this state
	 * @param collection the input classes
	 * @return this state
	 */
	public StateCtx<E, C, IN> addReturningClasses(Collection<C> collection) {
		_returners.addAll(collection);
		return this;
	}
	
	/**
	 * Add input characters for returning to this state
	 * @param inputs the inputs
	 * @return this state
	 */
	public StateCtx<E, C, IN> addReturningInputs(IN ... inputs) {
		for(IN i : inputs) _minorReturners.add(i);
		return this;
	}
	
	/**
	 * Add input characters for returning to this state
	 * @param collection the inputs
	 * @return this state
	 */
	public StateCtx<E, C, IN> addReturningInputs(Collection<IN> collection) {
		_minorReturners.addAll(collection);
		return this;
	}
	
	/**
	 * Set whether returns to this state upon meeting unspecified characters 
	 * @param returnAll true to return to this state on any input that has no
	 * transition
	 * @return this state
	 */
	public StateCtx<E, C, IN> setReturningAll(boolean returnAll) {
		_returnAll = returnAll;
		return this;
	}
	
	/**
	 * Add a transition rule, replacing the rule of the same input class and
	 * removing its callback.
	 * @param inputClass the input class that triggers the transition
	 * @param destination the destination state
	 * @return this state
	 */
	public StateCtx<E, C, IN> addTransition(C inputClass, E destination) {
		return addTransition(inputClass, destination, null);
	}
	
	/**
	 * Add a transition rule with a callback, replacing the rule of the same
	 * input class.
	 * @param inputClass the input class that triggers the transition
	 * @param destination the destination state
	 * @param callback the callback invoked on the transition, or null to
	 * have none
	 * @return this state
	 */
	public StateCtx<E, C, IN> addTransition(C inputClass, E destination, 
			TransitionListener<IN, C> callback) {
		_transitions.put(inputClass, destination);
		if(callback == null)
			_transitionListeners.remove(inputClass);
		else
			_transitionListeners.put(inputClass, callback);
		return this;
	}
	
	/**
	 * Add multiple transitions
	 * @param destination the destination state
	 * @param inputClasses the input classes that trigger the transition
	 * @return this state
	 */
	public StateCtx<E, C, IN> addTransitions(E destination, C ... inputClasses) {
		return addTransitions(destination, null, inputClasses);
	}
	
	/**
	 * Add multiple transitions with a callback
	 * @param destination the destination state
	 * @param callback the callback invoked on the transition, or null to
	 * have none
	 * @param inputClasses the input classes that trigger the transition
	 * @return this state
	 */
	public StateCtx<E, C, IN> addTransitions(E destination, 
			TransitionListener<IN, C> callback, C ... inputClasses) {
		for(C c : inputClasses)
			addTransition(c, destination, callback);
		return this;
	}
	
	/**
	 * Add a transition. Same as {@link #addTransition(Object, Object)}, 
	 * and only differs in return value.
	 * @param inputClass the input class that triggers the transition
	 * @param destination the destination state
	 * @return destination state.
	 */
	public StateCtx<E, C, IN> addRoute(C inputClass, E destination) {
		return addRoute(inputClass, destination, null);
	}
	
	/**
	 * Add a transition with callback. 
	 * Same as {@link #addTransition(Object, Object, TransitionListener)}, 
	 * and only differs in return value.
	 * @param inputClass the input class that triggers the transition
	 * @param destination the destination state
	 * @param callback the callback invoked on the transition, or null to
	 * have none
	 * @return destination state.
	 */
	public StateCtx<E, C, IN> addRoute(C inputClass, E destination, 
			TransitionListener<IN, C> callback) {
		addTransition(inputClass, destination, callback);
		return _machine.getState(destination);
	}
	
	/**
	 * Add multiple transitions. 
	 * Same as {@link #addTransitions(Object, Object...)}, 
	 * and only differs in return value.
	 * @param destination the destination state
	 * @param inputClasses the input classes that trigger the transition
	 * @return destination state.
	 */
	public StateCtx<E, C, IN> addRoutes(E destination, C ... inputClasses) {
		return addRoutes(destination, null, inputClasses);
	}
	
	/**
	 * Add multiple transitions with a callback. 
	 * Same as {@link #addTransitions(Object, TransitionListener, Object...)}, 
	 * and only differs in return value.
	 * @param destination the destination state
	 * @param callback the callback invoked on the transition, or null to
	 * have none
	 * @param inputClasses the input classes that trigger the transition
	 * @return destination state.
	 */
	public StateCtx<E, C, IN> addRoutes(E destination, 
			TransitionListener<IN, C> callback, C ... inputClasses) {
		addTransitions(destination, callback, inputClasses);
		return _machine.getState(destination);
	}
	
	/**
	 * Add a transition for a character.
	 * @param input the input that triggers the transition
	 * @param destination the destination state
	 * @return this state
	 */
	public StateCtx<E, C, IN> addMinorTransition(IN input, E destination) {
		return addMinorTransition(input, destination, null);
	}
	
	/**
	 * Add a transition for a character with a callback
	 * @param input the input that triggers the transition
	 * @param destination the destination state
	 * @param callback the callback invoked on the transition, or null to
	 * have none
	 * @return this state
	 */
	public StateCtx<E, C, IN> addMinorTransition(IN input, E destination, 
			TransitionListener<IN, C> callback) {
		_minorTransitions.put(input, destination);
		if(callback == null)
			_minorTransitionListeners.remove(input);
		else
			_minorTransitionListeners.put(input, callback);
		return this;
	}
	
	/**
	 * Add multiple transitions for characters
	 * @param destination the destination state
	 * @param inputs the inputs that trigger the transition
	 * @return this state
	 */
	public StateCtx<E, C, IN> addMinorTransitions(E destination, IN ... inputs) {
		return addMinorTransitions(destination, null, inputs);
	}
	
	/**
	 * Add multiple transitions for characters with a callback
	 * @param destination the destination state
	 * @param callback the callback invoked on the transition, or null to
	 * have none
	 * @param inputs the inputs that trigger the transition
	 * @return this state
	 */
	public StateCtx<E, C, IN> addMinorTransitions(E destination, 
			TransitionListener<IN, C> callback, IN ... inputs) {
		for(IN i : inputs)
			addMinorTransition(i, destination, callback);
		return this;
	}
	
	/**
	 * Add a transition for a character. 
	 * Same as {@link #addMinorTransition(Object, Object)}, 
	 * and only differs in return value.
	 * @param input the input that triggers the transition
	 * @param destination the destination state
	 * @return destination state
	 */
	public StateCtx<E, C, IN> addMinorRoute(IN input, E destination) {
		return addMinorRoute(input, destination, null);
	}
	
	/**
	 * Add a transition for a character with callback. 
	 * Same as {@link #addMinorTransition(Object, Object, TransitionListener)}, 
	 * and only differs in return value.
	 * @param input the input that triggers the transition
	 * @param destination the destination state
	 * @param callback the callback invoked on the transition, or null to
	 * have none
	 * @return destination state
	 */
	public StateCtx<E, C, IN> addMinorRoute(IN input, E destination, 
			TransitionListener<IN, C> callback) {
		addMinorTransition(input, destination, callback);
		return _machine.getState(destination);
	}
	
	/**
	 * Add multiple transitions for characters. 
	 * Same as {@link #addMinorTransitions(Object, Object...)}, 
	 * and only differs in return value.
	 * @param destination the destination state
	 * @param inputs the inputs that trigger the transition
	 * @return destination state
	 */
	public StateCtx<E, C, IN> addMinorRoutes(E destination, IN ... inputs) {
		return addMinorRoutes(destination, null, inputs);
	}
	
	/**
	 * Add multiple transitions for characters with a callback. 
	 * Same as {@link #addMinorTransitions(Object, TransitionListener, Object...)}, 
	 * and only differs in return value.
	 * @param destination the destination state
	 * @param callback the callback invoked on the transition, or null to
	 * have none
	 * @param inputs the inputs that trigger the transition
	 * @return destination state
	 */
	public StateCtx<E, C, IN> addMinorRoutes(E destination, 
			TransitionListener<IN, C> callback, IN ... inputs) {
		addMinorTransitions(destination, callback, inputs);
		return _machine.getState(destination);
	}
	
	
	
	/**
	 * Returns true if this state returns to itself by default, unless meeting
	 * specified characters or classes.
	 * @return the value set by {@link #setReturningAll}
	 */
	public boolean isReturningAll(){
		return _returnAll;
	}
	
	/**
	 * Returns true if this state returns to itself upon meeting the character
	 * or the class.
	 * @param input the input character
	 * @param inputClass the class of the input
	 * @return true if returning-all is set, or the input or its class was added
	 * as a returner
	 */
	public boolean isReturning(IN input, C inputClass) {
		return _returnAll || _returners.contains(inputClass) || 
			_minorReturners.contains(input);
	}
	
	/**
	 * Returns true if the machine is leaving this state upon meeting the 
	 * character or the class.
	 * @param input the input character
	 * @param inputClass the class of the input
	 * @return true if a transition is registered for the input or its class
	 */
	public boolean isLeaving(IN input, C inputClass) {
		return _transitions.containsKey(inputClass) || 
			_minorTransitions.containsKey(input);
	}
	
	/**
	 * Returns the destination state upon meeting the character or the class.
	 * A transition registered for the character wins over one for the class.
	 * @param input the input character
	 * @param inputClass the class of the input
	 * @return the destination, or null if no transition is registered
	 */
	public E getDestination(IN input, C inputClass) {
		E result = _minorTransitions.get(input);
		return (result != null)? result : _transitions.get(inputClass);
	}
	
	
	
	/**
	 * This method is called when the machine enters this state
	 * @param input the input character that caused the transition
	 * @param inputClass the class of the input
	 * @param origin the state the machine came from, or null if it has just
	 * started
	 */
	protected void onLand(IN input, C inputClass, E origin) {}
	
	/**
	 * This method is called when the machine returns to the same state
	 * @param input the input character
	 * @param inputClass the class of the input
	 */
	protected void onReturn(IN input, C inputClass) {}
	
	/**
	 * This method is called when the machine rejects the input on this state
	 * @param input the rejected input character
	 * @param inputClass the class of the input
	 */
	protected void onReject(IN input, C inputClass) {}
	
	/**
	 * This method is called when the machine leaves this state
	 * @param input the input character that caused the transition
	 * @param inputClass the class of the input, or null if the machine is
	 * terminated by an outer machine
	 * @param destination the next state, or null if the machine is terminated
	 * by an outer machine
	 */
	protected void onLeave(IN input, C inputClass, E destination) {}
	
	/**
	 * This method is called when the machine stops on this state
	 * @param endOfInput true if the machine stops due to end of input
	 */
	protected void onStop(boolean endOfInput) {}
	
	/**
	 * A callback invoked when a transition is taken.
	 * @param <IN> the type of the input
	 * @param <C> the type of the input class
	 */
	public interface TransitionListener<IN, C> {
		/**
		 * Called when the machine leaves the state by the transition this
		 * listener is registered on.
		 * @param input the input character
		 * @param inputClass the class of the input
		 */
		public void onTransit(IN input, C inputClass);
	}
	
	
	
	void doTransit(IN input, C inputClass) {
		TransitionListener<IN, C> c = _transitionListeners.get(inputClass);
		if(c != null) c.onTransit(input, inputClass);
		c = _minorTransitionListeners.get(input);
		if(c != null) c.onTransit(input, inputClass);
	}
}
