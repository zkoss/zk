/* FileuploadDlg.java

	Purpose:
		
	Description:
		
	History:
		Wed Aug 17 16:33:06     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import java.util.LinkedList;

import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.ForwardEvent;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Configuration;
import org.zkoss.zul.Window;

/**
 * The modal dialog that {@link org.zkoss.zul.Fileupload#get} opens to let a user
 * upload files. It collects the uploaded files. If the event processing thread is
 * disabled ({@link Configuration#isEventThreadEnabled}), closing it delivers them in
 * an {@link UploadEvent}; otherwise {@link org.zkoss.zul.Fileupload#get} returns them
 * from {@link #getResult}. It is used only by component developers.
 *
 * @author tomyeh
 */
public class FileuploadDlg extends Window {
	private LinkedList<Media> _result = new LinkedList<Media>();
	private static final String ATTR_FILEUPLOAD_TARGET = "org.zkoss.zul.Fileupload.target";
	private EventListener<UploadEvent> _listener;

	/**
	 * Sets the listener that receives the uploaded files when this dialog is closed
	 * with the event processing thread disabled; with it enabled, the listener is not
	 * called (see {@link #onClose}).
	 * @param listener the listener, or null to post {@code onUpload} to the target
	 * component instead
	 * @since 6.5.3
	 */
	public void setUploadListener(EventListener<UploadEvent> listener) {
		_listener = listener;
	}

	/**
	 * Closes this dialog. If the event carries data (the user confirmed) and the
	 * event processing thread is disabled, the uploaded files are passed to the
	 * listener given by {@link #setUploadListener}, or else posted as
	 * {@code onUpload} to the target component. With the event processing thread
	 * enabled, they stay in {@link #getResult} for
	 * {@link org.zkoss.zul.Fileupload#get} to return. Without data, they are
	 * discarded. The dialog is detached in every case.
	 * @param evt the close event
	 * @throws UiException if the listener throws an exception
	 */
	public void onClose(Event evt) {
		try {
			if (evt.getData() == null)
				_result.clear();
			else {
				final Desktop desktop = Executions.getCurrent().getDesktop();
				final Configuration config = desktop.getWebApp().getConfiguration();
				if (!config.isEventThreadEnabled()) {
					if (_listener != null)
						try {
							_listener.onEvent(new UploadEvent(Events.ON_UPLOAD, null, getResult()));
						} catch (Exception e) {
							throw new UiException(e);
						}
					else
						Events.postEvent(new UploadEvent(Events.ON_UPLOAD,
								(Component) desktop.getAttribute(ATTR_FILEUPLOAD_TARGET), getResult()));
				}
			}
		} finally {
			detach();
		}
	}

	/**
	 * Called when a file is received; it adds the file to {@link #getResult}.
	 * It is used only for component development.
	 * @param evt the forwarded {@link UploadEvent}
	 * @since 5.0.0
	 */
	public void onUpload(ForwardEvent evt) {
		_result.add(((UploadEvent) evt.getOrigin()).getMedia());
	}

	/** Returns the files uploaded so far.
	 * @return an array of media (length &gt;= 1), or null if there is none
	 */
	public Media[] getResult() {
		return _result.isEmpty() ? null : _result.toArray(new Media[_result.size()]);
	}

	/** Processes an AU request.
	 * <p>Default: in addition to what {@link Window#service} handles,
	 * it handles {@code onRemove}, which removes an uploaded file by its index.
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals("onRemove")) {
			_result.remove(((Integer) request.getData().get("")).intValue());
		} else
			super.service(request, everError);
	}
}
