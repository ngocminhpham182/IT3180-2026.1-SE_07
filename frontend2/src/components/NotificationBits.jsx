import React from "react";
import { Link } from "react-router-dom";
import { StatusBadge } from "./UI";
import {
  batchStatusLabel,
  batchStatusTone,
  notificationTypeLabel,
  notificationTypeTone,
  priorityLabel,
  reasonText,
} from "../utils/notifications";

export function TypeBadge({ type }) {
  return (
    <StatusBadge tone={notificationTypeTone[type] || "muted"}>
      {notificationTypeLabel[type] || type || "—"}
    </StatusBadge>
  );
}

export function PriorityBadge({ priority }) {
  return (
    <StatusBadge tone={priority === "IMPORTANT" ? "amber" : "muted"}>
      {priorityLabel[priority] || priority || "—"}
    </StatusBadge>
  );
}

export function BatchStatusBadge({ status }) {
  return (
    <StatusBadge tone={batchStatusTone[status] || "muted"}>
      {batchStatusLabel[status] || status || "—"}
    </StatusBadge>
  );
}

/** Danh sách hộ gửi lỗi / bị bỏ qua của một đợt gửi (US-24 AC2, US-25 AC2). */
export function DeliveryIssues({ title, items = [] }) {
  if (!items?.length) return null;
  return (
    <div className="skipped-list">
      <strong>
        {title} ({items.length})
      </strong>
      <ul>
        {items.map((h) => (
          <li key={h.householdId}>
            <Link to={`/ho-gia-dinh/${h.householdId}`}>
              {h.householdCode} · căn {h.apartmentNo}
            </Link>{" "}
            — {reasonText(h)}
          </li>
        ))}
      </ul>
    </div>
  );
}

/** Tóm tắt kết quả ngay sau khi phát hành một đợt thông báo. */
export function BatchResult({ value, showLink = true }) {
  return (
    <>
      <p>
        Đã gửi <strong>{value.sentCount}</strong> / {value.totalTargets} hộ
        {value.failedCount > 0 && (
          <>
            {" "}
            · <strong>{value.failedCount}</strong> hộ gửi lỗi
          </>
        )}
        {value.skippedCount > 0 && (
          <>
            {" "}
            · <strong>{value.skippedCount}</strong> hộ bị bỏ qua
          </>
        )}{" "}
        <BatchStatusBadge status={value.status} />
      </p>
      <DeliveryIssues title="Hộ gửi lỗi" items={value.failedHouseholds} />
      <DeliveryIssues
        title="Hộ thiếu thông tin liên hệ, chưa nhận được thông báo"
        items={value.skippedHouseholds}
      />
      {showLink && value.batchId != null && (
        <p>
          <Link
            className="table-link"
            to={`/thong-bao-da-gui/${value.batchId}`}
          >
            Xem chi tiết đợt gửi
          </Link>
        </p>
      )}
    </>
  );
}
