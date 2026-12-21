import React from "react";
import { Link } from "react-router-dom";
import {
  Bell,
  ChevronRight,
  CircleDollarSign,
  ClipboardList,
  House,
  ReceiptText,
  Wallet,
} from "lucide-react";
import { useAuth } from "../../auth/AuthContext";
import {
  meApi,
  meFeedbackApi,
  meFinanceApi,
  meNotificationApi,
} from "../../api/services";
import useResource from "../../utils/useResource";
import { formatDate } from "../../utils/format";
import { requestStatuses, requestTypes } from "../../utils/residentRequests";
import { feedbackStatusLabel, feedbackTypeLabel } from "../../utils/reports";
import { notificationTypeLabel } from "../../utils/notifications";
import { paymentMethodLabel } from "../../utils/finance";
import {
  DashHeading,
  LoadNotes,
  Section,
  StatTiles,
  currency,
  money,
  number,
  settle,
  vietnamNow,
} from "./DashboardKit";

const OPEN_REQUEST = new Set(["PENDING"]);
const OPEN_FEEDBACK = new Set(["NEW", "IN_PROGRESS"]);

function feeStatus(item) {
  if (item.status === "PAID") return ["Đã thanh toán", "dash-tag-green"];
  if (item.isOverdue) return ["Quá hạn", "dash-tag-red"];
  return ["Chưa thanh toán", "dash-tag-amber"];
}

/** Đề nghị (tạm trú/tạm vắng/sửa thông tin) và góp ý/phản ánh gộp thành "yêu cầu". */
export function mergeResidentRequests(requests = [], feedbacks = []) {
  return [
    ...requests.map((r) => ({
      key: `request-${r.id}`,
      to: `/de-nghi/${r.id}`,
      kind: requestTypes[r.type] || r.type,
      title: r.resident?.fullName || r.proposed?.person?.fullName || "",
      status: requestStatuses[r.status] || r.status,
      open: OPEN_REQUEST.has(r.status),
      date: r.submittedAt,
    })),
    ...feedbacks.map((f) => ({
      key: `feedback-${f.id}`,
      to: `/gop-y/${f.id}`,
      kind: feedbackTypeLabel[f.feedbackType] || f.feedbackType,
      title: f.title,
      status: feedbackStatusLabel[f.status] || f.status,
      open: OPEN_FEEDBACK.has(f.status),
      unread: f.hasUnreadResponse,
      date: f.createdAt,
    })),
  ].sort((a, b) => String(b.date).localeCompare(String(a.date)));
}

export default function ResidentDashboard() {
  const { user } = useAuth();
  const now = vietnamNow();
  const { data, loading, reload } = useResource(
    (signal) =>
      settle({
        summary: meFinanceApi.summary({ signal }),
        receivables: meFinanceApi.receivables(
          { page: 1, size: 100 },
          { signal },
        ),
        payments: meFinanceApi.payments({ page: 1, size: 4 }, { signal }),
        unread: meNotificationApi.list(
          { unreadOnly: true, importantOnly: false, size: 1 },
          { signal },
        ),
        notices: meNotificationApi.list(
          { importantOnly: false, page: 1, size: 5 },
          { signal },
        ),
        requests: meApi.requests({ page: 1, size: 5 }, { signal }),
        pendingRequests: meApi.requests(
          { status: "PENDING", size: 1 },
          { signal },
        ),
        feedbacks: meFeedbackApi.list({ page: 1, size: 5 }, { signal }),
        newFeedbacks: meFeedbackApi.list(
          { status: "NEW", size: 1 },
          { signal },
        ),
        progressFeedbacks: meFeedbackApi.list(
          { status: "IN_PROGRESS", size: 1 },
          { signal },
        ),
        household: meApi.household({ signal }),
      }),
    [user?.id],
  );
  const summary = data?.summary;
  const dueItems = (data?.receivables?.content || [])
    .filter((r) => Number(r.outstandingAmount) > 0)
    .sort((a, b) => String(a.dueDate).localeCompare(String(b.dueDate)));
  const nearestDue = dueItems.find((r) => r.dueDate)?.dueDate;
  const openCount = [
    data?.pendingRequests,
    data?.newFeedbacks,
    data?.progressFeedbacks,
  ].every(Boolean)
    ? data.pendingRequests.totalElements +
      data.newFeedbacks.totalElements +
      data.progressFeedbacks.totalElements
    : null;
  const requestRows = mergeResidentRequests(
    data?.requests?.content,
    data?.feedbacks?.content,
  ).slice(0, 5);
  const household = data?.household?.household;
  const members = data?.household?.residents || [];
  const head = members.find((m) => m.isHead);

  const tiles = [
    {
      label: "Tổng phí cần thanh toán",
      value: currency(summary?.totalPayableAmount),
      unit: "VNĐ",
      note: "Tổng số tiền chưa thanh toán",
      icon: Wallet,
      to: "/cong-no-cua-toi",
      tone: Number(summary?.totalOverdueDebt) > 0 ? "alert" : undefined,
    },
    {
      label: "Phí đã thanh toán",
      value: currency(summary?.totalCurrentPeriodPaid),
      unit: "VNĐ",
      note: "Đã thanh toán trong kỳ hiện tại",
      icon: CircleDollarSign,
      to: "/cong-no-cua-toi",
    },
    {
      label: "Yêu cầu đang xử lý",
      value: number(openCount),
      unit: "yêu cầu",
      note: "Đề nghị chờ duyệt và góp ý đang xử lý",
      icon: ClipboardList,
      to: "/de-nghi",
    },
    {
      label: "Thông báo chưa đọc",
      value: number(data?.unread?.totalElements),
      unit: "thông báo",
      note: "Từ Ban quản trị",
      icon: Bell,
      to: "/thong-bao",
    },
  ];

  return (
    <div className="dashboard" aria-busy={loading}>
      <DashHeading
        eyebrow="KHÔNG GIAN CƯ DÂN"
        title={`Xin chào, ${user?.fullName || user?.username}!`}
        description="Theo dõi phí cần thanh toán, thông báo và các yêu cầu của hộ bạn."
        date={now.date}
        loading={loading}
        onReload={reload}
      >
        <Link className="dash-primary" to="/chuyen-khoan">
          <Wallet size={16} />
          Thanh toán phí
        </Link>
      </DashHeading>
      <LoadNotes loading={loading} failed={data?.failed} onReload={reload} />
      <StatTiles tiles={tiles} loading={loading} columns={4} />

      <div className="dash-grid">
        <Section
          title="Thông tin phí và hóa đơn"
          subtitle={
            nearestDue
              ? `Hạn thanh toán gần nhất: ${formatDate(nearestDue)}`
              : "Không có khoản phí nào đang chờ thanh toán"
          }
          action={
            <Link className="dash-text-link" to="/cong-no-cua-toi">
              Xem tất cả
              <ChevronRight size={14} />
            </Link>
          }
        >
          <div className="dash-table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Khoản phí</th>
                  <th>Kỳ thu</th>
                  <th>Còn phải nộp</th>
                  <th>Hạn nộp</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {dueItems.slice(0, 6).map((item) => {
                  const [label, tone] = feeStatus(item);
                  return (
                    <tr key={item.receivableId}>
                      <td>
                        <strong>{item.feeName}</strong>
                      </td>
                      <td>{item.billingPeriodName}</td>
                      <td>{money(item.outstandingAmount)}</td>
                      <td>{formatDate(item.dueDate)}</td>
                      <td>
                        <span className={`dash-tag ${tone}`}>{label}</span>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
            {!dueItems.length && (
              <div className="dash-empty">
                {data?.receivables
                  ? "Hộ của bạn đã thanh toán đủ các khoản phí."
                  : "Chưa có dữ liệu phí."}
              </div>
            )}
          </div>
          <div className="dash-total-row">
            <span>Tổng số tiền cần thanh toán</span>
            <strong>{money(summary?.totalPayableAmount)}</strong>
          </div>
          <div className="dash-subhead">Lịch sử thanh toán gần đây</div>
          <div className="dash-notices">
            {(data?.payments?.content || []).map((p) => (
              <div className="dash-notice" key={p.receiptId}>
                <span className="dash-notice-icon">
                  <ReceiptText size={18} />
                </span>
                <div>
                  <strong>
                    {p.receiptCode} · {money(p.totalAmount)}
                  </strong>
                  <span>
                    {formatDate(p.paymentDate)} ·{" "}
                    {paymentMethodLabel[p.paymentMethod] || p.paymentMethod}
                  </span>
                </div>
                <span className="dash-tag dash-tag-green">Đã thanh toán</span>
              </div>
            ))}
            {!data?.payments?.content?.length && (
              <div className="dash-empty dash-empty-sm">
                Chưa có lần thanh toán nào.
              </div>
            )}
          </div>
        </Section>

        <Section
          title="Thông báo"
          subtitle="Thông báo mới nhất từ Ban quản trị"
          action={
            <Link className="dash-text-link" to="/thong-bao">
              Xem tất cả
              <ChevronRight size={14} />
            </Link>
          }
        >
          <div className="dash-notices">
            {(data?.notices?.content || []).map((n) => (
              <Link
                to="/thong-bao"
                className={`dash-notice${n.isRead ? "" : " dash-notice-unread"}`}
                key={n.id}
              >
                <span className="dash-notice-icon">
                  <Bell size={18} />
                </span>
                <div>
                  <strong>{n.title}</strong>
                  <span>
                    {notificationTypeLabel[n.type] || n.type} ·{" "}
                    {formatDate(n.sentAt)}
                    {n.isRead ? "" : " · Chưa đọc"}
                  </span>
                </div>
                <ChevronRight size={15} />
              </Link>
            ))}
            {!data?.notices?.content?.length && (
              <div className="dash-empty">
                {data?.notices
                  ? "Chưa có thông báo."
                  : "Chưa có dữ liệu thông báo."}
              </div>
            )}
          </div>
        </Section>

        <Section
          title="Yêu cầu của cư dân"
          subtitle="Đề nghị cư trú, góp ý và phản ánh gần đây"
          action={
            <Link className="dash-text-link" to="/de-nghi">
              Đề nghị của tôi
              <ChevronRight size={14} />
            </Link>
          }
        >
          <div className="dash-table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Loại yêu cầu</th>
                  <th>Nội dung</th>
                  <th>Ngày gửi</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {requestRows.map((r) => (
                  <tr key={r.key}>
                    <td>
                      <Link to={r.to}>
                        <strong>{r.kind}</strong>
                      </Link>
                    </td>
                    <td>
                      {r.title || "—"}
                      {r.unread && (
                        <span className="dash-tag dash-tag-blue">
                          Có phản hồi mới
                        </span>
                      )}
                    </td>
                    <td>{formatDate(r.date)}</td>
                    <td>
                      <span
                        className={`dash-tag ${r.open ? "dash-tag-amber" : "dash-tag-muted"}`}
                      >
                        {r.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {!requestRows.length && (
              <div className="dash-empty">Bạn chưa gửi yêu cầu nào.</div>
            )}
          </div>
          <div className="dash-panel-actions">
            <Link to="/ho-cua-toi">Khai báo tạm trú, tạm vắng</Link>
            <Link to="/gop-y">Gửi phản ánh, kiến nghị</Link>
          </div>
        </Section>

        <Section
          title="Thông tin căn hộ"
          subtitle={household ? `Mã hộ ${household.householdCode}` : undefined}
          action={<House size={18} />}
        >
          {household ? (
            <div className="dash-apartment">
              <dl>
                <div>
                  <dt>Mã căn hộ</dt>
                  <dd>{household.apartmentNo || "—"}</dd>
                </div>
                <div>
                  <dt>Tầng</dt>
                  <dd>{household.floor ?? "—"}</dd>
                </div>
                <div>
                  <dt>Chủ hộ</dt>
                  <dd>{head?.fullName || "—"}</dd>
                </div>
              </dl>
              <div className="dash-subhead">
                Thành viên hộ gia đình ({members.length})
              </div>
              <ul className="dash-members">
                {members.map((m) => (
                  <li key={m.id}>
                    <span>{m.fullName}</span>
                    <small>{m.isHead ? "Chủ hộ" : m.relationshipToHead}</small>
                  </li>
                ))}
              </ul>
            </div>
          ) : (
            <div className="dash-empty">
              {data?.household === undefined && !loading
                ? "Chưa tải được thông tin hộ."
                : "Đang tải…"}
            </div>
          )}
          <Link className="dash-panel-bottom" to="/ho-cua-toi">
            Xem chi tiết hộ của tôi
            <ChevronRight size={15} />
          </Link>
        </Section>
      </div>
    </div>
  );
}
