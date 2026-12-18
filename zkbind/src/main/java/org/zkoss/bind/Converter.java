/* Converter.java

	Purpose:
		
	Description:
		
	History:
		Jun 22, 2011 9:55:14 AM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

import org.zkoss.zk.ui.Component;

/**
 * Converts a value between a component attribute and a view model property during data
 * binding: {@link #coerceToUi} on load, and {@link #coerceToBean} on save.
 *
 * <p>Give a binding a converter with {@code @converter(...)}, which takes a converter
 * instance (such as a view model property), the name of a built-in converter (such as
 * {@code 'formattedDate'}, {@code 'formattedNumber'} or {@code 'formattedTime'}), or a
 * class name; further arguments reach the converter through
 * {@link BindContext#getConverterArg(String)}. A converter named by its class is created
 * once and shared, so it must be stateless.
 *
 * <p>For example:
 * <pre>{@code
 * <vlayout viewModel="@id('vm') @init('foo.ConverterVM')">
 *     <textbox value="@bind(vm.creationDate) @converter(vm.myConverter, format='yyyy/MM/dd')"/>
 *     <textbox value="@bind(vm.creationDate) @converter('foo.MyDateFormatConverter', format='yyyy/MM/dd')"/>
 *     <label value="@load(vm.price) @converter('formattedNumber', format='###,##0.00')"/>
 * </vlayout>
 * }</pre>
 * <pre>{@code
 * public class MyDateFormatConverter implements Converter<String, Date, Component> {
 *     public String coerceToUi(Date date, Component comp, BindContext ctx) {
 *         String format = (String) ctx.getConverterArg("format");
 *         return date == null ? null : new SimpleDateFormat(format).format(date);
 *     }
 *
 *     public Date coerceToBean(String text, Component comp, BindContext ctx) {
 *         String format = (String) ctx.getConverterArg("format");
 *         try {
 *             return text == null ? null : new SimpleDateFormat(format).parse(text);
 *         } catch (ParseException e) {
 *             throw UiException.Aide.wrap(e);
 *         }
 *     }
 * }
 * }</pre>
 *
 * @param <U> the type of the component attribute
 * @param <B> the type of the view model property
 * @param <C> the type of the component
 * @author henrichen
 * @author dennis
 * @since 6.0.0
 */
public interface Converter<U, B, C extends Component> {

	/**
	 * A value that a converter returns to skip the load into the component, or the save into
	 * the view model. It is useful for a converter that updates the component directly.
	 * <p>To return it, declare the type parameter {@code U} or {@code B} as {@link Object}.
	 * @since 6.0.1
	 */
	public Object IGNORED_VALUE = new Object();

	/**
	 * Converts a view model property value to the value to load into the component.
	 * @param beanProp the value of the view model property
	 * @param component the component to load the value into
	 * @param ctx the bind context
	 * @return the value to load into the component, or {@link #IGNORED_VALUE} to skip the
	 * load
	 */
	public U coerceToUi(B beanProp, C component, BindContext ctx);

	/**
	 * Converts a component attribute value to the value to save into the view model.
	 * @param compAttr the value of the component attribute
	 * @param component the component that provides the value
	 * @param ctx the bind context
	 * @return the value to save into the view model, or {@link #IGNORED_VALUE} to skip the
	 * save
	 */
	public B coerceToBean(U compAttr, C component, BindContext ctx);
}
