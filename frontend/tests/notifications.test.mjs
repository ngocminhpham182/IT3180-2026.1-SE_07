import test from "node:test";
import assert from "node:assert/strict";
import {
  bankConfigBody,
  broadcastBody,
  isSafeImageUrl,
  parseFloors,
  priorityFor,
  reasonText,
  validateBankConfig,
  validateBroadcast,
} from "../src/utils/notifications.js";
import {
  canBroadcast,
  canEditBankConfig,
  canSendBillingNotifications,
} from "../src/auth/permissions.js";

const form = (overrides = {}) => ({
  type: "UTILITY",
  priority: "NORMAL",
  title: " Lịch cắt nước ",
  content: " Tạm ngưng cấp nước từ 09:00. ",
  targetType: "ALL_HOUSEHOLDS",
  households: [],
  floors: "",
  ...overrides,
});

test("parseFloors accepts comma/space separated floors and removes duplicates", () => {
  assert.deepEqual(parseFloors("2, 3  5;2"), {
    floors: [2, 3, 5],
    invalid: false,
  });
  assert.deepEqual(parseFloors(""), { floors: [], invalid: false });
  assert.equal(parseFloors("2, tầng 3").invalid, true);
  assert.equal(parseFloors("1.5").invalid, true);
  assert.equal(parseFloors("999").invalid, true);
});

test("US26 AC3: empty title/content and missing targets are rejected per field", () => {
  assert.deepEqual(validateBroadcast(form()), {});
  const empty = validateBroadcast(form({ title: "  ", content: "" }));
  assert.ok(empty.title && empty.content);
  assert.ok(validateBroadcast(form({ title: "x".repeat(201) })).title);
  assert.ok(validateBroadcast(form({ content: "x".repeat(5001) })).content);
  assert.ok(validateBroadcast(form({ type: "FEE_NOTICE" })).type);
  assert.ok(
    validateBroadcast(form({ targetType: "HOUSEHOLD_GROUP" })).householdIds,
  );
  assert.ok(
    validateBroadcast(
      form({
        targetType: "SINGLE_HOUSEHOLD",
        households: [{ id: 1 }, { id: 2 }],
      }),
    ).householdIds,
  );
  assert.ok(validateBroadcast(form({ targetType: "BY_FLOOR" })).floors);
  assert.ok(
    validateBroadcast(form({ targetType: "BY_FLOOR", floors: "a" })).floors,
  );
  assert.deepEqual(
    validateBroadcast(form({ targetType: "BY_FLOOR", floors: "2,3" })),
    {},
  );
});

test("broadcastBody follows the contract for every target type", () => {
  assert.deepEqual(broadcastBody(form()), {
    type: "UTILITY",
    priority: "IMPORTANT",
    title: "Lịch cắt nước",
    content: "Tạm ngưng cấp nước từ 09:00.",
    targetType: "ALL_HOUSEHOLDS",
    householdIds: null,
    floors: null,
  });
  const group = broadcastBody(
    form({
      targetType: "HOUSEHOLD_GROUP",
      households: [{ id: 1 }, { id: 3 }],
      floors: "9",
    }),
  );
  assert.deepEqual(group.householdIds, [1, 3]);
  assert.equal(group.floors, null);
  const floor = broadcastBody(
    form({ targetType: "BY_FLOOR", floors: "2, 3", households: [{ id: 1 }] }),
  );
  assert.deepEqual(floor.floors, [2, 3]);
  assert.equal(floor.householdIds, null);
});

test("US27 AC4: only general notices may be NORMAL", () => {
  assert.equal(priorityFor("MAINTENANCE", "NORMAL"), "IMPORTANT");
  assert.equal(priorityFor("SECURITY"), "IMPORTANT");
  assert.equal(priorityFor("GENERAL"), "NORMAL");
  assert.equal(priorityFor("GENERAL", "IMPORTANT"), "IMPORTANT");
});

test("US21: bank config validation and QR image safety", () => {
  const config = {
    bankCode: " vcb ",
    bankName: "Vietcombank",
    accountNumber: "1029384756",
    accountHolder: "BAN QUAN TRI CHUNG CU BLUEMOON",
    qrImageUrl: "https://cdn.bluemoon.local/qr/bqt-static-qr.png",
  };
  assert.deepEqual(validateBankConfig(config), {});
  assert.equal(bankConfigBody(config).bankCode, "VCB");
  const empty = validateBankConfig({});
  assert.deepEqual(Object.keys(empty).sort(), [
    "accountHolder",
    "accountNumber",
    "bankCode",
    "bankName",
    "qrImageUrl",
  ]);
  assert.ok(
    validateBankConfig({ ...config, accountNumber: "12 34" }).accountNumber,
  );
  assert.ok(
    validateBankConfig({ ...config, qrImageUrl: "javascript:alert(1)" })
      .qrImageUrl,
  );
  assert.equal(isSafeImageUrl("data:image/png;base64,iVBORw0KGgo="), true);
  assert.equal(isSafeImageUrl("data:text/html;base64,PGI+"), false);
  assert.equal(isSafeImageUrl("ftp://host/qr.png"), false);
  assert.equal(isSafeImageUrl(null), false);
});

test("delivery reasons fall back from server detail to known codes", () => {
  assert.equal(reasonText({ reason: "X", detail: "Chi tiết" }), "Chi tiết");
  assert.match(reasonText({ failureReason: "MISSING_CONTACT" }), /liên hệ/);
  assert.equal(reasonText({ reason: "OTHER" }), "OTHER");
  assert.equal(reasonText({}), "—");
});

for (const role of ["BQT", "ACCOUNTANT", "RESIDENT", "AUTHORITY"])
  test("notification permissions: " + role, () => {
    assert.equal(
      canSendBillingNotifications([role]),
      ["BQT", "ACCOUNTANT"].includes(role),
    );
    assert.equal(canBroadcast([role]), role === "BQT");
    assert.equal(canEditBankConfig([role]), role === "BQT");
  });
