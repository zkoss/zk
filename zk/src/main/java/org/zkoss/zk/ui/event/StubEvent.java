/* StubEvent.java

	Purpose:
		
	Description:
		
	History:
		Fri Jun 10 16:05:12 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.sys.StubComponent;

/**
 * The event sent from a stub component ({@link org.zkoss.zk.ui.sys.StubComponent}).
 * <p>The target component ({@link #getTarget}) is the nearest non-stub
 * parent, while the stub component that sends the event can be
 * identified with {@link #getId}, if it is assigned an ID.
 *
 * @author tomyeh
 * @since 6.0.0
 */
public class StubEvent extends Event {
	private final String _cmd, _uuid, _id;
	private final Map<String, Object> _data;

	/** Converts an AU request to a stub event.
	 * @param request the AU request sent from the client
	 * @return the stub event converted from the request
	 */
	public static final StubEvent getStubEvent(AuRequest request) {
		final Component target = request.getComponent();
		final Map<String, Object> data = request.getData();
		final String uuid = request.getUuid();
		return new StubEvent("onStub", target, request.getCommand(), uuid, getId(target, uuid), data);
	}

	private static final String getId(Component comp, String uuid) {
		if (comp instanceof StubComponent)
			return ((StubComponent) comp).getId(uuid);
		if (comp != null) {
			String id = comp.getId();
			if (id != null && id.length() > 0)
				return id;
		}
		return null;
	}

	/** Returns the ID of the stub component sending the request,
	 * or null if not available.
	 * @return the ID of the stub component, or null if not available
	 */
	public String getId() {
		return _id;
	}

	/** Constructs a stub event.
	 * @param name the event name, usually {@link Events#ON_STUB}
	 * @param target the nearest non-stub component that receives the event
	 * @param cmd the command of the AU request, such as onChange
	 * @param uuid the UUID of the stub component that causes this event
	 * @param id the ID of the stub component that causes this event, or null
	 * @param data the data of the AU request
	 */
	public StubEvent(String name, Component target, String cmd, String uuid, String id, Map<String, Object> data) {
		super(name, target);
		_cmd = cmd;
		_uuid = uuid;
		_id = id;
		_data = data;
	}

	/** Constructs a copy of the given stub event with another target.
	 * @param evt the stub event to copy
	 * @param target the component to receive the copy
	 */
	public StubEvent(StubEvent evt, Component target) {
		this(evt.getName(), target, evt._cmd, evt._uuid, evt._id, evt._data);
	}

	/** Returns the command of the AU request, such as onChange.
	 * @return the command of the AU request
	 */
	public String getCommand() {
		return _cmd;
	}

	/** Returns the UUID of the stub component sending the request.
	 * @return the UUID of the stub component
	 */
	public String getUuid() {
		return _uuid;
	}

	/** Returns the data carried in the request.
	 * The content depends on the request ({@link AuRequest}).
	 * @return the data of the AU request, the map held by this event (not a copy)
	 */
	public Map<String, Object> getRequestData() {
		return _data;
	}
}
