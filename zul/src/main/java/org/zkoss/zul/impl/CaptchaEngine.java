/* SimpleChartEngine.java

	Purpose:
		
	Description:
		
	History:
		Tue Aug 1 10:30:48     2006, Created by henrichen

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

/**
 * Renders the distorted image of a {@link org.zkoss.zul.Captcha}.
 *
 * <p>A captcha uses the engine given to {@link org.zkoss.zul.Captcha#setEngine(CaptchaEngine)};
 * without one, it instantiates the class named by the library property
 * {@code org.zkoss.zul.captcha.engine.class}. ZK PE and EE set this property; without
 * it, {@link org.zkoss.zul.Captcha#getCaptchaEngine} throws
 * {@link org.zkoss.zk.ui.UiException}.
 *
 * @see org.zkoss.zul.Captcha
 */
public interface CaptchaEngine {
	/**
	 * Generates the distorted captcha image from the given data.
	 * @param data the data to draw; {@link org.zkoss.zul.Captcha} passes itself
	 * @return the encoded image
	 */
	public byte[] generateCaptcha(Object data);
}
