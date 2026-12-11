import { test, expect } from "@playwright/test";

test("theme follows system, supports keyboard and persists an explicit choice", async ({
  page,
}, info) => {
  await page.emulateMedia({ colorScheme: "dark" });
  await page.goto("/dang-nhap");
  const toggle = page.getByRole("switch", { name: "Chế độ tối" });
  await expect(toggle).toBeChecked();
  await expect(page.locator("#username")).toHaveCSS(
    "background-color",
    "rgb(32, 46, 57)",
  );
  await page.screenshot({
    path: `artifacts/login-dark-${info.project.name}.png`,
    fullPage: true,
  });
  await toggle.focus();
  await page.keyboard.press("Space");
  await expect(toggle).not.toBeChecked();
  await page.reload();
  await expect(toggle).not.toBeChecked();
  await toggle.click();
  await page.emulateMedia({ colorScheme: "light" });
  await expect(toggle).toBeChecked();
  await page.reload();
  await expect(toggle).toBeChecked();
  expect(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= innerWidth,
    ),
  ).toBe(true);
  await page.evaluate(() => {
    localStorage.setItem("bluemoon_theme", "light");
    dispatchEvent(
      new StorageEvent("storage", { key: "bluemoon_theme", newValue: "light" }),
    );
  });
  await expect(toggle).not.toBeChecked();
});

for (const role of ["BQT", "ACCOUNTANT", "RESIDENT", "AUTHORITY"]) {
  test(`dark forms, navigation and print for ${role}`, async ({
    page,
  }, info) => {
    const errors = [];
    page.on("pageerror", (error) => errors.push(error.message));
    await page.addInitScript((role) => {
      localStorage.setItem("bluemoon_theme", "dark");
      sessionStorage.setItem("bluemoon_access_token", "dark-test");
      sessionStorage.setItem(
        "bluemoon_user",
        JSON.stringify({
          id: 1,
          username: "preview",
          fullName: "Nguyễn Hải An",
          roles: [role],
          isActive: true,
        }),
      );
    }, role);
    await page.route("**/api/v1/**", (route) =>
      route.fulfill({
        json: {
          success: true,
          data: new URL(route.request().url()).pathname.endsWith("/me")
            ? { id: 1, username: "preview", roles: [role], isActive: true }
            : { content: [], totalElements: 0, totalPages: 0 },
        },
      }),
    );
    await page.goto("/ho-so");
    await expect(
      page.getByRole("heading", { name: "Hồ sơ cá nhân" }),
    ).toBeVisible();
    await expect(
      page.getByRole("switch", { name: "Chế độ tối" }),
    ).toBeChecked();
    await expect(page.locator(".sidebar")).toHaveCSS(
      "background-color",
      "rgb(17, 26, 32)",
    );
    await expect(page.locator("input:visible").first()).toHaveCSS(
      "background-color",
      "rgb(32, 46, 57)",
    );
    await expect(page.locator('nav a[href="/"]')).toHaveText("Trang chủ");
    expect(
      await page.evaluate(
        () => document.documentElement.scrollWidth <= innerWidth,
      ),
    ).toBe(true);
    if (role === "BQT")
      await page.screenshot({
        path: `artifacts/profile-dark-${info.project.name}.png`,
        fullPage: true,
      });
    if (role === "BQT") {
      await page.goto("/ho-gia-dinh");
      await page
        .getByRole("button", { name: "Thêm hộ gia đình", exact: true })
        .click();
      await expect(page.locator(".modal")).toHaveCSS(
        "background-color",
        "rgb(32, 46, 57)",
      );
      await page.getByRole("button", { name: "Mở lịch chọn ngày" }).click();
      await expect(page.locator(".datepicker-popover")).toHaveCSS(
        "background-color",
        "rgb(32, 46, 57)",
      );
      await page.screenshot({
        path: `artifacts/form-dark-${info.project.name}.png`,
        fullPage: true,
      });
      await page.keyboard.press("Escape");
      await page.keyboard.press("Escape");
    }
    await page.emulateMedia({ media: "print" });
    await expect(page.locator("body")).toHaveCSS("color", "rgb(27, 38, 44)");
    await expect(page.getByRole("switch", { name: "Chế độ tối" })).toBeHidden();
    expect(errors).toEqual([]);
  });
}
