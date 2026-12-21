import React, { useState } from "react";
import { Link } from "react-router-dom";
import { meNotificationApi } from "../api/services";
import { PriorityBadge, TypeBadge } from "../components/NotificationBits";
import {
  Alert,
  EmptyState,
  HelpText,
  LoadState,
  Modal,
  PageError,
  PageHeader,
  Pagination,
  Panel,
} from "../components/UI";
import { formatDate, formatDateTime } from "../utils/format";
import {
  notificationTypeLabel,
  notifyUnreadChanged,
} from "../utils/notifications";
import { money } from "../utils/supplement";
import useResource from "../utils/useResource";

const linkMessage = {
  message:
    "Tài khoản chưa liên kết nhân khẩu thuộc hộ gia đình. Vui lòng liên hệ Ban quản trị để được hỗ trợ.",
};
const friendly = (e) =>
  e?.code === "RESIDENT_LINK_REQUIRED" ? linkMessage : e;
const hasAmount = (n) =>
  ["FEE_NOTICE", "DEBT_REMINDER"].includes(n.type) && n.amountDue != null;

/** US-27: cư dân xem danh sách thông báo gửi đến hộ của mình. */
export default function MyNotificationsPage() {
  // AC4: mặc định chỉ hiển thị thông báo quan trọng.
  const [importantOnly, setImportantOnly] = useState(true);
  const [type, setType] = useState("");
  const [unreadOnly, setUnreadOnly] = useState(false);
  const [page, setPage] = useState(1);
  const [opened, setOpened] = useState(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState("");
  const [actionError, setActionError] = useState(null);
  const { data, setData, loading, error, reload } = useResource(
    (signal) =>
      meNotificationApi.list(
        {
          importantOnly,
          type: type || undefined,
          unreadOnly: unreadOnly || undefined,
          page,
          size: 20,
        },
        { signal },
      ),
    [importantOnly, type, unreadOnly, page],
  );
  const change = (fn) => {
    fn();
    setPage(1);
    setNotice("");
    setActionError(null);
  };
  const patch = (updated) =>
    setData(
      (current) =>
        current && {
          ...current,
          content: current.content.map((n) =>
            n.id === updated.id ? { ...n, ...updated } : n,
          ),
        },
    );
  async function open(n) {
    setOpened(n);
    setActionError(null);
    if (n.isRead) return;
    try {
      const updated = await meNotificationApi.markRead(n.id);
      patch(updated);
      setOpened((current) =>
        current?.id === updated.id ? { ...current, ...updated } : current,
      );
      notifyUnreadChanged();
    } catch (e) {
      // Vẫn cho đọc nội dung; chỉ báo khi không đánh dấu được.
      setActionError(e);
    }
  }
  async function markAll() {
    if (busy) return;
    setBusy(true);
    setActionError(null);
    setNotice("");
    try {
      const { updatedCount } = await meNotificationApi.markAllRead();
      setNotice(
        updatedCount > 0
          ? `Đã đánh dấu ${updatedCount} thông báo là đã đọc.`
          : "Không còn thông báo chưa đọc.",
      );
      notifyUnreadChanged();
      reload();
    } catch (e) {
      setActionError(e);
    } finally {
      setBusy(false);
    }
  }
  const items = data?.content || [];
  const filtered = !importantOnly || type || unreadOnly;
  return (
    <>
      <PageHeader
        title="Thông báo"
        description="Thông báo phí, nhắc nợ và thông báo của Ban quản trị gửi đến hộ bạn."
        actions={
          <button
            className="btn btn-secondary"
            disabled={busy || loading || Boolean(error)}
            onClick={markAll}
          >
            {busy ? "Đang xử lý..." : "Đánh dấu tất cả đã đọc"}
          </button>
        }
      />
      <Alert tone="success" onClose={() => setNotice("")}>
        {notice}
      </Alert>
      <Alert onClose={() => setActionError(null)}>{actionError?.message}</Alert>
      <Panel title="Danh sách thông báo">
        <div className="tabs" role="tablist" aria-label="Phạm vi thông báo">
          {[
            [true, "Quan trọng"],
            [false, "Tất cả"],
          ].map(([value, label]) => (
            <button
              key={label}
              role="tab"
              aria-selected={importantOnly === value}
              className={importantOnly === value ? "tab-active" : ""}
              onClick={() => change(() => setImportantOnly(value))}
            >
              {label}
            </button>
          ))}
        </div>
        <div className="filter-bar">
          <select
            aria-label="Lọc loại thông báo"
            value={type}
            onChange={(e) => change(() => setType(e.target.value))}
          >
            <option value="">Tất cả loại</option>
            {Object.entries(notificationTypeLabel).map(([v, l]) => (
              <option key={v} value={v}>
                {l}
              </option>
            ))}
          </select>
          <label className="checkline">
            <input
              type="checkbox"
              checked={unreadOnly}
              onChange={(e) => change(() => setUnreadOnly(e.target.checked))}
            />
            Chỉ thông báo chưa đọc
          </label>
        </div>
        {error ? (
          <PageError error={friendly(error)} retry={reload} />
        ) : loading ? (
          <LoadState />
        ) : !items.length ? (
          <EmptyState
            title="Chưa có thông báo"
            description={
              filtered
                ? "Không có thông báo phù hợp với bộ lọc hiện tại."
                : "Hộ của bạn chưa nhận được thông báo quan trọng nào. Chọn Tất cả để xem cả thông báo thông thường."
            }
          />
        ) : (
          <>
            <ul className="notice-list">
              {items.map((n) => (
                <li key={n.id}>
                  <button
                    type="button"
                    className={`notice-item ${n.isRead ? "" : "notice-unread"}`}
                    onClick={() => open(n)}
                    aria-label={`${n.isRead ? "" : "Chưa đọc: "}${n.title}`}
                  >
                    <span className="notice-dot" aria-hidden="true" />
                    <span className="notice-main">
                      <span className="notice-meta">
                        <TypeBadge type={n.type} />
                        <PriorityBadge priority={n.priority} />
                        <time>{formatDateTime(n.sentAt)}</time>
                      </span>
                      <strong>{n.title}</strong>
                      <span className="notice-excerpt">{n.content}</span>
                      {hasAmount(n) && (
                        <span className="notice-amount">
                          {money(n.amountDue)} · Hạn nộp {formatDate(n.dueDate)}
                        </span>
                      )}
                    </span>
                  </button>
                </li>
              ))}
            </ul>
            <Pagination
              page={page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              onChange={setPage}
            />
          </>
        )}
        <HelpText>
          Bạn chỉ xem được thông báo gửi đến hộ của mình. Thông báo đã mở được
          đánh dấu là đã đọc cho cả hộ.
        </HelpText>
      </Panel>
      {opened && (
        <Modal
          title={opened.title}
          onClose={() => setOpened(null)}
          maxWidth={620}
          footer={
            <button className="btn btn-primary" onClick={() => setOpened(null)}>
              Xong
            </button>
          }
        >
          <p className="notice-meta">
            <TypeBadge type={opened.type} />
            <PriorityBadge priority={opened.priority} />
            <time>{formatDateTime(opened.sentAt)}</time>
          </p>
          <p className="campaign-desc">{opened.content}</p>
          {hasAmount(opened) && (
            <>
              <dl className="data-list">
                <div className="data-line">
                  <dt>Số tiền</dt>
                  <dd>{money(opened.amountDue)}</dd>
                </div>
                <div className="data-line">
                  <dt>Hạn nộp</dt>
                  <dd>{formatDate(opened.dueDate)}</dd>
                </div>
              </dl>
              <p>
                <Link className="table-link" to="/chuyen-khoan">
                  Xem tài khoản và mã QR chuyển khoản
                </Link>
              </p>
            </>
          )}
        </Modal>
      )}
    </>
  );
}
