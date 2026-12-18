/* Uploadable.java

		Purpose:
				
		Description:
				
		History:
				Tue Apr 30 10:10:40 CST 2019, Created by Rudy Huang

Copyright (C) 2019 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.ext;

import de.thetaphi.forbiddenapis.SuppressForbidden;

import org.zkoss.zk.ui.util.Configuration;

/**
 * Implemented with {@link org.zkoss.zk.ui.Component} to indicate
 * that a component can be used for file upload.
 *
 * @author rudyhuang
 * @since 8.6.2
 */
public interface Uploadable {
	/**
	 * Returns non-null if this component is used for file upload, or null otherwise.
	 * Refer to {@link #setUpload} for more details.
	 * @return the upload setting passed to {@link #setUpload}, or null if
	 * the component is not used for file upload
	 * @since 5.0.0
	 */
	String getUpload();

	/**
	 * Sets the JavaScript class at the client to handle the upload if this
	 * component is used for file upload.
	 * <p>Default: null.
	 *
	 * <p>For example, the following example declares a button for file upload:
	 * <pre><code>&lt;button label="Upload" upload="true"
	 * onUpload="handle(event.media)"/&gt;</code></pre>
	 *
	 * <p>As shown above, after the file is uploaded, an instance of
	 * {@link org.zkoss.zk.ui.event.UploadEvent} is sent this component.
	 *
	 * <p>If you want to customize the handling of the file upload at
	 * the client, you can specify a JavaScript class when calling
	 * this method:
	 * <code>&lt;button upload="foo.Upload"/&gt;</code>
	 *
	 * <p> Other options for the upload can be specified as follows:
	 * <pre>{@code <button label="Upload"
	 * upload="true,maxsize=-1,multiple=true,accept=audio/*|video/*|image/*,native"/>
	 * }</pre>
	 *  <ul>
	 *  <li>maxsize: the maximal allowed upload size of the component, in kilobytes, or
	 * a negative value if no limit, if the maxsize is not specified, it will use
	 * {@link Configuration#getMaxUploadSize()}</li>
	 *  <li>native: treating the uploaded file(s) as binary, i.e., not to convert it to
	 * image, audio or text files.</li>
	 *  <li>multiple: treating the file chooser allows multiple files to upload,
	 *  the setting only works with HTML5 supported browsers (since ZK 6.0.0).</li>
	 *  <li>accept: specifies the types of files that the server accepts,
	 *  the setting only works with HTML5 supported browsers (since ZK 7.0.0).</li>
	 *  <li>suppressedErrors: specifies the suppressed uploading errors, separated by
	 *  <code>|</code> (e.g. missing-required-component|illegal-upload) (since ZK 9.5.1).</li>
	 *  </ul>
	 *
	 * <p> Note: if the options of the <code>false</code> or the customized handler
	 * (like <code>foo.Upload</code>) are not specified, the option of <code>true</code>
	 * is implicit by default.
	 *
	 * @param upload a JavaScript class to handle the file upload
	 * at the client, or "true" if the default class is used,
	 * or null or "false" to disable the file upload (and then
	 * this component behaves like a normal one).
	 * @throws org.zkoss.zk.ui.UiException if the maxsize option is not an
	 * integer (thrown by {@link Uploads#parseUpload} when an implementation
	 * such as <code>Button</code> calls it)
	 * @see #getUpload
	 * @see Error
	 * @since 5.0.0
	 */
	void setUpload(String upload);

	/**
	 * Uploading error constants.
	 * @since 9.5.1
	 */
	enum Error {
		/**
		 * (missing-required-component) Missing required component or data.
		 */
		MISSING_REQUIRED_COMPONENT,
		/**
		 * (illegal-upload) Illegal upload method.
		 */
		ILLEGAL_UPLOAD,
		/**
		 * (server-out-of-service) Server temporarily out of service.
		 */
		SERVER_OUT_OF_SERVICE,
		/**
		 * (size-limit-exceeded) Upload file size exceeds max-size.
		 */
		SIZE_LIMIT_EXCEEDED,
		/**
		 * (server-exception) Other server exceptions handled by <code>handleError(ex)</code>.
		 */
		SERVER_EXCEPTION;

		/**
		 * Returns the error type as the client uses it, i.e., the lower-case
		 * name with '-' in place of '_'.
		 * @return the error type, such as <code>size-limit-exceeded</code>
		 */
		@Override
		@SuppressForbidden
		public String toString() {
			return this.name().toLowerCase().replace('_', '-');
		}
	}
}
