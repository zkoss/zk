/* Captcha.ts

	Purpose:

	Description:

	History:
		Fri Mar 27 14:53:11     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The generic captcha component.
 *
 * The server draws the captcha image and sends it as the image source, so
 * this widget adds nothing to {@link zul.wgt.Image}.
 */
@zk.WrapClass('zul.wgt.Captcha')
export class Captcha extends zul.wgt.Image {}