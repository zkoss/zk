/** ShadowElement.java.

	Purpose:

	Description:

	History:
		5:45:01 PM Oct 22, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.zk.ui;

import java.util.List;

import org.zkoss.zk.ui.ext.AfterCompose;

/**
 * A shadow element is a non-visual element, such as {@code <apply>},
 * {@code <forEach>} and {@code <if>}, that creates, repeats or chooses the
 * components it encloses. The created components, called distributed children,
 * become children of the shadow host ({@link #getShadowHost}), the component
 * that contains the shadow element; the shadow element itself is not rendered.
 * With ZK MVVM, a shadow element can change its content dynamically.
 * The shadow elements themselves are provided by ZK EE.
 *
 * <p>For example, the following creates three labels as children of the
 * vlayout:
 * <pre>{@code
 * <vlayout>
 *     <forEach items="${['Apple', 'Banana', 'Cherry']}">
 *         <label value="${each}"/>
 *     </forEach>
 * </vlayout>
 * }</pre>
 *
 * @author jumperchen
 * @since 8.0.0
 */
public interface ShadowElement extends AfterCompose {

	/**
	 * Returns the owner component that hosts this shadow element.
	 * @return the host component, or null if this shadow element is not attached
	 * to a host
	 */
	public Component getShadowHost();

	/**
	 * Returns the distributed components of this shadow element, including
	 * those of its descendant shadow elements.
	 * <p>
	 * To add or move components, manipulate the children of the host
	 * component instead.
	 *
	 * @param <T> the type of the distributed components
	 * @return a list of distributed components; the list supports only removal
	 */
	public <T extends Component> List<T> getDistributedChildren();

	/**
	 * Detaches this shadow element from its shadow host.
	 */
	public void detach();

	/**
	 * Detaches all distributed components and then re-creates them.
	 * <p>
	 * Call it after you assign new values to the properties of this shadow
	 * element, to re-create the components that reflect the new values.
	 */
	public void recreate();

	/**
	 * Returns the first component of its insertion range.
	 * @return the first component, or null if the range is empty
	 * @since 10.0.0
	 */
	public Component getFirstInsertion();

	/**
	 * Returns the last component of its insertion range.
	 * @return the last component, or null if the range is empty
	 * @since 10.0.0
	 */
	public Component getLastInsertion();


	/**
	 * Returns the next insertion point: a component, a shadow element, or null.
	 * @return a component, a shadow element, or null
	 * @since 10.0.0
	 */
	public Component getNextInsertion();

	/**
	 * Returns the previous insertion point: a component, a shadow element, or null.
	 * @return a component, a shadow element, or null
	 * @since 10.0.0
	 */
	public Component getPreviousInsertion();
}
