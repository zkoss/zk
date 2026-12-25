/* Fileupload.java

	Purpose:
		
	Description:
		
	History:
		Tue Jul 19 10:26:42     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.mesg.Messages;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zul.impl.FileuploadDlg;
import org.zkoss.zul.mesg.MZul;

/**
 * A fileupload dialog used to let user upload a file.
 *
 * <p>There are two ways to use {@link Fileupload}:
 *
 * <h2>1. Open as a modal dialog:</h2>
 *
 * <p>You don't create {@link Fileupload} directly. Rather, use {@link #get()}
 * or {@link #get(String, String)}.
 *
 * <p>If the event thread is disabled (the default), the <code>get</code> methods do not
 * wait for the user. Instead, an onUpload event ({@link UploadEvent})
 * is posted to all root components when the user submits the files and the
 * dialog is closed, unless a listener is given to a <code>get</code> method.
 * If you want the event being sent to a particular component, specify the
 * component in the desktop's attribute called <code>org.zkoss.zul.Fileupload.target</code>.
 * For example,
 *
 * <pre><code>desktop.setAttribute("org.zkoss.zul.Fileupload.target", mainWindow);
 *Fileupload.get();</code></pre>
 *
 * <h2>2. Embed as part of the page:</h2>
 *
 * <p>You can create it as a component and then listen to
 * the onUpload event ({@link UploadEvent}).
 *
 * <p>A non-XUL extension.
 *
 * @author tomyeh
 * @see Filedownload
 */
public class Fileupload extends Button { //not XulElement since not applicable
	private static final Logger log = LoggerFactory.getLogger(Fileupload.class);
	private static String _templ = "~./zul/html/fileuploaddlg.zul";

	/** Constructs a button that opens the browser's file chooser, i.e., with the
	 * upload attribute set to "true".
	 */
	public Fileupload() {
		setUpload("true");
	}

	/** Constructs the upload button with the given label.
	 * @param label the label, or null for no label.
	 */
	public Fileupload(String label) {
		this();
		setLabel(label);
	}

	/** Constructs the upload button with the given label and image.
	 * @param label the label, or null for no label.
	 * @param image the URI of the image, or null for no image.
	 */
	public Fileupload(String label, String image) {
		this(label);
		setImage(image);
	}

	/** Opens a modal dialog with the default message and title,
	 * and let user upload a file.
	 *
	 * @return the uploaded media, or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 */
	public static Media get() {
		return get(null, null, false);
	}

	/** Opens a modal dialog with the default message and title,
	 * and let user upload a file.
	 *
	 * @param alwaysNative whether to treat the uploaded file as binary
	 * stream, regardless its content type.
	 * If false (the default), it will convert to
	 * {@link org.zkoss.image.Image}, {@link org.zkoss.sound.Audio},
	 * binary stream, or text files depending on the content type.
	 * @return the uploaded media, or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 * @see org.zkoss.zk.ui.util.Configuration#getUploadCharset
	 * @see org.zkoss.zk.ui.util.Configuration#getUploadCharsetFinder
	 * @since 3.0.0
	 */
	public static Media get(boolean alwaysNative) {
		return get(null, null, alwaysNative);
	}

	/** Opens a modal dialog with the specified message and title,
	 * and let user upload a file.
	 *
	 * @param message the message. If null, the default is used.
	 * @param title the title. If null, the default is used.
	 * @return the uploaded media, or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 */
	public static Media get(String message, String title) {
		return get(message, title, false);
	}

	/** Opens a modal dialog with the specified message and title,
	 * and let user upload a file.
	 *
	 * @param message the message. If null, the default is used.
	 * @param title the title. If null, the default is used.
	 * @param alwaysNative whether to treat the uploaded file as binary
	 * stream, regardless its content type.
	 * If false (the default), it will convert to
	 * {@link org.zkoss.image.Image}, {@link org.zkoss.sound.Audio},
	 * binary stream, or text files depending on the content type.
	 * @return the uploaded media, or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 * @see org.zkoss.zk.ui.util.Configuration#getUploadCharset
	 * @see org.zkoss.zk.ui.util.Configuration#getUploadCharsetFinder
	 * @since 3.0.0
	 */
	public static Media get(String message, String title, boolean alwaysNative) {
		final Media[] result = get(message, title, 1, alwaysNative);
		return result != null ? result[0] : null;
	}

	/** Opens a modal dialog to upload a file with
	 * the default message and title.
	 *
	 * @param listener the callback invoked with an {@link UploadEvent} when the
	 * user submits the files, if the event thread is disabled and the listener is
	 * not null. The target of the event is always null.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the listener, or from the onUpload event
	 * ({@link UploadEvent}) if the listener is null.
	 * @since 6.5.3
	 */
	public static Media[] get(EventListener<UploadEvent> listener) {
		return get(1, listener);
	}

	/** Opens a modal dialog to upload multiple files with
	 * the default message and title.
	 *
	 * @param max the maximal allowed number that an user can upload
	 * at once. If 0, 1 is assumed. A positive value is capped at 1000.
	 * A negative value (clamped at -1000) is passed to the dialog, which then
	 * does not limit the number of files.
	 * @param listener the callback invoked with an {@link UploadEvent} when the
	 * user submits the files, if the event thread is disabled and the listener is
	 * not null. The target of the event is always null.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the listener, or from the onUpload event
	 * ({@link UploadEvent}) if the listener is null.
	 * @since 6.5.3
	 */
	public static Media[] get(int max, EventListener<UploadEvent> listener) {
		return get(new HashMap<String, Object>(8), null, null, max, -1, false, listener);
	}

	/** Opens a modal dialog to upload multiple files with
	 * the default message and title.
	 *
	 * @param max the maximal allowed number that an user can upload
	 * at once. If 0, 1 is assumed. A positive value is capped at 1000.
	 * A negative value (clamped at -1000) is passed to the dialog, which then
	 * does not limit the number of files.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 */
	public static Media[] get(int max) {
		return get(null, null, max, false);
	}

	/** Opens a modal dialog to upload multiple files with
	 * the default message and title.
	 *
	 * @param max the maximal allowed number that an user can upload
	 * at once. If 0, 1 is assumed. A positive value is capped at 1000.
	 * A negative value (clamped at -1000) is passed to the dialog, which then
	 * does not limit the number of files.
	 * @param alwaysNative whether to treat the uploaded files as binary
	 * stream, regardless its content type.
	 * If false (the default), it will convert to
	 * {@link org.zkoss.image.Image}, {@link org.zkoss.sound.Audio},
	 * binary stream, or text files depending on the content type.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 * @see org.zkoss.zk.ui.util.Configuration#getUploadCharset
	 * @see org.zkoss.zk.ui.util.Configuration#getUploadCharsetFinder
	 * @since 3.0.0
	 */
	public static Media[] get(int max, boolean alwaysNative) {
		return get(null, null, max, alwaysNative);
	}

	/** Opens a modal dialog to upload multiple files with
	 * the specified message and title.
	 *
	 * @param message the message. If null, the default is used.
	 * @param title the title. If null, the default is used.
	 * @param max the maximal allowed number that an user can upload
	 * at once. If 0, 1 is assumed. A positive value is capped at 1000.
	 * A negative value (clamped at -1000) is passed to the dialog, which then
	 * does not limit the number of files.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 */
	public static Media[] get(String message, String title, int max) {
		return get(message, title, max, false);
	}

	/** Opens a modal dialog to upload multiple files with
	 * the specified message, title and options.
	 *
	 * @param message the message. If null, the default is used.
	 * @param title the title. If null, the default is used.
	 * @param max the maximal allowed number that an user can upload
	 * at once. If 0, 1 is assumed. A positive value is capped at 1000.
	 * A negative value (clamped at -1000) is passed to the dialog, which then
	 * does not limit the number of files.
	 * @param alwaysNative whether to treat the uploaded files as binary
	 * stream, regardless its content type.
	 * If false (the default), it will convert to
	 * {@link org.zkoss.image.Image}, {@link org.zkoss.sound.Audio},
	 * binary stream, or text files depending on the content type.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 * @since 3.0.0
	 */
	public static Media[] get(String message, String title, int max, boolean alwaysNative) {
		return get(message, title, max, -1, alwaysNative);
	}

	/** Opens a modal dialog to upload multiple files with
	 * the specified message, title and options.
	 *
	 * @param message the message. If null, the default is used.
	 * @param title the title. If null, the default is used.
	 * @param max the maximal allowed number that an user can upload
	 * at once. If 0, 1 is assumed. A positive value is capped at 1000.
	 * A negative value (clamped at -1000) is passed to the dialog, which then
	 * does not limit the number of files.
	 * @param maxsize the maximal total size, in kilobytes, of the files an user can
	 * upload at once. If non-positive, the dialog does not check the size.
	 * @param alwaysNative whether to treat the uploaded files as binary
	 * stream, regardless its content type.
	 * If false (the default), it will convert to
	 * {@link org.zkoss.image.Image}, {@link org.zkoss.sound.Audio},
	 * binary stream, or text files depending on the content type.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the onUpload event ({@link UploadEvent}), as described
	 * in the class description.
	 * @since 3.6.0
	 */
	public static Media[] get(String message, String title, int max, int maxsize, boolean alwaysNative) {
		return get(new HashMap<String, Object>(8), message, title, max, maxsize, alwaysNative);
	}

	/** Opens a modal dialog to upload multiple files with
	 * the specified message, title and options.
	 *
	 * @param params the parameters passed to the dialog template. It is filled with
	 * the entries of the other arguments.
	 * @param message the message. If null, the default is used.
	 * @param title the title. If null, the default is used.
	 * @param max the maximal allowed number that an user can upload
	 * at once. If 0, 1 is assumed. A positive value is capped at 1000.
	 * A negative value (clamped at -1000) is passed to the dialog, which then
	 * does not limit the number of files.
	 * @param maxsize the maximal total size, in kilobytes, of the files an user can
	 * upload at once. If non-positive, the dialog does not check the size.
	 * @param alwaysNative whether to treat the uploaded files as binary
	 * stream, regardless its content type.
	 * If false (the default), it will convert to
	 * {@link org.zkoss.image.Image}, {@link org.zkoss.sound.Audio},
	 * binary stream, or text files depending on the content type.
	 * @param listener the callback invoked with an {@link UploadEvent} when the
	 * user submits the files, if the event thread is disabled and the listener is
	 * not null. The target of the event is always null.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the listener, or from the onUpload event
	 * ({@link UploadEvent}) if the listener is null.
	 * @since 6.5.3
	 */
	public static Media[] get(Map<String, Object> params, String message, String title, int max, int maxsize,
			boolean alwaysNative, EventListener<UploadEvent> listener) {
		return get(params, message, title, null, max, maxsize, alwaysNative, listener);
	}

	/** Opens a modal dialog to upload multiple files with
	 * the specified message, title and options.
	 *
	 * @param params the parameters passed to the dialog template. It is filled with
	 * the entries of the other arguments, so it cannot be null.
	 * @param message the message. If null, the default is used.
	 * @param title the title. If null, the default is used.
	 * @param accept the types of files that the file chooser accepts, such as
	 * ".png|image/*" (separated by "|", not a comma); null for no restriction.
	 * It takes effect only on browsers supporting the HTML5 accept attribute.
	 * @param max the maximal allowed number that an user can upload
	 * at once. If 0, 1 is assumed. A positive value is capped at 1000.
	 * A negative value (clamped at -1000) is passed to the dialog, which then
	 * does not limit the number of files.
	 * @param maxsize the maximal total size, in kilobytes, of the files an user can
	 * upload at once. If non-positive, the dialog does not check the size.
	 * @param alwaysNative whether to treat the uploaded files as binary
	 * stream, regardless its content type.
	 * If false (the default), it will convert to
	 * {@link org.zkoss.image.Image}, {@link org.zkoss.sound.Audio},
	 * binary stream, or text files depending on the content type.
	 * @param listener the callback invoked with an {@link UploadEvent} when the
	 * user submits the files, if the event thread is disabled and the listener is
	 * not null. The target of the event is always null.
	 * @return the uploaded media (at least one), or null if nothing is uploaded.
	 * By default the event thread is disabled; then this method does not wait
	 * for the user and returns null right after the dialog is shown. Retrieve the
	 * uploaded content from the listener, or from the onUpload event
	 * ({@link UploadEvent}) if the listener is null.
	 * @throws UiException if the dialog cannot be created or shown. The exception
	 * thrown by the failure is wrapped.
	 * @since 7.0.2
	 */
	public static Media[] get(Map<String, Object> params, String message, String title, String accept, int max,
			int maxsize, boolean alwaysNative, EventListener<UploadEvent> listener) {
		final Execution exec = Executions.getCurrent();
		params.put("message", message == null ? Messages.get(MZul.UPLOAD_MESSAGE) : message);
		params.put("title", title == null ? Messages.get(MZul.UPLOAD_TITLE) : title);
		params.put("max", Integer.valueOf(max == 0 ? 1 : max > 1000 ? 1000 : max < -1000 ? -1000 : max));
		params.put("accept", accept);
		params.put("native", Boolean.valueOf(alwaysNative));
		params.put("maxsize", String.valueOf(maxsize));
		params.put("listener", listener);

		final FileuploadDlg dlg = (FileuploadDlg) exec.createComponents(_templ, null, params);
		try {
			dlg.doModal();
		} catch (Throwable ex) {
			try {
				dlg.detach();
			} catch (Throwable ex2) {
				log.warn("Failed to detach when recovering from an error", ex2);
			}
			throw UiException.Aide.wrap(ex);
		}
		return dlg.getResult();
	}

	/** The implementation of all public get methods.
	 * In other words, all public <code>get</code> methods will prepare
	 * an empty map and invoke this method to retrieve the media.
	 * It is designed to allow applications to customize the creation of 
	 * the dialog, such as adding more parameters.
	 * @param params the parameters passed to the dialog template.
	 * @param message the message. If null, the default is used.
	 * @param title the title. If null, the default is used.
	 * @param max the maximal number of files. See {@link #get(int)}.
	 * @param maxsize the maximal total size in kilobytes. See
	 * {@link #get(String, String, int, int, boolean)}.
	 * @param alwaysNative whether to treat the uploaded files as binary stream.
	 * @return the uploaded media, or null if nothing is uploaded
	 * (always null if the event thread is disabled).
	 * @since 5.0.11
	 */
	protected static Media[] get(Map<String, Object> params, String message, String title, int max, int maxsize,
			boolean alwaysNative) {
		return get(params, message, title, max, maxsize, alwaysNative, null);
	}

	/** Sets the template used to create the upload modal dialog.
	 *
	 * <p>The template must follow the default template:
	 * ~./zul/html/fileuploaddlg.zul
	 *
	 * <p>In other words, just adjust the label and layout and don't
	 * change the component's ID.
	 *
	 * <p>Note: the template has no effect, if you use {@link Fileupload} as
	 * a component (and embed it to a page).
	 * <p>Default: <code>~./zul/html/fileuploaddlg.zul</code>.
	 * @param uri the URI of the template.
	 * @throws IllegalArgumentException if uri is null or empty.
	 * @see #getTemplate
	 */
	public static void setTemplate(String uri) {
		if (uri == null || uri.length() == 0)
			throw new IllegalArgumentException("empty");
		_templ = uri;
	}

	/** Returns the template used to create the upload modal dialog.
	 * @return the URI of the template.
	 * @see #setTemplate
	 */
	public static String getTemplate() {
		return _templ;
	}
}
