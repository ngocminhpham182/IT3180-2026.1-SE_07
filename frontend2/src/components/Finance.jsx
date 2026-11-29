import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { HandCoins } from "lucide-react";
import { debtApi } from "../api/services";
import { EmptyState, LoadState, PageError, StatusBadge } from "./UI";
import { formatDate } from "../utils/format";
import { money } from "../utils/supplement";
import {
  campaignAcceptsDonations,
  campaignStatusLabel,
  debtFilterOptions,
  formatPercent,
  outstandingOf,
  paymentStatusLabel,
  paymentStatusTone,
} from "../utils/finance";

export function PaymentStatus({ status, overdue }) {
  return (
    <>
      <StatusBadge tone={paymentStatusTone[status] || "muted"}>
        {paymentStatusLabel[status] || status || "—"}
      </StatusBadge>
      {overdue && status !== "PAID" && (
        <StatusBadge tone="red">Quá hạn</StatusBadge>
      )}
    </>
  );
}

export function CampaignStatus({ campaign }) {
  if (campaign.status === "OPEN" && !campaignAcceptsDonations(campaign))
    return <StatusBadge tone="slate">Đã hết hạn</StatusBadge>;
  return (
    <StatusBadge tone={campaign.status === "OPEN" ? "green" : "slate"}>
      {campaignStatusLabel[campaign.status] || campaign.status}
    </StatusBadge>
  );
}

export function ProgressBar({ value = 0, label }) {
  const v = Math.max(0, Math.min(100, Number(value) || 0));
  return (
    <div className="progress-wrap">
      <div
        className="progress"
        role="progressbar"
        aria-label={label || "Tỷ lệ hoàn thành"}
        aria-valuemin={0}
        aria-valuemax={100}
        aria-valuenow={v}
      >
        <div
          className={`progress-bar ${v >= 100 ? "progress-done" : ""}`}
          style={{ width: `${v}%` }}
        />
      </div>
      <span className="progress-text">{formatPercent(v)}</span>
    </div>
  );
}

/** Lưới thẻ số liệu, dùng lại style `.billing-stats` của trang Kỳ thu. */
export function StatGrid({ items, columns = 3 }) {
  return (
    <div className={`billing-stats stats-${columns}`}>
      {items.map(({ label, value, note, tone }) => (
        <div key={label} className={tone ? `stat-${tone}` : undefined}>
          <span>{label}</span>
          <strong>{value}</strong>
          {note && <small className="cell-note">{note}</small>}
        </div>
      ))}
    </div>
  );
}

/**
 * Chi tiết công nợ của một hộ (US-16 – GET /households/{id}/debt-details).
 * Dùng ở trang chi tiết hộ và cửa sổ theo dõi công nợ theo kỳ.
 */
export function HouseholdDebtPanel({
  householdId,
  billingPeriodId,
  canCollect = false,
  householdActive = true,
  showFilter = true,
}) {
  const [status, setStatus] = useState("ALL");
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [retry, setRetry] = useState(0);
  useEffect(() => {
    const ctrl = new AbortController();
    setLoading(true);
    setError(null);
    debtApi
      .householdDetails(
        householdId,
        {
          billingPeriodId,
          status: status === "ALL" ? undefined : status,
        },
        { signal: ctrl.signal },
      )
      .then((v) => {
        if (!ctrl.signal.aborted) setData(v);
      })
      .catch((e) => {
        if (!ctrl.signal.aborted) setError(e);
      })
      .finally(() => {
        if (!ctrl.signal.aborted) setLoading(false);
      });
    return () => ctrl.abort();
  }, [householdId, billingPeriodId, status, retry]);
  const items = data?.items || [];
  const owing = items.some((i) => outstandingOf(i) > 0);
  return (
    <div className="debt-panel">
      <div className="filter-bar">
        {showFilter && (
          <select
            aria-label="Lọc trạng thái khoản thu của hộ"
            value={status}
            onChange={(e) => setStatus(e.target.value)}
          >
            {debtFilterOptions.map(([v, l]) => (
              <option key={v} value={v}>
                {l}
              </option>
            ))}
          </select>
        )}
        {data && (
          <span className="debt-total">
            Tổng còn nợ:{" "}
            <strong className={data.totalOutstanding > 0 ? "danger-text" : ""}>
              {money(data.totalOutstanding)}
            </strong>
          </span>
        )}
        {canCollect && householdActive && owing && (
          <Link
            className="btn btn-primary btn-small push-right"
            to={`/thu-tien?householdId=${householdId}`}
          >
            <HandCoins size={16} /> Thu tiền mặt
          </Link>
        )}
      </div>
      {error ? (
        <PageError error={error} retry={() => setRetry((x) => x + 1)} />
      ) : loading ? (
        <LoadState />
      ) : !items.length ? (
        <EmptyState
          title="Không có khoản phải thu"
          description="Hộ chưa phát sinh khoản bắt buộc phù hợp bộ lọc. Khoản tự nguyện không được tính vào công nợ."
        />
      ) : (
        <div className="table-scroll">
          <table>
            <thead>
              <tr>
                <th>Kỳ thu</th>
                <th>Khoản thu</th>
                <th className="num">Phải thu</th>
                <th className="num">Đã nộp</th>
                <th className="num">Còn nợ</th>
                <th>Hạn nộp</th>
                <th>Trạng thái</th>
              </tr>
            </thead>
            <tbody>
              {items.map((i) => (
                <tr key={i.receivableId}>
                  <td>
                    {i.billingPeriodName}
                    <small className="cell-note">{i.billingPeriodCode}</small>
                  </td>
                  <td>{i.feeCategoryName || i.feeName}</td>
                  <td className="num">{money(i.amountDue)}</td>
                  <td className="num">{money(i.paidAmount)}</td>
                  <td className="num">
                    <strong>{money(outstandingOf(i))}</strong>
                  </td>
                  <td>{formatDate(i.dueDate)}</td>
                  <td>
                    <PaymentStatus status={i.status} overdue={i.isOverdue} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
