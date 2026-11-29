import React, { useEffect, useState } from "react";
import { donationApi, householdApi } from "../api/services";
import HouseholdPicker from "./HouseholdPicker";
import { Alert, Field, Modal, SaveButton, SelectInput, TextInput } from "./UI";
import { donationBody, parseMoney, validateDonation } from "../utils/finance";
import { money, vietnamToday } from "../utils/supplement";

/** US-18 AC2–AC5: Ghi nhận một khoản đóng góp tự nguyện (BQT, Kế toán). */
export default function DonationForm({
  campaign,
  onClose,
  onSaved,
  onCampaignClosed,
}) {
  const [f, setF] = useState({
    fromHousehold: true,
    householdId: "",
    residentId: "",
    donorName: "",
    amount: "",
    donationDate: vietnamToday(),
    note: "",
  });
  const [house, setHouse] = useState(null);
  const [members, setMembers] = useState([]);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (patch) => {
    setF((x) => ({ ...x, ...patch }));
    setErrors((x) => ({
      ...x,
      ...Object.fromEntries(Object.keys(patch).map((k) => [k, undefined])),
    }));
  };
  // Nạp thành viên của hộ để chọn đích danh người đóng góp (không bắt buộc).
  useEffect(() => {
    setMembers([]);
    if (!f.householdId) return undefined;
    let active = true;
    householdApi
      .residents(f.householdId)
      .then((list) => {
        if (active) setMembers(Array.isArray(list) ? list : []);
      })
      .catch(() => {
        if (active) setMembers([]);
      });
    return () => {
      active = false;
    };
  }, [f.householdId]);
  const houseLabel = (h) =>
    h ? `Hộ ${h.head?.fullName || h.householdCode} (căn ${h.apartmentNo})` : "";
  async function submit(e) {
    e.preventDefault();
    if (busy) return;
    const invalid = validateDonation(f);
    setErrors(invalid);
    if (Object.keys(invalid).length) return;
    setBusy(true);
    setError(null);
    try {
      onSaved(await donationApi.record(campaign.id, donationBody(f)));
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
      if (err.code === "CAMPAIGN_CLOSED") onCampaignClosed?.(err.details);
    } finally {
      setBusy(false);
    }
  }
  const amount = parseMoney(f.amount);
  return (
    <Modal
      title="Ghi nhận đóng góp"
      onClose={onClose}
      busy={busy}
      maxWidth={720}
      footer={
        <SaveButton busy={busy} form="donation-form">
          Ghi nhận đóng góp
        </SaveButton>
      }
    >
      <form id="donation-form" noValidate onSubmit={submit}>
        <p className="confirm-text">
          Đợt: <strong>{campaign.title}</strong>
        </p>
        <Alert>{error?.message}</Alert>
        <fieldset className="form-fields" disabled={busy}>
          <div className="form-grid">
            <div className="field field-wide">
              <label className="checkline">
                <input
                  type="checkbox"
                  checked={f.fromHousehold}
                  onChange={(e) => {
                    set({
                      fromHousehold: e.target.checked,
                      householdId: "",
                      residentId: "",
                    });
                    setHouse(null);
                  }}
                />
                Người đóng góp là hộ/cư dân trong tòa nhà
              </label>
            </div>
            {f.fromHousehold && (
              <>
                <HouseholdPicker
                  name="donationHouseholdId"
                  label="Hộ đóng góp"
                  value={f.householdId}
                  error={errors.householdId}
                  onChange={(id, h) => {
                    const prevAuto = houseLabel(house);
                    setHouse(h || null);
                    set({
                      householdId: id,
                      residentId: "",
                      // Tự điền tên khi người dùng chưa nhập tay.
                      ...(!f.donorName || f.donorName === prevAuto
                        ? { donorName: houseLabel(h) }
                        : {}),
                    });
                  }}
                />
                {members.length > 0 && (
                  <Field
                    name="donationResident"
                    label="Cư dân đóng góp (không bắt buộc)"
                    wide
                  >
                    <SelectInput
                      name="donationResident"
                      value={f.residentId}
                      onChange={(e) => {
                        const r = members.find(
                          (m) => String(m.id) === e.target.value,
                        );
                        set({
                          residentId: e.target.value,
                          donorName: r ? r.fullName : houseLabel(house),
                        });
                      }}
                    >
                      <option value="">Cả hộ đóng góp</option>
                      {members.map((m) => (
                        <option key={m.id} value={m.id}>
                          {m.fullName}
                          {m.isHead ? " (chủ hộ)" : ""}
                        </option>
                      ))}
                    </SelectInput>
                  </Field>
                )}
              </>
            )}
            <Field
              name="donorName"
              label="Tên người / hộ đóng góp"
              required
              error={errors.donorName}
              wide
              note={
                f.fromHousehold
                  ? undefined
                  : "Ví dụ: nhà hảo tâm ngoài tòa nhà."
              }
            >
              <TextInput
                name="donorName"
                value={f.donorName}
                maxLength={150}
                onChange={(e) => set({ donorName: e.target.value })}
              />
            </Field>
            <Field
              name="donationAmount"
              label="Số tiền (VND)"
              required
              error={errors.amount}
              note={
                Number.isFinite(amount) && amount > 0
                  ? money(amount)
                  : undefined
              }
            >
              <TextInput
                name="donationAmount"
                inputMode="numeric"
                value={f.amount}
                onChange={(e) => set({ amount: e.target.value })}
              />
            </Field>
            <Field
              name="donationDate"
              label="Ngày đóng góp"
              required
              error={errors.donationDate}
            >
              <TextInput
                name="donationDate"
                type="date"
                max={vietnamToday()}
                value={f.donationDate}
                onChange={(e) => set({ donationDate: e.target.value })}
              />
            </Field>
            <Field name="donationNote" label="Ghi chú" error={errors.note} wide>
              <TextInput
                name="donationNote"
                value={f.note}
                maxLength={500}
                onChange={(e) => set({ note: e.target.value })}
              />
            </Field>
          </div>
        </fieldset>
      </form>
    </Modal>
  );
}
