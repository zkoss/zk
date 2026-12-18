/* AVideo.java

        Purpose:
                
        Description:
                
        History:
                Thu Apr 12 12:30:09 CST 2018, Created by charlesqiu

Copyright (C) 2018 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.video;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.net.URL;

import org.zkoss.io.NullInputStream;
import org.zkoss.lang.SystemException;
import org.zkoss.util.media.ContentTypes;

/**
 * Represents a video.
 * <p>
 * it is used to retrieve and store the opaque data
 * as polymorphic thru the {@link org.zkoss.util.media.Media} interface.
 * <p>AVideo is serializable, but, if you are using InputStream,
 * you have to extend this class, and provide the implementation to
 * serialize and deserialize {@link #_isdata}.
 *
 * @since 8.6.0
 */
public class AVideo implements Video, java.io.Serializable {
	/**
	 * Used if you want to implement a media whose input stream is created
	 * dynamically each time {@link #getStreamData} is called.
	 *
	 * @see #AVideo(String, InputStream)
	 */
	protected static final InputStream DYNAMIC_STREAM = new NullInputStream();
	/**
	 * The raw data in byte array.
	 * Exactly one of {@link #_data} and {@link #_isdata} is not null.
	 */
	private final byte[] _data;
	/**
	 * The raw data in stream (or {@link #DYNAMIC_STREAM}).
	 * Exactly one of {@link #_data} and {@link #_isdata} is not null.
	 */
	protected final transient InputStream _isdata;
	private final URL _url;
	private final File _file;
	/**
	 * The format name, e.g., "mp4", "webm" and "ogg".
	 */
	private String _format;
	private String _ctype;
	/**
	 * The name (usually filename).
	 */
	private final String _name;
	
	/**
	 * Constructs a video with a byte array.
	 *
	 * @param name the name (usually filename) of the video.
	 * It is also used to derive the format.
	 * @param data the raw video data. It is kept, not copied.
	 * @exception IllegalArgumentException if data is null
	 * @exception IOException not thrown by this implementation
	 */
	public AVideo(String name, byte[] data) throws IOException {
		if (data == null)
			throw new IllegalArgumentException("null data");
		_name = name;
		_data = data;
		_isdata = null;
		_url = null;
		_file = null;
	}
	
	/**
	 * Creates an instance of a video with an input stream.
	 * If the stream shall be created each time {@link #getStreamData} is called,
	 * you can pass {@link #DYNAMIC_STREAM} to the data argument, and then
	 * override {@link #getStreamData}.
	 * <p>Note: the caller of {@link #getStreamData} has to close
	 * the returned input stream.
	 *
	 * @param name the name (usually filename) of the video, or null
	 * @param isdata the input stream, or {@link #DYNAMIC_STREAM}
	 * @exception IllegalArgumentException if isdata is null
	 * @exception IOException not thrown by this implementation
	 */
	public AVideo(String name, InputStream isdata) throws IOException {
		if (isdata == null)
			throw new IllegalArgumentException("stream cannot be null");
		_name = name;
		_isdata = isdata;
		_data = null;
		_url = null;
		_file = null;
	}
	
	/**
	 * Constructs a video with an URL.
	 * The URL is opened each time {@link #getStreamData} is called.
	 *
	 * @param url the URL to read the video from. The name is derived from
	 * the path of the URL, the part after the last '/'.
	 * @exception IllegalArgumentException if url is null
	 */
	public AVideo(URL url) {
		if (url == null)
			throw new IllegalArgumentException("url cannot be null");
		_name = getName(url);
		_url = url;
		_isdata = DYNAMIC_STREAM;
		_data = null;
		_file = null;
	}
	
	/**
	 * Constructs a video with a file.
	 * The file is opened each time {@link #getStreamData} is called.
	 *
	 * @param file the file to read the video from. Its file name is used
	 * as the name.
	 * @exception IllegalArgumentException if file is null
	 */
	public AVideo(File file) {
		if (file == null)
			throw new IllegalArgumentException("file cannot be null");
		_name = file.getName();
		_file = file;
		_isdata = DYNAMIC_STREAM;
		_data = null;
		_url = null;
	}
	
	/**
	 * Constructs a video with a file name.
	 *
	 * @param filename the name of the file to read the video from
	 * @exception IOException not thrown by this implementation
	 */
	public AVideo(String filename) throws IOException {
		this(new File(filename));
	}
	
	/**
	 * Creates an instance of a video with an input stream.
	 * If the stream shall be created each time {@link #getStreamData} is called,
	 * you can pass {@link #DYNAMIC_STREAM} to the data argument, and then
	 * override {@link #getStreamData}.
	 * <p>Note: the caller of {@link #getStreamData} has to close
	 * the returned input stream.
	 *
	 * @param is the input stream, or {@link #DYNAMIC_STREAM}
	 * @exception IllegalArgumentException if is is null
	 * @exception IOException not thrown by this implementation
	 */
	public AVideo(InputStream is) throws IOException {
		this(null, is);
	}

	public String getName() {
		return _name;
	}
	
	private String getName(URL url) {
		String name = url.getPath();
		if (name != null) {
			
			final int i = name.lastIndexOf(File.pathSeparatorChar);
			if (i >= 0) name = name.substring(i + 1);
			
			if (File.pathSeparatorChar != '/') {
				final int j = name.lastIndexOf('/');
				if (j >= 0) name = name.substring(j + 1);
			}
		}
		return name;
	}

	public String getContentType() {
		if (_ctype == null) {
			_ctype = getContentType(getFormat());
		}
		return _ctype;
	}
	
	private static String getContentType(String format) {
		final String ctype = ContentTypes.getContentType(format);
		return ctype != null ? ctype : "video/" + format;
	}
	
	/**
	 * Returns the data in the input stream.
	 * <p>Note: the caller has to invoke {@link InputStream#close}
	 * after using the input stream returned by {@link #getStreamData}.
	 *
	 * @exception SystemException if failed to open the URL or the file
	 */
	public InputStream getStreamData() {
		try {
			if (_url != null) {
				return new BufferedInputStream(_url.openStream());
			}
			if (_file != null)
				return new BufferedInputStream(new FileInputStream(_file));
		} catch (java.io.IOException ex) {
			throw new SystemException("Unable to read "
					+ (_url != null ? _url.toString() : _file.toString()), ex);
		}
		if (_isdata != null) return _isdata;
		return new ByteArrayInputStream(_data);
	}
	
	/**
	 * Always throws IllegalStateException.
	 */
	public final String getStringData() {
		throw newIllegalStateException();
	}
	
	/**
	 * Not supported. It always throws IllegalStateException.
	 */
	public final Reader getReaderData() {
		throw newIllegalStateException();
	}
	
	private final IllegalStateException newIllegalStateException() {
		return new IllegalStateException(
				_isdata != null ? "Use getStreamData() instead" :
						"Use getByteData() instead");
	}
	
	/**
	 * Returns the format name, which is the extension of the name,
	 * or null if the name has no extension.
	 */
	public String getFormat() {
		if (_format == null) {
			_format = getFormatByName(_name);
		}
		return _format;
	}
	
	private String getFormatByName(String name) {
		if (name != null) {
			final int j = name.lastIndexOf('.') + 1,
					k = name.lastIndexOf('/') + 1;
			if (j > k && j < name.length())
				return name.substring(j);
		}
		return null;
	}
	
	public boolean isContentDisposition() {
		return true;
	}
	
	public boolean isBinary() {
		return true;
	}
	
	public final boolean inMemory() {
		return _data != null;
	}
	
	/**
	 * Returns the raw data in a byte array.
	 *
	 * @exception IllegalStateException if the data is not in memory
	 * ({@link #inMemory} returns false)
	 */
	public byte[] getByteData() {
		if (_data == null)
			throw new IllegalStateException("Use getStreamData() instead");
		return _data;
	}
}
