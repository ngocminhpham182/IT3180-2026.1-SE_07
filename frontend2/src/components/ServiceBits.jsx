import React, { useEffect, useState } from "react";
import {
  meRepairApi,
  meVehicleApi,
  repairApi,
  vehicleApi,
} from "../api/services";
import {
  Alert,
  Field,
  HelpText,
  Modal,
  SaveButton,
  SelectInput,
  StatusBadge,
  TextInput,
} from "./UI";
import {
  repairAttachmentError,
  repairBody,
  repairCategoryLabel,
  repairStatusLabel,
  repairStatusTone,
  validateRepair,
  validateVehicle,
  validateVehicleReview,
  vehicleBody,
  vehicleReviewBody,
  vehicleReviewChoices,
  vehicleReviewLabel,
  vehicleStatusLabel,
  vehicleStatusTone,
  vehicleTypeLabel,
} from "../utils/services";

export function RepairStatus({ status }) {
  return (
    <StatusBadge tone={repairStatusTone[status] || "muted"}>
      {repairStatusLabel[status] || status || "—"}
    </StatusBadge>
  );
}

export function VehicleStatus({ status }) {
  return (
    <StatusBadge tone={vehicleStatusTone[status] || "muted"}>
      {vehicleStatusLabel[status] || status || "—"}
    </StatusBadge>
  );
}

const optionList = (labels) =>
  Object.entries(labels).map(([v, l]) => (
    <option key={v} value={v}>
      {l}
    </option>
  ));

/** US-31 AC1/AC3: form gửi yêu cầu sửa chữa (mô tả, vị trí, thời điểm xảy ra). */
export function RepairForm({ onClose, onSaved }) {
  const [form, setForm] = useState({
    category: "",
    title: "",
    description: "",
    location: "",
    occurredAt: "",
    attachments: [],
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const [uploading, setUploading] = useState(false);
  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));
  async function addFiles(e) {
    const files = Array.from(e.target.files || []);
    e.target.value = "";
    let count = form.attachments.length;
    setErrors((x) => ({ ...x, attachmentIds: undefined }));
    setUploading(true);
    try {
      for (const file of files) {
        const problem = repairAttachmentError(file, count);
        if (problem) {
          setErrors((x) => ({
            ...x,
            attachmentIds: `${file.name}: ${problem}`,
          }));
          break;
        }
        const saved = await meRepairApi.uploadAttachment(file);
        count += 1;
        setForm((f) => ({ ...f, attachments: [...f.attachments, saved] }));
      }
    } catch (err) {
      setErrors((x) => ({
        ...x,
        attachmentIds: err.fields?.file || err.message,
      }));
    } finally {
      setUploading(false);
    }
  }
  async function submit(e) {
    e.preventDefault();
    const v = validateRepair(form);
    setErrors(v);
    setError(null);
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      onSaved(await meRepairApi.create(repairBody(form)));
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal
      title="Gửi yêu cầu sửa chữa"
      onClose={onClose}
      busy={busy}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy || uploading} form="repair-form">
            Gửi yêu cầu
          </SaveButton>
        </>
      }
    >
      <form id="repair-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <div className="form-grid">
          <Field
            label="Hạng mục"
            name="category"
            required
            error={errors.category}
          >
            <SelectInput
              name="category"
              value={form.category}
              onChange={(e) => set("category", e.target.value)}
            >
              <option value="">— Chọn hạng mục —</option>
              {optionList(repairCategoryLabel)}
            </SelectInput>
          </Field>
          <Field
            label="Thời điểm xảy ra"
            name="occurredAt"
            error={errors.occurredAt}
          >
            <input
              id="occurredAt"
              name="occurredAt"
              type="datetime-local"
              aria-invalid={Boolean(errors.occurredAt)}
              className={errors.occurredAt ? "invalid" : ""}
              value={form.occurredAt}
              onChange={(e) => set("occurredAt", e.target.value)}
            />
          </Field>
          <Field
            label="Vị trí xảy ra sự cố"
            name="location"
            required
            wide
            error={errors.location}
          >
            <TextInput
              name="location"
              maxLength={200}
              placeholder="Ví dụ: nhà tắm căn A101, hành lang tầng 3"
              value={form.location}
              onChange={(e) => set("location", e.target.value)}
            />
          </Field>
          <Field label="Tiêu đề" name="title" wide error={errors.title}>
            <TextInput
              name="title"
              maxLength={200}
              value={form.title}
              onChange={(e) => set("title", e.target.value)}
            />
          </Field>
          <Field
            label="Mô tả sự cố"
            name="description"
            required
            wide
            error={errors.description}
          >
            <textarea
              id="description"
              name="description"
              rows={5}
              maxLength={5000}
              aria-invalid={Boolean(errors.description)}
              className={errors.description ? "invalid" : ""}
              value={form.description}
              onChange={(e) => set("description", e.target.value)}
            />
          </Field>
          <Field
            label="Ảnh sự cố"
            name="attachments"
            wide
            error={errors.attachmentIds}
          >
            <input
              id="attachments"
              name="attachments"
              type="file"
              accept="image/jpeg,image/png,image/webp"
              multiple
              disabled={uploading || busy || form.attachments.length >= 5}
              onChange={addFiles}
            />
            {uploading && <span className="muted">Đang tải ảnh lên…</span>}
            {form.attachments.length > 0 && (
              <ul className="attachment-list">
                {form.attachments.map((a) => (
                  <li key={a.id}>
                    <span>{a.fileName}</span>
                    <button
                      type="button"
                      className="btn btn-ghost btn-small"
                      aria-label={`Bỏ ảnh ${a.fileName}`}
                      onClick={() =>
                        set(
                          "attachments",
                          form.attachments.filter((x) => x.id !== a.id),
                        )
                      }
                    >
                      Bỏ
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </Field>
        </div>
        <HelpText>
          Tối đa 5 ảnh JPG, PNG hoặc WEBP, mỗi ảnh không quá 5 MB. Yêu cầu được
          gửi tới Ban quản trị. Bạn sẽ nhận thông báo mỗi khi trạng thái xử lý
          thay đổi.
        </HelpText>
      </form>
    </Modal>
  );
}

/** Ảnh đính kèm của yêu cầu sửa chữa: tải bằng token rồi hiển thị qua object URL. */
export function RepairAttachment({ attachment, management = false }) {
  const [src, setSrc] = useState("");
  const [failed, setFailed] = useState(false);
  useEffect(() => {
    let url = "";
    let alive = true;
    (management ? repairApi : meRepairApi)
      .attachmentBlob(attachment.id)
      .then((blob) => {
        if (!alive) return;
        url = URL.createObjectURL(blob);
        setSrc(url);
      })
      .catch(() => alive && setFailed(true));
    return () => {
      alive = false;
      if (url) URL.revokeObjectURL(url);
    };
  }, [attachment.id, management]);
  if (failed)
    return <span className="muted">Không tải được {attachment.fileName}</span>;
  if (!src) return <span className="muted">Đang tải ảnh…</span>;
  return (
    <a href={src} target="_blank" rel="noreferrer" title={attachment.fileName}>
      <img className="attachment-thumb" src={src} alt={attachment.fileName} />
    </a>
  );
}

/** US-30 AC2/AC4: form đăng ký gửi xe; đăng ký chờ Ban quản trị xác nhận. */
export function VehicleForm({ onClose, onSaved }) {
  const [form, setForm] = useState({
    vehicleType: "",
    licensePlate: "",
    brand: "",
    color: "",
    note: "",
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));
  async function submit(e) {
    e.preventDefault();
    const v = validateVehicle(form);
    setErrors(v);
    setError(null);
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      onSaved(await meVehicleApi.register(vehicleBody(form)));
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal
      title="Đăng ký gửi xe"
      onClose={onClose}
      busy={busy}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="vehicle-form">
            Gửi đăng ký
          </SaveButton>
        </>
      }
    >
      <form id="vehicle-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <div className="form-grid">
          <Field
            label="Loại xe"
            name="vehicleType"
            required
            error={errors.vehicleType}
          >
            <SelectInput
              name="vehicleType"
              value={form.vehicleType}
              onChange={(e) => set("vehicleType", e.target.value)}
            >
              <option value="">— Chọn loại xe —</option>
              {optionList(vehicleTypeLabel)}
            </SelectInput>
          </Field>
          <Field
            label="Biển số"
            name="licensePlate"
            required={form.vehicleType !== "BICYCLE"}
            error={errors.licensePlate}
          >
            <TextInput
              name="licensePlate"
              maxLength={20}
              placeholder="Ví dụ: 29A1-123.45"
              value={form.licensePlate}
              onChange={(e) => set("licensePlate", e.target.value)}
            />
          </Field>
          <Field label="Nhãn hiệu" name="brand" error={errors.brand}>
            <TextInput
              name="brand"
              maxLength={100}
              value={form.brand}
              onChange={(e) => set("brand", e.target.value)}
            />
          </Field>
          <Field label="Màu xe" name="color" error={errors.color}>
            <TextInput
              name="color"
              maxLength={50}
              value={form.color}
              onChange={(e) => set("color", e.target.value)}
            />
          </Field>
          <Field label="Ghi chú" name="note" wide error={errors.note}>
            <TextInput
              name="note"
              maxLength={500}
              value={form.note}
              onChange={(e) => set("note", e.target.value)}
            />
          </Field>
        </div>
        <HelpText>
          Đăng ký ở trạng thái chờ duyệt. Phí gửi xe chỉ được tính sau khi Ban
          quản trị xác nhận.
        </HelpText>
      </form>
    </Modal>
  );
}

/** US-30 AC4: Ban quản trị / Kế toán duyệt (xếp chỗ), từ chối hoặc ngừng gửi xe. */
export function VehicleReviewModal({ vehicle, onClose, onSaved }) {
  const choices = vehicleReviewChoices(vehicle.status);
  const [form, setForm] = useState({
    status: choices[0] || "",
    parkingSlot: vehicle.parkingSlot || "",
    reason: "",
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));
  async function submit(e) {
    e.preventDefault();
    const v = validateVehicleReview(form);
    setErrors(v);
    setError(null);
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      onSaved(await vehicleApi.review(vehicle.id, vehicleReviewBody(form)));
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal
      title={`Xử lý đăng ký gửi xe ${vehicle.licensePlate || vehicleTypeLabel[vehicle.vehicleType] || ""}`}
      onClose={onClose}
      busy={busy}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="vehicle-review-form">
            Xác nhận
          </SaveButton>
        </>
      }
    >
      <form id="vehicle-review-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <div className="form-grid">
          <Field label="Thao tác" name="status" required error={errors.status}>
            <SelectInput
              name="status"
              value={form.status}
              onChange={(e) => set("status", e.target.value)}
            >
              {choices.map((s) => (
                <option key={s} value={s}>
                  {vehicleReviewLabel(vehicle.status, s)}
                </option>
              ))}
            </SelectInput>
          </Field>
          {form.status === "ACTIVE" && (
            <Field
              label="Chỗ để xe"
              name="parkingSlot"
              error={errors.parkingSlot}
            >
              <TextInput
                name="parkingSlot"
                maxLength={30}
                placeholder="Ví dụ: B1-012"
                value={form.parkingSlot}
                onChange={(e) => set("parkingSlot", e.target.value)}
              />
            </Field>
          )}
          {form.status !== "ACTIVE" && (
            <Field
              label="Lý do"
              name="reason"
              wide
              required={form.status === "REJECTED"}
              error={errors.reason}
            >
              <TextInput
                name="reason"
                maxLength={500}
                value={form.reason}
                onChange={(e) => set("reason", e.target.value)}
              />
            </Field>
          )}
        </div>
      </form>
    </Modal>
  );
}
