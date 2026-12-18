/* SelectionEvent.java


 Purpose:
 
 Description:
 
 History:
 Wed April 18 15:18:32     2007, Created by jumperchen


 Copyright (C) 2007 Potix Corporation. All Rights Reserved.

 {{IS_RIGHT
 This program is distributed under LGPL Version 2.1 in the hope that
 it will be useful, but WITHOUT ANY WARRANTY.
 }}IS_RIGHT
 */
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;

/**
 * Represents an event caused by the user selecting (highlighting) a block of text
 * in an input component.
 * 
 * @author jumperchen
 */
public class SelectionEvent extends Event {
	private final int _start, _end;
	private final String _txt;

	/** Converts an AU request to a selection event.
	 * @param request the AU request sent from the client
	 * @return the selection event converted from the request
	 * @since 5.0.0
	 */
	public static final SelectionEvent getSelectionEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		return new SelectionEvent(request.getCommand(), request.getComponent(), AuRequests.getInt(data, "start", 0),
				AuRequests.getInt(data, "end", 0), (String) data.get("selected"));
	}

	/**
	 * Constructs a selection event.
	 * @param name the event name, usually {@link Events#ON_SELECTION}
	 * @param target the input component
	 * @param start the start position of the selected text
	 * @param end the end position of the selected text
	 * @param txt the selected text
	 */
	public SelectionEvent(String name, Component target, int start, int end, String txt) {
		super(name, target);
		_start = start;
		_end = end;
		_txt = txt;
	}

	/**
	 * Returns the selected text's end position.
	 * 
	 * @return the end position &gt;= 0
	 */
	public int getEnd() {
		return _end;
	}

	/**
	 * Returns the selected text's start position.
	 * 
	 * @return the start position &gt;= 0
	 */
	public int getStart() {
		return _start;
	}

	/**
	 * Returns the selected text, or an empty string if no text is selected.
	 * @return the selected text
	 */
	public String getSelectedText() {
		return _txt;
	}

}
