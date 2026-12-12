import { formatDate, formatMoney } from "../utils/format";

// Shows a sale exactly as the backend returned it (no recalculation here)
function Receipt({ sale }) {

    return (
        <div>

            <div className="print-area card border-0 shadow-sm mx-auto" style={{ maxWidth: "480px" }}>
                <div className="card-body">

                    <div className="text-center mb-3">
                        <h5 className="fw-bold mb-0">
                            Store <span className="text-primary">Management</span>
                        </h5>
                        <small className="text-secondary">Tax invoice / receipt</small>
                    </div>

                    <hr />

                    <div className="d-flex justify-content-between">
                        <span>Invoice</span>
                        <strong>{sale.invoiceNumber}</strong>
                    </div>
                    <div className="d-flex justify-content-between">
                        <span>Date</span>
                        <span>{formatDate(sale.saleDate)}</span>
                    </div>
                    <div className="d-flex justify-content-between">
                        <span>Payment</span>
                        <span>{sale.paymentMethod ?? "CASH"}</span>
                    </div>
                    <div className="d-flex justify-content-between">
                        <span>Customer</span>
                        <span>{sale.customerName ?? "Walk-in"}</span>
                    </div>
                    {sale.employeeName && (
                        <div className="d-flex justify-content-between">
                            <span>Served by</span>
                            <span>{sale.employeeName}</span>
                        </div>
                    )}

                    <hr />

                    <table className="table table-sm mb-0">
                        <thead>
                            <tr>
                                <th>Item</th>
                                <th className="text-end">Qty</th>
                                <th className="text-end">Price</th>
                                <th className="text-end">Amount</th>
                            </tr>
                        </thead>
                        <tbody>
                            {sale.items.map((item) => (
                                <tr key={item.id}>
                                    <td>
                                        {item.productName}
                                        <br />
                                        <small className="text-secondary">
                                            GST {item.gstRate}% · {formatMoney(item.taxAmount)}
                                        </small>
                                    </td>
                                    <td className="text-end">{item.quantity}</td>
                                    <td className="text-end">{formatMoney(item.unitPrice)}</td>
                                    <td className="text-end">{formatMoney(item.subtotal)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>

                    <hr />

                    <div className="d-flex justify-content-between">
                        <span>Subtotal</span>
                        <span>{formatMoney(sale.subtotal)}</span>
                    </div>
                    <div className="d-flex justify-content-between">
                        <span>GST</span>
                        <span>{formatMoney(sale.taxAmount)}</span>
                    </div>
                    <div className="d-flex justify-content-between fs-5 fw-bold">
                        <span>Total</span>
                        <span className="text-primary">{formatMoney(sale.totalAmount)}</span>
                    </div>

                    <p className="text-center text-secondary mt-3 mb-0">
                        Thank you for shopping with us.
                    </p>

                </div>
            </div>

            <div className="text-center mt-3">
                <button className="btn btn-outline-secondary" onClick={() => window.print()}>
                    Print receipt
                </button>
            </div>

        </div>
    );
}

export default Receipt;
