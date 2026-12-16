/* Scope.java

	Purpose:
		
	Description:
		
	History:
		2011/12/16 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

/**
 * The scopes in which {@link ScopeParam} looks up a value. {@link #AUTO} searches several scopes in
 * turn; each of the other constants stands for one implicit scope object of ZK.
 * @author dennis
 * @see ScopeParam
 * @since 6.0.0
 */
public enum Scope {
	/**
	 * Searches, in order, the attributes of the current execution, of the current component and its
	 * ancestors, of the page, the desktop, the session and the web application, and takes the first value
	 * found. It cannot be combined with other scopes.
	 */
	AUTO("auto"),
	/**
	 * Looks up the value in the implicit {@code componentScope}, the attributes of the current component.
	 */
	COMPONENT("componentScope"),
	/**
	 * Looks up the value in the implicit {@code spaceScope}, the attributes of the ID space owner of the
	 * current component.
	 */
	SPACE("spaceScope"),
	/**
	 * Looks up the value in the implicit {@code pageScope}.
	 */
	PAGE("pageScope"),
	/**
	 * Looks up the value in the implicit {@code desktopScope}.
	 */
	DESKTOP("desktopScope"),
	/**
	 * Looks up the value in the implicit {@code sessionScope}.
	 */
	SESSION("sessionScope"),
	/**
	 * Looks up the value in the implicit {@code applicationScope}.
	 */
	APPLICATION("applicationScope"),
	/**
	 * Looks up the value in the implicit {@code executionScope}, the attributes of the current execution.
	 * @since 8.6.0
	 */
	EXECUTION("executionScope");

	private String _name;

	private Scope(String name) {
		this._name = name;
	}

	/**
	 * Returns the name of the implicit object of this scope, such as {@code "sessionScope"}, or
	 * {@code "auto"} for {@link #AUTO}.
	 * @return the scope name
	 */
	public String getName() {
		return _name;
	}
}
