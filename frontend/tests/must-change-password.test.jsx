import { describe, expect, it } from "vitest";
import { screen } from "@testing-library/react";
import { account, app, server } from "./helpers";

describe("bắt buộc đổi mật khẩu", () => {
  it("tài khoản dùng mật khẩu tạm bị chuyển về tab đổi mật khẩu", async () => {
    server(() => undefined, { ...account, mustChangePassword: true });
    app("/ho-gia-dinh");
    expect(
      await screen.findByText(/Bạn đang dùng mật khẩu tạm/),
    ).toBeInTheDocument();
    expect(
      screen.getByRole("heading", { name: "Hồ sơ cá nhân" }),
    ).toBeInTheDocument();
    expect(screen.getByRole("button", { name: /Đổi mật khẩu/ })).toHaveClass(
      "tab-active",
    );
  });

  it("tài khoản bình thường vẫn vào được chức năng khác", async () => {
    server(() => undefined, { ...account, mustChangePassword: false });
    app("/ho-so");
    expect(
      await screen.findByRole("heading", { name: "Hồ sơ cá nhân" }),
    ).toBeInTheDocument();
    expect(
      screen.queryByText(/Bạn đang dùng mật khẩu tạm/),
    ).not.toBeInTheDocument();
    expect(
      screen.getByRole("button", { name: /Thông tin cá nhân/ }),
    ).toHaveClass("tab-active");
  });
});
