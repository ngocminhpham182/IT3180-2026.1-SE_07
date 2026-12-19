import React, { useState } from "react";
import { Link } from "react-router-dom";
import { Wrench } from "lucide-react";
import { meRepairApi, repairApi } from "../api/services";
import { RepairForm, RepairStatus } from "../components/ServiceBits";
import {
  Alert,
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
} from "../components/UI";
import { formatDateTime } from "../utils/format";
import { repairCategoryLabel, repairStatusLabel } from "../utils/services";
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

/**
 * US-31, US-32: danh sách yêu cầu sửa chữa.
 * - Mặc định: yêu cầu do cư dân đang đăng nhập gửi, kèm nút gửi yêu cầu mới.
 * - `management`: Ban quản trị / Kế toán xem yêu cầu của mọi hộ.
 */
export default function RepairRequestsPage({ management = false }) {
  const [filters, setFilters] = useState({
    status: "",
    category: "",
    keyword: "",
  });
  const [page, setPage] = useState(1);
  const [creating, setCreating] = useState(false);
  const [notice, setNotice] = useState("");
  const { data, loading, error, reload } = useResource(
    (signal) => {
      const base = {
        status: filters.status,
        category: filters.category,
        page,
        size: 20,
      };
      return management
        ? repairApi.list(
            { ...base, keyword: filters.keyword.trim() },
            { signal },
          )
        : meRepairApi.list(base, { signal });
    },
    [management, filters, page],
    { delay: 250 },
  );
  const filter = (k, v) => {
    setFilters({ ...filters, [k]: v });
    setPage(1);
  };
  const base = management ? "/quan-ly-sua-chua" : "/sua-chua";
  return (
    <>
      <PageHeader
        title={management ? "Quản lý yêu cầu sửa chữa" : "Yêu cầu sửa chữa"}
        description={
          management
            ? "Tiếp nhận sự cố kỹ thuật do cư dân báo và cập nhật tiến độ xử lý."
            : "Báo sự cố kỹ thuật cần sửa chữa và theo dõi trạng thái xử lý."
        }
        actions={
          !management && (
            <button
              className="btn btn-primary"
              onClick={() => setCreating(true)}
            >
              <Wrench size={16} /> Gửi yêu cầu
            </button>
          )
        }
      />
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      <section className="panel">
        <div className="filter-bar">
          {management && (
            <input
              aria-label="Tìm yêu cầu sửa chữa"
              placeholder="Mã, tiêu đề, vị trí, hộ hoặc người gửi"
              value={filters.keyword}
              onChange={(e) => filter("keyword", e.target.value)}
            />
          )}
          <select
            aria-label="Lọc trạng thái"
            value={filters.status}
            onChange={(e) => filter("status", e.target.value)}
          >
            {options(repairStatusLabel, "Tất cả trạng thái")}
          </select>
          <select
            aria-label="Lọc hạng mục"
            value={filters.category}
            onChange={(e) => filter("category", e.target.value)}
          >
            {options(repairCategoryLabel, "Tất cả hạng mục")}
          </select>
        </div>
        {error ? (
          <PageError error={error} retry={reload} />
        ) : loading ? (
          <LoadState />
        ) : !data?.content?.length ? (
          <EmptyState
            title="Chưa có yêu cầu sửa chữa"
            description={
              management
                ? "Chưa có yêu cầu nào phù hợp với bộ lọc."
                : "Bạn chưa gửi yêu cầu nào phù hợp với bộ lọc."
            }
          />
        ) : (
          <>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Yêu cầu</th>
                    <th>Hạng mục / vị trí</th>
                    {management && <th>Người gửi</th>}
                    <th>Thời gian gửi</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((r) => (
                    <tr key={r.id}>
                      <td>
                        <Link className="table-link" to={`${base}/${r.id}`}>
                          {r.title || r.code}
                        </Link>
                        <small className="cell-note">
                          {r.code}
                          {r.descriptionPreview && ` · ${r.descriptionPreview}`}
                        </small>
                      </td>
                      <td>
                        {repairCategoryLabel[r.category] || r.category}
                        <small className="cell-note">{r.location}</small>
                      </td>
                      {management && (
                        <td>
                          {r.sender?.fullName || "—"}
                          {r.sender?.household && (
                            <small className="cell-note">
                              {r.sender.household.householdCode} ·{" "}
                              {r.sender.household.apartmentNo}
                            </small>
                          )}
                        </td>
                      )}
                      <td>{formatDateTime(r.createdAt)}</td>
                      <td>
                        <RepairStatus status={r.status} />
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
        <RepairForm
          onClose={() => setCreating(false)}
          onSaved={(saved) => {
            setCreating(false);
            setNotice(
              `Gửi yêu cầu sửa chữa thành công (mã ${saved?.code || ""}).`,
            );
            setPage(1);
            reload();
          }}
        />
      )}
    </>
  );
}
