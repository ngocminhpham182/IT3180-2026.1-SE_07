import React, { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { Search, ShieldCheck } from "lucide-react";
import { authorityApi } from "../api/services";
import {
  EmptyState,
  HelpText,
  LoadState,
  PageError,
  PageHeader,
  Panel,
  PillStatus,
  StatusBadge,
} from "../components/UI";
import {
  formatDate,
  genderLabel,
  householdLabel,
  residenceLabel,
} from "../utils/format";
import { searchTypeOptions } from "../utils/finance";

/** US-07: Cơ quan chức năng tra cứu, xác thực thông tin cư trú (chỉ đọc). */
export default function AuthorityLookupPage() {
  const [params, setParams] = useSearchParams();
  const keyword = params.get("q") || "";
  const searchType = params.get("loai") || "";
  const [draft, setDraft] = useState({ keyword, searchType });
  const [inputError, setInputError] = useState("");
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [retry, setRetry] = useState(0);
  // Kết quả được giữ trên URL để quay lại từ trang chi tiết không phải tra cứu lại từ đầu.
  useEffect(() => {
    setDraft({ keyword, searchType });
    if (keyword.trim().length < 2) {
      setData(null);
      setError(null);
      return undefined;
    }
    const ctrl = new AbortController();
    setLoading(true);
    setError(null);
    authorityApi
      .verify(
        { keyword: keyword.trim(), searchType: searchType || undefined },
        { signal: ctrl.signal },
      )
      .then((v) => {
        if (!ctrl.signal.aborted) setData(v);
      })
      .catch((e) => {
        if (ctrl.signal.aborted) return;
        // AC3: không tìm thấy được hiển thị như kết quả rỗng, không phải lỗi hệ thống.
        if (e.code === "NOT_FOUND")
          setData({ totalMatches: 0, residents: [], households: [] });
        else setError(e);
      })
      .finally(() => {
        if (!ctrl.signal.aborted) setLoading(false);
      });
    return () => ctrl.abort();
  }, [keyword, searchType, retry]);
  function submit(e) {
    e.preventDefault();
    const q = draft.keyword.trim();
    if (q.length < 2 || q.length > 100) {
      setInputError("Nhập từ khóa từ 2 đến 100 ký tự.");
      return;
    }
    setInputError("");
    const next = { q };
    if (draft.searchType) next.loai = draft.searchType;
    if (q === keyword && draft.searchType === searchType)
      setRetry((x) => x + 1);
    else setParams(next);
  }
  const residents = data?.residents || [];
  const households = data?.households || [];
  return (
    <>
      <PageHeader
        eyebrow="CƠ QUAN CHỨC NĂNG"
        title="Tra cứu & xác thực cư trú"
        description="Kiểm tra thông tin cư trú của công dân và hộ gia đình trong chung cư theo thẩm quyền. Dữ liệu chỉ được xem, không chỉnh sửa."
      />
      <section className="panel">
        <form className="lookup-form" noValidate onSubmit={submit}>
          <div className="search-box lookup-input">
            <Search size={17} />
            <input
              aria-label="Từ khóa tra cứu"
              aria-invalid={Boolean(inputError)}
              placeholder="Số CCCD/CMND, họ tên, mã hộ khẩu hoặc số căn hộ"
              value={draft.keyword}
              maxLength={100}
              onChange={(e) => {
                setDraft({ ...draft, keyword: e.target.value });
                setInputError("");
              }}
            />
          </div>
          <select
            aria-label="Tra cứu theo"
            value={draft.searchType}
            onChange={(e) => setDraft({ ...draft, searchType: e.target.value })}
          >
            {searchTypeOptions.map(([v, l]) => (
              <option key={v} value={v}>
                {l}
              </option>
            ))}
          </select>
          <button className="btn btn-primary" type="submit" disabled={loading}>
            <ShieldCheck size={16} /> Tra cứu
          </button>
        </form>
        {inputError && (
          <span className="field-error" role="alert">
            {inputError}
          </span>
        )}
        <HelpText>
          Để trống “Tra cứu theo” để hệ thống tự nhận diện loại từ khóa. Chỉ sử
          dụng thông tin cho mục đích xác minh cư trú theo đúng thẩm quyền.
        </HelpText>
      </section>
      {error ? (
        <PageError error={error} retry={() => setRetry((x) => x + 1)} />
      ) : loading ? (
        <LoadState />
      ) : !data ? (
        <EmptyState
          title="Nhập thông tin cần tra cứu"
          description="Kết quả gồm nhân khẩu và hộ gia đình khớp với từ khóa."
        />
      ) : !residents.length && !households.length ? (
        <EmptyState
          title="Không tìm thấy thông tin cư trú"
          description={`Không có nhân khẩu hoặc hộ gia đình nào khớp với “${keyword}”. Hãy kiểm tra lại từ khóa hoặc cách tra cứu.`}
        />
      ) : (
        <>
          <p className="info-inline lookup-count">
            Tìm thấy <strong>{residents.length}</strong> nhân khẩu và{" "}
            <strong>{households.length}</strong> hộ gia đình khớp với “{keyword}
            ”.
          </p>
          {residents.length > 0 && (
            <Panel title={`Nhân khẩu (${residents.length})`}>
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Họ và tên</th>
                      <th>Ngày sinh / giới tính</th>
                      <th>CCCD/CMND</th>
                      <th>Hộ / căn hộ</th>
                      <th>Tình trạng cư trú</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {residents.map((r) => (
                      <tr key={r.id}>
                        <td>
                          <Link
                            className="table-link"
                            to={`/tra-cuu-cu-tru/nhan-khau/${r.id}`}
                          >
                            {r.fullName}
                          </Link>
                          <small className="cell-note">
                            {r.isHead ? "Chủ hộ" : r.relationshipToHead || "—"}
                          </small>
                        </td>
                        <td>
                          {formatDate(r.dateOfBirth)}
                          <small className="cell-note">
                            {genderLabel[r.gender] || "—"}
                          </small>
                        </td>
                        <td>{r.identityNumber || "—"}</td>
                        <td>
                          {r.household ? (
                            <Link
                              className="table-link"
                              to={`/tra-cuu-cu-tru/ho/${r.household.id}`}
                            >
                              {r.household.householdCode} ·{" "}
                              {r.household.apartmentNo}
                            </Link>
                          ) : (
                            "—"
                          )}
                          {r.household?.headFullName && (
                            <small className="cell-note">
                              Chủ hộ: {r.household.headFullName}
                            </small>
                          )}
                        </td>
                        <td>
                          <PillStatus
                            status={r.residencyStatus}
                            label={residenceLabel[r.residencyStatus]}
                          />
                          {r.statusUntil && (
                            <small className="cell-note">
                              Đến {formatDate(r.statusUntil)}
                            </small>
                          )}
                        </td>
                        <td>
                          <Link
                            className="table-action"
                            to={`/tra-cuu-cu-tru/nhan-khau/${r.id}`}
                          >
                            Hồ sơ
                          </Link>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Panel>
          )}
          {households.length > 0 && (
            <Panel title={`Hộ gia đình (${households.length})`}>
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Mã hộ / căn hộ</th>
                      <th>Chủ hộ</th>
                      <th>Nhân khẩu</th>
                      <th>Trạng thái</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {households.map((h) => (
                      <tr key={h.id}>
                        <td>
                          <Link
                            className="table-link"
                            to={`/tra-cuu-cu-tru/ho/${h.id}`}
                          >
                            {h.householdCode}
                          </Link>
                          <small className="cell-note">
                            Căn {h.apartmentNo}
                            {h.floor != null && ` · Tầng ${h.floor}`}
                          </small>
                        </td>
                        <td>
                          {h.head?.fullName || "—"}
                          {h.head?.identityNumber && (
                            <small className="cell-note">
                              CCCD: {h.head.identityNumber}
                            </small>
                          )}
                        </td>
                        <td>
                          {h.presentCount ?? "—"} đang ở /{" "}
                          {h.residentCount ?? "—"} nhân khẩu
                        </td>
                        <td>
                          <StatusBadge
                            tone={h.status === "ACTIVE" ? "green" : "slate"}
                          >
                            {householdLabel[h.status] || h.status}
                          </StatusBadge>
                        </td>
                        <td>
                          <Link
                            className="table-action"
                            to={`/tra-cuu-cu-tru/ho/${h.id}`}
                          >
                            Chi tiết
                          </Link>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Panel>
          )}
        </>
      )}
    </>
  );
}
