import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Plus } from "lucide-react";
import { donationApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import CampaignForm from "../components/CampaignForm";
import { CampaignStatus, ProgressBar } from "../components/Finance";
import {
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
} from "../components/UI";
import { formatDate } from "../utils/format";
import { money } from "../utils/supplement";
import { percent } from "../utils/finance";
import useResource from "../utils/useResource";

/** US-18: Danh sách các đợt vận động đóng góp tự nguyện. */
export default function DonationCampaignsPage() {
  const { hasRole } = useAuth();
  const canManage = hasRole("BQT");
  const navigate = useNavigate();
  const [filters, setFilters] = useState({ status: "ALL", keyword: "" });
  const [page, setPage] = useState(1);
  const [create, setCreate] = useState(false);
  const { data, loading, error, reload } = useResource(
    (signal) =>
      donationApi.list(
        {
          status: filters.status,
          keyword: filters.keyword.trim(),
          page,
          size: 20,
        },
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
        title="Đợt vận động đóng góp"
        description="Các đợt quyên góp tự nguyện của chung cư. Đóng góp không bắt buộc và không phát sinh công nợ cho hộ không tham gia."
        actions={
          canManage && (
            <button className="btn btn-primary" onClick={() => setCreate(true)}>
              <Plus size={16} /> Tạo đợt vận động
            </button>
          )
        }
      />
      <section className="panel">
        <div className="filter-bar">
          <input
            aria-label="Tìm đợt vận động"
            placeholder="Tên hoặc mã đợt"
            value={filters.keyword}
            onChange={(e) => filter("keyword", e.target.value)}
          />
          <select
            aria-label="Trạng thái đợt"
            value={filters.status}
            onChange={(e) => filter("status", e.target.value)}
          >
            <option value="ALL">Tất cả trạng thái</option>
            <option value="OPEN">Đang vận động</option>
            <option value="CLOSED">Đã đóng</option>
          </select>
        </div>
        {error ? (
          <PageError error={error} retry={reload} />
        ) : loading ? (
          <LoadState />
        ) : !data?.content?.length ? (
          <EmptyState
            title="Chưa có đợt vận động phù hợp"
            action={
              canManage && (
                <button
                  className="btn btn-primary"
                  onClick={() => setCreate(true)}
                >
                  Tạo đợt vận động
                </button>
              )
            }
          />
        ) : (
          <>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Đợt vận động</th>
                    <th>Thời gian</th>
                    <th className="num">Đã quyên góp</th>
                    <th>Tiến độ mục tiêu</th>
                    <th>Lượt đóng góp</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((c) => (
                    <tr key={c.id}>
                      <td>
                        <Link className="table-link" to={`/van-dong/${c.id}`}>
                          {c.title}
                        </Link>
                        <small className="cell-note">{c.code}</small>
                      </td>
                      <td>
                        {formatDate(c.startDate)} – {formatDate(c.endDate)}
                      </td>
                      <td className="num">
                        <strong>{money(c.totalCollected)}</strong>
                      </td>
                      <td className="progress-cell">
                        {Number(c.targetAmount) > 0 ? (
                          <>
                            <ProgressBar
                              value={percent(c.totalCollected, c.targetAmount)}
                              label={`Tiến độ ${c.title}`}
                            />
                            <small className="cell-note">
                              Mục tiêu {money(c.targetAmount)}
                            </small>
                          </>
                        ) : (
                          <span className="cell-note">Không đặt mục tiêu</span>
                        )}
                      </td>
                      <td>{c.donorCount ?? 0}</td>
                      <td>
                        <CampaignStatus campaign={c} />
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
      {create && (
        <CampaignForm
          onClose={() => setCreate(false)}
          onSaved={(c) =>
            navigate(`/van-dong/${c.id}`, { state: { created: true } })
          }
        />
      )}
    </>
  );
}
