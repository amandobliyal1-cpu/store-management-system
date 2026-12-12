
import { useEffect, useState } from "react";
import { getSales } from "../services/api";
import { formatDate, formatMoney } from "../utils/format";
import DataTable from "../Component/DataTable";
import Modal from "../Component/Modal";
import Receipt from "../Component/Receipt";

function Sales() {

    const [sales, setSales] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [fromDate, setFromDate] = useState("");
    const [toDate, setToDate] = useState("");
    const [selectedSale, setSelectedSale] = useState(null);

    useEffect(() => {
        getSales()
            .then((data) => setSales([...data].sort((a, b) => b.id - a.id)))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, []);

    // Apply date filter
    const filteredSales = sales.filter((sale) => {
        const day = sale.saleDate.slice(0, 10);

        if (fromDate && day < fromDate) return false;
        if (toDate && day > toDate) return false;

        return true;
    });

    const totalValue = filteredSales.reduce(
        (sum, sale) => sum + sale.totalAmount,
        0
    );

    const columns = [
        {
            header: "Invoice ID",
            text: (s) => s.invoiceNumber,
            render: (s) => <strong>{s.invoiceNumber}</strong>
        },
        {
            header: "Sale #",
            text: (s) => s.id,
            render: (s) => `#${s.id}`
        },
        {
            header: "Date",
            text: (s) => formatDate(s.saleDate)
        },
        {
            header: "Customer",
            text: (s) => `${s.customerName ?? ""} ${s.customerPhone ?? ""}`,
            render: (s) => s.customerName ?? "Walk-in"
        },
        {
            header: "Items",
            text: (s) => s.items.length,
            right: true
        },
        {
            header: "Payment",
            text: (s) => s.paymentMethod ?? "CASH"
        },
        {
            header: "Total",
            text: (s) => s.totalAmount,
            right: true,
            render: (s) => (
                <span className="text-primary">
                    {formatMoney(s.totalAmount)}
                </span>
            )
        }
    ];

    return (
        <>
            <h2 className="fw-bold mb-4">Sales</h2>

            <div className="row mb-4">

                <div className="col-6 col-md-3">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <p className="text-secondary mb-1">Sales</p>
                            <h4 className="fw-bold">{filteredSales.length}</h4>
                        </div>
                    </div>
                </div>

                <div className="col-6 col-md-3">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <p className="text-secondary mb-1">Total value</p>
                            <h4 className="fw-bold text-primary">
                                {formatMoney(totalValue)}
                            </h4>
                        </div>
                    </div>
                </div>

            </div>

            <DataTable
                rows={filteredSales}
                columns={columns}
                rowKey={(s) => s.id}
                loading={loading}
                error={error}
                searchPlaceholder="Search invoice ID, sale #, customer or phone..."
                emptyText="No sales found."
                onRowClick={setSelectedSale}
                toolbar={
                    <div className="d-flex gap-2 align-items-end">
                        <div>
                            <label className="form-label mb-0 small">From</label>
                            <input
                                type="date"
                                className="form-control"
                                value={fromDate}
                                onChange={(e) => setFromDate(e.target.value)}
                            />
                        </div>

                        <div>
                            <label className="form-label mb-0 small">To</label>
                            <input
                                type="date"
                                className="form-control"
                                value={toDate}
                                onChange={(e) => setToDate(e.target.value)}
                            />
                        </div>

                        {(fromDate || toDate) && (
                            <button
                                className="btn btn-outline-secondary"
                                onClick={() => {
                                    setFromDate("");
                                    setToDate("");
                                }}
                            >
                                Clear
                            </button>
                        )}
                    </div>
                }
            />

            <Modal
                open={!!selectedSale}
                onClose={() => setSelectedSale(null)}
                title={`Invoice ${selectedSale?.invoiceNumber ?? ""}`}
            >
                {selectedSale && <Receipt sale={selectedSale} />}
            </Modal>
        </>
    );
}

export default Sales;
