/* FileuploadDlg.ts

	Purpose:

	Description:

	History:
		Wed Aug 24 15:38:57 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
/**
 * The dialog of `Fileupload.get()`, to choose files and upload them. The files are
 * listed by {@link ModalFileViewer}.
 */
@zk.WrapClass('zul.fud.FileuploadDlg')
export class FileuploadDlg extends zul.wnd.Window {
	/**
	 * The maximum number of files that can be uploaded; `undefined`, zero or less means
	 * no limit. It is set by the server.
	 */
	max?: number;

	/**
	 * Returns the ZCSS class; it keeps the one of the window.
	 * @returns the ZCSS class, `z-window` unless specified
	 */
	override getZclass(): string { // keep the window's zclass
		return this._zclass == null ? 'z-window' : this._zclass;
	}

	/**
	 * Cancels the upload in progress.
	 * @param sendToServer - `true` to also send `onClose` to the server and detach the
	 * dialog
	 */
	cancel(sendToServer?: boolean): void {
		var fu = this.$f('fileupload');
		if (fu) {
			fu._uplder!.destroy();
			if (sendToServer) {
				zAu.send(new zk.Event(this, 'onClose'));
				this.detach();
			}
		}
	}

	/**
	 * Cancels the upload in progress, sends `onClose` to the server with the result (to
	 * submit the uploaded files) and detaches the dialog.
	 */
	submit(): void {
		this.cancel();
		zAu.send(new zk.Event(this, 'onClose', true));
		this.detach();
	}
}

/**
 * The viewer of the upload status used by {@link FileuploadDlg}: it shows each file
 * with its progress and a cancel link, in place of the default
 * {@link zul.UploadViewer}.
 */
@zk.WrapClass('zul.fud.ModalFileViewer')
export class ModalFileViewer extends zk.Object {
	/** Whether the total size has been shown. */
	updated?: boolean;
	/** @internal */
	_finish?: boolean;
	/** @internal */
	_uplder: zul.Uploader;
	/** The DOM element of the file item. */
	viewer?: HTMLElement;

	/**
	 * Creates the viewer item for the file and appends it to the `uploaded` list of the
	 * dialog.
	 * @param uplder - the uploader of the file
	 * @param filenm - the file name, with any path removed for display
	 */
	constructor(uplder: zul.Uploader, filenm: string) {
		super();
		this._uplder = uplder;
		filenm = filenm.replace(/\//g, '\\');
		filenm = filenm.substring(filenm.lastIndexOf('\\') + 1, filenm.length);

		var id = uplder.id,
			wgt = uplder.getWidget()!,
			uploaded = wgt.$f('uploaded')!,
			max = wgt.$o<zul.fud.FileuploadDlg>()!.max ?? 0, //max is stored in FileuploadDlg (i.e., $o())
			uri = zk.ajaxURI('/web/zk/img/progress2.gif', {resource: true}),
			html = '<div id="' + /*safe*/ id + '" class="z-fileupload-file">'
			+ '<img class="z-fileupload-icon" src="' + /*safe*/ uri + '"/>'
			+ '<div id="' + /*safe*/ id + '-cnt"><a id="' + /*safe*/ id + '-cancel" class="z-fileupload-cancel">'
			+ /*safe*/ msgzul.UPLOAD_CANCEL + ' </a>&nbsp;&nbsp;&nbsp;' + zUtl.encodeXML(filenm)
			+ '</div><div class="z-fileupload-size">'
			+ /*safe*/ msgzk.FILE_SIZE + '&nbsp;&nbsp;<span id="' + /*safe*/ id + '-sent">0</span> of '
			+ '<span id="' + /*safe*/ id + '-total">0</span></div></div>';

		uploaded.setVisible(true);
		jq(uploaded).append(/*safe*/ html);

		if (max > 0 && max <= uploaded.$n_().childNodes.length)
			uploaded.$f('fileupload')!.setVisible(false); // B50-ZK-340: need to skip rerender

		this.viewer = jq('#' + id)[0];
		jq('#' + id + '-cancel').click(() => {
			wgt.$f<zul.fud.Submit>('submit')!.revert();
			if (!this._finish) uplder.cancel();
			else {
				var $n = jq('#' + id),
					index = $n.parent().children().index($n[0]);
				zAu.send(new zk.Event(wgt.$o(), 'onRemove', index));
				jq(this.viewer).remove();
			}

			if (max > 0 && max > uploaded.$n_().childNodes.length)
				uploaded.$f('fileupload')!.setVisible(true); // B50-ZK-340: need to skip rerender
		});
	}

	/**
	 * Updates the progress of the file item.
	 * @param sent - how many percentage being sent
	 * @param total - the size of the file in bytes
	 */
	update(sent: number, total: number): void {
		jq('#' + this._uplder.id + '-sent').text(Math.round((total / 1024) * sent / 100) + msgzk.KBYTES);
		if (!this.updated) {
			this.updated = true;
			jq('#' + this._uplder.id + '-total').text(Math.round(total / 1024) + msgzk.KBYTES);
		}
	}

	/**
	 * Ends the file item: removes it if the upload is cancelled, or marks it as finished.
	 * @param finish - whether the upload has finished
	 */
	destroy(finish: boolean): void {
		if (this._finish) return;
		this._finish = finish;
		if (!finish) jq(this.viewer).remove();
		else {
			jq('#' + this._uplder.id + '-sent').parent().remove();
			(jq('#' + this._uplder.id)[0].firstChild as HTMLImageElement).src = zk.ajaxURI('/web/zk/img/attachment.gif', {resource: true});
		}
	}
}