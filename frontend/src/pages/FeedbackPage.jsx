import React, { useState } from "react";
import { Link } from "react-router-dom";
import { MessageSquarePlus } from "lucide-react";
import { feedbackApi, meFeedbackApi } from "../api/services";
import {
  FeedbackForm,
  FeedbackStatus,
  Stars,
} from "../components/FeedbackBits";
import { StatGrid } from "../components/Finance";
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
import { formatDateTime, roleLabel } from "../utils/format";
import {
  feedbackStatusLabel,
  feedbackTypeLabel,
  serviceCategoryLabel,
} from "../utils/reports";
import useResource from "../utils/useResource";

const options = (labels, all) => [
  <option key="" value="">
    {all}
  </option>,
  ...Object.entries(labels).map(([v, l]) => (
    <option key={v} value={v}>
      {l}
    </option>
  )),
];

function Statistics() {
  const {
    data: s,
    loading,
    error,
  } = useResource(
    (signal) => feedbackApi.statistics(undefined, { signal }),
    [],
  );
  if (error || loading || !s) return null;
  return (
    <>
      <StatGrid
        columns={4}
        items={[
          {
            label: "Tổng góp ý (30 ngày)",
            value: s.totalFeedbacks ?? 0,
            note: `${s.byStatus?.NEW ?? 0} mới · ${s.byStatus?.IN_PROGRESS ?? 0} đang xử lý`,
          },
          {
            label: "Điểm hài lòng trung bình",
            value: `${Number(s.averageRating || 0).toLocaleString("vi-VN", { maximumFractionDigits: 1 })} / 5`,
            note: `${s.ratedCount ?? 0} lượt đánh giá`,
            tone: "amber",
          },
          {
            label: "Đã giải quyết",
            value: s.byStatus?.RESOLVED ?? 0,
            tone: "green",
          },
          {
            label: "Thời gian xử lý trung bình",
            value: `${Number(s.averageResolutionHours || 0).toLocaleString("vi-VN", { maximumFractionDigits: 1 })} giờ`,
          },
        ]}
      />
      {s.byCategory?.length > 0 && (
        <Panel title="Mức độ hài lòng theo hạng mục">
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Hạng mục</th>
                  <th className="num">Số góp ý</th>
                  <th className="num">Lượt đánh giá</th>
                  <th className="num">Điểm trung bình</th>
                </tr>
              </thead>
              <tbody>
                {s.byCategory.map((c) => (
                  <tr key={c.category}>
                    <td>{serviceCategoryLabel[c.category] || c.category}</td>
                    <td className="num">{c.count}</td>
                    <td className="num">{c.ratedCount ?? 0}</td>
                    <td className="num">
                      {c.ratedCount ? Number(c.averageRating).toFixed(1) : "—"}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Panel>
      )}
    </>
  );
}

/**
 * US-33: danh sách góp ý.
 * - Mặc định: góp ý do chính tài khoản đang đăng nhập gửi (cư dân, BQT, kế toán).
 * - `management`: BQT xem đầy đủ góp ý của mọi người dùng (AC2).
 */
export default function FeedbackPage({ management = false }) {
  const [filters, setFilters] = useState({
    status: "",
    feedbackType: "",
    category: "",
    keyword: "",
    maxRating: "",
  });
  const [page, setPage] = useState(1);
  const [creating, setCreating] = useState(false);
  const [notice, setNotice] = useState("");
  const { data, loading, error, reload } = useResource(
    (signal) => {
      const base = {
        status: filters.status,
        feedbackType: filters.feedbackType,
        category: filters.category,
        page,
        size: 20,
      };
      return management
        ? feedbackApi.list(
            {
              ...base,
              keyword: filters.keyword.trim(),
              maxRating: filters.maxRating,
            },
            { signal },
          )
        : meFeedbackApi.list(base, { signal });
    },
    [management, filters, page],
    { delay: 250 },
  );
  const filter = (k, v) => {
    setFilters({ ...filters, [k]: v });
    setPage(1);
  };
  const base = management ? "/quan-ly-gop-y" : "/gop-y";
  return (
    <>
      <PageHeader
        title={management ? "Quản lý góp ý" : "Góp ý & đánh giá dịch vụ"}
        description={
          management
            ? "Toàn bộ góp ý, phản ánh và đánh giá dịch vụ của cư dân và cán bộ."
            : "Gửi ý kiến đóng góp, phản ánh hoặc đánh giá chất lượng dịch vụ vận hành tòa nhà."
        }
        actions={
          !management && (
            <button
              className="btn btn-primary"
              onClick={() => setCreating(true)}
            >
              <MessageSquarePlus size={16} /> Gửi góp ý
            </button>
          )
        }
      />
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      {management && <Statistics />}
      <section className="panel">
        <div className="filter-bar">
          {management && (
            <input
              aria-label="Tìm góp ý"
              placeholder="Mã, tiêu đề, nội dung, hộ hoặc người gửi"
              value={filters.keyword}
              onChange={(e) => filter("keyword", e.target.value)}
            />
          )}
          <select
            aria-label="Lọc trạng thái"
            value={filters.status}
            onChange={(e) => filter("status", e.target.value)}
          >
            {options(feedbackStatusLabel, "Tất cả trạng thái")}
          </select>
          <select
            aria-label="Lọc loại góp ý"
            value={filters.feedbackType}
            onChange={(e) => filter("feedbackType", e.target.value)}
          >
            {options(feedbackTypeLabel, "Tất cả loại")}
          </select>
          <select
            aria-label="Lọc hạng mục"
            value={filters.category}
            onChange={(e) => filter("category", e.target.value)}
          >
            {options(serviceCategoryLabel, "Tất cả hạng mục")}
          </select>
          {management && (
            <select
              aria-label="Lọc đánh giá thấp"
              value={filters.maxRating}
              onChange={(e) => filter("maxRating", e.target.value)}
            >
              <option value="">Mọi mức đánh giá</option>
              <option value="2">Từ 2 sao trở xuống</option>
              <option value="3">Từ 3 sao trở xuống</option>
            </select>
          )}
        </div>
        {error ? (
          <PageError error={error} retry={reload} />
        ) : loading ? (
          <LoadState />
        ) : !data?.content?.length ? (
          <EmptyState
            title="Chưa có góp ý"
            description={
              management
                ? "Chưa có góp ý nào phù hợp với bộ lọc."
                : "Bạn chưa gửi góp ý nào phù hợp với bộ lọc."
            }
          />
        ) : (
          <>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Góp ý</th>
                    <th>Loại / hạng mục</th>
                    <th>Đánh giá</th>
                    {management && <th>Người gửi</th>}
                    <th>Thời gian gửi</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((f) => (
                    <tr key={f.id}>
                      <td>
                        <Link className="table-link" to={`${base}/${f.id}`}>
                          {f.title || f.code}
                        </Link>
                        <small className="cell-note">
                          {f.code}
                          {f.contentPreview && ` · ${f.contentPreview}`}
                        </small>
                      </td>
                      <td>
                        {feedbackTypeLabel[f.feedbackType] || f.feedbackType}
                        <small className="cell-note">
                          {serviceCategoryLabel[f.category] || f.category}
                        </small>
                      </td>
                      <td>
                        <Stars value={f.rating} />
                      </td>
                      {management && (
                        <td>
                          {f.sender?.fullName || "—"}
                          <small className="cell-note">
                            {roleLabel[f.sender?.role] || f.sender?.role}
                            {f.sender?.household &&
                              ` · ${f.sender.household.householdCode} · ${f.sender.household.apartmentNo}`}
                          </small>
                        </td>
                      )}
                      <td>{formatDateTime(f.createdAt)}</td>
                      <td>
                        <FeedbackStatus status={f.status} />
                        {f.hasUnreadResponse && (
                          <StatusBadge tone="red">Phản hồi mới</StatusBadge>
                        )}
                        {f.responseCount > 0 && (
                          <small className="cell-note">
                            {f.responseCount} phản hồi
                          </small>
                        )}
                      </td>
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
      </section>
      {creating && (
        <FeedbackForm
          onClose={() => setCreating(false)}
          onSaved={(saved) => {
            setCreating(false);
            setNotice(`Gửi góp ý thành công (mã ${saved?.code || ""}).`);
            setPage(1);
            reload();
          }}
        />
      )}
    </>
  );
}
