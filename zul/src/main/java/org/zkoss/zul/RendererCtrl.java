/* RendererCtrl.java

	Purpose:
		
	Description:
		
	History:
		Fri Aug 19 23:44:56     2005, Created by tomyeh

Copyright (C) 2004 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * An optional interface a renderer implements to be notified before and
 * after the owner component renders a batch of items.
 *
 * <p>Components that render a model with a renderer, such as
 * {@link Listbox}, {@link Grid}, {@link Tree}, {@link Combobox} and
 * {@link Radiogroup}, call the renderer (for example
 * {@link ListitemRenderer#render}) once per item, but one request usually
 * renders several items. If the renderer also
 * implements this interface, the owner calls {@link #doTry} once before the
 * first item of the batch is rendered, {@link #doCatch} if rendering throws,
 * and {@link #doFinally} after the batch. If no item of the batch needs
 * rendering, none of these methods is called.
 *
 * <p>A typical use is to start a transaction in {@link #doTry}, roll it back
 * in {@link #doCatch} and close it in {@link #doFinally}, so the items of a
 * batch are rendered in one transaction.
 *
 * @author tomyeh
 */
public interface RendererCtrl {
	/** Called once before the first item of a batch is rendered.
	 *
	 * <p>If this method throws, no item is rendered, neither
	 * {@link #doCatch} nor {@link #doFinally} is called, and the exception is
	 * thrown to the caller wrapped in a {@link org.zkoss.zk.ui.UiException}.
	 */
	public void doTry();

	/** Called if rendering an item throws. The remaining items of the batch
	 * are not rendered.
	 *
	 * <p>If this method returns normally, the exception is swallowed. To
	 * propagate it, throw it again (or another one); the owner component
	 * wraps it in a {@link org.zkoss.zk.ui.UiException}.
	 * It is not called if {@link #doTry} throws.
	 *
	 * @param ex the exception thrown while rendering
	 * @throws Throwable to propagate the exception
	 */
	public void doCatch(Throwable ex) throws Throwable;

	/** Called after the batch is rendered, whether or not an exception
	 * occurred. If an exception occurred, {@link #doCatch} is called first.
	 * It is not called if {@link #doTry} throws.
	 */
	public void doFinally();
}
