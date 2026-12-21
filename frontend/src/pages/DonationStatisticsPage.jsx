import React, { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { FilePlus2 } from "lucide-react";
import { donationReportApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import ExportButtons from "../components/ExportButtons";
import { ProgressBar, StatGrid } from "../components/Finance";
import {
  Alert,
  EmptyState,
  Field,
  HelpText,
  LoadState,
  Modal,
  PageError,
  PageHeader,
  Panel,
  SaveButton,
  StatusBadge,
  TextInput,
} from "../components/UI";
import { formatDate, formatDateTime } from "../utils/format";
import { money, vietnamToday } from "../utils/supplement";
import { formatPercent } from "../utils/finance";
import {
  handoverBody,
  handoverStatusLabel,
  validateHandover,
} from "../utils/reports";
import useResource from "../utils/useResource";

function HandoverForm({ campaignId, stats, user, onClose, onSaved }) {
  const [form, setForm] = useState({
    handoverDate: vietnamToday(),
    amount: String(stats.availableToHandover ?? ""),
    location: "",
    delivererRepresentative: user?.fullName || "",
    delivererPosition: "Trưởng Ban quản trị",
    receiverOrganization: "",
    receiverRepresentative: "",
    receiverPosition: "",
    receiverPhone: "",
    witnessName: "",
    witnessPosition: "",
    note: "",
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));
  async function submit(e) {
    e.preventDefault();
    const v = validateHandover(form, stats);
    setErrors(v);
    setError(null);
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      onSaved(
        await donationReportApi.createHandover(campaignId, handoverBody(form)),
      );
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  const input = (name, label, props = {}) => (
    <Field
      label={label}
      name={name}
      required={props.required}
      error={errors[name]}
      wide={props.wide}
    >
      <TextInput
        name={name}
        type={props.type}
        max={props.max}
        maxLength={props.maxLength}
        inputMode={props.inputMode}
        value={form[name]}
        onChange={(e) => set(name, e.target.value)}
      />
    </Field>
  );
  return (
    <Modal
      title="Lập biên bản giao nhận tiền ủng hộ"
      onClose={onClose}
      busy={busy}
      maxWidth={760}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="handover-form">
            Lập biên bản
          </SaveButton>
        </>
      }
    >
      <form id="handover-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <p className="info-inline">
          Số tiền còn lại chưa giao:{" "}
          <strong>{money(stats.availableToHandover)}</strong>
        </p>
        <div className="form-grid">
          {input("handoverDate", "Ngày giao nhận", {
            required: true,
            type: "date",
            max: vietnamToday(),
          })}
          {input("amount", "Số tiền giao nhận (đ)", {
            required: true,
            inputMode: "numeric",
          })}
          {input("location", "Địa điểm giao nhận", {
            required: true,
            wide: true,
            maxLength: 255,
          })}
          {input("delivererRepresentative", "Đại diện bên giao", {
            required: true,
            maxLength: 150,
          })}
          {input("delivererPosition", "Chức vụ bên giao", {
            required: true,
            maxLength: 100,
          })}
          {input("receiverOrganization", "Đơn vị nhận", {
            required: true,
            wide: true,
            maxLength: 255,
          })}
          {input("receiverRepresentative", "Đại diện bên nhận", {
            required: true,
            maxLength: 150,
          })}
          {input("receiverPosition", "Chức vụ bên nhận", {
            required: true,
            maxLength: 100,
          })}
          {input("receiverPhone", "Điện thoại bên nhận", { maxLength: 20 })}
          {input("witnessName", "Người chứng kiến", { maxLength: 150 })}
          {input("witnessPosition", "Chức vụ người chứng kiến", {
            maxLength: 100,
          })}
          {input("note", "Ghi chú", { wide: true, maxLength: 500 })}
        </div>
      </form>
    </Modal>
  );
}

function CancelModal({ handover, onClose, onSaved }) {
  const [reason, setReason] = useState("");
  const [fieldError, setFieldError] = useState("");
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault();
    if (!reason.trim()) {
      setFieldError("Vui lòng nhập lý do hủy biên bản");
      return;
    }
    setFieldError("");
    setBusy(true);
    setError(null);
    try {
      onSaved(
        await donationReportApi.cancelHandover(handover.id, reason.trim()),
      );
    } catch (err) {
      setError(err);
      setFieldError(err.fields?.reason || "");
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal
      title={`Hủy biên bản ${handover.code}?`}
      onClose={onClose}
      busy={busy}
      maxWidth={520}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Đóng
          </button>
          <button
            className="btn btn-danger"
            form="cancel-handover-form"
            type="submit"
            disabled={busy}
          >
            {busy ? "Đang xử lý..." : "Hủy biên bản"}
          </button>
        </>
      }
    >
      <form id="cancel-handover-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <p className="confirm-text">
          Biên bản không bị xóa mà chuyển sang trạng thái “Đã hủy”. Số tiền{" "}
          {money(handover.amount)} được cộng trả vào số còn lại chưa giao.
        </p>
        <Field
          label="Lý do hủy"
          name="cancelReason"
          required
          error={fieldError}
        >
          <textarea
            id="cancelReason"
            rows={3}
            maxLength={500}
            className={fieldError ? "invalid" : ""}
            value={reason}
            onChange={(e) => setReason(e.target.value)}
          />
        </Field>
      </form>
    </Modal>
  );
}

/** US-36: thống kê đợt đóng góp và biên bản giao nhận tiền ủng hộ. */
export default function DonationStatisticsPage() {
  const { id } = useParams();
  const { user, hasRole } = useAuth();
  const canManage = hasRole("BQT");
  const stats = useResource(
    (signal) => donationReportApi.statistics(id, undefined, { signal }),
    [id],
  );
  const handovers = useResource(
    (signal) => donationReportApi.listHandovers(id, undefined, { signal }),
    [id],
  );
  const [modal, setModal] = useState(null);
  const [notice, setNotice] = useState("");
  const back = (
    <div className="back-link">
      <Link to={`/van-dong/${id}`}>← Chi tiết đợt vận động</Link>
    </div>
  );
  if (stats.error)
    return (
      <>
        {back}
        <PageError
          error={
            stats.error.code === "NOT_FOUND"
              ? { message: "Đợt vận động không tồn tại." }
              : stats.error
          }
          retry={stats.error.code === "NOT_FOUND" ? undefined : stats.reload}
        />
      </>
    );
  if (stats.loading || !stats.data) return <LoadState />;
  const s = stats.data;
  const hasDonations = Number(s.totalCollected) > 0;
  const ended = Boolean(s.ended);
  const canOfficial = s.canExportHandover ?? (ended && hasDonations);
  const canDraft = s.canExportDraft ?? hasDonations;
  const refresh = (message) => {
    setModal(null);
    setNotice(message);
    stats.reload();
    handovers.reload();
  };
  const list = handovers.data || [];
  return (
    <>
      {back}
      <PageHeader
        eyebrow={s.code}
        title={`Thống kê: ${s.title}`}
        description={`${formatDate(s.startDate)} – ${formatDate(s.endDate)}`}
        actions={
          <StatusBadge tone={ended ? "slate" : "green"}>
            {ended ? "Đã kết thúc" : "Đang vận động"}
          </StatusBadge>
        }
      />
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      <StatGrid
        columns={4}
        items={[
          {
            label: "Tổng số tiền đóng góp",
            value: money(s.totalCollected ?? 0),
            tone: "green",
            note: `${s.donationCount ?? 0} lượt đóng góp`,
          },
          {
            label: "Số hộ tham gia",
            value: `${s.householdDonorCount ?? 0} hộ`,
            note: `${formatPercent(s.householdParticipationRate)} trên ${s.totalActiveHouseholds ?? 0} hộ`,
          },
          {
            label: "Đã giao nhận",
            value: money(s.totalHandedOver ?? 0),
            tone: "amber",
          },
          {
            label: "Còn lại chưa giao",
            value: money(s.availableToHandover ?? 0),
            note:
              s.externalDonationCount > 0
                ? `${s.externalDonationCount} lượt ngoài tòa nhà`
                : undefined,
          },
        ]}
      />
      {Number(s.targetAmount) > 0 && (
        <section className="panel">
          <div className="panel-header">
            <h2>Tiến độ so với mục tiêu {money(s.targetAmount)}</h2>
          </div>
          <ProgressBar value={s.completionRate} label="Tiến độ quyên góp" />
        </section>
      )}
      <Panel
        title="Báo cáo thống kê"
        extra={
          <ExportButtons
            small
            onExport={(format) =>
              donationReportApi.exportStatistics(id, format)
            }
          />
        }
      >
        <HelpText>
          File gồm khối tổng quan, bảng theo tầng, theo ngày và danh sách đầy đủ
          các khoản đóng góp.
        </HelpText>
        <div className="two-col">
          <div>
            <h3 className="section-title">Theo tầng</h3>
            {!s.byFloor?.length ? (
              <p className="cell-note">Chưa có dữ liệu.</p>
            ) : (
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Tầng</th>
                      <th className="num">Số hộ</th>
                      <th className="num">Hộ đóng góp</th>
                      <th className="num">Số tiền</th>
                    </tr>
                  </thead>
                  <tbody>
                    {s.byFloor.map((f) => (
                      <tr key={String(f.floor)}>
                        <td>{f.floor ?? "—"}</td>
                        <td className="num">{f.totalHouseholds ?? 0}</td>
                        <td className="num">{f.donatedHouseholds ?? 0}</td>
                        <td className="num">{money(f.amount)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
          <div>
            <h3 className="section-title">Theo ngày</h3>
            {!s.byDate?.length ? (
              <p className="cell-note">Chưa có dữ liệu.</p>
            ) : (
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Ngày</th>
                      <th className="num">Lượt</th>
                      <th className="num">Số tiền</th>
                    </tr>
                  </thead>
                  <tbody>
                    {s.byDate.map((d) => (
                      <tr key={d.date}>
                        <td>{formatDate(d.date)}</td>
                        <td className="num">{d.donationCount ?? 0}</td>
                        <td className="num">{money(d.amount)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
        {s.topDonors?.length > 0 && (
          <>
            <h3 className="section-title">Đóng góp nhiều nhất</h3>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Người / hộ đóng góp</th>
                    <th>Hộ / căn hộ</th>
                    <th className="num">Lượt</th>
                    <th className="num">Tổng tiền</th>
                  </tr>
                </thead>
                <tbody>
                  {s.topDonors.map((d, i) => (
                    <tr key={`${d.donorName}-${i}`}>
                      <td>{d.donorName}</td>
                      <td>
                        {d.householdCode
                          ? `${d.householdCode} · ${d.apartmentNo}`
                          : "Ngoài tòa nhà"}
                      </td>
                      <td className="num">{d.donationCount ?? 0}</td>
                      <td className="num">
                        <strong>{money(d.totalAmount)}</strong>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </Panel>
      <Panel
        title="Biên bản giao nhận tiền ủng hộ"
        extra={
          canManage && (
            <button
              className="btn btn-primary btn-small"
              disabled={!canOfficial || Number(s.availableToHandover) <= 0}
              title={
                !hasDonations
                  ? "Đợt chưa có khoản đóng góp"
                  : !ended
                    ? "Đợt vận động chưa kết thúc"
                    : Number(s.availableToHandover) <= 0
                      ? "Đã giao nhận hết số tiền"
                      : undefined
              }
              onClick={() => setModal({ type: "create" })}
            >
              <FilePlus2 size={15} /> Lập biên bản chính thức
            </button>
          )
        }
      >
        {!hasDonations ? (
          <Alert tone="info">
            Đợt vận động chưa có khoản đóng góp nào nên không thể xuất biên bản
            giao nhận.
          </Alert>
        ) : !ended ? (
          <Alert tone="info">
            {s.warning ||
              "Đợt vận động chưa kết thúc, chỉ có thể xuất bản nháp biên bản giao nhận"}
            .
          </Alert>
        ) : null}
        {canManage && (
          <>
            <ExportButtons
              small
              formats={["PDF", "DOCX"]}
              prefix="Xuất bản nháp"
              disabled={!canDraft}
              title="Đợt chưa có khoản đóng góp"
              onExport={(format) =>
                donationReportApi.exportHandoverDraft(id, format)
              }
            />
            <HelpText>
              Bản nháp có watermark “BẢN NHÁP”, không lưu và không sinh mã biên
              bản.
            </HelpText>
          </>
        )}
        {handovers.error ? (
          <PageError error={handovers.error} retry={handovers.reload} />
        ) : handovers.loading ? (
          <LoadState />
        ) : !list.length ? (
          <EmptyState
            title="Chưa có biên bản giao nhận"
            description="Biên bản chính thức chỉ lập được khi đợt vận động đã kết thúc và có đóng góp."
          />
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Số biên bản</th>
                  <th>Ngày giao nhận</th>
                  <th className="num">Số tiền</th>
                  <th>Đơn vị nhận</th>
                  <th>Trạng thái</th>
                  <th>Người lập</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {list.map((h) => (
                  <tr key={h.id}>
                    <td>
                      <strong>{h.code}</strong>
                      <small className="cell-note">
                        {formatDateTime(h.createdAt)}
                      </small>
                    </td>
                    <td>{formatDate(h.handoverDate)}</td>
                    <td className="num">{money(h.amount)}</td>
                    <td>{h.receiverOrganization}</td>
                    <td>
                      <StatusBadge
                        tone={h.status === "ACTIVE" ? "green" : "slate"}
                      >
                        {handoverStatusLabel[h.status] || h.status}
                      </StatusBadge>
                    </td>
                    <td>{h.createdByName || "—"}</td>
                    <td>
                      <ExportButtons
                        small
                        formats={["PDF", "DOCX"]}
                        prefix="In"
                        onExport={(format) =>
                          donationReportApi.exportHandover(h.id, format)
                        }
                      />
                      {canManage && h.status === "ACTIVE" && (
                        <button
                          className="table-action text-button danger-text"
                          onClick={() =>
                            setModal({ type: "cancel", handover: h })
                          }
                        >
                          Hủy biên bản
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Panel>
      {modal?.type === "create" && (
        <HandoverForm
          campaignId={id}
          stats={s}
          user={user}
          onClose={() => setModal(null)}
          onSaved={(h) =>
            refresh(`Đã lập biên bản giao nhận ${h?.code || ""}.`)
          }
        />
      )}
      {modal?.type === "cancel" && (
        <CancelModal
          handover={modal.handover}
          onClose={() => setModal(null)}
          onSaved={() => refresh(`Đã hủy biên bản ${modal.handover.code}.`)}
        />
      )}
    </>
  );
}
