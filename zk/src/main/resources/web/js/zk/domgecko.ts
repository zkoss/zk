/* domgecko.ts

	Purpose:

	Description:

	History:
		Tue Sep 28 19:09:15 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
Object.assign<zk.JQZK, Partial<zk.JQZK>>(zjq.prototype, {
	beforeHideOnUnbind: zk._resetIframes //Bug 3076384
});