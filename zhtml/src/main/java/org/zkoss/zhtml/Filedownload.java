/* Filedownload.java

	Purpose:
		
	Description:
		
	History:
		Mon Apr 16 14:41:22     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import java.io.InputStream;
import java.io.Reader;

import org.zkoss.util.media.Media;

/**
 * Utilities that let the user download content as a file. Each method delegates to the method of
 * the same signature in {@link org.zkoss.zul.Filedownload}; this class lets zscript code in a page
 * of the {@code xhtml} language, which imports {@code org.zkoss.zhtml.*}, use them without
 * importing {@code org.zkoss.zul}.
 *
 * @author tomyeh
 */
public class Filedownload {
	/**
	 * Opens a download dialog to save the given content at the client.
	 * @param media the media to download
	 */
	public static void save(Media media) {
		org.zkoss.zul.Filedownload.save(media);
	}

	/**
	 * Opens a download dialog to save the given content at the client with the suggested file
	 * name.
	 *
	 * @param media
	 *            the media to download
	 * @param flnm
	 *            the suggested file name, such as {@code "myfile.pdf"}; if null,
	 *            {@link Media#getName} is used.
	 */
	public static void save(Media media, String flnm) {
		org.zkoss.zul.Filedownload.save(media, flnm);
	}

	/**
	 * Opens a download dialog to save the given content at the client with the suggested file
	 * name.
	 *
	 * @param content
	 *            the content
	 * @param contentType
	 *            the content type (MIME type), such as {@code "application/pdf"}
	 * @param flnm
	 *            the suggested file name, such as {@code "myfile.pdf"}; if null, no name is
	 *            suggested
	 */
	public static void save(byte[] content, String contentType, String flnm) {
		org.zkoss.zul.Filedownload.save(content, contentType, flnm);
	}

	/**
	 * Opens a download dialog to save the given content at the client with the suggested file
	 * name.
	 *
	 * @param content
	 *            the content
	 * @param contentType
	 *            the content type (MIME type), such as {@code "application/pdf"}
	 * @param flnm
	 *            the suggested file name, such as {@code "myfile.pdf"}; if null, no name is
	 *            suggested
	 */
	public static void save(String content, String contentType, String flnm) {
		org.zkoss.zul.Filedownload.save(content, contentType, flnm);
	}

	/**
	 * Opens a download dialog to save the given content at the client with the suggested file
	 * name.
	 *
	 * @param content
	 *            the content
	 * @param contentType
	 *            the content type (MIME type), such as {@code "application/pdf"}
	 * @param flnm
	 *            the suggested file name, such as {@code "myfile.pdf"}; if null, no name is
	 *            suggested
	 */
	public static void save(InputStream content, String contentType, String flnm) {
		org.zkoss.zul.Filedownload.save(content, contentType, flnm);
	}

	/**
	 * Opens a download dialog to save the given content at the client with the suggested file
	 * name.
	 *
	 * @param content
	 *            the content
	 * @param contentType
	 *            the content type (MIME type), such as {@code "application/pdf"}
	 * @param flnm
	 *            the suggested file name, such as {@code "myfile.pdf"}; if null, no name is
	 *            suggested
	 */
	public static void save(Reader content, String contentType, String flnm) {
		org.zkoss.zul.Filedownload.save(content, contentType, flnm);
	}
}
