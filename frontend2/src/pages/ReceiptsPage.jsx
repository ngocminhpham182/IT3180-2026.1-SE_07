import React, { useState } from "react";
import { Link } from "react-router-dom";
import { HandCoins } from "lucide-react";
import { paymentApi } from "../api/services";
import {
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
} from "../components/UI";
import DatePicker from "../components/DatePicker";
import { formatDate, formatDateTime } from "../utils/format";
import { money } from "../utils/supplement";
import { paymentMethodLabel } from "../utils/finance";
import useResource from "../utils/useResource";

/** US-15: Danh sách phiếu thu đã lập (BQT, Kế toán). */
export default function ReceiptsPage() {
  const [filters, setFilters] = useState({
    keyword: "",
    fromDate: "",
    toDate: "",
  });
  const [page, setPage] = useState(1);
  const { data, loading, error, reload } = useResource(
    (signal) =>
      paymentApi.receipts(
        { ...filters, keyword: filters.keyword.trim(), page, size: 20 },
        { signal },
      ),
    [filters, page],
    { delay: 250 },
  );
  const filter = (k, v) => {
    setFilters({ ...filters, [k]: v });
    setPage(1);
  };
  return (
    <>
      <PageHeader
        title="Phiếu thu"
        description="Tra cứu các phiếu thu tiền đã lập, xem chi tiết phân bổ và in lại biên lai."
        actions={
          <Link className="btn btn-primary" to="/thu-tien">
            <HandCoins size={16} /> Thu tiền mặt
          </Link>
        }
      />
      <section className="panel">
        <div className="filter-bar">
          <input
            aria-label="Tìm phiếu thu"
            placeholder="Mã phiếu, mã hộ hoặc căn hộ"
            value={filters.keyword}
            onChange={(e) => filter("keyword", e.target.value)}
          />
          <label className="checkline">
            Từ ngày
            <DatePicker
              name="receipt-from-date"
              aria-label="Từ ngày"
              value={filters.fromDate}
              onChange={(e) => filter("fromDate", e.target.value)}
            />
          </label>
          <label className="checkline">
            Đến ngày
            <DatePicker
              name="receipt-to-date"
              aria-label="Đến ngày"
              value={filters.toDate}
              min={filters.fromDate || undefined}
              onChange={(e) => filter("toDate", e.target.value)}
            />
          </label>
        </div>
        {error ? (
          <PageError error={error} retry={reload} />
        ) : loading ? (
          <LoadState />
        ) : !data?.content?.length ? (
          <EmptyState title="Chưa có phiếu thu phù hợp" />
        ) : (
          <>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Mã phiếu</th>
                    <th>Hộ / căn hộ</th>
                    <th>Ngày nộp</th>
                    <th>Hình thức</th>
                    <th className="num">Tổng tiền</th>
                    <th>Người thu</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((r) => {
                    const id = r.receiptId ?? r.id;
                    const h = r.household || r;
                    return (
                      <tr key={id}>
                        <td>
                          <Link className="table-link" to={`/phieu-thu/${id}`}>
                            {r.receiptCode}
                          </Link>
                          {r.createdAt && (
                            <small className="cell-note">
                              {formatDateTime(r.createdAt)}
                            </small>
                          )}
                        </td>
                        <td>
                          {h.householdCode} · {h.apartmentNo}
                          {h.headFullName && (
                            <small className="cell-note">
                              {h.headFullName}
                            </small>
                          )}
                        </td>
                        <td>{formatDate(r.paymentDate)}</td>
                        <td>
                          {paymentMethodLabel[r.paymentMethod] ||
                            r.paymentMethod}
                        </td>
                        <td className="num">
                          <strong>{money(r.totalAmount)}</strong>
                        </td>
                        <td>
                          {r.collectorName ||
                            r.createdByName ||
                            r.recordedBy?.fullName ||
                            "—"}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
            <Pagination
              page={page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              onChange={setPage}
            />
          </>
        )}
      </section>
    </>
  );
}
