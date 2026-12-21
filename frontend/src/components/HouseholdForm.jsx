import React, { useEffect, useState } from "react";
import { apartmentApi, householdApi } from "../api/services";
import { validateHousehold } from "../utils/validation";
import { formatArea, todayLocal } from "../utils/format";
import { Alert, Field, Modal, SaveButton, SelectInput, TextInput } from "./UI";

const blank = {
  householdCode: "",
  apartmentId: "",
  head: {
    fullName: "",
    dateOfBirth: "",
    gender: "",
    identityNumber: "",
    phone: "",
  },
};

export default function HouseholdForm({ value, onClose, onSaved }) {
  const creating = !value;
  const [f, setF] = useState(() =>
    value
      ? {
          householdCode: value.householdCode || "",
          apartmentId: value.apartmentId != null ? String(value.apartmentId) : "",
          head: blank.head,
        }
      : structuredClone(blank),
  );
  const [apartments, setApartments] = useState([]);
  const [loadingApartments, setLoadingApartments] = useState(true);
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    const ctrl = new AbortController();
    setLoadingApartments(true);
    const params = { availableOnly: true, page: 1, size: 500 };
    if (value?.id) params.excludeHouseholdId = value.id;
    apartmentApi
      .list(params, { signal: ctrl.signal })
      .then((res) => {
        if (ctrl.signal.aborted) return;
        const list = res?.content || [];
        if (
          value?.apartmentId != null &&
          !list.some((a) => String(a.id) === String(value.apartmentId))
        ) {
          list.unshift({
            id: value.apartmentId,
            apartmentNo: value.apartmentNo,
            floor: value.floor,
            area: value.area,
          });
        }
        setApartments(list);
      })
      .catch((err) => {
        if (!ctrl.signal.aborted && err.name !== "AbortError") {
          setMessage(err.message || "Không thể tải danh sách căn hộ.");
        }
      })
      .finally(() => {
        if (!ctrl.signal.aborted) setLoadingApartments(false);
      });
    return () => ctrl.abort();
  }, [value?.id, value?.apartmentId, value?.apartmentNo, value?.floor, value?.area]);

  const set = (key, val) => {
    setF((p) => ({ ...p, [key]: val }));
    setErrors((p) => ({ ...p, [key]: undefined }));
  };

  const setHead = (key, val) => {
    setF((p) => ({ ...p, head: { ...p.head, [key]: val } }));
    setErrors((p) => ({ ...p, [`head.${key}`]: undefined }));
  };

  const selectedApartment = apartments.find(
    (a) => String(a.id) === String(f.apartmentId),
  );

  const submit = async (e) => {
    e.preventDefault();
    if (busy) return;
    const validation = validateHousehold(f, creating);
    setErrors(validation);
    setMessage("");
    if (Object.keys(validation).length) return;
    setBusy(true);
    const common = {
      householdCode: f.householdCode.trim().toUpperCase(),
      apartmentId: Number(f.apartmentId),
    };
    try {
      const data = creating
        ? await householdApi.create({
            ...common,
            head: {
              fullName: f.head.fullName.trim(),
              dateOfBirth: f.head.dateOfBirth,
              gender: f.head.gender || null,
              identityNumber: f.head.identityNumber.trim() || null,
              phone: f.head.phone.trim() || null,
            },
          })
        : await householdApi.update(value.id, common);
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
      title={
        creating ? "Thêm hộ gia đình" : `Chỉnh sửa hộ ${value.householdCode}`
      }
      onClose={onClose}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="household-form" />
        </>
      }
    >
      <form id="household-form" onSubmit={submit} noValidate>
        <p className="form-caption">Thông tin hộ gia đình</p>
        {message && <Alert>{message}</Alert>}
        <div className="form-grid">
          <Field
            label="Mã hộ khẩu"
            name="householdCode"
            error={errors.householdCode}
            required
          >
            <TextInput
              name="householdCode"
              value={f.householdCode}
              onChange={(e) => set("householdCode", e.target.value)}
              placeholder="H001"
            />
          </Field>
          <Field
            label="Căn hộ"
            name="apartmentId"
            error={errors.apartmentId}
            required
          >
            <SelectInput
              name="apartmentId"
              value={f.apartmentId}
              onChange={(e) => set("apartmentId", e.target.value)}
              disabled={loadingApartments}
            >
              <option value="">
                {loadingApartments
                  ? "Đang tải căn hộ trống..."
                  : apartments.length
                    ? "Chọn căn hộ"
                    : "Chưa có căn hộ trống"}
              </option>
              {apartments.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.apartmentNo}
                  {a.floor != null ? ` — Tầng ${a.floor}` : ""}
                  {a.area != null ? ` · ${formatArea(a.area)}` : ""}
                </option>
              ))}
            </SelectInput>
          </Field>
          {selectedApartment && (
            <div className="info-inline" style={{ gridColumn: "1 / -1" }}>
              Thông tin căn hộ đã chọn: <strong>{selectedApartment.apartmentNo}</strong>
              {" · "}Tầng {selectedApartment.floor ?? "—"}
              {" · "}Diện tích {formatArea(selectedApartment.area)}
            </div>
          )}
          {!loadingApartments && !apartments.length && (
            <p className="info-inline" style={{ gridColumn: "1 / -1" }}>
              Hiện chưa có căn hộ trống. Vui lòng tạo căn hộ mới trước khi thêm hộ gia đình.
            </p>
          )}
        </div>
        {creating && (
          <>
            <p className="form-caption form-section">
              Thông tin chủ hộ{" "}
              <span className="caption-helper">
                Tạo cùng hộ trong một lần lưu
              </span>
            </p>
            <div className="form-grid">
              <Field
                label="Họ và tên chủ hộ"
                name="head.fullName"
                error={errors["head.fullName"]}
                required
                wide
              >
                <TextInput
                  name="head.fullName"
                  value={f.head.fullName}
                  onChange={(e) => setHead("fullName", e.target.value)}
                  placeholder="Nguyễn Văn An"
                />
              </Field>
              <Field
                label="Ngày sinh"
                name="head.dateOfBirth"
                error={errors["head.dateOfBirth"]}
                required
              >
                <TextInput
                  name="head.dateOfBirth"
                  type="date"
                  value={f.head.dateOfBirth}
                  max={todayLocal()}
                  onChange={(e) => setHead("dateOfBirth", e.target.value)}
                />
              </Field>
              <Field
                label="Giới tính"
                name="head.gender"
                error={errors["head.gender"]}
              >
                <SelectInput
                  name="head.gender"
                  value={f.head.gender}
                  onChange={(e) => setHead("gender", e.target.value)}
                >
                  <option value="">Không xác định</option>
                  <option value="MALE">Nam</option>
                  <option value="FEMALE">Nữ</option>
                  <option value="OTHER">Khác</option>
                </SelectInput>
              </Field>
              <Field
                label="CCCD/CMND"
                name="head.identityNumber"
                error={errors["head.identityNumber"]}
              >
                <TextInput
                  name="head.identityNumber"
                  value={f.head.identityNumber}
                  onChange={(e) => setHead("identityNumber", e.target.value)}
                  placeholder="9 hoặc 12 chữ số"
                />
              </Field>
              <Field
                label="Số điện thoại"
                name="head.phone"
                error={errors["head.phone"]}
              >
                <TextInput
                  name="head.phone"
                  value={f.head.phone}
                  onChange={(e) => setHead("phone", e.target.value)}
                  placeholder="0901234567"
                />
              </Field>
            </div>
          </>
        )}
      </form>
    </Modal>
  );
}
