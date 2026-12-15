import React, { useState } from "react";
import { apartmentApi } from "../api/services";
import { validateApartment } from "../utils/validation";
import { Alert, Field, Modal, SaveButton, TextInput } from "./UI";

const blank = {
  apartmentNo: "",
  floor: "",
  area: "",
};

export default function ApartmentForm({ value, onClose, onSaved }) {
  const creating = !value;
  const [f, setF] = useState(() =>
    value
      ? {
          apartmentNo: value.apartmentNo || "",
          floor: value.floor ?? "",
          area: value.area ?? "",
        }
      : { ...blank },
  );
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);

  const set = (key, val) => {
    setF((p) => ({ ...p, [key]: val }));
    setErrors((p) => ({ ...p, [key]: undefined }));
  };

  const submit = async (e) => {
    e.preventDefault();
    if (busy) return;
    const validation = validateApartment(f);
    setErrors(validation);
    setMessage("");
    if (Object.keys(validation).length) return;

    setBusy(true);
    const payload = {
      apartmentNo: f.apartmentNo.trim().toUpperCase(),
      floor: f.floor === "" ? null : Number(f.floor),
      area: Number(f.area),
    };

    try {
      const data = creating
        ? await apartmentApi.create(payload)
        : await apartmentApi.update(value.id, payload);
      onSaved(data);
    } catch (err) {
      setErrors(err.fields || {});
      setMessage(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      busy={busy}
      title={creating ? "Thêm căn hộ" : `Chỉnh sửa căn hộ ${value.apartmentNo}`}
      onClose={onClose}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="apartment-form" />
        </>
      }
    >
      <form id="apartment-form" onSubmit={submit} noValidate>
        <p className="form-caption">Thông tin căn hộ</p>
        {message && <Alert>{message}</Alert>}
        <div className="form-grid">
          <Field
            label="Số căn hộ"
            name="apartmentNo"
            error={errors.apartmentNo}
            required
          >
            <TextInput
              name="apartmentNo"
              value={f.apartmentNo}
              onChange={(e) => set("apartmentNo", e.target.value)}
              placeholder="A101"
            />
          </Field>
          <Field label="Tầng" name="floor" error={errors.floor}>
            <TextInput
              name="floor"
              type="number"
              min="1"
              max="60"
              value={f.floor}
              onChange={(e) => set("floor", e.target.value)}
              placeholder="1"
            />
          </Field>
          <Field
            label="Diện tích (m²)"
            name="area"
            error={errors.area}
            required
          >
            <TextInput
              name="area"
              type="number"
              min="0.01"
              max="1000"
              step="0.01"
              value={f.area}
              onChange={(e) => set("area", e.target.value)}
              placeholder="75.50"
            />
          </Field>
        </div>
      </form>
    </Modal>
  );
}
