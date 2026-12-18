/* RenderEvent.java

	Purpose:
		
	Description:
		
	History:
		Sat Jan 31 23:11:53     2009, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul.event;

import static org.zkoss.lang.Generics.cast;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;

/**
 * Represents the onRender event, which asks the component to render the
 * given items, such as the rows of a {@link org.zkoss.zul.Grid}.
 *
 * @author tomyeh
 * @since 5.0.0
 */
public class RenderEvent<T extends Component> extends Event {
	private final Set<T> _items;

	/** Converts an AU request to a render event.
	 * <p>The items that no longer exist (e.g., removed by a previous request) are
	 * ignored.
	 * @param <C> the type of the items
	 * @param request the AU request
	 * @return the render event
	 * @since 5.0.0
	 */
	public static final <C extends Component> RenderEvent<C> getRenderEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		final List<String> sitems = cast((List) data.get("items"));
		final Set<C> items = AuRequests.convertToItems(request.getDesktop(), sitems);
		return new RenderEvent<C>(request.getCommand(), request.getComponent(), items);
	}

	/** Constructs a render event.
	 * @param name the event name
	 * @param comp the event target
	 * @param items the items to render
	 * @throws IllegalArgumentException if items is null
	 * @since 5.0.0
	 */
	public RenderEvent(String name, Component comp, Set<T> items) {
		super(name, comp);
		if (items == null)
			throw new IllegalArgumentException();
		_items = items;
	}

	/** Constructs a render event without a target.
	 * @param name the event name
	 * @param items the items to render
	 * @throws IllegalArgumentException if items is null
	 */
	public RenderEvent(String name, Set<T> items) {
		this(name, null, items);
	}

	/** Returns the collection of items to render. It is not a copy and
	 * should not be modified.
	 * @return the items (never null)
	 */
	public Set<T> getItems() {
		return _items;
	}
}
