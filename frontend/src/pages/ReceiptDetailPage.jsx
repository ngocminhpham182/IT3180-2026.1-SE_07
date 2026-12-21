import React from "react";
import { Link, useLocation, useParams } from "react-router-dom";
import { HandCoins, Printer } from "lucide-react";
import { paymentApi } from "../api/services";
import { PaymentStatus } from "../components/Finance";
import {
  Alert,
  LoadState,
  PageError,
  PageHeader,
  Panel,
} from "../components/UI";
import { formatDate, formatDateTime } from "../utils/format";
import { money } from "../utils/supplement";
import { paymentMethodLabel } from "../utils/finance";
import useResource from "../utils/useResource";

/** US-15: Chi tiết phiếu thu – hỗ trợ in biên lai. */
export default function ReceiptDetailPage() {
  const { id } = useParams();
  const location = useLocation();
  // Kết quả vừa ghi nhận (trạng thái mới của từng khoản) do trang Thu tiền chuyển sang.
  const created =
    String(location.state?.created?.receiptId) === String(id)
      ? location.state.created
      : null;
  const {
    data: r,
    loading,
    error,
    reload,
  } = useResource((signal) => paymentApi.receipt(id, { signal }), [id]);
  if (error)
    return (
      <>
        <div className="back-link no-print">
          <Link to="/phieu-thu">← Danh sách phiếu thu</Link>
        </div>
        <PageError
          error={
            error.code === "NOT_FOUND"
              ? { message: "Phiếu thu không tồn tại." }
              : error
          }
          retry={error.code === "NOT_FOUND" ? undefined : reload}
        />
      </>
    );
  if (loading || !r) return <LoadState />;
  const h = r.household || {};
  return (
    <>
      <div className="back-link no-print">
        <Link to="/phieu-thu">← Danh sách phiếu thu</Link>
      </div>
      <div className="no-print">
        <PageHeader
          title={`Phiếu thu ${r.receiptCode}`}
          description={`Lập lúc ${formatDateTime(r.createdAt)} bởi ${r.createdByName || "—"}`}
          actions={
            <>
              <Link
                className="btn btn-secondary"
                to={h.id ? `/thu-tien?householdId=${h.id}` : "/thu-tien"}
              >
                <HandCoins size={16} /> Thu tiếp cho hộ
              </Link>
              <button
                className="btn btn-primary"
                onClick={() => window.print()}
              >
                <Printer size={16} /> In biên lai
              </button>
            </>
          }
        />
        {created && (
          <Alert tone="success">
            Đã ghi nhận thu {money(created.totalAmount)} cho hộ{" "}
            {created.householdCode}. Công nợ của hộ đã được cập nhật.
          </Alert>
        )}
      </div>
      <section className="panel receipt">
        <header className="receipt-head">
          <div>
            <strong>BLUEMOON</strong>
            <span>Ban quản trị chung cư</span>
          </div>
          <div className="receipt-title">
            <h2>PHIẾU THU</h2>
            <span>Số: {r.receiptCode}</span>
          </div>
        </header>
        <dl className="receipt-info">
          <div>
            <dt>Hộ nộp tiền</dt>
            <dd>
              {h.householdCode} · Căn {h.apartmentNo}
            </dd>
          </div>
          <div>
            <dt>Chủ hộ</dt>
            <dd>{h.headFullName || "—"}</dd>
          </div>
          <div>
            <dt>Ngày nộp</dt>
            <dd>{formatDate(r.paymentDate)}</dd>
          </div>
          <div>
            <dt>Hình thức</dt>
            <dd>{paymentMethodLabel[r.paymentMethod] || r.paymentMethod}</dd>
          </div>
          {r.note && (
            <div className="receipt-wide">
              <dt>Ghi chú</dt>
              <dd>{r.note}</dd>
            </div>
          )}
        </dl>
        <div className="table-scroll">
          <table>
            <thead>
              <tr>
                <th>#</th>
                <th>Khoản thu</th>
                <th>Kỳ thu</th>
                <th className="num">Số tiền</th>
              </tr>
            </thead>
            <tbody>
              {(r.details || []).map((d, idx) => (
                <tr key={d.receivableId ?? idx}>
                  <td>{idx + 1}</td>
                  <td>{d.feeName}</td>
                  <td>{d.billingPeriodName || "—"}</td>
                  <td className="num">{money(d.amountPaid)}</td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <td colSpan={3}>
                  <strong>Tổng cộng</strong>
                </td>
                <td className="num">
                  <strong>{money(r.totalAmount)}</strong>
                </td>
              </tr>
            </tfoot>
          </table>
        </div>
        <div className="receipt-sign">
          <div>
            <strong>Người nộp tiền</strong>
            <span>(Ký, ghi rõ họ tên)</span>
          </div>
          <div>
            <strong>Người thu tiền</strong>
            <span>{r.createdByName}</span>
          </div>
        </div>
      </section>
      {created?.items?.length > 0 && (
        <div className="no-print">
          <Panel title="Công nợ sau khi thu">
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Khoản thu</th>
                    <th className="num">Phải thu</th>
                    <th className="num">Đã nộp</th>
                    <th className="num">Còn nợ</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {created.items.map((i) => (
                    <tr key={i.receivableId}>
                      <td>{i.feeName}</td>
                      <td className="num">{money(i.amountDue)}</td>
                      <td className="num">{money(i.paidAmount)}</td>
                      <td className="num">{money(i.outstandingAmount)}</td>
                      <td>
                        <PaymentStatus status={i.status} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Panel>
        </div>
      )}
    </>
  );
}
