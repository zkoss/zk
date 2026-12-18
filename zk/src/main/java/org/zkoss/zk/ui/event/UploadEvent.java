/* UploadEvent.java

	Purpose:
		
	Description:
		
	History:
		Fri May 11 17:10:32     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.List;

import org.zkoss.util.media.Media;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;

/**
 * Represents the event sent when the user has uploaded one or more files from
 * the client to the server.
 * 
 * @author tomyeh
 */
public class UploadEvent extends Event {
	private final Media[] _meds;

	/** Constructs the upload event.
	 * @param name the event name, usually {@link Events#ON_UPLOAD}
	 * @param target the component that receives the uploaded files
	 * @param meds the media being uploaded, or null if no file is
	 * uploaded. If a zero-length array is passed, null is assumed.
	 */
	public UploadEvent(String name, Component target, Media[] meds) {
		super(name, target);
		_meds = meds != null && meds.length > 0 ? meds : null;
	}

	/** Returns the first media being uploaded, or null if no file
	 * is uploaded.
	 * @return the first media, or null if no file is uploaded
	 */
	public final Media getMedia() {
		return _meds != null ? _meds[0] : null;
	}

	/** Returns the array of media being uploaded, or null
	 * if the user uploaded no file at all.
	 * If not null, the array has at least one element.
	 * @return the media array (at least one element), or null if no file is uploaded
	 */
	public final Media[] getMedias() {
		return _meds;
	}

	/**
	 * Creates an instance of {@link UploadEvent} based on the event name and component;
	 * the event contains the media uploaded by the user.
	 * Internal Use Only.
	 *
	 * @param name event name
	 * @param component component that triggers the upload event
	 * @param request An AuRequest object
	 * @return upload event
	 * @since 8.6.0
	 */
	public static UploadEvent getUploadEvent(String name, Component component, AuRequest request) {
		Desktop desktop = component.getDesktop();
		String uuid = component.getUuid();
		Object file = request.getData().get("file");
		if (file instanceof List) {
			return new UploadEvent(name, desktop.getComponentByUuid(uuid),
					((List<Media>) file).toArray(new Media[0]));
		} else if (file instanceof Media) {
			return new UploadEvent(name, desktop.getComponentByUuidIfAny(uuid),
					new Media[] {(Media) file});
		} else {
			return new UploadEvent(name, desktop.getComponentByUuidIfAny(uuid),
					new Media[0]);
		}
	}
}
