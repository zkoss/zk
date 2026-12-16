/* PhaseListener.java

	Purpose:
		
	Description:
		
	History:
		Aug 10, 2011 6:49:34 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

/**
 * A listener that is notified before and after each {@link Phase} of the binding life cycle,
 * for example to log or measure commands, or to intervene in them.
 *
 * <p>Register a listener in {@code zk.xml} in one of these ways:
 * <ul>
 * <li>Since 8.0.0, as a listener; one instance is created and shared by all binders of the
 * application, so it must be thread-safe:
 * <pre>{@code
 * <listener>
 *     <listener-class>foo.BarListener</listener-class>
 * </listener>
 * }</pre></li>
 * <li>Since 6.5.2, with the library property {@code org.zkoss.bind.PhaseListener.class};
 * every binder creates its own instance:
 * <pre>{@code
 * <library-property>
 *     <name>org.zkoss.bind.PhaseListener.class</name>
 *     <value>foo.BarListener</value>
 * </library-property>
 * }</pre></li>
 * </ul>
 * <p>{@link Binder#setPhaseListener(PhaseListener)} adds a listener to one binder.
 * @author henrichen
 * @author dennischen
 * @since 6.0.0
 */
public interface PhaseListener {

	/**
	 * Called before each phase.
	 * @param phase the phase
	 * @param ctx the bind context of the phase
	 */
	public void prePhase(Phase phase, BindContext ctx);

	/**
	 * Called after each phase, even if the phase fails.
	 * @param phase the phase
	 * @param ctx the bind context of the phase
	 */
	public void postPhase(Phase phase, BindContext ctx);
}
