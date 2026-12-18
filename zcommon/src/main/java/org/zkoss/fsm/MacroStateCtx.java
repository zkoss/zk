/* MacroStateCtx.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:05:45 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.fsm;

/**
 * The real power of StateMachine. This extended state allows you to define a
 * sub-StateMachine in a state. The life cycle of the inner state machine is
 * completely determined by the outer one:
 * 1. Upon {@link StateCtx#onLand} is called on the state, 
 * {@link StateMachine#start(Object)} is triggered on the inner machine
 * 2. Upon {@link StateCtx#onReturn} is called on the state, 
 * {@link StateMachine#run(Object)} is triggered on the inner machine
 * 3. Upon {@link StateCtx#onLeave} is called on the state, the inner machine 
 * is terminated.
 * 4. Upon {@link StateCtx#onStop} is called on the state, 
 * {@link StateMachine#onStop(boolean)} is triggered on the inner machine
 * @param <E> the type of the state token of the outer machine
 * @param <C> the type of the input class of the outer machine
 * @param <IN> the type of the input
 * @param <E2> the type of the state token of the inner machine
 * @param <C2> the type of the input class of the inner machine
 * @since 6.0.0
 * @author simonpai
 */
public class MacroStateCtx<E, C, IN, E2, C2> extends StateCtx<E, C, IN> {
	
	/** The inner state machine. */
	protected final StateMachine<E2, C2, IN> _submachine;
	
	/**
	 * Construct a macro state, which consists of a state machine by itself.
	 * @param submachine the inner state machine driven by this state
	 */
	public MacroStateCtx(StateMachine<E2, C2, IN> submachine) {
		super();
		_submachine = submachine;
	}
	
	
	
	/** Starts the inner machine with the input that landed on this state. */
	protected void onLand(IN input, C inputClass, E origin) {
		_submachine.start(input);
	}
	
	/** Feeds the input to the inner machine, which keeps running. */
	protected void onReturn(IN input, C inputClass) {
		_submachine.run(input);
	}
	
	/** Terminates the inner machine, which is reset. */
	protected void onLeave(IN input, C inputClass, E destination) {
		_submachine.terminateAt(input);
	}
	
	/** Forwards the stop to the inner machine. */
	protected void onStop(boolean endOfInput) {
		_submachine.onStop(endOfInput);
	}
	
}
