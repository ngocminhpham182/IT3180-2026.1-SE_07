import React, { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { notificationApi } from "../api/services";
import {
  BatchStatusBadge,
  PriorityBadge,
  TypeBadge,
} from "../components/NotificationBits";
import {
  Alert,
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
  Panel,
  StatusBadge,
} from "../components/UI";
import { formatDateTime } from "../utils/format";
import {
  deliveryStatusLabel,
  deliveryStatusTone,
  reasonText,
  targetTypeLabel,
} from "../utils/notifications";
import useResource from "../utils/useResource";

function Deliveries({ batchId, revision }) {
  const [deliveryStatus, setDeliveryStatus] = useState("");
  const [keyword, setKeyword] = useState("");
  const [page, setPage] = useState(1);
  const { data, loading, error, reload } = useResource(
    (signal) =>
      notificationApi.getBatchDeliveries(
        batchId,
        {
          deliveryStatus: deliveryStatus || undefined,
          keyword: keyword.trim(),
          page,
          size: 20,
        },
        { signal },
      ),
    [batchId, deliveryStatus, keyword, page, revision],
    { delay: 250 },
  );
  return (
    <Panel title="Trạng thái gửi tới từng hộ">
      <div className="filter-bar">
        <input
          aria-label="Tìm hộ trong đợt gửi"
          placeholder="Mã hộ hoặc căn hộ"
          value={keyword}
          onChange={(e) => {
            setKeyword(e.target.value);
            setPage(1);
          }}
        />
        <select
          aria-label="Lọc trạng thái gửi"
          value={deliveryStatus}
          onChange={(e) => {
            setDeliveryStatus(e.target.value);
            setPage(1);
          }}
        >
          <option value="">Tất cả trạng thái</option>
          {Object.entries(deliveryStatusLabel).map(([v, l]) => (
            <option key={v} value={v}>
              {l}
            </option>
          ))}
        </select>
      </div>
      {error ? (
        <PageError error={error} retry={reload} />
      ) : loading ? (
        <LoadState />
      ) : !data?.content?.length ? (
        <EmptyState title="Không có hộ phù hợp" />
      ) : (
        <>
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Hộ / căn hộ</th>
                  <th>Trạng thái gửi</th>
                  <th>Lý do</th>
                  <th>Thời điểm gửi</th>
                  <th>Đã đọc</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((d) => (
                  <tr key={d.id}>
                    <td>
                      <Link
                        className="table-link"
                        to={`/ho-gia-dinh/${d.householdId}`}
                      >
                        {d.householdCode} · {d.apartmentNo}
                      </Link>
                    </td>
                    <td>
                      <StatusBadge
                        tone={deliveryStatusTone[d.deliveryStatus] || "muted"}
                      >
                        {deliveryStatusLabel[d.deliveryStatus] ||
                          d.deliveryStatus}
                      </StatusBadge>
                    </td>
                    <td>{d.deliveryStatus === "SENT" ? "—" : reasonText(d)}</td>
                    <td>{formatDateTime(d.sentAt)}</td>
                    <td>{d.isRead ? formatDateTime(d.readAt) : "Chưa đọc"}</td>
                  </tr>
                ))}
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
    </Panel>
  );
}

function Detail({ id }) {
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState("");
  const [actionError, setActionError] = useState(null);
  const [revision, setRevision] = useState(0);
  const {
    data: batch,
    setData,
    loading,
    error,
    reload,
  } = useResource((signal) => notificationApi.getBatch(id, { signal }), [id]);
  async function retry() {
    if (busy) return;
    setBusy(true);
    setNotice("");
    setActionError(null);
    try {
      const updated = await notificationApi.retryBatch(id);
      setData(updated);
      setRevision((x) => x + 1);
      setNotice(
        updated.failedCount > 0
          ? `Đã gửi lại. Còn ${updated.failedCount} hộ gửi lỗi.`
          : "Đã gửi lại thành công cho các hộ gửi lỗi.",
      );
    } catch (e) {
      setActionError(e);
      if (e.code === "NO_TARGET_HOUSEHOLDS") {
        reload();
        setRevision((x) => x + 1);
      }
    } finally {
      setBusy(false);
    }
  }
  if (error) return <PageError error={error} retry={reload} />;
  if (loading || !batch) return <LoadState />;
  return (
    <>
      <div className="back-link">
        <Link to="/thong-bao-da-gui">← Thông báo đã gửi</Link>
      </div>
      <PageHeader
        title={batch.title}
        description={`${formatDateTime(batch.createdAt)} · ${batch.createdByName || "—"}`}
        actions={
          batch.failedCount > 0 && (
            <button className="btn btn-primary" disabled={busy} onClick={retry}>
              {busy ? "Đang gửi lại..." : "Gửi lại các hộ lỗi"}
            </button>
          )
        }
      />
      <div className="period-summary">
        <TypeBadge type={batch.type} />
        <PriorityBadge priority={batch.priority} />
        <BatchStatusBadge status={batch.status} />
        <span>
          {targetTypeLabel[batch.targetType] || batch.targetType}
          {batch.billingPeriodCode && (
            <>
              {" · "}
              <Link
                className="table-link"
                to={`/ky-thu/${batch.billingPeriodId}`}
              >
                {batch.billingPeriodCode}
              </Link>
            </>
          )}
        </span>
      </div>
      <Alert tone="success" onClose={() => setNotice("")}>
        {notice}
      </Alert>
      <Alert onClose={() => setActionError(null)}>{actionError?.message}</Alert>
      <div className="billing-stats stats-4">
        <div>
          <span>Số hộ nhận</span>
          <strong>{batch.totalTargets}</strong>
        </div>
        <div className="stat-green">
          <span>Đã gửi</span>
          <strong>{batch.sentCount}</strong>
          <small className="cell-note">{batch.readCount ?? 0} hộ đã đọc</small>
        </div>
        <div className={batch.failedCount > 0 ? "stat-red" : ""}>
          <span>Gửi lỗi</span>
          <strong>{batch.failedCount}</strong>
        </div>
        <div className={batch.skippedCount > 0 ? "stat-amber" : ""}>
          <span>Bỏ qua</span>
          <strong>{batch.skippedCount}</strong>
          <small className="cell-note">Thiếu thông tin liên hệ</small>
        </div>
      </div>
      <Panel title="Nội dung">
        <p className="campaign-desc">{batch.content}</p>
        {batch.billingPeriodId != null && (
          <p className="info-inline">
            Mỗi hộ nhận nội dung kèm số tiền và hạn nộp riêng của hộ đó.
          </p>
        )}
      </Panel>
      <Deliveries batchId={id} revision={revision} />
    </>
  );
}

export default function NotificationBatchDetailPage() {
  const { id } = useParams();
  return <Detail key={id} id={id} />;
}
