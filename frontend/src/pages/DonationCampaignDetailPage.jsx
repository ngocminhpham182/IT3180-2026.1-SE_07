import React, { useState } from "react";
import { Link, useLocation, useParams } from "react-router-dom";
import { HandHeart } from "lucide-react";
import { donationApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import CampaignForm from "../components/CampaignForm";
import DonationForm from "../components/DonationForm";
import { CampaignStatus, ProgressBar, StatGrid } from "../components/Finance";
import {
  Alert,
  Confirm,
  DataLine,
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
  Panel,
} from "../components/UI";
import { formatDate, formatDateTime } from "../utils/format";
import { money, vietnamToday } from "../utils/supplement";
import { campaignAcceptsDonations, percent } from "../utils/finance";
import useResource from "../utils/useResource";

function DonationList({ id, revision }) {
  const [keyword, setKeyword] = useState("");
  const [page, setPage] = useState(1);
  const { data, loading, error, reload } = useResource(
    (signal) =>
      donationApi.donations(
        id,
        { keyword: keyword.trim(), page, size: 20 },
        { signal },
      ),
    [id, keyword, page, revision],
    { delay: 250 },
  );
  return (
    <Panel title="Danh sách đóng góp">
      <div className="filter-bar">
        <input
          aria-label="Tìm người đóng góp"
          placeholder="Tên người hoặc hộ đóng góp"
          value={keyword}
          onChange={(e) => {
            setKeyword(e.target.value);
            setPage(1);
          }}
        />
      </div>
      {error ? (
        <PageError error={error} retry={reload} />
      ) : loading ? (
        <LoadState />
      ) : !data?.content?.length ? (
        <EmptyState
          title="Chưa có khoản đóng góp"
          description="Các khoản đóng góp được ghi nhận sẽ hiển thị tại đây."
        />
      ) : (
        <>
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Người / hộ đóng góp</th>
                  <th>Hộ / căn hộ</th>
                  <th>Ngày đóng góp</th>
                  <th className="num">Số tiền</th>
                  <th>Ghi chú</th>
                  <th>Người ghi nhận</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((d) => (
                  <tr key={d.id}>
                    <td>
                      <strong>{d.donorName}</strong>
                    </td>
                    <td>
                      {d.householdCode
                        ? `${d.householdCode} · ${d.apartmentNo}`
                        : "Ngoài tòa nhà"}
                    </td>
                    <td>{formatDate(d.donationDate)}</td>
                    <td className="num">
                      <strong>{money(d.amount)}</strong>
                    </td>
                    <td>{d.note || "—"}</td>
                    <td>{d.recordedByName || d.recordedBy?.fullName || "—"}</td>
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

/** US-18: Chi tiết đợt vận động, ghi nhận đóng góp và đóng/mở đợt. */
export default function DonationCampaignDetailPage() {
  const { id } = useParams();
  const location = useLocation();
  const { hasRole } = useAuth();
  const canManage = hasRole("BQT");
  const canRecord = hasRole("BQT") || hasRole("ACCOUNTANT");
  const {
    data: c,
    setData,
    loading,
    error,
    reload,
  } = useResource((signal) => donationApi.get(id, { signal }), [id]);
  const [modal, setModal] = useState(null);
  const [busy, setBusy] = useState(false);
  const [actionError, setActionError] = useState(null);
  const [notice, setNotice] = useState(
    location.state?.created ? "Đã tạo đợt vận động." : "",
  );
  const [revision, setRevision] = useState(0);
  // Server đã từ chối vì đợt đóng (có thể do lệch ngày client/server): khóa ghi nhận.
  const [closedByServer, setClosedByServer] = useState(false);
  // PUT/PATCH trả DonationCampaignResponse (không có createdByName, completionRate):
  // gộp vào dữ liệu hiện có rồi tải lại ngầm để số liệu luôn khớp server.
  function merge(v) {
    setData((prev) => ({ ...prev, ...v }));
    refresh();
  }
  function refresh() {
    donationApi
      .get(id)
      .then(setData)
      .catch(() => {});
  }
  async function toggleStatus() {
    setBusy(true);
    setActionError(null);
    try {
      const next = c.status === "OPEN" ? "CLOSED" : "OPEN";
      merge(await donationApi.updateStatus(id, next));
      if (next === "OPEN") setClosedByServer(false);
      setNotice(
        next === "CLOSED" ? "Đã đóng đợt vận động." : "Đã mở lại đợt vận động.",
      );
      setModal(null);
    } catch (e) {
      setActionError(e);
      setModal(null);
    } finally {
      setBusy(false);
    }
  }
  const back = (
    <div className="back-link">
      <Link to="/van-dong">← Danh sách đợt vận động</Link>
    </div>
  );
  if (error)
    return (
      <>
        {back}
        <PageError
          error={
            error.code === "NOT_FOUND"
              ? { message: "Đợt vận động không tồn tại." }
              : error
          }
          retry={error.code === "NOT_FOUND" ? undefined : reload}
        />
      </>
    );
  if (loading || !c) return <LoadState />;
  const accepting = campaignAcceptsDonations(c) && !closedByServer;
  const expired = c.status === "OPEN" && !campaignAcceptsDonations(c);
  const rate = c.completionRate ?? percent(c.totalCollected, c.targetAmount);
  return (
    <>
      {back}
      <PageHeader
        eyebrow={c.code}
        title={c.title}
        description={`${formatDate(c.startDate)} – ${formatDate(c.endDate)}`}
        actions={
          <div className="action-row">
            <CampaignStatus campaign={c} />
            {canManage && c.status === "OPEN" && (
              <button
                className="btn btn-secondary"
                disabled={busy}
                onClick={() => setModal("edit")}
              >
                Sửa thông tin
              </button>
            )}
            {canManage && (
              <button
                className="btn btn-secondary"
                disabled={busy}
                onClick={() => setModal("status")}
              >
                {c.status === "OPEN" ? "Đóng đợt" : "Mở lại đợt"}
              </button>
            )}
            {canRecord && (
              <Link
                className="btn btn-secondary"
                to={`/van-dong/${id}/thong-ke`}
              >
                Thống kê & biên bản
              </Link>
            )}
            {canRecord && (
              <button
                className="btn btn-primary"
                disabled={busy || !accepting}
                title={accepting ? undefined : "Đợt đã kết thúc"}
                onClick={() => setModal("donate")}
              >
                <HandHeart size={16} /> Ghi nhận đóng góp
              </button>
            )}
          </div>
        }
      />
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      <Alert>{actionError?.message}</Alert>
      {!accepting && canRecord && (
        <Alert tone="info">
          {expired
            ? `Đợt đã qua ngày kết thúc (${formatDate(c.endDate)}) nên không tiếp nhận thêm đóng góp.`
            : "Đợt vận động đã đóng, không tiếp nhận thêm đóng góp."}
        </Alert>
      )}
      <StatGrid
        items={[
          {
            label: "Đã quyên góp",
            value: money(c.totalCollected),
            tone: "green",
          },
          {
            label: "Mục tiêu",
            value: Number(c.targetAmount) > 0 ? money(c.targetAmount) : "—",
            note: Number(c.targetAmount) > 0 ? undefined : "Không đặt mục tiêu",
          },
          { label: "Lượt đóng góp", value: c.donorCount ?? 0 },
        ]}
      />
      {Number(c.targetAmount) > 0 && (
        <section className="panel">
          <div className="panel-header">
            <h2>Tiến độ so với mục tiêu</h2>
          </div>
          <ProgressBar value={rate} label="Tiến độ quyên góp" />
        </section>
      )}
      <Panel title="Thông tin đợt vận động">
        <p className="campaign-desc">{c.description || "Chưa có mô tả."}</p>
        <dl className="data-list">
          <DataLine label="Mã đợt">{c.code}</DataLine>
          <DataLine label="Thời gian">
            {formatDate(c.startDate)} – {formatDate(c.endDate)}
          </DataLine>
          <DataLine label="Người tạo">{c.createdByName}</DataLine>
          <DataLine label="Ngày tạo">{formatDateTime(c.createdAt)}</DataLine>
        </dl>
        <p className="info-inline">
          Đây là khoản đóng góp tự nguyện. Hộ không tham gia không phát sinh bất
          kỳ khoản nợ nào.
        </p>
      </Panel>
      {canRecord ? (
        <DonationList id={id} revision={revision} />
      ) : (
        hasRole("RESIDENT") && (
          <p className="info-inline">
            Xem các khoản hộ bạn đã đóng góp tại{" "}
            <Link to="/cong-no-cua-toi?tab=dong-gop">Công nợ & nộp phí</Link>.
            Liên hệ Ban quản trị hoặc Kế toán để đóng góp.
          </p>
        )
      )}
      {modal === "edit" && (
        <CampaignForm
          value={c}
          onClose={() => setModal(null)}
          onSaved={(v) => {
            merge(v);
            setModal(null);
            setNotice("Đã cập nhật đợt vận động.");
          }}
        />
      )}
      {modal === "donate" && (
        <DonationForm
          campaign={c}
          onClose={() => setModal(null)}
          onSaved={(d) => {
            setModal(null);
            setNotice(
              `Đã ghi nhận đóng góp ${money(d.amount)} của ${d.donorName}.`,
            );
            setRevision((x) => x + 1);
            // Cập nhật tổng quyên góp mà không che cả trang bằng trạng thái tải.
            refresh();
          }}
          onCampaignClosed={() => {
            setClosedByServer(true);
            refresh();
          }}
        />
      )}
      {modal === "status" && (
        <Confirm
          busy={busy}
          title={
            c.status === "OPEN" ? "Đóng đợt vận động?" : "Mở lại đợt vận động?"
          }
          description={
            c.status === "OPEN"
              ? "Sau khi đóng, hệ thống không tiếp nhận thêm đóng góp cho đợt này. Các khoản đã ghi nhận được giữ nguyên."
              : c.endDate < vietnamToday()
                ? `Đợt đã qua ngày kết thúc (${formatDate(c.endDate)}). Sau khi mở lại, hãy cập nhật ngày kết thúc để tiếp tục nhận đóng góp.`
                : "Đợt sẽ tiếp tục tiếp nhận đóng góp."
          }
          action={c.status === "OPEN" ? "Đóng đợt" : "Mở lại"}
          danger={c.status === "OPEN"}
          onClose={() => setModal(null)}
          onConfirm={toggleStatus}
        />
      )}
    </>
  );
}
