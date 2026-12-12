// A simple popup built with bootstrap classes.
// open     -> show or hide it
// onClose  -> called when the user clicks X or outside
// footer   -> buttons shown at the bottom (optional)
function Modal({ open, onClose, title, children, footer, large }) {

    if (!open) return null;

    return (
        <>
            <div className="modal-backdrop-custom" onClick={onClose}></div>

            <div className="modal d-block" tabIndex="-1">
                <div className={`modal-dialog modal-dialog-scrollable ${large ? "modal-lg" : ""}`}>
                    <div className="modal-content border-0 shadow">

                        <div className="modal-header">
                            <h5 className="modal-title fw-bold">{title}</h5>
                            <button type="button" className="btn-close" onClick={onClose}></button>
                        </div>

                        <div className="modal-body">{children}</div>

                        {footer && <div className="modal-footer">{footer}</div>}

                    </div>
                </div>
            </div>
        </>
    );
}

export default Modal;
