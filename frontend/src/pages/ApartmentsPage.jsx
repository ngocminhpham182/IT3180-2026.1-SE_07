import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Edit3, Plus, Search } from "lucide-react";
import { apartmentApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import ApartmentForm from "../components/ApartmentForm";
import {
  Alert,
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
  StatusBadge,
} from "../components/UI";
import { formatArea } from "../utils/format";

export default function ApartmentsPage() {
  const [keyword, setKeyword] = useState("");
  const [query, setQuery] = useState("");
  const [filter, setFilter] = useState("ALL");
  const [page, setPage] = useState(1);
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);
  const [creating, setCreating] = useState(false);
  const [editing, setEditing] = useState(null);
  const [notice, setNotice] = useState("");
  const [reload, setReload] = useState(0);
  const { hasRole } = useAuth();
  const canEdit = hasRole("BQT");

  useEffect(() => {
    const t = setTimeout(() => {
      setQuery(keyword.trim());
      setPage(1);
    }, 350);
    return () => clearTimeout(t);
  }, [keyword]);

  useEffect(() => {
    const ctrl = new AbortController();
    setLoading(true);
    setError(null);
    apartmentApi
      .list(
        {
          keyword: query,
          availableOnly: filter === "AVAILABLE",
          page,
          size: 20,
        },
        { signal: ctrl.signal },
      )
      .then(setData)
      .catch((e) => {
        if (e.name !== "AbortError") setError(e);
      })
      .finally(() => {
        if (!ctrl.signal.aborted) setLoading(false);
      });
    return () => ctrl.abort();
  }, [query, filter, page, reload]);

  const handleSaved = (msg) => {
    setCreating(false);
    setEditing(null);
    setNotice(msg);
    setReload((x) => x + 1);
  };

  return (
    <>
      <PageHeader
        title="Căn hộ"
        description="Quản lý danh sách căn hộ, tầng, diện tích và tình trạng sử dụng."
        actions={
          canEdit && (
            <button
              className="btn btn-primary"
              onClick={() => setCreating(true)}
            >
              <Plus size={18} /> Thêm căn hộ
            </button>
          )
        }
      />
      {notice && (
        <Alert tone="success" onClose={() => setNotice("")}>
          {notice}
        </Alert>
      )}
      <section className="panel">
        <div className="filter-bar">
          <div className="search-box">
            <Search size={18} />
            <input
              aria-label="Tìm số căn hộ"
              placeholder="Tìm theo số căn hộ..."
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
            />
          </div>
          <select
            aria-label="Lọc tình trạng căn hộ"
            value={filter}
            onChange={(e) => {
              setFilter(e.target.value);
              setPage(1);
            }}
          >
            <option value="ALL">Tất cả căn hộ</option>
            <option value="AVAILABLE">Căn hộ còn trống</option>
          </select>
        </div>
        {error ? (
          <PageError error={error} retry={() => setReload((x) => x + 1)} />
        ) : loading ? (
          <LoadState />
        ) : !data?.content?.length ? (
          <EmptyState
            title="Không tìm thấy căn hộ"
            description="Thử đổi từ khóa tìm kiếm hoặc thêm căn hộ mới."
          />
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Số căn hộ</th>
                  <th>Tầng</th>
                  <th>Diện tích</th>
                  <th>Tình trạng</th>
                  <th>Hộ gia đình</th>
                  {canEdit && <th></th>}
                </tr>
              </thead>
              <tbody>
                {data.content.map((a) => (
                  <tr key={a.id}>
                    <td>
                      <strong>{a.apartmentNo}</strong>
                    </td>
                    <td>{a.floor ?? "—"}</td>
                    <td>{formatArea(a.area)}</td>
                    <td>
                      {a.occupied ? (
                        <StatusBadge tone="blue">Đã có hộ</StatusBadge>
                      ) : (
                        <StatusBadge tone="green">Còn trống</StatusBadge>
                      )}
                    </td>
                    <td>
                      {a.householdId ? (
                        <Link
                          className="table-link"
                          to={`/ho-gia-dinh/${a.householdId}`}
                        >
                          {a.householdCode}
                        </Link>
                      ) : (
                        "—"
                      )}
                    </td>
                    {canEdit && (
                      <td>
                        <button
                          className="btn btn-secondary btn-small"
                          onClick={() => setEditing(a)}
                        >
                          <Edit3 size={14} /> Sửa
                        </button>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {data && !error && (
          <Pagination
            page={page}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            onChange={setPage}
          />
        )}
      </section>
      {creating && (
        <ApartmentForm
          onClose={() => setCreating(false)}
          onSaved={(a) =>
            handleSaved(`Đã thêm căn hộ ${a.apartmentNo} thành công.`)
          }
        />
      )}
      {editing && (
        <ApartmentForm
          value={editing}
          onClose={() => setEditing(null)}
          onSaved={(a) =>
            handleSaved(`Đã cập nhật căn hộ ${a.apartmentNo} thành công.`)
          }
        />
      )}
    </>
  );
}
