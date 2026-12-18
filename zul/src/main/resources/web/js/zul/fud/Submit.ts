/* Submit.ts

	Purpose:

	Description:

	History:
		Wed Aug 24 16:18:18 TST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

*/
/**
 * The submit button of the file upload dialog ({@link FileuploadDlg}); it waits for the
 * running uploads to finish before submitting the dialog.
 */
@zk.WrapClass('zul.fud.Submit')
export class Submit extends zul.wgt.Button {
	override nextSibling!: zk.Widget & { setDisabled(disabled: boolean) };
	/** @internal */
	_tmp?: number;

	/**
	 * Returns the ZCSS class; it keeps the one of the button.
	 * @returns the ZCSS class, `z-button` unless specified
	 */
	override getZclass(): string { // keep the button's zclass
		return this._zclass == null ? 'z-button' : this._zclass;
	}

	/**
	 * Submits the dialog once `zul.Upload.isFinish` reports the dialog's fileupload as
	 * finished; until then, it
	 * checks every 800 milliseconds and disables this button and the next sibling (the
	 * cancel button).
	 */
	submit(): void {
		const f = this.$f('fileupload')!,
			t = (): boolean => {
				if (zul.Upload.isFinish(f)) {
					this.$o<zul.fud.FileuploadDlg>()!.submit();
					clearInterval(this._tmp);
					this._tmp = undefined;
					return true;
				}
				return false;
			};
		if (t()) return;
		this._tmp = setInterval(t, 800);
		this.setDisabled(true);
		this.nextSibling.setDisabled(true);
	}

	/** Stops waiting and enables this button and the next sibling again. */
	revert(): void {
		clearInterval(this._tmp);
		this._tmp = undefined;
		this.setDisabled(false);
		this.nextSibling.setDisabled(false);
	}
}