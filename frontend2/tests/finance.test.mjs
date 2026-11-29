import test from "node:test";
import assert from "node:assert/strict";
import {
  campaignAcceptsDonations,
  campaignBody,
  cashPaymentBody,
  outstandingOf,
  parseMoney,
  percent,
  validateCampaign,
  validateCashPayment,
  validateDonation,
} from "../src/utils/finance.js";
import {
  canCollectPayment,
  canManageCampaigns,
  canViewCampaigns,
  isAuthority,
} from "../src/auth/permissions.js";

const items = [
  { receivableId: 101, amountDue: 420000, paidAmount: 0, version: 3 },
  { receivableId: 102, amountDue: 500000, paidAmount: 300000, version: 1 },
];
const today = "2026-11-23";

test("parseMoney accepts VND separators and rejects decimals/negatives", () => {
  assert.equal(parseMoney("420.000"), 420000);
  assert.equal(parseMoney("1 200 000"), 1200000);
  assert.ok(Number.isNaN(parseMoney("-5")));
  assert.ok(Number.isNaN(parseMoney("abc")));
  assert.ok(Number.isNaN(parseMoney("")));
});

test("outstanding = amountDue - paidAmount, never negative (US-17 AC5)", () => {
  assert.equal(outstandingOf(items[1]), 200000);
  assert.equal(outstandingOf({ outstandingAmount: 0, amountDue: 9 }), 0);
  assert.equal(outstandingOf({ amountDue: 100, paidAmount: 150 }), 0);
  assert.equal(percent(25, 100), 25);
  assert.equal(percent(5, 0), 0);
  assert.equal(percent(150, 100), 100);
});

test("US-15 cash payment validation: amount > 0 and ≤ outstanding, date not in future", () => {
  const base = { householdId: "1", paymentDate: today, note: "" };
  assert.ok(
    validateCashPayment({ ...base, selection: {} }, items, today).items,
  );
  assert.ok(
    validateCashPayment({ ...base, selection: { 101: "0" } }, items, today)[
      "amount-101"
    ],
  );
  assert.ok(
    validateCashPayment(
      { ...base, selection: { 102: "200001" } },
      items,
      today,
    )["amount-102"],
  );
  assert.ok(
    validateCashPayment(
      { ...base, paymentDate: "2026-11-24", selection: { 101: "1" } },
      items,
      today,
    ).paymentDate,
  );
  assert.deepEqual(
    validateCashPayment(
      { ...base, selection: { 101: "420.000", 102: "200000" } },
      items,
      today,
    ),
    {},
  );
});

test("US-15 body sends expectedVersion from the loaded receivable (AC5)", () => {
  const body = cashPaymentBody(
    {
      householdId: "1",
      paymentDate: today,
      note: "  quầy ",
      selection: { 101: "420.000", 102: "100000" },
    },
    items,
  );
  assert.deepEqual(body, {
    householdId: 1,
    paymentDate: today,
    note: "quầy",
    items: [
      { receivableId: 101, amount: 420000, expectedVersion: 3 },
      { receivableId: 102, amount: 100000, expectedVersion: 1 },
    ],
  });
});

test("US-18 campaign validation: code format, title, end ≥ start (AC3)", () => {
  const ok = {
    code: "BAO_SO_3",
    title: "Ủng hộ bão",
    description: "",
    targetAmount: "",
    startDate: "2026-11-20",
    endDate: "2026-12-20",
  };
  assert.deepEqual(validateCampaign(ok), {});
  assert.ok(validateCampaign({ ...ok, code: "bad code" }).code);
  assert.ok(validateCampaign({ ...ok, title: "  " }).title);
  assert.equal(
    validateCampaign({ ...ok, endDate: "2026-11-19" }).endDate,
    "Ngày kết thúc không được sớm hơn ngày bắt đầu.",
  );
  assert.ok(validateCampaign({ ...ok, targetAmount: "-1" }).targetAmount);
  // Không kiểm tra/gửi mã khi sửa.
  assert.deepEqual(validateCampaign({ ...ok, code: "" }, true), {});
  assert.equal(campaignBody({ ...ok, code: "" }, true).code, undefined);
  assert.equal(campaignBody(ok).targetAmount, 0);
});

test("US-18 donation validation and closed-campaign rule (AC2, AC4)", () => {
  const f = {
    fromHousehold: false,
    donorName: "Nhà hảo tâm",
    amount: "500000",
    donationDate: today,
    note: "",
  };
  assert.deepEqual(validateDonation(f, today), {});
  assert.ok(validateDonation({ ...f, amount: "0" }, today).amount);
  assert.ok(validateDonation({ ...f, donorName: "" }, today).donorName);
  assert.ok(
    validateDonation({ ...f, fromHousehold: true, householdId: "" }, today)
      .householdId,
  );
  const open = { status: "OPEN", endDate: "2026-12-20" };
  assert.equal(campaignAcceptsDonations(open, today), true);
  assert.equal(campaignAcceptsDonations(open, "2026-12-21"), false);
  assert.equal(
    campaignAcceptsDonations({ ...open, status: "CLOSED" }, today),
    false,
  );
});

test("Sprint 2 permission helpers follow the contract matrix", () => {
  assert.equal(isAuthority(["AUTHORITY"]), true);
  assert.equal(canCollectPayment(["ACCOUNTANT"]), true);
  assert.equal(canCollectPayment(["RESIDENT"]), false);
  assert.equal(canManageCampaigns(["ACCOUNTANT"]), false);
  assert.equal(canViewCampaigns(["RESIDENT"]), true);
  assert.equal(canViewCampaigns(["AUTHORITY"]), false);
});
