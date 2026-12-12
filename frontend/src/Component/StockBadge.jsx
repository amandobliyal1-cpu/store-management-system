import { stockStatus } from "../utils/format";

// Small coloured label that shows the stock state of a product
// "inv" is the inventory record ({ quantity, reorderLevel }) or undefined
function StockBadge({ inv }) {

    if (!inv) {
        return <span className="badge bg-secondary">No stock record</span>;
    }

    const status = stockStatus(inv.quantity, inv.reorderLevel);

    if (status === "OUT") {
        return <span className="badge bg-danger">Out of stock</span>;
    }

    if (status === "LOW") {
        return <span className="badge bg-warning text-dark">Low · {inv.quantity}</span>;
    }

    return <span className="badge bg-success">In stock · {inv.quantity}</span>;
}

export default StockBadge;
