/* Codeeditor.java

        Purpose:
                
        Description:
                
        History:
                Thu Jun 18 18:05:45 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import java.io.IOException;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zk.ui.ext.Disable;
import org.zkoss.zk.ui.ext.Readonly;
import org.zkoss.zk.ui.sys.ContentRenderer;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * A code editor that loads and edits source code with syntax highlighting.
 *
 * <p>The Community Edition build provides basic editing: setting/loading the
 * content ({@link #setValue}), choosing the highlight language
 * ({@link #setLanguage}), toggling read-only ({@link #isReadonly}) and line
 * numbers ({@link #setLineNumbers}), and an optional light/dark editor color
 * scheme ({@link #setColorScheme}). Edits are reported to the server through the
 * standard {@code onChange}/{@code onChanging} events carrying an
 * {@link InputEvent}, so {@code value} participates in data binding the same way
 * as other input components: {@code onChange} is sent when the editor loses
 * focus with a changed content, and {@code onChanging} while typing, only if
 * a listener for it is registered. The editor normalizes line endings to LF.
 * <pre>{@code
 * <codeeditor language="java" value="@bind(vm.source)" height="300px"/>
 * <codeeditor language="json" readonly="true" lineNumbers="false" colorScheme="dark"
 *     value="@load(vm.json)"/>
 * }</pre>
 *
 * <p>Advanced capabilities (autocomplete, lint, code folding, multi-cursor,
 * search/replace, diff) are not part of the CE build; the client widget has
 * an extension point through which they can be added.
 *
 * @author peakerlee
 * @since 11.0.0
 */
public class Codeeditor extends XulElement implements Disable, Readonly {
	/** The accepted {@link #setLanguage} tokens. The default {@code "plain"}
	 * must be present, otherwise explicitly setting {@code language="plain"}
	 * would be rejected by {@link Utils#checkEnum}.
	 */
	private static final String[] LANGS = { "plain", "html", "xml", "java", "javascript", "css", "json", "sql",
			"markdown" };
	/** The accepted {@link #setColorScheme} tokens. The default {@code "light"}
	 * must be present, otherwise explicitly setting {@code colorScheme="light"}
	 * would be rejected by {@link Utils#checkEnum}.
	 */
	private static final String[] COLOR_SCHEMES = { "light", "dark" };

	private String _value = "";
	private String _language = "plain";
	private boolean _readonly;
	private boolean _disabled;
	private boolean _lineNumbers = true;
	private int _tabSize = 4;
	private String _colorScheme = "light";

	static {
		addClientEvent(Codeeditor.class, Events.ON_CHANGE, CE_IMPORTANT | CE_REPEAT_IGNORE);
		addClientEvent(Codeeditor.class, Events.ON_CHANGING, CE_DUPLICATE_IGNORE);
		addClientEvent(Codeeditor.class, Events.ON_FOCUS, CE_DUPLICATE_IGNORE);
		addClientEvent(Codeeditor.class, Events.ON_BLUR, CE_DUPLICATE_IGNORE);
	}

	/** Constructs an editor with empty content. */
	public Codeeditor() {
	}

	/** Constructs an editor with the given content.
	 * @param value the source code; {@code null} is treated as an empty string
	 */
	public Codeeditor(String value) {
		setValue(value);
	}

	/**
	 * Returns the editor content, as last set at the server or committed by
	 * {@code onChange}; {@code onChanging} does not update it.
	 * <p>Default: an empty string.
	 * @return the source code, never null
	 */
	public String getValue() {
		return _value;
	}

	/**
	 * Sets the editor content.
	 *
	 * @param value the source code; {@code null} is treated as an empty string.
	 * @see #getValue
	 * @since 11.0.0
	 */
	public void setValue(String value) {
		if (value == null)
			value = "";
		if (!Objects.equals(_value, value)) {
			_value = value;
			smartUpdate("value", _value);
		}
	}

	/**
	 * Returns the syntax-highlight language, one of the tokens listed in
	 * {@link #setLanguage}.
	 * <p>Default: {@code "plain"}.
	 * @return the language token, never null
	 */
	public String getLanguage() {
		return _language;
	}

	/**
	 * Sets the syntax-highlight language.
	 *
	 * @param language one of {@code plain}, {@code html}, {@code xml},
	 * {@code java}, {@code javascript}, {@code css}, {@code json}, {@code sql},
	 * {@code markdown}; {@code null} resets it to the default {@code "plain"}.
	 * @exception WrongValueException if {@code language} is non-null and not an
	 * accepted token.
	 * @since 11.0.0
	 */
	public void setLanguage(String language) {
		language = Utils.checkEnum(language, "plain", "Unknown language: ", LANGS);
		if (!Objects.equals(_language, language)) {
			_language = language;
			smartUpdate("language", _language);
		}
	}

	/**
	 * Returns whether the editor is read-only.
	 * <p>Default: false.
	 */
	public boolean isReadonly() {
		return _readonly;
	}

	/**
	 * Sets whether the editor is read-only.
	 *
	 * @param readonly whether to forbid editing the content.
	 * @since 11.0.0
	 */
	public void setReadonly(boolean readonly) {
		if (_readonly != readonly) {
			_readonly = readonly;
			smartUpdate("readonly", _readonly);
		}
	}

	/**
	 * Returns whether the editor is disabled.
	 * <p>Default: false.
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Sets whether the editor is disabled. A disabled editor cannot be edited
	 * or focused and is shown dimmed; unlike {@link #setReadonly}, which keeps
	 * the content focusable and selectable.
	 *
	 * @param disabled whether to disable the editor.
	 * @since 11.0.0
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", _disabled);
		}
	}

	/**
	 * Returns whether the gutter line numbers are shown.
	 * <p>Default: true.
	 * @return whether the line numbers are shown
	 */
	public boolean isLineNumbers() {
		return _lineNumbers;
	}

	/**
	 * Sets whether the gutter line numbers are shown.
	 *
	 * @param lineNumbers whether to show the line-number gutter.
	 * @since 11.0.0
	 */
	public void setLineNumbers(boolean lineNumbers) {
		if (_lineNumbers != lineNumbers) {
			_lineNumbers = lineNumbers;
			smartUpdate("lineNumbers", _lineNumbers);
		}
	}

	/**
	 * Returns the number of columns a tab character is rendered as.
	 * <p>Default: 4.
	 * @return the number of columns of a tab, at least 1
	 */
	public int getTabSize() {
		return _tabSize;
	}

	/**
	 * Sets how many columns a tab character is rendered as. The indent character
	 * itself is always a tab; this only changes its displayed width.
	 *
	 * @param tabSize a positive column count; the default is 4.
	 * @throws WrongValueException if {@code tabSize} is less than 1.
	 * @since 11.0.0
	 */
	public void setTabSize(int tabSize) {
		if (tabSize < 1)
			throw new WrongValueException("tabSize must be a positive integer: " + tabSize);
		if (_tabSize != tabSize) {
			_tabSize = tabSize;
			smartUpdate("tabSize", _tabSize);
		}
	}

	/**
	 * Returns the editor color scheme.
	 * <p>Default: {@code "light"}.
	 * @return {@code "light"} or {@code "dark"}
	 */
	public String getColorScheme() {
		return _colorScheme;
	}

	/**
	 * Sets the editor color scheme. The default {@code light} editor takes the page's
	 * surface and follows its color scheme: on a page in Marble's dark color scheme it
	 * renders dark, with the dark syntax palette. {@code dark} renders the dark editor
	 * whatever the page's color scheme.
	 *
	 * @param colorScheme {@code light} or {@code dark}; {@code null} resets it to
	 * the default {@code "light"}.
	 * @exception WrongValueException if {@code colorScheme} is non-null and neither
	 * {@code light} nor {@code dark}.
	 * @since 11.0.0
	 */
	public void setColorScheme(String colorScheme) {
		colorScheme = Utils.checkEnum(colorScheme, "light", "Unknown color scheme: ", COLOR_SCHEMES);
		if (!Objects.equals(_colorScheme, colorScheme)) {
			_colorScheme = colorScheme;
			smartUpdate("colorScheme", _colorScheme);
		}
	}

	protected boolean isChildable() {
		return false;
	}

	protected void renderProperties(ContentRenderer renderer) throws IOException {
		super.renderProperties(renderer);
		if (!_value.isEmpty())
			render(renderer, "value", _value);
		if (!"plain".equals(_language))
			render(renderer, "language", _language);
		if (_readonly)
			render(renderer, "readonly", true);
		if (_disabled)
			render(renderer, "disabled", true);
		if (!_lineNumbers)
			renderer.render("lineNumbers", false);
		if (_tabSize != 4)
			render(renderer, "tabSize", _tabSize);
		if (!"light".equals(_colorScheme))
			render(renderer, "colorScheme", _colorScheme);
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link XulElement#service},
	 * it handles onChange, which updates {@link #getValue} and posts an
	 * {@link InputEvent} unless the content did not change, and onChanging,
	 * which posts an {@link InputEvent} without updating the value.
	 */
	public void service(AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHANGE) || cmd.equals(Events.ON_CHANGING)) {
			// Rebuild the payload through the factory (reads only data.get("value"));
			// never trust request.getData() wholesale.
			final InputEvent evt = InputEvent.getInputEvent(request, _value);
			if (cmd.equals(Events.ON_CHANGE)) {
				if (Objects.equals(_value, evt.getValue()))
					return; //Bug 1881557: don't post onChange when the value wasn't modified
				_value = evt.getValue();
			}
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}
}
