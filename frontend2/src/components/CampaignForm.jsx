import React, { useState } from "react";
import { donationApi } from "../api/services";
import { Alert, Field, Modal, SaveButton, TextInput } from "./UI";
import { campaignBody, validateCampaign } from "../utils/finance";
import { vietnamToday } from "../utils/supplement";

/** US-18 AC1/AC3: Tạo hoặc cập nhật đợt vận động đóng góp tự nguyện (BQT). */
export default function CampaignForm({ value, onClose, onSaved }) {
  const editing = Boolean(value);
  const [f, setF] = useState({
    code: value?.code || "",
    title: value?.title || "",
    description: value?.description || "",
    targetAmount: value?.targetAmount ? String(value.targetAmount) : "",
    startDate: value?.startDate || vietnamToday(),
    endDate: value?.endDate || "",
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k, v) => {
    setF({ ...f, [k]: v });
    setErrors({ ...errors, [k]: undefined });
  };
  async function submit(e) {
    e.preventDefault();
    if (busy) return;
    const invalid = validateCampaign(f, editing);
    setErrors(invalid);
    if (Object.keys(invalid).length) return;
    setBusy(true);
    setError(null);
    try {
      const body = campaignBody(f, editing);
      onSaved(
        editing
          ? await donationApi.update(value.id, body)
          : await donationApi.create(body),
      );
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal
      title={editing ? "Cập nhật đợt vận động" : "Tạo đợt vận động đóng góp"}
      onClose={onClose}
      busy={busy}
      footer={
        <SaveButton busy={busy} form="campaign-form">
          {editing ? "Lưu thay đổi" : "Tạo đợt vận động"}
        </SaveButton>
      }
    >
      <form id="campaign-form" noValidate onSubmit={submit}>
        <Alert>{error?.message}</Alert>
        <fieldset className="form-fields" disabled={busy}>
          <div className="form-grid">
            <Field
              name="campaignCode"
              label="Mã đợt"
              required={!editing}
              error={errors.code}
              note={
                editing
                  ? "Không thể thay đổi mã đợt sau khi tạo."
                  : "Ví dụ: QUY_VI_NGUOI_NGHEO_2026"
              }
            >
              <TextInput
                name="campaignCode"
                value={f.code}
                disabled={editing}
                maxLength={30}
                onChange={(e) => set("code", e.target.value.toUpperCase())}
              />
            </Field>
            <Field
              name="campaignTarget"
              label="Mục tiêu (VND)"
              error={errors.targetAmount}
              note="Để trống nếu không đặt mục tiêu."
            >
              <TextInput
                name="campaignTarget"
                inputMode="numeric"
                value={f.targetAmount}
                onChange={(e) => set("targetAmount", e.target.value)}
              />
            </Field>
            <Field
              name="campaignTitle"
              label="Tên đợt vận động"
              required
              error={errors.title}
              wide
            >
              <TextInput
                name="campaignTitle"
                value={f.title}
                maxLength={200}
                onChange={(e) => set("title", e.target.value)}
              />
            </Field>
            <Field
              name="campaignStart"
              label="Ngày bắt đầu"
              required
              error={errors.startDate}
            >
              <TextInput
                name="campaignStart"
                type="date"
                value={f.startDate}
                onChange={(e) => set("startDate", e.target.value)}
              />
            </Field>
            <Field
              name="campaignEnd"
              label="Ngày kết thúc"
              required
              error={errors.endDate}
            >
              <TextInput
                name="campaignEnd"
                type="date"
                min={f.startDate || undefined}
                value={f.endDate}
                onChange={(e) => set("endDate", e.target.value)}
              />
            </Field>
            <Field
              name="campaignDescription"
              label="Mô tả"
              error={errors.description}
              wide
            >
              <textarea
                id="campaignDescription"
                name="campaignDescription"
                rows={4}
                maxLength={2000}
                value={f.description}
                onChange={(e) => set("description", e.target.value)}
              />
            </Field>
          </div>
        </fieldset>
        <p className="info-inline">
          Đợt vận động là khoản tự nguyện: hộ không tham gia sẽ không phát sinh
          công nợ.
        </p>
      </form>
    </Modal>
  );
}
