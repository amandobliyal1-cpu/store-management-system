import { useState } from "react";

// A simple table with a search box and Previous / Next buttons.
//
// rows        -> the full list
// columns     -> [{ header, render: (row) => ..., text: (row) => "searchable text", right: true }]
// rowKey      -> function that gives a unique key for a row
// onRowClick  -> optional, called with the row
// toolbar     -> optional extra stuff next to the search box
function DataTable({ rows, columns, rowKey, loading, error, searchPlaceholder, emptyText, onRowClick, toolbar, pageSize = 10 }) {

    const [search, setSearch] = useState("");
    const [page, setPage] = useState(1);

    // 1. filter by the search text (looks at every column that has a "text" function)
    const needle = search.trim().toLowerCase();

    const filtered = (rows || []).filter((row) => {
        if (!needle) return true;
        return columns.some(
            (col) => col.text && String(col.text(row) ?? "").toLowerCase().includes(needle)
        );
    });

    // 2. cut the list into pages
    const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
    const currentPage = Math.min(page, totalPages);
    const pageRows = filtered.slice((currentPage - 1) * pageSize, currentPage * pageSize);

    return (
        <div className="card border-0 shadow-sm">

            <div className="card-body">

                {/* Search + extra controls */}
                <div className="d-flex flex-wrap gap-2 justify-content-between align-items-end mb-3">
                    <input
                        type="search"
                        className="form-control w-auto"
                        style={{ minWidth: "340px" }}
                        placeholder={searchPlaceholder || "Search..."}
                        value={search}
                        onChange={(e) => {
                            setSearch(e.target.value);
                            setPage(1);
                        }}
                    />
                    {toolbar}
                </div>

                {loading && <p className="text-center my-4">Loading...</p>}

                {error && <div className="alert alert-danger">{error}</div>}

                {!loading && !error && filtered.length === 0 && (
                    <p className="text-center text-secondary my-4">
                        {needle ? "No matching results." : emptyText || "Nothing here yet."}
                    </p>
                )}

                {!loading && !error && filtered.length > 0 && (
                    <>
                        <div className="table-responsive">
                            <table className="table table-hover align-middle mb-0">
                                <thead className="table-light">
                                    <tr>
                                        {columns.map((col) => (
                                            <th key={col.header} className={col.right ? "text-end" : ""}>
                                                {col.header}
                                            </th>
                                        ))}
                                    </tr>
                                </thead>
                                <tbody>
                                    {pageRows.map((row) => (
                                        <tr
                                            key={rowKey(row)}
                                            className={onRowClick ? "clickable" : ""}
                                            onClick={onRowClick ? () => onRowClick(row) : undefined}
                                        >
                                            {columns.map((col) => (
                                                <td key={col.header} className={col.right ? "text-end" : ""}>
                                                    {col.render ? col.render(row) : col.text(row)}
                                                </td>
                                            ))}
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                        {/* Pagination */}
                        <div className="d-flex justify-content-between align-items-center mt-3">
                            <small className="text-secondary">
                                {filtered.length} records · page {currentPage} of {totalPages}
                            </small>
                            <div className="d-flex gap-2">
                                <button
                                    className="btn btn-outline-secondary btn-sm"
                                    disabled={currentPage <= 1}
                                    onClick={() => setPage(currentPage - 1)}
                                >
                                    Previous
                                </button>
                                <button
                                    className="btn btn-outline-secondary btn-sm"
                                    disabled={currentPage >= totalPages}
                                    onClick={() => setPage(currentPage + 1)}
                                >
                                    Next
                                </button>
                            </div>
                        </div>
                    </>
                )}

            </div>
        </div>
    );
}

export default DataTable;
