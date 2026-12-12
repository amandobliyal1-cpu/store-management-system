import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getDashboard, getBestSelling, getLowStock, getSales } from "../services/api";
import { formatMoney, stockStatus } from "../utils/format";

function Dashboard() {

    const [summary, setSummary] = useState(null);
    const [bestSelling, setBestSelling] = useState([]);
    const [lowStock, setLowStock] = useState([]);
    const [recentSales, setRecentSales] = useState([]);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        loadDashboard();
    }, []);

    // load everything the dashboard needs at the same time
    const loadDashboard = async () => {
        try {
            const [summaryData, bestData, lowData, salesData] = await Promise.all([
                getDashboard(),
                getBestSelling(),
                getLowStock(),
                getSales(),
            ]);

            setSummary(summaryData);
            setBestSelling(bestData.slice(0, 5));
            setLowStock(lowData.slice(0, 8));

            // newest sales first, show only 6
            const newestFirst = [...salesData].sort((a, b) => b.id - a.id);
            setRecentSales(newestFirst.slice(0, 6));
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    if (loading) {
        return <h4 className="text-center mt-5">Loading dashboard...</h4>;
    }

    if (error) {
        return <div className="alert alert-danger">{error}</div>;
    }

    // the 5 number boxes at the top
    const stats = [
        { label: "Total Sales", value: summary.totalSales, note: `${summary.todaySales} today` },
        { label: "Total Revenue", value: formatMoney(summary.totalRevenue), note: `${formatMoney(summary.todayRevenue)} today` },
        { label: "Products", value: summary.totalProducts },
        { label: "Customers", value: summary.totalCustomers },
        { label: "Low Stock", value: summary.lowStockProducts, danger: summary.lowStockProducts > 0 },
    ];

    return (
        <>
            <h2 className="fw-bold mb-4">Dashboard</h2>

            {/* Numbers */}
            <div className="row mb-2">
                {stats.map((stat) => (
                    <div className="col-6 col-lg mb-4" key={stat.label}>
                        <div className="card border-0 shadow-sm h-100">
                            <div className="card-body">
                                <p className="text-secondary mb-1">{stat.label}</p>
                                <h4 className={`fw-bold ${stat.danger ? "text-danger" : ""}`}>
                                    {stat.value}
                                </h4>
                                {stat.note && <small className="text-secondary">{stat.note}</small>}
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            <div className="row">

                {/* Low stock */}
                <div className="col-lg-6 mb-4">
                    <div className="card border-0 shadow-sm h-100">
                        <div className="card-body">
                            <div className="d-flex justify-content-between">
                                <h5 className="fw-bold">Low stock alerts</h5>
                                <Link to="/inventory" className="text-primary">Inventory</Link>
                            </div>

                            {lowStock.length === 0 ? (
                                <p className="text-secondary mt-3">All products are above their reorder level.</p>
                            ) : (
                                <ul className="list-group list-group-flush">
                                    {lowStock.map((item) => (
                                        <li className="list-group-item d-flex justify-content-between" key={item.id}>
                                            <span>{item.productName}</span>
                                            {stockStatus(item.quantity, item.reorderLevel) === "OUT" ? (
                                                <span className="badge bg-danger">Out of stock</span>
                                            ) : (
                                                <span className="badge bg-warning text-dark">{item.quantity} left</span>
                                            )}
                                        </li>
                                    ))}
                                </ul>
                            )}
                        </div>
                    </div>
                </div>

                {/* Recent sales */}
                <div className="col-lg-6 mb-4">
                    <div className="card border-0 shadow-sm h-100">
                        <div className="card-body">
                            <div className="d-flex justify-content-between">
                                <h5 className="fw-bold">Recent sales</h5>
                                <Link to="/sales" className="text-primary">All sales</Link>
                            </div>

                            {recentSales.length === 0 ? (
                                <p className="text-secondary mt-3">No sales yet.</p>
                            ) : (
                                <ul className="list-group list-group-flush">
                                    {recentSales.map((sale) => (
                                        <li className="list-group-item d-flex justify-content-between" key={sale.id}>
                                            <span>Sale #{sale.id} · {sale.customerName ?? "—"}</span>
                                            <strong>{formatMoney(sale.totalAmount)}</strong>
                                        </li>
                                    ))}
                                </ul>
                            )}
                        </div>
                    </div>
                </div>

                {/* Best sellers */}
                <div className="col-12 mb-4">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <h5 className="fw-bold">Best-selling products</h5>

                            {bestSelling.length === 0 ? (
                                <p className="text-secondary mt-3">No sales data yet.</p>
                            ) : (
                                <table className="table mb-0">
                                    <thead>
                                        <tr>
                                            <th>Product</th>
                                            <th className="text-end">Sales amount</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {bestSelling.map((item) => (
                                            <tr key={item.productName}>
                                                <td>{item.productName}</td>
                                                <td className="text-end text-primary">{formatMoney(item.totalSalesAmount)}</td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            )}
                        </div>
                    </div>
                </div>

            </div>
        </>
    );
}

export default Dashboard;
