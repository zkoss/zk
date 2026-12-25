/* Input.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 29 21:59:11     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.CheckEvent;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;

/**
 * The {@code <input>} element: an interactive control for user input, whose kind is given by the
 * {@code type} attribute.
 * <p>The value ({@link #getValue}) is updated from the client only if an {@code onChange} listener
 * is registered when the element is rendered. The checked state ({@link #isChecked}) is updated
 * when the user changes it by clicking this checkbox or radio button while an {@code onCheck}
 * listener is registered, whether it was added before or after the element is rendered. The
 * component updates them before posting the event; until such an event arrives, they keep the
 * value last set at the server.
 *
 * @author tomyeh
 */
public class Input extends AbstractTag {
	private transient boolean _byClient;

	static {
		addClientEvent(Input.class, Events.ON_CHANGE, 0);
		addClientEvent(Input.class, Events.ON_CHECK, 0);
	}

	/**
	 * Constructs the {@code <input>} element.
	 */
	public Input() {
		this("input");
	}

	/**
	 * Creates a form control with the given tag name and an empty value; used by subclasses such
	 * as {@link Textarea}.
	 * @param tagnm the tag name
	 */
	protected Input(String tagnm) {
		super(tagnm);
		setValue("");
	}

	/**
	 * Returns the value of this control (the {@code value} attribute). It is updated when the
	 * client sends an {@code onChange} event, which happens only if an {@code onChange} listener
	 * is registered when the element is rendered.
	 * <p>Default: {@code ""}.
	 * @return the value, or {@code null} if the attribute has been removed
	 */
	public String getValue() {
		return (String) getDynamicProperty("value");
	}

	/**
	 * Sets the value of this control (the {@code value} attribute).
	 * @param value the value, or {@code null} to remove the attribute
	 * @see #getValue
	 */
	public void setValue(String value) throws WrongValueException {
		setDynamicProperty("value", value);
	}

	/**
	 * Returns whether this checkbox or radio button is checked (the {@code checked} attribute).
	 * It is updated when the client sends an {@code onCheck} event, which happens when the user
	 * changes it by a click while an {@code onCheck} listener is registered, whether the listener
	 * was added before or after the element is rendered.
	 * <p>Default: {@code false}.
	 * @return {@code true} if it is checked
	 */
	public boolean isChecked() {
		final Boolean b = (Boolean) getDynamicProperty("checked");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether this checkbox or radio button is checked (the {@code checked} attribute).
	 * @param checked whether to render the attribute; {@code false} removes it
	 * @see #isChecked
	 */
	public void setChecked(boolean checked) throws WrongValueException {
		setDynamicProperty("checked", checked ? Boolean.valueOf(checked) : null);
	}

	/**
	 * Returns the {@code accept} attribute, the file types a file input accepts, as a
	 * comma-separated list of extensions or MIME types.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getAccept() {
		return (String) getDynamicProperty("accept");
	}

	/**
	 * Sets the {@code accept} attribute.
	 * @param accept the value, or {@code null} to remove the attribute
	 * @see #getAccept
	 * @since 8.0.3
	 */
	public void setAccept(String accept) throws WrongValueException {
		setDynamicProperty("accept", accept);
	}
	/**
	 * Returns the {@code alt} attribute, the alternative text of an image button
	 * ({@code type="image"}).
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getAlt() {
		return (String) getDynamicProperty("alt");
	}

	/**
	 * Sets the {@code alt} attribute.
	 * @param alt the value, or {@code null} to remove the attribute
	 * @see #getAlt
	 * @since 8.0.3
	 */
	public void setAlt(String alt) throws WrongValueException {
		setDynamicProperty("alt", alt);
	}
	/**
	 * Returns the {@code autocomplete} attribute, the autofill hint of the control, such as
	 * {@code "on"}, {@code "off"} or {@code "email"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getAutocomplete() {
		return (String) getDynamicProperty("autocomplete");
	}

	/**
	 * Sets the {@code autocomplete} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param autocomplete the value, or {@code null} to remove the attribute
	 * @see #getAutocomplete
	 * @since 8.0.3
	 */
	public void setAutocomplete(String autocomplete) throws WrongValueException {
		setDynamicProperty("autocomplete", autocomplete);
	}
	/**
	 * Returns whether this control gets the focus when the page is loaded (the {@code autofocus}
	 * attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code autofocus} attribute is on
	 * @since 8.0.3
	 */
	public boolean isAutofocus() {
		final Boolean b = (Boolean) getDynamicProperty("autofocus");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether this control gets the focus when the page is loaded (the {@code autofocus}
	 * attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param autofocus whether to render the attribute; {@code false} removes it
	 * @see #isAutofocus
	 * @since 8.0.3
	 */
	public void setAutofocus(boolean autofocus) throws WrongValueException {
		setDynamicProperty("autofocus", autofocus ? Boolean.valueOf(autofocus) : null);
	}

	/**
	 * Returns the {@code dirname} attribute, the name of the form field that submits the text
	 * direction of the control.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getDirname() {
		return (String) getDynamicProperty("dirname");
	}

	/**
	 * Sets the {@code dirname} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param dirname the value, or {@code null} to remove the attribute
	 * @see #getDirname
	 * @since 8.0.3
	 */
	public void setDirname(String dirname) throws WrongValueException {
		setDynamicProperty("dirname", dirname);
	}
	/**
	 * Returns whether the control is disabled (the {@code disabled} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code disabled} attribute is on
	 * @since 8.0.3
	 */
	public boolean isDisabled() {
		final Boolean b = (Boolean) getDynamicProperty("disabled");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the control is disabled (the {@code disabled} attribute).
	 * @param disabled whether to render the attribute; {@code false} removes it
	 * @see #isDisabled
	 * @since 8.0.3
	 */
	public void setDisabled(boolean disabled) throws WrongValueException {
		setDynamicProperty("disabled", disabled ? Boolean.valueOf(disabled) : null);
	}
	/**
	 * Returns the {@code height} attribute, the height of an image button ({@code type="image"}),
	 * in CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getHeight() {
		return (String) getDynamicProperty("height");
	}

	/**
	 * Sets the {@code height} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param height the value, or {@code null} to remove the attribute
	 * @see #getHeight
	 * @since 8.0.3
	 */
	public void setHeight(String height) throws WrongValueException {
		setDynamicProperty("height", height);
	}
	/**
	 * Returns the {@code inputmode} attribute, the kind of virtual keyboard to show, such as
	 * {@code "numeric"} or {@code "email"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getInputmode() {
		return (String) getDynamicProperty("inputmode");
	}

	/**
	 * Sets the {@code inputmode} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param inputmode the value, or {@code null} to remove the attribute
	 * @see #getInputmode
	 * @since 8.0.3
	 */
	public void setInputmode(String inputmode) throws WrongValueException {
		setDynamicProperty("inputmode", inputmode);
	}
	/**
	 * Returns the {@code list} attribute, the id of a {@code <datalist>} element that suggests
	 * values for this control.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getList() {
		return (String) getDynamicProperty("list");
	}

	/**
	 * Sets the {@code list} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param list the value, or {@code null} to remove the attribute
	 * @see #getList
	 * @since 8.0.3
	 */
	public void setList(String list) throws WrongValueException {
		setDynamicProperty("list", list);
	}
	/**
	 * Returns the {@code max} attribute, the greatest value allowed, for numeric and date or time
	 * types.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getMax() {
		return (String) getDynamicProperty("max");
	}

	/**
	 * Sets the {@code max} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param max the value, or {@code null} to remove the attribute
	 * @see #getMax
	 * @since 8.0.3
	 */
	public void setMax(String max) throws WrongValueException {
		setDynamicProperty("max", max);
	}
	/**
	 * Returns the {@code maxlength} attribute, the maximum number of characters the user can enter.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getMaxlength() {
		return (Integer) getDynamicProperty("maxlength");
	}

	/**
	 * Sets the {@code maxlength} attribute.
	 * @param maxlength the value, or {@code null} to remove the attribute
	 * @see #getMaxlength
	 * @since 8.0.3
	 */
	public void setMaxlength(Integer maxlength) throws WrongValueException {
		setDynamicProperty("maxlength", maxlength);
	}
	/**
	 * Returns the {@code min} attribute, the smallest value allowed, for numeric and date or time
	 * types.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getMin() {
		return (String) getDynamicProperty("min");
	}

	/**
	 * Sets the {@code min} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param min the value, or {@code null} to remove the attribute
	 * @see #getMin
	 * @since 8.0.3
	 */
	public void setMin(String min) throws WrongValueException {
		setDynamicProperty("min", min);
	}

	/**
	 * Returns the {@code minlength} attribute, the minimum number of characters the user must
	 * enter.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public Integer getMinlength() {
		return (Integer) getDynamicProperty("minlength");
	}

	/**
	 * Sets the {@code minlength} attribute.
	 * @param minlength the value, or {@code null} to remove the attribute
	 * @see #getMinlength
	 * @since 10.0.0
	 */
	public void setMinlength(Integer minlength) throws WrongValueException {
		setDynamicProperty("minlength", minlength);
	}
	/**
	 * Returns whether the user can enter or select more than one value (the {@code multiple}
	 * attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code multiple} attribute is on
	 * @since 8.0.3
	 */
	public boolean isMultiple() {
		final Boolean b = (Boolean) getDynamicProperty("multiple");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the user can enter or select more than one value (the {@code multiple}
	 * attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param multiple whether to render the attribute; {@code false} removes it
	 * @see #isMultiple
	 * @since 8.0.3
	 */
	public void setMultiple(boolean multiple) throws WrongValueException {
		setDynamicProperty("multiple", multiple ? Boolean.valueOf(multiple) : null);
	}
	/**
	 * Returns the {@code name} attribute, the name of the control, submitted with its value as part
	 * of the form data.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getName() {
		return (String) getDynamicProperty("name");
	}

	/**
	 * Sets the {@code name} attribute.
	 * @param name the value, or {@code null} to remove the attribute
	 * @see #getName
	 * @since 8.0.3
	 */
	public void setName(String name) throws WrongValueException {
		setDynamicProperty("name", name);
	}
	/**
	 * Returns the {@code pattern} attribute, the regular expression the value must match.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getPattern() {
		return (String) getDynamicProperty("pattern");
	}

	/**
	 * Sets the {@code pattern} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param pattern the value, or {@code null} to remove the attribute
	 * @see #getPattern
	 * @since 8.0.3
	 */
	public void setPattern(String pattern) throws WrongValueException {
		setDynamicProperty("pattern", pattern);
	}
	/**
	 * Returns the {@code placeholder} attribute, the hint shown when the control is empty.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getPlaceholder() {
		return (String) getDynamicProperty("placeholder");
	}

	/**
	 * Sets the {@code placeholder} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param placeholder the value, or {@code null} to remove the attribute
	 * @see #getPlaceholder
	 * @since 8.0.3
	 */
	public void setPlaceholder(String placeholder) throws WrongValueException {
		setDynamicProperty("placeholder", placeholder);
	}
	/**
	 * Returns whether the user cannot change the value (the {@code readonly} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code readonly} attribute is on
	 * @since 8.0.3
	 */
	public boolean isReadonly() {
		final Boolean b = (Boolean) getDynamicProperty("readonly");
		return b != null && b.booleanValue();
	}

	/**
	 * Sets whether the user cannot change the value (the {@code readonly} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param readonly {@code true} renders the attribute; {@code false} or {@code null} removes it
	 * @see #isReadonly
	 * @since 8.0.3
	 */
	public void setReadonly(Boolean readonly) throws WrongValueException {
		setDynamicProperty("readonly", Boolean.TRUE.equals(readonly) ? true : null);
	}
	/**
	 * Returns whether the user must give a value before the form can be submitted (the
	 * {@code required} attribute).
	 * <p>Default: {@code false}.
	 * @return {@code true} if the {@code required} attribute is on
	 * @since 8.0.3
	 */
	public boolean isRequired() {
		final Boolean b = (Boolean) getDynamicProperty("required");
		return b != null && b;
	}

	/**
	 * Sets whether the user must give a value before the form can be submitted (the
	 * {@code required} attribute).
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param required whether to render the attribute; {@code false} removes it
	 * @see #isRequired
	 * @since 8.0.3
	 */
	public void setRequired(boolean required) throws WrongValueException {
		setDynamicProperty("required", required ? true : null);
	}
	/**
	 * Returns the {@code selectiondirection} attribute. HTML defines no such attribute, only the
	 * DOM property {@code selectionDirection}, so browsers ignore it.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getSelectiondirection() {
		return (String) getDynamicProperty("selectiondirection");
	}

	/**
	 * Sets the {@code selectiondirection} attribute.
	 * <p>The attribute is rendered as is, but browsers ignore it.
	 * @param selectiondirection the value, or {@code null} to remove the attribute
	 * @see #getSelectiondirection
	 * @since 8.0.3
	 */
	public void setSelectiondirection(String selectiondirection) throws WrongValueException {
		setDynamicProperty("selectiondirection", selectiondirection);
	}
	/**
	 * Returns the {@code size} attribute, the visible width of the control, in characters.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getSize() {
		return (Integer) getDynamicProperty("size");
	}

	/**
	 * Sets the {@code size} attribute.
	 * @param size the value, or {@code null} to remove the attribute
	 * @see #getSize
	 * @since 8.0.3
	 */
	public void setSize(Integer size) throws WrongValueException {
		setDynamicProperty("size", size);
	}
	/**
	 * Returns {@code null} if the {@code src} attribute, the URL of the image of an image button
	 * ({@code type="image"}), has never been set.
	 * <p>Once it is set, by {@link #setSrc} or {@link #setDynamicProperty}, even to {@code null},
	 * this method throws {@link ClassCastException}: the value is held as an internal wrapper that
	 * encodes the URL when the tag is rendered, not as a {@link String}.
	 * @return {@code null} if {@code src} has never been set; once it is set, this method
	 * fails as described above
	 * @see #setSrc
	 * @since 8.0.3
	 */
	public String getSrc() {
		return (String) getDynamicProperty("src");
	}

	/**
	 * Sets the {@code src} attribute.
	 * <p>The URL is encoded by {@link org.zkoss.zk.ui.Execution#encodeURL} when the tag is
	 * rendered; {@code null} renders a blank placeholder image instead of removing the attribute.
	 * @param src the URL
	 * @see #getSrc
	 * @since 8.0.3
	 */
	public void setSrc(String src) throws WrongValueException {
		setDynamicProperty("src", src);
	}
	/**
	 * Returns the {@code step} attribute, the granularity the value must match.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getStep() {
		return (Integer) getDynamicProperty("step");
	}

	/**
	 * Sets the {@code step} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param step the value, or {@code null} to remove the attribute
	 * @see #getStep
	 * @since 8.0.3
	 */
	public void setStep(Integer step) throws WrongValueException {
		setDynamicProperty("step", step);
	}
	/**
	 * Returns the {@code type} attribute, the kind of control, such as {@code "text"},
	 * {@code "checkbox"}, {@code "radio"}, {@code "file"} or {@code "submit"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getType() {
		return (String) getDynamicProperty("type");
	}

	/**
	 * Sets the {@code type} attribute.
	 * @param type the value, or {@code null} to remove the attribute
	 * @see #getType
	 * @since 8.0.3
	 */
	public void setType(String type) throws WrongValueException {
		setDynamicProperty("type", type);
	}
	/**
	 * Returns the {@code width} attribute, the width of an image button ({@code type="image"}), in
	 * CSS pixels.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getWidth() {
		return (String) getDynamicProperty("width");
	}

	/**
	 * Sets the {@code width} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param width the value, or {@code null} to remove the attribute
	 * @see #getWidth
	 * @since 8.0.3
	 */
	public void setWidth(String width) throws WrongValueException {
		setDynamicProperty("width", width);
	}

	/**
	 * Returns the {@code capture} attribute, the camera a file input of images or videos uses to
	 * capture new media: {@code "user"} or {@code "environment"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getCapture() {
		return (String) getDynamicProperty("capture");
	}

	/**
	 * Returns the {@code form} attribute, the id of the {@code <form>} element this element belongs
	 * to.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @see #setForm
	 * @since 10.0.0
	 */
	public String getForm() {
		return (String) getDynamicProperty("form");
	}

	/**
	 * Sets the {@code form} attribute.
	 * <p>The value must be the id of a {@code <form>} element in the same document. That form
	 * becomes the form owner of this element, even if this element is outside it or inside another
	 * form. If not set, the form owner is the nearest ancestor {@code <form>}, if any.
	 * @param form the value, or {@code null} to remove the attribute
	 * @see #getForm
	 * @since 10.0.0
	 */
	public void setForm(String form) throws WrongValueException {
		setDynamicProperty("form", form);
	}

	/**
	 * Returns the {@code formaction} attribute, the URL that processes the form submitted by this
	 * element.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @see #setFormaction
	 * @since 10.0.0
	 */
	public String getFormaction() {
		return (String) getDynamicProperty("formaction");
	}

	/**
	 * Sets the {@code formaction} attribute.
	 * <p>It applies only if this element is a submit button ({@code type="submit"} or
	 * {@code type="image"}) with a form owner, and then overrides the {@code action} attribute of
	 * the form owner.
	 * @param formaction the value, or {@code null} to remove the attribute
	 * @see #getFormaction
	 * @since 10.0.0
	 */
	public void setFormaction(String formaction) throws WrongValueException {
		setDynamicProperty("formaction", formaction);
	}

	/**
	 * Returns the {@code formenctype} attribute, the MIME type used to encode the form data
	 * submitted by this element.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @see #setFormenctype
	 * @since 10.0.0
	 */
	public String getFormenctype() {
		return (String) getDynamicProperty("formenctype");
	}

	/**
	 * Sets the {@code formenctype} attribute.
	 * <p>It applies only if this element is a submit button ({@code type="submit"} or
	 * {@code type="image"}) with a form owner.
	 * @param formenctype the value, or {@code null} to remove the attribute
	 * @see #getFormenctype
	 * @since 10.0.0
	 */
	public void setFormenctype(String formenctype) throws WrongValueException {
		setDynamicProperty("formenctype", formenctype);
	}

	/**
	 * Returns the {@code formmethod} attribute, the HTTP method used when this element submits
	 * the form.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @see #setFormmethod
	 * @since 10.0.0
	 */
	public String getFormmethod() {
		return (String) getDynamicProperty("formmethod");
	}

	/**
	 * Sets the {@code formmethod} attribute.
	 * <p>It applies only if this element is a submit button ({@code type="submit"} or
	 * {@code type="image"}) with a form owner.
	 * @param formmethod the value, or {@code null} to remove the attribute
	 * @see #getFormmethod
	 * @since 10.0.0
	 */
	public void setFormmethod(String formmethod) throws WrongValueException {
		setDynamicProperty("formmethod", formmethod);
	}

	/**
	 * Returns the {@code formnovalidate} attribute, which, when present, skips the validation of
	 * the form submitted by this element.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @see #setFormnovalidate
	 * @since 10.0.0
	 */
	public String getFormnovalidate() {
		return (String) getDynamicProperty("formnovalidate");
	}

	/**
	 * Sets the {@code formnovalidate} attribute.
	 * <p>If this element is a submit button, the form is not validated when it is submitted,
	 * whatever the {@code novalidate} attribute of the form owner. It is an HTML boolean attribute:
	 * it takes effect whenever it is present.
	 * @param formnovalidate the value, or {@code null} to remove the attribute
	 * @see #getFormnovalidate
	 * @since 10.0.0
	 */
	public void setFormnovalidate(String formnovalidate) throws WrongValueException {
		setDynamicProperty("formnovalidate", formnovalidate);
	}

	/**
	 * Returns the {@code formtarget} attribute, where to display the response of the form submitted
	 * by this element.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @see #setFormtarget
	 * @since 10.0.0
	 */
	public String getFormtarget() {
		return (String) getDynamicProperty("formtarget");
	}

	/**
	 * Sets the {@code formtarget} attribute.
	 * <p>If this element is a submit button, the value is an author-defined name of a browsing
	 * context (a tab, a window or an {@code <iframe>}) or an underscore-prefixed keyword, such as
	 * {@code "_blank"}. It overrides the {@code target} attribute of the form owner.
	 * @param formtarget the value, or {@code null} to remove the attribute
	 * @see #getFormtarget
	 * @since 10.0.0
	 */
	public void setFormtarget(String formtarget) throws WrongValueException {
		setDynamicProperty("formtarget", formtarget);
	}

	/**
	 * Sets the {@code capture} attribute.
	 * @param capture the value, or {@code null} to remove the attribute
	 * @see #getCapture
	 * @since 10.0.0
	 */
	public void setCapture(String capture) throws WrongValueException {
		setDynamicProperty("capture", capture);
	}

	/**
	 * Returns the widget class, {@code "zhtml.Input"}.
	 *
	 * @since 8.0.0
	 */
	public String getWidgetClass() {
		return "zhtml.Input";
	}

	protected void smartUpdate(String attr, java.lang.Object value) {
		if (!_byClient)
			super.smartUpdate(attr, value);
	}

	/**
	 * Processes an AU request. For {@code onChange} and {@code onCheck}, it updates the value
	 * ({@link #setValue}) or the checked state ({@link #setChecked}) from the request and then
	 * posts the event; other requests are passed to the superclass.
	 *
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHANGE)) {
			InputEvent evt = InputEvent.getInputEvent(request, getValue());

			final String value = evt.getValue();
			_byClient = true;
			try {
				setValue(value);
			} finally {
				_byClient = false;
			}

			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_CHECK)) {
			CheckEvent evt = CheckEvent.getCheckEvent(request);

			_byClient = true;
			try {
				setChecked(evt.isChecked());
			} finally {
				_byClient = false;
			}

			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}
}
