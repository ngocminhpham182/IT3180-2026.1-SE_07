import { describe, expect, it, vi } from "vitest";
import { fireEvent, screen, waitFor, within } from "@testing-library/react";
import { account, app, fail, fill, ok, page, server, writes } from "./helpers";
import { buildMenu } from "../src/components/navigation";
import {
  normalizePlate,
  repairBody,
  repairTransitions,
  validateRepair,
  validateVehicle,
  validateVehicleReview,
  vehicleReviewBody,
  vehicleTransitions,
} from "../src/utils/services";

const residentUser = { ...account, roles: ["RESIDENT"], residentId: 2 };
const accountantUser = { ...account, roles: ["ACCOUNTANT"] };
const repair = {
  id: 7,
  code: "SC-202612-0007",
  category: "WATER",
  title: "Rò nước trần nhà",
  location: "Nhà tắm căn A101",
  status: "NEW",
  descriptionPreview: "Trần nhà tắm bị thấm",
  description: "Trần nhà tắm bị thấm",
  sender: {
    fullName: "Nguyễn Bình",
    household: { householdCode: "H001", apartmentNo: "A101" },
  },
  createdAt: "2026-12-19T03:00:00Z",
  history: [
    {
      id: 1,
      fromStatus: null,
      toStatus: "NEW",
      changedByName: "Nguyễn Bình",
      changedAt: "2026-12-19T03:00:00Z",
    },
  ],
};
const vehicle = {
  id: 3,
  vehicleType: "MOTORBIKE",
  licensePlate: "29A1-123.45",
  brand: "Honda",
  status: "PENDING",
  monthlyFee: 70000,
  parkingSlot: null,
  household: { householdCode: "H001", apartmentNo: "A101" },
  requestedByName: "Nguyễn Bình",
  createdAt: "2026-12-19T03:00:00Z",
};
const links = (roles) =>
  buildMenu(roles).flatMap((g) => g.items.map((i) => i.to));

describe("quy tắc sửa chữa và gửi xe", () => {
  it("menu chỉ hiện đúng mục theo vai trò", () => {
    expect(links(["RESIDENT"])).toEqual(
      expect.arrayContaining(["/sua-chua", "/gui-xe"]),
    );
    expect(links(["RESIDENT"])).not.toContain("/quan-ly-sua-chua");
    for (const role of ["BQT", "ACCOUNTANT"]) {
      expect(links([role])).toEqual(
        expect.arrayContaining(["/quan-ly-sua-chua", "/quan-ly-gui-xe"]),
      );
      expect(links([role])).not.toContain("/sua-chua");
    }
    expect(links(["AUTHORITY"]).join(" ")).not.toMatch(/sua-chua|gui-xe/);
  });

  it("kiểm tra form yêu cầu sửa chữa", () => {
    expect(validateRepair({})).toMatchObject({
      category: expect.any(String),
      description: expect.any(String),
      location: expect.any(String),
    });
    const now = new Date("2026-12-19T10:00:00");
    const form = {
      category: "WATER",
      description: " Hỏng vòi ",
      location: " A101 ",
      occurredAt: "2026-12-19T09:30",
    };
    expect(validateRepair(form, now)).toEqual({});
    expect(
      validateRepair({ ...form, occurredAt: "2026-12-20T09:30" }, now),
    ).toHaveProperty("occurredAt");
    expect(repairBody(form)).toMatchObject({
      description: "Hỏng vòi",
      location: "A101",
      occurredAt: "2026-12-19T09:30:00",
      title: null,
    });
  });

  it("trạng thái kết thúc không chuyển tiếp được", () => {
    expect(repairTransitions("NEW")).toEqual([
      "IN_PROGRESS",
      "DONE",
      "REJECTED",
    ]);
    expect(repairTransitions("DONE")).toEqual([]);
    expect(vehicleTransitions("ACTIVE")).toEqual(["CANCELLED"]);
    expect(vehicleTransitions("REJECTED")).toEqual([]);
  });

  it("kiểm tra form gửi xe và duyệt", () => {
    expect(normalizePlate(" 29a1 - 123.45 ")).toBe("29A1-123.45");
    expect(validateVehicle({})).toHaveProperty("vehicleType");
    expect(validateVehicle({ vehicleType: "CAR" })).toHaveProperty(
      "licensePlate",
    );
    expect(validateVehicle({ vehicleType: "BICYCLE" })).toEqual({});
    expect(
      validateVehicle({ vehicleType: "CAR", licensePlate: "30@" }),
    ).toHaveProperty("licensePlate");
    expect(validateVehicleReview({ status: "REJECTED" })).toHaveProperty(
      "reason",
    );
    expect(
      vehicleReviewBody({ status: "REJECTED", parkingSlot: "B1", reason: "x" }),
    ).toEqual({ status: "REJECTED", parkingSlot: null, reason: "x" });
  });
});

describe("yêu cầu sửa chữa", () => {
  it("cư dân gửi yêu cầu: thiếu mô tả bị chặn, đủ thì gọi API", async () => {
    const fetcher = server((path, method, body) => {
      if (path === "/me/repair-requests" && method === "GET")
        return ok(page([]));
      if (path === "/me/repair-requests" && method === "POST")
        return ok({ ...repair, ...body }, 201);
      return undefined;
    }, residentUser);
    app("/sua-chua");
    fireEvent.click(await screen.findByRole("button", { name: /Gửi yêu cầu/ }));
    const dialog = await screen.findByRole("dialog");
    fireEvent.click(
      within(dialog).getByRole("button", { name: "Gửi yêu cầu" }),
    );
    expect(
      await within(dialog).findByText("Mô tả sự cố không được để trống"),
    ).toBeInTheDocument();
    expect(writes(fetcher)).toHaveLength(0);

    fill(/Hạng mục/, "WATER");
    fill(/Vị trí xảy ra sự cố/, "Nhà tắm căn A101");
    fill(/Mô tả sự cố/, "Trần nhà tắm bị thấm");
    fireEvent.click(
      within(dialog).getByRole("button", { name: "Gửi yêu cầu" }),
    );
    expect(
      await screen.findByText(/Gửi yêu cầu sửa chữa thành công \(mã SC-/),
    ).toBeInTheDocument();
    const [, options] = writes(fetcher)[0];
    expect(JSON.parse(options.body)).toMatchObject({
      category: "WATER",
      location: "Nhà tắm căn A101",
      description: "Trần nhà tắm bị thấm",
    });
  });

  it("kế toán đổi trạng thái, cư dân không có nút đổi", async () => {
    const fetcher = server((path, method, body) => {
      if (path === "/repair-requests/7" && method === "GET") return ok(repair);
      if (path === "/me/repair-requests/7") return ok(repair);
      if (path === "/repair-requests/7/status")
        return ok({ ...repair, status: body.status });
      return undefined;
    }, accountantUser);
    const view = app("/quan-ly-sua-chua/7");
    fireEvent.click(
      await screen.findByRole("button", { name: "Đổi trạng thái" }),
    );
    const dialog = await screen.findByRole("dialog");
    fill(/Trạng thái mới/, "REJECTED");
    fireEvent.click(within(dialog).getByRole("button", { name: "Cập nhật" }));
    expect(
      await within(dialog).findByText("Vui lòng nhập lý do từ chối"),
    ).toBeInTheDocument();
    fill(/Trạng thái mới/, "IN_PROGRESS");
    fireEvent.click(within(dialog).getByRole("button", { name: "Cập nhật" }));
    expect(
      await screen.findByText("Đã cập nhật trạng thái xử lý."),
    ).toBeInTheDocument();
    expect(JSON.parse(writes(fetcher)[0][1].body)).toEqual({
      status: "IN_PROGRESS",
      note: null,
    });
    view.unmount();

    server(
      (path) => (path === "/me/repair-requests/7" ? ok(repair) : undefined),
      residentUser,
    );
    app("/sua-chua/7");
    expect(
      await screen.findByRole("heading", { name: "Rò nước trần nhà" }),
    ).toBeInTheDocument();
    expect(
      screen.queryByRole("button", { name: "Đổi trạng thái" }),
    ).not.toBeInTheDocument();
  });

  it("cư dân bị chặn ở trang quản lý", async () => {
    server(() => undefined, residentUser);
    app("/quan-ly-sua-chua");
    expect(
      await screen.findByText("Không có quyền truy cập"),
    ).toBeInTheDocument();
  });
});

describe("đăng ký gửi xe", () => {
  it("cư dân xem phí, đăng ký xe và thấy lỗi trùng biển số", async () => {
    let duplicate = true;
    const fetcher = server((path, method) => {
      if (path === "/me/vehicles" && method === "GET")
        return ok({
          vehicles: [{ ...vehicle, status: "ACTIVE", parkingSlot: "B1-012" }],
          rates: { MOTORBIKE: 70000, CAR: null, BICYCLE: null },
          monthlyFeeTotal: 70000,
        });
      if (path === "/me/vehicles" && method === "POST") {
        if (duplicate) {
          duplicate = false;
          return fail("DUPLICATE", 409, {
            licensePlate: "Biển số này đã được đăng ký gửi xe",
          });
        }
        return ok({ ...vehicle, id: 4 }, 201);
      }
      return undefined;
    }, residentUser);
    app("/gui-xe");
    expect(await screen.findByText("B1-012")).toBeInTheDocument();
    expect(screen.getByText("1 xe đang gửi · 0 chờ duyệt")).toBeInTheDocument();
    expect(screen.getAllByText("Chưa cấu hình")).toHaveLength(2);

    fireEvent.click(screen.getByRole("button", { name: /Đăng ký gửi xe/ }));
    const dialog = await screen.findByRole("dialog");
    fireEvent.click(
      within(dialog).getByRole("button", { name: "Gửi đăng ký" }),
    );
    expect(
      await within(dialog).findByText("Vui lòng chọn loại xe"),
    ).toBeInTheDocument();
    expect(writes(fetcher)).toHaveLength(0);

    fill(/Loại xe/, "MOTORBIKE");
    fill(/Biển số/, "30b2 678.90");
    fireEvent.click(
      within(dialog).getByRole("button", { name: "Gửi đăng ký" }),
    );
    expect(
      await within(dialog).findByText("Biển số này đã được đăng ký gửi xe"),
    ).toBeInTheDocument();
    fireEvent.click(
      within(dialog).getByRole("button", { name: "Gửi đăng ký" }),
    );
    expect(
      await screen.findByText(
        "Đã gửi đăng ký gửi xe, chờ Ban quản trị xác nhận.",
      ),
    ).toBeInTheDocument();
    expect(JSON.parse(writes(fetcher)[1][1].body)).toMatchObject({
      vehicleType: "MOTORBIKE",
      licensePlate: "30B2678.90",
    });
  });

  it("cư dân ngừng gửi xe sau khi xác nhận", async () => {
    const confirm = vi.spyOn(window, "confirm").mockReturnValue(true);
    const fetcher = server((path, method) => {
      if (path === "/me/vehicles" && method === "GET")
        return ok({
          vehicles: [{ ...vehicle, status: "ACTIVE" }],
          rates: {},
          monthlyFeeTotal: 70000,
        });
      if (path === "/me/vehicles/3/cancel")
        return ok({ ...vehicle, status: "CANCELLED" });
      return undefined;
    }, residentUser);
    app("/gui-xe");
    fireEvent.click(await screen.findByRole("button", { name: "Ngừng gửi" }));
    await waitFor(() => expect(writes(fetcher)).toHaveLength(1));
    expect(confirm).toHaveBeenCalled();
    expect(
      await screen.findByText("Đã hủy đăng ký gửi xe 29A1-123.45."),
    ).toBeInTheDocument();
    confirm.mockRestore();
  });

  it("kế toán duyệt đăng ký và xếp chỗ", async () => {
    const fetcher = server((path, method, body) => {
      if (path === "/vehicles" && method === "GET") return ok(page([vehicle]));
      if (path === "/vehicles/3/status")
        return ok({ ...vehicle, ...body, status: body.status });
      return undefined;
    }, accountantUser);
    app("/quan-ly-gui-xe");
    fireEvent.click(await screen.findByRole("button", { name: "Xử lý" }));
    const dialog = await screen.findByRole("dialog");
    fill(/Chỗ để xe/, "B1-012");
    fireEvent.click(within(dialog).getByRole("button", { name: "Xác nhận" }));
    expect(
      await screen.findByText("Đã cập nhật đăng ký gửi xe."),
    ).toBeInTheDocument();
    expect(JSON.parse(writes(fetcher)[0][1].body)).toEqual({
      status: "ACTIVE",
      parkingSlot: "B1-012",
      reason: null,
    });
  });
});
