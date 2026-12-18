/* Captcha.java

	Purpose:
		
	Description:
		
	History:
		Thu Mar 15 10:03:48     2007, Created by henrichen

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.awt.Font;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.zkoss.image.AImage;
import org.zkoss.lang.Classes;
import org.zkoss.lang.Library;
import org.zkoss.lang.Objects;
import org.zkoss.lang.Strings;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.SerializableEventListener;
import org.zkoss.zul.impl.CaptchaEngine;

/**
 * The generic captcha component. 
 * <p>Captcha requires an implementation of an engine ({@link CaptchaEngine}).
 * The default engine is based on JHLabs and available in ZK PE and ZK EE.
 * @author henrichen
 */
public class Captcha extends org.zkoss.zul.Image {
	//control variable
	private boolean _smartDrawCaptcha; //whether post the smartDraw event already?
	private EventListener<Event> _smartDrawCaptchaListener;

	private static SecureRandom _random = new SecureRandom();
	private static final String EXCLUDE = "0123456789IOilo";
	private static final int CHAR_START = '0';
	private static final int CHAR_END = 'z';
	private static final int CHAR_COUNT = CHAR_END - CHAR_START + 1;
	private static final Font[] DEFAULT_FONTS = new Font[] { new Font("Arial", Font.BOLD, 30),
			new Font("Courier", Font.BOLD, 30) };

	private int _intWidth = 200; //integer width in px
	private int _intHeight = 50; //integer height in px

	private String _fontColor = "#508093";
	private int _fontRGB = 0x508093; //font color in 0xRRGGBB

	private String _bgColor = "#FFFFFF"; //background color in #RRGGBB form
	private int _bgRGB = 0xFFFFFF; //background color in 0xRRGGBB

	private List<Font> _fonts = new ArrayList<Font>(9);
	private int _len = 5;
	private String _exclude = null;
	private String _value = "";
	private boolean _noise, _frame;
	private CaptchaEngine _engine;

	/** Constructs a captcha of 200px x 50px, with a generated text value of
	 * {@link #getLength} characters. The image is drawn when the event
	 * processing of the current request ends.
	 */
	public Captcha() {
		setWidth("200px");
		setHeight("50px");
		randomValue();
		smartDrawCaptcha();
	}

	/**
	 * Gets the list of the fonts added by {@link #addFont}.
	 * @return the fonts added by {@link #addFont}, empty if none; it is a live list,
	 * and the default fonts are used when it is empty
	 */
	public List<Font> getFonts() {
		return _fonts;
	}

	/**
	 * Gets the default font list.
	 * @return the default fonts, bold Arial 30 and bold Courier 30
	 */
	public Font[] getDefaultFonts() {
		return DEFAULT_FONTS;
	}

	/**
	 * Get nth Font.
	 * @param j the index (0 based) of the font
	 * @return the font at the index among the added fonts, or among the default fonts
	 * if no font was added
	 * @throws IndexOutOfBoundsException if the index is out of range
	 */
	public Font getFont(int j) {
		if (_fonts.isEmpty()) {
			return DEFAULT_FONTS[j];
		}

		return _fonts.get(j);
	}

	/**
	 * Add fonts into fonts list. If you did not add fonts, the default implementation
	 * would use the default fonts; i.e. bold Arial 30, and bold courier 30.
	 * @param font the font to add
	 */
	public void addFont(Font font) {
		_fonts.add(font);
	}

	/**
	 * Set font color.
	 * Allowed value format: #RRGGBB
	 * @param color the font color; default to "#508093"
	 * @throws UiException if the color is not of the form #RRGGBB (a value with
	 * non-hexadecimal digits throws NumberFormatException)
	 * @see #getFontColor
	 */
	public void setFontColor(String color) {
		if (Objects.equals(color, _fontColor)) {
			return;
		}
		_fontColor = color;
		if (_fontColor == null) {
			_fontRGB = 0;
		} else {
			_fontRGB = decode(_fontColor);
		}
		smartDrawCaptcha();
	}

	/**
	 * Gets font color.
	 * @return the font color in #RRGGBB format, or null
	 */
	public String getFontColor() {
		return _fontColor;
	}

	/**
	 * Get the font color in int array (0: red, 1: green, 2:blue).
	 * @return the font color as 0xRRGGBB (not an array); 0 if the color is null
	 */
	public int getFontRGB() {
		return _fontRGB;
	}

	/**
	 * Set the background color of the captcha.
	 * @param color in #RRGGBB format (hexadecimal); default to "#FFFFFF".
	 * @throws UiException if the color is not of the form #RRGGBB (a value with
	 * non-hexadecimal digits throws NumberFormatException)
	 * @see #getBgColor
	 */
	public void setBgColor(String color) {
		if (Objects.equals(color, _bgColor)) {
			return;
		}
		_bgColor = color;
		if (_bgColor == null) {
			_bgRGB = 0;
		} else {
			_bgRGB = decode(_bgColor);
		}
		smartDrawCaptcha();
	}

	/**
	 * Get the background color of the captcha box (in string as #RRGGBB).
	 * @return the background color, or null
	 */
	public String getBgColor() {
		return _bgColor;
	}

	/**
	 * Get the background color in int array (0: red, 1: green, 2:blue).
	 * @return the background color as 0xRRGGBB (not an array); 0 (black) if the
	 * color is null
	 */
	public int getBgRGB() {
		return _bgRGB;
	}

	/**
	 * Override super class to prepare the int width.
	 * @param w the width, an integer optionally followed by px, pt or em
	 * @throws NumberFormatException if the width is in another format, such as a
	 * percentage
	 */
	public void setWidth(String w) {
		if (Objects.equals(w, getWidth())) {
			return;
		}
		_intWidth = Chart.stringToInt(w);
		super.setWidth0(w); // B80-ZK-2908
		smartDrawCaptcha();
	}

	/** Overrides the method in HtmlBasedComponent, not to check using hflex and width at the same time
	 * @param flex the horizontal flex
	 * @since 8.0.1
	 */
	@Override
	public void setHflex(String flex) {
		super.setHflex0(flex);
	}

	/**
	 * Get the captcha int width in pixel; to be used by the derived subclass.
	 * @return the width in pixel
	 */
	public int getIntWidth() {
		return _intWidth;
	}

	/**
	 * Override super class to prepare the int height.
	 * @param h the height, an integer optionally followed by px, pt or em
	 * @throws NumberFormatException if the height is in another format, such as a
	 * percentage
	 */
	public void setHeight(String h) {
		if (Objects.equals(h, getHeight())) {
			return;
		}
		_intHeight = Chart.stringToInt(h);
		super.setHeight0(h); // B80-ZK-2908
		smartDrawCaptcha();
	}

	/** Overrides the method in HtmlBasedComponent, not to check using vflex and height at the same time
	 * @param flex the vertical flex
	 * @since 8.0.1
	 */
	@Override
	public void setVflex(String flex) {
		super.setVflex0(flex);
	}

	/**
	 * Get the captcha int height in pixel; to be used by the derived subclass.
	 * @return the height in pixel
	 */
	public int getIntHeight() {
		return _intHeight;
	}

	/**
	 * Returns the text value of this captcha.
	 * <p>Default: an empty string.
	 * <p>Deriving class can override it to return whatever it wants
	 * other than null.
	 * @return the text value
	 */
	public String getValue() {
		return _value;
	}

	/**
	 * Sets the text value to be shown as the distortion captcha.
	 * @param text the captcha text value
	 * @throws WrongValueException if the text is null, empty or blank
	 * @see #getValue
	 */
	public void setValue(String text) throws WrongValueException {
		if (Strings.isBlank(text))
			throw new WrongValueException("empty not allowed");
		if (!Objects.equals(text, _value)) {
			_value = text;
			smartDrawCaptcha();
		}
	}

	/** Set length of the autogenerated text value; default to 5.
	 * It generates a new text value if the length is changed.
	 * @param len the length
	 * @see #getLength
	 */
	public void setLength(int len) {
		if (len == _len) {
			return;
		}
		_len = len;

		randomValue();
		smartDrawCaptcha();
	}

	/** Get length of the autogenerated text value; default to 5.
	 * @return the length
	 */
	public int getLength() {
		return _len;
	}

	/** Set exclude characters that will not be generated. Note that only digit and character is used
	 * in generating text value. If you leave exclude null, the default exclude list will be applied; 
	 * i.e.,  0123456789IilOo (only character (no digits) are used except I, i, l, O(big O), o(small o))
	 * It generates a new text value if the exclude is changed.
	 * @param exclude the characters to exclude, or null to use the default exclude list
	 * @see #getExclude
	 */
	public void setExclude(String exclude) {
		if (Objects.equals(_exclude, exclude))
			return;

		_exclude = exclude;

		randomValue();
		smartDrawCaptcha();
	}

	/** Get exclude characters.
	 * @return the characters to exclude, or null if the default exclude list is used
	 */
	public String getExclude() {
		return _exclude;
	}

	/** Sets whether generate noise; default to false. (@since 5.0.0)
	 * It does not redraw the captcha; it takes effect at the next redraw.
	 * @param b whether to generate noise
	 * @see #isNoise
	 */
	public void setNoise(boolean b) {
		_noise = b;
	}

	/** Returns whether generate noise; default to false. (@since 5.0.0)
	 * @return whether to generate noise
	 */
	public boolean isNoise() {
		return _noise;
	}

	/** Sets whether generate border.
	 * <p> Default to false.
	 * It does not redraw the captcha; it takes effect at the next redraw.
	 * @param frame whether to generate border
	 * @see #isFrame
	 * @since 5.0.4
	 */
	public void setFrame(boolean frame) {
		_frame = frame;
	}

	/** Returns whether generate border.
	 * <p> Default to false.
	 * @return whether to generate border
	 * @since 5.0.4
	 */
	public boolean isFrame() {
		return _frame;
	}

	/**
	 * Regenerates new captcha text value and redraw.
	 * @return the new text value
	 */
	public String randomValue() {
		String exclude = _exclude == null ? EXCLUDE : _exclude;
		int len = _len;

		final StringBuffer sb = new StringBuffer(len);
		while (len > 0) {
			final char c = (char) ('0' + _random.nextInt(CHAR_COUNT)); // ASCII '0' to 'z'
			if (Character.isLetterOrDigit(c) && exclude.indexOf(c) < 0) {
				sb.append(c);
				--len;
			}
		}
		setValue(sb.toString());
		return getValue();
	}

	/** Sets the captcha engine by use of a class name.
	 * It creates an instance automatically.
	 * @param clsnm the class name of the engine, which must implement
	 * {@link CaptchaEngine}; nothing happens if null
	 * @throws ClassNotFoundException if the class is not found
	 * @throws NoSuchMethodException if the class has no public no-argument constructor
	 * @throws IllegalAccessException if the class or its constructor is not accessible
	 * @throws InstantiationException if the class cannot be instantiated
	 * @throws java.lang.reflect.InvocationTargetException if the constructor throws
	 * @throws ClassCastException if the class does not implement {@link CaptchaEngine}
	 * @see #getCaptchaEngine
	 */
	public void setEngine(String clsnm) throws ClassNotFoundException, NoSuchMethodException, IllegalAccessException,
			InstantiationException, java.lang.reflect.InvocationTargetException {
		if (clsnm != null) {
			setEngine((CaptchaEngine) Classes.newInstanceByThread(clsnm));
		}
	}

	/**
	 * Set the captcha engine and redraw the captcha.
	 * @param engine the engine, or null to use the default engine when drawing
	 * ({@link #newCaptchaEngine})
	 * @see #getCaptchaEngine
	 */
	public void setEngine(CaptchaEngine engine) {
		if (_engine != engine) {
			_engine = engine;
		}

		smartDrawCaptcha();
	}

	/**
	 * Get the captcha engine.
	 *
	 * @return the engine set by {@link #setEngine}, or the default one
	 * instantiated by {@link #newCaptchaEngine} on first use
	 * @exception UiException if failed to load the engine.
	 */
	public CaptchaEngine getCaptchaEngine() throws UiException {
		if (_engine == null)
			_engine = newCaptchaEngine();
		return _engine;
	}

	/** Instantiates the default captcha engine.
	 * It is called, if {@link #setEngine} is not called with non-null
	 * engine.
	 *
	 * <p>By default, it looks up the library property called
	 * org.zkoss.zul.captcha.engine.class.
	 * If found, the value is assumed to be
	 * the class name of the captcha engine (it must implement
	 * {@link CaptchaEngine}.
	 * If not found, {@link UiException} is thrown.
	 *
	 * <p>Derived class might override this method to provide your
	 * own default class.
	 *
	 * @return the new engine
	 * @exception UiException if failed to instantiate the engine
	 * @since 3.0.0
	 */
	protected CaptchaEngine newCaptchaEngine() throws UiException {
		final String PROP = "org.zkoss.zul.captcha.engine.class";
		final String klass = Library.getProperty(PROP);
		if (klass == null)
			throw new UiException("Library property,  " + PROP + ", required");

		final Object v;
		try {
			v = Classes.newInstanceByThread(klass);
		} catch (Exception ex) {
			throw UiException.Aide.wrap(ex);
		}
		if (!(v instanceof CaptchaEngine))
			throw new UiException(CaptchaEngine.class + " must be implemented by " + v);
		return (CaptchaEngine) v;
	}

	/**
	 * mark a draw flag to inform that this Captcha needs update.
	 * The captcha is drawn once by the engine in the "onSmartDrawCaptcha" event
	 * posted by this method, however many times it is called before.
	 */
	protected void smartDrawCaptcha() {
		if (_smartDrawCaptcha) {
			return;
		}
		_smartDrawCaptcha = true;
		if (_smartDrawCaptchaListener == null) {
			_smartDrawCaptchaListener = new SerializableEventListener<Event>() {
				public void onEvent(Event event) {
					if (Strings.isBlank(getWidth()))
						throw new UiException("captcha must specify width");

					if (Strings.isBlank(getHeight()))
						throw new UiException("captcha must specify height");

					try {
						byte[] bytes = getCaptchaEngine().generateCaptcha(Captcha.this);
						final AImage image = new AImage("captcha" + new Date().getTime(), bytes);
						setContent(image);
					} catch (java.io.IOException ex) {
						throw UiException.Aide.wrap(ex);
					} finally {
						_smartDrawCaptcha = false;
					}
				}
			};
			addEventListener("onSmartDrawCaptcha", _smartDrawCaptchaListener);
		}
		Events.postEvent("onSmartDrawCaptcha", this, null);
	}

	static int decode(String color) {
		if (color == null) {
			return 0;
		}
		if (color.length() != 7 || color.charAt(0) != '#') {
			throw new UiException("Incorrect color format (#RRGGBB) : " + color);
		}
		return Integer.parseInt(color.substring(1), 16);
	}
}
