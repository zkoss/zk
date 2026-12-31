/* Upload.ts

	Purpose:

	Description:

	History:
		Fri Jul 17 16:44:50     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
function _cancel(o: Upload, sid?: number, finish?: boolean): void {
	var key = o.getKey(sid),
		uplder = o.uploaders[key];
	if (uplder)
		uplder.destroy(finish);
	delete o.uploaders[key];
}
function _initUploader(o: Upload, form: HTMLFormElement, val: string): void {
	var key = o.getKey(o.sid),
		uplder = new zul.Uploader(o, key, form, val);
	if (zul.Upload.start(uplder))
		o.uploaders[key] = uplder;
}
function _start(o: Upload, form: HTMLFormElement, val: string): void {
	// delete old upload temp file, if it's not uploaded yet.
	const oldKey = o.getKey(o.sid - 1),
		oldUploader = o.uploaders[oldKey];

	if (oldUploader && oldUploader.isStart && !zk.processing) {
		_cancel(o, o.sid - 1, false);
	}


	//B50-ZK-255: FileUploadBase$SizeLimitExceededException
	//will not warning in browser
	_initUploader(o, form, val);
	o.sid++;
	o.initContent();
}
interface ZKInputElement extends HTMLInputElement {
	/** @internal */
	_ctrl: zul.Upload;
	z$proxy: HTMLElement;
}
function _onchange(this: ZKInputElement, _evt): void {
	var n = this,
		upload = n._ctrl,
		form = n.form!,
		// we don't use jq().remove() in this case, because we have to use its reference.
		p = form.parentNode!;
	p.parentNode!.removeChild(p);
	upload._formDetached = true;
	var fileName = !n.files || n.files.length == 1 ? n.value : (function (files) {
		var fns: string[] = [];
		for (var len = files.length; len--;)
			fns.unshift(files[len].name);
		return fns.join(',');
	})(n.files);
	_start(n._ctrl, form, fileName);
}

if (zk.opera) {
	var _syncQue: Upload[] = [],
		_syncId: number | undefined,
		_syncNow = function (): void {
			for (var j = _syncQue.length; j--;)
				_syncQue[j].sync();
		},
		_addSyncQue = function (upld: Upload): void {
			if (!_syncQue.length)
				_syncId = setInterval(_syncNow, 1500);
			_syncQue.push(upld);
		},
		_rmSyncQue = function (upld: Upload): void {
			_syncQue.$remove(upld);
			if (_syncId && !_syncQue.length) {
				clearInterval(_syncId);
				_syncId = undefined;
			}
		};
}

/** Helper class for implementing the fileupload.
 *
 * An instance belongs to a widget, such as a button with `upload`, and appends an
 * invisible file input next to it (or into the given parent). When the user chooses
 * the files, an {@link Uploader} is created to send them to the server.
 */
@zk.WrapClass('zul.Upload')
export class Upload extends zk.Object {
	/** The sequential number of the next uploader; it is increased each time the user
	 * chooses files. Defaults to `0`.
	 */
	sid = 0;
	/** The uploaders of this upload, keyed by {@link getKey}. */
	uploaders: Record<string, Uploader>;
	/** The error types that are not shown to the user; see {@link error}. Defaults to
	 * an empty array.
	 */
	suppressedErrors: string[];
	/** The maximum size, in kilobytes, of the files to upload, as the string given in
	 * the option; `undefined` if no limit is given. The limit is checked against the
	 * total size of the chosen files, if it is greater than zero.
	 */
	maxsize?: string;
	/** `'true'` if the user can choose multiple files; `undefined` if not specified. */
	multiple?: string;
	/** The accepted file types, separated by `|`, as the `accept` of the file input;
	 * `undefined` if not specified.
	 */
	accept?: string;
	/** Whether the `native` option is specified; `undefined` if not. */
	isNative?: boolean;
	/** @internal */
	_clsnm: string;
	/** @internal */
	_wgt?: zk.Widget;
	/** @internal */
	_parent?: HTMLElement;
	/** @internal */
	_tooltiptext?: string;
	/** @internal */
	_outer!: HTMLElement;
	/** @internal */
	_inp!: HTMLElement | undefined;
	/** @internal */
	_formDetached: unknown;
	/** @internal */
	_aded?: zul.wgt.ADBS;

	/**
	 * Creates the upload and its file input.
	 * @param wgt - the widget belongs to the file upload
	 * @param parent - the element representing where the upload element is appended;
	 * if `undefined`, it is inserted after the widget's DOM element.
	 * @param option - the upload option, a comma-separated list of `maxsize=`,
	 * `multiple=`, `accept=` (file types separated by `|`), `suppressedErrors=`
	 * (error types separated by `|`), `native`, and optionally the class name of the
	 * {@link UploadViewer} to use (`true` is ignored).
	 */
	constructor(wgt: zk.Widget, parent: HTMLElement | undefined, option: string) {
		super();
		this.uploaders = {};
		this.suppressedErrors = [];

		var cls: string | undefined;

		for (var attrs = option.split(','), i = 0, len = attrs.length; i < len; i++) {
			var attr = attrs[i].trim();
			if (attr.startsWith('maxsize='))
				this.maxsize = attr.match(new RegExp(/maxsize=([^,]*)/))![1];
			else if (attr.startsWith('multiple='))
				this.multiple = attr.match(new RegExp(/multiple=([^,]*)/))![1];
			else if (attr.startsWith('accept='))
				this.accept = attr.match(new RegExp(/accept=([^,]*)/))![1];
			else if (attr.startsWith('suppressedErrors='))
				this.suppressedErrors = attr.match(new RegExp(/suppressedErrors=([^,]*)/))![1].split('|');
			else if (attr == 'native')
				this.isNative = true;
			else if (attr != 'true')
				cls = attr;
		}

		this._clsnm = cls ?? '';

		this._wgt = wgt;

		this._parent = parent;
		if (wgt._tooltiptext) // ZK-751
			this._tooltiptext = wgt._tooltiptext;

		this.initContent();
	}

	/**
	 * Synchronizes the visual states of the element with fileupload: moves the file
	 * input over the widget. It does nothing if the form has been detached for
	 * uploading, or after {@link destroy}.
	 */
	sync(): void {
		const wgt = this._wgt;
		if (wgt && !this._formDetached) {
			var ref = wgt.$n()!,
				parent = this._parent,
				outer = (parent ? parent.lastChild : ref.nextSibling) as HTMLElement,
				inp = outer.firstChild!.firstChild as HTMLElement,
				refof = zk(ref).revisedOffset(),
				outerof = jq(outer).css({top: '0', left: '0'}).zk.revisedOffset(),
				st = outer.style;
			st.top = (refof[1] - outerof[1]) + 'px';
			st.left = (refof[0] - outerof[0]) + 'px';

			inp.style.height = '0px';
			inp.style.width = '0px'; // ZK-4222: Replace deprecated CSS property clip:rect(...)
		}
	}

	/**
	 * Creates the file input (in a form) next to the widget, and listens to its
	 * `change` event. It is called by the constructor and again after each choice of
	 * files, so a new file input is ready for the next upload.
	 */
	initContent(): void {
		var wgt = this._wgt!,
			parent = this._parent,
			ref = wgt.$n()!,
			html = '<span class="z-upload"'
				 + (this._tooltiptext ? ' title="' + zUtl.encodeXML(this._tooltiptext) + '"' : '') // ZK-751
				 + '><form enctype="multipart/form-data" method="POST">'
				 + '<input name="file" type="file"'
				// multiple="" for Firefox, multiple for Chrome
				 + (this.multiple == 'true' ? ' multiple="" multiple' : '')
				 + (this.accept ? ' accept="' + this.accept.replace(new RegExp('\\|', 'g'), ',') + '"' : '')
				 + ' hidefocus="true" tabindex="-1" style="height:'
				 + ref.offsetHeight + 'px"/></form></span>';

		if (parent)
			jq(parent).append(DOMPurify.sanitize(html));
		else
			jq(wgt).after(DOMPurify.sanitize(html));
		delete this._formDetached;

		//B50-3304877: autodisable and Upload
		if (!wgt._autodisable_self) {
			var self = this;
			//B65-ZK-2111: Sync later to prevent the external style change button offset height/width.
			setTimeout(function () {
				self.sync();
			}, 50);
		}

		var outer = this._outer = (parent ? parent.lastChild : ref.nextSibling) as HTMLElement,
			inp = outer.firstChild!.firstChild as ZKInputElement;

		this._inp = inp;

		if (zk.opera) { //in opera, relative not correct (test2/B50-ZK-363.zul)
			outer.style.position = 'absolute';
			_addSyncQue(this);
		}

		inp.z$proxy = ref;
		inp._ctrl = this;

		jq(inp).change(_onchange);
	}

	/**
	 * Triggers the click of the file input to open the file dialog.
	 */
	openFileDialog(): void {
		jq(this._inp).click();
	}

	/**
	 * Destroys the fileupload. You cannot use this object any more.
	 */
	destroy(): void {
		if (zk.opera)
			_rmSyncQue(this);

		jq(this._outer).remove();
		this._inp = undefined;
		this._wgt = this._parent = undefined;
		for (var v in this.uploaders) {
			var uplder = this.uploaders[v];
			if (uplder) {
				delete this.uploaders[v];
				uplder.destroy();
			}
		}
	}

	/**
	 * Returns the key of an uploader.
	 * @param sid - the sequential number of the uploader
	 * @returns the UUID of the widget (empty if destroyed), followed by `_uplder_` and
	 * the sequential number.
	 */
	getKey(sid?: number): string {
		return (this._wgt ? this._wgt.uuid : '') + '_uplder_' + sid;
	}

	/**
	 * Cancels the fileupload if the fileupload is progressing.
	 * @param sid - the sequential number of the uploader
	 */
	cancel(sid?: number): void {
		_cancel(this, sid);
	}

	/**
	 * Finishes the fileupload if the fileupload is done.
	 * @param sid - the sequential number of the uploader
	 */
	finish(sid: number): void {
		_cancel(this, sid, true);
	}

	/**
	 * Returns the files of the latest uploader.
	 * @returns the files being uploaded; `undefined` if there is no such uploader.
	 */
	getFile(): FileList | undefined {
		const uploader = this.uploaders[this.getKey(this.sid - 1)];
		if (uploader) {
			return uploader.getFile();
		}
		return undefined;
	}

	/**
	 * Shows the error message of the fileupload, and then closes the upload.
	 *
	 * The message may start with an error type followed by a colon, such as
	 * `size-limit-exceeded:`; the type is removed from the message, and the message is
	 * not shown if the type is in {@link suppressedErrors}. It does nothing if there is
	 * no such widget.
	 * @param msg - the error message
	 * @param uuid - the UUID of the widget
	 * @param sid - the sequential number of the uploader
	 */
	static error(msg: string, uuid?: string, sid?: number): void {
		var wgt = zk.Widget.$(uuid);
		if (wgt) {
			var errorType: string | undefined,
				matched = msg.match('^([\\w-]+?):'),
				uploader = wgt._uplder,
				suppressedErrors = uploader ? uploader.suppressedErrors : [];
			if (matched) {
				msg = msg.replace(matched[0], '');
				errorType = matched[1];
			}
			if (!errorType || !suppressedErrors.includes(errorType)) {
				jq.alert(msg, {desktop: wgt.desktop!, icon: 'ERROR'});
			}
			zul.Upload.close(uuid, sid);
		}
	}

	/**
	 * Closes the fileupload by cancelling the uploader.
	 * @param uuid - the UUID of the widget
	 * @param sid - the sequential number of the uploader
	 */
	static close(uuid?: string, sid?: number): void {
		var wgt = zk.Widget.$(uuid);
		if (!wgt || !wgt._uplder) return;
		wgt._uplder.cancel(sid);
	}

	/**
	 * Sends the upload result to server, after finishing the uploader.
	 * @param uuid - the UUID of the widget
	 * @param contentId - the ID of the content being uploaded
	 * @param sid - the sequential number of the uploader
	 */
	static sendResult(uuid: string, contentId: string, sid: number): void {
		var wgt = zk.Widget.$(uuid);
		if (!wgt || !wgt._uplder) return;
		wgt._uplder.finish(sid);
		zAu.send(new zk.Event(wgt.desktop, 'updateResult', {
			contentId: contentId,
			wid: wgt.uuid,
			sid: sid
		}));
	}

	/**
	 * Returns whether the upload of the widget has finished.
	 *
	 * It checks the uploader queue ({@link files}) for an uploader whose ID starts with
	 * the UUID of the widget.
	 * @param wgt - the widget
	 * @returns `false` if an uploader in {@link files}, being uploaded or waiting,
	 * belongs to the widget; `true` otherwise.
	 */
	static isFinish(wgt: zk.Widget): boolean {
		for (var key = (typeof wgt == 'string' ? wgt : wgt.uuid) + '_uplder_',
				f = zul.Upload.files, i = f.length; i--;)
			if (f[i].id.startsWith(key))
				return false;
		return true;
	}

	/**
	 * Adds the uploader to the queue, and starts the first uploader in the queue if
	 * none is started. Uploaders are run one after another.
	 * @param uplder - the uploader to queue; `undefined` to just start the queue.
	 * @returns `false` if the started uploader refused to start (such as exceeding the
	 * maximum size); `true` otherwise.
	 */
	static start(uplder?: Uploader): boolean {
		var files = zul.Upload.files;
		if (uplder)
			files.push(uplder);
		if (files[0] && !files[0].isStart) {
			files[0].isStart = true;
			return files[0].start();
		}
		return true;
	}

	/**
	 * Removes the uploader from the queue, and then starts the next one.
	 * @param uplder - the uploader to remove
	 */
	static destroy(uplder: Uploader): void {
		for (var files = zul.Upload.files, i = files.length; i--;)
			if (files[i].id == uplder.id) {
				files.splice(i, 1);
				break;
			}
		zul.Upload.start();
	}

	/** The queue of the uploaders of all the uploads; the first one is the one being
	 * uploaded. Defaults to an empty array.
	 */
	static files: Uploader[] = [];
}
/**
 * The uploader of the files chosen by one action of the user.
 *
 * One {@link Upload} can have several uploaders, each with its own sequential
 * number, and the queue {@link Upload.files} runs them one at a time. It shows the
 * progress with an {@link UploadViewer}.
 */
@zk.WrapClass('zul.Uploader')
export class Uploader extends zk.Object {
	/**
	 * The ID of the uploader, that is, {@link Upload.getKey} of its sequential number.
	 */
	id: string;
	/** The name of the file to be uploaded; several names are joined by a comma. */
	flnm: string;
	/** @internal */
	_upload?: Upload;
	/** @internal */
	_form: HTMLFormElement | undefined;
	/** @internal */
	_parent: HTMLElement | undefined;
	/** @internal */
	_sid: number;
	/** @internal */
	_wgt?: zk.Widget;
	/** The viewer showing the progress of this uploader. */
	viewer?: UploadViewer;
	/** @internal */
	_echo?: boolean;
	/** Whether it has been started by {@link Upload.start}. */
	isStart?: boolean;
	/**
	 * Creates the uploader and its viewer.
	 *
	 * @param upload - the upload object belong to the file uploader
	 * @param id - the ID of the uploader
	 * @param form - the element representing where the uploader element is appended
	 * @param flnm - the name of the file to be uploaded
	 */
	constructor(upload: Upload, id: string, form: HTMLFormElement, flnm: string) {
		super();
		this.id = id;
		this.flnm = flnm;
		this._upload = upload;
		this._form = form;
		this._parent = form.parentNode as HTMLElement | undefined;
		this._sid = upload.sid;
		this._wgt = upload._wgt;

		var viewer: UploadViewer | undefined,
			self = this;
		if (!upload._clsnm) viewer = new zul.UploadViewer(this, flnm);
		else
			zk.$import(upload._clsnm, function (cls: typeof UploadViewer) {
				viewer = new cls(self, flnm);
			});
		this.viewer = viewer;
	}

	/**
	 * Returns the files to upload.
	 * @returns the files; `undefined` if the uploader has been destroyed.
	 */
	getFile(): FileList | undefined {
		return this._form ? (this._form[0] as HTMLInputElement).files as FileList | undefined : undefined;
	}

	/**
	 * Returns the widget which the uploader belongs to.
	 * @returns the widget; `undefined` if the uploader has been destroyed.
	 */
	getWidget(): zk.Widget | undefined {
		return this._wgt;
	}

	/**
	 * Destroys the uploader: ends it, removes its form and releases the references.
	 * @param finish - if true, the upload is finish.
	 */
	destroy(finish?: boolean): void {
		this.end(finish);
		if (this._form) {
			jq(this._form.parentNode!).remove();
			jq('#' + this.id + '_ifm').remove();
		}
		this._form = undefined;
		this._upload = this._wgt = undefined;
	}

	/**
	 * Starts the uploader: fires the `onUpload` event of the widget to send the files
	 * to the server, with callbacks reporting the progress to the viewer, and
	 * auto-disables the widget if requested. The files are not sent if their total size
	 * exceeds {@link Upload.maxsize}; the error is then shown and the uploader
	 * destroyed.
	 * @returns `false` if the maximum size is exceeded; `true` otherwise.
	 */
	start(): boolean {
		var wgt = this._wgt!;

		if (this._passSizeCheck()) {
			wgt.fire('onUpload', {file: (this._form![0] as HTMLInputElement).files}, {
				uploadCallback: {
					onprogress: this._onprogress(),
					onload: this._onload()
				}
			});
			//B50-3304877: autodisable and Upload
			zul.wgt.ADBS.autodisable(wgt as zul.LabelImageWidgetWithAutodisable); // FIXME: type of `wgt` should be made more explicit
			return true;
		}
		return false;
	}

	/** @internal */
	_passSizeCheck(): boolean {
		var uploadMaxsize = this._upload!.maxsize as unknown as number,
			maxBytes = uploadMaxsize > 0 ? uploadMaxsize * 1024 : -1;

		if (maxBytes != -1) {
			var files = (this._form![0] as HTMLInputElement).files!,
				sizeBytes = 0;
			for (var i = 0; i < files.length; i++) {
				sizeBytes += files[i].size;
			}
			if (sizeBytes > maxBytes) {
				this._showMaxsizeErrorAndDestroy(sizeBytes, maxBytes);
				return false;
			}
		}
		return true;
	}

	/** @internal */
	_showMaxsizeErrorAndDestroy(sizeBytes: number, maxBytes: number): void {
		var uploader = this;
		zk.load('zk.fmt', function () {
			var kb = ' ' + msgzk.KBYTES,
				mb = ' ' + msgzk.MBYTES,
				sizeKB = Math.round(sizeBytes / 1024),
				maxKB = Math.round(maxBytes / 1024),
				sizeMB = Math.round(sizeKB / 1024),
				maxMB = Math.round(maxKB / 1024),
				formatFileSize = zk.fmt.Text.formatFileSize,
				errorMessage = zk.fmt.Text.format(msgzul.UPLOAD_ERROR_EXCEED_MAXSIZE,
					formatFileSize(sizeBytes), formatFileSize(maxBytes), sizeBytes, maxBytes,
					sizeKB + kb, maxKB + kb, sizeMB + mb, maxMB + mb);
			zul.Upload.error('size-limit-exceeded:' + errorMessage, uploader._wgt!.uuid, uploader._sid);
			uploader.destroy();
		});
	}

	/** @internal */
	_onprogress(): (event) => void {
		var viewer = this.viewer!,
			wgt = this._wgt!;
		return function (event: ProgressEvent) {
			wgt._uploading = true;
			var total = event.total,
				percentage = event.loaded / total * 100;
			viewer.update(percentage, total);
		};
	}

	/** @internal */
	_onload(): (event) => void {
		var uploader = this,
			wgt = this._wgt!;
		return function (this: XMLHttpRequest, _event: ProgressEvent): void {
			if (this.readyState === 4) {
				wgt._uploading = false;
				if (this.status === 200) {
					wgt._uplder!.finish(uploader._sid);
				} else {
					zul.Upload.error('server-out-of-service:' + this.statusText, wgt.uuid, uploader._sid);
				}
			}
		};
	}

	/**
	 * Cancels the uploader, if the upload object still exists.
	 */
	cancel(): void {
		if (this._upload)
			this._upload.cancel(this._sid);
	}

	/**
	 * Updates the status of the file being uploaded.
	 * @param sent - ignored
	 * @param total - the size of the file
	 * @returns `true` if the caller shall keep asking for the status; `false` if the
	 * upload has ended or the status is not available.
	 */
	update(sent: number, total: number): boolean {
		var wgt = this.getWidget();
		if (!wgt || total <= 0) {
			if (this._echo)
				this.end();
			else
				return true; // B50-3309632: server may not even see the file yet, keep asking
		}
		return false;
	}

	/**
	 * Ends the uploader: destroys the viewer, removes it from the queue (starting the
	 * next one), and, if the widget was auto-disabled, restores it and its file input.
	 * @param finish - whether the file is finish.
	 */
	end(finish?: boolean): void {
		this.viewer!.destroy(finish);
		zul.Upload.destroy(this);
		this._echo = true;

		//B50-3304877: autodisable and Upload
		var wgt: zk.Widget | undefined,
			upload: Upload | undefined,
			aded: zul.wgt.ADBS | undefined,
			parent;
		if ((wgt = this._wgt) && (upload = this._upload)
			&& (aded = upload._aded)) {
			wgt._uplder = undefined; // prevent destory during onResponse(sync disabled status by rerender will destory _uplder)
			aded.onResponse();
			upload._aded = undefined;

			//restore uploader
			wgt._uplder!.destroy();
			if ((parent = upload._parent) && !jq(parent).parents('html').length) {
				upload._parent = (wgt as zul.menu.Menuitem)._getUploadRef();
				upload.initContent();
			}
			wgt._uplder = upload;
			wgt._uplder.sync();
			delete wgt._autodisable_self;
		}
	}
}

// default UploadViewer
function _addUM(uplder: Uploader, _flnm: string): void {
	var wgt = uplder.getWidget(),
		flman = zul.UploadViewer.flman;
	if (!wgt)
		return;
	if (!flman || !flman.desktop) {
		if (flman) flman.detach();
		zul.UploadViewer.flman = flman = new zul.UploadManager();
		wgt.getPage()!.appendChild(flman);
	}
	flman.removeFile(uplder);
	flman.addFile(uplder);
}
function _initUM(uplder: Uploader, flnm: string): void {
	if (zul.UploadManager)
		return _addUM(uplder, flnm);

	_loadUM(function () {
		_addUM(uplder, flnm);
	});
}
function _loadUM(callback: () => void, reuse?: boolean): void {
	zk.load('zul.wgt,zul.box', function () {
		if (reuse && zul.UploadManager)
			return callback();
		class UploadManager extends zul.wgt.Popup {
			/** @internal */
			_files: Record<string, zul.wgt.Div>;
			constructor() {
				super();
				this._files = {};
				this.setSclass('z-fileupload-manager');
			}

			override onFloatUp(_ctl: zk.ZWatchController): void {
				if (!this.isVisible())
					return;
				this.setTopmost();
			}

			/**
			 * Returns the file item.
			 * @param id - the ID of the file or the ID of upload widget
			 * @returns the file item
			 */
			getFileItem(id: string): zul.wgt.Div {
				return this._files[id] || zk.Widget.$(id);
			}

			/**
			 * Adds the file item to upload, if it is not added yet.
			 * @param uplder - the uploader of the file
			 * @returns the file item {@link zul.wgt.Div} widget
			 */
			addFile(uplder: zul.Uploader): zul.wgt.Div {
				var id = uplder.id,
					flnm = this.getFileName_(uplder),
					prog = this.getFileItem(id);
				if (!prog) {
					prog = new zul.wgt.Div({
						uuid: id,
						children: [new zul.wgt.Label({
							value: flnm + ':'
						}), new zul.box.Box({
							mold: 'horizontal',
							children: [new zul.wgt.Progressmeter({
								id: id,
								sclass: 'z-fileupload-progress'
							}),
							new zul.wgt.Div({
								sclass: 'z-fileupload-remove z-icon-times',
								listeners: {
									onClick: function () {
										uplder.cancel();
									}
								}
							})]
						}), new zul.wgt.Label({id: id + '_total'}), new zul.wgt.Separator()]
					});
					// Bug 2987059: IE may cause JS error in the appendChild()
					try {
						this.appendChild(prog);
					} catch (e) {
						zk.debugLog((e as Error).message || e as string);
					}
					this._files[id] = prog;
				}
				return prog;
			}

			/** @internal */
			getFileName_(uplder: zul.Uploader): string {
				return uplder.flnm;
			}

			/**
			 * Updates the status of the file item.
			 * @param uplder - the uploader of the file
			 * @param val - how many percentage being uploaded
			 * @param total - the size of the file, as text
			 */
			updateFile(uplder: zul.Uploader, val: number, total: string): void {
				var id = uplder.id,
					prog = this.getFileItem(id);
				if (!prog) return;
				prog.$f<zul.wgt.Progressmeter>(id)!.setValue(val);
				prog.$f<zul.wgt.Label>(id + '_total')!.setValue(total);
			}

			/**
			 * Removes the file item; the manager is closed if no file item remains.
			 * @param uplder - the uploader of the file
			 */
			removeFile(uplder: zul.Uploader): void {
				var id = uplder.id,
					prog = this.getFileItem(id);
				if (prog)
					prog.detach();
				delete this._files[id];
				var close = Object.keys(this._files).length === 0;
				if (close)
					this.close();
			}

			/**
			 * Opens the file manager to show.
			 * @param wgt - the wgt where the file manager is shown
			 * @param position - the position where the file manager is located; defaults
			 * to `after_start`.
			 */
			// @ts-expect-error: signature doesn't match that of super
			override open(wgt?: zk.Widget, position?: string): void {
				super.open(wgt, undefined, position || 'after_start', {
					sendOnOpen: false,
					disableMask: true
				});
			}
		}
		zul.UploadManager = zk.regClass(UploadManager);
		callback();
	});
}

/**
 * The file upload manager that manages the uploading files in a panel (a popup).
 * Users can cancel an uploading file upon the panel. It is created on demand when
 * the first upload is viewed, so this is only a declaration of its members.
 */
@zk.WrapClass('zul.UploadManager')
export declare class UploadManager extends zul.wgt.Popup {
	/** Moves the manager to the top if it is visible. */
	override onFloatUp(_ctl: zk.ZWatchController): void
	/**
	 * Returns the file item.
	 * @param id - the ID of the file or the ID of upload widget
	 * @returns the file item
	 */
	getFileItem(id: string): zul.wgt.Div
	/**
	 * Adds the file item to upload, if it is not added yet.
	 * @param uplder - the uploader of the file
	 * @returns the file item {@link zul.wgt.Div} widget
	 */
	addFile(uplder: zul.Uploader): zul.wgt.Div
	/**
	 * Returns the file name that {@link addFile} shows: {@link Uploader.flnm}; a subclass
	 * can show another name.
	 * @internal
	 */
	getFileName_(uplder: zul.Uploader): string
	/**
	 * Updates the status of the file item.
	 * @param uplder - the uploader of the file
	 * @param val - how many percentage being uploaded
	 * @param total - the size of the file, as text
	 */
	updateFile(uplder: zul.Uploader, val: number, total: string): void
	/**
	 * Removes the file item; the manager is closed if no file item remains.
	 * @param uplder - the uploader of the file
	 */
	removeFile(uplder: zul.Uploader): void
	/**
	 * Opens the file manager to show.
	 * @param wgt - the wgt where the file manager is shown
	 * @param position - the position where the file manager is located; defaults to
	 * `after_start`.
	 */
	// @ts-expect-error: signature doesn't match that of super
	override open(wgt: zk.Widget | undefined, position?: string): void
}

/**
 * The default viewer to see the upload status: it lists the uploading files in an
 * {@link UploadManager}. A custom viewer can subclass it, and is named in the
 * {@link Upload} option.
 */
@zk.WrapClass('zul.UploadViewer')
export class UploadViewer extends zk.Object {
	/** @internal */
	_uplder: Uploader;
	/** The shared file manager that lists the uploading files. */
	static flman: UploadManager;

	/**
	 * Creates the viewer and adds the file to the file manager.
	 * @param uplder - the uploader to show
	 * @param flnm - the name of the file to be uploaded
	 */
	constructor(uplder: zul.Uploader, flnm: string) {
		super();
		this._uplder = uplder;
		_initUM(uplder, flnm);
	}

	/**
	 * Updates the status of the file being uploaded.
	 * @param sent - how many percentage being sent
	 * @param total - the size of the file
	 */
	update(sent: number, total: number): void {
		var flman = zul.UploadViewer.flman;
		if (flman) {
			if (!flman.isOpen())
				flman.open(this._uplder.getWidget());
			const acc = msgzk.FILE_SIZE + Math.round(total / 1024) + msgzk.KBYTES;
			flman.updateFile(this._uplder, sent, acc);
		}
	}

	/**
	 * Destroys the upload viewer: removes the file from the file manager.
	 * @param _finish - whether the upload is finished; it is not used by this
	 * implementation.
	 */
	destroy(_finish?: boolean): void {
		var flman = zul.UploadViewer.flman;
		if (flman)
			flman.removeFile(this._uplder);
	}

	/**
	 * Loads the packages of {@link UploadManager}, defines it if it is not defined yet, and
	 * then calls `callback`, where a subclass of it can be defined.
	 * @internal
	 */
	static _loadManager(callback: () => void): void {
		_loadUM(callback, true);
	}
}