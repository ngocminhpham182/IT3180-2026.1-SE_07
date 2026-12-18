import React, { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { notificationApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import { canBroadcast } from "../auth/permissions";
import BroadcastForm from "../components/BroadcastForm";
import {
  BatchResult,
  BatchStatusBadge,
  TypeBadge,
} from "../components/NotificationBits";
import {
  Alert,
  EmptyState,
  HelpText,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
  Panel,
} from "../components/UI";
import { formatDateTime } from "../utils/format";
import {
  batchStatusLabel,
  notificationTypeLabel,
  targetTypeLabel,
} from "../utils/notifications";
import useResource from "../utils/useResource";

/** US-24/25/26: lịch sử các đợt thông báo; BQT soạn thông báo chung (US-26). */
export default function NotificationsPage() {
  const { user } = useAuth();
  const mayBroadcast = canBroadcast(user?.roles);
  const [params, setParams] = useSearchParams();
  const periodId = /^\d+$/.test(params.get("ky") || "")
    ? params.get("ky")
    : undefined;
  const [type, setType] = useState("");
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(1);
  const [composing, setComposing] = useState(false);
  const [sent, setSent] = useState(null);
  const { data, loading, error, reload } = useResource(
    (signal) =>
      notificationApi.listBatches(
        {
          type: type || undefined,
          status: status || undefined,
          billingPeriodId: periodId,
          page,
          size: 20,
        },
        { signal },
      ),
    [type, status, periodId, page],
  );
  return (
    <>
      <PageHeader
        title="Thông báo đã gửi"
        description="Lịch sử các đợt thông báo thu phí, nhắc nợ và thông báo chung của tòa nhà."
        actions={
          mayBroadcast && (
            <button
              className="btn btn-primary"
              onClick={() => setComposing(true)}
            >
              Soạn thông báo
            </button>
          )
        }
      />
      {sent && (
        <Panel
          title="Đã gửi thông báo"
          extra={
            <button
              className="btn btn-ghost btn-small"
              onClick={() => setSent(null)}
            >
              Ẩn
            </button>
          }
        >
          <p>
            <strong>{sent.title}</strong>
          </p>
          <BatchResult value={sent} />
        </Panel>
      )}
      <Panel title="Các đợt gửi">
        <div className="filter-bar">
          <select
            aria-label="Lọc loại thông báo"
            value={type}
            onChange={(e) => {
              setType(e.target.value);
              setPage(1);
            }}
          >
            <option value="">Tất cả loại</option>
            {Object.entries(notificationTypeLabel).map(([v, l]) => (
              <option key={v} value={v}>
                {l}
              </option>
            ))}
          </select>
          <select
            aria-label="Lọc trạng thái đợt gửi"
            value={status}
            onChange={(e) => {
              setStatus(e.target.value);
              setPage(1);
            }}
          >
            <option value="">Tất cả trạng thái</option>
            {Object.entries(batchStatusLabel).map(([v, l]) => (
              <option key={v} value={v}>
                {l}
              </option>
            ))}
          </select>
          {periodId && (
            <button
              className="btn btn-secondary btn-small"
              onClick={() => {
                setParams({});
                setPage(1);
              }}
            >
              Bỏ lọc kỳ thu
            </button>
          )}
        </div>
        {error ? (
          <PageError error={error} retry={reload} />
        ) : loading ? (
          <LoadState />
        ) : !data?.content?.length ? (
          <EmptyState
            title="Chưa có đợt thông báo nào"
            description="Các đợt thông báo đã phát hành sẽ hiển thị tại đây."
          />
        ) : (
          <>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Thời gian</th>
                    <th>Loại</th>
                    <th>Tiêu đề</th>
                    <th>Đối tượng</th>
                    <th>Đã gửi</th>
                    <th>Lỗi / Bỏ qua</th>
                    <th>Trạng thái</th>
                    <th>Người gửi</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((b) => (
                    <tr key={b.batchId}>
                      <td>{formatDateTime(b.createdAt)}</td>
                      <td>
                        <TypeBadge type={b.type} />
                      </td>
                      <td>
                        <Link
                          className="table-link"
                          to={`/thong-bao-da-gui/${b.batchId}`}
                        >
                          {b.title}
                        </Link>
                        {b.billingPeriodCode && (
                          <small className="cell-note">
                            {b.billingPeriodCode}
                          </small>
                        )}
                      </td>
                      <td>{targetTypeLabel[b.targetType] || b.targetType}</td>
                      <td>
                        {b.sentCount} / {b.totalTargets}
                      </td>
                      <td>
                        {b.failedCount} / {b.skippedCount}
                      </td>
                      <td>
                        <BatchStatusBadge status={b.status} />
                      </td>
                      <td>{b.createdByName || "—"}</td>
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
        <HelpText>
          Thông báo thu phí và nhắc nợ được phát từ màn hình chi tiết của từng
          kỳ thu.{" "}
          <Link className="table-link" to="/ky-thu">
            Mở danh sách kỳ thu
          </Link>
        </HelpText>
      </Panel>
      <Alert tone="info">
        {!mayBroadcast &&
          "Chỉ Ban quản trị được soạn thông báo chung của tòa nhà."}
      </Alert>
      {composing && (
        <BroadcastForm
          onClose={() => setComposing(false)}
          onSent={(result) => {
            setComposing(false);
            setSent(result);
            setPage(1);
            reload();
          }}
        />
      )}
    </>
  );
}
