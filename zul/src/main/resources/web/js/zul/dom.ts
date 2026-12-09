/* dom.ts

	Purpose:

	Description:

	History:
		Fri Jul 31 16:37:36     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
jq(function () {
	var zktheme = zk.themeName,
		tname = 'marble'; // shall sync with default theme name
	if (zktheme)
		tname = zktheme;
	jq(document.body).addClass(tname);
});

// ZK-6361: under data-color-scheme="auto", tell MarbleColorScheme#getResolvedScheme what the browser paints;
// it waits for the next request to the server
var _sentColorScheme: string | undefined,
	_schemeSid: number | undefined,
	// one event for all reports: one still waiting then carries the newest scheme
	_schemeReport = new zk.Event(undefined, 'z_colorScheme', {}, {implicit: true, ignorable: true});
function reportColorScheme(): void {
	// a cloud-mode stateless page has no desktop on the server after the GET
	if (zk.isLoaded('stateless') && stateless.cloudMode
		|| document.documentElement.getAttribute('data-color-scheme') != 'auto')
		return;
	const scheme = matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
	if (scheme != _sentColorScheme) {
		_sentColorScheme = scheme;
		_schemeReport.data = {scheme};
		// ZK-6361: EE stateless sets a root as target, which the server may have replaced since
		_schemeReport.target = undefined!;
		zAu.sendAhead(_schemeReport, -1);
	}
}
// ZK-6361: the report is ignorable, so a failed request drops it; its sid is still current at the next one
function resendColorScheme(): void {
	if (Object.values(zk.Desktop.all).some(dt => zAu.getAuRequests(dt).includes(_schemeReport)))
		_schemeSid = zAu.seqId;
	else if (_schemeSid == zAu.seqId) {
		_schemeReport.target = undefined!;
		zAu.send(_schemeReport, -1);
	}
}
jq(function () {
	matchMedia('(prefers-color-scheme: dark)').addEventListener('change', reportColorScheme);
	zWatch.listen({onSend: ['', resendColorScheme]});
	// a wrapper: the build's function exposure does not rewrite a constructor argument
	new MutationObserver(() => {
		_sentColorScheme = undefined; // the server keeps no scheme reported before its first apply(AUTO)
		reportColorScheme();
	}).observe(document.documentElement, {attributes: true, attributeFilter: ['data-color-scheme']});
	// ZK-6361: cloudMode is set by a page AU command; other pages report ahead of mount-time requests
	zk.afterMount(() => zk.isLoaded('stateless') ? zk._apac(reportColorScheme) : reportColorScheme());
});

var $alert = jq.alert,
	icons = {QUESTION: 'z-messagebox-icon z-messagebox-question',
		EXCLAMATION: 'z-messagebox-icon z-messagebox-exclamation',
		INFORMATION: 'z-messagebox-icon z-messagebox-information',
		ERROR: 'z-messagebox-icon z-messagebox-error',
		NONE: 'z-messagebox z-messagebox-none'
	},
	// ZK-6187: only these keys get a kind class; a custom key gets none rather than a free-text class name
	kinds = ['OK', 'CANCEL', 'YES', 'NO', 'RETRY', 'ABORT', 'IGNORE', 'RELOAD'];

function newButton(nm: string, f?: unknown): zul.wgt.Button {
	const kind = nm.toUpperCase();
	return new zul.wgt.Button({
		label: msgzul[kind] || nm,
		// ZK-6187: MessageboxDlg's kind class; no z-messagebox-button, which IceBlue sizes
		sclass: kinds.includes(kind) ? 'z-messagebox-button-' + kind.toLowerCase() : '',
		listeners: {
			onClick: function (this: zul.wgt.Button, evt: zk.Event) {
				if (typeof f == 'function')
					f.call(this, evt);

				// backup first
				var dt = this.desktop!;
				this.$o()!.detach();

				// B70-ZK-1683
				if (zAu.disabledRequest) {
					zAu.disabledRequest = false;
					zAu.sendNow(dt);
				}
			}
		}
	});
}
function getButtons(opts: Record<string, unknown>): zul.wgt.Button[] {
	var btns: zul.wgt.Button[] = [];
	for (var nm in opts) {
		var f = opts[nm];
		// eslint-disable-next-line zk/noNull
		btns.push(newButton(nm, typeof f == 'function' ? f : null));
	}
	if (!btns.length)
		btns.push(newButton('OK')); // ZK-6187: the key, not the localized msgzul.OK, names the kind class
	return btns;
}

jq.alert = function (msg, opts) {
	if (opts && opts.mode == 'os')
		return $alert(msg);

	opts = opts || {};
	// NOTE: From this line on, opts is no longer undefined, but tsc has can't assert
	// this inside a new function scope, even though the scope is nested.
	zk.load('zul.wnd,zul.wgt,zul.box', function () {
		var wnd = zk.Widget.$(jq('$aualert'));
		if (!wnd) {
			const wnd = new zul.wnd.Window({
					id: 'aualert',
					closable: true,
					sclass: 'z-messagebox-window',
					title: opts!.title || zk.appName,
					border: 'normal',
					listeners: {onClose: function (this: zul.wnd.Window) {

						// B70-ZK-1683
						if (zAu.disabledRequest) {
							zAu.disabledRequest = false;
							zAu.sendNow(this.desktop!);
						}
					}},
					children: [
						new zul.wgt.Div({
							sclass: 'z-messagebox-viewport',
							children: [
								new zul.wgt.Div({sclass: icons[(opts!.icon || '').toUpperCase()] || opts!.icon || icons.INFORMATION}),
								new zul.wgt.Div({
									id: 'content',
									sclass: 'z-messagebox',
									children: [
										new zul.wgt.Label({
											id: 'msg',
											value: msg,
											multiline: true
										})
									]
								})
							]
						}),
						new zul.box.Hlayout({
							sclass: 'z-messagebox-buttons',
							children: getButtons(opts!.button as Record<string, unknown>)
						})
					],
					mode: opts!.mode || 'modal'
				});
			let p: zk.Widget | undefined = (opts!.desktop || zk.Desktop.$());
			if (p && (p = p.firstChild) && p.desktop)
				p.appendChild(wnd);
			else
				jq(document.body).append(wnd);
		} else {
			var label = wnd.$f<zul.wgt.Label>('msg')!,
				p = label.parent!,
				pn = p.$n_();
			label.setValue(label.getValue() + '\n' + msg);
			if (!pn.style.height && pn.offsetHeight >= jq.innerHeight() * 0.6) {
				pn.style.height = jq.px0(jq.innerHeight() * 0.6);
			}
		}
	});
};
zAu.wrongValue_ = function (wgt: zk.Widget, msg: string | false): void {
	var efs = wgt.effects_!;
	if (efs.errMesg) {
		efs.errMesg.destroy();
		delete efs.errMesg;
	}
	if (msg !== false) {
		efs.errMesg = {destroy: zk.$void};
		zk.load('zul.inp', function () {
			if (efs.errMesg) //not destroyed yet
				(efs.errMesg = new zul.inp.Errorbox(wgt as zul.inp.InputWidget, msg)).show();
		});
	}
};