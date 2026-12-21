import { test, expect } from "@playwright/test";

async function checkFont(page) {
  const result = await page.evaluate(async () => {
    const faces = await document.fonts.load(
      '400 14px "Be Vietnam Pro"',
      "Quản lý cư dân",
    );
    await document.fonts.ready;
    const wrong = [
      ...document.querySelectorAll(
        "h1,h2,p,a,button,input,select,textarea,label,th,td",
      ),
    ]
      .filter(
        (el) =>
          el.getClientRects().length &&
          !getComputedStyle(el).fontFamily.includes("Be Vietnam Pro"),
      )
      .map((el) => el.tagName);
    return {
      loaded:
        faces.length > 0 && faces.every((face) => face.status === "loaded"),
      wrong,
    };
  });
  expect(result).toEqual({ loaded: true, wrong: [] });
}

test("login uses the shared palette and local Vietnamese font", async ({
  page,
}, info) => {
  await page.route("https://fonts.googleapis.com/**", (route) => route.abort());
  await page.route("https://fonts.gstatic.com/**", (route) => route.abort());
  await page.goto("/dang-nhap");
  await checkFont(page);
  await expect(page.locator("#username")).toHaveAttribute(
    "placeholder",
    "Nhập tên đăng nhập (VD: bqt01)",
  );
  await page.locator("#username").focus();
  await expect(page.locator("#username")).toHaveCSS(
    "border-color",
    "rgb(76, 130, 181)",
  );
  await expect(page.locator(".login-card .btn-primary")).toHaveCSS(
    "background-image",
    /rgb\(40, 78, 114\).*rgb\(76, 130, 181\)/,
  );
  expect(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= innerWidth,
    ),
  ).toBe(true);
  await page.locator("#username").blur();
  await page.screenshot({
    path: `artifacts/login-theme-${info.project.name}.png`,
    fullPage: true,
  });
});

for (const role of ["BQT", "ACCOUNTANT", "RESIDENT", "AUTHORITY"]) {
  test(`shared forms and navigation use the same theme for ${role}`, async ({
    page,
  }, info) => {
    const user = {
      id: 1,
      username: "theme-preview",
      fullName: "Nguyễn Hải An",
      roles: [role],
      isActive: true,
    };
    // Browser-only session fixture. No preview account is added to the application.
    await page.addInitScript((account) => {
      sessionStorage.setItem("bluemoon_access_token", "theme-test");
      sessionStorage.setItem("bluemoon_user", JSON.stringify(account));
    }, user);
    await page.route("**/api/v1/**", (route) =>
      route.fulfill({
        json: {
          success: true,
          data: new URL(route.request().url()).pathname.endsWith("/me")
            ? user
            : { content: [], totalElements: 0, totalPages: 0 },
        },
      }),
    );
    await page.route("https://fonts.googleapis.com/**", (route) =>
      route.abort(),
    );
    await page.route("https://fonts.gstatic.com/**", (route) => route.abort());
    await page.goto("/ho-so");
    await expect(
      page.getByRole("heading", { name: "Hồ sơ cá nhân" }),
    ).toBeVisible();
    await checkFont(page);
    await expect(page.locator(".sidebar")).toHaveCSS(
      "background-color",
      "rgb(27, 38, 44)",
    );
    await expect(page.locator('nav a[href="/"]')).toHaveText("Trang chủ");
    await expect(page.locator(".btn-primary").first()).toHaveCSS(
      "background-color",
      "rgb(40, 78, 114)",
    );
    await page.locator("input:visible").first().focus();
    await expect(page.locator("input:focus")).toHaveCSS(
      "border-color",
      "rgb(40, 78, 114)",
    );
    expect(
      await page.evaluate(
        () => document.documentElement.scrollWidth <= innerWidth,
      ),
    ).toBe(true);
    if (role === "BQT")
      await page.screenshot({
        path: `artifacts/profile-theme-${info.project.name}.png`,
        fullPage: true,
      });
  });
}
